package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.story.Scene
import io.github.gaab7564.noisefloor.core.story.Script
import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Viewport
import kotlin.test.Test

/** Visits every screen of the whole game in one language, on phones and on a tablet, and looks for bad layout. */
abstract class ScreensCheck(private val language: Language) {
    private val inspector = Inspector()

    private fun visitAll(viewport: Viewport) {
        Tour(FakePlatform(), language, viewport) { name, app -> inspector.inspect("${app.profile.stage} $name", app) }.run()
        inspector.assertNoProblems()
    }

    @Test
    fun `everything fits on a long phone with a hole on the left`() = visitAll(Screens.HOLE_LEFT)

    @Test
    fun `everything fits on a long phone with a hole on the right`() = visitAll(Screens.HOLE_RIGHT)

    @Test
    fun `everything fits next to a hole in the middle`() = visitAll(Screens.HOLE_IN_THE_MIDDLE)

    @Test
    fun `everything fits next to a notch`() = visitAll(Screens.NOTCH_RIGHT)

    @Test
    fun `everything fits on the smallest screen`() = visitAll(Screens.SMALLEST)

    @Test
    fun `everything fits on a tablet`() = visitAll(Screens.TABLET)

    /** The longest callsign, on the smallest screen and next to a camera hole. */
    @Test
    fun `every spoken line stays in its box`() {
        for (viewport in listOf(Screens.SMALLEST, Screens.HOLE_IN_THE_MIDDLE)) {
            val app = App(FakePlatform())
            app.resize(viewport)
            app.changeLanguage(language)
            app.newGame()
            for (scene in Script.stages.filterIsInstance<Scene>()) read(app, scene)
        }
        inspector.assertNoProblems()
    }

    /** The lines depend on the answers, so all combinations are tried. */
    private fun read(app: App, scene: Scene) {
        val seen = HashSet<String>()
        for (answers in 0 until 16) {
            app.profile.callsign = "W".repeat(10)
            app.profile.stage = scene.name
            listOf("song", "end", "channel", "tell").forEachIndexed { bit, id -> app.profile.answers[id] = answers shr bit and 1 }
            app.profile.answers["heat"] = answers and 1
            scene.lines(app.profile).forEachIndexed { index, line -> if (seen.add(line.key)) read(app, index) }
        }
    }

    private fun read(app: App, index: Int) {
        app.profile.line = index
        app.enterStage()
        val screen = app.top
        while (app.top === screen && app.profile.line == index) {
            inspector.inspect("${app.profile.stage} line $index", app)
            // The first touch completes the text, the others turn the pages.
            app.top.controls.first { it.label == app.texts["common.next"] }.action()
        }
    }
}

class EnglishScreensTest : ScreensCheck(Language.ENGLISH)

class ItalianScreensTest : ScreensCheck(Language.ITALIAN)

class SwedishScreensTest : ScreensCheck(Language.SWEDISH)
