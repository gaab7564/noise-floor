package io.github.gaab7564.noisefloor.core.physics

import kotlin.math.exp
import kotlin.math.ln

/** A body with one temperature that exchanges heat with the air around it. */
object Heat {
    /**
     * Temperature after [seconds] in air at [air], starting from [body] and receiving [watts].
     * The heat of the whole step is added at its end: exact enough for one second ticks.
     */
    fun step(body: Double, air: Double, watts: Double, capacity: Double, timeConstant: Double, seconds: Double = 1.0): Double =
        air + (body - air) * exp(-seconds / timeConstant) + watts * seconds / capacity

    /** How far above the air a body settles when it receives [watts] for a long time. */
    fun settlingRise(watts: Double, capacity: Double, timeConstant: Double): Double = watts * timeConstant / capacity

    /** Time a body left alone takes to go from [from] to [to]. */
    fun timeToReach(from: Double, to: Double, air: Double, timeConstant: Double): Double =
        timeConstant * ln((from - air) / (to - air))
}
