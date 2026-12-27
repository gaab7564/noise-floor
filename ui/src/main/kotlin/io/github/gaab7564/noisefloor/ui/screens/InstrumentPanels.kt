package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.logic.SensorInput
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.Probe
import io.github.gaab7564.noisefloor.core.sim.Transmitter
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Paragraph
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.audio.Effect
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Icons
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/** Power and length of a transmission. */
class TransmitPanel(
    app: App,
    private var seconds: Int,
    private var power: Int,
    private val onDone: (seconds: Int, power: Int) -> Unit,
) : CardPanel(app, "transmit.title", 330) {
    private var length = ""

    override val bodyHeight get() = 2 * (TOUCH + 18) + 4

    private val secondsY get() = bodyTop + TOUCH + 34

    override fun build() {
        val width = (cardWidth - 12) / Transmitter.POWERS.size
        Transmitter.POWERS.forEachIndexed { index, option ->
            buttons += Button(cardLeft + 6 + index * width, bodyTop + 14, width - 2, TOUCH, option.toString(), isSelected = { power == option }) { power = option }
        }
        buttons += Button(cardLeft + 6, secondsY, 60, TOUCH, "", Icons.LEFT, isEnabled = { seconds > 1 }) { change(-1) }
        buttons += Button(cardLeft + cardWidth - 66, secondsY, 60, TOUCH, "", Icons.RIGHT) { change(1) }
        buttons += Button(cardLeft + 6, buttonY, cardWidth - 110, TOUCH, text("common.ok"), skin = Skins.MAIN) {
            app.close()
            onDone(seconds, power)
        }
        length = "$seconds s"
    }

    private fun change(by: Int) {
        seconds += by
        length = "$seconds s"
    }

    override fun paintBody(raster: Raster) {
        Font.SMALL.draw(raster, text("transmit.power"), cardLeft + 8, bodyTop - 1, Palette.AURORA)
        Font.SMALL.draw(raster, text("transmit.seconds"), cardLeft + 8, secondsY - 15, Palette.AURORA)
        Font.LARGE.drawCentered(raster, length, cardLeft + 66, secondsY + 8, cardWidth - 132, Palette.CREAM)
    }
}

/** A few measurements on the real building, made before the plan. Each set of numbers allows only two. */
class ProbePanel(app: App, private val mission: Mission) : CardPanel(app, "probe.title", 420) {
    private val probe = checkNotNull(mission.probe)
    private val measures = app.profile.draft.measures
    private lateinit var words: Paragraph
    private var results: List<String> = emptyList()

    /** Seconds after the test cut at which the voltage will be read. */
    private var delay = 3
    private var delayLabel = ""

    private val hasTries get() = measures.size < Probe.TRIES

    override val bodyHeight get() = words.height + 8 + TOUCH + 8 + Probe.TRIES * 18

    private val controlsY get() = bodyTop + words.height + 8

    override fun build() {
        val key = if (probe is Probe.Discharge) "probe.discharge" else "probe.pulse"
        words = Paragraph(app.texts.format(key, Probe.TRIES - measures.size), Font.SMALL, cardWidth - 20)
        results = measures.map { describe(it) }
        if (probe is Probe.Discharge) buildDischarge() else buildPulse()
    }

    private fun buildDischarge() {
        val y = controlsY
        buttons += Button(cardLeft + 6, y, 50, TOUCH, "", Icons.LEFT, isEnabled = { delay > 1 }) { wait(-1) }
        buttons += Button(cardLeft + 146, y, 50, TOUCH, "", Icons.RIGHT, isEnabled = { delay < LONGEST }) { wait(1) }
        buttons += Button(cardLeft + 204, y, cardWidth - 210, TOUCH, text("probe.measure"), skin = Skins.MAIN, isEnabled = { hasTries }) { measure(delay) }
        delayLabel = "t = $delay s"
    }

    private fun wait(by: Int) {
        delay += by
        delayLabel = "t = $delay s"
    }

    private fun buildPulse() {
        val width = (cardWidth - 12) / 3
        for (inputs in 1..3) {
            buttons += Button(cardLeft + 6 + (inputs - 1) * width, controlsY, width - 2, TOUCH, nameOf(inputs), skin = Skins.MAIN, isEnabled = { hasTries }) {
                measure(inputs)
            }
        }
    }

    /** Names of the inputs that receive the pulse. */
    private fun nameOf(inputs: Int): String {
        val gate = mission.circuit.nodes[(probe as Probe.Pulse).node]
        return gate.inputs.indices.filter { inputs and (1 shl it) != 0 }.joinToString(" + ") { port ->
            mission.sensors[(mission.circuit.nodes[gate.inputs[port]] as SensorInput).sensor].id
        }
    }

    private fun measure(choice: Int) {
        measures += choice
        app.save()
        app.play(Effect.PLACE)
        rebuild()
    }

    private fun describe(choice: Int): String = when (probe) {
        is Probe.Discharge -> app.texts.format("probe.discharge.result", choice, app.texts.number(probe.volts(choice), 1))
        is Probe.Pulse -> app.texts.format("probe.pulse.result", nameOf(choice), if (probe.output(choice)) 1 else 0)
    }

    override fun paintBody(raster: Raster) {
        words.draw(raster, cardLeft + 10, bodyTop, Palette.CREAM)
        if (probe is Probe.Discharge) Font.STORY.drawCentered(raster, delayLabel, cardLeft + 56, controlsY + 9, 90, Palette.LAMP)
        for (index in results.indices) {
            Font.STORY.draw(raster, results[index], cardLeft + 10, controlsY + TOUCH + 8 + index * 18, Palette.GLOW)
        }
    }

    private companion object {
        /** Longest delay of the test cut, in seconds. */
        const val LONGEST = 10
    }
}
