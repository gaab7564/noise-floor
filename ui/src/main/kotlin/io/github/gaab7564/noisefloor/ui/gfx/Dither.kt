package io.github.gaab7564.noisefloor.ui.gfx

/** Ordered 4 x 4 dithering. */
object Dither {
    private val ORDER = intArrayOf(0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5)

    /** True if a pattern that covers [level] sixteenths of the plane includes this pixel. */
    fun covers(x: Int, y: Int, level: Int): Boolean = ORDER[(y and 3) * 4 + (x and 3)] < level

    /** Colour of a pixel on a ramp; [value] goes from 0 (first colour) to 1 (last colour). */
    fun ramp(colors: IntArray, value: Float, x: Int, y: Int): Int {
        val position = value.coerceIn(0f, 1f) * (colors.size - 1)
        val index = position.toInt().coerceAtMost(colors.size - 2)
        val level = ((position - index) * 16f + 0.5f).toInt()
        return if (covers(x, y, level)) colors[index + 1] else colors[index]
    }
}
