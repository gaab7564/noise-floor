package io.github.gaab7564.noisefloor.ui.scene

import io.github.gaab7564.noisefloor.core.story.Speaker
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/** What is moving in a drawing: who talks, and how much time has passed. */
class Beat {
    private var speaker = Speaker.TOVE
    var isTalking = false
        private set

    /** Number of the current drawing: the figures move twelve times a second, not sixty. */
    var drawing = 0
        private set

    /** Seconds, in steps of one drawing. */
    var time = 0f
        private set

    fun update(clock: Float, who: Speaker, talks: Boolean) {
        speaker = who
        isTalking = talks
        drawing = (clock * Sky.DRAWINGS_PER_SECOND).toInt()
        time = drawing / Sky.DRAWINGS_PER_SECOND
    }

    fun talks(who: Speaker): Boolean = isTalking && speaker == who
}

/** A cone of light made of two dithered layers, brighter near the lamp. */
internal fun lampLight(raster: Raster, x: Int, y: Int, spread: Int, floor: Int) {
    for (row in y until floor) {
        val half = 14 + (row - y) * spread / (floor - y)
        raster.ditherRect(x - half, row, half * 2, 1, Palette.EMBER, 5)
        raster.ditherRect(x - half * 2 / 3, row, half * 4 / 3, 1, Palette.SODIUM, 3)
    }
}

/** A shape with a lit edge: the light is the same shape shifted by a pixel or two. */
internal fun lit(raster: Raster, shape: IntArray, x: Int, y: Int, color: Int, light: Int, dx: Int = -1, dy: Int = -1) {
    raster.polygon(shape, x + dx, y + dy, light)
    raster.polygon(shape, x, y, color)
}
