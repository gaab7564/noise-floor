package io.github.gaab7564.noisefloor.ui.scene

import io.github.gaab7564.noisefloor.ui.gfx.Dither
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.math.pow
import kotlin.math.sin

/** The light above the horizon. In these weeks the Sun is never up, but noon is not black. */
enum class Hour(internal val ramp: IntArray) {
    NIGHT(intArrayOf(Palette.INK, Palette.INK, Palette.NIGHT, Palette.NIGHT, Palette.INDIGO, Palette.DUSK)),

    /** The warm colours come early in the ramp because the mountains hide the last third of the sky. */
    NOON(
        intArrayOf(
            Palette.NIGHT, Palette.INDIGO, Palette.INDIGO, Palette.DUSK, Palette.DUSK, Palette.HAZE, Palette.HAZE,
            Palette.BLUSH, Palette.LAMP, Palette.SODIUM, Palette.SODIUM, Palette.EMBER, Palette.EMBER,
        ),
    ),
    DAY(intArrayOf(Palette.DUSK, Palette.HAZE, Palette.HAZE, Palette.MIST, Palette.MIST, Palette.BLUSH, Palette.LAMP, Palette.LAMP, Palette.CREAM)),
}

/**
 * Sky, stars and aurora in a picture of their own, redrawn twelve times a second like the rest of the
 * animation. The aurora is made of curtains: a wavy lower edge, sharp, and rays that fade upwards.
 *
 * @param horizon row where the sky meets the land
 * @param strength brightness of the aurora, from 0 to 1
 */
class Sky(private val width: Int, private val horizon: Int, private val hour: Hour, private val strength: Float) {
    val picture = Raster(width, horizon)
    private val still = Raster(width, horizon)
    private var drawing = -1

    init {
        for (y in 0 until horizon) for (x in 0 until width) {
            still.pixels[y * width + x] = Dither.ramp(hour.ramp, y / horizon.toFloat(), x, y)
        }
        val count = width * horizon / when (hour) {
            Hour.NIGHT -> 420
            Hour.NOON -> 1800
            Hour.DAY -> Int.MAX_VALUE
        }
        for (star in 0 until count) {
            val x = (Noise.at(star, 1) * width).toInt()
            val y = (Noise.at(star, 2).pow(1.4f) * horizon * 0.8f).toInt()
            still.set(x, y, if (Noise.at(star, 3) > 0.8f) Palette.CREAM else Palette.HAZE)
        }
    }

    fun update(clock: Float) {
        val next = (clock * DRAWINGS_PER_SECOND).toInt()
        if (next == drawing) return
        drawing = next
        still.pixels.copyInto(picture.pixels)
        val time = next / DRAWINGS_PER_SECOND
        if (strength <= 0f) return
        curtain(time, 0, base = 0.40f, height = 0.40f, gain = 0.6f)
        curtain(time, 1, base = 0.56f, height = 0.44f, gain = 1.0f)
        curtain(time, 2, base = 0.74f, height = 0.32f, gain = 0.75f)
    }

    private fun curtain(time: Float, index: Int, base: Float, height: Float, gain: Float) {
        val salt = index * 10
        for (x in 0 until width) {
            val u = x / 100f
            val sway = sin(u * 1.1f + time * 0.10f + index * 2.1f) * 0.6f + sin(u * 2.7f - time * 0.17f + index) * 0.25f +
                (Noise.smooth(u * 5f + time * 0.2f, salt) - 0.5f) * 0.3f
            val edge = horizon * (base + sway * 0.11f)
            val presence = ((Noise.smooth(u * 0.9f - time * 0.04f, salt + 1) - 0.28f) * 1.9f).coerceIn(0f, 1f)
            if (presence == 0f) continue
            val ray = 0.45f + 0.55f * Noise.rough(u * 16f + time * 0.5f, salt + 2)
            val tall = horizon * height * (0.55f + 0.45f * Noise.smooth(u * 3f + time * 0.15f, salt + 4)) * (0.6f + 0.4f * ray)
            column(x, edge, tall, presence * ray * gain * strength)
        }
    }

    private fun column(x: Int, edge: Float, tall: Float, light: Float) {
        val top = (edge - tall).toInt().coerceAtLeast(0)
        val bottom = (edge + 5f).toInt().coerceAtMost(horizon - 1)
        for (y in top..bottom) {
            val above = (edge - y) / tall
            val shape = if (above < 0f) 1f + (y - edge) * -0.2f else (1f - above) * (1f - above)
            glow(x, y, light * shape, above > 0.62f)
        }
    }

    /** Adds light to a pixel by moving it along the greens of the palette. */
    private fun glow(x: Int, y: Int, light: Float, high: Boolean) {
        val at = y * width + x
        val under = picture.pixels[at]
        val color = when {
            light > 0.86f -> dithered(x, y, (light - 0.86f) / 0.14f, Palette.AURORA, Palette.GLOW)
            light > 0.52f -> dithered(x, y, (light - 0.52f) / 0.34f, Palette.MOSS, Palette.AURORA)
            light > 0.24f -> dithered(x, y, (light - 0.24f) / 0.28f, Palette.PINE, Palette.MOSS)
            light > 0.03f -> dithered(x, y, (light - 0.03f) / 0.21f, under, if (high) Palette.INDIGO else Palette.PINE)
            else -> under
        }
        if (rank(color) >= rank(under)) picture.pixels[at] = color
    }

    private fun dithered(x: Int, y: Int, value: Float, low: Int, high: Int): Int =
        if (Dither.covers(x, y, (value * 16f + 0.5f).toInt())) high else low

    /** Order of brightness of the aurora colours, so that a faint curtain never darkens a bright one. */
    private fun rank(color: Int): Int = when (color) {
        Palette.GLOW -> 4
        Palette.AURORA -> 3
        Palette.MOSS -> 2
        Palette.PINE -> 1
        else -> 0
    }

    companion object {
        const val DRAWINGS_PER_SECOND = 12f
    }
}
