package io.github.gaab7564.noisefloor.core.sim

import io.github.gaab7564.noisefloor.core.physics.Acoustics

/** The outer shell of the runner's suit, the only part a thermal camera can see. */
object Suit {
    /** Heat capacity in joules per kelvin. */
    const val CAPACITY = 600.0

    /** Seconds the shell needs to lose 63 % of its difference from the air. */
    const val TIME_CONSTANT = 12.0
}

/**
 * Everything the runner can be told to do for one second. Measured during calibration.
 *
 * @property sound level at one metre, in decibels
 * @property heat watts released into the shell of the suit
 * @property draw watts taken from the battery
 */
enum class Act(val sound: Double, val heat: Int, val draw: Int) {
    WAIT(Acoustics.SILENT, 0, 0),
    CREEP(32.0, 60, 60),
    WALK(44.0, 300, 300),
    RUN(56.0, 1200, 1200),
    USE(38.0, 60, 60),
    DRILL(80.0, 60, 60),
    TRANSMIT(Acoustics.SILENT, 0, 0),
    ;

    val isPace: Boolean get() = this == CREEP || this == WALK || this == RUN
}

/** The transmitter in the suit. */
object Transmitter {
    /** Settings of its power, in milliwatts. */
    val POWERS = intArrayOf(125, 250, 500, 1000)
}

/**
 * One second of activity. The runner starts it in the cell where the previous one ended.
 *
 * @property via a cell touched on the way
 * @property to the cell where the second ends
 * @property device index of the device whose use is completed at the end of this second, or -1
 * @property setting power of the transmitter in milliwatts, or the number typed into the device
 */
data class Stride(val act: Act, val via: Int, val to: Int, val device: Int = -1, val setting: Int = 0) {
    /** Milliwatts sent out during this second. */
    val transmitted: Int get() = if (act == Act.TRANSMIT) setting else 0
}

/** Everything that changes during a run. Kept mutable and small because the solver steps millions of them. */
class RunState(analogCount: Int) {
    var tick = 0
    var cell = 0
    var suit = 0.0
    var joules = 0

    /** Bits set by devices, latches and events. See [Mission]. */
    var flags = 0

    /** Tick at which each flag was set, 0 if it never was. */
    val since = IntArray(MAX_FLAGS)

    /** Voltages, filter memories and transferred data, one slot for each component that needs it. */
    val analog = DoubleArray(analogCount)

    fun copyFrom(other: RunState) {
        tick = other.tick
        cell = other.cell
        suit = other.suit
        joules = other.joules
        flags = other.flags
        other.since.copyInto(since)
        other.analog.copyInto(analog)
    }

    fun has(flag: Int): Boolean = flags and (1 shl flag) != 0

    fun set(flag: Int) {
        if (has(flag)) return
        flags = flags or (1 shl flag)
        since[flag] = tick
    }

    fun clear(flag: Int) {
        flags = flags and (1 shl flag).inv()
        since[flag] = 0
    }

    companion object {
        const val MAX_FLAGS = 12
    }
}
