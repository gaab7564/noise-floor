package io.github.gaab7564.noisefloor.core.world

/** Small language to describe a building. Coordinates are metres from the top left corner. */
class Blueprint(val width: Int, val height: Int) {
    private val rooms = ArrayList<Room>()
    private val barriers = ArrayList<Barrier>()
    private val walkways = ArrayList<Walkway>()
    private val ladders = ArrayList<Ladder>()

    fun cell(x: Int, y: Int): Int = y * width + x

    fun room(id: String, columns: IntRange, rows: IntRange, air: Double, style: RoomStyle) {
        rooms += Room(id, columns.first, rows.first, columns.last + 1, rows.last + 1, air, style)
    }

    /** A wall on the left side of column [x]. Where it meets a walkway there is a door, which closes by itself. */
    fun wall(x: Int, rows: IntRange, material: Material) {
        barriers += Barrier(vertical = true, line = x, from = rows.first, to = rows.last + 1, material = material)
    }

    /** A slab on top of row [y]. Where it meets a ladder there is a hatch. */
    fun slab(y: Int, columns: IntRange, material: Material) {
        barriers += Barrier(vertical = false, line = y, from = columns.first, to = columns.last + 1, material = material)
    }

    fun floor(y: Int, columns: IntRange) {
        walkways += Walkway(y, columns.first, columns.last)
    }

    fun ladder(x: Int, rows: IntRange) {
        ladders += Ladder(x, rows.first, rows.last)
    }

    fun build(): Building = Building(width, height, rooms, barriers, walkways, ladders)
}

fun building(width: Int, height: Int, describe: Blueprint.() -> Unit): Building =
    Blueprint(width, height).apply(describe).build()
