package io.github.gaab7564.noisefloor.core.sim

import io.github.gaab7564.noisefloor.core.physics.Heat
import kotlin.math.exp

/**
 * Tightens every limit by a fixed amount. A plan that passes with a guard passes for a reason, not because
 * of how a number was rounded.
 */
class Guard(val sound: Double, val contrast: Double, val radio: Double, val seconds: Double) {
    fun of(sensor: Sensor): Double = when (sensor) {
        is ThermalCamera -> contrast
        is RadioMonitor -> radio
        else -> sound
    }

    companion object {
        val NONE = Guard(0.0, 0.0, 0.0, 0.0)
        val STANDARD = Guard(sound = 0.5, contrast = 0.2, radio = 0.02, seconds = 0.3)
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

    private val circuit = mission.circuit.guarded(guard.seconds)
    private val sensors = mission.sensors.toTypedArray()

    // The exponentials are computed once: the solver takes tens of millions of steps.
    private val suitKeeps = exp(-1.0 / Suit.TIME_CONSTANT)
    private val busKeeps = mission.bus?.let { exp(-1.0 / it.timeConstant) } ?: 0.0
    private val drainedBusKeeps = busKeeps * busKeeps

    // With a guard the capacitors last a little longer than they should.
    private val busMinimum = mission.bus?.let { it.minimum * exp(-guard.seconds / it.timeConstant) } ?: 0.0
    private val drainedBusMinimum = mission.bus?.let { it.minimum * exp(-2 * guard.seconds / it.timeConstant) } ?: 0.0
    private val airKeeps = Array(mission.airShifts.size) { shift ->
        DoubleArray(mission.horizon + 1) { exp(-it / mission.airShifts[shift].timeConstant) }
    }

    /** A sensor that only drives a machine is taken at its word: there, tripping early can be an advantage. */
    private val guards = DoubleArray(sensors.size) { if (mission.circuit.reachesAlarm(it)) guard.of(sensors[it]) else 0.0 }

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
        state.suit = Heat.step(state.suit, moment.airAt(state.cell), watts, Suit.CAPACITY, suitKeeps)

        for (index in sensors.indices) {
            val sensor = sensors[index]
            values[index] = sensor.value(moment)
            limits[index] = sensor.limit(moment)
            val working = powered || !sensor.onBus
            tripped[index] = working && values[index] >= limits[index] - guards[index]
        }
        return circuit.evaluate(tripped, nodes, state)
    }

    private fun updateAir(state: RunState) {
        for (index in airKeeps.indices) {
            val shift = mission.airShifts[index]
            val base = mission.building.rooms[shift.room].air
            moment.air[shift.room] = if (!state.has(shift.flag)) base else {
                shift.target + (base - shift.target) * airKeeps[index][state.tick - state.since[shift.flag]]
            }
        }
    }

    /** Returns true if the bus can still feed the sensors at the end of the tick. */
    private fun updateBus(state: RunState): Boolean {
        val bus = mission.bus ?: return true
        val sinceCut = state.tick - state.since[bus.cutFlag]
        val drained = bus.drainFlag >= 0 && state.has(bus.drainFlag)
        val onCapacitors = state.has(bus.cutFlag) && sinceCut < bus.generatorDelay
        if (!onCapacitors) {
            state.analog[bus.slot] = bus.volts
        } else if (sinceCut > 0) {
            state.analog[bus.slot] *= if (drained) drainedBusKeeps else busKeeps
        }
        return state.analog[bus.slot] >= if (drained) drainedBusMinimum else busMinimum
    }
}
