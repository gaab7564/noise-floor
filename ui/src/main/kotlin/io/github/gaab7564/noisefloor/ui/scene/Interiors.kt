package io.github.gaab7564.noisefloor.ui.scene

import io.github.gaab7564.noisefloor.core.story.Speaker
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/** Two places that are seen only near the end, in frame coordinates like the ones of the workshop. */
class Interiors(private val beat: Beat) {
    private val morning by lazy { Landscape(300, 230, Hour.NOON, aurora = 0f) }
    private val view = Raster(300, 230)

    /** What can be seen through the hatch of the ship. */
    fun cradle(raster: Raster) {
        raster.fillRect(0, 0, 384, 288, Palette.INK)
        for (panel in 0 until 7) raster.vertical(20 + panel * 58, 0, 288, Palette.NIGHT)
        for (bolt in 0 until 14) raster.fillRect(18 + bolt * 28, 10, 3, 3, Palette.DUSK)
        raster.disc(192, 144, 132, Palette.DUSK)
        raster.disc(194, 146, 128, Palette.HAZE)
        raster.disc(192, 144, 120, Palette.NIGHT)
        // The inside is wrapped in foil, which breaks the light into small planes.
        for (y in 28..259 step 4) for (x in 76..307 step 5) {
            val dx = x + 2 - 192
            val dy = y + 2 - 144
            if (dx * dx + dy * dy > 114 * 114) continue
            val fold = Noise.rough((x + y * 0.7f) / 9f, 73) + (150 - y) * 0.0016f
            val color = if (fold > 0.80f) Palette.SODIUM else if (fold > 0.62f) Palette.EMBER else if (fold > 0.42f) Palette.RUST else Palette.NIGHT
            raster.fillRect(x, y, 5, 4, color)
        }
        raster.polygon(CRADLE, 4, 5, Palette.INK)
        raster.polygon(CRADLE, 0, 0, Palette.MIST)
        raster.polygon(CRADLE_INSIDE, 0, 0, Palette.INDIGO)
        raster.polygon(CRADLE_DEEP, 0, 0, Palette.NIGHT)
        for (strap in 0..2) {
            val y = 112 + strap * 38
            raster.polygon(STRAP, 0, y, Palette.INK)
            raster.polygon(STRAP, 0, y - 2, Palette.CREAM)
            raster.fillRect(184, y - 4, 16, 11, Palette.HAZE)
            raster.fillRect(187, y - 1, 10, 5, Palette.INK)
        }
        raster.fillRect(172, 234, 40, 14, Palette.CREAM)
        Font.SMALL.drawCentered(raster, "0417", 172, 234, 40, Palette.INK)
        raster.fillRect(238, 84, 9, 4, if (beat.drawing / 8 % 2 == 0) Palette.AURORA else Palette.MOSS)
        lit(raster, GLOVE_ON_RIM, 0, 0, Palette.NIGHT, Palette.SODIUM, dx = 1, dy = -2)
        for (finger in 0..2) raster.line(70 + finger * 15, 218 - finger * 3, 78 + finger * 15, 244, Palette.INK)
    }

    /** A desk, a lamp, a report and two hands. */
    fun desk(raster: Raster) {
        raster.fillRect(0, 0, 384, 288, Palette.INK)
        raster.fillRect(0, 0, 384, 120, Palette.NIGHT)
        for (drawer in 0 until 4) {
            raster.fillRect(20 + drawer * 62, 20, 56, 88, Palette.INDIGO)
            for (row in 0..2) {
                raster.frame(22 + drawer * 62, 22 + row * 29, 52, 26, Palette.NIGHT)
                raster.fillRect(42 + drawer * 62, 32 + row * 29, 12, 3, Palette.HAZE)
            }
        }
        raster.fillRect(0, 118, 384, 170, Palette.RUST)
        raster.horizontal(0, 118, 384, Palette.EMBER)
        lampLight(raster, 196, 70, spread = 170, floor = 288)
        raster.polygon(REPORT, 4, 5, Palette.INK)
        raster.polygon(REPORT, 0, 0, Palette.CREAM)
        for (row in 0 until 7) raster.fillRect(134 - row * 3, 150 + row * 15, 60 + (Noise.at(row, 97) * 60).toInt(), 2, Palette.HAZE)
        raster.fillRect(134, 138, 70, 6, Palette.INK)

        val stroke = if (beat.talks(Speaker.BRANDT)) 0 else beat.drawing / 3 % 4
        lit(raster, LEFT_SLEEVE, 0, 0, Palette.INDIGO, Palette.LAMP, dx = 1, dy = -2)
        raster.polygon(LEFT_CUFF, 0, 0, Palette.MIST)
        lit(raster, LEFT_HAND, 0, 0, Palette.EMBER, Palette.LAMP, dx = 1, dy = -2)
        for (finger in 0..2) raster.line(118 + finger * 3, 206 - finger * 9, 138 + finger * 2, 199 - finger * 9, Palette.RUST)
        raster.shift(stroke, -(stroke % 2))
        raster.line(238, 216, 258, 168, Palette.SODIUM)
        raster.line(239, 216, 259, 168, Palette.EMBER)
        lit(raster, RIGHT_SLEEVE, 0, 0, Palette.INDIGO, Palette.LAMP, dx = -1, dy = -2)
        raster.polygon(RIGHT_CUFF, 0, 0, Palette.MIST)
        lit(raster, RIGHT_HAND, 0, 0, Palette.EMBER, Palette.LAMP, dx = -1, dy = -2)
        for (finger in 0..2) raster.line(248 + finger * 5, 204 + finger * 7, 264 + finger * 5, 198 + finger * 7, Palette.RUST)
        raster.shift(-stroke, stroke % 2)

        raster.line(202, 56, 300, 20, Palette.HAZE)
        raster.line(300, 20, 330, 118, Palette.HAZE)
        raster.polygon(LAMP_SHADE, 196, 70, Palette.PINE)
        raster.fillRect(170, 70, 52, 3, Palette.LAMP)
        raster.fillRect(182, 70, 28, 2, Palette.CREAM)
    }

