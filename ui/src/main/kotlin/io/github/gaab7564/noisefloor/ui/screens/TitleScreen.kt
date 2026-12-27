package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Screen
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.audio.Track
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import io.github.gaab7564.noisefloor.ui.scene.Hour
import io.github.gaab7564.noisefloor.ui.scene.Landscape
import io.github.gaab7564.noisefloor.ui.scene.Logo
import io.github.gaab7564.noisefloor.ui.scene.Tape
import kotlin.math.sin

class TitleScreen(app: App) : Screen(app) {
    private lateinit var landscape: Landscape
    private lateinit var logo: Logo
    private var confirming = false

    override fun layout() {
        app.music(Track.TITLE)
        landscape = Landscape(view.width, view.height, Hour.NIGHT, aurora = 1f)
        logo = Logo(if (view.height >= 260) 6 else 5)

        val width = 150
        val right = view.width - view.safeRight - 14
        val labels = if (confirming) confirmation() else menu()
        val gap = 6
        var y = view.height - 14 - labels.size * (TOUCH + gap) + gap
        for ((label, action) in labels) {
            val main = y == view.height - 14 - labels.size * (TOUCH + gap) + gap
            buttons += Button(right - width, y, width, TOUCH, label, skin = if (main) Skins.MAIN else Skins.TAPE, action = action)
            y += TOUCH + gap
        }
    }

    private fun menu(): List<Pair<String, () -> Unit>> = buildList {
        if (app.profile.started) add(text("title.continue") to app::enterStage)
        add(text("title.new") to {
            if (app.profile.started) confirm(true) else app.newGame()
        })
        add(text("title.settings") to { app.open(SettingsScreen(app)) })
    }

    private fun confirmation(): List<Pair<String, () -> Unit>> = listOf(
        text("common.cancel") to { confirm(false) },
        text("title.overwrite.yes") to app::newGame,
    )

    private fun confirm(on: Boolean) {
        confirming = on
        rebuild()
    }

    override fun back(): Boolean {
        if (confirming) confirm(false) else return false
        return true
    }

    override fun paint(raster: Raster) {
        landscape.update(app.clock)
        landscape.draw(raster, app.clock, drift = 8f * sin(app.clock * 0.06f))
        val left = view.safeLeft + 34
        logo.draw(raster, left, 26, app.clock, app.profile.settings.calmEffects)
        Font.SMALL.draw(raster, text("title.tagline"), left - 14, 26 + logo.height + 22, Palette.LAMP)
        Tape.wear(raster, 0, 0, raster.width, raster.height, app.clock, app.profile.settings.calmEffects)
        if (confirming) {
            val message = text("title.overwrite")
            val w = Font.SMALL.width(message) + 16
            val right = view.width - view.safeRight - 14
            raster.fillRect(right - w, buttons[0].y - 28, w, 20, Palette.INK)
            Font.SMALL.draw(raster, message, right - w + 8, buttons[0].y - 24, Palette.CREAM)
        }
    }
}
