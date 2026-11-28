package github.boludohh.mossic.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

// =========================================================================
// Contrato de tokens semánticos de color (TwedColors)
// =========================================================================
//
// Este archivo define QUÉ significa cada token. Los valores hex de cada
// tema (Light, Dark, Night) viven en Color.kt.
//
// Diseño:
// - Escala de grises pura: sin color primario y sin tonos rosa/violeta.
//   La única excepción son los estados error/warning/success.
// - Jerarquía de capas, de atrás hacia adelante:
//   bg → surface → e1 → e2 → e3 → e4
//   Cada capa nueva se apoya sobre la anterior (una tarjeta sobre el
//   fondo es `surface`; un chip dentro de esa tarjeta es `e1`; y así).
// - Bordes e iconos se definen POR CAPA: se elige el token de la capa
//   sobre la que se dibuja el elemento (ej. un icono dentro de una
//   tarjeta `surface` usa `icon.inactive.surface`).
// - Los textos son UN solo set válido sobre cualquier capa: su
//   contraste se verificó contra la capa más desfavorable de cada tema.
//
// Acceso desde cualquier composable:
//
//     val colors = TwedTheme.colors
//     Text(color = colors.text.primary)
//     Icon(tint = colors.icon.active.surface)
//     Modifier.border(1.dp, colors.border.deco.e1)
//
// Los valores con transparencia (overlays, scrim, sombra) ya incluyen el
// canal alfa; se pueden usar directamente como `background(color)`.

// -------------------------------------------------------------------------
// Grupos reutilizables
// -------------------------------------------------------------------------

/**
 * Un valor para cada una de las 6 capas de la jerarquía de superficies.
 * Se usa para tokens que existen en TODAS las capas, incluido el fondo.
 */
@Immutable
class LayerColors(
    /** Valor para elementos dibujados directamente sobre el fondo ([TwedColors.bg]). */
    val bg: Color,
    /** Valor para elementos dibujados sobre [TwedColors.surface]. */
    val surface: Color,
    /** Valor para elementos dibujados sobre [TwedColors.e1]. */
    val e1: Color,
    /** Valor para elementos dibujados sobre [TwedColors.e2]. */
    val e2: Color,
    /** Valor para elementos dibujados sobre [TwedColors.e3]. */
    val e3: Color,
    /** Valor para elementos dibujados sobre [TwedColors.e4]. */
    val e4: Color
)

/**
 * Un valor para cada capa elevada (sin el fondo). Se usa para tokens
 * que solo tienen sentido sobre superficies: bordes desactivados y
 * bordes activos.
 */
@Immutable
class RaisedColors(
    /** Valor para elementos dibujados sobre [TwedColors.surface]. */
    val surface: Color,
    /** Valor para elementos dibujados sobre [TwedColors.e1]. */
    val e1: Color,
    /** Valor para elementos dibujados sobre [TwedColors.e2]. */
    val e2: Color,
    /** Valor para elementos dibujados sobre [TwedColors.e3]. */
    val e3: Color,
    /** Valor para elementos dibujados sobre [TwedColors.e4]. */
    val e4: Color
)

// -------------------------------------------------------------------------
// Bordes
// -------------------------------------------------------------------------

/**
 * Bordes por capa y por estado.
 *
 * Elegir según el estado del elemento: decorativo (reposo), desactivado
 * o activo/seleccionado. Elegir la capa según dónde se dibuja el borde.
 */
@Immutable
class BorderColors(
    /**
     * Borde decorativo en reposo: separa una capa de la siguiente sin
     * llamar la atención (contraste sutil, ~1.2:1 a 1.5:1).
     * `deco.bg` es el divisor de lista/pantalla sobre el fondo.
     */
    val deco: LayerColors,
    /**
     * Borde de un elemento desactivado: más cercano al color de la capa
     * que [deco], para que se perciba apagado. Combinar con trazo
     * punteado o menor opacidad si se necesita más énfasis.
     */
    val disabled: RaisedColors,
    /**
     * Borde de un elemento activo o seleccionado (opción marcada, pista
     * actual, campo con foco). Contraste alto con la capa (> 8:1).
     */
    val active: RaisedColors
)

