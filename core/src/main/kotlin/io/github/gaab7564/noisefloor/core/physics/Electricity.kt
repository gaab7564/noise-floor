package io.github.gaab7564.noisefloor.core.physics

import kotlin.math.exp
import kotlin.math.ln

object Electricity {
    fun current(watts: Double, volts: Double): Double = watts / volts

    fun parallel(a: Double, b: Double): Double = 1.0 / (1.0 / a + 1.0 / b)

    /** Voltage of a capacitor that has been discharging for [seconds]. */
    fun discharge(volts: Double, seconds: Double, timeConstant: Double): Double = volts * exp(-seconds / timeConstant)

    /** Time a capacitor takes to fall from [from] to [to] volts. */
    fun holdUp(from: Double, to: Double, timeConstant: Double): Double = timeConstant * ln(from / to)

    /** Time an empty capacitor takes to reach a [fraction] of full scale. */
    fun chargeTime(fraction: Double, timeConstant: Double): Double = -timeConstant * ln(1.0 - fraction)

    /** Time constant of a discharge seen at [before] volts and again at [after] volts, [seconds] later. */
    fun timeConstant(before: Double, after: Double, seconds: Double): Double = seconds / ln(before / after)
}
