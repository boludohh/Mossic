package github.boludohh.mossic.feature.search

import github.boludohh.mossic.core.designsystem.theme.TwedTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import github.boludohh.mossic.R
import github.boludohh.mossic.core.designsystem.components.PlaylistRow
import github.boludohh.mossic.core.designsystem.components.TrackRow
import androidx.lifecycle.viewmodel.compose.viewModel
/**
 * Pantalla de búsqueda global de TwedMusic.
 *
 * Permite buscar canciones (por título, artista o álbum) y playlists
 * (por nombre) en tiempo real con debounce de 300ms.
 *
 * ## Comportamiento
 * - Campo de texto con debounce de 300ms: la búsqueda se ejecuta
 *   300ms después de que el usuario deja de escribir.
 * - Dos secciones de resultados:
 *   - **Canciones**: reutiliza [TrackRow] (mismo componente que
 *     TracksScreen). Al tocar una canción, se reproduce en la cola
 *     QUEUE_SEARCH (resultados de búsqueda en orden alfabético).
 *   - **Playlists**: reutiliza [PlaylistRow] (mismo componente que
 *     PlaylistScreen). Callbacks de navegación vacíos por ahora.
 * - Estado vacío cuando no hay resultados o cuando el campo está
 *   vacío (mensaje diferente en cada caso).
 * - Los resultados son reactivos: si la biblioteca cambia mientras
 *   el usuario está en esta pantalla, los resultados se actualizan
 *   automáticamente.
 *
 * ## Indicador de pista actual
 * Cada [TrackRow] recibe `isCurrentTrack` conectado al Flow
 * `currentMediaId` de [PlaybackController], por lo que el indicador
 * se actualiza en tiempo real incluso si la reproducción se inició
 * desde otra pantalla.
 *
 * @param onClose Callback invocado cuando el usuario cierra la
 *                pantalla de búsqueda.
 * @param modifier Modificador de Compose opcional.
 */
@Composable
fun SearchScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = viewModel()
) {
    val titleColor = TwedTheme.colors.text.primary
    val subtitleColor = TwedTheme.colors.text.secondary
    val backgroundColor = TwedTheme.colors.bg

    val currentPlayingMediaId by viewModel.currentMediaId.collectAsState()

    // Texto del campo y resultados (ya con debounce) vienen del ViewModel
    val query by viewModel.query.collectAsState()
    val state by viewModel.uiState.collectAsState()
    val songs = state.songs
    val playlists = state.playlists
    val debouncedQuery = state.debouncedQuery

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        // Campo de búsqueda
        OutlinedTextField(
            value = query,
            onValueChange = viewModel::onQueryChange,
            label = { Text(stringResource(R.string.search_hint)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Resultados o estado vacío
        if (debouncedQuery.isBlank()) {
            // Campo vacío: mensaje de instrucción
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.search_empty_query),
                    style = MaterialTheme.typography.bodyLarge,
                    color = subtitleColor,
                    textAlign = TextAlign.Center
                )
            }
        } else if (songs.isEmpty() && playlists.isEmpty()) {
            // Búsqueda sin resultados
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.search_no_results),
                    style = MaterialTheme.typography.bodyLarge,
                    color = subtitleColor,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // Hay resultados: lista scrolleable
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                // Sección de canciones
                if (songs.isNotEmpty()) {
                    item(key = "songs_header") {
                        Text(
                            text = stringResource(R.string.search_section_songs),
                            style = MaterialTheme.typography.titleMedium,
                            color = titleColor,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    items(
                        items = songs,
                        key = { "song-${it.id}" }
                    ) { song ->
                        val coverFile = viewModel.coverFile(song.path)
                        // ¿Esta canción es la que está sonando ahora?
                        val isCurrentTrack = song.id.toString() == currentPlayingMediaId

                        TrackRow(
                            song = song,
                            coverFile = coverFile,
                            isCurrentTrack = isCurrentTrack,
                            onClick = { viewModel.onSongClick(song, songs) },
                            onMoreClick = { /* TODO: menú contextual */ }
                        )
                    }

                    item(key = "songs-spacer") {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                // Sección de playlists
                if (playlists.isNotEmpty()) {
                    item(key = "playlists-header") {
                        Text(
                            text = stringResource(R.string.search_section_playlists),
                            style = MaterialTheme.typography.titleMedium,
                            color = titleColor,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    items(
                        items = playlists,
                        key = { "playlist-${it.id}" }
                    ) { playlist ->
                        PlaylistRow(playlist = playlist)
                    }
                }
            }
        }
    }
}