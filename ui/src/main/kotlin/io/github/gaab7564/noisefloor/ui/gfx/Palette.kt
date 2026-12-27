package io.github.gaab7564.noisefloor.ui.gfx

/** The only colours of the game. Shades in between come from dithering, never from new colours. */
object Palette {
    const val INK = 0xFF07080F.toInt()
    const val NIGHT = 0xFF10142B.toInt()
    const val INDIGO = 0xFF1D2450.toInt()
    const val DUSK = 0xFF33407A.toInt()
    const val HAZE = 0xFF5C6FA8.toInt()
    const val MIST = 0xFFA7B4D6.toInt()
    const val CREAM = 0xFFF4EFD9.toInt()
    const val PINE = 0xFF0E3B3A.toInt()
    const val MOSS = 0xFF1E7F63.toInt()
    const val AURORA = 0xFF4FE3A0.toInt()
    const val GLOW = 0xFFC8FFD8.toInt()
    const val RUST = 0xFF5A1F14.toInt()
    const val EMBER = 0xFFB5441C.toInt()
    const val SODIUM = 0xFFFF8A2B.toInt()
    const val LAMP = 0xFFFFD08A.toInt()
    const val WINE = 0xFF3A0F35.toInt()
    const val BERRY = 0xFF8C1D5A.toInt()
    const val ROSE = 0xFFFF3D81.toInt()
    const val BLUSH = 0xFFFFB3C8.toInt()
    const val ALARM = 0xFFE5202B.toInt()

    /** Mixes [over] into [under]; [weight] goes from 0 to 256. */
    fun mix(under: Int, over: Int, weight: Int): Int {
        val keep = 256 - weight
        val redBlue = ((under and 0xFF00FF) * keep + (over and 0xFF00FF) * weight) ushr 8 and 0xFF00FF
        val green = ((under and 0x00FF00) * keep + (over and 0x00FF00) * weight) ushr 8 and 0x00FF00
        return 0xFF000000.toInt() or redBlue or green
    }
}
