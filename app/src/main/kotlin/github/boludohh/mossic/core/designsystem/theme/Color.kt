package github.boludohh.mossic.core.designsystem.theme

import androidx.compose.ui.graphics.Color

// =========================================================================
// Paletas de TwedMusic (valores hex de los tokens semánticos)
// =========================================================================
//
// Este archivo contiene SOLO los valores de cada tema. El significado de
// cada token (y cuándo usarlo) está documentado en TwedColors.kt.
//
// TwedMusic soporta 3 temas, todos en escala de grises:
//
// - LIGHT: fondo blanco (#FFFFFF) y capas que van de más claro a más
//   oscuro (surface #EEEEEE → e4 #D8D8D8). Conserva los valores de la
//   paleta original de la app; los tokens que no existían (e2-e4,
//   bordes desactivados, acción, estados, controles) se derivaron de
//   ella. Sus saltos entre e2 y e4 son pequeños: ahí las capas se
//   distinguen sobre todo por los bordes.
// - DARK: fondo gris muy oscuro (#151515). Cada capa elevada es un poco
//   más clara que la anterior (surface #262626 → e4 #424242).
// - NIGHT: fondo negro puro (#000000), pensado para pantallas AMOLED
//   (apaga píxeles y ahorra batería). Sus capas usan saltos más
//   pequeños que Dark para conservar el negro en el fondo.
//
// Contraste (WCAG, verificado contra el peor caso de cada tema):
// - Dark y Night: texto primario, secundario y terciario con mínimo
//   4.5:1; iconos inactivos con mínimo 3:1; texto de estado (error,
//   warning, success) sobre cualquier capa con mínimo 4.5:1.
// - Light: texto primario y secundario con mínimo 4.5:1. El terciario
//   (#6E6E73) pasa 4.5:1 sobre bg y baja a 3.56:1 sobre e4; success
//   da 4.31:1 sobre e4.
// - Iconos y bordes activos: más de 8:1 en los 3 temas.
//
// Valores con transparencia: se escriben como color opaco + `copy(alpha)`
// (por ejemplo, blanco al 12%). Se dibujan sobre el contenido.
//
// Para agregar un tema nuevo: crear otra instancia de TwedColors aquí,
// agregar su valor a ThemeMode y mapearlo en TwedMusicTheme (Theme.kt).

// =========================================================================
// Tema Light (claro)
// =========================================================================

