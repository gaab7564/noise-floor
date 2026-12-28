package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.issue.IssueReport
import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Touch
import io.github.gaab7564.noisefloor.ui.Viewport
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import io.github.gaab7564.noisefloor.ui.screens.IssueScreen
import io.github.gaab7564.noisefloor.ui.screens.TitleScreen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class IssueScreenTest {
    private val platform = FakePlatform()
    private val app = App(platform).also {
        it.resize(Viewport.of(3040, 1440, cutoutLeft = 150))
        it.profile.restart()
        it.profile.startMission(4)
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
        platform.typing = "The door\nis stuck"
        robot.press("issue.write")
        for (line in listOf("[Bug] Mission 4", "The door", "is stuck", "Game version: 1.0.0", "Android version: 16", "Phone: TEST-PHONE", "Language: English", "Mission: 4", "Variant: 1 of 3")) {
            assertTrue(line in words(), line)
        }
        assertEquals(emptyList(), platform.pages)
        robot.press("issue.send")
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
        platform.typing = "Text"
        robot.press("issue.write")
        robot.press("issue.send")
        assertTrue(app.texts.format("issue.noBrowser", IssueReport.ISSUES) in words())
        robot.press("issue.copy")
        assertTrue(app.texts.format("issue.copied", IssueReport.ISSUES) in words())
        assertTrue(platform.clipboard.startsWith("[Bug] Mission 4\n\nText\n\nGame version: 1.0.0\n"))
        // The warning comes back by itself.
        app.play(11f)
        assertTrue(app.texts["issue.warning"] in words())
    }

    @Test
    fun `the text is kept until the game is closed`() {
        robot.press("title.report")
        platform.typing = "Text"
        val screen = app.top
        robot.tap(200, 100)
        assertEquals("Text", app.issue.text)
        // Dragging scrolls and does not open the keyboard.
        platform.typing = "Other"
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

    @Test
    fun `everything fits in every language and on every screen`() {
        val inspector = Inspector()
        val typed = listOf("", "W".repeat(1000), "word ".repeat(200), "日".repeat(1000), "\n".repeat(998) + "x", "è\n".repeat(400))
        for (language in Language.entries) for (viewport in VIEWPORTS) for (isPlaying in listOf(true, false)) {
            val platform = FakePlatform(model = "A phone with quite a long name 5G (2026)")
            val app = App(platform)
            app.resize(viewport)
            app.changeLanguage(language)
            if (isPlaying) {
                app.profile.restart()
                app.profile.startMission(10)
            }
            app.title()
            val robot = Robot(app)
            fun look(name: String) = inspector.inspect("${language.code} ${viewport.width} $name", app)
            look("title")
            robot.press("title.report")
            for (kind in listOf("issue.bug", "issue.improvement")) for ((index, text) in typed.withIndex()) {
                robot.press(kind)
                platform.typing = text
                robot.press("issue.write")
                look("$kind $index")
                if (text.startsWith("日")) assertTrue(app.texts["issue.cut"].take(20) in textOf(app))
                if (text.isEmpty()) continue
                platform.hasBrowser = index % 2 == 0
                robot.press("issue.send")
                look("$kind $index sent")
                robot.press("issue.copy")
                look("$kind $index copied")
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

    private companion object {
        val VIEWPORTS = listOf(
            Viewport.of(3040, 1440, cutoutLeft = 150), Viewport.of(2340, 1080, cutoutRight = 120), Viewport.of(1280, 720), Viewport.of(2560, 1600),
        )
    }
}
