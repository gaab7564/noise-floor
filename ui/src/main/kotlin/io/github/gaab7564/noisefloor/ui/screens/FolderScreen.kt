package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.story.Document
import io.github.gaab7564.noisefloor.core.story.Folder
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

/** The papers collected so far: the list on the left, the open one on the right. */
class FolderScreen(app: App) : Screen(app) {
    private val documents = Folder.at(app.profile.mission)
    private var open: Document = documents.last()
    private val scroll = Scroll()
    private lateinit var page: Paragraph
    private var labels: List<Paragraph> = emptyList()

    /** How long the note next to the fields stays. */
    private var savedFor = 0f

    private val listWidth get() = if (view.safeWidth < 480) 220 else 230
    private val left get() = view.safeLeft + listWidth + 12
    private val width get() = view.width - view.safeRight - left - 10
    private val fieldWidth get() = 74

    override fun layout() {
        val half = (listWidth - 3) / 2
        documents.forEachIndexed { index, document ->
            buttons += Button(
                view.safeLeft + 4 + index % 2 * (half + 3), 8 + index / 2 * (TOUCH + 4), half, TOUCH, text("folder.${document.id}"),
                skin = Skins.TAPE, isSelected = { document === open },
            ) {
                open = document
                scroll.toStart()
                rebuild()
            }
        }
        buttons += Button(view.safeLeft + 4, view.height - TOUCH - 6, listWidth, TOUCH, text("common.close"), skin = Skins.MAIN) { app.close() }
        if (open === Folder.FORM) layoutForm() else layoutPage()
    }

    private fun layoutPage() {
        labels = emptyList()
        page = Paragraph(text("doc.${open.id}"), Font.SMALL, width - 24, leading = 1)
        scroll.resize(content = page.height + 24, window = view.height - 12)
    }

    private fun layoutForm() {
        page = Paragraph(text("form.title") + "\n" + text("form.draft"), Font.SMALL, width - 24, leading = 2)
        labels = app.profile.form.indices.map { Paragraph(text("form.$it"), Font.SMALL, width - fieldWidth - 34) }
        for (field in labels.indices) {
            buttons += Button(left + width - fieldWidth - 10, fieldY(field), fieldWidth, TOUCH, app.profile.form[field], skin = Skins.TAPE, font = Font.STORY) { fill(field) }
        }
        scroll.resize(content = 0, window = view.height)
    }

    private fun fieldY(field: Int) = 20 + page.height + 14 + field * (TOUCH + 12)

    private fun fill(field: Int) {
        app.open(NumberPanel(app, text("form.$field"), "", app.profile.form[field], digits = 7, isWhole = false) { typed ->
            app.profile.form[field] = typed
            app.save()
            savedFor = SAVED_SECONDS
            rebuild()
        })
    }

    override fun update(seconds: Float) {
        savedFor = (savedFor - seconds).coerceAtLeast(0f)
    }

    override fun touch(kind: Touch, x: Int, y: Int) = scroll.touch(kind, y)

    override fun paint(raster: Raster) {
        raster.fill(Palette.INK)
        raster.ditherRect(0, 0, raster.width, raster.height, Palette.RUST, 5)
        raster.fillRect(left + 4, 10, width, view.height - 12, Palette.INK)
        raster.fillRect(left, 6, width, view.height - 12, Palette.CREAM)
        raster.window(left, 6, width, view.height - 12)
        page.draw(raster, 12, 12 - scroll.offset, Palette.INK)
        for (index in labels.indices) labels[index].draw(raster, 12, fieldY(index) - 6 + (TOUCH - labels[index].height) / 2, Palette.INK)
        raster.fullWindow()
        if (savedFor > 0f) Font.SMALL.draw(raster, text("form.saved"), left + 12, view.height - 26, Palette.RUST)
        scroll.drawBar(raster, view.width - view.safeRight - 9, 8, view.height - 16)
    }

    private companion object {
        const val SAVED_SECONDS = 2f
    }
}