/** Tema Light (claro) */
val LightTwedColors = TwedColors(
    bg = Color(0xFFFFFFFF),
    surface = Color(0xFFEEEEEE),
    e1 = Color(0xFFE4E4E4),
    e2 = Color(0xFFE0E0E0),
    e3 = Color(0xFFDCDCDC),
    e4 = Color(0xFFD8D8D8),
    border = BorderColors(
        deco = LayerColors(
            bg = Color(0xFFD4D4D4),
            surface = Color(0xFFD4D4D4),
            e1 = Color(0xFFC6C6C6),
            e2 = Color(0xFFBEBEBE),
            e3 = Color(0xFFB8B8B8),
            e4 = Color(0xFFB2B2B2)
        ),
        disabled = RaisedColors(
            surface = Color(0xFFE2E2E2),
            e1 = Color(0xFFD8D8D8),
            e2 = Color(0xFFD4D4D4),
            e3 = Color(0xFFD0D0D0),
            e4 = Color(0xFFCCCCCC)
        ),
        active = RaisedColors(
            surface = Color(0xFF1C1B1F),
            e1 = Color(0xFF1C1B1F),
            e2 = Color(0xFF1C1B1F),
            e3 = Color(0xFF1C1B1F),
            e4 = Color(0xFF1C1B1F)
        )
    ),
    icon = IconColors(
        deco = LayerColors(
            bg = Color(0xFF5C5C62),
            surface = Color(0xFF5C5C62),
            e1 = Color(0xFF5C5C62),
            e2 = Color(0xFF5C5C62),
            e3 = Color(0xFF5C5C62),
            e4 = Color(0xFF5C5C62)
        ),
        inactive = LayerColors(
            bg = Color(0xFF6E6E73),
            surface = Color(0xFF6E6E73),
            e1 = Color(0xFF6E6E73),
            e2 = Color(0xFF6E6E73),
            e3 = Color(0xFF6E6E73),
            e4 = Color(0xFF6E6E73)
        ),
        active = LayerColors(
            bg = Color(0xFF1C1B1F),
            surface = Color(0xFF1C1B1F),
            e1 = Color(0xFF1C1B1F),
            e2 = Color(0xFF1C1B1F),
            e3 = Color(0xFF1C1B1F),
            e4 = Color(0xFF1C1B1F)
        )
    ),
    text = TextColors(
        primary = Color(0xFF1C1B1F),
        secondary = Color(0xFF5C5C62),
        tertiary = Color(0xFF6E6E73),
        placeholder = Color(0xFF77777C),
        disabled = Color(0xFF1C1B1F).copy(alpha = 0.38f),
        link = Color(0xFF1C1B1F),
        inverse = Color(0xFFFFFFFF)
    ),
    action = ActionColors(
        bg = Color(0xFF1C1B1F),
        on = Color(0xFFFFFFFF),
        pressed = Color(0xFF3A393D),
        disabledBg = Color(0xFF1C1B1F).copy(alpha = 0.12f),
        disabledOn = Color(0xFF1C1B1F).copy(alpha = 0.38f),
        secondaryBg = Color(0xFF1C1B1F).copy(alpha = 0.08f),
        secondaryOn = Color(0xFF1C1B1F)
    ),
    state = StateColors(
        hover = Color(0xFF1C1B1F).copy(alpha = 0.06f),
        pressed = Color(0xFF1C1B1F).copy(alpha = 0.1f),
        focus = Color(0xFF1C1B1F).copy(alpha = 0.1f),
        selectedFill = Color(0xFF1C1B1F).copy(alpha = 0.08f),
        focusRing = Color(0xFF1C1B1F),
        scrim = Color(0xFF000000).copy(alpha = 0.32f),
        shadow = Color(0xFF000000).copy(alpha = 0.16f),
        skeletonBase = Color(0xFF1C1B1F).copy(alpha = 0.06f),
        skeletonHighlight = Color(0xFF1C1B1F).copy(alpha = 0.1f)
    ),
    control = ControlColors(
        track = Color(0xFF1C1B1F).copy(alpha = 0.24f),
        fill = Color(0xFF1C1B1F),
        thumbOn = Color(0xFF1C1B1F),
        thumbOff = Color(0xFF6E6E73)
    ),
    error = StatusColors(
        fg = Color(0xFFBA1A1A),
        container = Color(0xFFFFDAD6),
        onContainer = Color(0xFF410002),
        border = Color(0xFFBA1A1A),
        solid = Color(0xFFBA1A1A),
        onSolid = Color(0xFFFFFFFF)
    ),
    warning = StatusColors(
        fg = Color(0xFF7A5900),
        container = Color(0xFFFFDF9B),
        onContainer = Color(0xFF271900),
        border = Color(0xFF7A5900),
        solid = Color(0xFF7A5900),
        onSolid = Color(0xFFFFFFFF)
    ),
    success = StatusColors(
        fg = Color(0xFF2E6E3E),
        container = Color(0xFFC3F2CB),
        onContainer = Color(0xFF002106),
        border = Color(0xFF2E6E3E),
        solid = Color(0xFF2E6E3E),
        onSolid = Color(0xFFFFFFFF)
    )
)

// =========================================================================
// Tema Dark (oscuro)
// =========================================================================

