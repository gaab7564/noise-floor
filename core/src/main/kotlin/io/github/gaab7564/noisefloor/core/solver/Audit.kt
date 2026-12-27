package io.github.gaab7564.noisefloor.core.solver

import io.github.gaab7564.noisefloor.core.physics.Acoustics
import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.Guard
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.Moment
import io.github.gaab7564.noisefloor.core.sim.RunLog
import io.github.gaab7564.noisefloor.core.sim.Sensor
import io.github.gaab7564.noisefloor.core.sim.Stride
import io.github.gaab7564.noisefloor.core.sim.Strides
import io.github.gaab7564.noisefloor.core.sim.ThermalCamera
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.roundToInt

/** Result of one check. The detail can contain spoilers: write it to a file, never to a public log. */
class Finding(val check: String, val passed: Boolean, val detail: String)

/**
 * Proves that a mission is fair. Every variant must be solvable with room for rounding errors, every
 * constraint must matter, and neither habits nor the solution of another variant may work.
 */
class Audit(private val variants: List<Mission>) {
    private val safest by lazy { variants.map { Solver(it, Guard.STANDARD).solve() } }

    fun run(): List<Finding> = findings().toList()

    /** The same checks one at a time, the quickest first, for whoever wants to stop at the first failure. */
    fun findings(): Sequence<Finding> = sequence {
        for (index in variants.indices) yieldAll(noTies(index))
        for (index in variants.indices) {
            val best = Solver(variants[index]).solve()
            yieldAll(solvable(index, best))
            yieldAll(habitsFail(index))
            yieldAll(othersFail(index, best))
            yieldAll(constraintsMatter(index, best))
        }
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
            Finding("$name is solvable with a guard", listOf(safest[index].fastest, safest[index].cheapest).all { it != null && passes(mission, it.strides) }, describe(safest[index].fastest)),
        )
    }

    private fun constraintsMatter(index: Int, best: Solution): Sequence<Finding> = sequence {
        val mission = variants[index]
        val name = "variant ${mission.variant}"
        for (muted in mission.sensors.indices.filter { mission.sensors[it].isOnRoute && mission.circuit.reachesAlarm(it) }) {
            val without = mission.with(sensors = mission.sensors.mapIndexed { i, sensor -> if (i == muted) Muted(sensor) else sensor })
            yield(improves("$name needs sensor ${muted + 1}", best, without))
        }
        yield(improves("$name needs its battery limit", best, mission.with(battery = Int.MAX_VALUE)))
        yield(improves("$name needs its time limit", best, mission.with(timeLimit = mission.timeLimit * 3 / 2)))
    }

    private fun improves(check: String, before: Solution, easier: Mission): Finding {
        val after = Solver(easier, rival = before).solve()
        val faster = after.fastest != null && before.fastest != null && after.fastest.seconds < before.fastest.seconds
        val cheaper = after.cheapest != null && before.cheapest != null && after.cheapest.joules < before.cheapest.joules
        return Finding(check, faster || cheaper, "becomes ${describe(after.fastest)} and ${describe(after.cheapest)}")
    }

    /**
     * A value that lands on a limit to within a rounding error would make the player doubt a correct
     * calculation, so no choice may come that close.
     */
    private fun noTies(index: Int): List<Finding> {
        val mission = variants[index]
        val building = mission.building
        val sounds = mission.acts.filter { it.sound != Acoustics.SILENT }.map { it.sound }
        val cells = (0 until building.cellCount).filter(building::isReachable)
        val closest = mission.sensors.minOf { sensor -> cells.minOf { cell -> sounds.minOf { sensor.gap(cell, it, mission.timeLimit) } } }
        val special = minOf(mission.specials.minOfOrNull { it.smallestGap(building) } ?: 1.0, mission.sensors.minOf { it.smallestGap(building) })
        return listOf(
            Finding("variant ${mission.variant} has no ties between sounds", closest >= SMALLEST_GAP, "closest $closest dB"),
            Finding("variant ${mission.variant} has no other ties", special >= SMALLEST_FRACTION, "closest ${100 * special} %"),
            Finding("variant ${mission.variant} has no times on the edge of a second", moments(mission).all { abs(it - it.roundToInt()) >= Guard.STANDARD.seconds }, moments(mission).toString()),
        )
    }

    /** Times that the player works out and then compares with whole seconds: how long capacitors last, when a block is cold. */
    private fun moments(mission: Mission): List<Double> {
        val building = mission.building
        val cooling = mission.sensors.filterIsInstance<ThermalCamera>().mapNotNull { camera ->
            camera.block?.let { it.timeConstant * ln(abs(it.temperature - building.rooms[building.roomIndex(it.cell)].air) / camera.contrast) }
        }
        return cooling + listOfNotNull(mission.bus?.let { it.timeConstant * ln(it.volts / it.minimum) })
    }

    /** The same stops as in a good plan, joined by the shortest way at a single pace and without waiting. */
    private fun habitsFail(index: Int): List<Finding> {
        val mission = variants[index]
        val stops = safest[index].fastest?.strides.orEmpty().filter { !it.act.isPace && it.act != Act.WAIT }
        return listOf(Act.CREEP, Act.WALK, Act.RUN).map { pace ->
            val strides = ArrayList<Stride>()
            var cell = mission.start
            for (stop in stops) {
                Strides.follow(mission.building, cell, mission.building.route(cell, stop.to)!!, pace, strides)
                strides += stop
                cell = stop.to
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
        if (!isPossible(mission, strides)) return false
        val log = RunLog.record(mission, strides)
        return log.succeeded && strides.size <= mission.timeLimit && log.states.last().joules <= mission.battery
    }

    private fun isPossible(mission: Mission, strides: List<Stride>): Boolean {
        var cell = mission.start
        for (stride in strides) {
            if (!mission.building.isReachable(stride.via) || !mission.building.isReachable(stride.to)) return false
            if (stride.device >= 0 && mission.devices.getOrNull(stride.device)?.cell != cell) return false
            cell = stride.to
        }
        return true
    }

    private fun outcome(mission: Mission, strides: List<Stride>): String {
        if (!isPossible(mission, strides)) return "impossible"
        val log = RunLog.record(mission, strides)
        return "alarm at ${log.alarmTick}, ${strides.size} of ${mission.timeLimit} s, ${log.states.last().joules} of ${mission.battery} J"
    }

    private fun describe(route: Route?): String = if (route == null) "none" else "${route.seconds} s ${route.joules} J"

    private companion object {
        /** Twice what is lost by reading every level with one decimal. */
        const val SMALLEST_GAP = 0.1

        /** The same for the quantities that are not levels. */
        const val SMALLEST_FRACTION = 0.02
    }
}

/** Stands in for a sensor that has been taken off the wall. */
private class Muted(sensor: Sensor) : Sensor(sensor.id, sensor.cell) {
    override fun value(moment: Moment): Double = Double.NEGATIVE_INFINITY

    override fun limit(moment: Moment): Double = 0.0
}
