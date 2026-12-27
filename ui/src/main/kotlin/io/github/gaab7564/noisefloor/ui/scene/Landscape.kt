package io.github.gaab7564.noisefloor.ui.scene

import io.github.gaab7564.noisefloor.ui.gfx.Dither
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.math.abs
import kotlin.math.sin

/**
 * Nattvik seen from the ice: sky, mountains, the city on the far shore and its reflection. The still parts
 * are painted once on transparent layers that slide at different speeds.
 */
class Landscape(private val width: Int, private val height: Int, private val hour: Hour, aurora: Float) {
    val horizon = (height * 0.60f).toInt()
    private val sky = Sky(width, horizon, hour, aurora)
    private val mountains = Raster(width + 60, horizon)
    private val city = Raster(width + 90, horizon + 4)
    private val noon = hour != Hour.NIGHT

    init {
        paintMountains()
        paintCity()
    }

    fun update(clock: Float) = sky.update(clock)

    /**
     * Draws everything at (0, 0). [drift] slides the layers, by at most fifty pixels. Without [withIce] the
     * picture ends at the shore.
     */
    fun draw(raster: Raster, clock: Float, drift: Float = 0f, withIce: Boolean = true) {
        raster.blit(sky.picture, 0, 0, width, horizon, 0, 0)
        raster.blit(mountains, 20 + (drift * 0.3f).toInt(), 0, width, horizon, 0, 0)
        steam(raster, clock, drift)
        raster.blit(city, 30 + (drift * 0.6f).toInt(), 0, width, horizon + 4, 0, 0)
        beacons(raster, clock, drift)
        if (withIce) ice(raster, clock)
    }

    private fun paintMountains() {
        ridge(peak = 0.52f, base = 0.86f, stretch = 74f, salt = 21, light = if (noon) Palette.MIST else Palette.DUSK, dark = if (noon) Palette.HAZE else Palette.INDIGO)
        ridge(peak = 0.70f, base = 0.96f, stretch = 52f, salt = 47, light = if (noon) Palette.HAZE else Palette.INDIGO, dark = if (noon) Palette.DUSK else Palette.NIGHT)
    }

    /** One chain of mountains. Snow catches the light on the slopes that face left. */
    private fun ridge(peak: Float, base: Float, stretch: Float, salt: Int, light: Int, dark: Int) {
        fun crest(x: Int): Float {
            val shape = 1f - abs(Noise.rough(x / stretch, salt) * 2f - 1f)
            return horizon * (base - (base - peak) * shape) + Noise.at(x / 3, salt + 5) * 2f
        }
        for (x in 0 until mountains.width) {
            val top = crest(x)
            val slope = crest(x + 5) - crest(x - 5)
            for (y in top.toInt() until horizon) {
                val depth = y - top
                // Ribs of rock run down from the crest and lean with the slope.
                val rib = Noise.smooth((x + depth * (if (slope > 0) 0.5f else -0.5f)) / 7f, salt + 9)
                val lit = slope < 0 && rib > 0.32f + depth * 0.006f || slope >= 0 && rib > 0.80f
                mountains.set(x, y, if (lit) light else dark)
            }
        }
    }

    private fun paintCity() {
        val far = if (noon) Palette.DUSK else Palette.INDIGO
        val near = if (noon) Palette.INDIGO else Palette.NIGHT
        blocks(salt = 3, tallest = 0.16f, step = 13, color = far, windows = 0.10f)
        headframe((city.width * 0.24f).toInt(), far)
        launchPad((city.width * 0.86f).toInt(), far)
        blocks(salt = 8, tallest = 0.24f, step = 21, color = near, windows = 0.26f)
        tower((city.width * 0.60f).toInt(), near)
        city.fillRect(0, horizon - 3, city.width, 3, if (noon) Palette.MIST else Palette.HAZE)
        city.fillRect(0, horizon, city.width, 4, if (noon) Palette.HAZE else Palette.DUSK)
    }

    private fun blocks(salt: Int, tallest: Float, step: Int, color: Int, windows: Float) {
        var x = -4
        var index = 0
        while (x < city.width) {
            val wide = (step * (0.6f + Noise.at(index, salt) * 0.9f)).toInt()
            // The skyline is highest around the middle and leaves the shores to the snow.
            val along = 1f - abs(x / city.width.toFloat() * 2f - 1.06f)
            val tall = (horizon * tallest * (0.25f + 0.75f * Noise.at(index, salt + 1)) * (0.35f + 0.65f * along)).toInt() + 5
            if (Noise.at(index, salt + 2) > 0.12f) building(x, horizon - 2 - tall, wide, tall, color, windows, index * 31 + salt)
            x += wide + (Noise.at(index, salt + 3) * 5).toInt()
            index++
        }
    }

    private fun building(x: Int, y: Int, w: Int, h: Int, color: Int, windows: Float, salt: Int) {
        city.fillRect(x, y, w, h, color)
        city.horizontal(x, y, w, if (noon) Palette.CREAM else Palette.HAZE)
        if (Noise.at(salt, 4) > 0.6f) city.vertical(x + w / 2, y - 5, 5, color)
        for (row in 0 until (h - 5) / 5) for (column in 0 until (w - 3) / 4) {
            val dice = Noise.at(column, row, salt)
            if (dice < windows) {
                val lamp = if (dice < windows * 0.35f) Palette.SODIUM else Palette.LAMP
                city.fillRect(x + 2 + column * 4, y + 4 + row * 5, 2, 2, lamp)
            }
        }
    }