    /** The same office, looking out. */
    fun window(raster: Raster) {
        morning.update(beat.time)
        view.fullWindow()
        morning.draw(view, beat.time, drift = 30f)
        raster.fillRect(0, 0, 384, 288, Palette.INK)
        raster.blit(view, 0, 0, 300, 230, 42, 20)
        for (bar in 0..2) raster.fillRect(42 + bar * 100 - (if (bar == 0) 6 else 3), 14, 6, 242, Palette.INK)
        raster.fillRect(339, 14, 6, 242, Palette.INK)
        raster.fillRect(36, 122, 306, 5, Palette.INK)
        raster.fillRect(28, 250, 328, 6, Palette.DUSK)
        raster.horizontal(28, 250, 328, Palette.SODIUM)
        lit(raster, ANALYST, 150, 288, Palette.INK, Palette.SODIUM, dx = 2, dy = -1)
        raster.disc(153, 116, 23, Palette.SODIUM)
        raster.disc(150, 117, 23, Palette.INK)
        raster.fillRect(140, 134, 20, 16, Palette.INK)
        raster.polygon(MUG, 0, 0, Palette.HAZE)
    }

    private companion object {
        val CRADLE = intArrayOf(168, 44, 216, 44, 232, 66, 236, 96, 252, 120, 246, 200, 232, 240, 152, 240, 138, 200, 132, 120, 148, 96, 152, 66)
        val CRADLE_INSIDE = intArrayOf(172, 52, 212, 52, 224, 70, 226, 100, 242, 124, 236, 196, 224, 232, 160, 232, 148, 196, 142, 124, 158, 100, 160, 70)
        val CRADLE_DEEP = intArrayOf(178, 60, 206, 60, 214, 74, 216, 104, 230, 128, 226, 192, 214, 226, 170, 226, 158, 192, 154, 128, 168, 104, 170, 74)
        val STRAP = intArrayOf(134, 0, 250, -4, 250, 4, 134, 8)
        val GLOVE_ON_RIM = intArrayOf(0, 288, 20, 244, 52, 218, 70, 206, 86, 204, 102, 200, 116, 202, 122, 212, 118, 230, 108, 246, 90, 262, 70, 288)

        val REPORT = intArrayOf(122, 128, 270, 128, 298, 272, 96, 272)
        val LEFT_SLEEVE = intArrayOf(0, 232, 62, 206, 82, 232, 34, 288, 0, 288)
        val LEFT_CUFF = intArrayOf(60, 206, 74, 200, 94, 226, 82, 234)
        val LEFT_HAND = intArrayOf(74, 200, 92, 186, 118, 180, 140, 182, 142, 189, 128, 192, 142, 194, 143, 201, 130, 203, 141, 207, 139, 214, 118, 220, 94, 226)
        val RIGHT_SLEEVE = intArrayOf(384, 224, 322, 204, 300, 232, 344, 288, 384, 288)
        val RIGHT_CUFF = intArrayOf(324, 204, 310, 198, 290, 224, 300, 234)
        val RIGHT_HAND = intArrayOf(310, 198, 288, 186, 262, 184, 246, 192, 240, 204, 246, 214, 262, 222, 290, 224)
        val LAMP_SHADE = intArrayOf(-12, -20, 12, -20, 28, 1, -28, 1)

        val ANALYST = intArrayOf(-14, -148, 14, -148, 46, -134, 58, -96, 60, 0, -60, 0, -58, -96, -46, -134)
        val MUG = intArrayOf(268, 236, 284, 236, 283, 250, 269, 250)
    }
}
