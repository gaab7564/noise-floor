package io.github.gaab7564.noisefloor.ui.gfx

/** Large digits made of seven segments, like those of a bench instrument. */
object Segments {
    /** Bits: top, upper right, lower right, bottom, lower left, upper left, middle. */
    private val SHAPES = intArrayOf(0x3F, 0x06, 0x5B, 0x4F, 0x66, 0x6D, 0x7D, 0x07, 0x7F, 0x6F)
    private const val MINUS = 0x40

    /** Largest number that fits. */
    private const val MOST = 999

    /**
     * Draws three digits, right-aligned at [right], the last [decimals] of them after the point.
     *
     * @param value the number without its point, not negative; if it does not fit there are dashes
     * @param hasComma turns the point into a comma, for the languages that use it
     */
    fun draw(raster: Raster, value: Int, decimals: Int, right: Int, y: Int, w: Int, h: Int, color: Int, off: Int, hasComma: Boolean) {
        var pen = right - w
        var rest = value
        for (place in 0 until 3) {
            if (place > 0 && place == decimals) {
                pen -= 3
                val ink = if (value <= MOST) color else off
                raster.fillRect(pen + w + 2, y + h - 3, 3, 3, ink)
                if (hasComma) raster.fillRect(pen + w + 1, y + h, 2, 2, ink)
            }
            val isBlank = place > decimals && rest == 0
            digit(raster, if (value > MOST) MINUS else if (isBlank) 0 else SHAPES[rest % 10], pen, y, w, h, color, off)
            rest /= 10
            pen -= w + 5
        }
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
