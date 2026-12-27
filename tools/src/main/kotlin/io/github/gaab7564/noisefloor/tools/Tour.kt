package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.missions.Missions
import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Viewport
import io.github.gaab7564.noisefloor.ui.screens.RunScreen
import java.io.File

/**
 * Plays the first mission by touch, failing once, and calls [visit] on every screen and panel.
 *
 * The names passed to [visit] say what kind of screen it is.
 */
class Tour(
    private val platform: FakePlatform,
    private val language: Language,
    private val viewport: Viewport,
    private val visit: (name: String, app: App) -> Unit,
) {
    private val app = App(platform)
    private val robot = Robot(app)

    private fun shoot(name: String, seconds: Float = 0.6f) {
        app.play(seconds)
        visit(name, app)
    }

    fun run() {
        app.resize(viewport)
        app.changeLanguage(language)
        shoot("title", 3f)
        robot.press("title.settings")
        shoot("settings")
        robot.press("common.back")
        robot.press("title.new")
        story()
        plan()
        failThenSucceed()
    }

    private fun story() {
        shoot("story", 1f)
        repeat(5) { robot.press("common.next") }
        shoot("story", 6f)
        robot.press("story.log")
        shoot("transcript")
        robot.press("common.close")
        robot.press("story.skip")
        shoot("callsign")
        robot.press("common.ok")
        shoot("briefing")
        robot.press("briefing.plan")
    }

    private fun plan() {
        val mission = Missions.load(1, 0)
        shoot("plan-empty")
        robot.press("tool.inspect")
        for (cell in listOf(mission.sensors[0].cell, mission.devices[0].cell, mission.exit)) {
            robot.tapCell(cell)
            shoot("sheet")
        }
        robot.press("tool.ruler")
        robot.tapCell(mission.start)
        robot.tapCell(mission.sensors[0].cell)
        shoot("ruler")
        robot.press("tool.compass")
        robot.tapCell(mission.sensors[0].cell)
        repeat(3) { robot.press(app.top.controls.first { it.label.startsWith("+1") }) }
        shoot("compass")
        robot.press("tool.compass")
        robot.press("tool.note")
        robot.tapCell(mission.sensors[0].cell - 3)
        shoot("note")
        robot.press("common.ok")
        robot.press("tool.note")
        robot.press("tool.suit")
        shoot("suit")
        robot.press("common.close")
        calculator()
        robot.press("tool.manual")
        shoot("manual")
        robot.press(app.top.controls[1])
        shoot("manual")
        robot.press("common.close")
        robot.press("tool.menu")
        shoot("menu")
        robot.press("menu.logic")
        shoot("logic")
        robot.press("common.close")
        robot.press("menu.hint")
        shoot("hint")
        repeat(3) { level -> robot.press(app.top.controls.first { it.label == app.texts.format("hint.next", level + 1, 3) }) }
        shoot("hint")
        robot.press("common.close")
        robot.press("common.close")
    }

    private fun calculator() {
        robot.press("tool.calculator")
        for (key in listOf("8", "0", "−", "2", "0", "×", "log", "2", "0", ")")) robot.press(app.top.controls.first { it.label == key })
        shoot("calculator")
        robot.press("calc.formulas")
        shoot("calculator")
        robot.press("formula.distance")
        shoot("calculator")
        app.back()
    }

    private fun failThenSucceed() {
        val first = Missions.load(1, 0)
        val steps = carelessPlan(first, goodPlan(first))
        robot.write(steps.take(3))
        shoot("plan-half")
        robot.write(steps.drop(3))
        shoot("plan-ready")
        robot.press("plan.commit")
        shoot("run", 2f)
        watch()
        shoot("alarm", 0.8f)
        robot.press("common.next")
        shoot("report-failure")
        robot.press("report.retry")
        shoot("plan-again")
        robot.press("tool.menu")
        robot.press("menu.clear")

        robot.write(goodPlan(Missions.load(1, 1)))
        shoot("plan-solved")
        robot.press("plan.commit")
        repeat(8) { shoot("run", 4f) }
        watch()
        shoot("out", 1f)
        robot.press("common.next")
        shoot("report-success")
        robot.press("report.continue")
        shoot("story", 4f)
        robot.skipStory()
        shoot("preview", 1f)
    }

    private fun watch() {
        while (app.top is RunScreen && !robot.has("common.next")) app.play(0.5f)
    }
}

/** Takes a picture of every screen. Those of the execution and of the report give the solution away. */
fun takePictures(folder: File, language: Language, viewport: Viewport, factor: Int) {
    var count = 0
    Tour(FakePlatform(), language, viewport) { name, app ->
        val number = (++count).toString().padStart(2, '0')
        app.play(0f).writePng(File(folder, "${language.code}-${viewport.width}x${viewport.height}-$number-$name.png"), factor)
    }.run()
}
