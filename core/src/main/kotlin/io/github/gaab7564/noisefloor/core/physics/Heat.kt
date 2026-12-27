package io.github.gaab7564.noisefloor.core.physics

import kotlin.math.exp
import kotlin.math.ln

/** A body with one temperature that exchanges heat with the air around it. */
object Heat {
    /**
     * Temperature one second later in air at [air], starting from [body] and receiving [watts]. The body
     * [keeps] a fraction e^(−1/τ) of its difference from the air. The heat of the whole second is added at its
     * end, which is exact enough.
     */
    fun step(body: Double, air: Double, watts: Double, capacity: Double, keeps: Double): Double =
        air + (body - air) * keeps + watts / capacity

    /** Difference from the air of a body left alone for [seconds]. */
    fun rise(initial: Double, seconds: Double, timeConstant: Double): Double = initial * exp(-seconds / timeConstant)

    /** How far above the air a body settles when it receives [watts] for a long time. */
    fun settlingRise(watts: Double, capacity: Double, timeConstant: Double): Double = watts * timeConstant / capacity

    /** Time a body left alone takes to go from [from] to [to]. */
    fun timeToReach(from: Double, to: Double, air: Double, timeConstant: Double): Double =
        timeConstant * ln((from - air) / (to - air))
}
