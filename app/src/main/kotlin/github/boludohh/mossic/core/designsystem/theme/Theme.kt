package github.boludohh.mossic.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember

// =========================================================================
// CompositionLocals del tema
// =========================================================================
//
// Los colores semánticos de TwedMusic se leen con `TwedTheme.colors`
// (ver TwedColors.kt). Aquí solo viven los locals que no son colores.

/**
 * Modo de tema (Light, Dark o Night) de la composición actual.
 *
 * Durante la animación de cambio de tema conviven dos composiciones con
 * temas distintos (la actual y la que se revela), y cada una ve su
 * propio valor. El botón de tema lo usa para mostrar el icono que
 * corresponde al tema de la capa donde se dibuja.
 */
val LocalThemeMode = compositionLocalOf { ThemeMode.LIGHT }

/**
 * Familia de fuentes activa según el idioma actual.
 * IBM Plex Sans para idiomas no árabes; IBM Plex Sans Arabic para árabe.
 */
val LocalAppFontFamily = compositionLocalOf { IBMPlexSansFamily }

// =========================================================================
// Esquema de color Material3
// =========================================================================
//
// Mapeo de los tokens semánticos a los slots de Material3 para que los
// componentes de Material (Slider, Switch, TextField, BottomSheet, etc.)
// usen la misma paleta sin configuración adicional.
//
// Decisiones clave:
// - `primary`/`onPrimary` = action.bg / action.on (acción principal
//   invertida, sin color de acento propio).
// - `background` y `surface` = bg; `surfaceVariant` = surface (las
//   tarjetas); los `surfaceContainer*` recorren e1..e3 para que
//   diálogos, menús y hojas no caigan en los grises con tinte de
//   Material por defecto.
// - `tertiary` = success.fg y `error` = error.fg: sirven como color de
//   texto/icono sobre cualquier capa. Su `on*` es el fondo del tema.
// - `outline`/`outlineVariant` = bordes decorativos de surface y e1.
// - `inverseSurface`/`inverseOnSurface` = texto principal / texto
//   inverso (snackbars invertidos).

private fun TwedColors.toMaterialColorScheme(isLight: Boolean): ColorScheme {
    val base = if (isLight) lightColorScheme() else darkColorScheme()
    return base.copy(
        primary = action.bg,
        onPrimary = action.on,
        primaryContainer = e1,
        onPrimaryContainer = text.primary,
        inversePrimary = action.on,
        secondary = text.secondary,
        onSecondary = bg,
        secondaryContainer = e1,
        onSecondaryContainer = text.primary,
        tertiary = success.fg,
        onTertiary = bg,
        tertiaryContainer = success.container,
        onTertiaryContainer = success.onContainer,
        error = error.fg,
        onError = bg,
        errorContainer = error.container,
        onErrorContainer = error.onContainer,
        background = bg,
        onBackground = text.primary,
        surface = bg,
        onSurface = text.primary,
        surfaceVariant = surface,
        onSurfaceVariant = text.secondary,
        surfaceTint = action.bg,
        inverseSurface = text.primary,
        inverseOnSurface = text.inverse,
        outline = border.deco.surface,
        outlineVariant = border.deco.e1,
        scrim = state.scrim,
        surfaceDim = bg,
        surfaceBright = e2,
        surfaceContainerLowest = bg,
        surfaceContainerLow = surface,
        surfaceContainer = e1,
        surfaceContainerHigh = e2,
        surfaceContainerHighest = e3
    )
}

// =========================================================================
// Tema principal de TwedMusic
// =========================================================================

/**
 * Tema principal de TwedMusic.
 *
 * Aplica la paleta del [themeMode] indicado (Light, Dark o Night). Los
 * colores dinámicos del sistema quedan deliberadamente desactivados:
 * TwedMusic siempre usa sus propios colores definidos para cada tema.
 *
 * Provee:
 * - [LocalTwedColors] (acceso con `TwedTheme.colors`): los tokens
 *   semánticos del tema.
 * - [LocalThemeMode]: el modo de tema de esta composición.
 * - El `MaterialTheme` con el esquema de color mapeado desde los tokens
 *   y la tipografía construida con [LocalAppFontFamily], provista por
 *   ThemeSwitcherHost según el idioma activo (IBM Plex Sans o IBM Plex
 *   Sans Arabic).
 */
@Composable
fun TwedMusicTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val twedColors = when (themeMode) {
        ThemeMode.LIGHT -> LightTwedColors
        ThemeMode.DARK -> DarkTwedColors
        ThemeMode.NIGHT -> NightTwedColors
    }
    val colorScheme = remember(themeMode) {
        twedColors.toMaterialColorScheme(isLight = themeMode == ThemeMode.LIGHT)
    }

    // Construir tipografía usando la familia provista por LocalAppFontFamily
    val typography = buildTypography(LocalAppFontFamily.current)

    CompositionLocalProvider(
        LocalThemeMode provides themeMode,
        LocalTwedColors provides twedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
