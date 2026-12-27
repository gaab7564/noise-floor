package io.github.gaab7564.noisefloor.ui.scene

import io.github.gaab7564.noisefloor.core.story.Shot
import io.github.gaab7564.noisefloor.core.story.Speaker
import io.github.gaab7564.noisefloor.ui.gfx.Dither
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.math.cos
import kotlin.math.sin

/** The drawings of the dialogues that take place in the open. They fill the whole picture. */
class Outdoors(private val width: Int, private val height: Int, private val beat: Beat) {
    private val noon by lazy { Landscape(width, height, Hour.NOON, aurora = 0f) }
    private val night by lazy { Landscape(width, height, Hour.NIGHT, aurora = 0.8f) }
    private val houses by lazy { paintHouses() }

    /** The frozen lake at noon, two people seen from behind. */
    fun lake(raster: Raster, shot: Shot) {
        noon.update(beat.time)
        noon.draw(raster, beat.time, drift = 6f * sin(beat.time * 0.05f))
        bank(raster)
        people(raster, shot)
    }

    /** The lake again, with what everybody has been waiting for. [progress] goes from 0 to 1. */
    fun sunrise(raster: Raster, progress: Float) {
        noon.update(beat.time)
        noon.draw(raster, beat.time, withIce = false)
        val shore = noon.horizon
        val x = width * 70 / 100
        FinaleClosing.sun(raster, x, shore + 10 - (progress * 22).toInt(), progress)
        raster.fillRect(0, shore, width, height - shore, Palette.HAZE)
        raster.ditherRect(0, shore, width, height - shore, Palette.DUSK, 7)
        // The path of light on the ice grows towards whoever is looking.
        val reach = ((height - shore) * progress).toInt()
        for (row in 0 until reach) {
            val half = 4 + row / 3 + (Noise.at(row, beat.drawing / 3, 161) * 9).toInt()
            raster.ditherRect(x - half, shore + row, 2 * half, 1, if (row % 5 < 2) Palette.LAMP else Palette.SODIUM, 10)
        }
        bank(raster)
        people(raster, Shot.LAKE)
    }

    private fun bank(raster: Raster) {
        val x = width / 2 - 192
        raster.polygon(BANK, x, height - 60, Palette.HAZE)
        raster.polygon(BANK, x, height - 56, Palette.MIST)
        raster.polygon(BANK, x, height - 44, Palette.HAZE)
        raster.polygon(BANK, x, height - 30, Palette.DUSK)
    }

    private fun people(raster: Raster, shot: Shot) {
        val x = width / 2
        val y = height - 62
        coat(raster, x - 58, y)
        suitFromBehind(raster, x + 22, y + 2)
        if (Speaker.TOVE in shot.breathing) breath(raster, x - 47, y - 78)
    }

    /** A street of the old town at night, with a choir or with the sky of the last night of the year. */
    fun street(raster: Raster, shot: Shot) {
        night.update(beat.time)
        night.draw(raster, beat.time, withIce = false)
        if (shot == Shot.FIREWORKS) for (burst in 0..2) firework(raster, burst)
        raster.blit(houses, 0, 0, width, height, 0, 0, transparent = HOLE)
        if (shot == Shot.CHOIR) choir(raster)
        snow(raster)
        people(raster, shot)
    }

    private fun paintHouses(): Raster {
        val set = Raster(width, height)
        val street = height * 68 / 100
        for (y in street until height) for (x in 0 until width) {
            set.set(x, y, Dither.ramp(SNOW, (y - street) / (height - street).toFloat(), x, y))
        }
        // The houses get lower towards the end of the street.
        for (index in 0..2) {
            val wide = width * (22 - index * 5) / 100
            val tall = height * (54 - index * 11) / 100
            val from = width * intArrayOf(0, 22, 39)[index] / 100
            house(set, from - 6, street + 6 - index * 3, wide, tall, index * 2)
            house(set, width - from - wide + 6, street + 6 - index * 3, wide, tall, index * 2 + 1)
        }
        return set
    }

