package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.Viewport
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.test.assertEquals

/** Looks for bad layout: text that is cut or hidden, buttons that are too small, off the screen or one over the other. */
class Inspector {
    private val problems = LinkedHashSet<String>()

    fun assertNoProblems() = assertEquals("", problems.take(40).joinToString("\n"))

    fun inspect(place: String, app: App) {
        inspectButtons(place, app)
        val boxes = ArrayList<Box>()
        val raster = Raster(app.view.width, app.view.height)
        raster.onText = { text, x, y, w, h, isCut -> if (w > 0) boxes += Box(text.toString(), x, y, w, h, isCut) }
        app.top.draw(raster)
        for (box in boxes) {
            if (box.isCut) problems += "$place: text cut: ${box.text.take(24)}"
            if (isCovered(app.view, box.x, box.y, box.w, box.h)) problems += "$place: text under the camera: ${box.text.take(24)}"
        }
    }

    private class Box(val text: String, val x: Int, val y: Int, val w: Int, val h: Int, val isCut: Boolean)

    private fun inspectButtons(place: String, app: App) {
        val buttons = app.top.controls
        for (button in buttons) {
            val where = "$place, button ${button.label}"
            if (button.w < TOUCH || button.h < TOUCH) problems += "$where: smaller than a finger"
            if (button.x < 0 || button.x + button.w > app.view.width) problems += "$where: off the side"
            if (isCovered(app.view, button.x, button.y, button.w, button.h)) problems += "$where: under the camera"
            if (button.y < 0 || button.y + button.h > app.view.height) problems += "$where: off the top or bottom"
            val font = if (button.icon == null) button.font else Font.TINY
            if (font.width(button.label) > button.w - 2) problems += "$where: label too long"
        }
        for (first in buttons.indices) for (second in first + 1 until buttons.size) {
            if (overlap(buttons[first], buttons[second])) problems += "$place: ${buttons[first].label} covers ${buttons[second].label}"
        }
    }

    private fun isCovered(view: Viewport, x: Int, y: Int, w: Int, h: Int) = view.holes.any { x < it.right && it.left < x + w && y < it.bottom && it.top < y + h }

    private fun overlap(a: Button, b: Button) = a.x < b.x + b.w && b.x < a.x + a.w && a.y < b.y + b.h && b.y < a.y + a.h
}
