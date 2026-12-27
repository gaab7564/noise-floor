package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Paragraph
import io.github.gaab7564.noisefloor.ui.Screen
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/** A question with a few answers, none of them wrong. */
class ChoicePanel(app: App, private val question: String, private val options: List<String>, private val onChoice: (Int) -> Unit) : Screen(app) {
    override val isPanel get() = true

    private val width get() = minOf(340, view.safeWidth - 24)
    private val left get() = view.safeLeft + (view.safeWidth - width) / 2
    private val height get() = words.height + 22 + options.size * (TOUCH + 6)
    private val top get() = (view.height - height) / 2
    private lateinit var words: Paragraph

    override fun layout() {
        words = Paragraph(question, Font.STORY, width - 24)
        options.forEachIndexed { index, option ->
            buttons += Button(left + 10, top + words.height + 20 + index * (TOUCH + 6), width - 20, TOUCH, option, skin = Skins.TAPE) {
                app.close()
                onChoice(index)
            }
        }
    }

    override fun paint(raster: Raster) {
        raster.shadeRect(0, 0, raster.width, raster.height, Palette.INK, 150)
        raster.fillRect(left, top, width, height, Palette.INK)
        raster.frame(left, top, width, height, Palette.SODIUM)
        words.draw(raster, left + 12, top + 10, Palette.CREAM)
    }
}
