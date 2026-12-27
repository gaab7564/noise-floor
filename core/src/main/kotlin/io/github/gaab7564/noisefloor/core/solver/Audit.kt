package io.github.gaab7564.noisefloor.core.solver

import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.Guard
import io.github.gaab7564.noisefloor.core.sim.Microphone
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.Moment
import io.github.gaab7564.noisefloor.core.sim.RunLog
import io.github.gaab7564.noisefloor.core.sim.Sensor
import io.github.gaab7564.noisefloor.core.sim.Stride
import io.github.gaab7564.noisefloor.core.sim.Strides
import kotlin.math.abs

/** Result of one check. The detail can contain spoilers: write it to a file, never to a public log. */
class Finding(val check: String, val passed: Boolean, val detail: String)

/**
 * Proves that a mission is fair. Every variant must be solvable with room for rounding errors, every
 * constraint must matter, and neither habits nor the solution of another variant may work.
 */
class Audit(private val variants: List<Mission>) {
    private val safest = variants.map { Solver(it, Guard.STANDARD).solve() }

    fun run(): List<Finding> = variants.indices.flatMap { index ->
        val best = Solver(variants[index]).solve()
        solvable(index, best) + constraintsMatter(index, best) + noTies(index) + habitsFail(index) + othersFail(index, best)
    }

    private fun solvable(index: Int, best: Solution): List<Finding> {
        val mission = variants[index]
        val name = "variant ${mission.variant}"
        val found = best.fastest != null && best.cheapest != null && best.complete
        val par = mission.par
        val parIsRight = found && best.fastest!!.seconds == par.seconds && best.fastest.joules == par.joules &&
            best.cheapest!!.seconds == par.leanSeconds && best.cheapest.joules == par.leanJoules
        return listOf(
            Finding("$name is solvable", found, "fastest ${describe(best.fastest)}, cheapest ${describe(best.cheapest)}, ${best.states} states"),
            Finding("$name has the right par", parIsRight, "expected ${describe(best.fastest)} and ${describe(best.cheapest)}"),
            Finding("$name is solvable with a guard", safest[index].fastest != null, describe(safest[index].fastest)),
        )
    }

    private fun constraintsMatter(index: Int, best: Solution): List<Finding> {
        val mission = variants[index]
        val name = "variant ${mission.variant}"
        val sensors = mission.sensors.indices.map { muted ->
            val without = mission.with(sensors = mission.sensors.mapIndexed { i, sensor -> if (i == muted) Muted(sensor) else sensor })
            improves("$name needs sensor ${muted + 1}", best, Solver(without).solve())
        }
        val battery = improves("$name needs its battery limit", best, Solver(mission.with(battery = Int.MAX_VALUE)).solve())
        val time = improves("$name needs its time limit", best, Solver(mission.with(timeLimit = mission.timeLimit * 3 / 2)).solve())
        return sensors + battery + time
    }

    private fun improves(check: String, before: Solution, after: Solution): Finding {
        val faster = after.fastest != null && before.fastest != null && after.fastest.seconds < before.fastest.seconds
        val cheaper = after.cheapest != null && before.cheapest != null && after.cheapest.joules < before.cheapest.joules
        return Finding(check, faster || cheaper, "becomes ${describe(after.fastest)} and ${describe(after.cheapest)}")
    }

    /**
     * A sound that lands on a limit to within a rounding error would make the player doubt a correct
     * calculation, so no combination of cell, pace and microphone may come that close.
     */
    private fun noTies(index: Int): Finding {
        val mission = variants[index]
        var closest = Double.MAX_VALUE
        for (sensor in mission.sensors.filterIsInstance<Microphone>()) {
            val limits = (1..mission.timeLimit).map { sensor.ambient.level(it, machineOn = false) + sensor.margin }.distinct()
            for (cell in 0 until mission.building.cellCount) {
                if (!mission.building.isReachable(cell)) continue
                for (act in mission.acts) for (limit in limits) {
                    closest = minOf(closest, abs(sensor.levelFrom(cell, act.sound) - limit))
                }
            }
        }
        return Finding("variant ${mission.variant} has no ties", closest >= SMALLEST_GAP, "closest $closest dB")
    }

    /** One pace for the whole route, by the shortest way. */
    private fun habitsFail(index: Int): List<Finding> {
        val mission = variants[index]
        val order = safest[index].fastest?.strides.orEmpty().map { it.device }.filter { it >= 0 }
        return listOf(Act.CREEP, Act.WALK, Act.RUN).map { pace ->
            val strides = ArrayList<Stride>()
            var cell = mission.start
            for (device in order) {
                val target = mission.devices[device].cell
                Strides.follow(mission.building, cell, mission.building.route(cell, target)!!, pace, strides)
                Strides.use(mission, device, strides)
                cell = target
            }
            Strides.follow(mission.building, cell, mission.building.route(cell, mission.exit)!!, pace, strides)
            Finding("variant ${mission.variant} cannot be done at pace ${pace.ordinal}", !passes(mission, strides), outcome(mission, strides))
        }
    }

    private fun othersFail(index: Int, best: Solution): List<Finding> = variants.indices.filter { it != index }.flatMap { other ->
        listOf(best.fastest, best.cheapest, safest[index].fastest, safest[index].cheapest).filterNotNull().mapIndexed { i, route ->
            Finding(
                "plan ${i + 1} of variant ${variants[index].variant} fails in variant ${variants[other].variant}",
                !passes(variants[other], route.strides), outcome(variants[other], route.strides),
            )
        }
    }

    private fun passes(mission: Mission, strides: List<Stride>): Boolean {
        val log = RunLog.record(mission, strides)
        return log.succeeded && strides.size <= mission.timeLimit && log.states.last().joules <= mission.battery
    }

    private fun outcome(mission: Mission, strides: List<Stride>): String {
        val log = RunLog.record(mission, strides)
        return "alarm at ${log.alarmTick}, ${strides.size} of ${mission.timeLimit} s, ${log.states.last().joules} of ${mission.battery} J"
    }

    private fun describe(route: Route?): String = if (route == null) "none" else "${route.seconds} s ${route.joules} J"

    private companion object {
        /** Twice what is lost by reading every level with one decimal. */
        const val SMALLEST_GAP = 0.1
    }
}

/** Stands in for a sensor that has been taken off the wall. */
private class Muted(sensor: Sensor) : Sensor(sensor.id, sensor.cell) {
    override fun value(moment: Moment): Double = Double.NEGATIVE_INFINITY

    override fun limit(moment: Moment): Double = 0.0
}
