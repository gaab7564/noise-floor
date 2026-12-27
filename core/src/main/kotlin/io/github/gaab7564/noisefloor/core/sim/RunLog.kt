package io.github.gaab7564.noisefloor.core.sim


/** Closest approach of one sensor to its limit. The unit is that of the sensor. */
class Closest(val sensor: Int, val tick: Int, val margin: Double)

/**
 * Recording of a committed plan: what the execution screen plays back and what the report is written from.
 * All tables are indexed by tick - 1.
 *
 * @property alarmTick tick at which the alarm went off, or 0
 */
class RunLog(
    val mission: Mission,
    val strides: List<Stride>,
    val states: List<RunState>,
    val values: Array<DoubleArray>,
    val limits: Array<DoubleArray>,
    val tripped: Array<BooleanArray>,
    val nodes: Array<BooleanArray>,
    val alarmTick: Int,
) {
    val ticks: Int get() = values.size

    val succeeded: Boolean get() = alarmTick == 0 && mission.isDone(states.last())

    /** Sensors that were tripped when the alarm went off. */
    val culprits: List<Int>
        get() = if (alarmTick == 0) emptyList() else {
            mission.sensors.indices.filter { tripped[alarmTick - 1][it] && mission.circuit.reachesAlarm(it) }
        }

    fun margin(sensor: Int, tick: Int): Double = limits[tick - 1][sensor] - values[tick - 1][sensor]

    /** False if the sensor had nothing to measure in that second, or no power to do it. */
    fun hasReading(sensor: Int, tick: Int): Boolean {
        val value = values[tick - 1][sensor]
        return value.isFinite() && value != 0.0 && (!mission.sensors[sensor].onBus || mission.isPowered(states[tick]))
    }

    /** Smallest margin of a sensor over the run, or null if it never measured anything. */
    fun closest(sensor: Int): Closest? {
        var best: Closest? = null
        for (tick in 1..ticks) {
            if (!hasReading(sensor, tick)) continue
            val margin = margin(sensor, tick)
            if (best == null || margin < best.margin) best = Closest(sensor, tick, margin)
        }
        return best
    }

    companion object {
        /** Plays a list of strides until it ends or the alarm goes off. */
        fun record(mission: Mission, strides: List<Stride>): RunLog {
            val engine = Engine(mission)
            val state = engine.newState()
            val states = arrayListOf(engine.newState())
            val values = ArrayList<DoubleArray>()
            val limits = ArrayList<DoubleArray>()
            val tripped = ArrayList<BooleanArray>()
            val nodes = ArrayList<BooleanArray>()
            var alarmTick = 0
            for (stride in strides) {
                val alarm = engine.step(state, stride)
                states += engine.newState().also { it.copyFrom(state) }
                values += engine.values.copyOf()
                limits += engine.limits.copyOf()
                tripped += engine.tripped.copyOf()
                nodes += engine.nodes.copyOf()
                if (alarm) {
                    alarmTick = state.tick
                    break
                }
            }
            return RunLog(
                mission, strides, states, values.toTypedArray(), limits.toTypedArray(),
                tripped.toTypedArray(), nodes.toTypedArray(), alarmTick,
            )
        }
    }
}
