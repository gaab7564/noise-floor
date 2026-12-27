package io.github.gaab7564.noisefloor.core.solver

import io.github.gaab7564.noisefloor.core.missions.Missions
import io.github.gaab7564.noisefloor.core.sim.RunLog
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SolverTest {
    @Test
    fun `the plans found by the solver work in the game`() {
        val mission = Missions.load(1, 0)
        val solution = Solver(mission).solve()
        for (route in listOf(solution.fastest!!, solution.cheapest!!)) {
            val log = RunLog.record(mission, route.strides)
            assertTrue(log.succeeded)
            assertEquals(route.seconds, log.ticks)
            assertEquals(route.joules, log.states.last().joules)
        }
    }

    @Test
    fun `an exhausted search says so`() {
        val solution = Solver(Missions.load(1, 0), maxStates = 100).solve()
        assertFalse(solution.complete)
        assertNull(solution.fastest)
    }

    @Test
    fun `the index behaves like a map`() {
        val random = Random(1)
        val index = LongIndex(16)
        repeat(2) {
            val expected = HashMap<Long, Int>()
            repeat(5000) { value ->
                val key = random.nextLong(20_000) shl 20
                assertEquals(expected[key] ?: LongIndex.EMPTY, index[key])
                if (key !in expected) {
                    expected[key] = value
                    index.add(key, value)
                }
            }
            index.clear()
            assertEquals(LongIndex.EMPTY, index[expected.keys.first()])
        }
    }
}
