package io.github.gaab7564.noisefloor.core.sim

import io.github.gaab7564.noisefloor.core.world.Building

/**
 * What the sensors can observe during one tick. During a tick the runner touches up to three cells and
 * every sensor judges the least favourable one.
 */
class Moment(private val building: Building) {
    lateinit var stride: Stride
    lateinit var state: RunState
    var from = 0

    /** Air temperature of each room at this tick. */
    val air = DoubleArray(building.rooms.size) { building.rooms[it].air }

    fun airAt(cell: Int): Double = air[building.roomIndex(cell)]

    /** Largest value of [measure] over the touched cells. */
    inline fun worst(measure: (cell: Int) -> Double): Double {
        val stride = stride
        var result = measure(from)
        if (stride.to != from) result = maxOf(result, measure(stride.to))
        if (stride.via != from && stride.via != stride.to) result = maxOf(result, measure(stride.via))
        return result
    }
}
