package io.github.gaab7564.noisefloor.ui.scene

import io.github.gaab7564.noisefloor.core.story.Shot
import io.github.gaab7564.noisefloor.core.story.Speaker
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.math.cos
import kotlin.math.sin

/**
 * The drawings of the dialogues. Each one is composed on a 384 x 288 frame; on a smaller screen the edges
 * are cut off, so nothing important may be near them.
 */
class ShotPainter(private val width: Int, private val height: Int) {
    private val lake by lazy { Landscape(width, height, Hour.NOON, aurora = 0f) }
    private val window by lazy { Landscape(150, 150, Hour.NIGHT, aurora = 1f) }

    private var speaker = Speaker.TOVE
    private var talking = false
    private var time = 0f

    /** Number of the current drawing: the figures move twelve times a second, not sixty. */
    private var drawing = 0

    /** Draws a shot at the origin of the current window. [talks] makes the speaker move. */
    fun draw(raster: Raster, shot: Shot, clock: Float, who: Speaker, talks: Boolean) {
        speaker = who
        talking = talks
        drawing = (clock * Sky.DRAWINGS_PER_SECOND).toInt()
        time = drawing / Sky.DRAWINGS_PER_SECOND
        if (shot == Shot.LAKE) {
            lake(raster)
            return
        }
        raster.shift((width - FRAME_WIDTH) / 2, (height - FRAME_HEIGHT) / 2)
        when (shot) {
            Shot.BENCH -> bench(raster)
            Shot.RUNNER -> runner(raster)
            else -> resistor(raster)
        }
        raster.shift(-(width - FRAME_WIDTH) / 2, -(height - FRAME_HEIGHT) / 2)
    }

    // The frozen lake at noon, two people seen from behind.

    private fun lake(raster: Raster) {
        lake.update(time)
        lake.draw(raster, time, drift = 6f * sin(time * 0.05f))
        val x = width / 2
        val y = height - 62
        raster.polygon(BANK, x - 192, height - 60, Palette.HAZE)
        raster.polygon(BANK, x - 192, height - 56, Palette.MIST)
        raster.polygon(BANK, x - 192, height - 44, Palette.HAZE)
        raster.polygon(BANK, x - 192, height - 30, Palette.DUSK)
        coat(raster, x - 58, y)
        suitFromBehind(raster, x + 22, y + 2)
        breath(raster, x - 47, y - 78)
    }

    /** Tove from behind: hat, long coat, hands in the pockets. */
    private fun coat(raster: Raster, x: Int, ground: Int) {
        val sway = if (talking && speaker == Speaker.TOVE && drawing % 8 < 4) 1 else 0
        lit(raster, COAT, x, ground, Palette.NIGHT, Palette.LAMP)
        raster.polygon(COAT_FOLD, x, ground, Palette.INK)
        raster.fillRect(x - 9, ground, 7, 6, Palette.INK)
        raster.fillRect(x + 3, ground, 7, 6, Palette.INK)
        lit(raster, WOOL_HAT, x + sway, ground, Palette.BERRY, Palette.BLUSH)
        raster.polygon(HAT_EDGE, x + sway, ground, Palette.WINE)
        raster.polygon(SCARF, x, ground, Palette.WINE)
    }

    private fun suitFromBehind(raster: Raster, x: Int, ground: Int) {
        val turn = if (talking && speaker == Speaker.YLVA && drawing % 10 < 5) 1 else 0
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
        val age = time % 2.8f / 1.5f
        if (age >= 1f) return
        val radius = 3 + (age * 7).toInt()
        raster.puff(x + radius + (age * 14).toInt(), y - (age * 8).toInt(), radius * 3 / 2, radius, Palette.CREAM, (14 * (1 - age)).toInt())
    }

    // The workshop: Tove at her bench under the lamp.

