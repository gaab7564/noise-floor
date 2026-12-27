package io.github.gaab7564.noisefloor.core.solver

import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.Engine
import io.github.gaab7564.noisefloor.core.sim.Guard
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.RunState
import io.github.gaab7564.noisefloor.core.sim.Stride
import io.github.gaab7564.noisefloor.core.sim.Strides
import io.github.gaab7564.noisefloor.core.sim.ThermalCamera
import io.github.gaab7564.noisefloor.core.world.Direction

/** A plan found by the solver. */
class Route(val seconds: Int, val joules: Int, val strides: List<Stride>)

/**
 * Outcome of a search.
 *
 * @property fastest shortest plan and, among those, the one that uses least energy
 * @property cheapest plan that uses least energy within the time limit
 * @property complete false if the search ran out of states, in which case a missing plan proves nothing
 */
class Solution(val fastest: Route?, val cheapest: Route?, val complete: Boolean, val states: Int)

/**
 * Breadth first search in layers of one second. Two states that differ only in the energy used are merged
 * and the cheaper one is kept: a fuller battery is never a disadvantage.
 *
 * States are merged on a rounded suit temperature but carry the exact one, so rounding errors do not add up.
 *
 * @param stopAtFirst skip the search for the cheapest plan
 */
class Solver(
    private val mission: Mission,
    guard: Guard = Guard.NONE,
    extraHeat: Double = 0.0,
    private val stopAtFirst: Boolean = false,
    private val maxStates: Int = MAX_STATES,
) {
    private val engine = Engine(mission, guard, extraHeat)
    private val key = StateKey(mission)
    private val store = StateStore(mission, maxStates)
    private val moves = Array(mission.building.cellCount) { movesFrom(it) }

    /** States of the current layer and of the ones that a single move can reach. */
    private val layers = Array(LOOKAHEAD) { Layer() }

    private class Layer {
        var states = IntArray(1024)
        var size = 0
        val index = LongIndex()

        fun add(state: Int) {
            if (size == states.size) states = states.copyOf(size * 2)
            states[size++] = state
        }

        fun clear() {
            size = 0
            index.clear()
        }
    }

    /** A decision that takes one or more seconds and cannot be interrupted. */
    private class Move(val strides: List<Stride>, val needs: Int = 0, val sets: Int = -1)

    fun solve(): Solution {
        val current = engine.newState()
        val next = engine.newState()
        var fastest = -1
        var cheapest = -1

        layers[0].add(store.add(current, -1, 0))
        for (tick in 0..mission.timeLimit) {
            val layer = layers[tick % LOOKAHEAD]
            for (position in 0 until layer.size) {
                val from = layer.states[position]
                store.load(from, tick, current)
                if (mission.isDone(current)) {
                    if (fastest < 0 || store.tickOf(fastest) == tick && current.joules < store.joules(fastest)) fastest = from
                    if (cheapest < 0 || current.joules < store.joules(cheapest)) cheapest = from
                    continue
                }
                if (!expand(from, current, next)) {
                    return Solution(route(fastest), route(cheapest), complete = false, states = store.size)
                }
            }
            layer.clear()
            if (fastest >= 0 && stopAtFirst) break
        }
        return Solution(route(fastest), route(cheapest), complete = true, states = store.size)
    }

    /** Tries every move from a state. Returns false if there is no room for more states. */
    private fun expand(from: Int, current: RunState, next: RunState): Boolean {
        val options = moves[current.cell]
        for (choice in options.indices) {
            val move = options[choice]
            if (!isUseful(move, current)) continue
            next.copyFrom(current)
            if (!survives(move, next)) continue
            val layer = layers[next.tick % LOOKAHEAD]
            val packed = key.of(next)
            val twin = layer.index[packed]
            if (twin == LongIndex.EMPTY) {
                if (store.size == maxStates) return false
                val added = store.add(next, from, choice)
                layer.index.add(packed, added)
                layer.add(added)
            } else if (next.joules < store.joules(twin)) {
                store.replace(twin, next, from, choice)
            }
        }
        return true
    }

    private fun isUseful(move: Move, state: RunState): Boolean {
        if (state.tick + move.strides.size > mission.timeLimit) return false
        if (state.flags and move.needs != move.needs) return false
        return move.sets < 0 || !state.has(move.sets)
    }

    private fun survives(move: Move, state: RunState): Boolean {
        for (stride in move.strides) if (engine.step(state, stride)) return false
        return state.joules <= mission.battery
    }

    private fun movesFrom(cell: Int): List<Move> {
        if (!mission.building.isReachable(cell)) return emptyList()
        val moves = ArrayList<Move>()
        for (act in listOf(Act.WAIT, Act.HEAT, Act.DRILL)) {
            if (act in mission.acts) moves += Move(listOf(Stride(act, cell, cell)))
        }
        if (Act.TRANSMIT in mission.acts) {
            for (power in TRANSMIT_POWERS) moves += Move(listOf(Stride(Act.TRANSMIT, cell, cell, milliwatts = power)))
        }
        for (direction in Direction.entries) addMoves(cell, direction, moves)
        mission.devices.forEachIndexed { index, device ->
            if (device.cell == cell) {
                val strides = ArrayList<Stride>().also { Strides.use(mission, index, it) }
                moves += Move(strides, device.needs, device.sets)
            }
        }
        require(moves.size <= Byte.MAX_VALUE && moves.all { it.strides.size < LOOKAHEAD })
        return moves
    }

    private fun addMoves(cell: Int, direction: Direction, moves: MutableList<Move>) {
        val building = mission.building
        val next = building.neighbour(cell, direction.dx, direction.dy)
        if (next < 0) return
        moves += Move(ArrayList<Stride>().also { Strides.creep(cell, next, it) })
        moves += Move(listOf(Stride(Act.WALK, next, next)))
        if (direction.dy != 0) return
        moves += Move(listOf(Stride(Act.RUN, next, next)))
        val after = building.neighbour(next, direction.dx, 0)
        if (after >= 0) moves += Move(listOf(Stride(Act.RUN, next, after)))
    }

    private fun route(state: Int): Route? {
        if (state < 0) return null
        val chain = generateSequence(state) { store.parent(it).takeIf { parent -> parent >= 0 } }.toList().asReversed()
        val strides = chain.drop(1).flatMap { moves[store.cell(store.parent(it))][store.choice(it)].strides }
        return Route(strides.size, store.joules(state), strides)
    }

    companion object {
        const val MAX_STATES = 10_000_000

        /** Powers the transmitter can be set to, in milliwatts. */
        val TRANSMIT_POWERS = intArrayOf(125, 250, 500, 1000)

        /** One more than the longest move, in seconds. */
        private const val LOOKAHEAD = 16
    }
}

