package github.boludohh.mossic.feature.playback.engine

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.SimpleBasePlayer
import androidx.media3.common.util.UnstableApi
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.un4seen.bass.BASS
import com.un4seen.bass.BASSALAC
import com.un4seen.bass.BASSAPE
import com.un4seen.bass.BASSDSD
import com.un4seen.bass.BASSFLAC
import com.un4seen.bass.BASSOPUS
import com.un4seen.bass.BASSWV
import com.un4seen.bass.BASS_AAC
import com.un4seen.bass.BASSmix
import kotlin.math.max

/**
 * Adapter que expone BASS como un `Player` de Media3 ([SimpleBasePlayer]).
 *
 * ## Arquitectura
 * - Un único **mixer** (BASSmix) es la salida de audio. Cada canción es un
 *   stream decodificador (`BASS_STREAM_DECODE`, sin PRESCAN → apertura
 *   instantánea) añadido al mixer.
 * - **Sin polling.** Todo se dirige por eventos nativos de BASS
 *   (`BASS_Mixer_ChannelSetSync`), que BASS dispara en su propio hilo y que
 *   aquí solo se reenvían al Looper del player con [handler]:
 *   - `BASS_SYNC_END` (por fuente): fin real de la pista → avanzar.
 *   - `BASS_SYNC_POS` + `BASS_SYNC_MIXTIME`: a [GAPLESS_SCHEDULE_MS] del final
 *     → abrir la siguiente y encolarla con un start relativo en bytes.
 *   - `BASS_SYNC_DEV_FAIL` (en el mixer): falla el dispositivo de salida →
 *     pausar y reconstruir el engine en el próximo play.
 * - **Gapless por defecto**: la siguiente pista arranca en el byte exacto
 *   donde termina la actual (offset calculado en el momento de encolar, no
 *   con una lectura vieja).
 * - **Posición**: se lee de BASS cada vez que se construye el estado y entre
 *   eventos la extrapola Media3 (no hay tick periódico).
 * - Las fuentes NO usan AUTOFREE: se liberan aquí al terminar, de modo que
 *   nunca se consulta un handle ya liberado.
 *
 * Todo el estado se toca solo desde el Looper del player.
 */