    private fun bench(raster: Raster) {
        wall(raster)
        workshopWindow(raster, 40, 34, 112, 118)
        shelf(raster, 214, 52)
        warmWall(raster, from = 150)
        lampLight(raster, 262, 96, spread = 88, floor = 214)

        val nod = if (talking && speaker == Speaker.TOVE) SHAKE[drawing / 2 % 6] else 0
        lit(raster, CARDIGAN, 0, 0, Palette.INDIGO, Palette.LAMP, dx = 2, dy = 0)
        raster.polygon(CARDIGAN_SHADE, 0, 0, Palette.NIGHT)
        profile(raster, 158, 98 + nod)

        raster.fillRect(0, 214, 384, 74, Palette.INK)
        raster.fillRect(0, 212, 384, 5, Palette.RUST)
        raster.fillRect(176, 212, 170, 2, Palette.EMBER)
        raster.fillRect(214, 212, 98, 1, Palette.LAMP)
        oscilloscope(raster, 292, 156)
        mug(raster, 84, 194)
        forearm(raster)
        lamp(raster, 262, 96)
    }

    private fun wall(raster: Raster) {
        raster.fillRect(0, 0, 384, 288, Palette.NIGHT)
        for (board in 0 until 16) raster.vertical(board * 24, 0, 214, Palette.INK)
        raster.ditherRect(0, 0, 384, 40, Palette.INK, 8)
    }

    /** The side of the room that the lamp reaches, brighter to the right. */
    private fun warmWall(raster: Raster, from: Int) {
        for (level in 1..5) raster.ditherRect(from + level * 22, 0, 384, 214, Palette.RUST, level)
    }

    /** The city at night behind glass, with a paper star hanging in front of it. */
    private fun workshopWindow(raster: Raster, x: Int, y: Int, w: Int, h: Int) {
        window.update(time)
        raster.fillRect(x - 6, y - 6, w + 12, h + 12, Palette.INK)
        val inside = windowPicture ?: Raster(150, 150).also { windowPicture = it }
        inside.fullWindow()
        window.draw(inside, time)
        raster.blit(inside, 18, 12, w, h, x, y)
        snowfall(raster, x, y, w, h)
        raster.fillRect(x + w / 2 - 2, y, 4, h, Palette.INK)
        raster.fillRect(x, y + h * 2 / 3, w, 4, Palette.INK)
        raster.fillRect(x - 10, y + h + 4, w + 20, 5, Palette.DUSK)
        raster.fillRect(x - 8, y + h + 1, w + 16, 4, Palette.MIST)
        raster.vertical(x + 28, y, 22, Palette.INK)
        paperStar(raster, x + 28, y + 38, 19, sway = sin(time * 0.7f) * 0.06f)
    }

    private var windowPicture: Raster? = null

    private fun snowfall(raster: Raster, x: Int, y: Int, w: Int, h: Int) {
        for (flake in 0 until 26) {
            val speed = 9f + Noise.at(flake, 61) * 12f
            val fx = x + (Noise.at(flake, 62) * w + sin(time * 0.8f + flake) * 5f).toInt()
            val fy = y + ((Noise.at(flake, 63) * h + time * speed) % h).toInt()
            if (fx in x until x + w) raster.set(fx, fy, if (flake % 3 == 0) Palette.CREAM else Palette.MIST)
        }
    }

    private fun shelf(raster: Raster, x: Int, y: Int) {
        for (row in 0..1) {
            val base = y + row * 40
            raster.fillRect(x, base, 160, 3, Palette.RUST)
            raster.fillRect(x, base, 160, 1, Palette.EMBER)
            var at = x + 4
            var index = row * 20
            while (at < x + 148) {
                val w = 6 + (Noise.at(index, 31) * 14).toInt()
                val h = 10 + (Noise.at(index, 32) * 18).toInt()
                val color = when ((Noise.at(index, 33) * 5).toInt()) {
                    0 -> Palette.WINE
                    1 -> Palette.INDIGO
                    2 -> Palette.PINE
                    else -> Palette.INK
                }
                raster.fillRect(at, base - h, w, h, color)
                raster.vertical(at, base - h, h, Palette.DUSK)
                if (color == Palette.PINE) raster.fillRect(at + 2, base - h + 3, w - 4, 3, Palette.MOSS)
                at += w + 2
                index++
            }
        }
    }

    /** A cone of light made of two dithered layers, brighter near the lamp. */
    private fun lampLight(raster: Raster, x: Int, y: Int, spread: Int, floor: Int) {
        for (row in y until floor) {
            val half = 14 + (row - y) * spread / (floor - y)
            raster.ditherRect(x - half, row, half * 2, 1, Palette.EMBER, 5)
            raster.ditherRect(x - half * 2 / 3, row, half * 4 / 3, 1, Palette.SODIUM, 3)
        }
    }

