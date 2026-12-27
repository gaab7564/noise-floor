package io.github.gaab7564.noisefloor.ui

import kotlin.math.ceil

/**
 * How the small picture is placed on the real screen: enlarged by a whole factor chosen so that it is
 * between 240 and 300 pixels high.
 *
 * @property safeLeft columns on the left that a camera hole may cover
 * @property safeRight same on the right
 */
class Viewport(
    val factor: Int,
    val width: Int,
    val height: Int,
    val offsetX: Int,
    val offsetY: Int,
    val safeLeft: Int,
    val safeRight: Int,
) {
    val safeWidth: Int get() = width - safeLeft - safeRight

    /** The recording is in 4:3, unless what is left beside it would be too narrow for a column of controls. */
    val tapeWidth: Int get() = minOf(height * 4 / 3, width - safeRight - SIDE)

    fun toPictureX(x: Float): Int = ((x - offsetX) / factor).toInt()

    fun toPictureY(y: Float): Int = ((y - offsetY) / factor).toInt()

    companion object {
        private const val TARGET_HEIGHT = 270f
        private const val MIN_HEIGHT = 240

        /** Narrowest column that holds a date and three buttons. */
        private const val SIDE = 106

        fun of(screenWidth: Int, screenHeight: Int, cutoutLeft: Int = 0, cutoutRight: Int = 0): Viewport {
            val largest = (screenHeight / MIN_HEIGHT).coerceAtLeast(1)
            val factor = (1..largest).minBy { kotlin.math.abs(screenHeight / it.toFloat() - TARGET_HEIGHT) }
            val width = screenWidth / factor
            val height = screenHeight / factor
            return Viewport(
                factor, width, height,
                offsetX = (screenWidth - width * factor) / 2,
                offsetY = (screenHeight - height * factor) / 2,
                safeLeft = ceil(cutoutLeft / factor.toFloat()).toInt(),
                safeRight = ceil(cutoutRight / factor.toFloat()).toInt(),
            )
        }
    }
}
