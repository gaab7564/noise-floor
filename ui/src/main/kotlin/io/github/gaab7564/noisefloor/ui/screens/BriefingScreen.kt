package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Paragraph
import io.github.gaab7564.noisefloor.ui.Screen
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.audio.Track
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/** What has to be done, within which limits, and a first look at the building. */
class BriefingScreen(app: App, private val mission: Mission) : Screen(app) {
    private lateinit var map: MapView
    private var title = ""
    private var place = ""
    private lateinit var goal: Paragraph
    private lateinit var time: Paragraph
    private lateinit var battery: Paragraph

    /** Height of the two limits at the bottom. */
    private var limitsHeight = 0

    /** Margins of the words. The map finds its own way around the camera. */
    private val left get() = view.safeLeft + MARGIN
    private val contentWidth get() = view.safeWidth - 2 * MARGIN

    override fun layout() {
        app.music(Track.STORY)
        val key = "mission.${mission.number}"
        title = text("$key.title")
        place = text("$key.where")
        goal = Paragraph(text("$key.goal"), Font.STORY, contentWidth)
        val half = (contentWidth - 130) / 2 - 8
        time = Paragraph(app.texts.format("$key.time", mission.timeLimit), Font.SMALL, half)
        battery = Paragraph(app.texts.format("briefing.battery.value", app.texts.number(mission.battery / 1000.0, 1)), Font.SMALL, half)
        limitsHeight = 14 + maxOf(time.height, battery.height, TOUCH - 8) + 6
        val top = TOP + goal.height + 4
        map = MapView.fitting(
            mission, view, MARGIN, top, view.width - 2 * MARGIN, view.height - top - limitsHeight - 4, text("start.label"), text("exit.label"),
        )
        buttons += Button(left + contentWidth - 116, view.height - TOUCH - 10, 116, TOUCH, text("briefing.plan"), skin = Skins.MAIN) {
            app.startPlanning()
        }
    }

    override fun back(): Boolean {
        app.title()
        return true
    }

    override fun paint(raster: Raster) {
        raster.fill(Palette.INK)
        Font.STORY_BOLD.draw(raster, title, left, 8, Palette.LAMP)
        Font.SMALL.draw(raster, place, left, 25, Palette.MIST)
        goal.draw(raster, left, TOP, Palette.CREAM)
        map.draw(raster)
        val y = view.height - limitsHeight
        Font.SMALL.draw(raster, text("briefing.time"), left, y, Palette.AURORA)
        time.draw(raster, left, y + 14, Palette.CREAM)
        Font.SMALL.draw(raster, text("briefing.battery"), left + time.width + 14, y, Palette.AURORA)
        battery.draw(raster, left + time.width + 14, y + 14, Palette.CREAM)
    }

    private companion object {
        const val TOP = 44
        const val MARGIN = 14
    }
}