// -------------------------------------------------------------------------
// Iconos
// -------------------------------------------------------------------------

/**
 * Iconos por capa y por estado.
 */
@Immutable
class IconColors(
    /**
     * Icono decorativo o no interactivo (iconos flotantes, placeholders
     * de carátula, adornos). Contraste moderado: no compite con el
     * contenido.
     */
    val deco: LayerColors,
    /**
     * Icono interactivo en estado inactivo (tab no seleccionada, botón
     * secundario, chevron). Contraste mínimo de 3:1 con su capa.
     */
    val inactive: LayerColors,
    /**
     * Icono en estado activo o de máxima prioridad (tab seleccionada,
     * acciones de la barra superior). Contraste máximo con su capa.
     */
    val active: LayerColors
)

// -------------------------------------------------------------------------
// Texto
// -------------------------------------------------------------------------

/**
 * Textos. Un único set sirve sobre cualquier capa (bg, surface, e1..e4).
 */
@Immutable
class TextColors(
    /** Texto principal: títulos de pantalla, títulos de ítem, cuerpo importante. */
    val primary: Color,
    /** Texto secundario: subtítulos, conteos, descripciones. */
    val secondary: Color,
    /** Texto terciario: metadatos (duración, fecha), ayudas de baja prioridad. */
    val tertiary: Color,
    /** Texto de ejemplo dentro de campos vacíos (placeholder de búsqueda). */
    val placeholder: Color,
    /** Texto de un elemento desactivado. Exento de contraste mínimo. */
    val disabled: Color,
    /** Texto de enlace. Es de máximo contraste; marcar siempre con subrayado. */
    val link: Color,
    /**
     * Texto sobre una superficie del color opuesto al tema (ej. sobre un
     * snackbar invertido). Para texto sobre el botón principal usar
     * [ActionColors.on].
     */
    val inverse: Color
)

// -------------------------------------------------------------------------
// Acción principal
// -------------------------------------------------------------------------

/**
 * Acción principal. Sin color primario, la jerarquía se logra con
 * contraste invertido: claro sobre oscuro en Dark/Night y oscuro sobre
 * claro en Light.
 */
@Immutable
class ActionColors(
    /** Relleno del botón o elemento de acción principal. */
    val bg: Color,
    /** Texto o icono sobre [bg]. */
    val on: Color,
    /** Relleno de la acción principal mientras se presiona. */
    val pressed: Color,
    /** Relleno de la acción principal desactivada. */
    val disabledBg: Color,
    /** Texto o icono sobre [disabledBg]. */
    val disabledOn: Color,
    /** Relleno de la acción secundaria (botón tonal, chip de acción). */
    val secondaryBg: Color,
    /** Texto o icono sobre [secondaryBg]. */
    val secondaryOn: Color
)

// -------------------------------------------------------------------------
// Estados de interacción y utilidades
// -------------------------------------------------------------------------

/**
 * Overlays de interacción y utilidades transversales. Todos incluyen
 * canal alfa: se dibujan SOBRE el contenido, nunca lo reemplazan.
 */
@Immutable
class StateColors(
    /** Capa al pasar el puntero por encima (hover). */
    val hover: Color,
    /** Capa mientras el elemento está presionado. */
    val pressed: Color,
    /** Capa mientras el elemento tiene foco. */
    val focus: Color,
    /** Relleno suave de un ítem seleccionado (complementa a `border.active`). */
    val selectedFill: Color,
    /** Anillo de foco para navegación con teclado o D-pad. Opaco. */
    val focusRing: Color,
    /** Oscurecimiento detrás de modales y bottom sheets. */
    val scrim: Color,
    /** Color de la sombra proyectada por elementos elevados. */
    val shadow: Color,
    /** Color base de los esqueletos de carga (skeleton). */
    val skeletonBase: Color,
    /** Color del destello que recorre el skeleton (shimmer). */
    val skeletonHighlight: Color
)

