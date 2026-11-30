package github.boludohh.mossic.feature.playback.engine

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.SimpleBasePlayer
import androidx.media3.common.util.UnstableApi
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import `is`.xyz.mpv.MPVLib
import kotlin.math.max

/**
 * Media3 Player adapter backed by libmpv.
 *
 * ## Design
 * - Uses libmpv for decoding, audio output, gapless playback and playlist management.
 * - The Kotlin side mirrors the playlist in [currentPlaylist] so Media3 can expose
 *   it to controllers, but the actual playback order is owned by mpv.
 * - State changes are driven by mpv property observers and events, which arrive
 *   on mpv's internal thread and are re-posted to the player [Looper] here.
 * - Gapless transitions between consecutive tracks are handled natively by mpv
 *   (`gapless-audio=yes`).
 * - Position is read on demand from mpv in [getState] to avoid a periodic tick.
 *   A cached [lastKnownPositionMs] is updated by property observers so the final
 *   position can be published on `MPV_EVENT_END_FILE` before the track index changes.
 * - Items with missing or empty file paths are mapped to `file:///dev/null`
 *   placeholders so that the mpv playlist size always matches [currentPlaylist].
 *   This keeps `playlist-play-index` aligned with the Media3 timeline.
 * - Playlist rebuilds use [clearMpvPlaylistCompletely] to ensure the mpv playlist
 *   is fully empty before appending new entries, preventing index desync caused
 *   by `playlist-clear` preserving the currently playing entry.
 *
 * ## Threading
 * All mutable state is touched only from the player Looper.
 */
