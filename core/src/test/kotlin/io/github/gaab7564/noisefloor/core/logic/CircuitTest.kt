package io.github.gaab7564.noisefloor.core.logic

import io.github.gaab7564.noisefloor.core.sim.RunState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CircuitTest {
    private fun evaluate(circuit: Circuit, vararg inputs: Boolean, state: RunState = RunState(1)): Boolean =
        circuit.evaluate(inputs, BooleanArray(circuit.nodes.size), state)

    private fun gate(kind: GateKind) = Circuit(listOf(SensorInput(0), SensorInput(1), Gate(kind, 0, 1)))

    @Test
    fun `truth tables`() {
        val expected = mapOf(
            GateKind.AND to listOf(false, false, false, true),
            GateKind.OR to listOf(false, true, true, true),
            GateKind.XOR to listOf(false, true, true, false),
        )
        for ((kind, outputs) in expected) for (row in 0..3) {
            assertEquals(outputs[row], evaluate(gate(kind), row and 1 != 0, row and 2 != 0), "$kind $row")
        }
        assertTrue(evaluate(Circuit(listOf(SensorInput(0), Gate(GateKind.NOT, 0))), false))
    }

    @Test
    fun `a voter needs a majority`() {
        val voter = Circuit(listOf(SensorInput(0), SensorInput(1), SensorInput(2), Voter(2, 0, 1, 2)))
        assertFalse(evaluate(voter, true, false, false))
        assertTrue(evaluate(voter, true, false, true))
    }

    @Test
    fun `a latch remembers until it is reset`() {
        val latch = Circuit(listOf(SensorInput(0), SensorInput(1), Latch(3, 0, 1)))
        val state = RunState(0)
        assertFalse(evaluate(latch, false, false, state = state))
        assertTrue(evaluate(latch, true, false, state = state))
        assertTrue(evaluate(latch, false, false, state = state))
        assertFalse(evaluate(latch, false, true, state = state))
        assertFalse(evaluate(latch, false, false, state = state))
    }

    @Test
    fun `the filter needs a continuous trip of almost five seconds`() {
        val filter = Circuit(listOf(SensorInput(0), Filter(0, 0, timeConstant = 5.0, level = 0.6)))
        val state = RunState(1)
        repeat(4) { assertFalse(evaluate(filter, true, state = state)) }
        assertTrue(evaluate(filter, true, state = state))
    }

    @Test
    fun `nodes can only look back`() {
        assertFailsWith<IllegalArgumentException> { Circuit(listOf(Gate(GateKind.NOT, 0))) }
    }
}
