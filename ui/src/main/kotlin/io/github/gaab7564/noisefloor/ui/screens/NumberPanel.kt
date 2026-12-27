package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Screen
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/**
 * A small keypad that asks for one number.
 *
 * @param digits how many characters can be typed
 * @param isWhole true if the number has no decimals
 * @param onDone called with what was typed, which is never empty, after the panel is closed
 */
class NumberPanel(
    app: App,
    private val prompt: String,
    private val unit: String,
    private var typed: String,
    private val digits: Int,
    private val isWhole: Boolean,
    private val onDone: (String) -> Unit,
) : Screen(app) {
    override val isPanel get() = true

    private val keyWidth get() = 58
    private val left get() = view.safeLeft + (view.safeWidth - keyWidth * COLUMNS) / 2
    private val top get() = (view.height - HEADER - ROWS.size * (TOUCH + 2)) / 2

    /** The first key replaces the number that was already there. */
    private var isFresh = true

    override fun layout() {
        ROWS.forEachIndexed { row, keys ->
            keys.forEachIndexed { column, key ->
                val isMain = key == "OK"
                buttons += Button(
                    left + column * keyWidth, top + HEADER + row * (TOUCH + 2), keyWidth, TOUCH + 2, label(key),
                    skin = if (isMain) Skins.MAIN else Skins.LAB, font = if (label(key).length == 1) Font.STORY else Font.SMALL,
                    isEnabled = { isEnabled(key) },
                ) { press(key) }
            }
        }
    }

    private fun label(key: String) = when (key) {
        "." -> app.texts.language.decimalSeparator.toString()
        "OK" -> text("common.ok")
        "×" -> text("common.cancel")
        else -> key
    }

    private fun isEnabled(key: String): Boolean = when (key) {
        "." -> !isWhole && separator !in typed
        "OK" -> typed.any { it.isDigit() }
        else -> true
    }

    private val separator get() = app.texts.language.decimalSeparator

    private fun press(key: String) {
        when (key) {
            "OK" -> {
                app.close()
                onDone(typed)
                return
            }
            "×" -> {
                app.close()
                return
            }
            "←" -> typed = typed.dropLast(1)
            "C" -> typed = ""
            else -> {
                if (isFresh) typed = ""
                if (typed.length < digits) typed += label(key)
            }
        }
        isFresh = false
    }

    override fun paint(raster: Raster) {
        val width = keyWidth * COLUMNS
        raster.shadeRect(0, 0, raster.width, raster.height, Palette.INK, 140)
        raster.fillRect(left - 5, top - 4, width + 10, HEADER + ROWS.size * (TOUCH + 2) + 9, Palette.INK)
        raster.frame(left - 5, top - 4, width + 10, HEADER + ROWS.size * (TOUCH + 2) + 9, Palette.AURORA)
        Font.SMALL.draw(raster, prompt, left + 3, top + 1, Palette.GLOW)
        raster.fillRect(left + 1, top + 18, width - 2, 24, Palette.PINE)
        Font.LARGE.drawRight(raster, typed, left + width - 8 - Font.SMALL.width(unit) - 6, top + 21, Palette.CREAM)
        Font.SMALL.drawRight(raster, unit, left + width - 8, top + 24, Palette.GLOW)
    }

    private companion object {
        const val COLUMNS = 4

        /** Height of the question and of the display. */
        const val HEADER = 46

        val ROWS = listOf(
            listOf("7", "8", "9", "←"),
            listOf("4", "5", "6", "C"),
            listOf("1", "2", "3", "×"),
            listOf("0", ".", "OK"),
        )
    }
}

/** Reads a typed number, whichever decimal separator it has. */
fun parseNumber(typed: String): Double? = typed.replace(',', '.').toDoubleOrNull()