    private fun lamp(raster: Raster, x: Int, y: Int) {
        raster.line(x + 6, y - 14, x + 52, y - 44, Palette.HAZE)
        raster.line(x + 6, y - 13, x + 52, y - 43, Palette.INK)
        raster.line(x + 52, y - 44, x + 70, y + 40, Palette.INK)
        raster.line(x + 53, y - 44, x + 71, y + 40, Palette.HAZE)
        raster.polygon(LAMP_SHADE, x, y, Palette.INK)
        raster.line(x - 10, y - 14, x - 22, y, Palette.EMBER)
        raster.fillRect(x - 18, y, 36, 3, Palette.LAMP)
        raster.fillRect(x - 10, y, 20, 2, Palette.CREAM)
    }

    /** A face in profile, lit by the lamp in front of it. */
    private fun profile(raster: Raster, x: Int, y: Int) {
        raster.polygon(NECK, x, y, Palette.WINE)
        raster.disc(x - 33, y - 16, 10, Palette.HAZE)
        raster.disc(x - 32, y - 14, 9, Palette.DUSK)
        raster.polygon(FACE, x, y, Palette.LAMP)
        raster.polygon(FACE, x - 3, y, Palette.EMBER)
        raster.polygon(FACE, x - 9, y, Palette.WINE)
        raster.polygon(HAIR, x, y, Palette.DUSK)
        raster.polygon(HAIR_LIGHT, x, y, Palette.MIST)
        // Glasses: the lens catches the lamp and hides the eye.
        raster.line(x - 12, y - 6, x + 14, y - 5, Palette.INK)
        raster.fillRect(x + 8, y - 8, 10, 8, Palette.INK)
        raster.fillRect(x + 9, y - 7, 8, 6, Palette.LAMP)
        raster.fillRect(x + 11, y - 7, 3, 6, Palette.CREAM)
        if (talking && speaker == Speaker.TOVE && drawing % 4 < 2) raster.fillRect(x + 14, y + 13, 6, 2, Palette.INK)
        else raster.fillRect(x + 15, y + 13, 5, 1, Palette.RUST)
        raster.set(x - 5, y + 9, Palette.CREAM)
    }

    /** The arm on the bench and the screwdriver, drawn over the edge of the table. */
    private fun forearm(raster: Raster) {
        val twist = if (talking) 0 else drawing / 3 % 3 - 1
        lit(raster, SLEEVE, 0, 0, Palette.INDIGO, Palette.LAMP, dx = 0, dy = -2)
        raster.polygon(HAND, 0, twist, Palette.EMBER)
        raster.polygon(HAND_LIGHT, 0, twist, Palette.LAMP)
        raster.line(226, 196 + twist, 246, 207, Palette.MIST)
        raster.line(226, 197 + twist, 246, 208, Palette.HAZE)
        raster.fillRect(217, 191 + twist, 11, 5, Palette.BERRY)
        raster.fillRect(238, 206, 34, 7, Palette.HAZE)
        raster.fillRect(240, 206, 30, 2, Palette.CREAM)
        raster.fillRect(246, 201, 4, 5, Palette.SODIUM)
        raster.fillRect(260, 201, 4, 5, Palette.SODIUM)
    }

    private fun oscilloscope(raster: Raster, x: Int, y: Int) {
        raster.fillRect(x, y, 70, 56, Palette.INK)
        raster.frame(x, y, 70, 56, Palette.DUSK)
        raster.vertical(x, y, 56, Palette.SODIUM)
        raster.fillRect(x + 6, y + 6, 40, 32, Palette.PINE)
        for (line in 1..3) raster.horizontal(x + 6, y + 6 + line * 8, 40, Palette.INK)
        var last = 0
        for (column in 0 until 40) {
            val level = (sin(column * 0.42f + time * 5f) * 7f + sin(column * 1.3f - time * 3f) * 3f).toInt()
            val from = minOf(last, level)
            raster.vertical(x + 6 + column, y + 22 + from, maxOf(1, maxOf(last, level) - from), Palette.AURORA)
            last = level
        }
        for (knob in 0..2) {
            raster.disc(x + 57, y + 12 + knob * 13, 4, Palette.DUSK)
            raster.set(x + 57 + knob, y + 9 + knob * 13, Palette.CREAM)
        }
        for (led in 0..3) raster.fillRect(x + 8 + led * 10, y + 45, 4, 3, if ((drawing / 6 + led) % 4 == 0) Palette.GLOW else Palette.MOSS)
    }

