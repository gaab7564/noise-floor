package io.github.gaab7564.noisefloor.ui.gfx

/** Large digits made of seven segments, like those of a bench instrument. */
object Segments {
    /** Bits: top, upper right, lower right, bottom, lower left, upper left, middle. */
    private val SHAPES = intArrayOf(0x3F, 0x06, 0x5B, 0x4F, 0x66, 0x6D, 0x7D, 0x07, 0x7F, 0x6F)
    private const val MINUS = 0x40

    /**
     * Draws tenths of a unit right-aligned at [right], with one decimal.
     *
     * @param tenths value times ten, not negative; anything beyond 999 is shown as dashes
     */
    fun drawTenths(raster: Raster, tenths: Int, right: Int, y: Int, w: Int, h: Int, color: Int, off: Int) {
        val pitch = w + 5
        val isShown = tenths <= 999
        digit(raster, if (isShown) SHAPES[tenths % 10] else MINUS, right - w, y, w, h, color, off)
        digit(raster, if (isShown) SHAPES[tenths / 10 % 10] else MINUS, right - w - pitch - 3, y, w, h, color, off)
        raster.fillRect(right - w - 6, y + h - 3, 3, 3, if (isShown) color else off)
        val third = if (isShown && tenths >= 100) SHAPES[tenths / 100] else 0
        digit(raster, third, right - w - 2 * pitch - 3, y, w, h, color, off)
    }

    private fun digit(raster: Raster, shape: Int, x: Int, y: Int, w: Int, h: Int, color: Int, off: Int) {
        val half = h / 2
        for (segment in 0..6) {
            val ink = if (shape shr segment and 1 == 1) color else off
            when (segment) {
                0 -> raster.fillRect(x + 2, y, w - 4, 3, ink)
                1 -> raster.fillRect(x + w - 3, y + 2, 3, half - 3, ink)
                2 -> raster.fillRect(x + w - 3, y + half + 1, 3, half - 3, ink)
                3 -> raster.fillRect(x + 2, y + h - 3, w - 4, 3, ink)
                4 -> raster.fillRect(x, y + half + 1, 3, half - 3, ink)
                5 -> raster.fillRect(x, y + 2, 3, half - 3, ink)
                else -> raster.fillRect(x + 2, y + half - 1, w - 4, 3, ink)
            }
        }
    }
}
