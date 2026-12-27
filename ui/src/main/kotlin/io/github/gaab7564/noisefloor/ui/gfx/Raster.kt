package io.github.gaab7564.noisefloor.ui.gfx

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * A small picture and the operations to draw on it. Everything the player sees goes through this class.
 *
 * Coordinates are relative to an origin that can be moved, and nothing is drawn outside the clip
 * rectangle. No method allocates memory, so all of them can be used while the game is running.
 */
class Raster(val width: Int, val height: Int) {
    val pixels = IntArray(width * height)

    private var originX = 0
    private var originY = 0
    private var clipLeft = 0
    private var clipTop = 0
    private var clipRight = width
    private var clipBottom = height

    /** Crossings of the polygon being filled with the current row. */
    private val crossings = IntArray(MAX_CROSSINGS)

    /** Moves the origin to a point given in pixels of the whole picture and clips to a rectangle there. */
    fun window(x: Int, y: Int, width: Int, height: Int) {
        originX = x
        originY = y
        clipLeft = max(0, x)
        clipTop = max(0, y)
        clipRight = min(this.width, x + width)
        clipBottom = min(this.height, y + height)
    }

    /**
     * Called for each text with its place in the whole picture and whether it sticks out of the window at
     * the sides. Only the tests listen, to find texts that do not fit.
     */
    var onText: ((text: CharSequence, x: Int, y: Int, w: Int, h: Int, isCut: Boolean) -> Unit)? = null

    internal fun announce(text: CharSequence, x: Int, y: Int, w: Int, h: Int) {
        val listener = onText ?: return
        val left = x + originX
        val top = y + originY
        // Text that scrolls may be cut by its window, but never by the edge of the picture.
        val isOutside = top < 0 && clipTop == 0 || top + h > height && clipBottom == height
        listener(text, left, top, w, h, left < clipLeft || left + w > clipRight || isOutside)
    }

    fun fullWindow() = window(0, 0, width, height)

    /** Moves the origin without touching the clip rectangle. */
    fun shift(dx: Int, dy: Int) {
        originX += dx
        originY += dy
    }

    fun set(x: Int, y: Int, color: Int) {
        val px = x + originX
        val py = y + originY
        if (px in clipLeft until clipRight && py in clipTop until clipBottom) pixels[py * width + px] = color
    }

    fun get(x: Int, y: Int): Int {
        val px = x + originX
        val py = y + originY
        return if (px in 0 until width && py in 0 until height) pixels[py * width + px] else Palette.INK
    }

    fun blend(x: Int, y: Int, color: Int, weight: Int) = set(x, y, Palette.mix(get(x, y), color, weight))

    fun fill(color: Int) = fillRect(clipLeft - originX, clipTop - originY, clipRight - clipLeft, clipBottom - clipTop, color)

    fun fillRect(x: Int, y: Int, w: Int, h: Int, color: Int) {
        val left = max(clipLeft, x + originX)
        val right = min(clipRight, x + originX + w)
        if (left >= right) return
        for (row in max(clipTop, y + originY) until min(clipBottom, y + originY + h)) {
            pixels.fill(color, row * width + left, row * width + right)
        }
    }

    /** Lets [weight] / 256 of [color] through. */
    fun shadeRect(x: Int, y: Int, w: Int, h: Int, color: Int, weight: Int) {
        val left = max(clipLeft, x + originX)
        val right = min(clipRight, x + originX + w)
        for (row in max(clipTop, y + originY) until min(clipBottom, y + originY + h)) {
            for (at in row * width + left until row * width + right) pixels[at] = Palette.mix(pixels[at], color, weight)
        }
    }

    /** Covers [level] sixteenths of the rectangle with an ordered pattern. */
    fun ditherRect(x: Int, y: Int, w: Int, h: Int, color: Int, level: Int) {
        val left = max(clipLeft, x + originX)
        val right = min(clipRight, x + originX + w)
        for (py in max(clipTop, y + originY) until min(clipBottom, y + originY + h)) {
            for (px in left until right) if (Dither.covers(px, py, level)) pixels[py * width + px] = color
        }
    }

    /** A soft cloud: an ellipse whose edge is thinner than its middle. */
    fun puff(cx: Int, cy: Int, radiusX: Int, radiusY: Int, color: Int, level: Int) {
        for (row in -radiusY..radiusY) for (column in -radiusX..radiusX) {
            val u = column / (radiusX + 0.5f)
            val v = row / (radiusY + 0.5f)
            val inside = 1f - u * u - v * v
            if (inside > 0f) ditherPixel(cx + column, cy + row, color, (level * min(1f, 0.35f + inside * 1.6f)).toInt())
        }
    }

    fun ditherPixel(x: Int, y: Int, color: Int, level: Int) {
        if (Dither.covers(x + originX, y + originY, level)) set(x, y, color)
    }

    fun horizontal(x: Int, y: Int, length: Int, color: Int) = fillRect(x, y, length, 1, color)

    fun vertical(x: Int, y: Int, length: Int, color: Int) = fillRect(x, y, 1, length, color)

