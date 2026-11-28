package github.boludohh.mossic.core.designsystem.theme

/**
 * Modos de tema disponibles en TwedMusic.
 *
 * TwedMusic soporta 3 temas, todos en escala de grises (los valores
 * exactos viven en Color.kt):
 * - LIGHT (Light): fondo gris claro, texto oscuro.
 * - DARK (Dark): fondo gris muy oscuro (#151515), texto claro.
 * - NIGHT (Night): fondo negro puro (#000000), ideal para pantallas
 *   AMOLED y uso nocturno.
 *
 * El ciclo recorre los 3 temas en orden y vuelve al inicio:
 * - Sistema claro:  LIGHT -> DARK -> NIGHT -> LIGHT...
 * - Sistema oscuro: DARK -> NIGHT -> LIGHT -> DARK...
 *
 * El ciclo se ancla al tema del sistema al arrancar para que el primer
 * cambio vaya en la dirección natural (si el sistema está claro, el
 * primer toque pasa a Dark; si está oscuro, el primer toque pasa a
 * Night).
 *
 * IMPORTANTE: el nombre del valor ([name]) se guarda en DataStore. No
 * renombrar valores existentes sin migrar la preferencia guardada.
 */
enum class ThemeMode {
    LIGHT,
    DARK,
    NIGHT;

    companion object {
        /** Orden del ciclo anclado al tema del sistema. */
        fun cycleOrder(systemIsDark: Boolean): List<ThemeMode> =
            if (systemIsDark) listOf(DARK, NIGHT, LIGHT)
            else listOf(LIGHT, DARK, NIGHT)

        /** Siguiente tema del ciclo para el tema actual. */
        fun next(current: ThemeMode, systemIsDark: Boolean): ThemeMode {
            val order = cycleOrder(systemIsDark)
            val index = order.indexOf(current)
            return order[(index + 1) % order.size]
        }
    }
}
