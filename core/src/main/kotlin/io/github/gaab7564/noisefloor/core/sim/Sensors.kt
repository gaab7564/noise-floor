package io.github.gaab7564.noisefloor.core.sim

import io.github.gaab7564.noisefloor.core.physics.Acoustics
import io.github.gaab7564.noisefloor.core.physics.Heat
import io.github.gaab7564.noisefloor.core.physics.Radio
import io.github.gaab7564.noisefloor.core.world.Building
import kotlin.math.abs

/** An instrument that compares a measured value with a limit once per tick and trips when it reaches it. */
abstract class Sensor(val id: String, val cell: Int) {
    /** Scheduled events that change what this sensor hears. */
    open val events: List<NoiseEvent> get() = emptyList()

    /** True if the sensor stops working when the bus of the building is down. */
    open val onBus: Boolean = false

    /** Flag whose age matters to this sensor, or -1. */
    open val timedFlag: Int get() = -1

    /** Seconds after which that age no longer matters. */
    open val settlesAfter: Int get() = 0

    /** Computes whatever does not change during a run. Called once, when the mission is built. */
    open fun install(building: Building, horizon: Int) = Unit

    abstract fun value(moment: Moment): Double

    abstract fun limit(moment: Moment): Double

    /** True if the way through the building depends on this sensor. */
    open val isOnRoute: Boolean get() = true

    /** How close a sound made in a cell can come to the limit before second [horizon], in decibels. */
    open fun gap(cell: Int, sound: Double, horizon: Int): Double = Double.MAX_VALUE

    /** The same for whatever is not a sound, as a fraction of the limit. */
    open fun smallestGap(building: Building): Double = 1.0
}

/** Noise between two instants, in seconds. With a [period] it repeats. */
class NoiseEvent(val id: String, val from: Int, val to: Int, val level: Double, val period: Int = 0) {
    /** Tick n covers the second that ends at n. */
    fun covers(tick: Int): Boolean {
        val second = tick - 1
        return if (period == 0) second in from until to else second >= from && (second - from) % period < to - from
    }
}

/** A machine that makes [level] decibels at a microphone for [seconds] after [flag] is raised; for ever if zero. */
class Machine(val id: String, val flag: Int, val level: Double, val seconds: Int = 0) {
    fun isRunning(state: RunState): Boolean =
        state.has(flag) && (seconds == 0 || state.tick - state.since[flag] <= seconds)
}

/** Ambient noise at a microphone: a steady level, scheduled events and possibly a machine. */
class Ambient(val steady: Double, val events: List<NoiseEvent> = emptyList(), val machine: Machine? = null) {
    fun level(tick: Int, machineOn: Boolean): Double {
        var level = steady
        for (event in events) if (event.covers(tick)) level = Acoustics.sum(level, event.level)
        return if (machineOn && machine != null) Acoustics.sum(level, machine.level) else level
    }
}

/** Trips when the runner is [margin] decibels or more above the ambient noise. */
class Microphone(
    id: String,
    cell: Int,
    val ambient: Ambient,
    val margin: Double = 3.0,
    override val onBus: Boolean = false,
) : Sensor(id, cell) {
    /** Level at the microphone of a 0 dB source in each cell. */
    private lateinit var gain: DoubleArray
    private lateinit var quiet: DoubleArray
    private lateinit var withMachine: DoubleArray

    override val events: List<NoiseEvent> get() = ambient.events
    override val timedFlag: Int get() = ambient.machine?.takeIf { it.seconds > 0 }?.flag ?: -1
    override val settlesAfter: Int get() = (ambient.machine?.seconds ?: 0) + 1

    override fun install(building: Building, horizon: Int) {
        gain = DoubleArray(building.cellCount) { from ->
            Acoustics.levelAt(0.0, building.distance(from, cell), building.soundLoss(from, cell))
        }
        quiet = DoubleArray(horizon + 1) { ambient.level(it, machineOn = false) }
        withMachine = DoubleArray(horizon + 1) { ambient.level(it, machineOn = true) }
    }

    override fun value(moment: Moment): Double {
        val sound = moment.stride.act.sound
        return if (sound == Acoustics.SILENT) sound else sound + moment.worst { gain[it] }
    }

    /** Level at the microphone of a source of [sound] decibels in a cell. */
    fun levelFrom(cell: Int, sound: Double): Double = sound + gain[cell]

    override fun limit(moment: Moment): Double = noise(moment.state) + margin

    override fun gap(cell: Int, sound: Double, horizon: Int): Double =
        (1..horizon).minOf { minOf(abs(levelFrom(cell, sound) - quiet[it] - margin), abs(levelFrom(cell, sound) - withMachine[it] - margin)) }

    /** Ambient noise during the current tick. */
    fun noise(state: RunState): Double {
        val machine = ambient.machine
        return if (machine != null && machine.isRunning(state)) withMachine[state.tick] else quiet[state.tick]
    }
}