    private fun mug(raster: Raster, x: Int, y: Int) {
        raster.fillRect(x, y, 16, 18, Palette.HAZE)
        raster.fillRect(x + 10, y, 6, 18, Palette.MIST)
        raster.frame(x - 5, y + 4, 6, 9, Palette.HAZE)
        for (puff in 0..2) {
            val age = (time * 0.4f + puff / 3f) % 1f
            raster.ditherRect(x + 4 + (sin(age * 6f + puff) * 3).toInt(), y - 4 - (age * 22).toInt(), 7, 5, Palette.MIST, (7 * (1 - age)).toInt())
        }
    }

    // Ylva against the window.

    private fun runner(raster: Raster) {
        wall(raster)
        workshopWindow(raster, 26, 26, 130, 130)
        shelf(raster, 250, 92)
        warmWall(raster, from = 200)
        val tilt = if (talking && speaker == Speaker.YLVA) NOD[drawing / 3 % 6] else 0
        bust(raster, 214, 40, tilt)
    }

    /**
     * Head and shoulders. The visor hides the face, so expressions are made with the tilt of the head and
     * with what the visor reflects.
     */
    private fun bust(raster: Raster, x: Int, y: Int, tilt: Int) {
        raster.polygon(SHOULDERS, x - 3, y - 2, Palette.AURORA)
        raster.polygon(SHOULDERS, x + 3, y - 2, Palette.SODIUM)
        raster.polygon(SHOULDERS, x, y, Palette.NIGHT)
        raster.polygon(SHOULDER_PLATE, x, y, Palette.INDIGO)
        raster.polygon(SHOULDER_PLATE, x, y, Palette.INDIGO, mirror = true)
        raster.polygon(CHEST_SHADE, x, y, Palette.INK)
        raster.line(x - 30, y + 168, x - 8, y + 250, Palette.DUSK)
        raster.line(x + 30, y + 168, x + 8, y + 250, Palette.DUSK)
        raster.fillRect(x - 58, y + 196, 24, 9, Palette.INK)
        raster.fillRect(x - 56, y + 198, 12, 2, Palette.AURORA)
        raster.fillRect(x - 56, y + 201, if (drawing / 10 % 2 == 0) 20 else 17, 1, Palette.MOSS)
        raster.polygon(COLLAR, x, y, Palette.INK)
        raster.polygon(COLLAR_EDGE, x, y, Palette.DUSK)

        val hx = x - tilt
        val hy = y + tilt / 2
        raster.polygon(HELMET, hx - 3, hy - 2, Palette.AURORA)
        raster.polygon(HELMET, hx + 3, hy - 2, Palette.SODIUM)
        raster.polygon(HELMET, hx, hy, Palette.NIGHT)
        raster.polygon(HELMET_SHADE, hx, hy, Palette.INK)
        raster.polygon(HELMET_SEAM, hx, hy, Palette.INDIGO)
        raster.polygon(MASK, hx, hy, Palette.INDIGO)
        raster.polygon(MASK_SHADE, hx, hy, Palette.INK)
        for (slot in 0..2) raster.line(hx - 30 + slot * 2, hy + 122 + slot * 7, hx - 12, hy + 125 + slot * 7, Palette.DUSK)
        visor(raster, hx, hy, tilt)
    }

    private fun visor(raster: Raster, x: Int, y: Int, tilt: Int) {
        raster.polygon(VISOR, x - 2, y - 2, Palette.INK)
        raster.polygon(VISOR, x + 2, y + 2, Palette.INK)
        raster.polygon(VISOR, x, y, Palette.SODIUM)
        raster.polygon(VISOR_LOW, x, y, Palette.EMBER)
        raster.polygon(VISOR_HIGH, x, y, Palette.LAMP)
        // Reflections: the window with its cross, and the star.
        raster.polygon(REFLECTION, x + tilt * 2, y, Palette.CREAM)
        raster.line(x - 38 + tilt * 2, y + 68, x - 30 + tilt * 2, y + 96, Palette.SODIUM)
        raster.fillRect(x + 22 + tilt, y + 74, 3, 9, Palette.LAMP)
        raster.fillRect(x + 19 + tilt, y + 77, 9, 3, Palette.LAMP)
    }

