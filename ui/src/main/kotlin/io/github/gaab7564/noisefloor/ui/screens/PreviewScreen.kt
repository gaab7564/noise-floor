package io.github.gaab7564.noisefloor.ui.screens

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
import io.github.gaab7564.noisefloor.ui.scene.Hour
import io.github.gaab7564.noisefloor.ui.scene.Landscape
import io.github.gaab7564.noisefloor.ui.scene.Tape

/** Shown after the last mission written so far. */
class PreviewScreen(app: App) : Screen(app) {
    private lateinit var landscape: Landscape
    private lateinit var message: Paragraph

    override fun layout() {
        app.music(Track.TITLE)
        landscape = Landscape(view.width, view.height, Hour.NIGHT, aurora = 0.7f)
        message = Paragraph(text("preview.text"), Font.STORY, minOf(400, view.safeWidth - 40))
        buttons += Button(view.width / 2 - 60, view.height - TOUCH - 16, 120, TOUCH, text("menu.quit"), skin = Skins.MAIN) { app.title() }
    }

    override fun paint(raster: Raster) {
        landscape.update(app.clock)
        landscape.draw(raster, app.clock)
        Tape.wear(raster, 0, 0, raster.width, raster.height, app.clock, app.profile.settings.calmEffects)
        val top = view.height / 2 - 40
        raster.shadeRect(0, top, raster.width, 90, Palette.INK, 210)
        Font.LARGE.drawCentered(raster, text("preview.title"), 0, top + 10, raster.width, Palette.LAMP)
        message.drawCentered(raster, (raster.width - message.width) / 2, top + 40, Palette.CREAM)
    }
}
