package io.github.gaab7564.noisefloor.core.physics

import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin

/** The morning of the third of January at 68 degrees north. Times are minutes after 07:30, solar time. */
object Daylight {
    private const val LATITUDE = 68.0 * PI / 180
    private const val DECLINATION = -22.79 * PI / 180

    /** Where the upper edge of the Sun seems to touch the horizon: refraction lifts it by half a degree. */
    private const val EDGE = -0.833 * PI / 180

    /** Minutes between 07:30 and noon. */
    private const val NOON = 270.0

    private const val METRES_PER_KILOMETRE = 1000.0

    /** The Earth turns by a degree every four minutes. */
    private const val RADIANS_PER_MINUTE = PI / 720

    /** The minute at which the Sun appears. */
    val sunrise: Double = NOON - acos(
        (sin(EDGE) - sin(LATITUDE) * sin(DECLINATION)) / (cos(LATITUDE) * cos(DECLINATION)),
    ) / RADIANS_PER_MINUTE

    /** Metres above the ground where direct sunlight begins. */
    fun height(minute: Double): Double {
        val hourAngle = (NOON - minute) * RADIANS_PER_MINUTE
        val altitude = PI / 2 - acos(sin(LATITUDE) * sin(DECLINATION) + cos(LATITUDE) * cos(DECLINATION) * cos(hourAngle))
        val below = EDGE - altitude
        return if (below <= 0) 0.0 else Periods.EARTH_RADIUS * METRES_PER_KILOMETRE * (1 / cos(below) - 1)
    }
}