    // The box on the bench.

    private fun resistor(raster: Raster) {
        raster.fillRect(0, 0, 384, 288, Palette.INK)
        raster.fillRect(0, 120, 384, 168, Palette.RUST)
        for (board in 0 until 10) raster.horizontal(0, 126 + board * 17, 384, Palette.INK)
        lampLight(raster, 206, 0, spread = 190, floor = 120)
        for (row in 0 until 9) raster.ditherRect(190 - 150 - row * 6, 120 + row * 14, 332 + row * 12, 14, Palette.EMBER, 9 - row)

        raster.polygon(BOX_SHADOW, 0, 0, Palette.INK)
        lit(raster, BOX_LID, 0, 0, Palette.RUST, Palette.LAMP)
        raster.polygon(BOX_LID_LINING, 0, 0, Palette.WINE)
        raster.polygon(BOX_INSIDE, 0, 0, Palette.BERRY)
        raster.polygon(BOX_INSIDE_SHADE, 0, 0, Palette.WINE)
        standardOhm(raster, 206, 158)
        raster.polygon(BOX_FRONT, 0, 0, Palette.EMBER)
        raster.fillRect(118, 208, 176, 2, Palette.LAMP)
        raster.fillRect(194, 206, 22, 12, Palette.SODIUM)
        raster.fillRect(196, 208, 18, 3, Palette.LAMP)

        val touch = if (talking && speaker == Speaker.YLVA) drawing / 6 % 2 else 0
        lit(raster, GLOVE, touch * 2, 0, Palette.NIGHT, Palette.LAMP, dx = 1, dy = -2)
        raster.polygon(GLOVE_THUMB, touch * 2, 0, Palette.INDIGO)
        for (finger in 0..2) raster.line(66 + finger * 6 + touch * 2, 176 + finger * 13, 104 + touch * 2, 170 + finger * 13, Palette.INK)
        raster.fillRect(22, 216, 22, 5, Palette.DUSK)
        raster.fillRect(25, 217, 8, 2, Palette.AURORA)
    }

    /** A cylinder of polished metal with two terminals, engraved with the only thing that matters. */
    private fun standardOhm(raster: Raster, x: Int, y: Int) {
        for (row in 0 until 40) {
            val bulge = (6 * sin(row / 39f * Math.PI)).toInt()
            raster.fillRect(x - 34, y + row, 68, 1, Palette.DUSK)
            raster.fillRect(x - 34, y + row, 14 + bulge, 1, Palette.INDIGO)
            raster.fillRect(x - 8, y + row, 26, 1, Palette.HAZE)
            raster.fillRect(x + 2, y + row, 9, 1, Palette.CREAM)
        }
        for (column in -34..34) {
            val drop = (5 * cos(column / 34f * Math.PI / 2)).toInt()
            raster.vertical(x + column, y - drop, 2 * drop + 1, Palette.MIST)
        }
        for (index in 0..1) {
            val side = if (index == 0) -18 else 18
            raster.fillRect(x + side - 4, y - 19, 9, 17, Palette.EMBER)
            raster.fillRect(x + side - 1, y - 19, 4, 17, Palette.LAMP)
            raster.fillRect(x + side - 7, y - 24, 15, 6, Palette.SODIUM)
            raster.fillRect(x + side - 7, y - 24, 15, 2, Palette.CREAM)
        }
        raster.fillRect(x - 22, y + 11, 44, 20, Palette.CREAM)
        raster.frame(x - 22, y + 11, 44, 20, Palette.HAZE)
        Font.STORY_BOLD.draw(raster, "1 Ω", x - 13, y + 14, Palette.INK)
    }

