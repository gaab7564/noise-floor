package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.story.Scene
import io.github.gaab7564.noisefloor.core.story.Script
import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.core.text.Texts
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.Viewport
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.test.Test
import kotlin.test.assertEquals

/** Visits every screen in every language and size, the smallest picture included, and looks for bad layout. */
class ScreensTest {
    /** Phones and a tablet; the first two have a camera hole, on the left and on the right. */
    private val viewports = listOf(
        Viewport.of(3040, 1440, cutoutLeft = 150), Viewport.of(2280, 1080, cutoutRight = 120), Viewport.of(1280, 720), Viewport.of(2560, 1600),
    )

    private val problems = LinkedHashSet<String>()

    @Test
    fun `everything fits in every language and size`() {
        for (language in Language.entries) for (viewport in viewports) {
            Tour(FakePlatform(), language, viewport) { name, app -> inspect("${language.code} ${viewport.width}x${viewport.height} $name", app) }.run()
        }
        assertEquals("", problems.joinToString("\n"))
    }

    @Test
    fun `every spoken line stays in its box`() {
        for (language in Language.entries) for (viewport in viewports) for (scene in Script.stages.filterIsInstance<Scene>()) {
            val app = App(FakePlatform())
            app.resize(viewport)
            app.changeLanguage(language)
            app.profile.callsign = "W".repeat(10)
            app.profile.stage = scene.name
            app.enterStage()
            val screen = app.top
            while (app.top === screen) {
                inspect("${language.code} ${viewport.width}x${viewport.height} ${scene.name} ${app.profile.line}", app)
                // The first touch completes the text, the second one turns the page.
                app.top.controls.first { it.label == app.texts["common.next"] }.action()
            }
        }
        assertEquals("", problems.joinToString("\n"))
    }

    @Test
    fun `the fonts have every character`() {
        val used = Language.entries.flatMap { language -> Texts(language).let { texts -> texts.keys.flatMap { texts[it].toList() } } }
        val required = "ÀÈÉÌÒÙàèéìòùåäöÅÄÖΔΣτθΩπ«»°²√≥−×÷·≤₁"
        for (font in Font.ALL) {
            val missing = (used + required.toList()).toSet().filter { it != '\n' && !font.has(it) }
            assertEquals("", missing.joinToString(""), "advance ${font.advance}")
        }
    }

    private fun inspect(place: String, app: App) {
        inspectButtons(place, app)
        val boxes = ArrayList<Box>()
        val raster = Raster(app.view.width, app.view.height)
        raster.onText = { text, x, y, w, h, isCut -> if (w > 0) boxes += Box(text.toString(), x, y, w, h, isCut) }
        app.top.draw(raster)
        for (box in boxes) {
            if (box.isCut) problems += "$place: text cut: ${box.text.take(24)}"
            if (box.x < app.view.safeLeft) problems += "$place: text under the camera: ${box.text.take(24)}"
        }
    }

    private class Box(val text: String, val x: Int, val y: Int, val w: Int, val h: Int, val isCut: Boolean)

    private fun inspectButtons(place: String, app: App) {
        val buttons = app.top.controls
        for (button in buttons) {
            val where = "$place, button ${button.label}"
            if (button.w < TOUCH || button.h < TOUCH) problems += "$where: smaller than a finger"
            if (button.x < app.view.safeLeft || button.x + button.w > app.view.width - app.view.safeRight) problems += "$where: off the side"
            if (button.y < 0 || button.y + button.h > app.view.height) problems += "$where: off the top or bottom"
            val font = if (button.icon == null) button.font else Font.TINY
            if (font.width(button.label) > button.w - 2) problems += "$where: label too long"
        }
        for (first in buttons.indices) for (second in first + 1 until buttons.size) {
            if (overlap(buttons[first], buttons[second])) problems += "$place: ${buttons[first].label} covers ${buttons[second].label}"
        }
    }

    private fun overlap(a: Button, b: Button) = a.x < b.x + b.w && b.x < a.x + a.w && a.y < b.y + b.h && b.y < a.y + a.h
}