/** Tema Dark (oscuro) */
val DarkTwedColors = TwedColors(
    bg = Color(0xFF151515),
    surface = Color(0xFF262626),
    e1 = Color(0xFF2C2C2C),
    e2 = Color(0xFF333333),
    e3 = Color(0xFF3A3A3A),
    e4 = Color(0xFF424242),
    border = BorderColors(
        deco = LayerColors(
            bg = Color(0xFF2A2A2A),
            surface = Color(0xFF3A3A3A),
            e1 = Color(0xFF404040),
            e2 = Color(0xFF474747),
            e3 = Color(0xFF4E4E4E),
            e4 = Color(0xFF565656)
        ),
        disabled = RaisedColors(
            surface = Color(0xFF2F2F2F),
            e1 = Color(0xFF353535),
            e2 = Color(0xFF3C3C3C),
            e3 = Color(0xFF434343),
            e4 = Color(0xFF4A4A4A)
        ),
        active = RaisedColors(
            surface = Color(0xFFF2F2F2),
            e1 = Color(0xFFF2F2F2),
            e2 = Color(0xFFF2F2F2),
            e3 = Color(0xFFF2F2F2),
            e4 = Color(0xFFF2F2F2)
        )
    ),
    icon = IconColors(
        deco = LayerColors(
            bg = Color(0xFF6A6A6A),
            surface = Color(0xFF727272),
            e1 = Color(0xFF787878),
            e2 = Color(0xFF7F7F7F),
            e3 = Color(0xFF868686),
            e4 = Color(0xFF8D8D8D)
        ),
        inactive = LayerColors(
            bg = Color(0xFF8A8A8A),
            surface = Color(0xFF959595),
            e1 = Color(0xFF9A9A9A),
            e2 = Color(0xFFA0A0A0),
            e3 = Color(0xFFA6A6A6),
            e4 = Color(0xFFACACAC)
        ),
        active = LayerColors(
            bg = Color(0xFFFAFAFA),
            surface = Color(0xFFFAFAFA),
            e1 = Color(0xFFFAFAFA),
            e2 = Color(0xFFFAFAFA),
            e3 = Color(0xFFFAFAFA),
            e4 = Color(0xFFFAFAFA)
        )
    ),
    text = TextColors(
        primary = Color(0xFFF5F5F5),
        secondary = Color(0xFFD0D0D0),
        tertiary = Color(0xFFB0B0B0),
        placeholder = Color(0xFF9A9A9A),
        disabled = Color(0xFF6B6B6B),
        link = Color(0xFFFFFFFF),
        inverse = Color(0xFF141414)
    ),
    action = ActionColors(
        bg = Color(0xFFF2F2F2),
        on = Color(0xFF141414),
        pressed = Color(0xFFD6D6D6),
        disabledBg = Color(0xFFFFFFFF).copy(alpha = 0.12f),
        disabledOn = Color(0xFF6B6B6B),
        secondaryBg = Color(0xFFFFFFFF).copy(alpha = 0.12f),
        secondaryOn = Color(0xFFF5F5F5)
    ),
    state = StateColors(
        hover = Color(0xFFFFFFFF).copy(alpha = 0.08f),
        pressed = Color(0xFFFFFFFF).copy(alpha = 0.12f),
        focus = Color(0xFFFFFFFF).copy(alpha = 0.12f),
        selectedFill = Color(0xFFFFFFFF).copy(alpha = 0.14f),
        focusRing = Color(0xFFFFFFFF),
        scrim = Color(0xFF000000).copy(alpha = 0.6f),
        shadow = Color(0xFF000000).copy(alpha = 0.5f),
        skeletonBase = Color(0xFFFFFFFF).copy(alpha = 0.08f),
        skeletonHighlight = Color(0xFFFFFFFF).copy(alpha = 0.14f)
    ),
    control = ControlColors(
        track = Color(0xFFFFFFFF).copy(alpha = 0.3f),
        fill = Color(0xFFF2F2F2),
        thumbOn = Color(0xFFF2F2F2),
        thumbOff = Color(0xFFB0B0B0)
    ),
    error = StatusColors(
        fg = Color(0xFFFF9088),
        container = Color(0xFF3D1F1F),
        onContainer = Color(0xFFFFABA3),
        border = Color(0xFFC24A4A),
        solid = Color(0xFFD93A3A),
        onSolid = Color(0xFFFFFFFF)
    ),
    warning = StatusColors(
        fg = Color(0xFFF2C14E),
        container = Color(0xFF3A2D0D),
        onContainer = Color(0xFFF7D27A),
        border = Color(0xFFB8891F),
        solid = Color(0xFFF2C14E),
        onSolid = Color(0xFF2A1F00)
    ),
    success = StatusColors(
        fg = Color(0xFF6FD08C),
        container = Color(0xFF14301C),
        onContainer = Color(0xFF8EE3A6),
        border = Color(0xFF3F9E5A),
        solid = Color(0xFF4CBE74),
        onSolid = Color(0xFF0B2A14)
    )
)

// =========================================================================
// Tema Night (negro puro AMOLED)
// =========================================================================

