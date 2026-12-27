package io.github.gaab7564.noisefloor.ui.scene

import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/** Makes a picture look like a recording: colour bleeding, scan lines, grain and a band of static. */
object Tape {
    /** Colour differences smaller than this do not bleed. */
    private const val EDGE = 70

    /** Seconds between two passages of the band of static, and how long each one lasts. */
    private const val BAND_PERIOD = 9f
    private const val BAND_SECONDS = 1.3f

    /**
     * @param calm keeps only the effects that do not move
     */
    fun wear(raster: Raster, left: Int, top: Int, width: Int, height: Int, clock: Float, calm: Boolean) {
        bleed(raster, left, top, width, height)
        scanLines(raster, left, top, width, height)
        if (calm) return
        val drawing = (clock * Sky.DRAWINGS_PER_SECOND).toInt()
        grain(raster, left, top, width, height, drawing)
        val passage = clock % BAND_PERIOD
        if (passage < BAND_SECONDS) {
            band(raster, left, top + height - (height * passage / BAND_SECONDS).toInt(), width, top, top + height, drawing)
        }
    }

    /**
     * Red runs over to the right and blue to the left by one pixel, but only next to areas at least three
     * pixels wide. On single pixels, such as snow and windows, it would look like confetti.
     */
    private fun bleed(raster: Raster, left: Int, top: Int, width: Int, height: Int) {
        val pixels = raster.pixels
        for (y in top until top + height) {
            val row = y * raster.width
            for (at in row + left + width - 1 downTo row + left + 3) {
                val red = pixels[at] shr 16 and 0xFF
                val next = pixels[at - 1] shr 16 and 0xFF
                if (next - red > EDGE && (pixels[at - 2] shr 16 and 0xFF) - red > EDGE && (pixels[at - 3] shr 16 and 0xFF) - red > EDGE) {
                    pixels[at] = pixels[at] and 0xFF00FFFF.toInt() or ((red + next) / 2 shl 16)
                }
            }
            for (at in row + left until row + left + width - 3) {
                val blue = pixels[at] and 0xFF
                val next = pixels[at + 1] and 0xFF
                if (next - blue > EDGE && (pixels[at + 2] and 0xFF) - blue > EDGE && (pixels[at + 3] and 0xFF) - blue > EDGE) {
                    pixels[at] = pixels[at] and 0xFFFFFF00.toInt() or ((blue + next) / 2)
                }
            }
        }
    }

    private fun scanLines(raster: Raster, left: Int, top: Int, width: Int, height: Int) {
        for (line in 0 until (height + 1) / 2) {
            val y = top + 2 * line
            for (at in y * raster.width + left until y * raster.width + left + width) {
                raster.pixels[at] = Palette.mix(raster.pixels[at], Palette.INK, 34)
            }
        }
    }

    private fun grain(raster: Raster, left: Int, top: Int, width: Int, height: Int, drawing: Int) {
        var seed = drawing * 7919 + 1
        for (dot in 0 until width * height / 40) {
            seed = seed xor (seed shl 13)
            seed = seed xor (seed ushr 17)
            seed = seed xor (seed shl 5)
            val at = (top + (seed ushr 16) % height) * raster.width + left + (seed and 0xFFFF) % width
            raster.pixels[at] = Palette.mix(raster.pixels[at], if (dot and 1 == 0) Palette.MIST else Palette.INK, 40)
        }
    }

    private fun band(raster: Raster, left: Int, center: Int, width: Int, top: Int, bottom: Int, drawing: Int) {
        for (y in maxOf(top, center - 5) until minOf(bottom, center + 5)) {
            val row = y * raster.width + left
            val shift = 1 + (Noise.at(y, drawing) * 4).toInt()
            raster.pixels.copyInto(raster.pixels, row + shift, row, row + width - shift)
            for (x in 0 until width) {
                if (Noise.at(x / 3, y, drawing) > 0.86f) raster.pixels[row + x] = Palette.mix(raster.pixels[row + x], Palette.CREAM, 110)
            }
        }
    }
}
