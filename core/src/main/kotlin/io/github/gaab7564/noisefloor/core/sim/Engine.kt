package io.github.gaab7564.noisefloor.core.sim

import io.github.gaab7564.noisefloor.core.physics.Heat
import io.github.gaab7564.noisefloor.core.physics.Electricity
import kotlin.math.exp

/**
 * Tightens every limit by a fixed amount. A plan that passes with a guard passes for a reason, not because
 * of how a number was rounded.
 */
class Guard(val sound: Double, val contrast: Double, val radio: Double) {
    fun of(sensor: Sensor): Double = when (sensor) {
        is ThermalCamera -> contrast
        is RadioMonitor -> radio
        else -> sound
    }

    companion object {
        val NONE = Guard(0.0, 0.0, 0.0)
        val STANDARD = Guard(sound = 0.5, contrast = 0.2, radio = 0.02)
    }
}

/**
 * The rules, one tick at a time. The game, the solver and the tests all use this class, so what the
 * solver proves is true of the game.
 *
 * @param extraHeat watts added to every act, for sensitivity checks
 */
class Engine(val mission: Mission, guard: Guard = Guard.NONE, private val extraHeat: Double = 0.0) {
    val moment = Moment(mission.building)

    private val sensors = mission.sensors.toTypedArray()
    private val guards = DoubleArray(sensors.size) { guard.of(sensors[it]) }

    val values = DoubleArray(sensors.size)
    val limits = DoubleArray(sensors.size)
    val tripped = BooleanArray(sensors.size)
    val nodes = BooleanArray(mission.circuit.nodes.size)

    fun newState(): RunState = RunState(mission.analogCount).also {
        it.cell = mission.start
        it.suit = mission.suitAtStart
        mission.bus?.let { bus -> it.analog[bus.slot] = bus.volts }
    }

    /** Advances [state] by one second and returns true if the alarm goes off. */
    fun step(state: RunState, stride: Stride): Boolean {
        moment.from = state.cell
        moment.stride = stride
        moment.state = state
        state.tick++
        state.cell = stride.to
        state.joules += stride.act.draw
        if (stride.device >= 0) state.set(mission.devices[stride.device].sets)

        updateAir(state)
        val powered = updateBus(state)
        for (special in mission.specials) special.advance(moment)

        val watts = stride.act.heat + extraHeat
        state.suit = Heat.step(state.suit, moment.airAt(state.cell), watts, Suit.CAPACITY, Suit.TIME_CONSTANT)

        for (index in sensors.indices) {
            val sensor = sensors[index]
            values[index] = sensor.value(moment)
            limits[index] = sensor.limit(moment)
            val working = powered || !sensor.onBus
            tripped[index] = working && values[index] >= limits[index] - guards[index]
        }
        return mission.circuit.evaluate(tripped, nodes, state)
    }

    private fun updateAir(state: RunState) {
        for (shift in mission.airShifts) {
            val base = mission.building.rooms[shift.room].air
            moment.air[shift.room] = if (!state.has(shift.flag)) base else {
                val age = (state.tick - state.since[shift.flag]).toDouble()
                shift.target + (base - shift.target) * exp(-age / shift.timeConstant)
            }
        }
    }

    /** Returns true if the bus can still feed the sensors at the end of the tick. */
    private fun updateBus(state: RunState): Boolean {
        val bus = mission.bus ?: return true
        val sinceCut = state.tick - state.since[bus.cutFlag]
        val onCapacitors = state.has(bus.cutFlag) && sinceCut < bus.generatorDelay
        if (!onCapacitors) {
            state.analog[bus.slot] = bus.volts
        } else if (sinceCut > 0) {
            val drained = bus.drainFlag >= 0 && state.has(bus.drainFlag)
            val timeConstant = if (drained) bus.timeConstant / 2 else bus.timeConstant
            state.analog[bus.slot] = Electricity.discharge(state.analog[bus.slot], 1.0, timeConstant)
        }
        return state.analog[bus.slot] >= bus.minimum
    }
}
