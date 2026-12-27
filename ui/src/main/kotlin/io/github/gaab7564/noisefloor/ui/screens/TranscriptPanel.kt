package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.story.Line
import io.github.gaab7564.noisefloor.core.story.Speaker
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

/** Everything said so far in the current scene. It opens at the end and scrolls by dragging. */
class TranscriptPanel(app: App, private val lines: List<Line>) : Screen(app) {
    private class Entry(val name: String, val color: Int, val words: Paragraph, val y: Int)

    private val entries = ArrayList<Entry>()
    private val scroll = Scroll()

    override fun layout() {
        entries.clear()
        val width = view.safeWidth - 110
        var y = 0
        for (line in lines) {
            val color = if (line.speaker == Speaker.YLVA) Palette.SODIUM else Palette.AURORA
            val words = Paragraph(StoryScreen.spoken(app, line), Font.SMALL, width)
            entries += Entry(text(line.speaker.key), color, words, y)
            y += words.height + 8
        }
        scroll.resize(content = y, window = view.height - TOP - 6)
        scroll.toEnd()
        buttons += Button(view.width - view.safeRight - 88, 4, 80, TOUCH, text("common.close"), skin = Skins.TAPE) { app.close() }
    }

    override fun touch(kind: Touch, x: Int, y: Int) = scroll.touch(kind, y)

    override fun paint(raster: Raster) {
        raster.fill(Palette.INK)
        val left = view.safeLeft + 12
        Font.STORY_BOLD.draw(raster, text("story.log.title"), left, 14, Palette.LAMP)
        raster.window(0, TOP, view.width, view.height - TOP - 6)
        for (index in entries.indices) {
            val entry = entries[index]
            val y = entry.y - scroll.offset
            Font.SMALL.draw(raster, entry.name, left, y, entry.color)
            entry.words.draw(raster, left + 48, y, Palette.CREAM)
        }
        raster.fullWindow()
        scroll.drawBar(raster, view.width - view.safeRight - 6, TOP, view.height - TOP - 6)
    }

    private companion object {
        const val TOP = 42
    }
}
