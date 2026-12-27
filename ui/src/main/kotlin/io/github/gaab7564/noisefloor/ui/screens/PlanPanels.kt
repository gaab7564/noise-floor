package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.logic.Filter
import io.github.gaab7564.noisefloor.core.logic.Gate
import io.github.gaab7564.noisefloor.core.logic.GateKind
import io.github.gaab7564.noisefloor.core.logic.Latch
import io.github.gaab7564.noisefloor.core.logic.Node
import io.github.gaab7564.noisefloor.core.logic.SensorInput
import io.github.gaab7564.noisefloor.core.logic.Voter
import io.github.gaab7564.noisefloor.core.physics.Acoustics
import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Paragraph
import io.github.gaab7564.noisefloor.ui.Screen
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/** A window in the middle of the screen with a title and a CLOSE button. */
abstract class CardPanel(app: App, private val titleKey: String, private val wanted: Int) : Screen(app) {
    override val isPanel get() = true

    protected val cardWidth get() = minOf(wanted, view.safeWidth - 12)
    protected val cardLeft get() = view.safeLeft + (view.safeWidth - cardWidth) / 2

    /** Height without the title and the button. */
    protected abstract val bodyHeight: Int

    private val cardHeight get() = (bodyHeight + 28 + TOUCH + 10).coerceAtMost(view.height - 4)
    private val cardTop get() = (view.height - cardHeight) / 2
    protected val bodyTop get() = cardTop + 26
    protected val buttonY get() = cardTop + cardHeight - TOUCH - 6

    override fun layout() {
        build()
        buttons += Button(cardLeft + cardWidth - 96, buttonY, 90, TOUCH, text("common.close"), skin = Skins.MAIN) { app.close() }
    }

    /** Prepares the content; called before the card is measured. */
    protected abstract fun build()

    protected abstract fun paintBody(raster: Raster)

    override fun paint(raster: Raster) {
        raster.shadeRect(0, 0, raster.width, raster.height, Palette.INK, 140)
        raster.fillRect(cardLeft, cardTop, cardWidth, cardHeight, Palette.INK)
        raster.frame(cardLeft, cardTop, cardWidth, cardHeight, Palette.AURORA)
        raster.fillRect(cardLeft, cardTop, cardWidth, 20, Palette.PINE)
        Font.STORY_BOLD.draw(raster, text(titleKey), cardLeft + 8, cardTop + 3, Palette.GLOW)
        paintBody(raster)
    }
}

/** How loud, how fast and how hungry each action is. */
class SuitPanel(app: App, private val mission: Mission) : CardPanel(app, "suit.title", 400) {
    private lateinit var caption: Paragraph
    private lateinit var rows: List<List<String>>
    private var columns = IntArray(0)

    override val bodyHeight get() = 18 + rows.size * 15 + 8 + caption.height + 4

    override fun build() {
        columns = intArrayOf(10, cardWidth * 30 / 100, cardWidth * 58 / 100, cardWidth * 72 / 100)
        caption = Paragraph(text("suit.caption"), Font.SMALL, cardWidth - 20)
        rows = Act.entries.filter { it in mission.acts }.map { act ->
            listOf(
                text("act.${act.name.lowercase()}"),
                if (act.sound == Acoustics.SILENT) text("read.silent") else app.texts.number(act.sound, 0),
                app.texts.number(act.draw.toDouble(), 0),
                if (act.isPace) text("suit.speed.${act.name.lowercase()}") else "",
            )
        }
    }

    override fun paintBody(raster: Raster) {
        for (column in columns.indices) {
            Font.SMALL.draw(raster, text(HEADINGS[column]), cardLeft + columns[column], bodyTop, Palette.AURORA)
        }
        raster.horizontal(cardLeft + 8, bodyTop + 15, cardWidth - 16, Palette.MOSS)
        for (index in rows.indices) {
            for (column in columns.indices) {
                Font.SMALL.draw(raster, rows[index][column], cardLeft + columns[column], bodyTop + 19 + index * 15, if (column == 0) Palette.LAMP else Palette.CREAM)
            }
        }
        caption.draw(raster, cardLeft + 10, bodyTop + 24 + rows.size * 15, Palette.MIST)
    }

    private companion object {
        val HEADINGS = listOf("suit.act", "suit.sound", "suit.power", "suit.speed")
    }
}

/** Hints, one at a time and only on request. */
class HintPanel(app: App, private val mission: Mission) : CardPanel(app, "hint.title", 440) {
    private var hints: List<Paragraph> = emptyList()

    override var bodyHeight = 0
        private set

    override fun build() {
        val shown = app.profile.hints
        hints = if (shown == 0) listOf(Paragraph(text("hint.none"), Font.SMALL, cardWidth - 24, leading = 1)) else {
            (1..shown).map { Paragraph("$it. " + text("mission.${mission.number}.hint.$it"), Font.SMALL, cardWidth - 24, leading = 1) }
        }
        bodyHeight = maxOf(60, hints.sumOf { it.height + 10 })
        if (shown < LEVELS) {
            buttons += Button(cardLeft + 6, buttonY, cardWidth - 110, TOUCH, app.texts.format("hint.next", shown + 1, LEVELS)) {
                app.profile.hints++
                app.save()
                rebuild()
            }
        }
    }

