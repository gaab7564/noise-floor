package io.github.gaab7564.noisefloor.ui.scene

import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.math.cos
import kotlin.math.sin

/** Two eyes between the edge of a hood and a mask. */
object CloseUp {
    /** Draws them around a point. [light] is the colour of what they are looking at. */
    fun draw(raster: Raster, x: Int, y: Int, drawing: Int, light: Int) {
        raster.polygon(FACE, x, y, Palette.EMBER)
        raster.polygon(FACE_LIGHT, x, y, Palette.LAMP)
        raster.polygon(FACE_SHADE, x, y, Palette.WINE)
        raster.polygon(NOSE, x, y, Palette.RUST)
        // A blink every few seconds, two drawings long.
        val isShut = drawing % 52 < 2
        eye(raster, x - 62, y - 6, -1, isShut, light)
        eye(raster, x + 62, y - 6, 1, isShut, light)
        raster.polygon(HOOD, x, y, Palette.INK)
        raster.polygon(HOOD_EDGE, x, y, Palette.SODIUM)
        raster.polygon(MASK, x, y, Palette.INDIGO)
        raster.polygon(MASK_SHADE, x, y, Palette.INK)
        raster.line(x - 92, y + 47, x - 10, y + 58, Palette.HAZE)
        raster.line(x + 92, y + 47, x + 10, y + 58, Palette.MIST)
    }

    private fun eye(raster: Raster, x: Int, y: Int, side: Int, isShut: Boolean, light: Int) {
        val mirror = side < 0
        raster.polygon(BROW, x, y, Palette.INK, mirror = mirror)
        if (isShut) {
            raster.polygon(LID, x, y, Palette.RUST, mirror = mirror)
            raster.polygon(LASH_LOW, x, y, Palette.INK, mirror = mirror)
            return
        }
        raster.polygon(WHITE, x, y, Palette.CREAM, mirror = mirror)
        raster.disc(x, y + 1, 14, Palette.INK)
        raster.disc(x, y + 1, 13, Palette.EMBER)
        raster.disc(x, y + 2, 10, Palette.SODIUM)
        for (mark in 0 until 24) {
            val angle = mark * 0.2618f
            val inner = if (mark % 6 == 0) 8f else 10.5f
            raster.line(
                x + (cos(angle) * inner).toInt(), y + 1 + (sin(angle) * inner).toInt(),
                x + (cos(angle) * 12f).toInt(), y + 1 + (sin(angle) * 12f).toInt(), Palette.LAMP,
            )
        }
        raster.disc(x, y + 1, 5, Palette.INK)
        raster.fillRect(x + 4, y - 7, 5, 5, light)
        raster.fillRect(x + 5, y - 6, 3, 3, Palette.CREAM)
        raster.fillRect(x - 7, y + 7, 3, 2, Palette.LAMP)
        raster.polygon(LASH, x, y, Palette.INK, mirror = mirror)
        raster.polygon(UNDER, x, y, Palette.WINE, mirror = mirror)
    }

    private val FACE = intArrayOf(-150, -70, 150, -70, 150, 70, -150, 70)
    private val FACE_LIGHT = intArrayOf(18, -60, 120, -60, 132, 10, 110, 60, 40, 60, 14, 30, 22, 0)
    private val FACE_SHADE = intArrayOf(-150, -70, -96, -60, -112, 0, -96, 66, -150, 70)
    private val NOSE = intArrayOf(-8, -14, 2, -16, -2, 40, -18, 44)
    private val HOOD = intArrayOf(-200, -150, 200, -150, 200, 150, 128, 150, 120, 20, 104, -30, 60, -50, 0, -56, -60, -50, -104, -30, -120, 20, -128, 150, -200, 150)
    private val HOOD_EDGE = intArrayOf(104, -30, 120, 20, 126, 110, 122, 110, 115, 22, 99, -27, 58, -46, 60, -50)
    private val MASK = intArrayOf(-122, 34, -60, 44, 0, 54, 60, 44, 122, 34, 128, 150, -128, 150)
    private val MASK_SHADE = intArrayOf(-122, 40, -60, 52, -10, 60, -16, 150, -128, 150)

    // The right eye, relative to its middle; the left one is its mirror image.
    private val WHITE = intArrayOf(-30, 6, -16, -9, 4, -14, 22, -9, 34, 2, 18, 13, -8, 15, -24, 11)
    private val LASH = intArrayOf(-32, 8, -18, -9, 4, -16, 24, -12, 40, -2, 34, 4, 22, -7, 4, -11, -14, -6, -26, 6)
    private val UNDER = intArrayOf(-22, 13, -8, 17, 18, 15, 30, 7, 18, 19, -8, 21)
    private val LID = intArrayOf(-30, 6, -16, -7, 4, -11, 22, -7, 34, 4, 18, 13, -8, 15, -24, 11)
    private val LASH_LOW = intArrayOf(-30, 7, -8, 13, 18, 12, 40, 3, 18, 17, -8, 18)
    private val BROW = intArrayOf(-28, -22, 0, -32, 34, -28, 42, -20, 30, -23, 0, -27, -26, -17)
}
