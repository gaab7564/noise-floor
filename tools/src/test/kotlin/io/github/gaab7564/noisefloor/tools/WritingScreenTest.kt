package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Touch
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Icons
import io.github.gaab7564.noisefloor.ui.screens.WritingScreen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class WritingScreenTest {
    private val app = App(FakePlatform()).also { it.resize(Screens.SMALLEST) }
    private val robot = Robot(app)
    private var result: String? = null

    private fun open(initial: String = "", limit: Int = 1000) =
        app.open(WritingScreen(app, "Question", initial, limit, { it.length <= limit }) { result = it })

    private fun done(): String {
        robot.press("common.done")
        return checkNotNull(result)
    }

    private fun labelled(label: String): Button = app.top.controls.first { it.label == label }

    private fun hold(button: Button, seconds: Float) {
        app.touch(Touch.DOWN, button.x + 5, button.y + 5)
        app.play(seconds)
        app.touch(Touch.UP, button.x + 5, button.y + 5)
    }

    @Test
    fun `a sentence can be written with the keys`() {
        open()
        for (key in listOf("I", "t", " ", "s", "t", "o", "p", "s", ".", " ", "W", "h", "y")) {
            if (key == " ") robot.press("keyboard.space") else robot.pressLabel(key)
        }
        robot.writeText("?\nNOT 100% (or \"9+1\")")
        assertEquals("It stops. Why?\nNOT 100% (or \"9+1\")", done())
    }

    @Test
    fun `every language can write its own letters`() {
        val letters = mapOf(Language.ENGLISH to "", Language.ITALIAN to "àèéìòù", Language.SWEDISH to "åäöé")
        for (language in Language.entries) {
            app.changeLanguage(language)
            open()
            val text = ('a'..'z').joinToString("") + letters.getValue(language)
            robot.writeText(text + text.uppercase())
            assertEquals(text + text.uppercase(), done())
        }
    }

    @Test
    fun `a tap moves the cursor and the arrows too`() {
        open("first line\nsecond line")
        val field = app.top.controls.minOf { it.y }
        assertTrue(field > 60)
        // Before the third letter of the first line, then before the last one of the second.
        robot.tap(8 + 5 + 2 * Font.SMALL.advance, 20 + 5 + 6)
        robot.pressLabel("x")
        robot.tap(400, 20 + 5 + 13 + 6)
        robot.press(app.top.controls.first { it.icon == Icons.LEFT })
        robot.pressLabel("←")
        assertEquals("fixrst line\nsecond lie", done())
    }

    @Test
    fun `a key that is held repeats only if it makes sense`() {
        open("a".repeat(30))
        hold(labelled("←"), 0.2f)
        hold(labelled("b"), 2f)
        assertEquals("a".repeat(29) + "b", done())
        open("a".repeat(30))
        hold(labelled("←"), 1f)
        assertTrue(checkNotNull(done()).length in 15..22, result)
        open("ab")
        hold(labelled("←"), 3f)
        assertEquals("", done())
    }

    /** With two thumbs the second key goes down before the first one comes up. */
    @Test
    fun `keys work as soon as they are touched`() {
        open("a")
        for (letter in "bc") app.touch(Touch.DOWN, labelled(letter.toString()).x + 5, labelled(letter.toString()).y + 5)
        app.touch(Touch.UP, 0, 0)
        assertTrue(app.top.isKeyboard)
        assertEquals("abc", done())
    }

    @Test
    fun `nothing is written past the limit and the cursor is always visible`() {
        val inspector = Inspector()
        open("word ".repeat(199), limit = 1000)
        robot.writeText("abcdefg")
        inspector.inspect("end", app)
        repeat(1100) { app.top.controls.first { it.icon == Icons.LEFT }.action() }
        inspector.inspect("start", app)
        inspector.assertNoProblems()
        app.back()
        assertEquals("word ".repeat(199) + "abcde", result)
    }

    @Test
    fun `turning the phone keeps the text`() {
        open()
        robot.writeText("Text")
        app.resize(Screens.HOLE_RIGHT)
        assertIs<WritingScreen>(app.top)
        robot.writeText(" more")
        assertEquals("Text more", done())
    }
}
