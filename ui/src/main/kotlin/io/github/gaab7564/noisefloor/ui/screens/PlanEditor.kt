package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.save.Draft
import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.CompiledPlan
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.PlanIssue
import io.github.gaab7564.noisefloor.core.sim.Step

/** Answer of the editor to a request of the player. */
enum class Edit { DONE, NOTHING_TO_USE, NO_ROUTE, TOO_LONG, IGNORED }

/**
 * The plan while it is being written. New steps go in at [caret], which is normally the end of the plan.
 * When a step is [selected], the controls change that step instead.
 */
class PlanEditor(val mission: Mission, private val draft: Draft) {
    var plan: CompiledPlan = CompiledPlan.longest(mission, draft.steps)
        private set

    /** True if the saved plan was too long and has lost its last steps. */
    val wasCut: Boolean = plan.steps.size < draft.steps.size

    init {
        if (wasCut) draft.steps.setTo(plan.steps)
    }

    var caret = draft.steps.size
        private set
    var selected = -1
        private set

    private val past = ArrayList<List<Step>>()
    private val future = ArrayList<List<Step>>()

    val steps: List<Step> get() = draft.steps
    val canUndo: Boolean get() = past.isNotEmpty()
    val canRedo: Boolean get() = future.isNotEmpty()

    /** The step that ◀, ▶ and DELETE refer to, or -1. */
    val focus: Int get() = if (selected >= 0) selected else caret - 1

    /** Where the runner is when the next step begins. */
    val currentCell: Int get() = plan.cellAfter(caret - 1)

    fun select(index: Int) {
        selected = if (index in steps.indices && index != selected) index else -1
        caret = steps.size
    }

    /** Puts the caret after the selected step, so that the next steps are written there. */
    fun insertAfterSelected() {
        caret = selected + 1
        selected = -1
    }

    fun go(pace: Act, target: Int): Edit {
        val moving = steps.getOrNull(selected) as? Step.Go
        val from = if (moving != null) plan.cellAfter(selected - 1) else currentCell
        if (from == target) return Edit.IGNORED
        if (mission.building.route(from, target) == null) return Edit.NO_ROUTE
        return if (moving != null) replace(selected, Step.Go(moving.pace, target)) else insert(Step.Go(pace, target))
    }

    /** One more second of waiting, or of whatever is done standing still. */
    fun hold(act: Act): Edit {
        val last = steps.getOrNull(focus)
        if (last is Step.Hold && last.act == act) return replace(focus, last.copy(seconds = last.seconds + 1))
        return insert(Step.Hold(act, 1))
    }

    /** The transmission selected on the time line, if there is one. */
    val transmission: Step.Hold? get() = (steps.getOrNull(selected) as? Step.Hold)?.takeIf { it.act == Act.TRANSMIT }

    /** Changes the selected transmission, or adds one: two in a row can have different powers. */
    fun transmit(seconds: Int, power: Int): Edit {
        val step = Step.Hold(Act.TRANSMIT, seconds, power)
        return if (transmission != null) replace(selected, step) else insert(step)
    }

    /** The device that USE refers to: that of the step in focus if it asks for a number, or the one at hand. */
    val deviceAtHand: Int
        get() = numbered?.device ?: mission.devices.indexOfFirst { it.cell == currentCell }

    /** The step in focus, if it types a number into a device. */
    val numbered: Step.Use? get() = (steps.getOrNull(focus) as? Step.Use)?.takeIf { mission.devices[it.device].number != null }

    fun use(setting: Int = 0): Edit {
        val device = deviceAtHand
        return when {
            device < 0 -> Edit.NOTHING_TO_USE
            numbered != null -> replace(focus, Step.Use(device, setting))
            else -> insert(Step.Use(device, setting))
        }
    }

    /** Moves the target of a step by one cell or changes its duration by one second. */
    fun nudge(by: Int): Edit = when (val step = steps.getOrNull(focus)) {
        is Step.Go -> {
            val building = mission.building
            val beside = building.neighbour(step.target, by, 0)
            val target = if (beside >= 0) beside else building.neighbour(step.target, 0, -by)
            when {
                target < 0 -> Edit.IGNORED
                target == plan.cellAfter(focus - 1) -> delete()
                else -> replace(focus, step.copy(target = target))
            }
        }
        is Step.Hold -> if (step.seconds + by == 0) delete() else replace(focus, step.copy(seconds = step.seconds + by))
        else -> Edit.IGNORED
    }

    /** Changes the pace of the selected step. */
    fun setPace(pace: Act): Edit {
        val step = steps.getOrNull(selected) as? Step.Go ?: return Edit.IGNORED
        return if (step.pace == pace) Edit.IGNORED else replace(selected, step.copy(pace = pace))
    }

    fun delete(): Edit {
        val index = focus
        if (index < 0) return Edit.IGNORED
        val wasSelected = selected >= 0
        return change(if (wasSelected) steps.size - 1 else caret - 1) { it.removeAt(index) }
    }

    fun clear() {
        if (steps.isNotEmpty()) change(0) { it.clear() }
    }

    fun undo() = travel(past, future)

    fun redo() = travel(future, past)

    private fun travel(from: ArrayList<List<Step>>, to: ArrayList<List<Step>>) {
        val target = from.removeLastOrNull() ?: return
        to += steps.toList()
        write(CompiledPlan.longest(mission, target))
        caret = steps.size
        selected = -1
    }

    private fun insert(step: Step): Edit = change(caret + 1) { it.add(caret, step) }

    private fun replace(index: Int, step: Step): Edit = change(caret, keepSelection = true) { it[index] = step }

    private fun change(nextCaret: Int, keepSelection: Boolean = false, edit: (MutableList<Step>) -> Unit): Edit {
        val before = steps.toList()
        val after = before.toMutableList().also(edit)
        val compiled = CompiledPlan.of(mission, after) ?: return Edit.TOO_LONG
        past += before
        if (past.size > MAX_UNDO) past.removeAt(0)
        future.clear()
        write(compiled)
        caret = nextCaret.coerceIn(0, steps.size)
        if (!keepSelection) selected = -1
        return Edit.DONE
    }

    private fun write(compiled: CompiledPlan) {
        plan = compiled
        draft.steps.setTo(compiled.steps)
    }

    private fun MutableList<Step>.setTo(steps: List<Step>) {
        clear()
        addAll(steps)
    }

    val isReady: Boolean get() = plan.issue == PlanIssue.NONE

    private companion object {
        const val MAX_UNDO = 100
    }
}
