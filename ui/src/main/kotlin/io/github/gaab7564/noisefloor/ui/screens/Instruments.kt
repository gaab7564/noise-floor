package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.physics.Daylight
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.math.roundToInt

/** The numbers over the last recording. They are written into one buffer, so nothing is created while they run. */
class Instruments(app: App, private val launch: Double, private val isLeaving: Boolean) {
    private val names = listOf("altitude", "speed", "light", "sunrise", "shell", "battery").map { app.texts["finale.$it"] }
    private val separator = app.texts.language.decimalSeparator
    private val column = names.maxOf { Font.SMALL.width(it) } + 10
    private val value = StringBuilder()

    /**
     * @param part 0 on the ground, 1 during the flight, 2 after it
     * @param elapsed seconds since the part began
     */
    fun draw(raster: Raster, x: Int, y: Int, part: Int, elapsed: Float, flightSeconds: Float) {
        val progress = if (part == 0) 0f else if (part == 1) (elapsed / flightSeconds).coerceAtMost(1f) else 1f
        // A film of a few seconds shows the nine minutes of the climb.
        val minute = launch + progress * CLIMB_MINUTES + if (part == 2) elapsed * 0.4 else 0.0
        raster.shadeRect(x - 6, y - 5, column + 92, names.size * ROW + 9, Palette.INK, 170)
        number(raster, 0, x, y, progress * progress * TOP_ALTITUDE, 1, " km")
        number(raster, 1, x, y, progress * TOP_SPEED + if (part == 2) elapsed * 0.02f else 0f, 2, " km/s")
        number(raster, 2, x, y, Daylight.height(minute).toFloat(), 1, " m")
        number(raster, 3, x, y, (Daylight.sunrise - minute).coerceAtLeast(0.0).toFloat(), 1, " min")
        number(raster, 4, x, y, 0f, 1, " W")
        number(raster, 5, x, y, if (isLeaving) FULL_BATTERY - (minute - launch).toFloat() * DRAIN else FULL_BATTERY, 1, " %")
    }

    private fun number(raster: Raster, row: Int, x: Int, y: Int, amount: Float, decimals: Int, unit: String) {
        value.setLength(0)
        val scale = if (decimals == 2) 100 else 10
        val whole = (amount * scale).roundToInt()
        value.append(whole / scale).append(separator)
        if (decimals == 2 && whole % scale < 10) value.append('0')
        value.append(whole % scale).append(unit)
        Font.SMALL.draw(raster, names[row], x, y + row * ROW, Palette.MIST)
        Font.SMALL.drawRight(raster, value, x + column + 80, y + row * ROW, Palette.GLOW)
    }

    private companion object {
        const val ROW = 14
        const val CLIMB_MINUTES = 9f
        const val TOP_ALTITUDE = 400f
        const val TOP_SPEED = 11.9f
        const val FULL_BATTERY = 100f

        /** Per cent of the battery used in a minute. */
        const val DRAIN = 0.3f
    }
}