    /** One dot every [gap] pixels. */
    fun dots(x: Int, y: Int, length: Int, isVertical: Boolean, gap: Int, color: Int) {
        for (dot in 0..(length - 1) / gap) if (isVertical) set(x, y + dot * gap, color) else set(x + dot * gap, y, color)
    }

    fun frame(x: Int, y: Int, w: Int, h: Int, color: Int) {
        horizontal(x, y, w, color)
        horizontal(x, y + h - 1, w, color)
        vertical(x, y, h, color)
        vertical(x + w - 1, y, h, color)
    }

    /** A straight line. With [dash] greater than zero, runs of that length alternate with equal gaps. */
    fun line(x0: Int, y0: Int, x1: Int, y1: Int, color: Int, dash: Int = 0) {
        val dx = abs(x1 - x0)
        val dy = -abs(y1 - y0)
        val stepX = if (x0 < x1) 1 else -1
        val stepY = if (y0 < y1) 1 else -1
        var error = dx + dy
        var x = x0
        var y = y0
        var count = 0
        while (true) {
            if (dash == 0 || count / dash % 2 == 0) set(x, y, color)
            if (x == x1 && y == y1) return
            val twice = 2 * error
            if (twice >= dy) {
                error += dy
                x += stepX
            }
            if (twice <= dx) {
                error += dx
                y += stepY
            }
            count++
        }
    }

    fun circle(cx: Int, cy: Int, radius: Int, color: Int, dash: Int = 0) {
        var x = radius
        var y = 0
        var error = 1 - radius
        while (x >= y) {
            if (dash == 0 || y / dash % 2 == 0) {
                set(cx + x, cy + y, color); set(cx - x, cy + y, color)
                set(cx + x, cy - y, color); set(cx - x, cy - y, color)
                set(cx + y, cy + x, color); set(cx - y, cy + x, color)
                set(cx + y, cy - x, color); set(cx - y, cy - x, color)
            }
            y++
            if (error < 0) error += 2 * y + 1 else {
                x--
                error += 2 * (y - x) + 1
            }
        }
    }

    fun disc(cx: Int, cy: Int, radius: Int, color: Int) {
        for (dy in -radius..radius) {
            var half = radius
            while (half * half + dy * dy > radius * radius + radius) half--
            horizontal(cx - half, cy + dy, 2 * half + 1, color)
        }
    }

    /**
     * Fills a polygon given as x, y pairs in [points], from the first [count] numbers. The coordinates are
     * multiplied by [scale] / 256 and moved to ([x], [y]); [mirror] flips them left to right.
     */
    fun polygon(points: IntArray, x: Int, y: Int, color: Int, scale: Int = 256, mirror: Boolean = false, count: Int = points.size) {
        val factor = if (mirror) -scale else scale
        var top = Int.MAX_VALUE
        var bottom = Int.MIN_VALUE
        // Loops with a step would create an object at every call, and this runs hundreds of times per frame.
        for (corner in 0 until count / 2) {
            val py = y + (points[2 * corner + 1] * scale shr 8)
            top = min(top, py)
            bottom = max(bottom, py)
        }
        for (row in max(top, clipTop - originY)..min(bottom, clipBottom - originY - 1)) {
            fillRow(row, crossings(points, count, x, y, factor, scale, row), color)
        }
    }

    private fun crossings(points: IntArray, count: Int, x: Int, y: Int, factor: Int, scale: Int, row: Int): Int {
        var found = 0
        var ax = x + (points[count - 2] * factor shr 8)
        var ay = y + (points[count - 1] * scale shr 8)
        for (corner in 0 until count / 2) {
            val bx = x + (points[2 * corner] * factor shr 8)
            val by = y + (points[2 * corner + 1] * scale shr 8)
            if (ay <= row && by > row || by <= row && ay > row) {
                crossings[found++] = ax + ((row - ay) * (bx - ax) * 2 + (by - ay)).floorDiv(2 * (by - ay))
            }
            ax = bx
            ay = by
        }
        return found
    }

    private fun fillRow(row: Int, count: Int, color: Int) {
        for (i in 1 until count) {
            val value = crossings[i]
            var slot = i - 1
            while (slot >= 0 && crossings[slot] > value) {
                crossings[slot + 1] = crossings[slot]
                slot--
            }
            crossings[slot + 1] = value
        }
        for (pair in 0 until count / 2) {
            val from = crossings[2 * pair]
            horizontal(from, row, max(1, crossings[2 * pair + 1] - from), color)
        }
    }

    /** Copies a part of another picture. Pixels equal to [transparent] are skipped. */
    fun blit(source: Raster, sourceX: Int, sourceY: Int, w: Int, h: Int, x: Int, y: Int, transparent: Int = 0) {
        for (row in 0 until h) {
            val sy = sourceY + row
            val py = y + originY + row
            if (sy !in 0 until source.height || py !in clipTop until clipBottom) continue
            val from = max(max(0, -sourceX), clipLeft - x - originX)
            val to = min(min(w, source.width - sourceX), clipRight - x - originX)
            for (column in from until to) {
                val color = source.pixels[sy * source.width + sourceX + column]
                if (color != transparent) pixels[py * width + x + originX + column] = color
            }
        }
    }

    private companion object {
        const val MAX_CROSSINGS = 64
    }
}
