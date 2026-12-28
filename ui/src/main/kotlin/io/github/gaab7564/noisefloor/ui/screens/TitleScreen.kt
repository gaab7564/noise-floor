package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.save.Memory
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

    /** Where the menu ends. */
    private var right = 0
    private val isDay = app.profile.memory == Memory.DAYLIGHT
    private val signal = StringBuilder()

    override fun layout() {
        app.music(Track.TITLE)
        landscape = if (isDay) Landscape(view.width, view.height, Hour.DAY, aurora = 0f) else Landscape(view.width, view.height, Hour.NIGHT, aurora = 1f)
        logo = Logo(if (view.height >= 260) 6 else 5)

        val width = 150
        val labels = if (confirming) confirmation() else menu()
        val gap = 6
        var y = view.height - 14 - labels.size * (TOUCH + gap) + gap
        right = view.rightFor(y - 28, view.height - y + 28) - 14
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
        add(text("title.report") to { app.open(IssueScreen(app)) })
    }

    private fun confirmation(): List<Pair<String, () -> Unit>> = listOf(
        text("common.cancel") to { confirm(false) },
        text("title.overwrite.yes") to app::newGame,
    )

    private fun confirm(on: Boolean) {
        confirming = on
        rebuild()
    }

    /** One small line that nobody explains. */
    private fun drawSignal(raster: Raster, x: Int) {
        val kilometres = (app.platform.now() - app.profile.finishedAt).coerceAtLeast(0L) * SPEED / 1000
        signal.setLength(0)
        appendGrouped(kilometres)
        signal.append(" km · ")
        appendDelay(kilometres * 10 / LIGHT_SPEED)
        smallLine(raster, signal, x, view.height - 20, Palette.GLOW)
    }

    /** Words on the ice, which glitters: they need some shade to stand out. */
    private fun smallLine(raster: Raster, words: CharSequence, x: Int, y: Int, color: Int) {
        raster.shadeRect(x - 4, y - 1, Font.SMALL.width(words) + 8, Font.SMALL.height + 2, Palette.INK, 150)
        Font.SMALL.draw(raster, words, x, y, color)
    }

    private fun appendGrouped(value: Long) {
        if (value >= 1000) {
            appendGrouped(value / 1000)
            signal.append(' ').append('0' + (value / 100 % 10).toInt()).append('0' + (value / 10 % 10).toInt()).append('0' + (value % 10).toInt())
        } else signal.append(value)
    }

    private fun appendDelay(tenths: Long) {
        val seconds = tenths / 10
        when {
            seconds < 60 -> signal.append(seconds).append(app.texts.language.decimalSeparator).append(tenths % 10).append(" s")
            seconds < 3600 -> signal.append(seconds / 60).append(" min ").append(seconds % 60).append(" s")
            else -> signal.append(seconds / 3600).append(" h ").append(seconds / 60 % 60).append(" min")
        }
    }

    override fun back(): Boolean {
        if (confirming) confirm(false) else return false
        return true
    }

    override fun paint(raster: Raster) {
        landscape.update(app.clock)
        landscape.draw(raster, app.clock, drift = 8f * sin(app.clock * 0.06f))
        val left = view.leftFor(26, logo.height + 40) + 34
        logo.draw(raster, left, 26, app.clock, app.profile.settings.calmEffects)
        smallLine(raster, text("title.tagline"), left - 14, 26 + logo.height + 22, Palette.LAMP)
        if (app.profile.memory == Memory.DISTANCE) drawSignal(raster, view.leftFor(view.height - 20, Font.SMALL.height) + 20)
        Tape.wear(raster, 0, 0, raster.width, raster.height, app.clock, app.profile.settings.calmEffects)
        if (confirming) {
            val message = text("title.overwrite")
            val w = Font.SMALL.width(message) + 16
            raster.fillRect(right - w, buttons[0].y - 28, w, 20, Palette.INK)
            Font.SMALL.draw(raster, message, right - w + 8, buttons[0].y - 24, Palette.CREAM)
        }
    }

    private companion object {
        /** Kilometres per second. */
        const val SPEED = 17
        const val LIGHT_SPEED = 299_792
    }
}
