package io.github.gaab7564.noisefloor.ui.scene

import io.github.gaab7564.noisefloor.ui.gfx.Dither
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.math.sin

/**
 * The launch. The sunlight already passes above the city and touches whatever is tall enough.
 *
 * @param lightHeight metres above the ground where the sunlight begins
 */
class FinaleOpening(private val width: Int, private val height: Int, lightHeight: Double) {
    private val landscape = Landscape(width, height, Hour.NOON, aurora = 0f)
    private val rocketX = width * 58 / 100
    private val shore = height * 72 / 100
    private val tall = height * 66 / 100
    private val litAbove = (lightHeight * tall / LaunchPad.METRES).toInt().coerceAtLeast(1)

    /** Everything between the city and the stars, one above the other. */
    private val sky = Raster(width, height * SCREENS)

    init {
        for (y in 0 until sky.height) for (x in 0 until width) {
            sky.set(x, y, Dither.ramp(COLORS, y / sky.height.toFloat(), x, y))
        }
        for (star in 0 until width * height / 260) {
            val y = (Noise.at(star, 101) * Noise.at(star, 102) * sky.height * 0.8f).toInt()
            sky.set((Noise.at(star, 103) * width).toInt(), y, if (star % 4 == 0) Palette.CREAM else Palette.HAZE)
        }
    }

    fun ground(raster: Raster, clock: Float) {
        backdrop(raster, clock, fall = 0)
        LaunchPad.draw(raster, rocketX, shore + 8, tall, litAbove, clock)
    }

    private fun backdrop(raster: Raster, clock: Float, fall: Int) {
        landscape.update(clock)
        raster.shift(0, fall)
        landscape.draw(raster, clock, drift = 10f)
        raster.fillRect(0, shore, width, height - shore, Palette.HAZE)
        raster.ditherRect(0, shore, width, 12, Palette.MIST, 9)
        raster.ditherRect(0, shore + 24, width, height - shore, Palette.DUSK, 8)
        raster.shift(0, -fall)
    }

    /** [progress] goes from 0 to 1; afterwards the rocket keeps climbing out of the picture. */
    fun flight(raster: Raster, progress: Float, clock: Float) {
        val time = (clock * Sky.DRAWINGS_PER_SECOND).toInt() / Sky.DRAWINGS_PER_SECOND
        val shake = if (progress < 0.35f) (sin(time * 61f) * 1.6f).toInt() else 0
        val climb = progress.coerceAtMost(1f)
        // For a while the rocket rises, then the camera follows it and the land falls away.
        val rise = (climb / 0.22f).coerceAtMost(1f).let { it * it } * height * 0.16f
        val fall = ((climb - 0.16f).coerceAtLeast(0f) / 0.84f).let { it * it * (3 - 2 * it) } * height * (SCREENS - 1)
        val top = sky.height - height - fall.toInt()
        raster.blit(sky, 0, top.coerceAtLeast(0), width, height, 0, 0)
        if (fall < height) backdrop(raster, clock, fall.toInt())
        val bottom = shore + 4 - rise.toInt() + shake
        if (fall < height) smoke(raster, bottom, shore + 8 + fall.toInt(), time)
        val size = (tall * (1f - 0.45f * climb)).toInt()
        flame(raster, bottom, size, time, climb)
        LaunchPad.rocket(raster, rocketX + shake, bottom, size, litAbove = maxOf(1, (litAbove * (1f - climb * 6f)).toInt()))
    }

    private fun flame(raster: Raster, y: Int, size: Int, time: Float, climb: Float) {
        val flicker = Noise.at((time * 12f).toInt(), 111)
        val length = (size * (0.5f + 0.18f * flicker) * (1f + climb * 0.5f)).toInt()
        for (row in 0 until length) {
            val along = row / length.toFloat()
            val half = (size * (0.045f + 0.05f * climb + 0.05f * sin(along * 3f)) * (1f - along * along) + 1f).toInt()
            raster.horizontal(rocketX - half, y + row, 2 * half, if (along < 0.55f) Palette.SODIUM else Palette.EMBER)
            raster.horizontal(rocketX - half / 2, y + row, half, if (along < 0.4f) Palette.CREAM else Palette.LAMP)
        }
    }

    private fun smoke(raster: Raster, from: Int, ground: Int, time: Float) {
        for (puff in 0 until 40) {
            val side = Noise.at(puff, 121) * 2f - 1f
            val age = (Noise.at(puff, 122) + time * 0.35f) % 1f
            val radius = (8 + age * 30).toInt()
            val x = rocketX + (side * (18 + age * width * 0.34f)).toInt()
            val y = ground - (age * 16 * Noise.at(puff, 123)).toInt()
            raster.puff(x, y, radius * 3 / 2, radius, if (puff % 3 == 0) Palette.LAMP else Palette.CREAM, (15 * (1f - age * 0.7f)).toInt())
        }
        for (puff in 0 until 12) {
            val y = from + (ground - from) * puff / 12 + 20
            if (y < ground) raster.puff(rocketX + (sin(time * 3f + puff) * 4).toInt(), y, 12 + puff, 10, Palette.CREAM, 9)
        }
    }

    private companion object {
        /** Height of the climb, in pictures. */
        const val SCREENS = 4

        val COLORS = intArrayOf(
            Palette.INK, Palette.INK, Palette.INK, Palette.NIGHT, Palette.NIGHT, Palette.INDIGO, Palette.INDIGO, Palette.DUSK, Palette.DUSK,
            Palette.INDIGO, Palette.INDIGO, Palette.NIGHT,
        )
    }
}
