package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.issue.IssueReport
import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Touch
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import io.github.gaab7564.noisefloor.ui.screens.IssueScreen
import io.github.gaab7564.noisefloor.ui.screens.TitleScreen
import io.github.gaab7564.noisefloor.ui.screens.WritingScreen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class IssueScreenTest {
    private val platform = FakePlatform()
    private val app = App(platform).also {
        it.resize(Screens.HOLE_LEFT)
        it.profile.restart()
        it.profile.startMission(4)
        it.profile.stage = "job-4"
        it.title()
    }
    private val robot = Robot(app)

    private fun words() = textOf(app)

    private fun isEnabled(key: String) = app.top.controls.first { it.label == app.texts[key] }.isEnabled()

    @Test
    fun `a report goes to the browser as it is on the screen`() {
        robot.press("title.report")
        assertFalse(isEnabled("issue.send"))
        assertTrue(app.texts["issue.warning"] in words())
        robot.press("issue.write")
        robot.writeText("The door\nis stuck")
        robot.press("common.done")
        robot.press("issue.topic")
        robot.pressLabel("MISSION 4")
        for (line in listOf("[Bug] Mission 4", "The door", "is stuck", "Game version: 1.0.0", "Android version: 16", "Phone: TEST-PHONE", "Language: English", "Mission: 4", "Variant: 1 of 3")) {
            assertTrue(line in words(), line)
        }
        assertEquals(emptyList(), platform.pages)
        robot.press("issue.send")
        // The page is ready for the next report, but the last one is not lost.
        assertFalse("The door" in words())
        assertTrue("[Bug] Game" in words() && !isEnabled("issue.send"))
        robot.press("issue.restore")
        assertTrue("The door" in words() && "[Bug] Mission 4" in words())
        robot.press("issue.improvement")
        robot.press("issue.send")
        val end = "title=%5BBug%5D%20Mission%204&description=The%20door%0Ais%20stuck&details=Game%20version%3A%201.0.0%0AAndroid%20version%3A%2016" +
            "%0APhone%3A%20TEST-PHONE%0ALanguage%3A%20English%0AMission%3A%204%0AVariant%3A%201%20of%203"
        val start = "https://github.com/gaab7564/noise-floor/issues/new?template="
        assertEquals(listOf("${start}bug_report.yml&$end", "${start}improvement.yml&$end".replace("Bug", "Improvement")), platform.pages)
    }

    @Test
    fun `without a browser there is still the clipboard`() {
        platform.hasBrowser = false
        robot.press("title.report")
        robot.press("issue.write")
        robot.writeText("Text")
        robot.press("common.done")
        // Who has not said what the report is about is asked before it leaves.
        robot.press("issue.send")
        robot.press("issue.topic.calculator")
        assertTrue(app.texts.format("issue.noBrowser", IssueReport.ISSUES) in words())
        assertTrue("Text" in words())
        robot.press("issue.copy")
        assertTrue(app.texts.format("issue.copied", IssueReport.ISSUES) in words())
        assertTrue(platform.clipboard.startsWith("[Bug] Calculator\n\nText\n\nGame version: 1.0.0\n"))
        // The warning comes back by itself.
        app.play(11f)
        assertTrue(app.texts["issue.warning"] in words())
    }

    @Test
    fun `the text is kept until the game is closed`() {
        robot.press("title.report")
        val screen = app.top
        robot.tap(200, 100)
        assertIs<WritingScreen>(app.top)
        robot.writeText("Text")
        // The Back gesture keeps what was written too.
        app.back()
        assertEquals("Text", app.issue.text)
        // Dragging scrolls and does not open the keyboard.
        app.touch(Touch.DOWN, 200, 100)
        app.touch(Touch.MOVE, 200, 60)
        app.touch(Touch.UP, 200, 60)
        assertEquals("Text", app.issue.text)
        assertEquals(screen, app.top)
        app.back()
        assertIs<TitleScreen>(app.top)
        robot.press("title.report")
        assertIs<IssueScreen>(app.top)
        assertTrue("Text" in words())
        assertFalse("Text" in platform.saved.orEmpty())
    }

    /** Lets the game run until the translation is on the screen. */
    private fun waitForTranslation(app: App) {
        val limit = System.nanoTime() + 60_000_000_000L
        while (app.issue.translation != null && System.nanoTime() < limit) {
            app.play(0.1f)
            Thread.sleep(5)
        }
        assertEquals(null, app.issue.translation)
        assertTrue(app.texts["issue.translated"].take(20) in textOf(app))
    }

    @Test
    fun `a report can be written in another language and sent in English`() {
        val texts = mapOf(Language.ITALIAN to "La musica è troppo alta.", Language.SWEDISH to "Musiken är för hög.")
        robot.press("title.report")
        assertFalse(robot.has("issue.translate"))
        app.back()
        for ((language, text) in texts) {
            app.changeLanguage(language)
            robot.press("title.report")
            assertFalse(isEnabled("issue.translate"))
            robot.press("issue.write")
            robot.writeText(text)
            robot.press("common.done")
            robot.press("issue.translate")
            // In the meantime the text can only wait.
            assertTrue(robot.has("common.cancel") && !isEnabled("issue.send") && !isEnabled("issue.write"))
            waitForTranslation(app)
            assertTrue("The music is too loud." in words(), words())
            robot.press("issue.original")
            assertTrue(text in words())
            robot.press("issue.translate")
            // The page can be left without losing anything.
            app.back()
            app.play(1f)
            robot.press("title.report")
            waitForTranslation(app)
            robot.press("issue.topic")
            robot.press("issue.topic.sound")
            robot.press("issue.send")
            assertTrue("title=%5BBug%5D%20Sound&description=The%20music%20is%20too%20loud.&details=" in platform.pages.last())
            app.back()
        }
        assertEquals(2, platform.pages.size)
    }

    @Test
    fun `a translation can be cancelled`() {
        app.changeLanguage(Language.ITALIAN)
        app.issue.text = "La musica è troppo alta. ".repeat(39).trim()
        val text = app.issue.text
        robot.press("title.report")
        robot.press("issue.translate")
        robot.press("common.cancel")
        assertEquals(text, app.issue.text)
        assertTrue(isEnabled("issue.translate") && isEnabled("issue.send"))
    }

    @Test
    fun `everything fits in every language and on every screen`() {
        val inspector = Inspector()
        val typed = listOf("", "W".repeat(1000), "word ".repeat(200), "日".repeat(1000), "\n".repeat(998) + "x", "è\n".repeat(400))
        for (language in Language.entries) for (viewport in Screens.ALL) for (isPlaying in listOf(true, false)) {
            val platform = FakePlatform(model = "A phone with quite a long name 5G (2026)")
            val app = App(platform)
            app.resize(viewport)
            app.changeLanguage(language)
            if (isPlaying) {
                app.profile.restart()
                app.profile.startMission(10)
                app.profile.stage = "job-10"
            }
            app.title()
            val robot = Robot(app)
            fun look(name: String) = inspector.inspect("${language.code} ${viewport.width} $name", app)
            look("title")
            robot.press("title.report")
            if (robot.has("issue.translate") && isPlaying) {
                app.issue.text = "OK"
                app.top.rebuild()
                look("original")
                robot.press("issue.translate")
                look("translating")
                waitForTranslation(app)
                look("translated")
                app.issue.original = null
            }
            for (kind in listOf("issue.bug", "issue.improvement")) for ((index, text) in typed.withIndex()) {
                robot.press(kind)
                app.issue.text = text
                app.play(11f)
                app.top.rebuild()
                look("$kind $index")
                assertEquals(text.startsWith("日") || text.startsWith("è"), app.texts["issue.cut"].take(20) in textOf(app))
                robot.press("issue.write")
                look("$kind $index writing")
                robot.pressLabel("?123")
                look("$kind $index symbols")
                robot.press("common.done")
                robot.press("issue.topic")
                look("$kind $index topic")
                robot.press("issue.topic.reports")
                if (text.isEmpty()) continue
                robot.press("issue.copy")
                look("$kind $index copied")
                platform.hasBrowser = index % 2 == 0
                robot.press("issue.send")
                look("$kind $index sent")
            }
        }
        inspector.assertNoProblems()
    }

    /** Everything that can be read on the screen, one line of text after the other. */
    private fun textOf(app: App): String {
        val lines = ArrayList<String>()
        val raster = Raster(app.view.width, app.view.height)
        raster.onText = { text, _, _, _, _, _ -> lines += text.toString() }
        app.top.draw(raster)
        return lines.joinToString("\n")
    }
}
