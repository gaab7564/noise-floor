package io.github.gaab7564.noisefloor.core.world

import kotlin.math.hypot
import kotlin.math.max

/** What a wall, a slab or a pane takes away from sound (decibels) and radio (a divisor). */
enum class Material(val soundLoss: Double, val radioDivisor: Double) {
    CONCRETE(20.0, 10.0),
    PARTITION(10.0, 2.0),
    GLASS(6.0, 1.0),
}

/**
 * A flat obstacle on a line of the grid, one cell side thick at most.
 * A vertical barrier stands on x = [line] between the rows [from] and [to]; a horizontal one lies on
 * y = [line] between the columns [from] and [to]. The end is exclusive, so barriers that share a corner
 * are never counted twice there.
 */
class Barrier(val vertical: Boolean, val line: Int, val from: Int, val to: Int, val material: Material) {

    /**
     * True if the segment between two cell centres crosses this barrier. Integer arithmetic on doubled
     * coordinates: centres are odd, grid lines are even, so a centre never lies on a barrier.
     */
    fun crosses(ax: Int, ay: Int, bx: Int, by: Int): Boolean =
        if (vertical) crosses(ax, ay, bx, by, line, from, to) else crosses(ay, ax, by, bx, line, from, to)

    private fun crosses(a: Int, aSide: Int, b: Int, bSide: Int, line: Int, from: Int, to: Int): Boolean {
        val start = 2 * a + 1
        val end = 2 * b + 1
        val wall = 2 * line
        if ((start - wall).toLong() * (end - wall) > 0) return false
        val run = end - start
        // Position along the barrier where the segment meets it, multiplied by the length of the run.
        val meet = (2 * aSide + 1) * run + 2 * (bSide - aSide) * (wall - start)
        val low = 2 * from * run
        val high = 2 * to * run
        return if (run > 0) meet in low until high else meet <= low && meet > high
    }
}

/** How a room looks on the recorded tape. It has no effect on the rules. */
enum class RoomStyle { STREET, ROOF, HALL, OFFICE, LAB, STORE, DATA_HALL, PLANT, HANGAR, GANTRY }

/** A rectangle of cells with its own air temperature. The right and bottom edges are exclusive. */
class Room(
    val id: String,
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
    val air: Double,
    val style: RoomStyle,
) {
    fun contains(x: Int, y: Int): Boolean = x in left until right && y in top until bottom
}

/** A floor the runner can stand on: the cells of row [y] from [left] to [right], both included. */
class Walkway(val y: Int, val left: Int, val right: Int)

/** A ladder joins the walkways of rows [top] and [bottom] at column [x]. */
class Ladder(val x: Int, val top: Int, val bottom: Int)

/**
 * A building seen from the side. Cells are one metre wide and are numbered row by row; everything
 * the rules need about them is computed once here.
 */
class Building(
    val width: Int,
    val height: Int,
    val rooms: List<Room>,
    val barriers: List<Barrier>,
    val walkways: List<Walkway>,
    val ladders: List<Ladder>,
) {
    val cellCount: Int = width * height

    private val standing = BooleanArray(cellCount)
    private val climbing = BooleanArray(cellCount)
    private val roomOf = IntArray(cellCount) { cell -> rooms.indexOfFirst { it.contains(xOf(cell), yOf(cell)) } }

    init {
        for (walkway in walkways) for (x in walkway.left..walkway.right) standing[cell(x, walkway.y)] = true
        for (ladder in ladders) for (y in ladder.top..ladder.bottom) climbing[cell(ladder.x, y)] = true
        for (cell in 0 until cellCount) check(!isReachable(cell) || roomOf[cell] >= 0) { "cell $cell has no room" }
    }

    fun cell(x: Int, y: Int): Int = y * width + x

    fun xOf(cell: Int): Int = cell % width

    fun yOf(cell: Int): Int = cell / width

    fun isReachable(cell: Int): Boolean = standing[cell] || climbing[cell]

    /** Index in [rooms] of the room around a cell, or -1. */
    fun roomIndex(cell: Int): Int = roomOf[cell]

    /** The next cell in a direction, or -1 if the runner cannot go there in one step. */
    fun neighbour(cell: Int, dx: Int, dy: Int): Int {
        val x = xOf(cell) + dx
        val y = yOf(cell) + dy
        if (x !in 0 until width || y !in 0 until height) return -1
        val next = cell(x, y)
        val open = if (dy == 0) standing[cell] && standing[next] else climbing[cell] && climbing[next]
        return if (open) next else -1
    }

    fun distance(a: Int, b: Int): Double =
        max(1.0, hypot((xOf(a) - xOf(b)).toDouble(), (yOf(a) - yOf(b)).toDouble()))

    /** Calls [visit] for every barrier between two cells. */
    inline fun forEachCrossing(a: Int, b: Int, visit: (Barrier) -> Unit) {
        for (barrier in barriers) if (barrier.crosses(xOf(a), yOf(a), xOf(b), yOf(b))) visit(barrier)
    }

    fun soundLoss(a: Int, b: Int): Double {
        var loss = 0.0
        forEachCrossing(a, b) { loss += it.material.soundLoss }
        return loss
    }

    fun radioDivisor(a: Int, b: Int): Double {
        var divisor = 1.0
        forEachCrossing(a, b) { divisor *= it.material.radioDivisor }
        return divisor
    }

    /**
     * Shortest route between two cells, without the first one and with the last one; null if there is none.
     * Ties are broken by the fixed order of the directions, so the same tap always gives the same route.
     */
    fun route(from: Int, to: Int): IntArray? {
        if (from == to) return IntArray(0)
        val previous = IntArray(cellCount) { -1 }
        val queue = IntArray(cellCount)
        var head = 0
        var tail = 0
        queue[tail++] = from
        previous[from] = from
        while (head < tail && previous[to] < 0) {
            val cell = queue[head++]
            for (direction in Direction.entries) {
                val next = neighbour(cell, direction.dx, direction.dy)
                if (next >= 0 && previous[next] < 0) {
                    previous[next] = cell
                    queue[tail++] = next
                }
            }
        }
        if (previous[to] < 0) return null
        val reversed = generateSequence(to) { previous[it] }.takeWhile { it != from }.toList()
        return reversed.asReversed().toIntArray()
    }

    /** The reachable cell nearest to a point of the map, in metres from its top left corner. */
    fun nearestReachable(x: Double, y: Double): Int {
        var best = -1
        var bestDistance = Double.MAX_VALUE
        for (cell in 0 until cellCount) {
            if (!isReachable(cell)) continue
            val distance = hypot(xOf(cell) + 0.5 - x, yOf(cell) + 0.5 - y)
            if (distance < bestDistance) {
                best = cell
                bestDistance = distance
            }
        }
        return best
    }
}

enum class Direction(val dx: Int, val dy: Int) { LEFT(-1, 0), RIGHT(1, 0), UP(0, -1), DOWN(0, 1) }
