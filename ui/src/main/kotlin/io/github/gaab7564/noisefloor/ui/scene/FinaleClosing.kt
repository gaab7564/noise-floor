package io.github.gaab7564.noisefloor.ui.scene

import io.github.gaab7564.noisefloor.core.story.Speaker
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.sqrt

/** The first light after twenty-five days, seen from the lake or from much higher. */
class FinaleClosing(private val width: Int, private val height: Int, private val isFromAbove: Boolean) {
    private val beat = Beat()
    private val outdoors by lazy { Outdoors(width, height, beat) }

    /** Row of the edge of the Earth for each column. */
    private val limb = IntArray(width)
    private val sunX = width * 66 / 100

    init {
        val radius = width * 1.5f
        for (x in 0 until width) {
            val dx = x - width * 0.46f
            limb[x] = (height * 0.60f + radius - sqrt(radius * radius - dx * dx)).toInt()
        }
    }

    /** [progress] goes from 0, still dark, to 1. */
    fun draw(raster: Raster, progress: Float, clock: Float) {
        beat.update(clock, Speaker.YLVA, talks = false)
        if (isFromAbove) orbit(raster, progress) else outdoors.sunrise(raster, progress)
        lookingUp(raster, progress)
    }

    private fun orbit(raster: Raster, progress: Float) {
        raster.fillRect(0, 0, width, height, Palette.INK)
        for (star in 0 until 150) {
            val x = (Noise.at(star, 131) * width).toInt()
            raster.set(x, (Noise.at(star, 132) * height * 0.6f).toInt(), if (star % 5 == 0) Palette.CREAM else Palette.HAZE)
        }
        val reach = width * (0.10f + 0.75f * progress)
        for (x in 0 until width) {
            val y = limb[x]
            val warmth = 1f - abs(x - sunX) / reach
            raster.vertical(x, y, height - y, Palette.NIGHT)
            raster.vertical(x, y, 3, if (warmth > 0.6f) Palette.CREAM else if (warmth > 0.3f) Palette.LAMP else if (warmth > 0f) Palette.SODIUM else Palette.HAZE)
            raster.vertical(x, y - 3, 3, if (warmth > 0.3f) Palette.SODIUM else if (warmth > 0f) Palette.EMBER else Palette.DUSK)
            val depth = (12 + 46 * warmth.coerceAtLeast(0f)).toInt()
            raster.ditherRect(x, y + 3, 1, depth, if (warmth > 0.1f) Palette.HAZE else Palette.INDIGO, 9)
            // The aurora is a ring around the pole.
            val glow = Noise.smooth(x / 22f + beat.time * 0.25f, 141)
            if (glow > 0.35f && warmth < 0.4f) raster.ditherRect(x, y + 34 - (glow * 16).toInt(), 1, (glow * 22).toInt(), Palette.AURORA, (glow * 11).toInt())
        }
        for (town in 0 until 26) {
            val x = (Noise.at(town, 151) * width).toInt()
            raster.set(x, limb[x] + 40 + (Noise.at(town, 152) * height * 0.3f).toInt(), Palette.LAMP)
        }
        sun(raster, sunX, limb[sunX] + 14 - (progress * 26).toInt(), progress)
        ship(raster, width * 62 / 100, height * 44 / 100, progress)
    }

    private fun ship(raster: Raster, x: Int, y: Int, progress: Float) {
        val light = if (progress > 0.35f) Palette.LAMP else Palette.HAZE
        val sway = (sin(beat.time * 0.5f) * 2).toInt()
        raster.shift(0, sway)
        raster.fillRect(x, y, 40, 15, Palette.RUST)
        raster.fillRect(x, y + 11, 40, 4, light)
        for (fold in 0 until 5) raster.vertical(x + 6 + fold * 7, y, 15, Palette.EMBER)
        for (row in -14..14) raster.horizontal(x + 42 + row * row / 22, y + 7 + row, 3, if (row > 4) light else Palette.MIST)
        raster.line(x + 42, y + 7, x + 56, y + 7, light)
        for (step in 0 until 6) {
            raster.line(x - step * 9, y + 4, x - step * 9 - 9, y + 11, Palette.HAZE)
            raster.line(x - step * 9, y + 11, x - step * 9 - 9, y + 4, light)
        }
        raster.shift(0, -sway)
    }

    /** For a moment the picture opens on her eyes. */
    private fun lookingUp(raster: Raster, progress: Float) {
        if (progress < 0.32f || progress > 0.78f) return
        val opening = minOf(1f, (progress - 0.32f) / 0.05f, (0.78f - progress) / 0.05f)
        val half = (38 * opening).toInt()
        val middle = height * 36 / 100
        raster.fillRect(0, middle - half - 2, width, 2 * half + 4, Palette.LAMP)
        raster.window(0, middle - half, width, 2 * half)
        raster.fillRect(0, 0, width, 2 * half, Palette.INK)
        CloseUp.draw(raster, width / 2, half, beat.drawing, light = Palette.LAMP)
        raster.fullWindow()
    }

    companion object {
        /** The Sun with the light around it. */
        fun sun(raster: Raster, x: Int, y: Int, progress: Float) {
            for (ring in 4 downTo 1) raster.puff(x, y, (12 + ring * 11 * progress).toInt(), (9 + ring * 8 * progress).toInt(), if (ring > 2) Palette.EMBER else Palette.SODIUM, 5)
            raster.disc(x, y, 9, Palette.LAMP)
            raster.disc(x, y, 7, Palette.CREAM)
        }
    }
}
