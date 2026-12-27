package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.logic.Filter
import io.github.gaab7564.noisefloor.core.missions.MicrophonePair
import io.github.gaab7564.noisefloor.core.missions.PassCheck
import io.github.gaab7564.noisefloor.core.sim.Microphone
import io.github.gaab7564.noisefloor.core.sim.RadioMonitor
import io.github.gaab7564.noisefloor.core.sim.RunLog
import io.github.gaab7564.noisefloor.core.sim.Sensor
import io.github.gaab7564.noisefloor.core.sim.ThermalCamera
import kotlin.math.abs
import kotlin.math.floor

/**
 * How the readings of a kind of sensor are shown.
 *
 * @property span how far below the threshold the trace starts to be visible
 * @property near margin below which the recorder slows down
 * @property floor distance between the threshold and the noise floor, or 0 if there is none to show
 */
class Meter private constructor(val unit: String, val decimals: Int, val span: Double, val near: Double, val floor: Double = 0.0) {
    /** 0 when the reading is far from the threshold, 1 when it reaches it. */
    fun closeness(margin: Double): Float = (1.0 - margin / (4 * near)).coerceIn(0.0, 1.0).toFloat()

    companion object {
        /** The charge of the filter in front of the siren. */
        fun of(filter: Filter) = Meter("%", 0, span = 100 * filter.level, near = 8.0)

        fun of(sensor: Sensor): Meter = when (sensor) {
            is Microphone -> Meter("dB", 1, span = 21.0, near = 2.0, floor = sensor.margin)
            is MicrophonePair -> Meter("dB", 2, span = sensor.difference, near = sensor.difference / 5)
            is ThermalCamera -> Meter("K", 1, span = sensor.contrast, near = sensor.contrast / 5)
            is RadioMonitor -> Meter("mW/m²", 2, span = sensor.sensitivity, near = sensor.sensitivity / 5)
            is PassCheck -> Meter("min", 1, span = 6.0, near = 0.5)
            else -> error("no meter for ${sensor.id}")
        }
    }
}

/**
 * One trace of the recorder: a sensor, or the filter between the sensors and the siren.
 *
 * @property margins distance from the threshold in each second, never more than the meter can show
 */
class Channel(val id: String, val meter: Meter, private val margins: DoubleArray) {
    private val hidden = meter.span * HIDDEN

    /**
     * The engine gives one value for each second; here it is reached in the middle of the second and the
     * values in between are joined by a smooth curve.
     */
    fun margin(time: Float): Double {
        val position = time - 0.5f
        val before = floor(position).toInt()
        val part = (position - before).toDouble()
        val eased = part * part * (3 - 2 * part)
        return at(before) * (1 - eased) + at(before + 1) * eased
    }

    /** Margin in a second, counted from zero. */
    fun at(index: Int): Double = if (index in margins.indices) margins[index] else hidden

    fun closeness(time: Float): Float = meter.closeness(margin(time))

    companion object {
        /** Where a trace with nothing to show stays, in spans below the threshold. */
        private const val HIDDEN = 1.4

        fun of(log: RunLog, index: Int): Channel {
            val sensor = log.mission.sensors[index]
            val meter = Meter.of(sensor)
            val hidden = meter.span * HIDDEN
            return Channel(sensor.id, meter, DoubleArray(log.ticks) { second ->
                if (log.hasReading(index, second + 1)) log.margin(index, second + 1).coerceAtMost(hidden) else hidden
            })
        }

        fun of(log: RunLog, filter: Filter): Channel =
            Channel("RC", Meter.of(filter), DoubleArray(log.ticks) { 100 * (filter.level - log.states[it + 1].analog[filter.slot]) })
    }
}

/** Reads a recording at any instant. */
class Playback(val log: RunLog) {
    /** Sensors that measure a single instant are left out, unless they are the ones that rang. */
    private val shown = log.mission.sensors.indices.filter { log.mission.sensors[it].isOnRoute || it in log.culprits }

    val channels: List<Channel> = shown.map { Channel.of(log, it) } +
        log.mission.circuit.nodes.filterIsInstance<Filter>().map { Channel.of(log, it) }

    /** Channel of a sensor, or null if it has none. */
    fun channelOf(sensor: Int): Channel? = shown.indexOf(sensor).let { if (it < 0) null else channels[it] }

    /** How close a sensor is to its threshold, from 0 to 1. */
    fun closeness(sensor: Int, time: Float): Float = channelOf(sensor)?.closeness(time) ?: 0f

    /** Channel of the sensor that rang the alarm. */
    private val culprit = log.culprits.firstOrNull()?.let { shown.indexOf(it) } ?: 0

    /** Where the recording stops: at the alarm, or when the runner is out. */
    val end: Float = if (log.alarmTick > 0) log.alarmTick - 0.5f else log.ticks.toFloat()

    /** The channel whose reading is the closest to its threshold. */
    fun nearest(time: Float): Int {
        var best = 0
        for (index in channels.indices) if (channels[index].closeness(time) > channels[best].closeness(time)) best = index
        return best
    }

    /** The instants worth watching in slow motion: the closest approach and at most two others, or the alarm. */
    val moments: List<Moment> = if (log.alarmTick > 0) listOf(Moment(end, culprit)) else findMoments()

    /** First moment after [from] and not after [to]. */
    fun momentBetween(from: Float, to: Float): Moment? {
        for (index in moments.indices) if (moments[index].time > from && moments[index].time <= to) return moments[index]
        return null
    }

    class Moment(val time: Float, val channel: Int)

    private fun findMoments(): List<Moment> {
        val approaches = channels.indices.flatMap { index ->
            (0 until log.ticks).filter { isValley(channels[index], it) }.map { index to it }
        }.sortedBy { (index, second) -> abs(channels[index].at(second)) / channels[index].meter.near }
        val chosen = ArrayList<Moment>()
        for ((index, second) in approaches) {
            val isGraze = abs(channels[index].at(second)) < channels[index].meter.near / 2
            if (chosen.size == MAX_MOMENTS || chosen.isNotEmpty() && !isGraze) break
            if (chosen.none { abs(it.time - second) < SPACING }) chosen += Moment(second + 0.5f, index)
        }
        return chosen.sortedBy { it.time }
    }

    private fun isValley(channel: Channel, second: Int): Boolean {
        val here = channel.at(second)
        return here < 3 * channel.meter.near && here < channel.at(second - 1) && here <= channel.at(second + 1)
    }

    private companion object {
        const val MAX_MOMENTS = 3

        /** Seconds between two moments, so that slow motion remains an exception. */
        const val SPACING = 6
    }
}