    /** A shape with a lit edge: the light is the same shape shifted by a pixel or two. */
    private fun lit(raster: Raster, shape: IntArray, x: Int, y: Int, color: Int, light: Int, dx: Int = -1, dy: Int = -1) {
        raster.polygon(shape, x + dx, y + dy, light)
        raster.polygon(shape, x, y, color)
    }

    companion object {
        const val FRAME_WIDTH = 384
        const val FRAME_HEIGHT = 288

        /**
         * The seven-pointed paper star that hangs in Swedish windows in December, lit from inside.
         */
        fun paperStar(raster: Raster, x: Int, y: Int, radius: Int, sway: Float = 0f) {
            val step = Math.PI * 2 / 7
            for (point in 0 until 7) {
                val angle = point * step - Math.PI / 2 + sway
                val tipX = x + (cos(angle) * radius).toInt()
                val tipY = y + (sin(angle) * radius).toInt()
                val inner = radius * 0.42
                STAR_ARM[0] = x; STAR_ARM[1] = y
                STAR_ARM[2] = x + (cos(angle - step / 2) * inner).toInt(); STAR_ARM[3] = y + (sin(angle - step / 2) * inner).toInt()
                STAR_ARM[4] = tipX; STAR_ARM[5] = tipY
                raster.polygon(STAR_ARM, 0, 0, Palette.LAMP)
                STAR_ARM[2] = x + (cos(angle + step / 2) * inner).toInt(); STAR_ARM[3] = y + (sin(angle + step / 2) * inner).toInt()
                raster.polygon(STAR_ARM, 0, 0, Palette.SODIUM)
            }
            raster.disc(x, y, radius / 6, Palette.CREAM)
        }

        private val STAR_ARM = IntArray(6)

        // Figures seen from behind, relative to the middle of the feet.
        private val BANK = intArrayOf(0, 14, 40, 6, 96, 2, 170, 0, 250, 3, 320, 9, 384, 18, 384, 80, 0, 80)
        /** Rows by which the head moves while speaking. */
        private val SHAKE = intArrayOf(0, 1, 1, 0, -1, 0)
        private val NOD = intArrayOf(0, 0, 1, 2, 2, 1)

        private val COAT = intArrayOf(-8, -66, 8, -66, 15, -58, 18, -40, 21, 0, -21, 0, -18, -40, -15, -58)
        private val COAT_FOLD = intArrayOf(1, -44, 4, 0, -1, 0)
        private val WOOL_HAT = intArrayOf(-9, -74, -10, -84, -6, -91, 0, -94, 6, -91, 10, -84, 9, -74)
        private val HAT_EDGE = intArrayOf(-10, -78, 10, -78, 10, -73, -10, -73)
        private val SCARF = intArrayOf(-9, -73, 9, -73, 11, -64, -11, -64)
        private val SUIT_LEGS = intArrayOf(-11, -40, 11, -40, 12, 0, 3, 0, 1, -32, -1, -32, -3, 0, -12, 0)
        private val SUIT_BODY = intArrayOf(-7, -72, 7, -72, 15, -67, 19, -48, 20, -32, 15, -31, 12, -50, 11, -36, -11, -36, -12, -50, -15, -31, -20, -32, -19, -48, -15, -67)
        private val HOOD = intArrayOf(-7, -72, -10, -79, -9, -87, -5, -92, 1, -94, 7, -91, 10, -85, 9, -77, 6, -72)

        // Tove at the bench, in frame coordinates; the face is relative to its own middle.
        private val CARDIGAN = intArrayOf(120, 134, 142, 126, 160, 132, 172, 150, 178, 186, 180, 214, 82, 214, 86, 176, 98, 148)
        private val CARDIGAN_SHADE = intArrayOf(120, 136, 138, 130, 138, 166, 146, 214, 82, 214, 86, 176, 98, 150)
        private val NECK = intArrayOf(-20, 14, 6, 18, 6, 36, -24, 40)
        private val FACE = intArrayOf(-14, -26, 8, -26, 15, -20, 17, -11, 16, -6, 19, -1, 25, 6, 22, 9, 18, 10, 20, 13, 19, 16, 20, 20, 15, 26, 5, 27, -6, 22, -14, 14)
        private val HAIR = intArrayOf(-26, 6, -30, -10, -26, -26, -12, -35, 4, -35, 14, -28, 16, -20, 6, -22, -4, -16, -8, -4, -10, 10, -18, 14)
        private val HAIR_LIGHT = intArrayOf(-10, -32, 4, -34, 14, -28, 15, -23, 4, -27, -8, -26)
        private val LAMP_SHADE = intArrayOf(-8, -18, 8, -18, 22, 1, -22, 1)
        private val SLEEVE = intArrayOf(146, 166, 164, 160, 178, 174, 206, 190, 210, 204, 196, 209, 164, 200, 146, 188)
        private val HAND = intArrayOf(204, 189, 216, 188, 226, 191, 231, 196, 226, 199, 220, 198, 221, 204, 212, 207, 204, 204)
        private val HAND_LIGHT = intArrayOf(206, 188, 216, 187, 226, 190, 230, 194, 216, 191)

        // Ylva's head and shoulders, relative to the top of the hood.
        private val SHOULDERS = intArrayOf(-30, 142, 30, 142, 62, 156, 96, 170, 112, 196, 120, 260, -120, 260, -112, 196, -96, 170, -62, 156)
        private val SHOULDER_PLATE = intArrayOf(-104, 186, -92, 172, -66, 162, -52, 182, -62, 214, -96, 216)
        private val CHEST_SHADE = intArrayOf(-10, 176, 34, 170, 60, 200, 64, 260, 4, 260)
        private val COLLAR = intArrayOf(-42, 128, 42, 128, 52, 156, 30, 170, -30, 170, -52, 156)
        private val COLLAR_EDGE = intArrayOf(-50, 152, -30, 165, 30, 165, 50, 152, 52, 156, 30, 170, -30, 170, -52, 156)
        private val HELMET = intArrayOf(-10, 0, 16, 1, 38, 12, 52, 34, 58, 64, 54, 98, 42, 126, 22, 144, -10, 148, -36, 142, -50, 122, -56, 92, -56, 58, -48, 30, -32, 9)
        private val HELMET_SHADE = intArrayOf(16, 1, 38, 12, 52, 34, 58, 64, 54, 98, 42, 126, 22, 144, 4, 146, 26, 120, 36, 84, 34, 40)
        private val HELMET_SEAM = intArrayOf(-8, 1, -3, 1, 4, 44, 0, 44)
        private val MASK = intArrayOf(-50, 104, -8, 108, 18, 102, 16, 128, -2, 144, -32, 141, -46, 122)
        private val MASK_SHADE = intArrayOf(-8, 108, 18, 102, 16, 128, -2, 144, -12, 143)
        private val VISOR = intArrayOf(-58, 58, -48, 52, -8, 50, 28, 56, 40, 66, 38, 86, 26, 100, -8, 105, -46, 102, -57, 90)
        private val VISOR_LOW = intArrayOf(-57, 84, -10, 92, 38, 80, 38, 86, 26, 100, -8, 105, -46, 102, -57, 90)
        private val VISOR_HIGH = intArrayOf(-56, 58, -48, 53, -8, 51, 28, 57, 34, 61, -8, 56, -50, 59)
        private val REFLECTION = intArrayOf(-46, 66, -24, 64, -16, 96, -36, 97)

        // The box, in frame coordinates.
        private val BOX_SHADOW = intArrayOf(104, 226, 330, 200, 340, 240, 130, 252)
        private val BOX_LID = intArrayOf(124, 82, 288, 82, 300, 136, 112, 136)
        private val BOX_LID_LINING = intArrayOf(134, 90, 278, 90, 288, 134, 124, 134)
        private val BOX_INSIDE = intArrayOf(112, 138, 300, 138, 294, 208, 118, 208)
        private val BOX_INSIDE_SHADE = intArrayOf(112, 138, 300, 138, 299, 150, 113, 150)
        private val BOX_FRONT = intArrayOf(118, 208, 294, 208, 290, 244, 122, 244)
        private val GLOVE = intArrayOf(0, 212, 30, 184, 62, 166, 100, 160, 114, 164, 116, 174, 122, 180, 118, 190, 120, 198, 112, 206, 100, 214, 70, 224, 40, 244, 0, 268)
        private val GLOVE_THUMB = intArrayOf(62, 166, 84, 148, 104, 142, 110, 150, 96, 162, 78, 176)
    }
}