    private fun house(set: Raster, x: Int, ground: Int, w: Int, h: Int, salt: Int) {
        val wall = HOUSE_COLORS[salt % HOUSE_COLORS.size]
        set.fillRect(x, ground - h, w, h, wall)
        for (board in x until x + w step 4) set.vertical(board, ground - h, h, Palette.INK)
        set.fillRect(x - 3, ground - h - 7, w + 6, 8, Palette.MIST)
        set.fillRect(x - 3, ground - h - 1, w + 6, 3, Palette.DUSK)
        set.fillRect(x, ground - 5, w, 5, Palette.HAZE)
        val side = 13
        for (row in 0 until (h - 20) / 30) for (column in 0 until (w - 8) / 24) {
            val left = x + 8 + column * 24
            val top = ground - h + 12 + row * 30
            val dice = Noise.at(column, row, salt + 70)
            set.fillRect(left - 2, top - 2, side + 4, side + 6, Palette.CREAM)
            set.fillRect(left, top, side, side + 2, if (dice < 0.25f) Palette.INK else Palette.EMBER)
            if (dice > 0.5f) ShotPainter.paperStar(set, left + side / 2, top + side / 2, 6)
            else if (dice >= 0.25f) set.ditherRect(left, top, side, side + 2, Palette.LAMP, 9)
            set.fillRect(left - 3, top + side + 3, side + 6, 2, Palette.MIST)
        }
    }

    /** Children in white with candles on their heads, one behind the other. */
    private fun choir(raster: Raster) {
        val ground = height * 68 / 100 + 14
        for (singer in 0 until SINGERS) {
            val x = ((beat.time * 7f + singer * 19f) % (width + 60)).toInt() - 30
            val y = ground + singer % 3 * 2 - (if ((beat.drawing / 4 + singer) % 2 == 0) 1 else 0)
            raster.puff(x, y - 24, 11, 9, Palette.EMBER, 5)
            raster.polygon(GOWN, x, y, Palette.MIST)
            raster.polygon(GOWN_LIGHT, x, y, Palette.CREAM)
            raster.fillRect(x - 3, y - 14, 7, 2, Palette.BERRY)
            raster.fillRect(x - 2, y - 24, 5, 6, Palette.EMBER)
            raster.fillRect(x - 3, y - 26, 7, 2, Palette.PINE)
            for (flame in 0..2) if ((beat.drawing + singer + flame) % 5 != 0) raster.fillRect(x - 3 + flame * 3, y - 29, 1, 3, Palette.LAMP)
        }
    }

    private fun snow(raster: Raster) {
        for (flake in 0 until 60) {
            val speed = 10f + Noise.at(flake, 61) * 16f
            val x = (Noise.at(flake, 62) * width + sin(beat.time * 0.8f + flake) * 6f).toInt()
            val y = ((Noise.at(flake, 63) * height + beat.time * speed) % height).toInt()
            raster.set(x, y, if (flake % 3 == 0) Palette.CREAM else Palette.MIST)
        }
    }

    /** Sparks that spread, fall and go out. Each one lights the sky only once every few seconds. */
    private fun firework(raster: Raster, burst: Int) {
        val turn = beat.time / 3.4f + burst / 3f
        val age = turn % 1f
        val round = turn.toInt() * 3 + burst
        val x = width * (0.28f + 0.44f * Noise.at(round, 81))
        val y = height * (0.12f + 0.16f * Noise.at(round, 82))
        val color = SPARKS[round % SPARKS.size]
        if (age < 0.18f) {
            raster.fillRect(x.toInt(), (y + (0.18f - age) * height * 2).toInt(), 2, 5, Palette.LAMP)
            return
        }
        val spread = (age - 0.18f) / 0.82f
        val radius = 46f * (1f - (1f - spread) * (1f - spread))
        for (spark in 0 until 40) {
            if (Noise.at(spark, round, 83) < spread * spread) continue
            val angle = spark * 0.157f
            val reach = radius * (if (spark % 2 == 0) 1f else 0.62f)
            val sx = (x + cos(angle) * reach).toInt()
            val sy = (y + sin(angle) * reach + spread * spread * 22f).toInt()
            raster.fillRect(sx, sy, if (spread < 0.5f) 2 else 1, 2, if (spread < 0.25f) Palette.CREAM else color)
        }
    }

    /** The launch pad behind its fence, on the morning of the last day. */
    fun fence(raster: Raster, shot: Shot) {
        noon.update(beat.time)
        noon.draw(raster, beat.time, drift = 20f)
        val ground = height * 74 / 100
        raster.fillRect(0, ground, width, height - ground, Palette.HAZE)
        raster.ditherRect(0, ground, width, 14, Palette.MIST, 8)
        LaunchPad.draw(raster, width * 64 / 100, ground, tall = height * 56 / 100, litAbove = 0, clock = beat.time)
        for (post in -10..width - 1 step 46) raster.fillRect(post, ground - 34, 3, 60, Palette.INK)
        raster.fillRect(0, ground - 34, width, 2, Palette.INK)
        for (wire in -60..width - 1 step 9) {
            raster.line(wire, ground - 32, wire + 50, ground + 24, Palette.NIGHT)
            raster.line(wire + 50, ground - 32, wire, ground + 24, Palette.NIGHT)
        }
        bank(raster)
        people(raster, shot)
    }

