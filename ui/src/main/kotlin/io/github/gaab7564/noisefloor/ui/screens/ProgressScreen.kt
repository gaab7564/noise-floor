package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.story.Script
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Screen
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/** Goes back to a mission or deletes the saved game. Nothing here speaks of what has not been reached yet. */
class ProgressScreen(app: App) : Screen(app) {
    private val left get() = view.safeLeft + 14
    private val right get() = view.width - view.safeRight - 12

    override fun layout() {
        val pitch = ((view.height - 30) / (ROWS + 1)).coerceAtMost(TOUCH + 8)
        val width = (right - left - GAP) / 2
        for (mission in 1..Script.missionsReached(app.profile)) {
            val x = left + (mission - 1) / ROWS * (width + GAP)
            val y = TOP + (mission - 1) % ROWS * pitch
            // A title is a part of the story too: it appears together with its mission.
            val label = if (Script.hasSeen(app.profile, mission)) "$mission. ${text("mission.$mission.title")}" else app.texts.format("common.mission", mission)
            buttons += Button(x, y, width, TOUCH, label, skin = Skins.TAPE, isSelected = { app.profile.started && app.profile.mission == mission }) {
                ask(mission)
            }
        }
        val last = TOP + ROWS * pitch + 2
        buttons += Button(left, last, 160, TOUCH, text("progress.delete"), skin = Skins.TAPE) { askToDelete() }
        buttons += Button(right - 100, last, 100, TOUCH, text("common.back"), skin = Skins.MAIN) { app.close() }
    }

    private fun ask(mission: Int) {
        val options = ArrayList<Pair<String, () -> Unit>>()
        options += "progress.story" to { app.replay(mission, withStory = true) }
        if (Script.hasSeen(app.profile, mission)) options += "progress.mission" to { app.replay(mission, withStory = false) }
        options += "common.cancel" to {}
        ask(app.texts.format("progress.ask", mission), options)
    }

    private fun askToDelete() = ask(text("progress.delete.ask"), listOf("common.cancel" to {}, "progress.delete.yes" to app::eraseProgress))

    private fun ask(question: String, options: List<Pair<String, () -> Unit>>) =
        app.open(ChoicePanel(app, question, options.map { text(it.first) }) { options[it].second() })

    override fun paint(raster: Raster) {
        raster.fill(Palette.INK)
        raster.ditherRect(0, 0, raster.width, raster.height, Palette.NIGHT, 6)
        val end = Font.STORY_BOLD.draw(raster, text("progress.title"), left, 8, Palette.LAMP)
        Font.SMALL.draw(raster, text("progress.choose"), end + 14, 9, Palette.MIST)
    }

    private companion object {
        const val ROWS = 5
        const val TOP = 28
        const val GAP = 4
    }
}