/** Packs into a Long everything that can influence the rest of a run, except the energy already used. */
private class StateKey(private val mission: Mission) {
    /** Without thermal cameras the temperature is only a number on the screen. */
    private val thermal = mission.sensors.any { it is ThermalCamera }
    private val timedFlags: IntArray

    init {
        val timed = sortedSetOf<Int>()
        mission.bus?.let { bus ->
            timed += bus.cutFlag
            if (bus.drainFlag >= 0) timed += bus.drainFlag
        }
        mission.airShifts.forEach { timed += it.flag }
        mission.sensors.forEach { sensor -> (sensor as? ThermalCamera)?.block?.let { timed += it.flag } }
        timedFlags = timed.toIntArray()
        val bits = CELL_BITS + SUIT_BITS + RunState.MAX_FLAGS + TICK_BITS * timedFlags.size + ANALOG_BITS * mission.analogCount
        require(bits <= Long.SIZE_BITS) { "the state of the mission does not fit in 64 bits" }
    }

    fun of(state: RunState): Long {
        val suit = if (thermal) ((state.suit - COLDEST) / SUIT_STEP + 0.5).toLong().coerceIn(0, (1L shl SUIT_BITS) - 1) else 0
        var key = state.cell.toLong()
        key = (key shl SUIT_BITS) or suit
        key = (key shl RunState.MAX_FLAGS) or state.flags.toLong()
        for (flag in timedFlags) key = (key shl TICK_BITS) or state.since[flag].toLong()
        for (value in state.analog) key = (key shl ANALOG_BITS) or quantize(value)
        return key
    }

