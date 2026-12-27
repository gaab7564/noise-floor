package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Paragraph
import io.github.gaab7564.noisefloor.ui.Screen
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.Touch
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Fraction
import io.github.gaab7564.noisefloor.ui.gfx.MathBox
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import io.github.gaab7564.noisefloor.ui.gfx.Root
import io.github.gaab7564.noisefloor.ui.gfx.Script
import io.github.gaab7564.noisefloor.ui.gfx.Sequence
import io.github.gaab7564.noisefloor.ui.gfx.Symbol

/** A page of the manual. [mission] is the first mission that needs it. */
class ManualPage(val id: String, val mission: Int, val formulas: List<MathBox>)

object Manual {
    private fun small(text: String) = Symbol(text, Font.SMALL)

    private fun square(letter: String) = Script(Symbol(letter), above = small("2"))

    private val pages = listOf(
        ManualPage(
            "plan", 1,
            listOf(
                Sequence(Symbol("r = "), Root(Sequence(square("Δx"), Symbol(" + "), square("Δy")))),
                Symbol("E = ΣPΔt"),
            ),
        ),
        ManualPage(
            "sound", 1,
            listOf(
                Sequence(
                    Symbol("L = "), Script(Symbol("L"), below = small("1")), Symbol(" − 20·log "),
                    Fraction(Symbol("r"), Symbol("1 m")), Symbol(" − ΣA"),
                ),
                Sequence(
                    Symbol("r = 10"),
                    Script(small(""), above = Sequence(small("(L₁−ΣA−L)/20"))),
                    Symbol(" m"),
                ),
            ),
        ),
    )

    fun pagesFor(mission: Int): List<ManualPage> = pages.filter { it.mission <= mission }
}

class ManualScreen(app: App) : Screen(app) {
    private class Section(val heading: String, val words: Paragraph, val y: Int)

    private val pages = Manual.pagesFor(app.profile.mission)
    private var open = pages.indexOfFirst { it.id !in app.profile.pagesRead }.coerceAtLeast(0)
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
        pages.forEachIndexed { index, entry ->
            val name = Font.SMALL.let { font -> text("page.${entry.id}.title").take((listWidth - 8) / font.advance) }
            buttons += Button(view.safeLeft + 4, 6 + index * (TOUCH + 3), listWidth, TOUCH, name, isSelected = { index == open }) {
                open = index
                scroll.toStart()
                rebuild()
            }
        }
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

    /** Pages nobody has opened yet carry the same light as the button that leads here. */
    override fun paintOver(raster: Raster) {
        for (index in pages.indices) {
            val button = buttons[index]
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
