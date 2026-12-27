package io.github.gaab7564.noisefloor.ui.scene

import kotlin.math.floor

/** Repeatable pseudo-random numbers for drawings, from 0 to 1. */
internal object Noise {
    fun at(x: Int, salt: Int = 0): Float {
        var hash = x * 374_761_393 + salt * 668_265_263
        hash = (hash xor (hash ushr 13)) * 1_274_126_177
        return ((hash xor (hash ushr 16)) and 0xFFFF) / 65_536f
    }

    fun at(x: Int, y: Int, salt: Int): Float = at(x + y * 7919, salt)

    /** Smooth curve through [at]. */
    fun smooth(x: Float, salt: Int = 0): Float {
        val cell = floor(x).toInt()
        val t = x - cell
        val ease = t * t * (3f - 2f * t)
        return at(cell, salt) + (at(cell + 1, salt) - at(cell, salt)) * ease
    }

    /** Two octaves of [smooth]. */
    fun rough(x: Float, salt: Int = 0): Float = smooth(x, salt) * 0.68f + smooth(x * 2.7f, salt + 1) * 0.32f
}
