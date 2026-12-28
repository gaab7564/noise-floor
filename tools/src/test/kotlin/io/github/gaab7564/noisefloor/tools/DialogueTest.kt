package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.story.Finale
import io.github.gaab7564.noisefloor.core.story.Scene
import io.github.gaab7564.noisefloor.core.story.Script
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.gfx.Icons
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import io.github.gaab7564.noisefloor.ui.screens.ChoicePanel
import io.github.gaab7564.noisefloor.ui.screens.KeyboardPanel
import io.github.gaab7564.noisefloor.ui.screens.NumberPanel
import io.github.gaab7564.noisefloor.ui.screens.StoryScreen
import io.github.gaab7564.noisefloor.ui.screens.TitleScreen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class DialogueTest {
    private val platform = FakePlatform()
    private val app = App(platform).also { it.resize(Screens.SMALLEST) }
    private val robot = Robot(app)

    private fun open(stage: String) {
        app.newGame()
        app.profile.callsign = "CONTROL"
        app.profile.stage = stage
        app.enterStage()
        app.top.advance(30f)
    }

    private val backButton get() = app.top.controls.first { it.icon == Icons.LEFT }

    /** What is written in the box of the words. */
    private fun shown(): List<String> {
        val words = ArrayList<String>()
        val raster = Raster(app.view.width, app.view.height)
        raster.onText = { text, _, y, w, h, _ -> if (h == 15 && w > 0 && y > app.view.height / 2) words += text.toString() }
        app.top.draw(raster)
        return words
    }

    @Test
    fun `every scene can be read backwards`() {
        for (scene in Script.stages.filterIsInstance<Scene>().filter { it.question == null && it.callsignAfter == null }) {
            open(scene.name)
            assertFalse(backButton.isEnabled())
            val pages = arrayListOf(shown())
            // The first touch completes a page, the second turns it.
            while (true) {
                robot.press("common.next")
                app.top.advance(30f)
                if (app.profile.stage != scene.name) break
                pages += shown()
            }
            open(scene.name)
            repeat(pages.size - 1) {
                robot.press("common.next")
                app.top.advance(30f)
            }
            for (page in pages.asReversed()) {
                assertEquals(page, shown(), scene.name)
                if (backButton.isEnabled()) robot.press(backButton)
            }
            assertFalse(backButton.isEnabled())
            assertEquals(0, app.profile.line)
        }
    }

    @Test
    fun `answers are not asked again after going back`() {
        for (scene in Script.stages.filterIsInstance<Scene>().filter { it.question != null || it.callsignAfter != null }) {
            open(scene.name)
            if (scene.callsignAfter != null) app.profile.callsign = ""
            var panels = 0
            while (app.profile.stage == scene.name) {
                if (app.top.isPanel) {
                    panels++
                    when (app.top) {
                        is ChoicePanel -> robot.press(app.top.controls[0])
                        is NumberPanel -> robot.type("0")
                        is KeyboardPanel -> robot.press("common.ok")
                    }
                    if (app.profile.stage != scene.name) break
                    // Back to the beginning, then forward again.
                    while (backButton.isEnabled()) robot.press(backButton)
                }
                robot.press("common.next")
            }
            assertEquals(1, panels, scene.name)
        }
    }

    @Test
    fun `the title is one touch away and the story goes on from there`() {
        open("before-3")
        repeat(4) { robot.press("common.next") }
        val line = app.profile.line
        assertTrue(line > 0)
        robot.press("menu.quit")
        assertIs<TitleScreen>(app.top)
        val again = App(FakePlatform(platform.saved)).also { it.resize(Screens.SMALLEST) }
        Robot(again).press("title.continue")
        assertIs<StoryScreen>(again.top)
        assertEquals(line, again.profile.line)
    }

    @Test
    fun `the last recording has the same buttons`() {
        open(Script.stages.last { it is Finale }.name)
        assertFalse(backButton.isEnabled())
        val first = shown()
        robot.press("common.next")
        app.top.advance(30f)
        robot.press(backButton)
        assertEquals(first, shown())
        robot.press("menu.quit")
        assertIs<TitleScreen>(app.top)
        assertTrue(app.profile.started)
    }
}