@androidx.annotation.OptIn(UnstableApi::class)
class MpvPlayerAdapter(
    @Suppress("UNUSED_PARAMETER") context: Context,
    looper: Looper
) : SimpleBasePlayer(looper) {

    // ====== Internal state (touched only from the player looper) ======

    private var currentPlaylist: List<MediaItem> = emptyList()
    private var currentIndex: Int = 0
    private var currentQueueId: String = QUEUE_LIBRARY

    private var currentPlaybackState: Int = Player.STATE_IDLE
    private var currentPlayWhenReady: Boolean = false
    private var playWhenReadyReason: Int = Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST
    private var currentRepeatMode: Int = Player.REPEAT_MODE_OFF

    private var currentPositionMs: Long = 0L
    private var currentDurationMs: Long = C.TIME_UNSET

    /**
     * Latest time-pos reported by mpv via the property observer. Used to
     * publish the final position on [MPVLib.MpvEvent.MPV_EVENT_END_FILE]
     * before the track index changes, so the playback-history tracker can
     * count the song as completed.
     */
    private var lastKnownPositionMs: Long = 0L

    private var ducked: Boolean = false
    private var released: Boolean = false
    private var mpvReady: Boolean = false

    private val handler = Handler(looper)

    // ====== mpv observers (mpv event thread -> post to player looper) ======

    private val eventObserver = object : MPVLib.EventObserver {
        override fun eventProperty(property: String) {
            // MPV_FORMAT_NONE notification - not observed.
        }

        override fun eventProperty(property: String, value: Long) {
            handler.post { onMpvPropertyLong(property, value) }
        }

        override fun eventProperty(property: String, value: Boolean) {
            handler.post { onMpvPropertyBoolean(property, value) }
        }

        override fun eventProperty(property: String, value: String) {
            // STRING properties are not observed.
        }

        override fun eventProperty(property: String, value: Double) {
            handler.post { onMpvPropertyDouble(property, value) }
        }

        override fun event(eventId: Int) {
            handler.post { onMpvEvent(eventId) }
        }
    }

    private val logObserver = object : MPVLib.LogObserver {
        override fun logMessage(prefix: String, level: Int, text: String) {
            when {
                level <= MPVLib.MpvLogLevel.MPV_LOG_LEVEL_ERROR ->
                    Log.e(TAG, "[$prefix] $text")
                level <= MPVLib.MpvLogLevel.MPV_LOG_LEVEL_WARN ->
                    Log.w(TAG, "[$prefix] $text")
                level <= MPVLib.MpvLogLevel.MPV_LOG_LEVEL_INFO ->
                    Log.i(TAG, "[$prefix] $text")
            }
        }
    }

    init {
        initMpv(context)
    }

    // =========================================================================
    // mpv initialisation
    // =========================================================================

    private fun initMpv(context: Context) {
        try {
            MPVLib.create(context)
        } catch (t: Throwable) {
            Log.e(TAG, "MPVLib.create failed", t)
            return
        }

        // Audio-only, no video output
        MPVLib.setOptionString("vo", "null")
        MPVLib.setOptionString("video", "no")
        // Native gapless between consecutive tracks
        MPVLib.setOptionString("gapless-audio", "yes")
        // Don't try to display embedded cover art as video
        MPVLib.setOptionString("audio-display", "no")
        // Stay alive when the playlist is empty
        MPVLib.setOptionString("idle", "yes")
        // Don't load user/system mpv config files
        MPVLib.setOptionString("config", "no")
        // Disable Lua/JS scripts
        MPVLib.setOptionString("load-scripts", "no")

        MPVLib.init()
        mpvReady = true

        MPVLib.addObserver(eventObserver)
        MPVLib.addLogObserver(logObserver)

        // Observe the properties we need for state reporting
        MPVLib.observeProperty("playlist-pos", MPVLib.MpvFormat.MPV_FORMAT_INT64)
        MPVLib.observeProperty("playlist-count", MPVLib.MpvFormat.MPV_FORMAT_INT64)
        MPVLib.observeProperty("time-pos", MPVLib.MpvFormat.MPV_FORMAT_DOUBLE)
        MPVLib.observeProperty("duration", MPVLib.MpvFormat.MPV_FORMAT_DOUBLE)
        MPVLib.observeProperty("eof-reached", MPVLib.MpvFormat.MPV_FORMAT_FLAG)
        MPVLib.observeProperty("idle-active", MPVLib.MpvFormat.MPV_FORMAT_FLAG)
        // Observe pause state to force a position refresh when resuming,
        // ensuring the adapter publishes the correct position immediately.
        MPVLib.observeProperty("pause", MPVLib.MpvFormat.MPV_FORMAT_FLAG)

        applyVolume()
        Log.i(TAG, "libmpv initialised")
    }

    private fun applyVolume() {
        if (!mpvReady) return
        MPVLib.setPropertyDouble("volume", if (ducked) DUCK_VOLUME else 100.0)
    }

    // =========================================================================
    // State reported to Media3
    // =========================================================================

    override fun getState(): State {
        refreshPositionFromNative()

        val size = currentPlaylist.size
        val hasNext = size > 0 &&
            (currentIndex < size - 1 || currentRepeatMode != Player.REPEAT_MODE_OFF)

        // Next/Previous: notification, headset and lock-screen controls use
        // SEEK_TO_NEXT / SEEK_TO_PREVIOUS (not only the *_MEDIA_ITEM
        // variants). SEEK_TO_DEFAULT_POSITION is used by the session to
        // restart after STATE_ENDED.
        val commands = Player.Commands.Builder()
            .add(Player.COMMAND_PLAY_PAUSE)
            .add(Player.COMMAND_PREPARE)
            .add(Player.COMMAND_STOP)
            .add(Player.COMMAND_RELEASE)
            .add(Player.COMMAND_SET_MEDIA_ITEM)
            .add(Player.COMMAND_CHANGE_MEDIA_ITEMS)
            .add(Player.COMMAND_GET_TIMELINE)
            .add(Player.COMMAND_GET_CURRENT_MEDIA_ITEM)
            .add(Player.COMMAND_GET_METADATA)
            .add(Player.COMMAND_SEEK_TO_DEFAULT_POSITION)
            .add(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM)
            .add(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
            .add(Player.COMMAND_SEEK_TO_PREVIOUS)
            .add(Player.COMMAND_SEEK_TO_MEDIA_ITEM)
            .add(Player.COMMAND_SET_REPEAT_MODE)
        if (hasNext) {
            commands.add(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
            commands.add(Player.COMMAND_SEEK_TO_NEXT)
        }

        val items = currentPlaylist.mapIndexed { index, mediaItem ->
            buildMediaItemData(mediaItem, isCurrent = index == currentIndex)
        }

        return State.Builder()
            .setAvailableCommands(commands.build())
            .setPlaybackState(currentPlaybackState)
            .setPlayWhenReady(currentPlayWhenReady, playWhenReadyReason)
            .setPlaylist(items)
            .setCurrentMediaItemIndex(currentIndex)
            .setRepeatMode(currentRepeatMode)
            .setContentPositionMs(currentPositionMs)
            .build()
    }

    private fun buildMediaItemData(mediaItem: MediaItem, isCurrent: Boolean): MediaItemData {
        val durationUs = if (isCurrent && currentDurationMs != C.TIME_UNSET) {
            currentDurationMs * 1000L
        } else {
            C.TIME_UNSET
        }
        return MediaItemData.Builder(mediaItem.mediaId.hashCode().toLong())
            .setMediaItem(mediaItem)
            .setDurationUs(durationUs)
            .setIsSeekable(true)
            .setIsPlaceholder(false)
            .setIsDynamic(false)
            .build()
    }

    /**
     * Reads the current position (and duration if still unknown) from mpv
     * on demand. Called from [getState] so Media3 gets a fresh value
     * without a periodic tick.
     */
    private fun refreshPositionFromNative() {
        if (released || !mpvReady) return
        if (currentPlaybackState == Player.STATE_IDLE) return
        try {
            val pos = MPVLib.getPropertyDouble("time-pos")
            if (pos != null && pos >= 0.0) {
                currentPositionMs = (pos * 1000.0).toLong()
                lastKnownPositionMs = currentPositionMs
            }
            if (currentDurationMs == C.TIME_UNSET) {
                val dur = MPVLib.getPropertyDouble("duration")
                if (dur != null && dur > 0.0) {
                    currentDurationMs = (dur * 1000.0).toLong()
                }
            }
        } catch (_: Exception) {
            // mpv might not have a file loaded yet; ignore.
        }
    }

    // =========================================================================
    // Public API (called from PlaybackService on the main thread)
    // =========================================================================

    /**
     * Replaces or merges the library playlist idempotently without interrupting
     * the currently playing track, and preserves it if the library temporarily
     * drops it.
     */
    fun updateLibraryPlaylist(newPlaylist: List<MediaItem>) {
        handler.post {
            if (!released) applyLibraryUpdate(newPlaylist)
        }
    }

    /** Lowers / restores the output volume for audio-focus ducking. */
    fun setDucked(value: Boolean) {
        handler.post {
            if (released) return@post
            ducked = value
            applyVolume()
        }
    }

    private fun applyLibraryUpdate(library: List<MediaItem>) {
        val currentItem = currentPlaylist.getOrNull(currentIndex)
        val currentId = currentItem?.mediaId

        var target: List<MediaItem> = if (currentQueueId == QUEUE_LIBRARY) {
            library
        } else {
            val byId = library.associateBy { it.mediaId }
            currentPlaylist.mapNotNull { byId[it.mediaId] }
        }

        // Pin the currently playing item even if the library temporarily
        // drops it (e.g. during a rescan).
        if (currentItem != null && target.none { it.mediaId == currentId }) {
            val pinned = target.toMutableList()
            pinned.add(currentIndex.coerceIn(0, pinned.size), currentItem)
            target = pinned
        }

        if (target == currentPlaylist) return

        currentPlaylist = target
        val newIndex = if (currentId != null) target.indexOfFirst { it.mediaId == currentId } else -1
        currentIndex = (if (newIndex >= 0) newIndex else 0).coerceIn(0, max(0, target.size - 1))

        reloadMpvPlaylist()
        invalidateState()
    }

    // =========================================================================
    // Media3 command handlers
    // =========================================================================

    override fun handleSetMediaItems(
        mediaItems: MutableList<MediaItem>,
        startIndex: Int,
        startPositionMs: Long
    ): ListenableFuture<*> {
        val first = mediaItems.firstOrNull()
        // The MediaItem tag does not survive the session IPC; the queueId
        // travels in MediaMetadata.extras (tag is kept as fallback).
        currentQueueId = first?.mediaMetadata?.extras?.getString(EXTRA_QUEUE_ID)
            ?: (first?.localConfiguration?.tag as? String)
            ?: QUEUE_LIBRARY

        currentPlaylist = mediaItems.toList()
        val index = startIndex.coerceIn(0, max(0, currentPlaylist.size - 1))
        currentIndex = index
        currentPositionMs = startPositionMs.coerceAtLeast(0L)
        currentDurationMs = C.TIME_UNSET

        syncPlaylistToMpv(index, currentPositionMs)

        currentPlaybackState = if (currentPlaylist.isEmpty()) {
            Player.STATE_IDLE
        } else {
            Player.STATE_READY
        }
        invalidateState()
        return Futures.immediateVoidFuture()
    }

    override fun handleAddMediaItems(
        index: Int,
        mediaItems: MutableList<MediaItem>
    ): ListenableFuture<*> {
        val oldSize = currentPlaylist.size
        val at = index.coerceIn(0, oldSize)
        val newList = currentPlaylist.toMutableList()
        newList.addAll(at, mediaItems)
        currentPlaylist = newList
        if (oldSize > 0 && at <= currentIndex) currentIndex += mediaItems.size
        reloadMpvPlaylist()
        invalidateState()
        return Futures.immediateVoidFuture()
    }

    override fun handleRemoveMediaItems(
        fromIndex: Int,
        toIndex: Int
    ): ListenableFuture<*> {
        val size = currentPlaylist.size
        val from = fromIndex.coerceIn(0, size)
        val to = toIndex.coerceIn(from, size)
        if (from == to) return Futures.immediateVoidFuture()

        val removedCurrent = currentIndex in from until to
        val newList = currentPlaylist.toMutableList()
        newList.subList(from, to).clear()
        currentPlaylist = newList

        if (removedCurrent) {
            if (newList.isEmpty()) {
                currentIndex = 0
                currentPlayWhenReady = false
                if (mpvReady) MPVLib.command(arrayOf("stop"))
                currentPlaybackState = Player.STATE_IDLE
                currentPositionMs = 0L
                currentDurationMs = C.TIME_UNSET
            } else {
                currentIndex = from.coerceIn(0, newList.size - 1)
                reloadMpvPlaylist()
            }
        } else {
            if (currentIndex >= to) currentIndex -= (to - from)
            reloadMpvPlaylist()
        }

        invalidateState()
        return Futures.immediateVoidFuture()
    }

    override fun handleMoveMediaItems(
        fromIndex: Int,
        toIndex: Int,
        newIndex: Int
    ): ListenableFuture<*> {
        if (fromIndex !in 0 until currentPlaylist.size) {
            return Futures.immediateVoidFuture()
        }
        val currentId = currentPlaylist.getOrNull(currentIndex)?.mediaId
        val safeTo = toIndex.coerceIn(fromIndex, currentPlaylist.size)

        val newList = currentPlaylist.toMutableList()
        val moved = newList.subList(fromIndex, safeTo).toList()
        newList.subList(fromIndex, safeTo).clear()
        newList.addAll(newIndex.coerceIn(0, newList.size), moved)
        currentPlaylist = newList

        if (currentId != null) {
            currentIndex = newList.indexOfFirst { it.mediaId == currentId }.coerceAtLeast(0)
        }
        reloadMpvPlaylist()
        invalidateState()
        return Futures.immediateVoidFuture()
    }

    override fun handlePrepare(): ListenableFuture<*> {
        if (currentPlaylist.isEmpty()) {
            currentPlaybackState = Player.STATE_IDLE
        } else {
            currentPlaybackState = Player.STATE_READY
            if (currentPlayWhenReady && mpvReady) {
                MPVLib.command(arrayOf("set", "pause", "no"))
            }
        }
        invalidateState()
        return Futures.immediateVoidFuture()
    }

    override fun handleSetPlayWhenReady(playWhenReady: Boolean): ListenableFuture<*> {
        currentPlayWhenReady = playWhenReady
        playWhenReadyReason = Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST

        if (mpvReady) {
            if (playWhenReady && currentPlaylist.isNotEmpty()) {
                MPVLib.command(arrayOf("set", "pause", "no"))
                // Force an immediate position read from mpv to ensure the
                // adapter publishes the correct position when resuming.
                // This prevents the progress bar from resetting to 0.
                refreshPositionFromNative()
                currentPlaybackState = Player.STATE_READY
            } else {
                MPVLib.command(arrayOf("set", "pause", "yes"))
            }
        }

        invalidateState()
        return Futures.immediateVoidFuture()
    }

    override fun handleSetRepeatMode(repeatMode: Int): ListenableFuture<*> {
        currentRepeatMode = repeatMode
        // Phase 4 will delegate to mpv's loop-playlist / loop-file.
        invalidateState()
        return Futures.immediateVoidFuture()
    }

    override fun handleSeek(
        mediaItemIndex: Int,
        positionMs: Long,
        seekCommand: Int
    ): ListenableFuture<*> {
        if (currentPlaylist.isEmpty()) {
            invalidateState()
            return Futures.immediateVoidFuture()
        }

        val target = when {
            mediaItemIndex != C.INDEX_UNSET ->
                mediaItemIndex.coerceIn(0, currentPlaylist.size - 1)
            seekCommand == Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM ||
                seekCommand == Player.COMMAND_SEEK_TO_NEXT -> {
                val next = currentIndex + 1
                if (next < currentPlaylist.size) next else currentIndex
            }
            seekCommand == Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM ||
                seekCommand == Player.COMMAND_SEEK_TO_PREVIOUS -> {
                val prev = currentIndex - 1
                if (prev >= 0) prev else currentIndex
            }
            else -> currentIndex
        }

        val startMs = if (positionMs == C.TIME_UNSET) 0L else positionMs.coerceAtLeast(0L)

        if (target != currentIndex) {
            // Track change (or recovery after ENDED/IDLE)
            currentIndex = target
            currentPositionMs = startMs
            currentDurationMs = C.TIME_UNSET
            if (mpvReady) {
                MPVLib.command(arrayOf("playlist-play-index", target.toString()))
                if (startMs > 0L) {
                    MPVLib.command(
                        arrayOf("seek", (startMs / 1000.0).toString(), "absolute")
                    )
                }
            }
        } else if (seekCommand == Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM ||
            seekCommand == Player.COMMAND_SEEK_TO_DEFAULT_POSITION ||
            startMs > 0L
        ) {
            // Seek within the current track
            currentPositionMs = startMs
            if (mpvReady) {
                MPVLib.command(
                    arrayOf("seek", (startMs / 1000.0).toString(), "absolute")
                )
            }
        }

        currentPlaybackState = Player.STATE_READY
        invalidateState()
        return Futures.immediateVoidFuture()
    }

    override fun handleStop(): ListenableFuture<*> {
        if (mpvReady) {
            MPVLib.command(arrayOf("stop"))
        }
        currentPlayWhenReady = false
        playWhenReadyReason = Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST
        currentPlaybackState = Player.STATE_IDLE
        currentPositionMs = 0L
        lastKnownPositionMs = 0L
        currentDurationMs = C.TIME_UNSET
        currentQueueId = QUEUE_LIBRARY
        invalidateState()
        return Futures.immediateVoidFuture()
    }

    override fun handleRelease(): ListenableFuture<*> {
        released = true
        handler.removeCallbacksAndMessages(null)
        if (mpvReady) {
            MPVLib.removeObserver(eventObserver)
            MPVLib.removeLogObserver(logObserver)
            try {
                MPVLib.destroy()
            } catch (t: Throwable) {
                Log.w(TAG, "MPVLib.destroy failed", t)
            }
            mpvReady = false
        }
        currentQueueId = QUEUE_LIBRARY
        return Futures.immediateVoidFuture()
    }

    // =========================================================================
    // mpv playlist synchronisation
    // =========================================================================

    /**
     * Resolves the loadable path for a [MediaItem].
     *
     * Returns `null` when the item has no usable local URI (deleted file,
     * not-yet-synced entry, etc.). Callers must map such items to
     * [PLACEHOLDER_URI] so that the mpv playlist keeps the same length as
     * [currentPlaylist] and `playlist-play-index` stays aligned with the
     * Media3 timeline.
     */
    private fun MediaItem.loadablePath(): String? {
        val path = localConfiguration?.uri?.path
        return if (!path.isNullOrEmpty()) path else null
    }

    /**
     * Clears the mpv playlist completely, including the currently playing entry.
     *
     * mpv's `playlist-clear` command removes all entries except the one currently
     * playing. To ensure the playlist is fully empty before rebuilding, this
     * function:
     * 1. Executes `playlist-clear` to remove all but the current entry.
     * 2. Queries `playlist-pos` to check if a current entry still exists.
     * 3. If it does, executes `playlist-remove current` to delete it.
     *
     * After this function returns, the mpv playlist is guaranteed to be empty,
     * so subsequent `loadfile append` and `playlist-play-index` commands will
     * target the correct indices.
     */
    private fun clearMpvPlaylistCompletely() {
        MPVLib.command(arrayOf("playlist-clear"))
        val currentPos = MPVLib.getPropertyInt("playlist-pos")
        if (currentPos != null && currentPos >= 0) {
            MPVLib.command(arrayOf("playlist-remove", "current"))
        }
    }

    /**
     * Replaces the mpv internal playlist with [currentPlaylist] and
     * positions playback at the given index / offset.
     *
     * Items without a usable file path are mapped to [PLACEHOLDER_URI]
     * so that the mpv playlist length always matches [currentPlaylist].
     * Without this, skipping items with missing paths would shift every
     * subsequent `playlist-play-index` and play the wrong track.
     */
    private fun syncPlaylistToMpv(startIndex: Int, startPositionMs: Long) {
        if (!mpvReady) return

        clearMpvPlaylistCompletely()

        for (item in currentPlaylist) {
            val path = item.loadablePath()
            MPVLib.command(arrayOf("loadfile", path ?: PLACEHOLDER_URI, "append"))
        }

        if (startIndex in currentPlaylist.indices) {
            MPVLib.command(arrayOf("playlist-play-index", startIndex.toString()))
        }

        if (startPositionMs > 0L) {
            MPVLib.command(
                arrayOf("seek", (startPositionMs / 1000.0).toString(), "absolute")
            )
        }
    }

    /**
     * Rebuilds the mpv playlist from [currentPlaylist] after an additive
     * or structural change (add / remove / move / library update).
     *
     * Same placeholder strategy as [syncPlaylistToMpv] to keep indices
     * aligned between the Kotlin playlist and the mpv playlist.
     *
     * If the player was paused before the rebuild, it remains paused after
     * selecting the new index to avoid unexpected playback resumption.
     */
    private fun reloadMpvPlaylist() {
        if (!mpvReady) return
        val wasPaused = !currentPlayWhenReady

        clearMpvPlaylistCompletely()

        for (item in currentPlaylist) {
            val path = item.loadablePath()
            MPVLib.command(arrayOf("loadfile", path ?: PLACEHOLDER_URI, "append"))
        }
        if (currentIndex in currentPlaylist.indices) {
            MPVLib.command(arrayOf("playlist-play-index", currentIndex.toString()))
        }

        if (wasPaused) {
            MPVLib.command(arrayOf("set", "pause", "yes"))
        }
    }

    // =========================================================================
    // mpv event / property handlers (always on the player looper)
    // =========================================================================

    private fun onMpvPropertyLong(property: String, value: Long) {
        if (released) return
        when (property) {
            "playlist-pos" -> {
                val newIndex = value.toInt()
                if (newIndex in currentPlaylist.indices && newIndex != currentIndex) {
                    // Publish the final position of the previous track so
                    // Media3 classifies the transition as AUTO and the
                    // playback-history tracker counts it as completed.
                    if (currentDurationMs != C.TIME_UNSET && currentDurationMs > 0L) {
                        currentPositionMs = max(lastKnownPositionMs, currentDurationMs)
                    }
                    invalidateState()

                    currentIndex = newIndex
                    currentPositionMs = 0L
                    lastKnownPositionMs = 0L
                    currentDurationMs = C.TIME_UNSET
                    currentPlaybackState = Player.STATE_READY
                    invalidateState()
                }
            }
            "playlist-count" -> {
                // Informational; nothing to do for now.
            }
        }
    }

    private fun onMpvPropertyDouble(property: String, value: Double) {
        if (released) return
        when (property) {
            "time-pos" -> {
                if (value >= 0.0) {
                    lastKnownPositionMs = (value * 1000.0).toLong()
                }
                // Do NOT invalidateState here: position is read on demand
                // in getState() to avoid flooding Media3 with updates.
            }
            "duration" -> {
                val ms = if (value > 0.0) (value * 1000.0).toLong() else C.TIME_UNSET
                if (ms != currentDurationMs) {
                    currentDurationMs = ms
                    invalidateState()
                }
            }
        }
    }

    private fun onMpvPropertyBoolean(property: String, value: Boolean) {
        if (released) return
        when (property) {
            "eof-reached" -> {
                if (value) {
                    if (currentDurationMs != C.TIME_UNSET && currentDurationMs > 0L) {
                        currentPositionMs = max(lastKnownPositionMs, currentDurationMs)
                    }
                    invalidateState()
                }
            }
            "idle-active" -> {
                if (value && currentPlayWhenReady) {
                    // mpv ran out of playlist entries; mirror that state.
                    currentPlayWhenReady = false
                    playWhenReadyReason = Player.PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM
                    currentPlaybackState = Player.STATE_ENDED
                    invalidateState()
                }
            }
            "pause" -> {
                // When mpv resumes (pause=false), force a position refresh
                // and republish state to ensure Media3 gets the correct
                // position immediately, preventing the progress bar from
                // resetting to 0.
                if (!value) {
                    refreshPositionFromNative()
                    invalidateState()
                }
            }
        }
    }

    private fun onMpvEvent(eventId: Int) {
        if (released) return
        when (eventId) {
            MPVLib.MpvEvent.MPV_EVENT_END_FILE -> {
                // Capture the final position before the track index
                // changes (playlist-pos fires right after this).
                if (currentDurationMs != C.TIME_UNSET && currentDurationMs > 0L) {
                    currentPositionMs = max(lastKnownPositionMs, currentDurationMs)
                }
                invalidateState()
            }
            MPVLib.MpvEvent.MPV_EVENT_FILE_LOADED -> {
                currentPlaybackState = Player.STATE_READY
                invalidateState()
            }
            MPVLib.MpvEvent.MPV_EVENT_SHUTDOWN -> {
                Log.w(TAG, "mpv shutdown")
                currentPlaybackState = Player.STATE_IDLE
                currentPlayWhenReady = false
                invalidateState()
            }
        }
    }

    // =========================================================================
    // Constants
    // =========================================================================

    companion object {
        private const val TAG = "MpvPlayerAdapter"

        /**
         * Placeholder URI used for playlist entries whose backing file is
         * missing or whose path is empty. mpv resolves `file:///dev/null`
         * successfully but fails to decode it as audio, which makes it skip
         * to the next entry. The placeholder keeps the mpv playlist length
         * equal to [currentPlaylist] so that `playlist-play-index` stays
         * aligned with the Media3 timeline.
         */
        private const val PLACEHOLDER_URI = "file:///dev/null"

        /** Identifier for the global library queue. */
        const val QUEUE_LIBRARY = "library"

        /** TracksScreen queue ordered by date-added descending. */
        const val QUEUE_TRACKS_BY_DATE = "tracksByDate"

        /** Search results queue. */
        const val QUEUE_SEARCH = "search"

        /** Recently played queue. */
        const val QUEUE_RECENTLY_PLAYED = "recentlyPlayed"

        /** Key in [MediaItem.mediaMetadata] extras carrying the queue id. */
        const val EXTRA_QUEUE_ID = "twed_queue_id"

        /** Volume (%) applied while audio focus is ducked. */
        private const val DUCK_VOLUME = 20.0
    }
}