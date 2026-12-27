package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.sim.Sensor
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import io.github.gaab7564.noisefloor.ui.scene.Noise
import io.github.gaab7564.noisefloor.ui.scene.Sky

/** One channel of the oscilloscope: the noise floor, the threshold above it and the trace of the runner. */
class Scope(private val playback: Playback, private val index: Int) {
    private val sensor: Sensor = playback.log.mission.sensors[index]
    private val meter = playback.meters[index]

    /**
     * @param now instant at the right edge of the trace
     * @param zoom from 0 (the last seconds) to 1 (the threshold under a magnifying glass)
     */
    fun draw(raster: Raster, x: Int, y: Int, w: Int, h: Int, now: Float, zoom: Float, clock: Float) {
        raster.fillRect(x, y, w, h, Palette.INK)
        val seconds = WINDOW + (CLOSE_WINDOW - WINDOW) * zoom
        val below = meter.span + (meter.near * 2.2 - meter.span) * zoom
        val above = meter.span * 0.22 + (meter.near * 0.9 - meter.span * 0.22) * zoom
        val perUnit = (h - 2) / (below + above)
        val pen = x + w * 4 / 5
        val limitY = y + 1 + (above * perUnit).toInt()

        drawGrid(raster, x, y, w, h, now, seconds)
        if (meter.floor > 0) drawFloor(raster, x, y, w, h, limitY + (meter.floor * perUnit).toInt(), clock)
        for (px in x until x + w) if ((px - x) % 6 < 4) raster.set(px, limitY, Palette.SODIUM)
        drawTrace(raster, x, y, h, pen, now, seconds, w, limitY, perUnit)

        Font.SMALL.draw(raster, sensor.id, x + 4, y + h - 15, Palette.MIST)
        raster.frame(x, y, w, h, if (zoom > 0.5f) Palette.GLOW else Palette.MOSS)
    }

    /** One vertical line every five seconds, moving with the trace. */
    private fun drawGrid(raster: Raster, x: Int, y: Int, w: Int, h: Int, now: Float, seconds: Float) {
        val perSecond = w * 0.8f / seconds
        val pen = x + w * 4 / 5
        var second = ((now - seconds) / 5).toInt() * 5
        while (second <= now + seconds / 4) {
            val px = pen + ((second - now) * perSecond).toInt()
            if (second >= 0 && px in x + 1 until x + w - 1) raster.dots(px, y + 1, h - 2, isVertical = true, gap = 3, Palette.PINE)
            second += 5
        }
        raster.dots(x + 1, y + h / 2, w - 2, isVertical = false, gap = 3, Palette.PINE)
    }

    /** Grass, as technicians call it: everything under its tips is lost in the noise. */
    private fun drawFloor(raster: Raster, x: Int, y: Int, w: Int, h: Int, floorY: Int, clock: Float) {
        val drawing = (clock * Sky.DRAWINGS_PER_SECOND).toInt()
        for (px in x + 1 until x + w - 1) {
            val tip = floorY + (Noise.at(px, drawing, 5) * 5).toInt()
            for (py in maxOf(tip, y + 1) until y + h - 1) raster.ditherPixel(px, py, Palette.MOSS, if (py < tip + 3) 12 else 5)
        }
    }

    private fun drawTrace(raster: Raster, x: Int, y: Int, h: Int, pen: Int, now: Float, seconds: Float, w: Int, limitY: Int, perUnit: Double) {
        val perSecond = w * 0.8f / seconds
        var previous = -1
        for (px in x + 1..pen) {
            val time = now - (pen - px) / perSecond
            if (time < 0f) continue
            val margin = playback.margin(index, time)
            val row = (limitY + margin * perUnit).toInt().coerceIn(y + 1, y + h - 2)
            val from = if (previous < 0) row else previous
            val age = (pen - px) * 3 / (pen - x)
            val color = if (margin <= 0.0) Palette.ALARM else if (age == 0) Palette.GLOW else if (age == 1) Palette.AURORA else Palette.MOSS
            for (py in minOf(from, row)..maxOf(from, row)) raster.set(px, py, color)
            raster.set(px, (row + 1).coerceAtMost(y + h - 2), color)
            previous = row
        }
        if (previous >= 0) raster.fillRect(pen - 1, previous - 1, 4, 4, Palette.CREAM)
    }

    private companion object {
        /** Seconds on the screen, normally and in slow motion. */
        const val WINDOW = 14f
        const val CLOSE_WINDOW = 5f
    }
}
