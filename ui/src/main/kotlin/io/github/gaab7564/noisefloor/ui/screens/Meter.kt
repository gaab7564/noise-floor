package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.sim.Microphone
import io.github.gaab7564.noisefloor.core.sim.RunLog
import io.github.gaab7564.noisefloor.core.sim.Sensor

/**
 * How the readings of a kind of sensor are shown.
 *
 * @property span how far below the threshold the trace starts to be visible
 * @property near margin below which the recorder slows down
 * @property floor distance between the threshold and the noise floor, or 0 if there is none to show
 */
class Meter private constructor(val unit: String, val span: Double, val near: Double, val floor: Double) {
    /** 0 when the reading is far from the threshold, 1 when it reaches it. */
    fun closeness(margin: Double): Float = (1.0 - margin / (4 * near)).coerceIn(0.0, 1.0).toFloat()

    companion object {
        fun of(sensor: Sensor): Meter = when (sensor) {
            is Microphone -> Meter("dB", span = 21.0, near = 2.0, floor = sensor.margin)
            else -> error("no meter for ${sensor.id}")
        }
    }
}

/**
 * Reads a recording at any instant. The engine gives one value for each second; here it is reached in the
 * middle of the second and the values in between are joined by a smooth curve.
 */
class Playback(val log: RunLog) {
    val meters: List<Meter> = log.mission.sensors.map { Meter.of(it) }

    /** Where the recording stops: at the alarm, or when the runner is out. */
    val end: Float = if (log.alarmTick > 0) log.alarmTick - 0.5f else log.ticks.toFloat()

    /** Distance from the threshold, never more than the meter can show. */
    fun margin(sensor: Int, time: Float): Double {
        val position = time - 0.5f
        val before = kotlin.math.floor(position).toInt()
        val part = (position - before).toDouble()
        val eased = part * part * (3 - 2 * part)
        return marginAt(sensor, before) * (1 - eased) + marginAt(sensor, before + 1) * eased
    }

    private fun marginAt(sensor: Int, index: Int): Double {
        val hidden = meters[sensor].span * 1.4
        return if (index in 0 until log.ticks) log.margin(sensor, index + 1).coerceAtMost(hidden) else hidden
    }

    /** The sensor whose reading is the closest to its threshold. */
    fun nearest(time: Float): Int {
        var best = 0
        for (sensor in meters.indices) if (closeness(sensor, time) > closeness(best, time)) best = sensor
        return best
    }

    fun closeness(sensor: Int, time: Float): Float = meters[sensor].closeness(margin(sensor, time))

    /** The instants worth watching in slow motion: the closest approach and at most two others, or the alarm. */
    val moments: List<Moment> = if (log.alarmTick > 0) listOf(Moment(end, log.culprits.first())) else findMoments()

    /** First moment after [from] and not after [to]. */
    fun momentBetween(from: Float, to: Float): Moment? {
        for (index in moments.indices) if (moments[index].time > from && moments[index].time <= to) return moments[index]
        return null
    }

    class Moment(val time: Float, val sensor: Int)

    private fun findMoments(): List<Moment> {
        val approaches = meters.indices.flatMap { sensor ->
            (1..log.ticks).filter { isValley(sensor, it) }.map { sensor to it }
        }.sortedBy { (sensor, tick) -> log.margin(sensor, tick) / meters[sensor].near }
        val chosen = ArrayList<Moment>()
        for ((sensor, tick) in approaches) {
            val isGraze = log.margin(sensor, tick) < meters[sensor].near / 2
            if (chosen.size == MAX_MOMENTS || chosen.isNotEmpty() && !isGraze) break
            if (chosen.none { kotlin.math.abs(it.time - tick) < SPACING }) chosen += Moment(tick - 0.5f, sensor)
        }
        return chosen.sortedBy { it.time }
    }

    private fun isValley(sensor: Int, tick: Int): Boolean {
        val here = log.margin(sensor, tick)
        val before = if (tick > 1) log.margin(sensor, tick - 1) else Double.MAX_VALUE
        val after = if (tick < log.ticks) log.margin(sensor, tick + 1) else Double.MAX_VALUE
        return here < 3 * meters[sensor].near && here < before && here <= after
    }

    private companion object {
        const val MAX_MOMENTS = 3

        /** Seconds between two moments, so that slow motion remains an exception. */
        const val SPACING = 6
    }
}
