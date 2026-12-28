package io.github.gaab7564.noisefloor.core.sim

import io.github.gaab7564.noisefloor.core.world.Building

/** One line of the plan, as the player writes it. */
sealed class Step {
    /** Go to [target] by the shortest route. */
    data class Go(val pace: Act, val target: Int) : Step()

    /** Stay where you are and do [act] for some seconds. [setting] is the power of the transmitter in milliwatts. */
    data class Hold(val act: Act, val seconds: Int, val setting: Int = 0) : Step()

    /** Use the device with index [device], typing [setting] into it if it asks for a number. */
    data class Use(val device: Int, val setting: Int = 0) : Step()

    /** Compact text form, used by the saved games. */
    fun encode(): String = when (this) {
        is Go -> "G,${pace.name},$target"
        is Hold -> "H,${act.name},$seconds,$setting"
        is Use -> "U,$device,$setting"
    }

    companion object {
        fun decode(text: String): Step {
            val parts = text.split(",")
            return when (parts[0]) {
                "G" -> Go(Act.valueOf(parts[1]), parts[2].toInt())
                "H" -> Hold(Act.valueOf(parts[1]), parts[2].toInt(), parts[3].toInt())
                "U" -> Use(parts[1].toInt(), parts.getOrNull(2)?.toInt() ?: 0)
                else -> throw IllegalArgumentException("unknown step")
            }
        }
    }
}

/** Why a plan cannot be committed. These are facts the player can see; alarms are not among them. */
enum class PlanIssue { NONE, UNREACHABLE, DEVICE_NOT_HERE, DEVICE_LOCKED, NO_OBJECTIVE, NOT_AT_EXIT, TOO_LONG, BATTERY }

/** The seconds that make up a plan. */
object Strides {
    /** Appends the strides needed to follow [route] from [from] at the given pace. Ladders are never run. */
    fun follow(building: Building, from: Int, route: IntArray, pace: Act, out: MutableList<Stride>) {
        var cell = from
        var index = 0
        while (index < route.size) {
            val next = route[index]
            val level = building.yOf(next) == building.yOf(cell)
            when {
                pace == Act.CREEP -> {
                    creep(cell, next, out)
                    cell = next
                    index++
                }
                pace == Act.RUN && level -> {
                    val after = if (index + 1 < route.size) route[index + 1] else -1
                    val long = after >= 0 && building.yOf(after) == building.yOf(next)
                    cell = if (long) after else next
                    out += Stride(Act.RUN, next, cell)
                    index += if (long) 2 else 1
                }
                else -> {
                    out += Stride(Act.WALK, next, next)
                    cell = next
                    index++
                }
            }
        }
    }

    /** Creeping takes two seconds for each cell, and both touch both cells. */
    fun creep(from: Int, to: Int, out: MutableList<Stride>) {
        out += Stride(Act.CREEP, to, from)
        out += Stride(Act.CREEP, from, to)
    }

    fun use(mission: Mission, device: Int, setting: Int, out: MutableList<Stride>) {
        val target = mission.devices[device]
        for (second in 1..target.seconds) {
            out += Stride(Act.USE, target.cell, target.cell, if (second == target.seconds) device else -1, setting)
        }
    }
}

/**
 * A plan turned into seconds, with everything the planning screen shows about it.
 *
 * @property starts tick at which each step begins; one extra entry marks the end of the plan
 * @property issue first problem found, or [PlanIssue.NONE]
 * @property issueStep step that causes the issue, or -1 if it concerns the plan as a whole
 */
class CompiledPlan private constructor(
    val mission: Mission,
    val steps: List<Step>,
    val strides: List<Stride>,
    val starts: IntArray,
    val issue: PlanIssue,
    val issueStep: Int,
) {
    val seconds: Int get() = strides.size

    /** State after each tick; entry 0 is the start. The sensors are deliberately left out. */
    val timeline: List<RunState> = trace()

    private fun trace(): List<RunState> {
        val engine = Engine(mission)
        val state = engine.newState()
        val states = ArrayList<RunState>(strides.size + 1)
        states += engine.newState()
        for (stride in strides) {
            engine.step(state, stride)
            states += engine.newState().also { it.copyFrom(state) }
        }
        return states
    }

    /** Cell reached at the end of a step; step -1 is the start of the mission. */
    fun cellAfter(step: Int): Int = timeline[starts[step + 1]].cell

    companion object {
        /**
         * Returns null if [steps] take more than [Mission.MAX_TICKS] seconds. Such a plan cannot be played, not
         * even to show it: the tables of the sensors end there.
         */
        fun of(mission: Mission, steps: List<Step>): CompiledPlan? {
            val strides = ArrayList<Stride>()
            val starts = IntArray(steps.size + 1)
            var cell = mission.start
            var issue = PlanIssue.NONE
            var issueStep = -1

            fun report(problem: PlanIssue, step: Int) {
                if (issue == PlanIssue.NONE) {
                    issue = problem
                    issueStep = step
                }
            }

            steps.forEachIndexed { index, step ->
                starts[index] = strides.size
                when (step) {
                    is Step.Hold -> {
                        if (step.seconds > Mission.MAX_TICKS) return null
                        repeat(step.seconds) { strides += Stride(step.act, cell, cell, setting = step.setting) }
                    }
                    is Step.Go -> {
                        val route = mission.building.route(cell, step.target)
                        if (route == null) report(PlanIssue.UNREACHABLE, index) else {
                            Strides.follow(mission.building, cell, route, step.pace, strides)
                            cell = step.target
                        }
                    }
                    is Step.Use -> {
                        val device = mission.devices[step.device]
                        if (device.cell == cell) Strides.use(mission, step.device, step.setting, strides)
                        else report(PlanIssue.DEVICE_NOT_HERE, index)
                    }
                }
                if (strides.size > Mission.MAX_TICKS) return null
            }
            starts[steps.size] = strides.size

            val plan = CompiledPlan(mission, steps.toList(), strides, starts, issue, issueStep)
            if (issue != PlanIssue.NONE) return plan
            val locked = plan.steps.indices.firstOrNull { isLocked(plan, it) }
            if (locked != null) return CompiledPlan(mission, plan.steps, strides, starts, PlanIssue.DEVICE_LOCKED, locked)
            return CompiledPlan(mission, plan.steps, strides, starts, overallIssue(plan), -1)
        }

        /** The plan made of the first [steps], as many as can be played. */
        fun longest(mission: Mission, steps: List<Step>): CompiledPlan =
            (steps.size downTo 0).firstNotNullOf { of(mission, steps.take(it)) }

        /** True if a device is used before what it needs is done. */
        private fun isLocked(plan: CompiledPlan, step: Int): Boolean {
            val needs = (plan.steps[step] as? Step.Use)?.let { plan.mission.devices[it.device].needs } ?: return false
            return plan.timeline[plan.starts[step]].flags and needs != needs
        }

        private fun overallIssue(plan: CompiledPlan): PlanIssue {
            val mission = plan.mission
            val end = plan.timeline.last()
            return when {
                end.joules > mission.battery -> PlanIssue.BATTERY
                plan.seconds > mission.timeLimit -> PlanIssue.TOO_LONG
                end.flags and mission.objective != mission.objective -> PlanIssue.NO_OBJECTIVE
                end.cell != mission.exit -> PlanIssue.NOT_AT_EXIT
                else -> PlanIssue.NONE
            }
        }
    }
}