    /** Analog values are either fractions of full scale or volts and megabits below 64. */
    private fun quantize(value: Double): Long =
        (if (value <= 1.0) value * 128 else 128 + value * 2).toLong().coerceIn(0, (1L shl ANALOG_BITS) - 1)

    private companion object {
        const val CELL_BITS = 10
        const val SUIT_BITS = 10
        const val TICK_BITS = 8
        const val ANALOG_BITS = 8
        const val COLDEST = -60.0
        const val SUIT_STEP = 0.2
    }
}

/** All the states met so far, in growing primitive arrays. */
private class StateStore(private val mission: Mission, private val limit: Int) {
    var size = 0
        private set

    private var cells = ShortArray(INITIAL)
    private var suits = FloatArray(INITIAL)
    private var energy = IntArray(INITIAL)
    private var flags = ShortArray(INITIAL)
    private var ticks = ShortArray(INITIAL)
    private var parents = IntArray(INITIAL)
    private var choices = ByteArray(INITIAL)

    /** Ticks of the flags and analog values, stored only for the missions that use them. */
    private val sinceWidth = if (mission.bus != null || mission.airShifts.isNotEmpty() || hasBlock()) RunState.MAX_FLAGS else 0
    private var since = ShortArray(INITIAL * sinceWidth)
    private var analog = FloatArray(INITIAL * mission.analogCount)

    private fun hasBlock() = mission.sensors.any { it is ThermalCamera && it.block != null }

    fun add(state: RunState, parent: Int, choice: Int): Int {
        if (size == cells.size) grow()
        replace(size, state, parent, choice)
        return size++
    }

    fun replace(index: Int, state: RunState, parent: Int, choice: Int) {
        cells[index] = state.cell.toShort()
        suits[index] = state.suit.toFloat()
        energy[index] = state.joules
        flags[index] = state.flags.toShort()
        ticks[index] = state.tick.toShort()
        parents[index] = parent
        choices[index] = choice.toByte()
        for (flag in 0 until sinceWidth) since[index * sinceWidth + flag] = state.since[flag].toShort()
        for (slot in state.analog.indices) analog[index * state.analog.size + slot] = state.analog[slot].toFloat()
    }

    fun load(index: Int, tick: Int, into: RunState) {
        into.tick = tick
        into.cell = cells[index].toInt()
        into.suit = suits[index].toDouble()
        into.joules = energy[index]
        into.flags = flags[index].toInt()
        for (flag in 0 until sinceWidth) into.since[flag] = since[index * sinceWidth + flag].toInt()
        for (slot in into.analog.indices) into.analog[slot] = analog[index * into.analog.size + slot].toDouble()
    }

    fun cell(index: Int): Int = cells[index].toInt()

    fun joules(index: Int): Int = energy[index]

    fun tickOf(index: Int): Int = ticks[index].toInt()

    fun parent(index: Int): Int = parents[index]

    fun choice(index: Int): Int = choices[index].toInt()

    private fun grow() {
        val capacity = minOf(limit.toLong(), cells.size * 2L).toInt()
        cells = cells.copyOf(capacity)
        suits = suits.copyOf(capacity)
        energy = energy.copyOf(capacity)
        flags = flags.copyOf(capacity)
        ticks = ticks.copyOf(capacity)
        parents = parents.copyOf(capacity)
        choices = choices.copyOf(capacity)
        since = since.copyOf(capacity * sinceWidth)
        analog = analog.copyOf(capacity * mission.analogCount)
    }

    private companion object {
        const val INITIAL = 1 shl 16
    }
}
