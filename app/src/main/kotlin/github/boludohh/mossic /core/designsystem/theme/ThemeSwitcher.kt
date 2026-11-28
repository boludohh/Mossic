package github.boludohh.mossic.core.designsystem.theme

import androidx.activity.ComponentActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import github.boludohh.mossic.R
import github.boludohh.mossic.core.locale.LocaleManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.sqrt

/** Duración (ms) de la animación de cambio de tema: círculo + icono. */
private const val ThemeSwitchDurationMillis = 500

/**
 * Permite a cualquier componente solicitar un cambio de tema
 * indicando el punto de origen (coordenadas de ventana) desde
 * el que se expandirá la animación circular.
 */
val LocalThemeSwitch = compositionLocalOf<(Offset) -> Unit> { {} }

/**
 * Estado del cambio de tema expuesto a los componentes hijos.
 * - [isAnimating]: true mientras la animación de cambio está en curso
 *   (los toques en el botón de tema se ignoran durante este tiempo).
 * - [displayedTheme]: el tema que se está mostrando visualmente (puede
 *   ser el tema destino durante la animación, antes de confirmarse).
 * - [progress]: avance LINEAL en el tiempo de la animación, de 0 a 1.
 *   Es un [State] para que los componentes lo lean en la fase de dibujo
 *   (dentro de `graphicsLayer`) sin recomponer en cada frame. Cuando no
 *   hay animación vale 0.
 */
data class ThemeSwitchState(
    val isAnimating: Boolean,
    val displayedTheme: ThemeMode,
    val progress: State<Float>
)

private val IdleProgress: State<Float> = mutableFloatStateOf(0f)

val LocalThemeSwitchState = compositionLocalOf {
    ThemeSwitchState(
        isAnimating = false,
        displayedTheme = ThemeMode.LIGHT,
        progress = IdleProgress
    )
}

/** Forma circular usada para revelar el nuevo tema. */
private class CircleRevealShape(
    private val center: Offset,
    private val radius: Float
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path().apply {
            addOval(
                Rect(
                    left = center.x - radius,
                    top = center.y - radius,
                    right = center.x + radius,
                    bottom = center.y + radius
                )
            )
        }
        return Outline.Generic(path)
    }
}

/** Distancia máxima desde un punto hasta las esquinas del contenedor. */
private fun maxDistance(point: Offset, size: Size): Float {
    if (size == Size.Zero) return 3000f
    val dx = max(point.x, size.width - point.x)
    val dy = max(point.y, size.height - point.y)
    return sqrt(dx * dx + dy * dy)
}

/**
 * Host de cambio de tema con animación circular estilo Telegram.
 *
 * Comportamiento:
 * - Cada pulsación inicia una animación circular que revela el
 *   siguiente tema del ciclo (Light → Dark → Night → Light…, anclado
 *   al tema del sistema; ver [ThemeMode.next]) desde el punto de origen.
 * - Durante la animación, los toques en el botón de tema se ignoran
 *   (el usuario debe esperar a que la animación termine).
 * - Si una pulsación nueva interrumpe la animación antes de cubrir toda la
 *   pantalla, el cambio NO se confirma (el tema no cambia).
 * - El tema nuevo solo se confirma (commit) cuando la animación logra
 *   cubrir toda la pantalla.
 * - El fondo del tema se aplica tanto al contenido principal como a la
 *   capa de revelación, garantizando que el cambio visual sea completo.
 *
 * Sincronización con el icono:
 * - El host anima un único progreso lineal en el tiempo ([progress],
 *   0 → 1 en 500 ms). El radio del círculo es ese progreso con easing
 *   FastOutSlowIn, y el mismo progreso se expone en [ThemeSwitchState]
 *   para que el icono del botón de tema se anime en perfecta sincronía
 *   con el círculo (ver [ThemeToggleButton]).
 *
 * RTL:
 * - [currentLanguage] se utiliza para determinar si el idioma actual
 *   requiere escritura de derecha a izquierda.
 * - Se aplica LocalLayoutDirection = Rtl sobre todo el contenido cuando
 *   corresponde (mediante LocaleManager.isRtl), forzando la inversión
 *   visual del layout en Compose. Compatible con API 27–37 sin depender
 *   de applyOverrideConfiguration().
 *
 * Tipografía por idioma:
 * - [currentLanguage] se utiliza para determinar la familia de fuentes:
 *   IBM Plex Sans Arabic si el idioma es "ar", IBM Plex Sans por defecto.
 * - Se provee LocalAppFontFamily para que todos los componentes de
 *   tipografía usen la familia correcta automáticamente.
 *
 * Barras del sistema:
 * - Actualiza dinámicamente la apariencia de los iconos de las barras
 *   de estado y navegación (isAppearanceLightStatusBars e
 *   isAppearanceLightNavigationBars) según el tema activo:
 *   - Tema Light: iconos oscuros sobre fondo transparente.
 *   - Temas Dark y Night: iconos claros (blancos) sobre fondo
 *     transparente.
 * - Esto garantiza que los iconos del sistema siempre sean visibles
 *   independientemente del tema seleccionado.
 *
 * @param currentTheme tema activo (Light, Dark o Night).
 * @param currentLanguage código de idioma guardado por el usuario.
 * @param systemIsDark indica si el sistema está en modo oscuro.
 * @param onThemeCommitted callback que se invoca cuando la animación
 *   de cambio de tema cubre toda la pantalla y se confirma el cambio.
 * @param content árbol de Compose de la aplicación.
 */
