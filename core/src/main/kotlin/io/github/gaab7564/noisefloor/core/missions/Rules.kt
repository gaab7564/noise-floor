// SPDX-License-Identifier: MIT
//
// NOISE FLOOR - rules used by single missions.
//
// The sim folder has the rules that the whole game shares. The ones in this file belong to one or two
// missions each, and the player meets them there for the first time.
//
// Conventions
//   - A sensor compares a value with a limit once per second and trips when it reaches it.
//   - A special is anything else that changes during a run.
//   - Tables are computed once, when the mission is built: the solver runs these rules millions of times.
//   - Frequencies are in megahertz, data in megabits, flux densities in milliwatts per square metre,
//     altitudes in kilometres and orbital times in minutes.
//
// Reading further spoils the game.

package io.github.gaab7564.noisefloor.core.missions

import io.github.gaab7564.noisefloor.core.physics.Acoustics
import io.github.gaab7564.noisefloor.core.physics.Periods
import io.github.gaab7564.noisefloor.core.physics.Radio
import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.Moment
import io.github.gaab7564.noisefloor.core.sim.NoiseEvent
import io.github.gaab7564.noisefloor.core.sim.Sensor
import io.github.gaab7564.noisefloor.core.sim.Special
import io.github.gaab7564.noisefloor.core.sim.Transmitter
import io.github.gaab7564.noisefloor.core.world.Building
import kotlin.math.abs

/** A receiver that wants [data] megabits. It hears nothing below [minimum] and is slower the noisier the band is. */
class RadioLink(
    val id: String,
    val cell: Int,
    val slot: Int,
    val doneFlag: Int,
    val minimum: Double,
    val bandwidth: Double,
    val data: Double,
    val noise: Double,
    val storm: NoiseEvent? = null,
) : Special {
    private lateinit var perMilliwatt: DoubleArray

    override fun install(building: Building, horizon: Int) {
        perMilliwatt = densities(building)
    }

    private fun densities(building: Building) = DoubleArray(building.cellCount) {
        Radio.fluxDensity(1.0, building.distance(it, cell), building.radioDivisor(it, cell))
    }

    fun noiseAt(tick: Int): Double = if (storm != null && storm.covers(tick)) storm.level else noise

    /** Flux density at the receiver during this second. */
    fun signal(moment: Moment): Double = moment.stride.transmitted * perMilliwatt[moment.from]

    override fun advance(moment: Moment) {
        val state = moment.state
        if (state.has(doneFlag) || moment.stride.act != Act.TRANSMIT) return
        val signal = signal(moment)
        if (signal < minimum) return
        state.analog[slot] = minOf(data, state.analog[slot] + Radio.capacity(bandwidth, signal, noiseAt(state.tick)))
        if (state.analog[slot] >= data) state.set(doneFlag)
    }

    override fun smallestGap(building: Building): Double = densities(building).indices.filter(building::isReachable).minOf { cell ->
        Transmitter.POWERS.minOf { abs(it * perMilliwatt[cell] / minimum - 1.0) }
    }
}

/** Two microphones wired against each other: what reaches both at the same level cancels out. */
class MicrophonePair(
    id: String,
    cell: Int,
    val other: Int,
    val noise: Double,
    val margin: Double = 3.0,
    val difference: Double = 1.0,
    override val onBus: Boolean = false,
) : Sensor(id, cell) {
    private lateinit var first: DoubleArray
    private lateinit var second: DoubleArray

    override fun install(building: Building, horizon: Int) {
        first = gains(building, cell)
        second = gains(building, other)
    }

    private fun gains(building: Building, to: Int) = DoubleArray(building.cellCount) {
        Acoustics.levelAt(0.0, building.distance(it, to), building.soundLoss(it, to))
    }

    /** The difference between the two levels, or less if neither of them comes out of the noise. */
    private fun imbalance(cell: Int, sound: Double): Double {
        val excess = sound + maxOf(first[cell], second[cell]) - noise - margin
        return minOf(abs(first[cell] - second[cell]), difference + excess).coerceAtLeast(0.0)
    }

    override fun value(moment: Moment): Double {
        val sound = moment.stride.act.sound
        return if (sound == Acoustics.SILENT) 0.0 else moment.worst { imbalance(it, sound) }
    }

    override fun limit(moment: Moment): Double = difference

    override fun gap(cell: Int, sound: Double, horizon: Int): Double = abs(imbalance(cell, sound) - difference)
}

/** A hole that must be drilled in one go, anywhere along a floor. */
class Drilling(val cells: Set<Int>, val seconds: Int, val slot: Int, val doneFlag: Int) : Special {
    private lateinit var allowed: BooleanArray

    override fun install(building: Building, horizon: Int) {
        allowed = BooleanArray(building.cellCount) { it in cells }
    }

    override fun advance(moment: Moment) {
        val state = moment.state
        if (state.has(doneFlag)) return
        val drilling = moment.stride.act == Act.DRILL && allowed[moment.from]
        state.analog[slot] = if (drilling) state.analog[slot] + 1.0 else 0.0
        if (state.analog[slot] >= seconds) state.set(doneFlag)
    }
}

/** A satellite in a circular polar orbit that passes overhead at minute [overhead] and then once for each turn. */
class Orbit(val altitude: Double, val overhead: Double) {
    val period: Double = Periods.period(altitude)

    /** Minutes for which it stays above the horizon before and after the overhead pass. */
    val halfPass: Double = Periods.halfPass(altitude)

    /** Minutes to or from the nearest overhead pass. */
    fun fromOverhead(minute: Double): Double {
        val phase = (minute - overhead).mod(period)
        return minOf(phase, period - phase)
    }
}

/**
 * Checks the minute typed into the console [device]: from [before] minutes earlier to [after] minutes later the
 * satellite must stay on one side of the horizon.
 *
 * @property above true if it must be visible, false if it must not
 */
class PassCheck(
    id: String,
    cell: Int,
    val device: Int,
    val orbit: Orbit,
    val above: Boolean,
    val before: Int = 2,
    val after: Int = 10,
) : Sensor(id, cell) {
    /** Minutes from the nearest pass for a satellite that must be up, from the farthest point for the other. */
    override fun value(moment: Moment): Double =
        if (moment.stride.device == device) worst(moment.stride.setting) else 0.0

    /** Beyond [LAST_MINUTE] the pad is closed, so nothing is good enough. */
    fun worst(minute: Int): Double = if (minute > LAST_MINUTE) orbit.period else (-before * STEPS..after * STEPS).maxOf {
        val away = orbit.fromOverhead(minute + it / STEPS.toDouble())
        if (above) away else orbit.period / 2 - away
    }

    override fun limit(moment: Moment): Double = limit

    override val isOnRoute: Boolean get() = false

    val limit: Double get() = if (above) orbit.halfPass else orbit.period / 2 - orbit.halfPass

    companion object {
        /** Points checked in each minute. */
        private const val STEPS = 10

        const val LAST_MINUTE = 255
    }
}
