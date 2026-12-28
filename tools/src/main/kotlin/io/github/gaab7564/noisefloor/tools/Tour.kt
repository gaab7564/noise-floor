package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.missions.Missions
import io.github.gaab7564.noisefloor.core.missions.RadioLink
import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.Breaker
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.Probe
import io.github.gaab7564.noisefloor.core.sim.Step
import io.github.gaab7564.noisefloor.core.story.Finale
import io.github.gaab7564.noisefloor.core.story.Folder
import io.github.gaab7564.noisefloor.core.story.Job
import io.github.gaab7564.noisefloor.core.story.Scene
import io.github.gaab7564.noisefloor.core.story.Script
import io.github.gaab7564.noisefloor.core.story.Shot
import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Platform
import io.github.gaab7564.noisefloor.ui.Viewport
import io.github.gaab7564.noisefloor.ui.screens.ChoicePanel
import io.github.gaab7564.noisefloor.ui.screens.KeyboardPanel
import io.github.gaab7564.noisefloor.ui.screens.NumberPanel
import io.github.gaab7564.noisefloor.ui.screens.RunScreen
import io.github.gaab7564.noisefloor.ui.screens.StoryScreen
import io.github.gaab7564.noisefloor.ui.screens.TitleScreen
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/** What the robot answers during the story. Each number is the position of the button. */
class Answers(val song: Int = 0, val end: Int = 0, val channel: Int = 0, val tell: Int = 0, val form: List<String> = emptyList()) {
    companion object {
        /** One digit for each question, in the order of the story. */
        fun of(digits: String): Answers = digits.map { it.digitToInt() }.let { (song, end, channel, tell) -> Answers(song, end, channel, tell) }
    }
}

/**
 * Plays the whole game with touches only, from the title to the last page, and calls [visit] on every
 * screen. A quick tour skips the conversations and does not look around during the missions.
 *
 * @param missions the part of the game to play; the end of the story comes after the last mission
 */
