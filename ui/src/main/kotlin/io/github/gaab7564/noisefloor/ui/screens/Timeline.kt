package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.save.Marker
import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.CompiledPlan
import io.github.gaab7564.noisefloor.core.sim.NoiseEvent
import io.github.gaab7564.noisefloor.core.sim.Step
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Icon
import io.github.gaab7564.noisefloor.ui.gfx.Icons
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.math.max

/** The plan along a ruler of seconds. Long plans scroll. */
class Timeline(val x: Int, val y: Int, val w: Int, val h: Int, private val limit: Int, private val events: List<NoiseEvent>) {
    private val pixelsPerSecond = max(MIN_SCALE, (w - 16) / (limit + 2))
    private var scroll = 0

    fun contains(px: Int, py: Int): Boolean = px in x until x + w && py in y until y + h

    fun secondAt(px: Int): Int = ((px - x - PADDING + scroll + pixelsPerSecond / 2) / pixelsPerSecond).coerceAtLeast(0)

    /** Step drawn under a pixel, or -1. */
    fun stepAt(plan: CompiledPlan, px: Int): Int {
        val second = (px - x - PADDING + scroll).floorDiv(pixelsPerSecond)
        return plan.steps.indices.firstOrNull { second in plan.starts[it] until plan.starts[it + 1] } ?: -1
    }

    private fun pixelAt(second: Int): Int = x + PADDING + second * pixelsPerSecond - scroll

    /** Scrolls just enough to show a second. */
    fun reveal(second: Int) {
        val pixel = second * pixelsPerSecond
        val visible = w - 2 * PADDING - 24
        scroll = scroll.coerceIn((pixel - visible).coerceAtLeast(0), pixel.coerceAtLeast(0))
    }

    fun draw(raster: Raster, plan: CompiledPlan, markers: List<Marker>, focus: Int, selected: Int, caretSecond: Int, cursor: Int) {
        raster.window(x, y, w, h)
        raster.shift(-x, -y)
        raster.fillRect(x, y, w, h, Palette.INK)
        raster.fillRect(pixelAt(0), y + TRACK, limit * pixelsPerSecond, h - TRACK, Palette.NIGHT)
        for (index in 0 until plan.steps.size) drawStep(raster, plan, index, index == focus, index == selected)
        for (index in events.indices) drawEvent(raster, events[index])
        drawRuler(raster)
        for (index in markers.indices) drawMarker(raster, markers[index])
        if (caretSecond >= 0) raster.fillRect(pixelAt(caretSecond) - 1, y + TRACK - 2, 2, h - TRACK + 2, Palette.LAMP)
        drawCursor(raster, cursor)
        raster.fullWindow()
    }

    private fun drawRuler(raster: Raster) {
        for (second in 0..max(limit, 0) + 60) {
            val at = pixelAt(second)
            if (at >= x + w) break
            val color = if (second <= limit) Palette.AURORA else Palette.MOSS
            raster.vertical(at, y + TRACK - (if (second % 5 == 0) 4 else 2), if (second % 5 == 0) 4 else 2, color)
            if (second % 10 == 0) drawNumber(raster, second, at + 2, y, if (second <= limit) Palette.GLOW else Palette.MOSS)
        }
        raster.line(pixelAt(limit), y, pixelAt(limit), y + h, Palette.SODIUM, dash = 2)
    }

    private fun drawNumber(raster: Raster, value: Int, x: Int, y: Int, color: Int) {
        var pen = x
        if (value >= 100) { Font.TINY.glyph(raster, '0' + value / 100, pen, y, color); pen += Font.TINY.advance }
        if (value >= 10) { Font.TINY.glyph(raster, '0' + value / 10 % 10, pen, y, color); pen += Font.TINY.advance }
        Font.TINY.glyph(raster, '0' + value % 10, pen, y, color)
    }

    private fun drawStep(raster: Raster, plan: CompiledPlan, index: Int, focused: Boolean, chosen: Boolean) {
        val from = pixelAt(plan.starts[index])
        val width = (plan.starts[index + 1] - plan.starts[index]) * pixelsPerSecond
        val top = y + TRACK + 1
        val tall = h - TRACK - 2
        val act = plan.steps[index].act
        pattern(raster, act, from, top, width, tall)
        val color = if (chosen) Palette.CREAM else if (focused) Palette.LAMP else Palette.AURORA
        raster.frame(from, top, width + 1, tall, color)
        if (chosen) raster.frame(from + 1, top + 1, width - 1, tall - 2, color)
        val icon = iconOf(act)
        if (width >= icon.width + 4) {
            val iconX = from + (width - icon.width) / 2 + 1
            raster.fillRect(iconX - 1, top + (tall - icon.height) / 2 - 1, icon.width + 2, icon.height + 2, Palette.INK)
            icon.draw(raster, iconX, top + (tall - icon.height) / 2, Palette.GLOW)
        }
    }

    /** The louder the act, the denser the pattern: colours alone would not be enough. */
    private fun pattern(raster: Raster, act: Act, x: Int, y: Int, w: Int, h: Int) = when (act) {
        Act.CREEP -> raster.ditherRect(x, y, w, h, Palette.MOSS, 3)
        Act.WALK -> raster.ditherRect(x, y, w, h, Palette.MOSS, 8)
        Act.RUN -> raster.fillRect(x, y, w, h, Palette.EMBER)
        Act.WAIT -> Unit
        else -> raster.ditherRect(x, y, w, h, Palette.DUSK, 12)
    }

    /** A bar under the steps for as long as a known noise lasts. Its data sheet says what it is. */
    private fun drawEvent(raster: Raster, event: NoiseEvent) {
        var from = event.from
        while (pixelAt(from) < x + w) {
            val width = (event.to - event.from) * pixelsPerSecond
            raster.fillRect(pixelAt(from), y + h - EVENT, width, EVENT, Palette.INK)
            raster.fillRect(pixelAt(from), y + h - EVENT + 1, width, EVENT - 1, Palette.BLUSH)
            if (event.period == 0) return
            from += event.period
        }
    }

    private fun drawMarker(raster: Raster, marker: Marker) {
        val at = pixelAt(marker.second)
        raster.vertical(at, y, h, Palette.BLUSH)
        raster.fillRect(at, y, Font.TINY.width(marker.text) + 3, 9, Palette.BLUSH)
        Font.TINY.draw(raster, marker.text, at + 2, y + 1, Palette.INK)
    }

    private fun drawCursor(raster: Raster, second: Int) {
        val at = pixelAt(second)
        raster.vertical(at, y + 4, h - 4, Palette.CREAM)
        for (row in 0 until 5) raster.horizontal(at - 4 + row, y + row, 9 - 2 * row, Palette.CREAM)
    }

    companion object {
        private const val MIN_SCALE = 5
        private const val PADDING = 6

        /** Height of the ruler above the steps. */
        private const val TRACK = 13

        /** Height of the bars of the events. */
        private const val EVENT = 5

        val Step.act: Act
            get() = when (this) {
                is Step.Go -> pace
                is Step.Hold -> act
                is Step.Use -> Act.USE
            }

        fun iconOf(act: Act): Icon = when (act) {
            Act.CREEP -> Icons.CREEP
            Act.WALK -> Icons.WALK
            Act.RUN -> Icons.RUN
            Act.WAIT -> Icons.WAIT
            Act.USE -> Icons.USE
            Act.DRILL -> Icons.DRILL
            Act.TRANSMIT -> Icons.TRANSMIT
        }
    }
}
