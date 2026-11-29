package github.boludohh.mossic.core.designsystem.components

import github.boludohh.mossic.core.designsystem.theme.MossicTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.size.Size as CoilSize
import github.boludohh.mossic.R
import github.boludohh.mossic.core.model.Song
import java.io.File

/** Thickness of the left vertical bar for the current track indicator. */
private val CurrentTrackAccentWidth = 3.dp

/**
 * Individual track row for playback lists.
 *
 * Renders a 64dp tall full-width row (edge to edge), with touch area
 * across the entire surface to start playback when tapping any part
 * of the row.
 *
 * ## Visual composition
 * - **Cover art** (left, 52×52dp, 8dp corners): loaded via Coil from
 *   the cover file extracted by TagLib during scanning. If the song
 *   has no cover, a placeholder with `surfaceVariant` background and
 *   the [R.drawable.ic_music_note_filled] icon centered (26dp) is shown.
 * - **Texts** (center): title (16sp) at 10dp from the top of the
 *   container, artist (13sp) 4dp below the title. Both with visual
 *   truncation with "..." if they exceed the 15dp limit before the
 *   duration text (visual only, the actual song data is never modified).
 * - **Duration** (right, 13sp): actual track duration in mm:ss format
 *   (or h:mm:ss), vertically centered.
 * - **More vert icon** (far right): 24dp glyph inside a 44×64dp touch
 *   area located 15dp from the right edge (same margin as the search
 *   icon in TopActionBar). Vertically centered by construction: 20dp
 *   optical padding top and bottom (20 + 24 + 20 = 64dp). With
 *   independent [onMoreClick] callback from the row's playback tap.
 *
 * ## Current track indicator
 * When [isCurrentTrack] is true, a left vertical bar of
 * [CurrentTrackAccentWidth] (3dp) is drawn along the full height of
 * the row, as a purely visual overlay (does not alter the layout or
 * displace cover art or texts). The color comes from
 * [MossicTheme.colors.border.active] (maximum contrast of the active
 * theme). The actual container is NOT modified: it remains 64dp tall
 * and full-width. The indicator updates reactively according to the
 * player state (not according to user taps), so repeatedly tapping
 * the same track does not cause flickering.
 *
 * ## No Material ripple
 * The ripple effect on tap is disabled across the entire row and the
 * more vert button, using `indication = null` with a custom
 * InteractionSource. The click remains functional but without visual
 * touch feedback.
 *
 * ## Cover art memory optimization
 * The cover art is loaded via [ImageRequest] with a fixed 52dp size
 * (converted to pixels according to screen density). Coil performs
 * downsampling during decode (inSampleSize) instead of loading the
 * full image and scaling it, drastically reducing the memory peak
 * when scrolling long lists. The visual result is identical (the
 * cover art is already rendered at 52×52dp).
 *
 * ## Optical separations
 * - Cover art to left edge: 24dp (same as the tab title and count margin).
 * - Cover art to texts: 16dp.
 * - Texts to duration: 15dp (truncation limit with ellipsis).
 * - Duration to more vert glyph: 16dp (6dp separator + 10dp centering
 *   of the 24dp glyph within its 44dp touch area).
 * - Title to container top: 10dp.
 * - Title-artist vertical separation: 4dp.
 * - Row-to-row vertical separation: 0dp (rows touch each other).
 *
 * ## Cover art integrity guarantee
 * The cover file comes from [github.boludohh.mossic.core.data.repository.CoverRepository],
 * which saves each cover with name = MD5(song path) + extension.
 * Coil caches by file path, and the LazyColumn containing these rows
 * uses `key = song.id`, so cover arts never cross between different
 * songs even when the user scrolls fast.
 *
 * @param song Song to render (domain model).
 * @param coverFile Cover file on disk (null if the song has no extracted cover).
 * @param isCurrentTrack true if this song is currently playing in the
 *                       player. Draws the left vertical accent bar.
 * @param onClick Callback invoked when tapping any part of the row.
 *                The playback logic lives in the parent screen.
 * @param onMoreClick Callback invoked when tapping the more vert icon.
 *                    No associated functionality yet (future track
 *                    options menu).
 */