    override fun paintBody(raster: Raster) {
        var y = bodyTop + 4
        for (index in hints.indices) {
            hints[index].draw(raster, cardLeft + 12, y, Palette.CREAM)
            y += hints[index].height + 10
        }
    }

    private companion object {
        const val LEVELS = 3
    }
}

/** Pause menu of the planning screen. */
class MenuPanel(app: App, private val mission: Mission, private val onClear: () -> Unit) : CardPanel(app, "menu.title", 330) {
    override val bodyHeight get() = 3 * (TOUCH + 4) - TOUCH

    override fun build() {
        val entries = listOf(
            "menu.hint" to { app.open(HintPanel(app, mission)) },
            "menu.logic" to { app.open(LogicPanel(app, mission)) },
            "menu.clear" to {
                app.close()
                onClear()
            },
            "menu.settings" to { app.open(SettingsScreen(app)) },
            "menu.quit" to { app.title() },
        )
        val width = (cardWidth - 16) / 2
        entries.forEachIndexed { index, (key, action) ->
            buttons += Button(
                cardLeft + 6 + index % 2 * (width + 4), bodyTop + index / 2 * (TOUCH + 4), width, TOUCH, text(key), action = action,
            )
        }
    }

    override fun paintBody(raster: Raster) = Unit
}

/** The path from the sensors to the siren, drawn with the symbols of the IEC standard. */
class LogicPanel(app: App, private val mission: Mission) : CardPanel(app, "logic.title", 420) {
    private val nodes = mission.circuit.nodes
    private val depth = IntArray(nodes.size)
    private val row = IntArray(nodes.size)
    private lateinit var caption: Paragraph

    /** Column width and largest number of nodes in a column. */
    private var pitch = 0
    private var tallest = 0

    /** Top of each node, counted from the top of the drawing. */
    private val tops = IntArray(nodes.size)
    private var symbols: List<String> = emptyList()

    override val bodyHeight get() = tallest * ROW + caption.height + 14

    override fun build() {
        nodes.forEachIndexed { index, node ->
            depth[index] = node.inputs.maxOfOrNull { depth[it] + 1 } ?: 0
            row[index] = (0 until index).count { depth[it] == depth[index] }
        }
        tallest = (0..depth.max()).maxOf { level -> depth.count { it == level } }
        pitch = (cardWidth - 120) / depth.max().coerceAtLeast(1)
        for (index in nodes.indices) {
            val inColumn = depth.count { it == depth[index] }
            tops[index] = 6 + (tallest - inColumn) * ROW / 2 + row[index] * ROW
        }
        symbols = nodes.map { symbol(it) }
        caption = Paragraph(text("logic.or"), Font.SMALL, cardWidth - 24)
    }

    private fun nodeX(index: Int) = cardLeft + 20 + depth[index] * pitch

    private fun nodeY(index: Int) = bodyTop + tops[index]

    override fun paintBody(raster: Raster) {
        for (index in nodes.indices) {
            val inputs = nodes[index].inputs
            for (port in inputs.indices) wire(raster, inputs[port], index, port, inputs.size)
        }
        for (index in nodes.indices) {
            raster.fillRect(nodeX(index), nodeY(index), BOX, BOX, Palette.NIGHT)
            raster.frame(nodeX(index), nodeY(index), BOX, BOX, Palette.GLOW)
            Font.SMALL.drawCentered(raster, symbols[index], nodeX(index), nodeY(index) + 7, BOX, Palette.GLOW)
        }
        val last = nodes.size - 1
        val y = nodeY(last) + BOX / 2
        raster.horizontal(nodeX(last) + BOX, y, 18, Palette.AURORA)
        Font.SMALL.draw(raster, text("logic.alarm"), nodeX(last) + BOX + 22, y - 6, Palette.LAMP)
        caption.draw(raster, cardLeft + 12, bodyTop + tallest * ROW + 10, Palette.CREAM)
    }

    private fun wire(raster: Raster, from: Int, to: Int, port: Int, ports: Int) {
        val x0 = nodeX(from) + BOX
        val y0 = nodeY(from) + BOX / 2
        val x1 = nodeX(to)
        val y1 = nodeY(to) + (port + 1) * BOX / (ports + 1)
        val middle = (x0 + x1) / 2
        raster.line(x0, y0, middle, y0, Palette.AURORA)
        raster.line(middle, y0, middle, y1, Palette.AURORA)
        raster.line(middle, y1, x1, y1, Palette.AURORA)
    }

    private fun symbol(node: Node): String = when (node) {
        is SensorInput -> mission.sensors[node.sensor].id
        is Gate -> when (node.kind) {
            GateKind.AND -> "&"
            GateKind.OR -> "≥1"
            GateKind.XOR -> "=1"
            GateKind.NOT -> "1"
        }
        is Voter -> "≥${node.needed}"
        is Latch -> "SR"
        is Filter -> "RC"
    }

    private companion object {
        const val BOX = 26
        const val ROW = 34
    }
}
