package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.logic.Filter
import io.github.gaab7564.noisefloor.core.logic.Gate
import io.github.gaab7564.noisefloor.core.logic.GateKind
import io.github.gaab7564.noisefloor.core.logic.Latch
import io.github.gaab7564.noisefloor.core.logic.SensorInput
import io.github.gaab7564.noisefloor.core.logic.Voter
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.Probe
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Paragraph
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/** True if the alarm is more than "any sensor rings it", so that its diagram deserves a button of its own. */
val Mission.hasLogic: Boolean get() = circuit.nodes.any { it !is SensorInput && it !== circuit.nodes.last() }

/** The path from the sensors to the siren, drawn with the symbols of the IEC standard. */
class LogicPanel(app: App, private val mission: Mission) : CardPanel(app, "logic.title", 470) {
    private val nodes = mission.circuit.nodes
    private lateinit var diagram: LogicDiagram
    private lateinit var caption: Paragraph

    /** What is written after the outputs that nothing else reads. */
    private var outputs: List<String> = emptyList()

    override val bodyHeight get() = diagram.height + caption.height + AROUND_DIAGRAM

    override fun build() {
        caption = Paragraph(text(if (mission.hasLogic) "logic.${mission.number}" else "logic.or"), Font.SMALL, cardWidth - 24)
        outputs = nodes.indices.map { index ->
            if (index == nodes.size - 1) text("logic.alarm") else if (nodes.none { index in it.inputs }) text("logic.machine") else ""
        }
        val room = outputs.maxOf { Font.SMALL.width(it) } + 18
        diagram = LogicDiagram(nodes, nodes.indices.map(::symbol), cardWidth - 40 - room, roomForBody - caption.height - AROUND_DIAGRAM)
    }

    override fun paintBody(raster: Raster) {
        diagram.draw(raster, cardLeft + 20, bodyTop + 6, outputs)
        caption.draw(raster, cardLeft + 12, bodyTop + diagram.height + 12, Palette.CREAM)
    }

    private fun symbol(index: Int): String = when (val node = nodes[index]) {
        is SensorInput -> mission.sensors[node.sensor].id
        is Gate -> if (index == (mission.probe as? Probe.Pulse)?.node) "?" else symbol(node.kind)
        is Voter -> "≥${node.needed}"
        is Latch -> "SR"
        is Filter -> "RC"
    }

    private fun symbol(kind: GateKind): String = when (kind) {
        GateKind.AND -> "&"
        GateKind.OR -> "≥1"
        GateKind.XOR -> "=1"
        GateKind.NOT -> "1"
    }

    private companion object {
        /** Empty space above the diagram and between it and the words. */
        const val AROUND_DIAGRAM = 16
    }
}
