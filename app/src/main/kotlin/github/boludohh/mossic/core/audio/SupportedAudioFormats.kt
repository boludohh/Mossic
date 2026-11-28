package github.boludohh.mossic.core.audio

/**
 * Lista blanca de formatos que Mossic indexa actualmente y que son
 * legibles por TagLib 2.3.2
 * (KTagLib) para metadatos.
 *
 * Se decide por el par **contenedor** ([General.FORMAT] de MediaInfo)
 * + **códec de audio** ([Audio.FORMAT] de MediaInfo), no por extensión.
 *
 * La lista es una política explícita de indexación de Mossic; no pretende
 * enumerar todos los formatos que libmpv/FFmpeg pueden decodificar.
 */
object SupportedAudioFormats {

    /**
     * Indica si el par contenedor + códec está permitido.
     *
     * @param container Valor de MediaInfo [General.FORMAT] (puede ser vacío).
     * @param codec Valor de MediaInfo [Audio.FORMAT] (puede ser vacío).
     * @return true solo si el formato está incluido en la lista permitida
     *         y TagLib puede leer sus metadatos de forma fiable.
     */
    fun isAllowed(container: String?, codec: String?): Boolean {
        val c = container?.trim()?.lowercase().orEmpty()
        val a = codec?.trim()?.lowercase().orEmpty()
        if (c.isEmpty() || a.isEmpty()) return false

        return when {
            // MP3 / MP2 / MP1
            c.contains("mpeg audio") && a.contains("mpeg audio") -> true

            // FLAC nativo
            c == "flac" && a.contains("flac") -> true

            // Ogg: FLAC, Vorbis u Opus
            c == "ogg" && (
                a.contains("flac") ||
                    a.contains("vorbis") ||
                    a.contains("opus")
                ) -> true

            // AAC en MPEG-4 / M4A
            c.contains("mpeg-4") && a.contains("aac") -> true

            // ALAC en MPEG-4 / M4A
            c.contains("mpeg-4") && a.contains("alac") -> true

            // AAC en ADTS (archivo .aac suelto)
            (c.contains("adts") || c == "aac") && a.contains("aac") -> true

            // Monkey's Audio
            c.contains("monkey") && a.contains("monkey") -> true

            // WavPack
            c.contains("wavpack") && a.contains("wavpack") -> true

            // DSD
            (c == "dsf" || c.contains("dsdiff") || c == "dff") &&
                a.contains("dsd") -> true

            // PCM en Wave / AIFF
            (c == "wave" || c.contains("aiff")) && a.contains("pcm") -> true

            else -> false
        }
    }
}