/** A hot object that cools in front of a camera from the moment a flag is set. */
class CoolingBlock(val flag: Int, val cell: Int, val temperature: Double, val timeConstant: Double)

/** Trips when something in view is [contrast] kelvin or more away from its background. */
class ThermalCamera(
    id: String,
    cell: Int,
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
    val contrast: Double,
    val block: CoolingBlock? = null,
    override val onBus: Boolean = false,
) : Sensor(id, cell) {
    private lateinit var view: BooleanArray

    override val timedFlag: Int get() = block?.flag ?: -1
    override val settlesAfter: Int get() = blockRise.indexOfFirst { it < contrast / 2 }.let { if (it < 0) blockRise.size else it }

    /** By the seconds since the block was put down. The air around it does not change during a mission. */
    private var blockRise = DoubleArray(0)

    override fun install(building: Building, horizon: Int) {
        if (block != null) {
            val initial = abs(block.temperature - building.rooms[building.roomIndex(block.cell)].air)
            blockRise = DoubleArray(horizon + 1) { Heat.rise(initial, it.toDouble(), block.timeConstant) }
        }
        view = BooleanArray(building.cellCount) {
            building.xOf(it) in left until right && building.yOf(it) in top until bottom
        }
    }

    fun sees(cell: Int): Boolean = view[cell]

    override fun value(moment: Moment): Double {
        val suit = moment.state.suit
        val runner = moment.worst { if (view[it]) abs(suit - moment.airAt(it)) else 0.0 }
        return maxOf(runner, blockContrast(moment))
    }

    private fun blockContrast(moment: Moment): Double {
        if (block == null || !moment.state.has(block.flag)) return 0.0
        return blockRise[moment.state.tick - moment.state.since[block.flag]]
    }

    override fun limit(moment: Moment): Double = contrast
}

/** Trips when it receives [sensitivity] milliwatts per square metre or more. */
class RadioMonitor(id: String, cell: Int, val sensitivity: Double, val raised: NoiseEvent? = null) : Sensor(id, cell) {
    private lateinit var perMilliwatt: DoubleArray

    override val events: List<NoiseEvent> get() = listOfNotNull(raised)

    override fun install(building: Building, horizon: Int) {
        perMilliwatt = DoubleArray(building.cellCount) {
            Radio.fluxDensity(1.0, building.distance(it, cell), building.radioDivisor(it, cell))
        }
    }

    override fun value(moment: Moment): Double = moment.stride.transmitted * perMilliwatt[moment.from]

    override fun smallestGap(building: Building): Double {
        val limits = listOfNotNull(sensitivity, raised?.level)
        return (0 until building.cellCount).filter(building::isReachable).minOf { cell ->
            Transmitter.POWERS.minOf { power -> limits.minOf { abs(power * perMilliwatt[cell] / it - 1.0) } }
        }
    }

    /** The limit follows the level of [raised] while that event lasts. */
    override fun limit(moment: Moment): Double =
        if (raised != null && raised.covers(moment.state.tick)) raised.level else sensitivity
}
