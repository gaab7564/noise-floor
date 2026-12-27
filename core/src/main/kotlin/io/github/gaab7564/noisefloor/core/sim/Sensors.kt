package io.github.gaab7564.noisefloor.core.sim

import io.github.gaab7564.noisefloor.core.physics.Acoustics
import io.github.gaab7564.noisefloor.core.physics.Heat
import io.github.gaab7564.noisefloor.core.physics.Radio
import io.github.gaab7564.noisefloor.core.world.Building
import kotlin.math.abs

/** An instrument that compares a measured value with a limit once per tick and trips when it reaches it. */
abstract class Sensor(val id: String, val cell: Int) {
    /** True if the sensor stops working when the bus of the building is down. */
    open val onBus: Boolean = false

    /** Computes whatever does not change during a run. Called once, when the mission is built. */
    open fun install(building: Building, horizon: Int) = Unit

    abstract fun value(moment: Moment): Double

    abstract fun limit(moment: Moment): Double
}

/** Noise heard by a microphone between two instants, in seconds. With a [period] it repeats. */
class NoiseEvent(val from: Int, val to: Int, val level: Double, val period: Int = 0) {
    /** Tick n covers the second that ends at n. */
    fun covers(tick: Int): Boolean {
        val second = tick - 1
        return if (period == 0) second in from until to else second >= from && (second - from) % period < to - from
    }
}

/** Ambient noise at a microphone: a steady level, scheduled events and possibly a machine switched on by a flag. */
class Ambient(
    val steady: Double,
    val events: List<NoiseEvent> = emptyList(),
    val machineFlag: Int = -1,
    val machineLevel: Double = Acoustics.SILENT,
) {
    fun level(tick: Int, machineOn: Boolean): Double {
        var level = steady
        for (event in events) if (event.covers(tick)) level = Acoustics.sum(level, event.level)
        return if (machineOn) Acoustics.sum(level, machineLevel) else level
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

    /** Ambient noise during the current tick. */
    fun noise(state: RunState): Double {
        val table = if (ambient.machineFlag >= 0 && state.has(ambient.machineFlag)) withMachine else quiet
        return table[state.tick]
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

    override fun install(building: Building, horizon: Int) {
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
        val age = (moment.state.tick - moment.state.since[block.flag]).toDouble()
        val air = moment.airAt(block.cell)
        return abs(Heat.step(block.temperature, air, 0.0, 1.0, block.timeConstant, age) - air)
    }

    override fun limit(moment: Moment): Double = contrast
}

/** Trips when it receives [sensitivity] milliwatts per square metre or more. */
class RadioMonitor(id: String, cell: Int, val sensitivity: Double, private val raised: NoiseEvent? = null) : Sensor(id, cell) {
    private lateinit var perMilliwatt: DoubleArray

    override fun install(building: Building, horizon: Int) {
        perMilliwatt = DoubleArray(building.cellCount) {
            Radio.fluxDensity(1.0, building.distance(it, cell), building.radioDivisor(it, cell))
        }
    }

    override fun value(moment: Moment): Double = moment.stride.milliwatts * perMilliwatt[moment.from]

    /** The limit follows the level of [raised] while that event lasts. */
    override fun limit(moment: Moment): Double =
        if (raised != null && raised.covers(moment.state.tick)) raised.level else sensitivity
}
