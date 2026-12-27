package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.logic.Gate
import io.github.gaab7564.noisefloor.core.logic.GateKind
import io.github.gaab7564.noisefloor.core.logic.Node
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/**
 * A circuit drawn from left to right. Nodes stand in columns; a signal that skips a column gets a lane of its
 * own there, so no wire ever passes behind a node, and a dot marks every place where a wire really branches.
 */
class LogicDiagram(private val nodes: List<Node>, private val symbols: List<String>, private val width: Int, heightLimit: Int) {
    /** What a column holds from top to bottom: the node [net], or just the wire that comes from it. */
    private class Slot(val net: Int, val isNode: Boolean) {
        /** Middle of the slot. */
        var y = 0
    }

    private val depth = IntArray(nodes.size)
    private val columns = ArrayList<List<Slot>>()
    private val pitch: Int
    private val box: Int

    /** Horizontal and vertical stretches of wire, and dots: x, y, width and height of each. */
    private val wires = ArrayList<IntArray>()

    val height: Int

    init {
        nodes.forEachIndexed { index, node -> depth[index] = node.inputs.maxOfOrNull { depth[it] + 1 } ?: 0 }
        // The alarm goes in the last column, whatever leads to it.
        val last = depth.max()
        depth[nodes.size - 1] = last
        for (level in 0..last) columns += column(level)

        val row = columns.minOf { (heightLimit - it.count { slot -> !slot.isNode } * LANE) / it.count { slot -> slot.isNode } }.coerceAtMost(LARGEST_ROW)
        box = minOf(row - 3, LARGEST_BOX)
        pitch = (width - box) / last.coerceAtLeast(1)
        height = columns.maxOf { column -> column.sumOf { size(it, row) } }
        for (column in columns) {
            var top = (height - column.sumOf { size(it, row) }) / 2
            for (slot in column) {
                slot.y = top + size(slot, row) / 2
                top += size(slot, row)
            }
        }
        for (level in 0 until last) connect(level)
    }

    private fun size(slot: Slot, row: Int) = if (slot.isNode) row else LANE

    /** Each thing goes as near as possible to the height of what feeds it, which keeps wires from crossing. */
    private fun column(level: Int): List<Slot> {
        if (level == 0) return nodes.indices.filter { depth[it] == 0 }.map { Slot(it, isNode = true) }
        val before = columns[level - 1]
        fun place(net: Int) = before.indexOfFirst { it.net == net }
        val here = nodes.indices.filter { depth[it] == level }.map { Slot(it, isNode = true) }
        val passing = nodes.indices.filter { net -> depth[net] < level && nodes.indices.any { net in nodes[it].inputs && depth[it] > level } }
        return (here + passing.map { Slot(it, isNode = false) })
            .sortedBy { slot -> if (slot.isNode) nodes[slot.net].inputs.map(::place).average() else place(slot.net).toDouble() }
    }

    /** Draws the wires between two columns. Each signal turns at its own distance from the first one. */
    private fun connect(level: Int) {
        val from = columns[level]
        val sinks = from.map { source -> columns[level + 1].flatMap { sink -> entries(source, sink, from) } }
        // Signals that go down turn in the opposite order of those that go up: this way they do not meet.
        fun drop(index: Int) = sinks[index].average() - from[index].y
        val bent = from.indices.filter { index -> sinks[index].any { it != from[index].y } }
        val turns = bent.filter { drop(it) > 0 }.asReversed() + bent.filter { drop(it) <= 0 }

        val gap = level * pitch + box
        val spacing = minOf(TURN, (pitch - box - 2 * CIRCLE) / (turns.size + 1))
        val first = gap + CIRCLE + (pitch - box - CIRCLE - (turns.size - 1) * spacing) / 2
        for (index in from.indices) {
            if (sinks[index].isEmpty()) continue
            val y = from[index].y
            val start = if (from[index].isNode) gap else gap - box
            val turn = turns.indexOf(index)
            val x = if (turn < 0) start else first + turn * spacing
            horizontal(start, x, y)
            for (sink in sinks[index]) horizontal(x, (level + 1) * pitch, sink)
            val ends = sinks[index] + y
            if (turn >= 0) wires += intArrayOf(x, ends.min(), 1, ends.max() - ends.min() + 1)
            // Three stretches meet here, unless this is one of the two ends.
            for (end in ends.distinct()) if (sinks[index].size > 1 && end > ends.min() && end < ends.max()) wires += intArrayOf(x - 1, end - 1, 3, 3)
        }
    }

    private fun horizontal(from: Int, to: Int, y: Int) {
        wires += intArrayOf(from, y, to - from, 1)
    }

    /** Heights at which [sink] receives the signal of [source]; the inputs of a node are sorted like the column before. */
    private fun entries(source: Slot, sink: Slot, before: List<Slot>): List<Int> {
        if (!sink.isNode) return if (sink.net == source.net) listOf(sink.y) else emptyList()
        val inputs = nodes[sink.net].inputs.sortedBy { input -> before.indexOfFirst { it.net == input } }
        return inputs.indices.filter { inputs[it] == source.net }.map { sink.y - box / 2 + (it + 1) * box / (inputs.size + 1) }
    }

    /** @param outputs what to write after the nodes that nothing else reads, by node */
    fun draw(raster: Raster, x: Int, y: Int, outputs: List<String>) {
        for (index in wires.indices) {
            val wire = wires[index]
            raster.fillRect(x + wire[0], y + wire[1], wire[2], wire[3], Palette.AURORA)
        }
        for (level in columns.indices) {
            val column = columns[level]
            for (index in column.indices) if (column[index].isNode) drawNode(raster, x + level * pitch, y + column[index].y, column[index].net, outputs)
        }
    }

    private fun drawNode(raster: Raster, x: Int, y: Int, node: Int, outputs: List<String>) {
        val top = y - box / 2
        val right = x + box
        raster.fillRect(x, top, box, box, Palette.NIGHT)
        raster.frame(x, top, box, box, Palette.GLOW)
        Font.SMALL.drawCentered(raster, symbols[node], x, top + (box - 12) / 2, box, Palette.GLOW)
        if (outputs[node].isNotEmpty()) {
            raster.horizontal(right, y, 14, Palette.AURORA)
            Font.SMALL.draw(raster, outputs[node], right + 18, y - 6, Palette.LAMP)
        }
        if ((nodes[node] as? Gate)?.kind == GateKind.NOT) {
            raster.disc(right + 2, y, 3, Palette.GLOW)
            raster.disc(right + 2, y, 2, Palette.NIGHT)
        }
    }

    private companion object {
        const val LARGEST_BOX = 26
        const val LARGEST_ROW = 34

        /** Height of a wire that passes between two nodes. */
        const val LANE = 14

        /** Largest distance between two wires that run side by side, and room for the circle of a NOT. */
        const val TURN = 9
        const val CIRCLE = 6
    }
}
