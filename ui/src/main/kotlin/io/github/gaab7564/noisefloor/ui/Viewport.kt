package io.github.gaab7564.noisefloor.ui

import kotlin.math.ceil

/** A camera hole or a notch, on the left or on the right side of the screen. */
class Hole(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    internal fun isOn(firstRow: Int, rows: Int): Boolean = top < firstRow + rows && firstRow < bottom
}

/**
 * How the small picture is placed on the real screen: enlarged by a whole factor chosen so that it is
 * between 240 and 300 pixels high.
 *
 * The picture covers the whole screen. What matters stays away from the [holes], given in pixels of the
 * picture, but only on the rows that they cover: a margin as high as the screen would waste a lot of it.
 */
class Viewport private constructor(
    val factor: Int,
    val width: Int,
    val height: Int,
    val offsetX: Int,
    val offsetY: Int,
    val holes: List<Hole>,
) {
    /** Columns to keep free, on the left and on the right, next to something as high as the screen. */
    val safeLeft: Int = leftFor(0, height)
    val safeRight: Int = width - rightFor(0, height)

    val safeWidth: Int get() = width - safeLeft - safeRight

    /** The recording is in 4:3, unless what is left beside it would be too narrow for a column of controls. */
    val tapeWidth: Int get() = minOf(height * 4 / 3, width - safeRight - SIDE)

    /** First column that nothing covers on all the [rows] from [top] on. Used while drawing, so it creates nothing. */
    fun leftFor(top: Int, rows: Int): Int {
        var left = 0
        for (index in holes.indices) if (holes[index].isOn(top, rows) && isOnLeft(holes[index])) left = maxOf(left, holes[index].right)
        return left
    }

    /** Same on the other side: the column after the last one that nothing covers. */
    fun rightFor(top: Int, rows: Int): Int {
        var right = width
        for (index in holes.indices) if (holes[index].isOn(top, rows) && !isOnLeft(holes[index])) right = minOf(right, holes[index].left)
        return right
    }

    private fun isOnLeft(hole: Hole) = hole.left + hole.right < width

    fun toPictureX(x: Float): Int = ((x - offsetX) / factor).toInt()

    fun toPictureY(y: Float): Int = ((y - offsetY) / factor).toInt()

    companion object {
        private const val TARGET_HEIGHT = 270f
        private const val MIN_HEIGHT = 240

        /** Narrowest column that holds a date and three buttons. */
        private const val SIDE = 106

        /** The [holes] are in pixels of the screen. */
        fun of(screenWidth: Int, screenHeight: Int, holes: List<Hole> = emptyList()): Viewport {
            val largest = (screenHeight / MIN_HEIGHT).coerceAtLeast(1)
            val factor = (1..largest).minBy { kotlin.math.abs(screenHeight / it.toFloat() - TARGET_HEIGHT) }
            val width = screenWidth / factor
            val height = screenHeight / factor
            return Viewport(
                factor, width, height,
                offsetX = (screenWidth - width * factor) / 2,
                offsetY = (screenHeight - height * factor) / 2,
                holes = holes.map { hole ->
                    Hole(hole.left / factor, hole.top / factor, ceil(hole.right / factor.toFloat()).toInt(), ceil(hole.bottom / factor.toFloat()).toInt())
                },
            )
        }
    }
}
