package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.issue.IssueTopic
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Screen
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/** Asks what a report is about. */
class TopicPanel(app: App, private val chosen: IssueTopic?, private val onChoice: (IssueTopic) -> Unit) : Screen(app) {
    private val topics = IssueTopic.all(app.profile)

    override val isPanel get() = true

    private val width get() = minOf(COLUMNS * 120, view.safeWidth - 8)
    private val left get() = view.safeLeft + (view.safeWidth - width) / 2
    private val rows get() = (topics.size + COLUMNS - 1) / COLUMNS
    private val height get() = TITLE + rows * TOUCH + 6
    private val top get() = (view.height - height) / 2

    override fun layout() {
        val column = (width - 8) / COLUMNS
        topics.forEachIndexed { index, topic ->
            val x = left + 4 + index % COLUMNS * column
            val y = top + TITLE + index / COLUMNS * TOUCH
            val label = if (topic.mission > 0) app.texts.format("common.mission", topic.mission) else text("issue.topic.${topic.name}")
            val isChosen = topic.title == chosen?.title
            buttons += Button(x, y, column, TOUCH, label, skin = Skins.TAPE, isSelected = { isChosen }) {
                app.close()
                onChoice(topic)
            }
        }
    }

    override fun paint(raster: Raster) {
        raster.shadeRect(0, 0, raster.width, raster.height, Palette.INK, 150)
        raster.fillRect(left, top, width, height, Palette.INK)
        raster.frame(left, top, width, height, Palette.SODIUM)
        Font.STORY.draw(raster, text("issue.topic.ask"), left + 10, top + 6, Palette.CREAM)
    }

    private companion object {
        const val COLUMNS = 4
        const val TITLE = 28
    }
}