@Composable
fun ThemeSwitcherHost(
    currentTheme: ThemeMode,
    currentLanguage: String,
    systemIsDark: Boolean,
    onThemeCommitted: (ThemeMode) -> Unit,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity

    var containerSize by remember { mutableStateOf(Size.Zero) }
    var pendingTarget by remember { mutableStateOf<ThemeMode?>(null) }
    var center by remember { mutableStateOf(Offset.Zero) }
    var isAnimating by remember { mutableStateOf(false) }
    var revealTargetRadius by remember { mutableFloatStateOf(0f) }
    val progress = remember { Animatable(0f) }
    var animationJob by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()

    // El tema que se está mostrando visualmente (puede ser el destino
    // durante la animación, antes de confirmarse).
    val displayedTheme = pendingTarget ?: currentTheme

    // Lambda para cambiar el tema: ignora toques si ya hay una animación
    // en curso, evitando el uso de return@Unit que causa problemas de
    // compilación en algunas versiones de Kotlin/AGP.
    val switchTheme: (Offset) -> Unit = { tap ->
        if (!isAnimating) {
            animationJob?.cancel()
            val target = ThemeMode.next(currentTheme, systemIsDark)
            pendingTarget = target
            center = tap
            isAnimating = true
            revealTargetRadius = maxDistance(tap, containerSize)
            animationJob = scope.launch {
                progress.snapTo(0f)
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = ThemeSwitchDurationMillis,
                        easing = LinearEasing
                    )
                )
                // Solo se confirma si la animación cubrió toda la pantalla.
                pendingTarget?.let(onThemeCommitted)
                pendingTarget = null
                isAnimating = false
                progress.snapTo(0f)
            }
        }
    }

    // Dirección del layout según el idioma actual: RTL para árabe y
    // otros idiomas de derecha a izquierda, LTR para el resto.
    val layoutDirection = if (LocaleManager.isRtl(currentLanguage)) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    // Familia de fuentes según el idioma actual: IBM Plex Sans Arabic
    // si el idioma es "ar", IBM Plex Sans por defecto.
    val fontFamily = if (currentLanguage == LocaleManager.LANGUAGE_AR) {
        IBMPlexSansArabicFamily
    } else {
        IBMPlexSansFamily
    }

    // Actualiza dinámicamente la apariencia de las barras del sistema
    // (iconos oscuros en tema Light, iconos claros en Dark y Night)
    // cada vez que cambia el tema activo.
    LaunchedEffect(currentTheme) {
        activity?.let { act ->
            val insetsController = WindowCompat.getInsetsController(act.window, act.window.decorView)
            val isLightTheme = currentTheme == ThemeMode.LIGHT
            insetsController.isAppearanceLightStatusBars = isLightTheme
            insetsController.isAppearanceLightNavigationBars = isLightTheme
        }
    }

    val switchState = ThemeSwitchState(
        isAnimating = isAnimating,
        displayedTheme = displayedTheme,
        progress = progress.asState()
    )

    CompositionLocalProvider(
        LocalThemeSwitch provides switchTheme,
        LocalLayoutDirection provides layoutDirection,
        LocalThemeSwitchState provides switchState,
        LocalAppFontFamily provides fontFamily
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .onSizeChanged { size ->
                    containerSize = Size(size.width.toFloat(), size.height.toFloat())
                }
        ) {
            TwedMusicTheme(themeMode = currentTheme) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(TwedTheme.colors.bg)
                ) {
                    content()
                }
            }

            val target = pendingTarget
            if (target != null) {
                // Radio del círculo: progreso lineal con easing FastOutSlowIn.
                val currentRadius =
                    FastOutSlowInEasing.transform(progress.value) * revealTargetRadius
                Box(
                    Modifier
                        .fillMaxSize()
                        .clip(CircleRevealShape(center, currentRadius))
                ) {
                    TwedMusicTheme(themeMode = target) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(TwedTheme.colors.bg)
                        ) {
                            content()
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// Curvas de movimiento del icono (Material 3 motion)
// =========================================================================

/** Giro del icono: arranca suave, acelera y se asienta con desaceleración larga. */
private val IconSpinEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

/** Entrada del icono nuevo (opacidad y escala): rápida al inicio, frena al llegar. */
private val IconEnterEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

/** Salida del icono anterior (opacidad y escala): empieza lenta y se acelera. */
private val IconExitEasing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

/** Fracción del tiempo en la que el icono anterior termina de desvanecerse. */
private const val IconExitEnd = 0.3f

/** Fracción del tiempo en la que el icono nuevo empieza a aparecer. */
private const val IconEnterStart = 0.12f

/** Fracción del tiempo que tarda el icono nuevo en aparecer por completo. */
private const val IconEnterSpan = 0.5f

/** Escala mínima que alcanza el icono mientras sale o antes de terminar de entrar. */
private const val IconMinScale = 0.5f

/**
 * Botón circular que cambia el tema con la animación circular.
 * El círculo se origina en el centro del propio botón.
 *
 * Animación del icono (sincronizada con el círculo mediante
 * [ThemeSwitchState.progress]):
 * - Durante el cambio conviven DOS copias del botón: la de la capa del
 *   tema anterior (que el círculo va tapando) y la de la capa del tema
 *   nuevo (que el círculo va revelando). Cada copia dibuja el icono de
 *   SU propio tema ([LocalThemeMode]), así que el cambio de icono lo
 *   hace el propio círculo, sin Crossfade.
 * - Ambas copias comparten el mismo giro de 360° con la curva
 *   "emphasized" de Material 3: arranca suave, acelera y se asienta con
 *   una desaceleración larga, en lugar de frenar de golpe.
 * - El icono anterior se encoge y se desvanece al empezar el giro.
 * - El icono nuevo crece y aparece mientras gira, hasta quedar en su
 *   tamaño normal justo cuando termina el círculo.
 * - Al terminar, el giro llega a 360° (equivalente a 0°), por lo que no
 *   hay salto visual cuando la animación se confirma.
 * - Los toques se ignoran mientras la animación está en curso (el
 *   usuario debe esperar a que termine antes de volver a tocar).
 *
 * El color del icono es único en los 3 temas: `icon.active.bg`, porque
 * el botón se dibuja directamente sobre el fondo de la pantalla.
 *
 * - [enabled]: controla si el botón responde a clicks. Útil cuando el
 *   botón está desvaneciéndose con el scroll y no debe ser interactuable
 *   hasta estar completamente visible. Por defecto true.
 */
@Composable
fun ThemeToggleButton(
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val switchTheme = LocalThemeSwitch.current
    val switchState = LocalThemeSwitchState.current
    // Tema de la capa donde se está dibujando esta copia del botón.
    val layerTheme = LocalThemeMode.current
    var buttonCenter by remember { mutableStateOf(Offset.Zero) }

    // Durante el cambio, la copia cuyo tema es el destino es la entrante
    // (la que el círculo revela); la otra es la saliente.
    val isIncoming = switchState.isAnimating && layerTheme == switchState.displayedTheme
    val isOutgoing = switchState.isAnimating && !isIncoming

    val iconRes = when (layerTheme) {
        ThemeMode.LIGHT -> R.drawable.ic_light_mode_filled
        ThemeMode.DARK -> R.drawable.ic_dark_mode_filled
        ThemeMode.NIGHT -> R.drawable.ic_mode_night_filled
    }

    IconButton(
        onClick = { switchTheme(buttonCenter) },
        enabled = enabled && !switchState.isAnimating,
        modifier = modifier.onGloballyPositioned { coordinates ->
            buttonCenter = coordinates.localToWindow(
                Offset(
                    coordinates.size.width / 2f,
                    coordinates.size.height / 2f
                )
            )
        }
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = stringResource(R.string.cd_change_theme),
            tint = TwedTheme.colors.icon.active.bg,
            modifier = Modifier.graphicsLayer {
                // Lectura del progreso en la fase de dibujo: no recompone.
                val t = switchState.progress.value
                if (isIncoming || isOutgoing) {
                    rotationZ = 360f * IconSpinEasing.transform(t)
                }
                if (isIncoming) {
                    val enter = IconEnterEasing.transform(
                        ((t - IconEnterStart) / IconEnterSpan).coerceIn(0f, 1f)
                    )
                    alpha = enter
                    scaleX = IconMinScale + (1f - IconMinScale) * enter
                    scaleY = scaleX
                } else if (isOutgoing) {
                    val exit = IconExitEasing.transform((t / IconExitEnd).coerceIn(0f, 1f))
                    alpha = 1f - exit
                    scaleX = 1f - (1f - IconMinScale) * exit
                    scaleY = scaleX
                }
            }
        )
    }
}
