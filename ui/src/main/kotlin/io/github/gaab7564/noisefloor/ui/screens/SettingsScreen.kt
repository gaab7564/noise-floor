package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.save.Settings
import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Screen
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.audio.Effect
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Icons
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.reflect.KMutableProperty0

class SettingsScreen(app: App) : Screen(app) {
    private class Row(val label: String, val y: Int, val level: (() -> Int)?)

    private val rows = ArrayList<Row>()
    private val settings get() = app.profile.settings

    override fun layout() {
        rows.clear()
        val pitch = ((view.height - 30) / 6).coerceAtMost(TOUCH + 8)
        val top = 28

        fun rowY(index: Int) = top + index * pitch

        rows += Row(text("settings.language"), rowY(0), null)
        Language.entries.forEachIndexed { index, language ->
            val x = right(rowY(0)) + 4 - (Language.entries.size - index) * 94
            buttons += Button(x, rowY(0), 90, TOUCH, language.label, skin = Skins.TAPE, isSelected = { settings.language == language }) {
                app.changeLanguage(language)
            }
        }
        slider(rowY(1), "settings.music", settings::music)
        slider(rowY(2), "settings.effects", settings::effects)
        slider(rowY(3), "settings.textSpeed", settings::textSpeed)

        rows += Row(text("settings.calm"), rowY(4), null)
        for ((index, on) in listOf(true, false).withIndex()) {
            buttons += Button(
                right(rowY(4)) - 2 * 60 - 4 + index * 64, rowY(4), 60, TOUCH, text(if (on) "settings.on" else "settings.off"),
                skin = Skins.TAPE, isSelected = { settings.calmEffects == on },
            ) {
                settings.calmEffects = on
                app.save()
            }
        }
        val last = rowY(5) + 2
        buttons += Button(left(last), last, 160, TOUCH, text("progress.title"), skin = Skins.TAPE, isEnabled = { app.profile.hasProgress }) {
            app.open(ProgressScreen(app))
        }
        buttons += Button(right(last) - 100, last, 100, TOUCH, text("common.back"), skin = Skins.MAIN) { app.close() }
    }

    /** Margins of the row that starts at [y]. */
    private fun left(y: Int) = view.leftFor(y, TOUCH) + 14

    private fun right(y: Int) = view.rightFor(y, TOUCH) - 12

    private fun slider(y: Int, key: String, value: KMutableProperty0<Int>) {
        rows += Row(text(key), y, value::get)
        fun change(by: Int) {
            value.set((value.get() + by).coerceIn(0, Settings.MAX))
            app.applySettings()
            app.save()
            app.play(Effect.PLACE)
        }
        buttons += Button(right(y) - SLIDER, y, TOUCH + 4, TOUCH, "", Icons.LEFT, Skins.TAPE, isEnabled = { value.get() > 0 }) { change(-1) }
        buttons += Button(right(y) - TOUCH - 4, y, TOUCH + 4, TOUCH, "", Icons.RIGHT, Skins.TAPE, isEnabled = { value.get() < Settings.MAX }) { change(1) }
    }

    override fun paint(raster: Raster) {
        raster.fill(Palette.INK)
        raster.ditherRect(0, 0, raster.width, raster.height, Palette.NIGHT, 6)
        Font.STORY_BOLD.draw(raster, text("settings.title"), view.leftFor(8, Font.STORY_BOLD.height) + 14, 8, Palette.LAMP)
        for (index in rows.indices) {
            val row = rows[index]
            Font.SMALL.draw(raster, row.label, left(row.y), row.y + 11, Palette.CREAM)
            val level = row.level?.invoke() ?: continue
            val x = right(row.y) - SLIDER + TOUCH + 10
            for (step in 0 until Settings.MAX) {
                val height = 6 + step
                raster.fillRect(x + step * 9, row.y + 24 - height, 6, height, if (step < level) Palette.SODIUM else Palette.INDIGO)
            }
        }
    }

    private companion object {
        /** Width of a row of ten steps with an arrow on each side. */
        const val SLIDER = 2 * (TOUCH + 4) + 100
    }
}