class Tour(
    platform: Platform,
    private val language: Language,
    private val viewport: Viewport,
    private val answers: Answers = Answers(),
    private val isQuick: Boolean = false,
    private val missions: IntRange = 1..Missions.count,
    private val visit: (name: String, app: App) -> Unit,
) {
    val app = App(platform)
    private val robot = Robot(app)

    private fun shoot(name: String, seconds: Float = 0.6f) {
        app.play(seconds)
        visit(name, app)
    }

    /** A screen that only a complete tour stops at. */
    private fun look(name: String, seconds: Float = 0.6f) {
        if (!isQuick) shoot(name, seconds)
    }

    fun run() {
        app.resize(viewport)
        app.changeLanguage(language)
        if (missions.first == 1) begin() else jump()
        while (app.top !is TitleScreen) {
            val stage = Script.stages[Script.indexOf(app.profile.stage)]
            if (stage.name == "before-${missions.last + 1}") return
            when (stage) {
                is Scene -> scene(stage)
                is Job -> job(stage.mission)
                is Finale -> finale()
            }
        }
        shoot("title-again", 2f)
    }

    private fun begin() {
        look("title", 3f)
        robot.press("title.settings")
        look("settings")
        robot.press("common.back")
        robot.press("title.report")
        look("issue")
        robot.press("common.back")
        robot.press("title.new")
    }

    /** Starts from a later chapter, as if the ones before had been played. */
    private fun jump() {
        app.newGame()
        app.profile.callsign = app.texts["story.callsign.default"]
        app.profile.stage = "before-${missions.first}"
        app.save()
        app.enterStage()
    }

    // The story.

    private fun scene(scene: Scene) {
        if (isQuick) {
            robot.press("story.skip")
            if (app.top is KeyboardPanel) robot.press("common.ok")
            while (app.top.isPanel) answer(scene)
            // The rest of the conversation, after the answer.
            if (isIn(scene) && app.top is StoryScreen) robot.press("story.skip")
        } else {
            listen(scene)
        }
        app.play(0.1f)
    }

    private fun isIn(scene: Scene) = Script.stages[Script.indexOf(app.profile.stage)] === scene

    /** Reads a conversation to the end, with a picture of every shot. */
    private fun listen(scene: Scene) {
        var shot: Shot? = null
        while (isIn(scene)) {
            if (app.top.isPanel) {
                answer(scene)
                continue
            }
            val line = scene.lines(app.profile)[app.profile.line]
            if (line.shot != shot) {
                shoot("story-${line.shot.name.lowercase()}", 2.5f)
                if (shot == null && scene.name == "opening") {
                    robot.press("story.log")
                    shoot("transcript")
                    robot.press("common.close")
                }
                shot = line.shot
            }
            robot.press("common.next")
        }
    }

    /** What some scenes ask before they go on. */
    private fun answer(scene: Scene) {
        when (val top = app.top) {
            is ChoicePanel -> {
                look("choice")
                val choice = when (scene.question?.id) {
                    "song" -> answers.song
                    "end" -> answers.end
                    "channel" -> answers.channel
                    else -> answers.tell
                }
                robot.press(top.controls[choice])
            }
            is NumberPanel -> {
                look("number")
                // Wrong the first time, to hear the question again.
                val isWrong = app.profile.answers.isEmpty() || scene.question!!.id !in app.profile.answers
                robot.type(if (isWrong) "80" else "0")
                if (isQuick && isIn(scene)) robot.press("story.skip")
            }
            else -> {
                look("callsign")
                robot.press("common.ok")
            }
        }
    }

    private fun finale() {
        shoot("finale", 3f)
        while (robot.has("common.next")) {
            robot.press("common.next")
            shoot("finale", 1f)
        }
        shoot("last-page", 4f)
        robot.press("menu.quit")
    }

    // A mission.

    private fun job(number: Int) {
        look("briefing")
        robot.press("briefing.plan")
        look("plan-empty")
        if (!isQuick) lookAround(Missions.load(number, 0))
        if (number == FORM_IS_FILLED_IN) fillForm()
        if (number == 1 && !isQuick) fail()
        execute(Missions.load(number, app.profile.variant))
        look("report-success")
        robot.press("report.continue")
        app.play(0.1f)
    }

    private fun execute(mission: Mission) {
        robot.write(goodPlan(mission))
        look("plan-solved")
        robot.press("plan.commit")
        if (!isQuick) repeat(3) { shoot("run", 5f) }
        robot.pressLabel("4×")
        watch()
        look("out", 1f)
        robot.press("common.next")
    }

    private fun fail() {
        val steps = carelessPlan(Missions.load(1, 0), goodPlan(Missions.load(1, 0)))
        robot.write(steps.take(3))
        shoot("plan-half")
        robot.write(steps.drop(3))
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
    }

    private fun watch() {
        while (app.top is RunScreen && !robot.has("common.next")) app.play(0.5f)
    }

    private fun lookAround(mission: Mission) {
        sheets(mission)
        if (mission.number == 1) drawingTools(mission)
        robot.press("tool.suit")
        shoot("suit")
        robot.press("common.close")
        calculator()
        manual()
        if (robot.has("tool.logic")) {
            robot.press("tool.logic")
            shoot("logic")
            robot.press("common.close")
        }
        if (mission.probe != null) probe(mission)
        menu(mission)
        if (mission.devices.any { it.number != null }) console(mission)
    }

    /** Everything that has a data sheet, and a place in each room. */
    private fun sheets(mission: Mission) {
        val house = mission.building
        val rooms = house.rooms.map { house.cell((it.left + it.right) / 2, it.bottom - 1) }
        val walls = house.barriers.map {
            val middle = (it.from + it.to) / 2
            if (it.vertical) house.cell(it.line.coerceIn(0, house.width - 1), middle) else house.cell(middle, it.line.coerceIn(0, house.height - 1))
        }
        val supplies = mission.specials.mapNotNull { if (it is Breaker) it.cell else if (it is RadioLink) it.cell else null }
        val things = mission.sensors.map { it.cell } + mission.devices.map { it.cell } + supplies +
            listOfNotNull(mission.bus?.cell, mission.start, mission.exit)
        robot.press("tool.inspect")
        for (cell in (things + rooms + walls).distinct()) {
            robot.tapCell(cell)
            shoot("sheet", 0.1f)
        }
        robot.press("tool.inspect")
    }

    private fun drawingTools(mission: Mission) {
        val sensor = mission.sensors[0].cell
        robot.press("tool.ruler")
        robot.tapCell(mission.start)
        robot.tapCell(sensor)
        shoot("ruler")
        robot.press("tool.compass")
        robot.tapCell(sensor)
        repeat(3) { robot.press(app.top.controls.first { it.label.startsWith("+1") }) }
        shoot("compass")
        robot.press("tool.compass")
        robot.press("tool.note")
        robot.tapCell(sensor - 3)
        shoot("note")
        robot.press("common.ok")
        robot.press("tool.note")
    }

    private fun calculator() {
        robot.press("tool.calculator")
        shoot("calculator")
        if (app.profile.mission == 1) for (key in listOf("8", "0", "−", "2", "0", "×", "log", "2", "0", ")")) robot.pressLabel(key)
        robot.press("calc.formulas")
        shoot("calculator")
        // The first law shown is one of the newest page.
        robot.press(app.top.controls.first { button -> app.texts.keys.any { it.startsWith("formula.") && app.texts[it] == button.label } })
        shoot("calculator")
        app.back()
    }

    /** The newest pages come first, and the ones already read lose their mark. */
    private fun manual() {
        while (true) {
            robot.press("tool.manual")
            val unread = app.profile.pagesRead.size
            shoot("manual")
            robot.press("common.close")
            robot.press("tool.manual")
            robot.press("common.close")
            if (app.profile.pagesRead.size == unread) return
        }
    }

    private fun probe(mission: Mission) {
        robot.press("tool.probe")
        shoot("probe")
        repeat(Probe.TRIES) { count ->
            if (mission.probe is Probe.Discharge) robot.press("probe.measure") else robot.press(app.top.controls[count])
        }
        shoot("probe")
        robot.press("common.close")
    }

    private fun menu(mission: Mission) {
        robot.press("tool.menu")
        shoot("menu")
        robot.press("menu.logic")
        shoot("logic")
        robot.press("common.close")
        robot.press("menu.hint")
        shoot("hint")
        repeat(3) { level -> robot.pressLabel(app.texts.format("hint.next", level + 1, 3)) }
        shoot("hint")
        robot.press("common.close")
        if (mission.number >= Folder.FIRST) folder(mission)
        robot.press("common.close")
    }

    private fun folder(mission: Mission) {
        robot.press("menu.folder")
        for (document in Folder.at(mission.number)) {
            robot.press("folder.${document.id}")
            shoot("folder", 0.1f)
        }
        robot.press("common.close")
    }

    private fun fillForm() {
        if (answers.form.isEmpty()) return
        robot.press("tool.menu")
        robot.press("menu.folder")
        robot.press("folder.form")
        answers.form.forEachIndexed { field, value ->
            // The fields are the last buttons of the page.
            robot.press(app.top.controls[app.top.controls.size - answers.form.size + field])
            robot.type(value)
            shoot("form", 0.2f)
        }
        robot.press("common.close")
        robot.press("common.close")
    }

    /** The console asks for a number before it does anything. */
    private fun console(mission: Mission) {
        val index = mission.devices.indexOfFirst { it.number != null }
        robot.write(listOf(Step.Go(Act.WALK, mission.devices[index].cell)))
        robot.press("act.use")
        shoot("console")
        app.back()
        robot.press("plan.undo")
    }

    private companion object {
        /** The form has to be right before the plan of this mission starts. */
        const val FORM_IS_FILLED_IN = 8
    }
}

private val plans = ConcurrentHashMap<Pair<Int, Int>, List<Step>>()

/** The safest quick plan, as a list of steps. It is looked for only once. */
fun goodPlan(mission: Mission): List<Step> = plans.getOrPut(mission.number to mission.variant) { findPlan(mission) }

/** Takes a picture of every screen. Most of them give something away. */
fun takePictures(folder: File, language: Language, viewport: Viewport, factor: Int, missions: IntRange, answers: Answers = Answers()) {
    var count = missions.first * 1000
    Tour(FakePlatform(), language, viewport, answers, missions = missions) { name, app ->
        val number = (++count).toString().padStart(5, '0')
        app.play(0f).writePng(File(folder, "${language.code}-${viewport.width}x${viewport.height}-$number-${app.profile.stage}-$name.png"), factor)
    }.run()
}
