package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Paragraph
import io.github.gaab7564.noisefloor.ui.Screen
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.Touch
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/** The manual: a list of pages on the left, the open one on the right. */
class ManualScreen(app: App) : Screen(app) {
    private class Section(val heading: String, val words: Paragraph, val y: Int)

    private val pages = Manual.pagesFor(app.profile.mission).asReversed()
    private var open = pages.indexOfLast { it.id !in app.profile.pagesRead }.coerceAtLeast(0)

    /** First page shown in the list. */
    private var first = open
    private val scroll = Scroll()
    private val sections = ArrayList<Section>()
    private var title = ""
    private var formulaHeight = 0
    private var left = 0
    private var width = 0

    override fun layout() {
        val page = pages[open]
        if (app.profile.pagesRead.add(page.id)) app.save()

        val listWidth = if (view.safeWidth < 480) 104 else 150
        layoutList(listWidth)
        buttons += Button(view.safeLeft + 4, view.height - TOUCH - 6, listWidth, TOUCH, text("common.close"), skin = Skins.MAIN) { app.close() }

        left = view.safeLeft + listWidth + 16
        width = view.width - view.safeRight - left - 14
        title = text("page.${page.id}.title")
        formulaHeight = page.formulas.sumOf { it.height + 8 }
        sections.clear()
        var y = 30 + formulaHeight + 6
        for (part in listOf("symbols", "rule", "example", "ignores")) {
            val words = Paragraph(text("page.${page.id}.$part"), Font.SMALL, width, leading = 1)
            sections += Section(text("manual.$part"), words, y)
            y += 15 + words.height + 9
        }
        scroll.resize(content = y, window = view.height - 8)
    }

    /** The newest pages come first. If they do not all fit, two arrows turn the list. */
    private fun layoutList(width: Int) {
        val rows = (view.height - TOUCH - 15) / (TOUCH + 3)
        val shown = if (pages.size <= rows) rows else rows - 1
        first = first.coerceIn(0, (pages.size - 1) / shown * shown) / shown * shown
        for (index in first until minOf(first + shown, pages.size)) {
            val name = text("page.${pages[index].id}.title")
            val font = if (Font.SMALL.width(name) <= width - 8) Font.SMALL else Font.TINY
            buttons += Button(view.safeLeft + 4, 6 + (index - first) * (TOUCH + 3), width, TOUCH, name, font = font, isSelected = { index == open }) {
                open = index
                scroll.toStart()
                rebuild()
            }
        }
        if (pages.size <= rows) return
        val y = 6 + shown * (TOUCH + 3)
        buttons += Button(view.safeLeft + 4, y, width / 2 - 1, TOUCH, "▲", isEnabled = { first > 0 }) { turn(-shown) }
        buttons += Button(view.safeLeft + 5 + width / 2, y, width / 2 - 1, TOUCH, "▼", isEnabled = { first + shown < pages.size }) { turn(shown) }
    }

    private fun turn(by: Int) {
        first += by
        rebuild()
    }

    /** Pages nobody has opened yet carry the same light as the button that leads here. */
    override fun paintOver(raster: Raster) {
        for (index in first until pages.size) {
            val button = buttons[index - first]
            if (button.label.length == 1 || button.skin === Skins.MAIN) return
            if (pages[index].id !in app.profile.pagesRead) raster.fillRect(button.x + button.w - 9, button.y + 5, 5, 5, Palette.SODIUM)
        }
    }

    override fun touch(kind: Touch, x: Int, y: Int) = scroll.touch(kind, y)

    override fun paint(raster: Raster) {
        raster.fill(Palette.INK)
        raster.fillRect(left - 8, 0, view.width - left + 8, view.height, Palette.NIGHT)
        raster.vertical(left - 8, 0, view.height, Palette.MOSS)
        raster.window(0, 4, view.width, view.height - 8)
        raster.shift(0, -scroll.offset)
        Font.STORY_BOLD.draw(raster, title, left, 6, Palette.LAMP)
        var y = 30
        val formulas = pages[open].formulas
        for (index in formulas.indices) {
            val formula = formulas[index]
            formula.draw(raster, left + 8, y + formula.ascent, Palette.CREAM)
            y += formula.height + 8
        }
        for (index in sections.indices) {
            val section = sections[index]
            Font.SMALL.draw(raster, section.heading, left, section.y, Palette.AURORA)
            section.words.draw(raster, left, section.y + 15, Palette.CREAM)
        }
        raster.fullWindow()
        scroll.drawBar(raster, view.width - view.safeRight - 7, 4, view.height - 8)
    }
}
