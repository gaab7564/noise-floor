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
 * Types a short word. The keyboard of the system would cover the whole game in landscape, so there is one
 * made for the purpose.
 *
 * @param fallback used when nothing is typed
 */
class KeyboardPanel(
    app: App,
    private val title: String,
    initial: String,
    private val maxLength: Int,
    private val fallback: String = "",
    private val onDone: (String) -> Unit,
) : Screen(app) {
    private val typed = StringBuilder(initial)

    override val isPanel get() = true

    override fun layout() {
        val key = (view.safeWidth / COLUMNS).coerceAtMost(48)
        val top = view.height - 4 * (TOUCH + 2) - 6
        rows().forEachIndexed { row, letters ->
            val left = view.safeLeft + (view.safeWidth - letters.length * key) / 2
            letters.forEachIndexed { column, letter ->
                val label = if (letter == ' ') text("keyboard.space") else letter.toString()
                val font = if (letter == ' ') Font.TINY else Font.STORY
                buttons += Button(left + column * key, top + row * (TOUCH + 2), key - 2, TOUCH, label, skin = Skins.TAPE, font = font) {
                    if (typed.length < maxLength) typed.append(letter)
                }
            }
        }
        val y = top - TOUCH - 8
        val right = view.width - view.safeRight - 10
        buttons += Button(right - 70, y, 70, TOUCH, text("common.ok"), skin = Skins.MAIN) {
            val result = typed.toString().trim().ifEmpty { fallback }
            app.close()
            onDone(result)
        }
        buttons += Button(right - 70 - TOUCH - 14, y, TOUCH + 8, TOUCH, "←", skin = Skins.TAPE, font = Font.STORY) {
            if (typed.isNotEmpty()) typed.setLength(typed.length - 1)
        }
    }

    /** The last row has room for one accented letter only. */
    private fun rows(): List<String> {
        val (first, second, third) = lettersOf(app.texts.language).map { it.uppercase() }
        return listOf("1234567890-", first, second, third.take(COLUMNS - 3) + " .,")
    }

    override fun paint(raster: Raster) {
        val top = view.height - 4 * (TOUCH + 2) - 6 - TOUCH - 30
        raster.shadeRect(0, 0, raster.width, top, Palette.INK, 150)
        raster.fillRect(0, top, raster.width, raster.height - top, Palette.NIGHT)
        raster.horizontal(0, top, raster.width, Palette.DUSK)
        val left = view.safeLeft + 12
        Font.SMALL.draw(raster, title, left, top + 5, Palette.MIST)
        val empty = typed.isEmpty()
        val end = Font.LARGE.draw(raster, if (empty) fallback else typed, left, top + 24, if (empty) Palette.DUSK else Palette.CREAM)
        if (app.clock % 1f < 0.5f) raster.fillRect(if (empty) left else end, top + 42, 9, 2, Palette.SODIUM)
    }

    private companion object {
        const val COLUMNS = 11
    }
}