// -------------------------------------------------------------------------
// Controles
// -------------------------------------------------------------------------

/**
 * Sliders, barras de progreso e interruptores.
 */
@Immutable
class ControlColors(
    /** Riel inactivo: parte no recorrida del slider o fondo de la barra de progreso. */
    val track: Color,
    /** Parte activa: progreso de reproducción, tramo recorrido del slider, switch encendido. */
    val fill: Color,
    /** Pulgar de un control encendido. */
    val thumbOn: Color,
    /** Pulgar de un control apagado. */
    val thumbOff: Color
)

// -------------------------------------------------------------------------
// Estados con color (error, warning, success)
// -------------------------------------------------------------------------

/**
 * Familia de un estado semántico. Es la única parte del sistema que usa
 * color; el resto es escala de grises.
 */
@Immutable
class StatusColors(
    /**
     * Color para texto, icono o borde del estado dibujado sobre CUALQUIER
     * capa (bg..e4). Contraste ≥ 4.5:1 con todas las capas del tema.
     */
    val fg: Color,
    /** Fondo suave para banners, chips y snackbars del estado. */
    val container: Color,
    /** Texto o icono sobre [container]. */
    val onContainer: Color,
    /** Borde de un componente con fondo [container]. */
    val border: Color,
    /** Relleno fuerte para botones y badges del estado (ej. botón destructivo). */
    val solid: Color,
    /** Texto o icono sobre [solid]. */
    val onSolid: Color
)

// -------------------------------------------------------------------------
// Paleta completa de un tema
// -------------------------------------------------------------------------

/**
 * Todos los tokens semánticos de un tema. Se obtiene con
 * [TwedTheme.colors] y se define una instancia por tema en Color.kt.
 */
@Immutable
class TwedColors(
    /** Capa 0: fondo de pantalla. Todo se apoya sobre él. */
    val bg: Color,
    /** Capa 1: tarjetas, filas destacadas, paneles principales. */
    val surface: Color,
    /** Capa 2: elementos anidados en [surface] (chips, círculos de icono, carátulas). */
    val e1: Color,
    /** Capa 3: elementos anidados en [e1] (sub-paneles, menús). */
    val e2: Color,
    /** Capa 4: elementos anidados en [e2] (diálogos, hojas flotantes). */
    val e3: Color,
    /** Capa 5: máxima elevación, elementos anidados en [e3] (popovers). */
    val e4: Color,
    /** Bordes por capa y estado. */
    val border: BorderColors,
    /** Iconos por capa y estado. */
    val icon: IconColors,
    /** Textos (un set para todas las capas). */
    val text: TextColors,
    /** Acción principal y secundaria. */
    val action: ActionColors,
    /** Overlays de interacción y utilidades. */
    val state: StateColors,
    /** Sliders, progreso e interruptores. */
    val control: ControlColors,
    /** Estado de error (rojo). */
    val error: StatusColors,
    /** Estado de advertencia (amarillo, con marrón en Light para contraste). */
    val warning: StatusColors,
    /** Estado de éxito (verde). */
    val success: StatusColors
)

// -------------------------------------------------------------------------
// Acceso desde Compose
// -------------------------------------------------------------------------

/**
 * Paleta activa. Se provee en [TwedMusicTheme]; el valor por defecto es
 * Light solo para previews fuera del tema.
 */
val LocalTwedColors = compositionLocalOf { LightTwedColors }

/**
 * Punto de acceso a los tokens del tema activo:
 * `TwedTheme.colors.text.primary`, `TwedTheme.colors.surface`, etc.
 */
object TwedTheme {
    val colors: TwedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalTwedColors.current
}
