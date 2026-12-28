package io.github.gaab7564.noisefloor.core.sim

import io.github.gaab7564.noisefloor.core.logic.Circuit
import io.github.gaab7564.noisefloor.core.logic.GateKind
import io.github.gaab7564.noisefloor.core.physics.Electricity
import io.github.gaab7564.noisefloor.core.world.Building
import kotlin.math.abs

/**
 * Something the runner can use from the cell where it stands.
 *
 * @property seconds how long it takes
 * @property sets flag raised when the use is completed
 * @property needs bits that must already be raised
 */
class Device(
    val id: String,
    val cell: Int,
    val seconds: Int,
    val sets: Int,
    val needs: Int = 0,
    val number: NumberField? = null,
)

/** A number of up to [digits] digits that a device asks for. Only the solver reads the [answer]. */
class NumberField(val digits: Int, val answer: Int)

/**
 * Supply of the sensors, in a cabinet at [cell]. When [cutFlag] is raised the capacitors take over, until the generator starts.
 * An equal load in parallel, switched on by [drainFlag], halves the time constant.
 */
class PowerBus(
    val cell: Int,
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
    fun install(building: Building, horizon: Int) = Unit

    fun advance(moment: Moment)

    /**
     * How close any choice of the player can come to a threshold of this rule, as a fraction of it. The
     * audit wants it to be larger than what is lost by reading rounded numbers.
     */
    fun smallestGap(building: Building): Double = 1.0
}

/** An appliance that adds to the current when [flag] is raised. */
class Load(val flag: Int, val watts: Int)

/** A switch in a box at [cell] that opens, and raises [cutFlag], above [amperes]. [base] watts are always on. */
class Breaker(val cell: Int, val volts: Int, val amperes: Int, val base: Int, val loads: List<Load>, val cutFlag: Int) : Special {
    override fun advance(moment: Moment) {
        val state = moment.state
        if (state.has(cutFlag)) return
        var watts = base
        for (index in loads.indices) if (state.has(loads[index].flag)) watts += loads[index].watts
        if (watts > volts * amperes) state.set(cutFlag)
    }

    override fun smallestGap(building: Building): Double =
        (0 until (1 shl loads.size)).minOf { chosen ->
            val watts = base + loads.indices.sumOf { if (chosen and (1 shl it) != 0) loads[it].watts else 0 }
            abs(watts.toDouble() / (volts * amperes) - 1.0)
        }
}

/** Something the data sheets do not say, which a few measurements before the plan can tell. */
sealed class Probe {
    /** Test cut of the supply: the voltage can be read a chosen number of seconds later. */
    class Discharge(val bus: PowerBus) : Probe() {
        fun volts(second: Int): Double = Electricity.discharge(bus.volts, second.toDouble(), bus.timeConstant)
    }

    /** Test pulses on the two inputs of the unmarked gate at position [node] of the circuit. */
    class Pulse(val node: Int, private val kind: GateKind) : Probe() {
        /** Output of the gate; bit 0 of [inputs] is the first input and bit 1 the second. */
        fun output(inputs: Int): Boolean = kind.output(high = Integer.bitCount(inputs), of = 2)
    }

    companion object {
        /** Measurements allowed for each set of numbers. */
        const val TRIES = 2
    }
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
    val probe: Probe? = null,
) {
    /** Seconds after which the age of a flag stops making a difference; the tables of the solver stay smaller. */
    fun settlesAfter(flag: Int): Int = maxOf(
        if (flag == bus?.cutFlag) bus.generatorDelay else 0,
        airShifts.filter { it.flag == flag }.maxOfOrNull { (SETTLED * it.timeConstant).toInt() } ?: 0,
        sensors.filter { it.timedFlag == flag }.maxOfOrNull { it.settlesAfter } ?: 0,
    )

    /** Flags whose age, and not only their state, has an effect on what happens later. */
    val timedFlags: IntArray = (
        listOfNotNull(bus?.cutFlag, bus?.drainFlag) + airShifts.map { it.flag } + sensors.map { it.timedFlag }
        ).filter { it >= 0 }.distinct().sorted().toIntArray()

    /** Everything that happens at a known time, once each. */
    val events: List<NoiseEvent> = sensors.flatMap { it.events }.distinctBy { it.id }

    /** Longest run that any table must cover. */
    val horizon: Int = maxOf(timeLimit, MAX_TICKS)

    init {
        sensors.forEach { it.install(building, horizon) }
        specials.forEach { it.install(building, horizon) }
    }

    /** False while the capacitors are too empty for the sensors on the bus. */
    fun isPowered(state: RunState): Boolean = bus == null || state.analog[bus.slot] >= bus.minimum

    fun isDone(state: RunState): Boolean = state.cell == exit && state.flags and objective == objective

    /** Same mission with some parts replaced. The tests use it to check that every constraint matters. */
    fun with(
        timeLimit: Int = this.timeLimit,
        battery: Int = this.battery,
        sensors: List<Sensor> = this.sensors,
        circuit: Circuit = this.circuit,
    ): Mission = Mission(
        number, variant, building, start, exit, suitAtStart, timeLimit, battery, sensors, devices, objective,
        par, acts, circuit, analogCount, bus, airShifts, specials, probe,
    )

    companion object {
        val BASIC_ACTS = setOf(Act.WAIT, Act.CREEP, Act.WALK, Act.RUN, Act.USE)

        /** Time constants after which an exponential is as good as finished. */
        private const val SETTLED = 5

        /** Longest plan that can be written. */
        const val MAX_TICKS = 240
    }
}