/** Tema Night (negro puro AMOLED) */
val NightTwedColors = TwedColors(
    bg = Color(0xFF000000),
    surface = Color(0xFF121212),
    e1 = Color(0xFF1A1A1A),
    e2 = Color(0xFF222222),
    e3 = Color(0xFF2B2B2B),
    e4 = Color(0xFF353535),
    border = BorderColors(
        deco = LayerColors(
            bg = Color(0xFF1C1C1C),
            surface = Color(0xFF262626),
            e1 = Color(0xFF2E2E2E),
            e2 = Color(0xFF363636),
            e3 = Color(0xFF3F3F3F),
            e4 = Color(0xFF494949)
        ),
        disabled = RaisedColors(
            surface = Color(0xFF1D1D1D),
            e1 = Color(0xFF252525),
            e2 = Color(0xFF2D2D2D),
            e3 = Color(0xFF363636),
            e4 = Color(0xFF404040)
        ),
        active = RaisedColors(
            surface = Color(0xFFF2F2F2),
            e1 = Color(0xFFF2F2F2),
            e2 = Color(0xFFF2F2F2),
            e3 = Color(0xFFF2F2F2),
            e4 = Color(0xFFF2F2F2)
        )
    ),
    icon = IconColors(
        deco = LayerColors(
            bg = Color(0xFF5C5C5C),
            surface = Color(0xFF636363),
            e1 = Color(0xFF6A6A6A),
            e2 = Color(0xFF717171),
            e3 = Color(0xFF787878),
            e4 = Color(0xFF808080)
        ),
        inactive = LayerColors(
            bg = Color(0xFF858585),
            surface = Color(0xFF8C8C8C),
            e1 = Color(0xFF929292),
            e2 = Color(0xFF989898),
            e3 = Color(0xFF9E9E9E),
            e4 = Color(0xFFA5A5A5)
        ),
        active = LayerColors(
            bg = Color(0xFFFAFAFA),
            surface = Color(0xFFFAFAFA),
            e1 = Color(0xFFFAFAFA),
            e2 = Color(0xFFFAFAFA),
            e3 = Color(0xFFFAFAFA),
            e4 = Color(0xFFFAFAFA)
        )
    ),
    text = TextColors(
        primary = Color(0xFFF5F5F5),
        secondary = Color(0xFFD0D0D0),
        tertiary = Color(0xFFB0B0B0),
        placeholder = Color(0xFF9A9A9A),
        disabled = Color(0xFF6B6B6B),
        link = Color(0xFFFFFFFF),
        inverse = Color(0xFF141414)
    ),
    action = ActionColors(
        bg = Color(0xFFF2F2F2),
        on = Color(0xFF141414),
        pressed = Color(0xFFD6D6D6),
        disabledBg = Color(0xFFFFFFFF).copy(alpha = 0.12f),
        disabledOn = Color(0xFF6B6B6B),
        secondaryBg = Color(0xFFFFFFFF).copy(alpha = 0.12f),
        secondaryOn = Color(0xFFF5F5F5)
    ),
    state = StateColors(
        hover = Color(0xFFFFFFFF).copy(alpha = 0.08f),
        pressed = Color(0xFFFFFFFF).copy(alpha = 0.12f),
        focus = Color(0xFFFFFFFF).copy(alpha = 0.12f),
        selectedFill = Color(0xFFFFFFFF).copy(alpha = 0.14f),
        focusRing = Color(0xFFFFFFFF),
        scrim = Color(0xFF000000).copy(alpha = 0.72f),
        shadow = Color(0xFF000000).copy(alpha = 0.6f),
        skeletonBase = Color(0xFFFFFFFF).copy(alpha = 0.08f),
        skeletonHighlight = Color(0xFFFFFFFF).copy(alpha = 0.14f)
    ),
    control = ControlColors(
        track = Color(0xFFFFFFFF).copy(alpha = 0.3f),
        fill = Color(0xFFF2F2F2),
        thumbOn = Color(0xFFF2F2F2),
        thumbOff = Color(0xFFB0B0B0)
    ),
    error = StatusColors(
        fg = Color(0xFFFF9088),
        container = Color(0xFF331717),
        onContainer = Color(0xFFFFABA3),
        border = Color(0xFFC24A4A),
        solid = Color(0xFFD93A3A),
        onSolid = Color(0xFFFFFFFF)
    ),
    warning = StatusColors(
        fg = Color(0xFFF2C14E),
        container = Color(0xFF2E2409),
        onContainer = Color(0xFFF7D27A),
        border = Color(0xFFB8891F),
        solid = Color(0xFFF2C14E),
        onSolid = Color(0xFF2A1F00)
    ),
    success = StatusColors(
        fg = Color(0xFF6FD08C),
        container = Color(0xFF0F2616),
        onContainer = Color(0xFF8EE3A6),
        border = Color(0xFF3F9E5A),
        solid = Color(0xFF4CBE74),
        onSolid = Color(0xFF0B2A14)
    )
)
