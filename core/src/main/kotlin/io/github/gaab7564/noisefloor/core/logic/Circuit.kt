package io.github.gaab7564.noisefloor.core.logic

import io.github.gaab7564.noisefloor.core.sim.RunState
import kotlin.math.exp

/**
 * One element of the alarm logic. Nodes refer to earlier nodes by their position in the circuit, so one
 * pass in order is enough to evaluate everything.
 */
sealed class Node {
    abstract val inputs: IntArray

    abstract fun evaluate(values: BooleanArray, state: RunState): Boolean
}

/** Output of a sensor. The engine writes its value before the circuit is evaluated. */
class SensorInput(val sensor: Int) : Node() {
    override val inputs = IntArray(0)

    override fun evaluate(values: BooleanArray, state: RunState): Boolean = error("written by the engine")
}

enum class GateKind { AND, OR, XOR, NOT }

class Gate(val kind: GateKind, override vararg val inputs: Int) : Node() {
    override fun evaluate(values: BooleanArray, state: RunState): Boolean {
        val high = inputs.countHigh(values)
        return when (kind) {
            GateKind.AND -> high == inputs.size
            GateKind.OR -> high > 0
            GateKind.XOR -> high % 2 == 1
            GateKind.NOT -> high == 0
        }
    }
}

/** High when at least [needed] inputs are high. */
class Voter(val needed: Int, override vararg val inputs: Int) : Node() {
    override fun evaluate(values: BooleanArray, state: RunState): Boolean = inputs.countHigh(values) >= needed
}

/** Remembers in [flag] that its first input was high, until its second input, if any, resets it. */
class Latch(val flag: Int, override vararg val inputs: Int) : Node() {
    override fun evaluate(values: BooleanArray, state: RunState): Boolean {
        if (values[inputs[0]]) state.set(flag)
        if (inputs.size > 1 && values[inputs[1]]) state.clear(flag)
        return state.has(flag)
    }
}

/** An RC low-pass followed by a comparator: high once the capacitor in [slot] is charged to [level] of full scale. */
class Filter(val slot: Int, input: Int, val timeConstant: Double, val level: Double) : Node() {
    override val inputs = intArrayOf(input)
    private val keep = exp(-1.0 / timeConstant)

    override fun evaluate(values: BooleanArray, state: RunState): Boolean {
        val target = if (values[inputs[0]]) 1.0 else 0.0
        state.analog[slot] = target + (state.analog[slot] - target) * keep
        return state.analog[slot] >= level
    }
}

/** The path from the sensors to the siren. The last node is the alarm. */
class Circuit(val nodes: List<Node>) {
    init {
        nodes.forEachIndexed { index, node -> require(node.inputs.all { it in 0 until index }) { "node $index" } }
    }

    /** Fills [values], one entry per node, and returns the alarm output. */
    fun evaluate(tripped: BooleanArray, values: BooleanArray, state: RunState): Boolean {
        for (index in nodes.indices) {
            val node = nodes[index]
            values[index] = if (node is SensorInput) tripped[node.sensor] else node.evaluate(values, state)
        }
        return values[nodes.size - 1]
    }

    companion object {
        /** Any sensor rings the alarm. */
        fun anyOf(sensorCount: Int): Circuit =
            Circuit(List(sensorCount) { SensorInput(it) } + Gate(GateKind.OR, *IntArray(sensorCount) { it }))
    }
}

private fun IntArray.countHigh(values: BooleanArray): Int {
    var high = 0
    for (input in this) if (values[input]) high++
    return high
}
