package github.boludohh.mossic.feature.tabs.home.components

import github.boludohh.mossic.core.designsystem.theme.TwedTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import github.boludohh.mossic.R
/**
 * Botón grande "Reproducir todo aleatoriamente" con icono shuffle
 * circular y contador de canciones de la biblioteca.
 *
 * @param countText Texto formateado del conteo (ej. "1.248 canciones").
 * @param titleText Título del botón.
 * @param onClick Callback al tocar el botón.
 */
@Composable
fun ShuffleAllButton(
    countText: String,
    titleText: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val surfaceL1 = TwedTheme.colors.surface
    val surfaceL2 = TwedTheme.colors.e1
    val titleColor = TwedTheme.colors.text.primary
    val subtitleColor = TwedTheme.colors.text.secondary
    val functionalIconColor = TwedTheme.colors.icon.active.surface

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(surfaceL1)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Icono shuffle circular
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(surfaceL2),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_shuffle),
                contentDescription = null,
                tint = functionalIconColor,
                modifier = Modifier.size(17.dp)
            )
        }

        // Texto
        Column(
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = titleText,
                style = MaterialTheme.typography.bodyMedium,
                color = titleColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = countText,
                style = MaterialTheme.typography.bodySmall,
                color = subtitleColor,
                fontWeight = FontWeight.Medium
            )
        }
    }
}