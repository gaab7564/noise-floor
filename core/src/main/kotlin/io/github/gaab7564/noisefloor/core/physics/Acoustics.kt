package io.github.gaab7564.noisefloor.core.physics

import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow

/** Sound levels in decibels, for point sources in a free field. */
object Acoustics {
    /** Level of a source that emits nothing. */
    const val SILENT = Double.NEGATIVE_INFINITY

    /** Closer than this the point source model stops making sense, so distances are clamped. */
    const val MIN_DISTANCE = 1.0

    fun spreadingLoss(distance: Double): Double = 20.0 * log10(max(distance, MIN_DISTANCE))

    /** Level heard at [distance] metres from a source of [levelAtOneMetre], after [barrierLoss] dB of walls. */
    fun levelAt(levelAtOneMetre: Double, distance: Double, barrierLoss: Double = 0.0): Double =
        levelAtOneMetre - spreadingLoss(distance) - barrierLoss

    /** Distance at which a source fades to [level]. */
    fun distanceFor(levelAtOneMetre: Double, level: Double, barrierLoss: Double = 0.0): Double =
        10.0.pow((levelAtOneMetre - barrierLoss - level) / 20.0)

    /** Hours a day that a person can spend in a noise without harm: every 3 dB more halve them. */
    fun dailyExposure(level: Double): Double = 8.0 * 2.0.pow((85.0 - level) / 3.0)

    /** Uncorrelated sources add their powers, not their decibels. */
    fun sum(a: Double, b: Double): Double = when {
        a == SILENT -> b
        b == SILENT -> a
        else -> 10.0 * log10(10.0.pow(a / 10.0) + 10.0.pow(b / 10.0))
    }
}
