package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.calc.Formulas
import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Viewport
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import io.github.gaab7564.noisefloor.ui.screens.Manual
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CalculatorScreenTest {
    private val app = App(FakePlatform())
    private val robot = Robot(app)

    private fun open(viewport: Viewport = Viewport.of(3040, 1440, cutoutLeft = 170), language: Language = Language.ENGLISH) {
        app.resize(viewport)
        app.changeLanguage(language)
        app.newGame()
        app.profile.stage = "job-10"
        app.profile.startMission(10)
        app.startPlanning()
        robot.press("tool.calculator")
    }

    private fun type(vararg keys: String) = keys.forEach { robot.pressLabel(it) }

    /** Texts drawn on the calculator, except those that stick out of it. */
    private fun shown(): List<String> {
        val left = app.top.controls.minOf { it.x }
        val texts = ArrayList<String>()
        val raster = Raster(app.view.width, app.view.height)
        raster.onText = { text, x, _, w, _, isCut -> if (!isCut && x >= left && x + w <= app.view.width) texts += text.toString() }
        app.top.draw(raster)
        return texts
    }

    @Test
    fun `a number with too many digits stays inside the calculator`() {
        val inspector = Inspector()
        for (language in Language.entries) for (viewport in listOf(Viewport.of(3040, 1440, cutoutLeft = 170), Viewport.of(1280, 720))) {
            open(viewport, language)
            for (sum in listOf("10^(100", "9^9^3", "0−10^(100", "10^(0−300", "1÷3÷10^(200", "123456789×987654321")) {
                sum.forEach { type(it.toString()) }
                inspector.inspect("${language.code} $sum", app)
                type("=")
                inspector.inspect("${language.code} $sum =", app)
                type("C")
            }
        }
        inspector.assertNoProblems()
    }

    @Test
    fun `a very large result can be used again`() {
        open()
        type("1", "0", "^", "2", "0", "=", "×", "3")
        assertTrue("3×10^20" in shown())
        type("=", "x²")
        assertTrue("9×10^40" in shown())
        type("C", "1", "+", "LAST")
        assertTrue("3×10^20" in shown())
    }

    /** The longest symbols, units and numbers of all the laws. */
    @Test
    fun `long numbers fit in the fields of every law`() {
        for (viewport in listOf(Viewport.of(3040, 1440, cutoutLeft = 170), Viewport.of(1280, 720))) {
            open(viewport)
            val number = "−123456789012345"
            for (law in Formulas.ALL.filter { law -> Manual.pagesFor(10).any { it.id == law.page } }) {
                robot.press("calc.formulas")
                // The list may have more than one page.
                repeat(3) { if (!robot.has("formula.${law.id}")) robot.press("calc.more") }
                robot.press("formula.${law.id}")
                repeat(law.inputs.size) {
                    number.forEach { type(it.toString()) }
                    type("=")
                }
                assertEquals(law.inputs.size, rows().count { row -> row.any { it.text == number } }, law.id)
                for (row in rows()) for (index in 1 until row.size) {
                    assertTrue(row[index].left >= row[index - 1].right, "${law.id}: ${row[index].text} covers ${row[index - 1].text}")
                }
                robot.press("calc.keys")
            }
        }
    }

    private class Word(val text: String, val left: Int, val right: Int, val top: Int)

    /** The words on the form of a law, line by line. */
    private fun rows(): List<List<Word>> {
        val end = app.top.controls.first { it.label == "7" }.x
        val words = ArrayList<Word>()
        val raster = Raster(app.view.width, app.view.height)
        raster.onText = { text, x, y, w, _, _ -> if (x + w <= end && w > 0) words += Word(text.toString(), x, x + w, y) }
        app.top.draw(raster)
        return words.groupBy { word -> words.first { abs(it.top - word.top) <= 4 }.top }.values.map { row -> row.sortedBy { it.left } }
    }
}
