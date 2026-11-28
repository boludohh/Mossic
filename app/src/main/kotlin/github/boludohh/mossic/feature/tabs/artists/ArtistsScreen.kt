package github.boludohh.mossic.feature.tabs.artists

import github.boludohh.mossic.core.designsystem.theme.TwedTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import github.boludohh.mossic.R
import github.boludohh.mossic.feature.tabs.artists.components.ArtistCircle
import github.boludohh.mossic.core.designsystem.theme.screenTitle
import androidx.lifecycle.viewmodel.compose.viewModel
/**
 * Pantalla de artistas de TwedMusic.
 *
 * Muestra un grid de 2 columnas con círculos de 160dp (con la carátula
 * real del artista cuando el pipeline de enriquecido la resolvió, o
 * placeholder mientras tanto) y el nombre del artista debajo. El
 * header (título + conteo) forma parte del scroll junto con los círculos.
 *
 * **Enriquecido remoto (MusicBrainz → Fanart.tv → Room → disco → Coil)**:
 * al entrar a la pestaña, un [LaunchedEffect] dispara
 * [github.boludohh.mossic.core.data.repository.ArtistImageRepository.enrichArtists]
 * con los nombres distintos de artista. El repositorio es cache-first
 * (no repite peticiones ya resueltas) y secuencial con ~1.1s entre
 * llamadas (rate limit de MusicBrainz). Las imágenes resueltas llegan
 * a las celdas reactivamente vía [github.boludohh.mossic.core.data.repository.ArtistImageRepository.artistImages].
 *
 * **Componente separado**: cada celda del grid se renderiza con
 * [ArtistCircle] (archivo independiente en `artists/components/`),
 * que concentra la geometría del círculo y recibe el [java.io.File]
 * de imagen cuando existe. Esta pantalla se reserva para la
 * orquestación: datos, enriquecido, header, fade y grid.
 *
 * **Efecto fade superior condicional**: se dibuja un gradiente vertical
 * en el tope del área de scroll (de color de fondo opaco a transparente
 * hacia abajo), pero SOLO cuando el usuario hace scroll. En reposo
 * (lista arriba, sin scroll) el fade está apagado (alfa 0), por lo que
 * no afecta al texto de conteo ni al primer círculo. Apenas se detecta
 * scroll, el fade se enciende progresivamente (0 → 1) hasta alcanzar
 * su intensidad máxima tras 48dp de recorrido.
 *
 * **Geometría óptica idéntica a TracksScreen**: el título y el conteo
 * usan los mismos paddings (start=24dp, top=8dp, end=15dp) y separaciones
 * (8dp entre título y conteo, 24dp entre conteo y primer círculo) que
 * en la pantalla de pistas, garantizando alineación visual consistente
 * entre pestañas.
 *
 * @param modifier Modificador de Compose opcional.
 */
@Composable
fun ArtistsScreen(
    modifier: Modifier = Modifier,
    viewModel: ArtistsViewModel = viewModel()
) {
    // Artistas únicos ordenados y mapa de imágenes: vienen del ViewModel
    val artists by viewModel.artists.collectAsState()
    val artistImages by viewModel.artistImages.collectAsState()
    val screenTitleColor = TwedTheme.colors.text.primary
    val tracksCountTextColor = TwedTheme.colors.text.secondary
    val backgroundColor = TwedTheme.colors.bg
    val gridState = rememberLazyGridState()
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            state = gridState,
            modifier = Modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header con título de pestaña y conteo de artistas como primer item del scroll.
            // Suben juntos con los círculos al hacer scroll.
            // Geometría óptica (bajo la barra de estado):
            // - Base de iconos: 35dp
            // - Título: 35 + 20 = 55dp (compensando ~4dp de leading de fuente 36sp)
            // - Viewport del scroll: 43dp (definido en MainScreen)
            // - Padding top del título: 55 - 43 - 4 = 8dp (compensación óptica)
            // - Conteo: 8dp debajo del título
            // - Lista: 24dp debajo del conteo
            // - start = 24dp: alineado con el glifo del icono de menú
            //   (12dp del contentPadding del grid + 12dp propios = 24dp)
            item(
                key = "artists_header",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, top = 51.dp, end = 3.dp, bottom = 24.dp)
                ) {
                    // Título de pestaña
                    Text(
                        text = stringResource(R.string.artists_screen_placeholder),
                        style = screenTitle(),
                        color = screenTitleColor,
                        textAlign = TextAlign.Start
                    )

                    // Conteo de artistas (8dp debajo del título)
                    Text(
                        text = stringResource(R.string.main_artists_count, artists.size),
                        style = MaterialTheme.typography.bodyLarge,
                        color = tracksCountTextColor,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            // Grid de artistas: cada celda delega su visual en ArtistCircle
            items(
                items = artists,
                key = { artistName -> artistName }
            ) { artistName ->
                ArtistCircle(
                    artistName = artistName,
                    imageFile = artistImages[artistName]
                )
            }
        }
    }
}