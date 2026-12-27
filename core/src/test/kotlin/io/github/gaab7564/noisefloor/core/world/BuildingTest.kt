package io.github.gaab7564.noisefloor.core.world

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BuildingTest {
    /** Two storeys joined by a ladder on the right, with a pane and a slab. */
    private val house = building(10, 6) {
        room("all", 0..9, 0..5, 20.0, RoomStyle.HALL)
        wall(4, 3..5, Material.GLASS)
        slab(3, 0..9, Material.CONCRETE)
        floor(5, 0..8)
        floor(2, 5..8)
        ladder(8, 2..5)
    }

    @Test
    fun `a wall counts only when it is in the way`() {
        assertEquals(6.0, house.soundLoss(house.cell(1, 5), house.cell(7, 5)))
        assertEquals(0.0, house.soundLoss(house.cell(5, 5), house.cell(7, 5)))
        assertEquals(20.0, house.soundLoss(house.cell(5, 5), house.cell(5, 1)))
        assertEquals(10.0, house.radioDivisor(house.cell(5, 5), house.cell(5, 1)))
    }

    @Test
    fun `losses are the same in both directions`() {
        for (a in 0 until house.cellCount) for (b in 0 until house.cellCount) {
            assertEquals(house.soundLoss(a, b), house.soundLoss(b, a), "$a $b")
        }
    }

    @Test
    fun `barriers that share a corner are not counted twice`() {
        val corner = building(4, 4) {
            room("all", 0..3, 0..3, 20.0, RoomStyle.HALL)
            wall(2, 0..1, Material.PARTITION)
            wall(2, 2..3, Material.PARTITION)
        }
        assertEquals(10.0, corner.soundLoss(corner.cell(0, 0), corner.cell(3, 3)))
        assertEquals(10.0, corner.soundLoss(corner.cell(1, 1), corner.cell(2, 2)))
    }

    @Test
    fun `routes use the ladder`() {
        val route = house.route(house.cell(6, 5), house.cell(6, 2))!!
        assertEquals(2 + 3 + 2, route.size)
        assertEquals(house.cell(6, 2), route.last())
        assertContentEquals(IntArray(0), house.route(5, 5))
        assertNull(house.route(house.cell(0, 5), house.cell(0, 0)))
    }

    @Test
    fun `a tap goes to the nearest reachable cell`() {
        assertEquals(house.cell(3, 5), house.nearestReachable(3.4, 4.6))
        assertEquals(house.cell(5, 2), house.nearestReachable(1.0, 0.5))
    }
}
