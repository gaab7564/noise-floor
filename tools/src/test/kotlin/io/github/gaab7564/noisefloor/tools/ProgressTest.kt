package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.missions.Missions
import io.github.gaab7564.noisefloor.core.save.Memory
import io.github.gaab7564.noisefloor.core.save.Profile
import io.github.gaab7564.noisefloor.core.story.Scene
import io.github.gaab7564.noisefloor.core.story.Script
import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.screens.BriefingScreen
import io.github.gaab7564.noisefloor.ui.screens.ChoicePanel
import io.github.gaab7564.noisefloor.ui.screens.KeyboardPanel
import io.github.gaab7564.noisefloor.ui.screens.NumberPanel
import io.github.gaab7564.noisefloor.ui.screens.PlanScreen
import io.github.gaab7564.noisefloor.ui.screens.ProgressScreen
import io.github.gaab7564.noisefloor.ui.screens.StoryScreen
import io.github.gaab7564.noisefloor.ui.screens.TitleScreen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ProgressTest {
    /** As version 1.0.1 wrote it, in the middle of a plan. */
    private fun oldSave(stage: String, mission: Int, started: Boolean = true) = """
        version=1
        language=en
        music=7
        effects=7
        textSpeed=6
        calmEffects=false
        started=$started
        callsign=OLD
        stage=$stage
        line=1
        mission=$mission
        variant=1
        failures=1
        hints=1
        pagesRead=plan sound
        answer=song 1
        form=;;
        hadGuessed=false
        launchMinute=0
        memory=NONE
        finishedAt=0
        steps=${if (stage.startsWith("job")) "H,WAIT,3,0" else ""}
        measures=
    """.trimIndent() + "\n"

    private fun game(save: String?) = Robot(App(FakePlatform(save)).also { it.resize(Screens.SMALLEST) })

    private fun Robot.openProgress() {
        app.title()
        press("title.settings")
        press("progress.title")
        assertIs<ProgressScreen>(app.top)
    }

    /** The missions that can be chosen. */
    private fun Robot.missions(): List<String> =
        app.top.controls.map { it.label }.filter { it[0].isDigit() || it.startsWith("MISSION ") }

    private fun Robot.choose(mission: Int, option: String) {
        press(app.top.controls.first { it.label.startsWith("$mission.") || it.label == "MISSION $mission" })
        press(option)
    }

    @Test
    fun `without a game there is nothing to manage`() {
        val robot = game(null)
        robot.press("title.settings")
        assertFalse(robot.app.top.controls.first { it.label == robot.app.texts["progress.title"] }.isEnabled())
    }

    @Test
    fun `only the missions already reached are shown`() {
        val robot = game(oldSave("after-4", mission = 4))
        robot.openProgress()
        assertEquals(listOf("1.", "2.", "3.", "4."), robot.missions().map { it.take(2) })
        // Once the conversation before a mission begins the mission has a number, and its title comes later.
        robot.app.nextStage()
        robot.openProgress()
        assertEquals("MISSION 5", robot.missions().last())
        assertEquals(5, robot.missions().size)
        robot.app.nextStage()
        robot.openProgress()
        assertTrue(robot.missions().last().startsWith("5. "))
    }

    @Test
    fun `a mission can be played again and the later ones stay open`() {
        val robot = game(oldSave("job-6", mission = 6))
        val app = robot.app
        robot.openProgress()
        robot.choose(3, "progress.mission")
        assertIs<BriefingScreen>(app.top)
        assertEquals(listOf(3, 0, 0, 0), listOf(app.profile.mission, app.profile.variant, app.profile.failures, app.profile.draft.steps.size))
        // It is a normal game: it can be closed and continued.
        app.startPlanning()
        val again = game(app.profile.encode())
        again.press("title.continue")
        assertIs<PlanScreen>(again.app.top)
        assertEquals(3, again.app.profile.mission)
        again.openProgress()
        assertEquals(6, again.missions().size)
        again.choose(6, "progress.story")
        assertIs<StoryScreen>(again.app.top)
        assertEquals("before-6", again.app.profile.stage)
        assertEquals("OLD", again.app.profile.callsign)
    }

    @Test
    fun `nothing changes until the player confirms`() {
        val save = oldSave("job-6", mission = 6)
        val robot = game(save)
        val before = robot.app.profile.encode()
        robot.openProgress()
        robot.choose(3, "common.cancel")
        robot.press("progress.delete")
        robot.press("common.cancel")
        robot.press("progress.delete")
        robot.app.back()
        assertIs<ProgressScreen>(robot.app.top)
        assertEquals(before, robot.app.profile.encode())
    }

    @Test
    fun `everything can be deleted but the settings`() {
        val platform = FakePlatform(oldSave("job-6", mission = 6).replace("memory=NONE", "memory=DAYLIGHT").replace("music=7", "music=2"))
        val robot = Robot(App(platform).also { it.resize(Screens.SMALLEST) })
        robot.openProgress()
        robot.press("progress.delete")
        robot.press("progress.delete.yes")
        assertIs<TitleScreen>(robot.app.top)
        assertFalse(robot.has("title.continue"))
        assertEquals(Profile().apply { settings.music = 2 }.encode(), platform.saved)
        assertEquals(Memory.NONE, robot.app.profile.memory)
    }

    @Test
    fun `after the end every mission can be played again`() {
        val robot = game(oldSave("finale", mission = 10, started = false))
        assertFalse(robot.has("title.continue"))
        robot.openProgress()
        assertEquals(Missions.count, robot.missions().size)
        robot.choose(9, "progress.mission")
        assertIs<BriefingScreen>(robot.app.top)
        robot.app.title()
        assertTrue(robot.has("title.continue"))
    }

    /** The answers of the first time are kept until the question comes back. */
    @Test
    fun `questions are asked again in a scene that is played again`() {
        val app = App(FakePlatform()).also { it.resize(Screens.SMALLEST) }
        val robot = Robot(app)
        app.newGame()
        app.profile.sign("FIRST")
        val scenes = Script.stages.filterIsInstance<Scene>().filter { it.question != null }
        for (scene in scenes) app.profile.answer(checkNotNull(scene.question), 0)
        for (scene in scenes) {
            Script.begin(app.profile, Script.stages.indexOf(scene))
            app.enterStage()
            robot.press("story.skip")
            assertTrue(app.top.isPanel, scene.name)
            // Whoever leaves now still has the old answer.
            val answers = app.profile.answers.toMap()
            val copy = Profile.decode(app.profile.encode())
            assertEquals(answers, copy.answers.toMap())
            assertFalse(copy.hasAnswered(checkNotNull(scene.question)))
            when (val panel = app.top) {
                is ChoicePanel -> robot.press(panel.controls[1])
                is NumberPanel -> robot.type("0")
            }
            assertTrue(app.profile.hasAnswered(checkNotNull(scene.question)))
        }
        assertEquals(1, app.profile.answers["song"])
        app.replay(1, withStory = true)
        robot.press("story.skip")
        assertIs<KeyboardPanel>(app.top)
        robot.press("common.ok")
        assertEquals("FIRST", app.profile.callsign)
    }

    @Test
    fun `everything fits in every language and on every screen`() {
        val inspector = Inspector()
        for (language in Language.entries) for (viewport in Screens.ALL) for (stage in listOf("before-10", "finale")) {
            val app = App(FakePlatform(oldSave(stage, mission = 10)))
            app.resize(viewport)
            app.changeLanguage(language)
            val robot = Robot(app)
            fun look(name: String) = inspector.inspect("${language.code} ${viewport.width} $stage $name", app)
            robot.openProgress()
            look("list")
            robot.press("progress.delete")
            look("delete")
            robot.press("common.cancel")
            robot.press(app.top.controls[Missions.count - 1])
            look("mission")
            app.back()
            app.back()
            look("settings")
        }
        inspector.assertNoProblems()
    }
}
