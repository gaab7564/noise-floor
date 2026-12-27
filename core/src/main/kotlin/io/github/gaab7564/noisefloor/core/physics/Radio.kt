package io.github.gaab7564.noisefloor.core.physics

import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sqrt

/** Isotropic transmitters. Powers in milliwatts, flux densities in milliwatts per square metre. */
object Radio {
    fun fluxDensity(milliwatts: Double, distance: Double, barrierDivisor: Double = 1.0): Double {
        val r = max(distance, 1.0)
        return milliwatts / (4.0 * PI * r * r * barrierDivisor)
    }

    fun distanceFor(milliwatts: Double, fluxDensity: Double, barrierDivisor: Double = 1.0): Double =
        sqrt(milliwatts / (4.0 * PI * fluxDensity * barrierDivisor))
}