    /** The old mine: a steel tower with a wheel. */
    private fun headframe(x: Int, color: Int) {
        val top = horizon - (horizon * 0.27f).toInt()
        city.line(x, top, x - 13, horizon, color)
        city.line(x + 1, top, x - 12, horizon, color)
        city.line(x + 10, top, x + 10, horizon, color)
        city.line(x + 11, top, x + 11, horizon, color)
        for (step in 0..4) city.line(x - step * 2, top + 8 + step * 7, x + 10, top + 4 + step * 7, color)
        city.circle(x + 5, top - 2, 6, color)
        city.circle(x + 5, top - 2, 5, color)
        city.line(x - 1, top - 2, x + 11, top - 2, color)
        city.fillRect(x + 12, horizon - 13, 18, 13, color)
    }

    /** The company building, with the only sign that is always lit. */
    private fun tower(x: Int, color: Int) {
        val top = horizon - (horizon * 0.40f).toInt()
        val tall = horizon - 2 - top
        city.fillRect(x, top, 20, tall, color)
        city.fillRect(x + 4, top - 7, 12, 7, color)
        city.vertical(x + 9, top - 20, 13, color)
        city.vertical(x, top, tall, if (noon) Palette.MIST else Palette.DUSK)
        for (row in 0 until tall / 4) {
            if (Noise.at(row, 77) > 0.35f) city.horizontal(x + 3, top + 12 + row * 4, 4 + (Noise.at(row, 78) * 11).toInt(), Palette.LAMP)
        }
        city.fillRect(x + 3, top + 3, 14, 5, Palette.EMBER)
        city.fillRect(x + 5, top + 5, 10, 1, Palette.LAMP)
    }

    /** Far away on the right: the gantry of the launch site and what stands next to it. */
    private fun launchPad(x: Int, color: Int) {
        val top = horizon - (horizon * 0.33f).toInt()
        for (y in top until horizon step 5) {
            city.line(x, y, x + 6, y + 5, color)
            city.line(x + 6, y, x, y + 5, color)
        }
        city.vertical(x, top, horizon - top, color)
        city.vertical(x + 6, top, horizon - top, color)
        city.fillRect(x + 10, top + 9, 5, horizon - top - 9, if (noon) Palette.CREAM else Palette.MIST)
        city.vertical(x + 14, top + 9, horizon - top - 9, color)
        city.vertical(x + 12, top + 5, 4, if (noon) Palette.CREAM else Palette.MIST)
        city.horizontal(x + 6, top + 14, 4, color)
        city.horizontal(x + 6, top + 26, 4, color)
    }

    private fun steam(raster: Raster, clock: Float, drift: Float) {
        val time = (clock * Sky.DRAWINGS_PER_SECOND).toInt() / Sky.DRAWINGS_PER_SECOND
        val chimney = (city.width * 0.42f).toInt() - 30 - (drift * 0.6f).toInt()
        val color = if (noon) Palette.CREAM else Palette.HAZE
        for (puff in 0 until 14) {
            val age = (puff / 14f + time * 0.05f) % 1f
            val x = chimney + age * 70f + sin(age * 9f + puff) * 3f
            val y = horizon * 0.80f - age * horizon * 0.26f
            val radius = (3 + age * 9).toInt()
            raster.puff(x.toInt(), y.toInt(), radius * 5 / 4, radius * 3 / 4, color, (13 * (1f - age)).toInt())
        }
    }

    private fun beacons(raster: Raster, clock: Float, drift: Float) {
        val shift = 30 + (drift * 0.6f).toInt()
        val on = clock % 2.4f < 0.5f
        val color = if (on) Palette.ALARM else Palette.RUST
        raster.fillRect((city.width * 0.60f).toInt() + 9 - shift, horizon - (horizon * 0.40f).toInt() - 21, 2, 2, color)
        raster.fillRect((city.width * 0.86f).toInt() - shift, horizon - (horizon * 0.33f).toInt() - 2, 2, 2, color)
    }

    /** Ice mirrors whatever is above it, stretched and broken into horizontal strokes. */
    private fun ice(raster: Raster, clock: Float) {
        val time = (clock * 6f).toInt()
        for (y in horizon + 4 until height) {
            val depth = y - horizon - 4
            val source = horizon - 6 - (depth * 1.25f).toInt()
            val span = 3 + depth / 9
            for (x in 0 until width) {
                val stroke = Noise.at(x / (4 + depth / 6), y / 2, 5)
                val wobble = ((stroke - 0.5f) * span * 2f).toInt()
                val under = if (depth < 26) Palette.DUSK else if (depth < 60) Palette.INDIGO else Palette.NIGHT
                var color = under
                if (source >= 0) {
                    val seen = raster.get((x + wobble).coerceIn(0, width - 1), source)
                    val keeps = Dither.covers(x, y, (12 - depth / 9).coerceAtLeast(3))
                    if (keeps && stroke > 0.25f) color = dimmed(seen)
                }
                if (stroke > 0.972f && (x + y + time) % 5 != 0) color = if (noon) Palette.MIST else Palette.HAZE
                raster.set(x, y, color)
            }
        }
    }

    private fun dimmed(color: Int): Int = when (color) {
        Palette.GLOW -> Palette.AURORA
        Palette.AURORA -> Palette.MOSS
        Palette.MOSS -> Palette.PINE
        Palette.LAMP -> Palette.SODIUM
        Palette.SODIUM -> Palette.EMBER
        Palette.CREAM -> Palette.MIST
        Palette.MIST -> Palette.HAZE
        Palette.BLUSH -> Palette.HAZE
        Palette.HAZE -> Palette.DUSK
        else -> color
    }
}