@Composable
fun TrackRow(
    song: Song,
    coverFile: File?,
    isCurrentTrack: Boolean,
    onClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    val titleColor = MossicTheme.colors.text.primary
    val subtitleColor = MossicTheme.colors.text.secondary
    val metaColor = MossicTheme.colors.text.tertiary
    val placeholderBg = MossicTheme.colors.surface
    val placeholderIconColor = MossicTheme.colors.icon.deco.surface
    val currentTrackAccentColor = MossicTheme.colors.border.active.surface
    val density = LocalDensity.current

    // Custom InteractionSource to disable Material ripple
    val rowInteractionSource = remember { MutableInteractionSource() }

    // Row background: always the theme background color. The current
    // track indicator is the left vertical bar drawn in drawWithContent
    // (purely visual overlay).
    val rowBackground = MossicTheme.colors.bg

    // Thumbnail size in pixels for Coil.
    // Coil performs downsampling during decode (inSampleSize) instead
    // of loading the full image, reducing the memory peak when scrolling.
    // The visual result is identical.
    // density.density is the screen density float (e.g., 2.0 for xxhdpi).
    val thumbnailPx = (52 * density.density).toInt()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(rowBackground)
            // Left vertical bar: current track indicator.
            // Drawn AFTER the content; does not displace layout.
            .drawWithContent {
                drawContent()
                if (isCurrentTrack) {
                    val barWidthPx = CurrentTrackAccentWidth.toPx()
                    drawRect(
                        color = currentTrackAccentColor,
                        topLeft = Offset(0f, 0f),
                        size = Size(barWidthPx, size.height)
                    )
                }
            }
            .clickable(
                interactionSource = rowInteractionSource,
                indication = null,
                onClick = onClick
            )
            .padding(end = 15.dp) // Right margin of the more vert touch area
    ) {
        // Cover art (or placeholder if there is no cover).
        // The cover art is vertically centered within the container:
        // (64dp - 52dp) / 2 = 6dp top/bottom padding.
        Box(
            modifier = Modifier
                .padding(start = 24.dp, top = 6.dp, bottom = 6.dp)
                .size(52.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(placeholderBg),
            contentAlignment = Alignment.Center
        ) {
            // Placeholder icon (always drawn underneath)
            Icon(
                painter = painterResource(id = R.drawable.ic_music_note_filled),
                contentDescription = null,
                tint = placeholderIconColor,
                modifier = Modifier.size(26.dp)
            )

            // Cover art on top of the placeholder (only if it exists).
            // ImageRequest with fixed size so Coil performs downsampling
            // during decode, reducing memory.
            if (coverFile != null) {
                val request = ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                    .data(coverFile)
                    .size(CoilSize(thumbnailPx, thumbnailPx))
                    .build()
                AsyncImage(
                    model = request,
                    contentDescription = song.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().fillMaxHeight()
                )
            }
        }

        // Text block: title at 10dp from the top, artist 4dp below.
        // weight(1f) limits the available width: if the title or
        // artist exceed the 15dp limit before the duration, they are
        // visually truncated with "..." (TextOverflow.Ellipsis).
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(start = 16.dp, end = 15.dp, top = 10.dp, bottom = 10.dp)
        ) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.bodyLarge,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = song.artist,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.sp,
                    lineHeight = 16.sp
                ),
                color = subtitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Actual track duration, vertically centered
        Text(
            text = formatDuration(song.duration),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.sp,
                lineHeight = 16.sp
            ),
            color = metaColor,
            maxLines = 1,
            modifier = Modifier.align(Alignment.CenterVertically)
        )

        // Separator: 6dp + 10dp centering of the glyph in its touch
        // area = 16dp optical between the duration and the more vert glyph.
        Spacer(modifier = Modifier.width(6.dp))

        // Custom InteractionSource for more vert (no ripple)
        val moreInteractionSource = remember { MutableInteractionSource() }

        // More vert icon: 44×64dp touch area (full container height),
        // with 20dp optical vertical padding top and bottom to center
        // the 24dp glyph by construction (20 + 24 + 20 = 64dp). The
        // horizontal center of the glyph is at 37dp from the right
        // edge of the container, aligned with the TopActionBar search
        // icon. The clickable consumes the event before it reaches the
        // Row, so the tap on more vert does not trigger the row's
        // playback.
        Box(
            modifier = Modifier
                .width(44.dp)
                .fillMaxHeight()
                .clickable(
                    interactionSource = moreInteractionSource,
                    indication = null,
                    onClick = onMoreClick
                )
                .padding(vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_more_vert),
                contentDescription = stringResource(R.string.cd_more_options),
                tint = MossicTheme.colors.icon.inactive.bg,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/**
 * Formats a duration in milliseconds as visual mm:ss text (or h:mm:ss
 * if it exceeds one hour). It is only for presentation: it does not
 * modify the actual song data.
 */
private fun formatDuration(durationMs: Long): String {
    val totalSeconds = (durationMs / 1000).coerceAtLeast(0L)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    val mm = minutes.toString().padStart(2, '0')
    val ss = seconds.toString().padStart(2, '0')
    return if (hours > 0) "$hours:$mm:$ss" else "$minutes:$ss"
}