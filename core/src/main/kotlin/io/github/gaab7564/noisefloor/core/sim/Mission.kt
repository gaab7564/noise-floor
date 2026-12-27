package io.github.gaab7564.noisefloor.core.sim

import io.github.gaab7564.noisefloor.core.logic.Circuit
import io.github.gaab7564.noisefloor.core.world.Building

/**
 * Something the runner can use from the cell where it stands.
 *
 * @property seconds how long it takes
 * @property sets flag raised when the use is completed
 * @property needs bits that must already be raised
 */
class Device(val id: String, val cell: Int, val seconds: Int, val sets: Int, val needs: Int = 0)

/**
 * Supply of the sensors. When [cutFlag] is raised the capacitors take over, until the generator starts.
 * An equal load in parallel, switched on by [drainFlag], halves the time constant.
 */
class PowerBus(
    val slot: Int,
    val volts: Double,
    val minimum: Double,
    val timeConstant: Double,
    val cutFlag: Int,
    val generatorDelay: Int,
    val drainFlag: Int = -1,
)

/** The air of a room starts moving towards [target] when a flag is raised. */
class AirShift(val room: Int, val flag: Int, val target: Double, val timeConstant: Double)

/** Part of a mission with its own rule, evaluated after the devices and before the sensors. */
interface Special {
    fun install(building: Building, horizon: Int)

    fun advance(moment: Moment)
}

/** The best plans the solver knows, shown in the report for comparison. */
class Par(val seconds: Int, val joules: Int, val leanSeconds: Int, val leanJoules: Int)

/**
 * A complete problem: a building, its instruments, and what counts as success.
 *
 * Flags are numbered bits of [RunState.flags]; what each one means is up to the mission.
 *
 * @property objective bits that must be raised when the runner reaches [exit]
 * @property acts what the runner is equipped for in this mission
 */
class Mission(
    val number: Int,
    val variant: Int,
    val building: Building,
    val start: Int,
    val exit: Int,
    val suitAtStart: Double,
    val timeLimit: Int,
    val battery: Int,
    val sensors: List<Sensor>,
    val devices: List<Device>,
    val objective: Int,
    val par: Par,
    val acts: Set<Act> = BASIC_ACTS,
    val circuit: Circuit = Circuit.anyOf(sensors.size),
    val analogCount: Int = 0,
    val bus: PowerBus? = null,
    val airShifts: List<AirShift> = emptyList(),
    val specials: List<Special> = emptyList(),
) {
    init {
        val horizon = maxOf(timeLimit, MAX_TICKS)
        sensors.forEach { it.install(building, horizon) }
        specials.forEach { it.install(building, horizon) }
    }

    fun isDone(state: RunState): Boolean = state.cell == exit && state.flags and objective == objective

    /** Same mission with some parts replaced. The tests use it to check that every constraint matters. */
    fun with(
        timeLimit: Int = this.timeLimit,
        battery: Int = this.battery,
        sensors: List<Sensor> = this.sensors,
        circuit: Circuit = this.circuit,
    ): Mission = Mission(
        number, variant, building, start, exit, suitAtStart, timeLimit, battery, sensors, devices, objective,
        par, acts, circuit, analogCount, bus, airShifts, specials,
    )

    companion object {
        val BASIC_ACTS = setOf(Act.WAIT, Act.CREEP, Act.WALK, Act.RUN, Act.USE)

        /** Longest plan the editor accepts. */
        const val MAX_TICKS = 240
    }
}
