package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.calc.Formulas
import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Viewport
import io.github.gaab7564.noisefloor.ui.gfx.Icon
import io.github.gaab7564.noisefloor.ui.gfx.Icons
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import io.github.gaab7564.noisefloor.ui.screens.Manual
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CalculatorScreenTest {
    private val app = App(FakePlatform())
    private val robot = Robot(app)

    private fun open(viewport: Viewport = Screens.HOLE_LEFT, language: Language = Language.ENGLISH) {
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
        for (language in Language.entries) for (viewport in listOf(Screens.HOLE_LEFT, Screens.SMALLEST)) {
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

    private fun arrow(icon: Icon) = robot.press(app.top.controls.first { it.icon == icon })

    @Test
    fun `a sum can be corrected in the middle`() {
        open()
        type("1", "2", "+", "5", "0")
        repeat(3) { arrow(Icons.LEFT) }
        type("9")
        assertTrue("129+50" in shown() && "179" in shown())
        type("←", "←")
        assertTrue("1+50" in shown())
        // A tap on the display, on the last digit but one.
        val display = app.top.controls.first { it.label == "×" && it.h == 40 }
        val left = app.top.controls.minOf { it.x } + if (robot.has("calc.formulas")) app.top.controls.first { it.label == app.texts["calc.formulas"] }.w + 2 else 0
        robot.tap(left + 6 + 3 * 6, display.y + 8)
        type("7")
        assertTrue("1+570" in shown(), shown().toString())
        arrow(Icons.RIGHT)
        type("=")
        assertTrue("571" in shown())
    }

    @Test
    fun `a long sum can be corrected at both ends`() {
        val inspector = Inspector()
        open(Screens.SMALLEST)
        type(*"1+1+1+1+1+1+1+1+1+1+1+1+1+1+1+1+1+1+1+1".map { it.toString() }.toTypedArray())
        inspector.inspect("end", app)
        repeat(39) { arrow(Icons.LEFT) }
        inspector.inspect("start", app)
        type("5")
        assertTrue("70" in shown())
        repeat(39) { arrow(Icons.RIGHT) }
        type("←", "←")
        assertTrue("69" in shown())
        inspector.assertNoProblems()
    }

    /** The longest symbols, units and numbers of all the laws. */
    @Test
    fun `long numbers fit in the fields of every law`() {
        for (viewport in listOf(Screens.HOLE_LEFT, Screens.SMALLEST)) {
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

    @Test
    fun `the first key replaces what is in a field and an arrow keeps it`() {
        open()
        type("8")
        robot.press("calc.formulas")
        robot.press("formula.parallel")
        type("9")
        assertTrue("9" in rows()[1].map { it.text }, "first field")
        type("=")
        arrow(Icons.LEFT)
        type("5")
        assertTrue("650" in rows()[2].map { it.text }, "second field")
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
