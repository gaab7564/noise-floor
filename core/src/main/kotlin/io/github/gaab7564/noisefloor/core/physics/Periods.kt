package io.github.gaab7564.noisefloor.core.physics

import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.sqrt

/** Satellites in circular orbits. Altitudes in kilometres, times in minutes. */
object Periods {
    const val EARTH_RADIUS = 6371.0

    /** Cubic kilometres per second squared. */
    private const val EARTH_GM = 398_600.0

    /** Kepler's third law. */
    fun period(altitude: Double): Double {
        val radius = EARTH_RADIUS + altitude
        return 2 * PI * sqrt(radius * radius * radius / EARTH_GM) / 60.0
    }

    /** Angle at the centre of the Earth between a place and the point where a satellite sets for it, in radians. */
    fun horizon(altitude: Double): Double = acos(EARTH_RADIUS / (EARTH_RADIUS + altitude))

    /** Time between the overhead pass and the moment the satellite sets. */
    fun halfPass(altitude: Double): Double = period(altitude) * horizon(altitude) / (2 * PI)
}
