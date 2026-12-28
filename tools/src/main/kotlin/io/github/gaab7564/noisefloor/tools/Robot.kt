package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.CompiledPlan
import io.github.gaab7564.noisefloor.core.sim.Guard
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.PlanIssue
import io.github.gaab7564.noisefloor.core.sim.RunLog
import io.github.gaab7564.noisefloor.core.sim.Step
import io.github.gaab7564.noisefloor.core.sim.Stride
import io.github.gaab7564.noisefloor.core.sim.Strides
import io.github.gaab7564.noisefloor.core.solver.Solver
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Touch
import io.github.gaab7564.noisefloor.ui.gfx.Icons
import io.github.gaab7564.noisefloor.ui.screens.NumberPanel
import io.github.gaab7564.noisefloor.ui.screens.PlanScreen

/** Plays through the screen like a person: it only touches what is drawn there. */
class Robot(val app: App) {
    fun tap(x: Int, y: Int) {
        app.touch(Touch.DOWN, x, y)
        app.play(0.05f)
        app.touch(Touch.UP, x, y)
        app.play(0.05f)
    }

    fun has(key: String): Boolean = app.top.controls.any { it.label == app.texts[key] }

    private fun button(key: String): Button =
        app.top.controls.firstOrNull { it.label == app.texts[key] } ?: error("no button $key on ${app.top::class.simpleName}")

    /** Presses a button, for as long as it asks. */
    fun press(key: String) = press(button(key))

    fun press(button: Button) {
        val x = button.x + button.w / 2
        val y = button.y + button.h / 2
        if (button.holdSeconds == 0f) return tap(x, y)
        app.touch(Touch.DOWN, x, y)
        app.play(button.holdSeconds + 0.2f)
        app.touch(Touch.UP, x, y)
    }

    fun tapCell(cell: Int) {
        val map = (app.top as PlanScreen).map
        tap(map.centerX(cell), map.centerY(cell))
    }

    /** Writes a plan one touch at a time. */
    fun write(steps: List<Step>) {
        for (step in steps) when (step) {
            is Step.Go -> {
                press("act.${step.pace.name.lowercase()}")
                tapCell(step.target)
            }
            is Step.Hold -> if (step.act == Act.TRANSMIT) transmit(step) else repeat(step.seconds) { press("act.${step.act.name.lowercase()}") }
            is Step.Use -> use(step)
        }
    }

    private fun transmit(step: Step.Hold) {
        press("act.transmit")
        pressLabel(step.setting.toString())
        val more = app.top.controls.last { it.icon == Icons.RIGHT }
        repeat(step.seconds - 1) { press(more) }
        press("common.ok")
    }

    /** Devices that ask for a number open a keypad. */
    private fun use(step: Step.Use) {
        press("act.use")
        if (app.top is NumberPanel) type(step.setting.toString())
    }

    /** Types a number on a keypad and confirms it. */
    fun type(number: String) {
        for (digit in number) pressLabel(digit.toString())
        press("common.ok")
    }

    /** Writes on the page for longer texts, looking for each character like a person. */
    fun writeText(text: String) {
        for (char in text) {
            if (key(char) == null) labelled(if (char.isLetter()) "ABC" else "?123")?.let(::press)
            if (key(char) == null) press(app.top.controls.first { it.icon == Icons.SHIFT })
            press(checkNotNull(key(char)) { "no key for $char" })
        }
    }

    private fun key(char: Char): Button? = when (char) {
        ' ' -> button("keyboard.space")
        '\n' -> app.top.controls.first { it.icon == Icons.ENTER }
        else -> labelled(char.toString())
    }

    private fun labelled(label: String): Button? = app.top.controls.firstOrNull { it.label == label }

    fun pressLabel(label: String) = press(app.top.controls.first { it.label == label })
}

/** Finds the steps a player would write to obtain [strides]: as few as possible. */
fun stepsFor(mission: Mission, strides: List<Stride>): List<Step> {
    val steps = ArrayList<Step>()
    var cell = mission.start
    var index = 0
    while (index < strides.size) {
        val act = strides[index].act
        if (act.isPace) {
            val end = (strides.size downTo index + 1).first { follows(mission, cell, strides.subList(index, it)) }
            cell = strides[end - 1].to
            steps += Step.Go(act, cell)
            index = end
        } else {
            var end = index
            while (end < strides.size && strides[end].act == act && strides[end].setting == strides[index].setting && strides[end].device < 0) end++
            if (act == Act.USE) steps += strides[end++].let { Step.Use(it.device, it.setting) } else steps += Step.Hold(act, end - index, strides[index].setting)
            index = end
        }
    }
    return steps
}

private fun follows(mission: Mission, from: Int, strides: List<Stride>): Boolean {
    val route = mission.building.route(from, strides.last().to) ?: return false
    if (route.isEmpty() || strides.any { it.act != strides[0].act }) return false
    val expected = ArrayList<Stride>()
    Strides.follow(mission.building, from, route, strides[0].act, expected)
    return expected == strides
}

/** A plan that can be committed but rings the alarm: a good one with haste and care in the wrong places. */
fun carelessPlan(mission: Mission, good: List<Step>): List<Step> {
    fun paced(index: Int, from: Act, to: Act, steps: List<Step>): List<Step>? {
        val step = steps[index] as? Step.Go ?: return null
        return if (step.pace != from) null else steps.toMutableList().also { it[index] = step.copy(pace = to) }
    }
    val hurried = good.indices.mapNotNull { paced(it, Act.CREEP, Act.WALK, good) }
    val slowed = hurried.flatMap { plan ->
        plan.indices.flatMap { listOf(paced(it, Act.RUN, Act.WALK, plan), paced(it, Act.WALK, Act.CREEP, plan)) }.filterNotNull()
    }
    return (hurried + slowed).first {
        val plan = CompiledPlan.of(mission, it)
        plan != null && plan.issue == PlanIssue.NONE && RunLog.record(mission, plan.strides).alarmTick > 0
    }
}

/** The safest quick plan. Looking for it can take some seconds. */
fun findPlan(mission: Mission): List<Step> = stepsFor(mission, checkNotNull(Solver(mission, Guard.STANDARD).solve().fastest).strides)
