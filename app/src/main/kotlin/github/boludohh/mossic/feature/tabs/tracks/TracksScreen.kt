package github.boludohh.mossic.feature.tabs.tracks

import github.boludohh.mossic.core.designsystem.theme.TwedTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import github.boludohh.mossic.R
import github.boludohh.mossic.core.designsystem.components.TrackRow
import github.boludohh.mossic.core.designsystem.theme.screenTitle
import androidx.lifecycle.viewmodel.compose.viewModel
/**
 * Pantalla de pistas de TwedMusic.
 *
 * Muestra la lista completa de canciones escaneadas ordenadas por fecha
 * de agregada descendente (las más recientes primero). Al tocar una
 * canción inicia la reproducción vía [PlaybackController] conectado al
 * PlaybackService, construyendo la cola con queueId QUEUE_TRACKS_BY_DATE
 * para que el orden de reproducción respete el orden visual.
 *
 * **Indicador de pista actual**: cada [TrackRow] recibe un booleano
 * [TrackRow.isCurrentTrack] que indica si esa canción es la que está
 * sonando ahora en el reproductor. El indicador se actualiza en tiempo
 * real mediante el Flow `currentMediaId` de [PlaybackController],
 * respondiendo a cambios de pista desde cualquier fuente (taps en otras
 * filas, transiciones automáticas, controles externos).
 *
 * **Efecto fade superior condicional**: se dibuja un gradiente vertical
 * en el tope del área de scroll (de color de fondo opaco a transparente
 * hacia abajo), pero SOLO cuando el usuario hace scroll. En reposo
 * (lista arriba, sin scroll) el fade está apagado (alfa 0), por lo que
 * no afecta al texto de conteo ni a la primera pista. Apenas se detecta
 * scroll, el fade se enciende progresivamente (0 → 1) hasta alcanzar
 * su intensidad máxima tras 48dp de recorrido. Permanece activo mientras
 * el usuario esté dentro de la lista, y se apaga automáticamente al
 * volver al inicio (primera pista visible con offset 0). El viewport
 * del scroll comienza en 43dp bajo la barra de estado (base de glifos
 * 35dp + 8dp de respiro, definido en MainScreen), por lo que ningún
 * contenido pasa detrás de los iconos.
 *
 * **Título, conteo y filas de pistas dentro del scroll**: los tres
 * forman parte del LazyColumn, por lo que suben juntos con las
 * canciones al hacer scroll. Los iconos de la barra superior
 * (TopActionBar) permanecen fijos en MainScreen.
 *
 * **Carátulas vía Coil**: cada fila ([TrackRow]) muestra la carátula
 * que TagLib extrajo durante el escaneo y que [github.boludohh.mossic.core.data.repository.CoverRepository]
 * guardó en disco. Si una canción no tiene carátula, se muestra un
 * placeholder con icono de nota musical. Las carátulas nunca se cruzan
 * entre canciones gracias al key estable del LazyColumn y al cacheo de
 * Coil por ruta de archivo.
 *
 * **Estado en el ViewModel**. La lista ordenada, la pista actual y la
 * reproducción vienen de [TracksViewModel]. El CoverRepository es el
 * singleton de Hilt, compartido con el servicio de reproducción.
 *
 * **Esta pantalla no realiza extracción de portadas.**
 * La extracción ya se hizo durante el escaneo en [AudioRepository].
 */
@Composable
fun TracksScreen(
    modifier: Modifier = Modifier,
    viewModel: TracksViewModel = viewModel()
) {
    // Canciones ya ordenadas por fecha de agregada (más recientes primero)
    val sortedSongs by viewModel.songs.collectAsState()
    val screenTitleColor = TwedTheme.colors.text.primary
    val tracksCountTextColor = TwedTheme.colors.text.secondary
    val backgroundColor = TwedTheme.colors.bg
    val listState = rememberLazyListState()

    // Flow reactivo del controller: mediaId de la pista actualmente en reproducción
    val currentPlayingMediaId by viewModel.currentMediaId.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
        ) {
            // Header con título de pestaña y conteo de pistas como primer item del scroll.
            // Suben juntos con las canciones al hacer scroll.
            // Geometría óptica (bajo la barra de estado):
            // - Base de iconos: 35dp
            // - Título: 35 + 20 = 55dp (compensando ~4dp de leading de fuente 36sp)
            // - Viewport del scroll: 43dp (definido en MainScreen)
            // - Padding top del título: 51dp (43 viewport + 8 inset; MainScreen top=0) (compensación óptica)
            // - Conteo: 8dp debajo del título
            // - Lista: 24dp debajo del conteo
            // - start = 24dp: alineado con el glifo del icono de menú
            //   (15dp del Row + 9dp de centrado del glifo de 26dp en área de 44dp)
            item(key = "tracks_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, top = 51.dp, end = 15.dp)
                ) {
                    // Título de pestaña
                    Text(
                        text = stringResource(R.string.tracks_screen_placeholder),
                        style = screenTitle(),
                        color = screenTitleColor,
                        textAlign = TextAlign.Start
                    )

                    // Conteo de pistas (8dp debajo del título)
                    Text(
                        text = stringResource(R.string.main_songs_count, sortedSongs.size),
                        style = MaterialTheme.typography.bodyLarge,
                        color = tracksCountTextColor,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                    )
                }
            }

            // Lista de pistas con contenedores individuales y carátulas vía Coil.
            // key = song.id garantiza identidad estable de cada fila, evitando
            // que Coil mezcle carátulas al reciclar filas durante el scroll.
            itemsIndexed(
                items = sortedSongs,
                key = { _, song -> song.id }
            ) { _, song ->
                // Archivo de portada en disco (síncrono, sin extracción bajo demanda).
                // null si la canción no tiene portada extraída por TagLib.
                // Ahora usa el caché de coverFile() de CoverRepository para evitar
                // stats de disco repetidos al recomponer filas visibles.
                val coverFile = remember(song.path) {
                    viewModel.coverFile(song.path)
                }

                // ¿Esta canción es la que está sonando ahora?
                // Comparación por mediaId (estable, no depende del orden visual).
                val isCurrentTrack = song.id.toString() == currentPlayingMediaId

                TrackRow(
                    song = song,
                    coverFile = coverFile,
                    isCurrentTrack = isCurrentTrack,
                    onClick = { viewModel.onSongClick(song) },
                    onMoreClick = {
                        // TODO: futuro menú de opciones de la pista
                        // (añadir a playlist, compartir, detalles, etc.).
                        // Por ahora el icono es solo visual.
                    }
                )
            }
        }
    }
}