@OptIn(UnstableApi::class)
class BassPlayerAdapter(
    @Suppress("UNUSED_PARAMETER") context: Context,
    looper: Looper
) : SimpleBasePlayer(looper) {

    // ====== Estado interno ======

    private var mixerHandle: Int = 0
    private var currentHandle: Int = 0
    private var nextHandle: Int = 0
    private var nextSourceIndex: Int = C.INDEX_UNSET
    private var nextMediaId: String? = null
    private var posSyncHandle: Int = 0

    private var currentPositionMs: Long = 0L
    private var currentDurationMs: Long = C.TIME_UNSET
    private var currentPlaybackState: Int = Player.STATE_IDLE
    private var currentPlayWhenReady: Boolean = false
    private var playWhenReadyReason: Int = Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST
    private var currentRepeatMode: Int = Player.REPEAT_MODE_OFF
    private var currentPlaylist: List<MediaItem> = emptyList()
    private var currentIndex: Int = 0
    private var currentQueueId: String = QUEUE_LIBRARY

    private var bassInitialized: Boolean = false
    private var deviceNeedsRebuild: Boolean = false
    private var ducked: Boolean = false
    private var released: Boolean = false

    /** Mientras es true, [getState] no relee la posición nativa. */
    private var positionFrozen: Boolean = false

    private val handler = Handler(looper)

    // ====== Callbacks nativos (hilo de BASS → solo reenvían al Looper) ======

    private val endSyncProc = object : BASS.SYNCPROC {
        override fun SYNCPROC(handle: Int, channel: Int, data: Int, user: Any?) {
            val source = (user as? Int) ?: channel
            handler.post { onSourceEnded(source) }
        }
    }

    private val gaplessSyncProc = object : BASS.SYNCPROC {
        override fun SYNCPROC(handle: Int, channel: Int, data: Int, user: Any?) {
            val source = (user as? Int) ?: channel
            handler.post { onGaplessPoint(source) }
        }
    }

    private val deviceFailSyncProc = object : BASS.SYNCPROC {
        override fun SYNCPROC(handle: Int, channel: Int, data: Int, user: Any?) {
            handler.post { onDeviceFailed() }
        }
    }

    init {
        configureLowLatency()
        bassInitialized = initBassWithFallback()
        if (bassInitialized) createMixer()
    }

    // =========================================================================
    // Inicialización de BASS
    // =========================================================================

    private fun configureLowLatency() {
        BASS.BASS_SetConfig(BASS.BASS_CONFIG_BUFFER, OUTPUT_BUFFER_MS)
        BASS.BASS_SetConfig(BASS.BASS_CONFIG_UPDATEPERIOD, UPDATE_PERIOD_MS)
    }

    /**
     * Cadena de fallback: dispositivo por defecto → OpenSL ES → AudioTrack.
     * `BASS_ERROR_ALREADY` se trata como éxito (BASS ya estaba inicializado
     * en este proceso) y NO se llama a BASS_Free en ese caso.
     */
    private fun initBassWithFallback(): Boolean {
        val attempts = listOf(
            "default" to 0,
            "OpenSL ES" to BASS.BASS_DEVICE_OPENSLES,
            "AudioTrack" to BASS.BASS_DEVICE_AUDIOTRACK
        )
        for ((name, flags) in attempts) {
            if (BASS.BASS_Init(-1, DEFAULT_SAMPLE_RATE, flags)) {
                Log.i(TAG, "BASS_Init OK ($name)")
                return true
            }
            val error = BASS.BASS_ErrorGetCode()
            if (error == BASS.BASS_ERROR_ALREADY) {
                Log.w(TAG, "BASS ya estaba inicializado; se reutiliza")
                return true
            }
            Log.w(TAG, "BASS_Init falló ($name), error: $error")
            BASS.BASS_Free()
        }
        return false
    }

    private fun createMixer() {
        mixerHandle = BASSmix.BASS_Mixer_StreamCreate(
            DEFAULT_SAMPLE_RATE,
            2,
            BASSmix.BASS_MIXER_NONSTOP
        )
        if (mixerHandle == 0) {
            Log.e(TAG, "No se pudo crear el mixer, error: ${BASS.BASS_ErrorGetCode()}")
            return
        }
        applyVolume()
        val sync = BASS.BASS_ChannelSetSync(
            mixerHandle,
            BASS.BASS_SYNC_DEV_FAIL,
            0L,
            deviceFailSyncProc,
            null
        )
        if (sync == 0) {
            Log.w(TAG, "No se pudo registrar BASS_SYNC_DEV_FAIL, error: ${BASS.BASS_ErrorGetCode()}")
        }
    }

    private fun applyVolume() {
        if (mixerHandle == 0) return
        BASS.BASS_ChannelSetAttribute(
            mixerHandle,
            BASS.BASS_ATTRIB_VOL,
            if (ducked) DUCK_VOLUME else 1f
        )
    }

    /** Si el init original falló, lo reintenta y re-vincula la fuente actual. */
    private fun ensureBassReady(): Boolean {
        if (mixerHandle != 0) return true
        if (!bassInitialized) {
            configureLowLatency()
            bassInitialized = initBassWithFallback()
        }
        if (bassInitialized && mixerHandle == 0) {
            createMixer()
            if (mixerHandle != 0 && currentHandle != 0) {
                attachSource(currentHandle)
            }
        }
        return mixerHandle != 0
    }

    // =========================================================================
    // Estado reportado a Media3
    // =========================================================================

    override fun getState(): State {
        refreshPositionFromNative()

        val size = currentPlaylist.size
        val hasNext = size > 0 &&
            (currentIndex < size - 1 || currentRepeatMode != Player.REPEAT_MODE_OFF)

        // Next/Previous: los botones de notificación, auriculares y pantalla de
        // bloqueo usan SEEK_TO_NEXT / SEEK_TO_PREVIOUS (no solo las variantes
        // *_MEDIA_ITEM). SEEK_TO_DEFAULT_POSITION lo usa la sesión para
        // reiniciar tras STATE_ENDED.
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

    /** Relee la posición real de BASS (salvo que esté congelada o no haya fuente). */
    private fun refreshPositionFromNative() {
        if (positionFrozen || released) return
        val handle = currentHandle
        if (handle == 0 || mixerHandle == 0) return
        val ms = nativePositionMs(handle)
        if (ms >= 0L) currentPositionMs = ms
    }

    // =========================================================================
    // API pública
    // =========================================================================

    /**
     * Actualiza la cola con los datos de la biblioteca. Idempotente: si no hay
     * cambios reales no toca nada (no interrumpe ni reprograma la reproducción).
     */
    fun updateLibraryPlaylist(newPlaylist: List<MediaItem>) {
        handler.post {
            if (!released) applyLibraryUpdate(newPlaylist)
        }
    }

    /** Baja/restaura el volumen del mixer (ducking de audio focus). */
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

        // La pista que está sonando no se corta aunque la biblioteca la omita
        // momentáneamente (p. ej. a mitad de un re-escaneo): se conserva.
        if (currentItem != null && currentHandle != 0 && target.none { it.mediaId == currentId }) {
            val pinned = target.toMutableList()
            pinned.add(currentIndex.coerceIn(0, pinned.size), currentItem)
            target = pinned
        }

        if (target == currentPlaylist) return

        currentPlaylist = target
        val newIndex = if (currentId != null) target.indexOfFirst { it.mediaId == currentId } else -1
        currentIndex = (if (newIndex >= 0) newIndex else 0).coerceIn(0, max(0, target.size - 1))

        refreshNext()
        invalidateState()
    }

    // =========================================================================
    // Handlers de comandos Media3
    // =========================================================================

    override fun handleSetMediaItems(
        mediaItems: MutableList<MediaItem>,
        startIndex: Int,
        startPositionMs: Long
    ): ListenableFuture<*> {
        val first = mediaItems.firstOrNull()
        // El tag de MediaItem no sobrevive al IPC de la sesión; el queueId viaja
        // en MediaMetadata.extras (se mantiene el tag como respaldo).
        currentQueueId = first?.mediaMetadata?.extras?.getString(EXTRA_QUEUE_ID)
            ?: (first?.localConfiguration?.tag as? String)
            ?: QUEUE_LIBRARY

        currentPlaylist = mediaItems.toList()
        val index = startIndex.coerceIn(0, max(0, currentPlaylist.size - 1))
        switchTo(index, startPositionMs.coerceAtLeast(0L))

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
        refreshNext()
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
                switchTo(0, 0L)
            } else {
                switchTo(from.coerceIn(0, newList.size - 1), 0L)
            }
        } else {
            if (currentIndex >= to) currentIndex -= (to - from)
            refreshNext()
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
        refreshNext()
        invalidateState()
        return Futures.immediateVoidFuture()
    }

    override fun handlePrepare(): ListenableFuture<*> {
        if (currentPlaylist.isEmpty()) {
            currentPlaybackState = Player.STATE_IDLE
        } else if (currentHandle == 0) {
            switchTo(currentIndex, 0L)
        } else {
            currentPlaybackState = Player.STATE_READY
        }
        invalidateState()
        return Futures.immediateVoidFuture()
    }

    override fun handleSetPlayWhenReady(playWhenReady: Boolean): ListenableFuture<*> {
        currentPlayWhenReady = playWhenReady
        playWhenReadyReason = Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST
        if (playWhenReady) {
            if (!playInternal()) {
                // Sin engine o sin pista abrible: no fingir que suena.
                currentPlayWhenReady = false
            }
        } else {
            pauseInternal()
        }
        invalidateState()
        return Futures.immediateVoidFuture()
    }

    override fun handleSetRepeatMode(repeatMode: Int): ListenableFuture<*> {
        currentRepeatMode = repeatMode
        refreshNext()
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

        val target = if (mediaItemIndex == C.INDEX_UNSET) {
            currentIndex
        } else {
            mediaItemIndex.coerceIn(0, currentPlaylist.size - 1)
        }
        val startMs = if (positionMs == C.TIME_UNSET) 0L else positionMs.coerceAtLeast(0L)

        if (target != currentIndex || currentHandle == 0) {
            // Cambio de pista, o recuperación tras ENDED/IDLE
            switchTo(target, startMs)
        } else {
            seekWithinCurrent(startMs)
        }

        invalidateState()
        return Futures.immediateVoidFuture()
    }

    override fun handleStop(): ListenableFuture<*> {
        cancelPendingNext()
        disarmGaplessSync()
        if (mixerHandle != 0) BASS.BASS_ChannelPause(mixerHandle)
        releaseCurrent()
        currentPlayWhenReady = false
        playWhenReadyReason = Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST
        currentPlaybackState = Player.STATE_IDLE
        currentPositionMs = 0L
        currentDurationMs = C.TIME_UNSET
        currentQueueId = QUEUE_LIBRARY
        invalidateState()
        return Futures.immediateVoidFuture()
    }

    override fun handleRelease(): ListenableFuture<*> {
        released = true
        handler.removeCallbacksAndMessages(null)
        cancelPendingNext()
        releaseCurrent()
        if (mixerHandle != 0) {
            BASS.BASS_StreamFree(mixerHandle)
            mixerHandle = 0
        }
        if (bassInitialized) {
            // Imprescindible: si no, el siguiente BASS_Init (servicio recreado
            // en el mismo proceso) falla con BASS_ERROR_ALREADY.
            BASS.BASS_Free()
            bassInitialized = false
        }
        currentQueueId = QUEUE_LIBRARY
        return Futures.immediateVoidFuture()
    }

    // =========================================================================
    // Control de pistas
    // =========================================================================

    /**
     * Cambia a la pista [index] (o a la primera abrible a partir de ella, sin
     * dar la vuelta a la cola) y la coloca en [startMs]. Vacía el buffer del
     * mixer para que no se oiga la cola de la pista anterior.
     */
    private fun switchTo(index: Int, startMs: Long) {
        cancelPendingNext()
        disarmGaplessSync()
        releaseCurrent()
        currentPositionMs = 0L
        currentDurationMs = C.TIME_UNSET

        if (currentPlaylist.isEmpty()) {
            currentIndex = 0
            currentPlaybackState = Player.STATE_IDLE
            return
        }

        if (!openFrom(index.coerceIn(0, currentPlaylist.size - 1))) {
            Log.w(TAG, "Ninguna pista abrible a partir del índice $index")
            currentPlaybackState = Player.STATE_IDLE
            return
        }

        positionSource(startMs)
        currentPlaybackState = Player.STATE_READY
        armGapless()
        if (currentPlayWhenReady) playInternal()
    }

    private fun seekWithinCurrent(positionMs: Long) {
        cancelPendingNext()
        val duration = currentDurationMs
        val target = if (duration != C.TIME_UNSET) {
            positionMs.coerceIn(0L, max(0L, duration - 1L))
        } else {
            positionMs
        }
        positionSource(target)
        armGapless()
    }

    private fun positionSource(ms: Long) {
        val handle = currentHandle
        if (handle == 0) return
        if (mixerHandle != 0) {
            val bytes = BASS.BASS_ChannelSeconds2Bytes(handle, ms / 1000.0)
            BASSmix.BASS_Mixer_ChannelSetPosition(
                handle,
                bytes,
                BASS.BASS_POS_BYTE or BASSmix.BASS_POS_MIXER_RESET
            )
        }
        currentPositionMs = ms
    }

    /**
     * Abre la primera pista abrible desde [startIndex] hacia delante (sin dar
     * la vuelta) y la deja como actual. Un archivo ilegible se salta en lugar
     * de cortar la cola.
     */
    private fun openFrom(startIndex: Int): Boolean {
        var index = startIndex
        while (index in currentPlaylist.indices) {
            val handle = createSource(index, attach = true)
            if (handle != 0) {
                currentHandle = handle
                currentIndex = index
                currentDurationMs = lengthMsOf(handle)
                return true
            }
            index++
        }
        return false
    }

    /**
     * Devuelve el índice que debe sonar después de [fromIndex] o `null` si la
     * cola termina (REPEAT_OFF en la última pista). No contempla shuffle.
     */
    private fun resolveNextIndex(fromIndex: Int): Int? {
        if (currentPlaylist.isEmpty()) return null
        return when (currentRepeatMode) {
            Player.REPEAT_MODE_ONE -> fromIndex
            Player.REPEAT_MODE_ALL -> {
                val next = fromIndex + 1
                if (next < currentPlaylist.size) next else 0
            }
            else -> {
                val next = fromIndex + 1
                if (next < currentPlaylist.size) next else null
            }
        }
    }

    /** Revalida la pista siguiente ya encolada y rearma el gapless. */
    private fun refreshNext() {
        if (nextHandle != 0) {
            val expectedIndex = resolveNextIndex(currentIndex)
            val expectedId = expectedIndex?.let { currentPlaylist.getOrNull(it)?.mediaId }
            if (expectedId != null && expectedId == nextMediaId) {
                nextSourceIndex = expectedIndex ?: C.INDEX_UNSET
            } else {
                cancelPendingNext()
            }
        }
        if (currentHandle != 0 && nextHandle == 0) armGapless()
    }

    // =========================================================================
    // Reproducción / pausa
    // =========================================================================

    private fun playInternal(): Boolean {
        if (currentPlaylist.isEmpty()) return false
        if (!ensureBassReady()) {
            Log.e(TAG, "playInternal: BASS no está operativo")
            return false
        }
        if (deviceNeedsRebuild) rebuildEngine()
        if (mixerHandle == 0) return false

        if (currentHandle == 0) {
            if (!openFrom(currentIndex)) {
                currentPlaybackState = Player.STATE_IDLE
                return false
            }
            positionSource(0L)
        }

        if (!BASS.BASS_ChannelPlay(mixerHandle, false)) {
            Log.w(TAG, "BASS_ChannelPlay falló (${BASS.BASS_ErrorGetCode()}), se reintenta con BASS_Start")
            BASS.BASS_Start()
            if (!BASS.BASS_ChannelPlay(mixerHandle, false)) {
                Log.e(TAG, "BASS_ChannelPlay falló de nuevo: ${BASS.BASS_ErrorGetCode()}")
                return false
            }
        }
        currentPlaybackState = Player.STATE_READY
        armGapless()
        return true
    }

    private fun pauseInternal() {
        if (mixerHandle != 0) BASS.BASS_ChannelPause(mixerHandle)
        if (currentHandle != 0) currentPlaybackState = Player.STATE_READY
    }

    // =========================================================================
    // Eventos nativos
    // =========================================================================

    /** BASS_SYNC_END: la pista [source] terminó de sonar. */
    private fun onSourceEnded(source: Int) {
        if (released || source == 0 || source != currentHandle) return
        Log.d(TAG, "onSourceEnded: index=$currentIndex next=$nextHandle repeat=$currentRepeatMode")

        // Paso 1: Media3 clasifica la transición como AUTO solo si la posición
        // anterior alcanzó la duración; se publica explícitamente.
        if (currentDurationMs != C.TIME_UNSET) {
            positionFrozen = true
            try {
                currentPositionMs = currentDurationMs
                invalidateState()
            } finally {
                positionFrozen = false
            }
        }

        if (nextHandle != 0 && nextSourceIndex in currentPlaylist.indices) {
            promoteNext()
        } else {
            advanceWithoutGapless()
        }
        invalidateState()
    }

    /** La siguiente pista ya está sonando en el mixer: pasa a ser la actual. */
    private fun promoteNext() {
        val old = currentHandle
        currentHandle = nextHandle
        currentIndex = nextSourceIndex
        nextHandle = 0
        nextSourceIndex = C.INDEX_UNSET
        nextMediaId = null
        posSyncHandle = 0 // el sync pertenecía a la fuente anterior (se libera abajo)
        detachSource(old)

        currentDurationMs = lengthMsOf(currentHandle)
        currentPositionMs = max(0L, nativePositionMs(currentHandle))
        currentPlaybackState = Player.STATE_READY
        armGapless()
    }

    /**
     * Respaldo cuando no hubo gapless (duración desconocida, siguiente que no
     * abrió, etc.): abre la siguiente pista abrible y la arranca de inmediato.
     * Los archivos ilegibles se saltan; solo se detiene al agotar la cola.
     */
    private fun advanceWithoutGapless() {
        val first = resolveNextIndex(currentIndex)
        if (first == null) {
            finishQueue()
            return
        }

        val old = currentHandle
        val limit = if (currentRepeatMode == Player.REPEAT_MODE_ONE) 1 else currentPlaylist.size
        var candidate: Int? = first
        var attempts = 0
        while (attempts < limit) {
            val index = candidate ?: break
            val handle = createSource(index, attach = true)
            if (handle != 0) {
                detachSource(old)
                posSyncHandle = 0
                currentHandle = handle
                currentIndex = index
                currentDurationMs = lengthMsOf(handle)
                currentPositionMs = 0L
                currentPlaybackState = Player.STATE_READY
                armGapless()
                if (currentPlayWhenReady) playInternal()
                return
            }
            Log.w(TAG, "Pista ilegible en índice $index, se salta")
            attempts++
            candidate = resolveNextIndex(index)
        }
        finishQueue()
    }

    /** Fin real de la cola (REPEAT_OFF) o ninguna pista restante abrible. */
    private fun finishQueue() {
        cancelPendingNext()
        disarmGaplessSync()
        detachSource(currentHandle)
        currentHandle = 0
        currentPlaybackState = Player.STATE_ENDED
        currentPlayWhenReady = false
        playWhenReadyReason = Player.PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM
        if (mixerHandle != 0) BASS.BASS_ChannelPause(mixerHandle)
    }

    /** BASS_SYNC_POS: faltan [GAPLESS_SCHEDULE_MS] para el final. */
    private fun onGaplessPoint(source: Int) {
        if (released || source != currentHandle) return
        posSyncHandle = 0
        scheduleNextGapless()
    }

    /** BASS_SYNC_DEV_FAIL: falló el dispositivo de salida. */
    private fun onDeviceFailed() {
        if (released) return
        Log.w(TAG, "BASS_SYNC_DEV_FAIL: dispositivo de salida perdido")
        deviceNeedsRebuild = true
        if (currentPlayWhenReady) {
            // Evita que suene por el altavoz tras desconectar, p. ej., Bluetooth.
            currentPlayWhenReady = false
            playWhenReadyReason = Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_BECOMING_NOISY
            pauseInternal()
        }
        invalidateState()
    }

    /** Reconstruye BASS + mixer y recoloca la pista actual donde estaba. */
    private fun rebuildEngine() {
        Log.w(TAG, "Reconstruyendo el engine de BASS")
        refreshPositionFromNative()
        val resumeMs = currentPositionMs
        val hadSource = currentHandle != 0

        cancelPendingNext()
        disarmGaplessSync()
        releaseCurrent()
        if (mixerHandle != 0) {
            BASS.BASS_StreamFree(mixerHandle)
            mixerHandle = 0
        }
        BASS.BASS_Free()
        bassInitialized = false
        deviceNeedsRebuild = false

        configureLowLatency()
        bassInitialized = initBassWithFallback()
        if (bassInitialized) createMixer()

        if (mixerHandle != 0 && hadSource && openFrom(currentIndex)) {
            positionSource(resumeMs)
            armGapless()
        }
    }

    // =========================================================================
    // Gapless
    // =========================================================================

    /**
     * Registra un sync de posición a [GAPLESS_SCHEDULE_MS] del final de la
     * pista actual. Si ya estamos dentro de esa ventana, encola ya.
     */
    private fun armGapless() {
        disarmGaplessSync()
        if (released || currentHandle == 0 || mixerHandle == 0 || nextHandle != 0) return
        if (resolveNextIndex(currentIndex) == null) return

        val duration = currentDurationMs
        if (duration == C.TIME_UNSET) return // sin duración: lo cubre advanceWithoutGapless
        val position = nativePositionMs(currentHandle)
        if (position < 0L) return

        if (duration - position <= GAPLESS_SCHEDULE_MS) {
            scheduleNextGapless()
            return
        }

        val triggerBytes = BASS.BASS_ChannelSeconds2Bytes(
            currentHandle,
            (duration - GAPLESS_SCHEDULE_MS) / 1000.0
        )
        posSyncHandle = BASSmix.BASS_Mixer_ChannelSetSync(
            currentHandle,
            BASS.BASS_SYNC_POS or BASS.BASS_SYNC_MIXTIME or BASS.BASS_SYNC_ONETIME,
            triggerBytes,
            gaplessSyncProc,
            currentHandle
        )
        if (posSyncHandle == 0) {
            Log.w(TAG, "No se pudo registrar el sync gapless, error: ${BASS.BASS_ErrorGetCode()}")
        }
    }

    private fun disarmGaplessSync() {
        if (posSyncHandle != 0 && currentHandle != 0) {
            BASSmix.BASS_Mixer_ChannelRemoveSync(currentHandle, posSyncHandle)
        }
        posSyncHandle = 0
    }

    /**
     * Abre la siguiente pista y la añade al mixer con un start relativo en
     * bytes del mixer = lo que falta de la actual, calculado AHORA.
     */
    private fun scheduleNextGapless() {
        if (released || nextHandle != 0 || currentHandle == 0 || mixerHandle == 0) return
        val nextIndex = resolveNextIndex(currentIndex) ?: return

        val position = nativePositionMs(currentHandle)
        val duration = currentDurationMs
        val remainingMs = if (position >= 0L && duration != C.TIME_UNSET) {
            max(0L, duration - position)
        } else {
            0L
        }

        val handle = createSource(nextIndex, attach = false)
        if (handle == 0) {
            Log.w(TAG, "La siguiente pista no abre; lo resolverá advanceWithoutGapless")
            return
        }

        val startBytes = BASS.BASS_ChannelSeconds2Bytes(mixerHandle, remainingMs / 1000.0)
        attachSource(handle, startBytes)

        nextHandle = handle
        nextSourceIndex = nextIndex
        nextMediaId = currentPlaylist[nextIndex].mediaId
    }

    private fun cancelPendingNext() {
        if (nextHandle != 0) detachSource(nextHandle)
        nextHandle = 0
        nextSourceIndex = C.INDEX_UNSET
        nextMediaId = null
    }

    // =========================================================================
    // Fuentes (streams decodificadores dentro del mixer)
    // =========================================================================

    /** Abre el decoder de [index]; si [attach], lo añade ya al mixer. */
    private fun createSource(index: Int, attach: Boolean): Int {
        val path = currentPlaylist.getOrNull(index)?.localConfiguration?.uri?.path
        if (path.isNullOrEmpty()) return 0
        val handle = createDecoderStream(path)
        if (handle == 0) return 0
        if (attach) attachSource(handle)
        return handle
    }

    /** Añade la fuente al mixer y registra su BASS_SYNC_END (una sola vez). */
    private fun attachSource(handle: Int, startBytes: Long = 0L): Boolean {
        if (mixerHandle == 0) return false
        val added = if (startBytes > 0L) {
            BASSmix.BASS_Mixer_StreamAddChannelEx(mixerHandle, handle, 0, startBytes, 0L)
        } else {
            BASSmix.BASS_Mixer_StreamAddChannel(mixerHandle, handle, 0)
        }
        if (!added) {
            Log.e(TAG, "No se pudo añadir la fuente al mixer, error: ${BASS.BASS_ErrorGetCode()}")
            return false
        }
        val sync = BASSmix.BASS_Mixer_ChannelSetSync(
            handle,
            BASS.BASS_SYNC_END or BASS.BASS_SYNC_ONETIME,
            0L,
            endSyncProc,
            handle
        )
        if (sync == 0) {
            Log.w(TAG, "No se pudo registrar BASS_SYNC_END, error: ${BASS.BASS_ErrorGetCode()}")
        }
        return true
    }

    private fun detachSource(handle: Int) {
        if (handle == 0) return
        BASSmix.BASS_Mixer_ChannelRemove(handle)
        BASS.BASS_StreamFree(handle)
    }

    private fun releaseCurrent() {
        detachSource(currentHandle)
        currentHandle = 0
        posSyncHandle = 0
        cancelPendingNext()
    }

    /** Posición en ms de una fuente dentro del mixer, o -1 si no está disponible. */
    private fun nativePositionMs(source: Int): Long {
        if (source == 0 || mixerHandle == 0) return -1L
        val bytes = BASSmix.BASS_Mixer_ChannelGetPosition(source, BASS.BASS_POS_BYTE)
        if (bytes < 0L) return -1L
        val seconds = BASS.BASS_ChannelBytes2Seconds(source, bytes)
        if (seconds < 0.0) return -1L
        return (seconds * 1000.0).toLong()
    }

    private fun lengthMsOf(handle: Int): Long {
        val bytes = BASS.BASS_ChannelGetLength(handle, BASS.BASS_POS_BYTE)
        if (bytes < 0L) return C.TIME_UNSET
        val ms = (BASS.BASS_ChannelBytes2Seconds(handle, bytes) * 1000.0).toLong()
        return if (ms < 0L) C.TIME_UNSET else ms
    }

    // =========================================================================
    // Decodificadores
    // =========================================================================

    /**
     * Abre el archivo con el wrapper adecuado según extensión (y, para .ogg,
     * según el contenido real). Si el primero falla se prueban alternativas
     * (p. ej. ALAC dentro de .m4a, Opus dentro de .ogg).
     */
    private fun createDecoderStream(path: String): Int {
        val lower = path.lowercase()
        val order: List<String> = when {
            lower.endsWith(".opus") -> listOf("opus", "other")
            lower.endsWith(".flac") -> listOf("flac", "other")
            lower.endsWith(".ogg") || lower.endsWith(".oga") -> when (detectOggFormat(path)) {
                "opus" -> listOf("opus", "other", "flac")
                "flac" -> listOf("flac", "other", "opus")
                else -> listOf("other", "opus", "flac")
            }
            lower.endsWith(".m4a") || lower.endsWith(".mp4") -> listOf("aac", "alac", "other")
            lower.endsWith(".aac") -> listOf("aac", "other")
            lower.endsWith(".alac") -> listOf("alac", "aac")
            lower.endsWith(".ape") -> listOf("ape")
            lower.endsWith(".wv") -> listOf("wv")
            lower.endsWith(".dsf") || lower.endsWith(".dff") -> listOf("dsd")
            else -> listOf("other")
        }

        for (format in order) {
            val handle = openWith(format, path)
            if (handle != 0) return handle
        }
        Log.w(TAG, "BASS no pudo abrir $path (error ${BASS.BASS_ErrorGetCode()})")
        return 0
    }

    private fun openWith(format: String, path: String): Int {
        val flags = BASS.BASS_STREAM_DECODE
        return when (format) {
            "opus" -> BASSOPUS.BASS_OPUS_StreamCreateFile(path, 0, 0, flags)
            "flac" -> BASSFLAC.BASS_FLAC_StreamCreateFile(path, 0, 0, flags)
            "aac" -> BASS_AAC.BASS_AAC_StreamCreateFile(path, 0, 0, flags)
            "alac" -> BASSALAC.BASS_ALAC_StreamCreateFile(path, 0, 0, flags)
            "ape" -> BASSAPE.BASS_APE_StreamCreateFile(path, 0, 0, flags)
            "wv" -> BASSWV.BASS_WV_StreamCreateFile(path, 0, 0, flags)
            "dsd" -> BASSDSD.BASS_DSD_StreamCreateFile(path, 0, 0, flags, DSD_FREQ)
            else -> BASS.BASS_StreamCreateFile(path, 0, 0, flags)
        }
    }

    /**
     * Detecta el códec dentro de un contenedor Ogg. El paquete de
     * identificación empieza tras la cabecera de página: 27 bytes + tabla de
     * segmentos (byte 26 = nº de segmentos).
     *
     * @return "opus", "flac", "vorbis" o "unknown".
     */
    private fun detectOggFormat(path: String): String {
        return try {
            java.io.RandomAccessFile(path, "r").use { file ->
                val header = ByteArray(OGG_PROBE_BYTES)
                val read = file.read(header)
                val isOgg = read >= 28 &&
                    header[0] == 'O'.code.toByte() && header[1] == 'g'.code.toByte() &&
                    header[2] == 'g'.code.toByte() && header[3] == 'S'.code.toByte()
                if (!isOgg) return@use "unknown"

                val offset = 27 + (header[26].toInt() and 0xFF)
                when {
                    matchesAt(header, read, offset, OPUS_MAGIC) -> "opus"
                    matchesAt(header, read, offset, FLAC_MAGIC) -> "flac"
                    matchesAt(header, read, offset, VORBIS_MAGIC) -> "vorbis"
                    else -> "unknown"
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error detectando Ogg en $path", e)
            "unknown"
        }
    }

    private fun matchesAt(buffer: ByteArray, length: Int, offset: Int, magic: ByteArray): Boolean {
        if (offset + magic.size > length) return false
        for (i in magic.indices) {
            if (buffer[offset + i] != magic[i]) return false
        }
        return true
    }

    // =========================================================================
    // Constantes
    // =========================================================================

    companion object {
        private const val TAG = "BassPlayerAdapter"

        /** Identificador de la cola global de biblioteca. */
        const val QUEUE_LIBRARY = "library"

        /** Cola de TracksScreen ordenada por fecha de agregada descendente. */
        const val QUEUE_TRACKS_BY_DATE = "tracksByDate"

        /** Cola de resultados de búsqueda. */
        const val QUEUE_SEARCH = "search"

        /** Cola de canciones recientemente reproducidas. */
        const val QUEUE_RECENTLY_PLAYED = "recentlyPlayed"

        /** Clave en MediaMetadata.extras del primer ítem con el queueId. */
        const val EXTRA_QUEUE_ID = "twed_queue_id"

        private const val DEFAULT_SAMPLE_RATE = 44100

        /** Antelación con la que se encola la siguiente pista (gapless). */
        private const val GAPLESS_SCHEDULE_MS = 2000L

        private const val OUTPUT_BUFFER_MS = 100
        private const val UPDATE_PERIOD_MS = 20

        /** Volumen del mixer durante el ducking de audio focus. */
        private const val DUCK_VOLUME = 0.2f

        /** Frecuencia de conversión DSD → PCM (Hz). */
        private const val DSD_FREQ = 88200

        /** Bytes a leer para identificar el códec dentro de un .ogg. */
        private const val OGG_PROBE_BYTES = 512

        private val OPUS_MAGIC = "OpusHead".toByteArray(Charsets.US_ASCII)
        private val FLAC_MAGIC = byteArrayOf(0x7F) + "FLAC".toByteArray(Charsets.US_ASCII)
        private val VORBIS_MAGIC = byteArrayOf(0x01) + "vorbis".toByteArray(Charsets.US_ASCII)
    }
}
