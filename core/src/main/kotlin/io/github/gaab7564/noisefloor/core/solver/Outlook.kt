package io.github.gaab7564.noisefloor.core.solver

import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.RunState

/**
 * Tells which states cannot succeed any more, whatever the sensors do: too far from what is still to be
 * done for the time or for the energy left. Dropping them makes the search several times shorter.
 *
 * The estimate is optimistic (every metre can be run, ladders included), so no plan is ever lost.
 */
internal class Outlook(private val mission: Mission) {
    /** What is left on the way to the exit through one device, from every cell. */
    private class Errand(val flag: Int, val metres: IntArray, val seconds: Int)

    private val toExit = metresTo(mission.exit)
    private val errands = mission.devices.filter { mission.objective and (1 shl it.sets) != 0 }.map { errand(it.sets) }

    private fun metresTo(target: Int): IntArray {
        val building = mission.building
        return IntArray(building.cellCount) { cell ->
            if (building.isReachable(cell)) building.route(cell, target)?.size ?: UNREACHABLE else UNREACHABLE
        }
    }

    private fun errand(flag: Int): Errand {
        val device = mission.devices.first { it.sets == flag }
        val here = metresTo(device.cell)
        return Errand(flag, IntArray(here.size) { here[it] + toExit[device.cell] }, device.seconds)
    }

    /** [state] only says which errands are done. */
    fun isHopeless(cell: Int, tick: Int, joules: Int, state: RunState): Boolean {
        val time = mission.timeLimit - tick
        val energy = mission.battery - joules
        if (!isPossible(toExit[cell], time, energy)) return true
        for (index in errands.indices) {
            val errand = errands[index]
            if (state.has(errand.flag)) continue
            if (!isPossible(errand.metres[cell], time - errand.seconds, energy - errand.seconds * Act.USE.draw)) return true
        }
        return false
    }

    /** True if some mix of the three paces covers the distance. */
    private fun isPossible(metres: Int, seconds: Int, joules: Int): Boolean {
        if (metres == 0) return seconds >= 0 && joules >= 0
        if (metres >= UNREACHABLE) return false
        val each = joules.toDouble() / metres
        val fastest = when {
            each >= RUN -> 0.5
            each >= WALK -> 1.0 - 0.5 * (each - WALK) / (RUN - WALK)
            each >= CREEP -> 2.0 - (each - CREEP) / (WALK - CREEP)
            else -> return false
        }
        return metres * fastest <= seconds + 0.001
    }

    private companion object {
        const val UNREACHABLE = 100_000

        /** Joules for each metre: running covers two in a second, creeping takes two seconds for one. */
        val RUN = Act.RUN.draw / 2.0
        val WALK = Act.WALK.draw * 1.0
        val CREEP = Act.CREEP.draw * 2.0
    }
}
