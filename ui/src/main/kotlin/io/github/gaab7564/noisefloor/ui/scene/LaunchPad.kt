package io.github.gaab7564.noisefloor.ui.scene

import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.math.sin

/** The rocket and its tower, in any size. The rocket is as tall as a building of twenty floors. */
object LaunchPad {
    /** Height of the rocket in metres. */
    const val METRES = 64

    /**
     * Draws the tower on the left of the rocket.
     *
     * @param x middle of the rocket
     * @param tall height of the rocket in pixels
     * @param litAbove height in pixels where the sunlight begins; 0 if there is none
     */
    fun draw(raster: Raster, x: Int, ground: Int, tall: Int, litAbove: Int, clock: Float) {
        tower(raster, x - tall / 4, ground, tall * 104 / 100, tall / 7, litAbove)
        val arm = ground - tall * 72 / 100
        raster.fillRect(x - tall / 4, arm, tall / 5, maxOf(2, tall / 50), Palette.INK)
        rocket(raster, x, ground - tall / 40, tall, litAbove)
        raster.fillRect(x - tall / 5, ground - tall / 40, tall * 2 / 5, tall / 40 + 1, Palette.INK)
        for (puff in 0 until 7) {
            val age = (puff / 7f + clock * 0.12f) % 1f
            val side = if (puff % 2 == 0) 1 else -1
            val radius = (tall * (0.03f + age * 0.06f)).toInt()
            raster.puff(
                x + side * (tall * (0.06f + age * 0.25f)).toInt(), ground - (age * tall * 0.05f + sin(age * 8f) * 2f).toInt(),
                radius * 3 / 2, radius, Palette.CREAM, (11 * (1f - age)).toInt(),
            )
        }
    }

    private fun tower(raster: Raster, x: Int, ground: Int, tall: Int, wide: Int, litAbove: Int) {
        val top = ground - tall
        val step = maxOf(5, wide)
        for (y in top..ground - 1 step step) {
            val color = if (litAbove > 0 && ground - y > litAbove) Palette.SODIUM else Palette.INK
            raster.line(x, y, x + wide, y + step, color)
            raster.line(x + wide, y, x, y + step, color)
            raster.horizontal(x, y, wide, color)
            raster.fillRect(x, y, 2, step, color)
            raster.fillRect(x + wide, y, 2, step, color)
        }
    }

    /** The rocket alone, standing on [bottom]. */
    fun rocket(raster: Raster, x: Int, bottom: Int, tall: Int, litAbove: Int) {
        val half = maxOf(3, tall / 18)
        val nose = tall / 6
        for (row in 0 until tall) {
            val y = bottom - row
            val fromTop = tall - row
            val w = if (fromTop < nose) half * fromTop / nose else half
            val isLit = litAbove > 0 && row > litAbove
            raster.horizontal(x - w, y, 2 * w, if (isLit) Palette.LAMP else Palette.HAZE)
            raster.horizontal(x - w, y, w * 2 / 3, if (isLit) Palette.SODIUM else Palette.DUSK)
            raster.horizontal(x + w / 3, y, w / 3 + 1, if (isLit) Palette.CREAM else Palette.MIST)
        }
        for (ring in 1..3) raster.fillRect(x - half, bottom - tall * ring / 5, 2 * half, maxOf(1, tall / 90), Palette.INK)
        raster.fillRect(x - half - half / 2, bottom - tall / 10, half / 2, tall / 10, Palette.INDIGO)
        raster.fillRect(x + half, bottom - tall / 10, half / 2, tall / 10, Palette.INDIGO)
    }
}