    /** Tove from behind: hat, long coat, hands in the pockets. */
    private fun coat(raster: Raster, x: Int, ground: Int) {
        val sway = if (beat.talks(Speaker.TOVE) && beat.drawing % 8 < 4) 1 else 0
        lit(raster, COAT, x, ground, Palette.NIGHT, Palette.LAMP)
        raster.polygon(COAT_FOLD, x, ground, Palette.INK)
        raster.fillRect(x - 9, ground, 7, 6, Palette.INK)
        raster.fillRect(x + 3, ground, 7, 6, Palette.INK)
        lit(raster, WOOL_HAT, x + sway, ground, Palette.BERRY, Palette.BLUSH)
        raster.polygon(HAT_EDGE, x + sway, ground, Palette.WINE)
        raster.polygon(SCARF, x, ground, Palette.WINE)
    }

    private fun suitFromBehind(raster: Raster, x: Int, ground: Int) {
        val turn = if (beat.talks(Speaker.YLVA) && beat.drawing % 10 < 5) 1 else 0
        lit(raster, SUIT_LEGS, x, ground, Palette.INK, Palette.LAMP)
        lit(raster, SUIT_BODY, x, ground, Palette.NIGHT, Palette.LAMP)
        raster.fillRect(x - 7, ground - 62, 14, 21, Palette.INDIGO)
        raster.fillRect(x - 7, ground - 62, 14, 1, Palette.HAZE)
        raster.fillRect(x - 4, ground - 57, 5, 2, Palette.AURORA)
        raster.fillRect(x - 11, ground - 38, 22, 2, Palette.DUSK)
        lit(raster, HOOD, x + turn, ground, Palette.NIGHT, Palette.LAMP)
        // The visor wraps around the side of the head: a sliver of it shows even from behind.
        raster.fillRect(x + 8 + turn, ground - 82, 2, 6, Palette.SODIUM)
        raster.fillRect(x + 8 + turn, ground - 82, 2, 2, Palette.LAMP)
    }

    /** Warm air in the cold. */
    private fun breath(raster: Raster, x: Int, y: Int) {
        val age = beat.time % 2.8f / 1.5f
        if (age >= 1f) return
        val radius = 3 + (age * 7).toInt()
        raster.puff(x + radius + (age * 14).toInt(), y - (age * 8).toInt(), radius * 3 / 2, radius, Palette.CREAM, (14 * (1 - age)).toInt())
    }

    private companion object {
        const val HOLE = 0
        const val SINGERS = 12

        val SNOW = intArrayOf(Palette.MIST, Palette.HAZE, Palette.DUSK, Palette.INDIGO)
        val HOUSE_COLORS = intArrayOf(Palette.RUST, Palette.INDIGO, Palette.WINE, Palette.RUST, Palette.PINE, Palette.INDIGO)
        val SPARKS = intArrayOf(Palette.ROSE, Palette.LAMP, Palette.AURORA, Palette.BLUSH)

        val GOWN = intArrayOf(-2, -19, 4, -19, 7, 0, -6, 0)
        val GOWN_LIGHT = intArrayOf(-2, -19, 1, -19, 1, 0, -6, 0)

        // Figures seen from behind, relative to the middle of the feet.
        val BANK = intArrayOf(0, 14, 40, 6, 96, 2, 170, 0, 250, 3, 320, 9, 384, 18, 384, 80, 0, 80)
        val COAT = intArrayOf(-8, -66, 8, -66, 15, -58, 18, -40, 21, 0, -21, 0, -18, -40, -15, -58)
        val COAT_FOLD = intArrayOf(1, -44, 4, 0, -1, 0)
        val WOOL_HAT = intArrayOf(-9, -74, -10, -84, -6, -91, 0, -94, 6, -91, 10, -84, 9, -74)
        val HAT_EDGE = intArrayOf(-10, -78, 10, -78, 10, -73, -10, -73)
        val SCARF = intArrayOf(-9, -73, 9, -73, 11, -64, -11, -64)
        val SUIT_LEGS = intArrayOf(-11, -40, 11, -40, 12, 0, 3, 0, 1, -32, -1, -32, -3, 0, -12, 0)
        val SUIT_BODY = intArrayOf(-7, -72, 7, -72, 15, -67, 19, -48, 20, -32, 15, -31, 12, -50, 11, -36, -11, -36, -12, -50, -15, -31, -20, -32, -19, -48, -15, -67)
        val HOOD = intArrayOf(-7, -72, -10, -79, -9, -87, -5, -92, 1, -94, 7, -91, 10, -85, 9, -77, 6, -72)
    }
}
