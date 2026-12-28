package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.ui.Touch
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/** Vertical scrolling by dragging. */
class Scroll {
    var offset = 0
        private set
    private var limit = 0
    private var window = 0
    private var grabbedAt = 0
    private var grabbedOffset = 0

    fun resize(content: Int, window: Int) {
        this.window = window
        limit = (content - window).coerceAtLeast(0)
        offset = offset.coerceAtMost(limit)
    }

    fun toStart() {
        offset = 0
    }

    fun toEnd() {
        offset = limit
    }

    /** Moves as little as possible to show what is between two heights. */
    fun show(top: Int, bottom: Int) {
        offset = offset.coerceIn(bottom - window, maxOf(top, bottom - window)).coerceIn(0, limit)
    }

    fun touch(kind: Touch, y: Int) {
        if (kind == Touch.DOWN) {
            grabbedAt = y
            grabbedOffset = offset
        } else {
            offset = (grabbedOffset + grabbedAt - y).coerceIn(0, limit)
        }
    }

    /** Shows how much is hidden; nothing is drawn when everything fits. */
    fun drawBar(raster: Raster, x: Int, y: Int, height: Int) {
        if (limit == 0) return
        val size = height * window / (window + limit)
        raster.vertical(x + 1, y, height, Palette.INDIGO)
        raster.fillRect(x, y + (height - size) * offset / limit, 3, size, Palette.SODIUM)
    }
}
