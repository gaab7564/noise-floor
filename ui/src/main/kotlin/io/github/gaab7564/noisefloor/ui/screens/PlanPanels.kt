package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.physics.Acoustics
import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.Suit
import io.github.gaab7564.noisefloor.core.story.Folder
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Paragraph
import io.github.gaab7564.noisefloor.ui.Screen
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/** A window in the middle of the screen with a title and a CLOSE button. */
abstract class CardPanel(app: App, private val titleKey: String, private val wanted: Int) : Screen(app) {
    override val isPanel get() = true

    protected val cardWidth get() = minOf(wanted, view.safeWidth - 12)
    protected val cardLeft get() = view.safeLeft + (view.safeWidth - cardWidth) / 2

    /** Height without the title and the button. */
    protected abstract val bodyHeight: Int

    /** Tallest body that fits the screen. */
    protected val roomForBody get() = view.height - 4 - AROUND_BODY

    private val cardHeight get() = (bodyHeight + AROUND_BODY).coerceAtMost(view.height - 4)
    private val cardTop get() = (view.height - cardHeight) / 2
    protected val bodyTop get() = cardTop + 26
    protected val buttonY get() = cardTop + cardHeight - TOUCH - 6

    override fun layout() {
        build()
        buttons += Button(cardLeft + cardWidth - 96, buttonY, 90, TOUCH, text("common.close"), skin = Skins.MAIN) { app.close() }
    }

    /** Prepares the content; called before the card is measured. */
    protected abstract fun build()

    protected abstract fun paintBody(raster: Raster)

    override fun paint(raster: Raster) {
        raster.shadeRect(0, 0, raster.width, raster.height, Palette.INK, 140)
        raster.fillRect(cardLeft, cardTop, cardWidth, cardHeight, Palette.INK)
        raster.frame(cardLeft, cardTop, cardWidth, cardHeight, Palette.AURORA)
        raster.fillRect(cardLeft, cardTop, cardWidth, 20, Palette.PINE)
        Font.STORY_BOLD.draw(raster, text(titleKey), cardLeft + 8, cardTop + 3, Palette.GLOW)
        paintBody(raster)
    }

    private companion object {
        /** Height of the title and of the button. */
        const val AROUND_BODY = 28 + TOUCH + 10
    }
}

/** How loud, how fast and how hungry each action is. */
class SuitPanel(app: App, private val mission: Mission) : CardPanel(app, "suit.title", 400) {
    private lateinit var caption: Paragraph
    private lateinit var rows: List<List<String>>

    /** What the thermal cameras look at. It matters from the second mission on. */
    private var shell = ""
    private var columns = IntArray(0)

    private val shellHeight get() = if (shell.isEmpty()) 0 else 16

    override val bodyHeight get() = 18 + rows.size * 15 + shellHeight + 8 + caption.height + 4

    override fun build() {
        columns = intArrayOf(10, cardWidth * 30 / 100, cardWidth * 58 / 100, cardWidth * 72 / 100)
        caption = Paragraph(text("suit.caption"), Font.SMALL, cardWidth - 20)
        shell = if (mission.number == 1) "" else {
            app.texts.format("suit.shell", app.texts.number(Suit.CAPACITY, 0), app.texts.number(Suit.TIME_CONSTANT, 0))
        }
        rows = Act.entries.filter { it in mission.acts }.map { act ->
            listOf(
                text("act.${act.name.lowercase()}"),
                if (act.sound == Acoustics.SILENT) text("read.silent") else app.texts.number(act.sound, 0),
                app.texts.number(act.draw.toDouble(), 0),
                if (act.isPace) text("suit.speed.${act.name.lowercase()}") else "",
            )
        }
    }

    override fun paintBody(raster: Raster) {
        for (column in columns.indices) {
            Font.SMALL.draw(raster, text(HEADINGS[column]), cardLeft + columns[column], bodyTop, Palette.AURORA)
        }
        raster.horizontal(cardLeft + 8, bodyTop + 15, cardWidth - 16, Palette.MOSS)
        for (index in rows.indices) {
            for (column in columns.indices) {
                Font.SMALL.draw(raster, rows[index][column], cardLeft + columns[column], bodyTop + 19 + index * 15, if (column == 0) Palette.LAMP else Palette.CREAM)
            }
        }
        val below = bodyTop + 24 + rows.size * 15
        Font.SMALL.draw(raster, shell, cardLeft + 10, below, Palette.CREAM)
        caption.draw(raster, cardLeft + 10, below + shellHeight, Palette.MIST)
    }

    private companion object {
        val HEADINGS = listOf("suit.act", "suit.sound", "suit.power", "suit.speed")
    }
}

/** Hints, one at a time and only on request. */
class HintPanel(app: App, private val mission: Mission) : CardPanel(app, "hint.title", 440) {
    private var hints: List<Paragraph> = emptyList()

    override var bodyHeight = 0
        private set

    override fun build() {
        val shown = app.profile.hints
        hints = if (shown == 0) listOf(Paragraph(text("hint.none"), Font.SMALL, cardWidth - 24, leading = 1)) else {
            (1..shown).map { Paragraph("$it. " + text("mission.${mission.number}.hint.$it"), Font.SMALL, cardWidth - 24, leading = 1) }
        }
        bodyHeight = maxOf(60, hints.sumOf { it.height + 10 })
        if (shown < LEVELS) {
            buttons += Button(cardLeft + 6, buttonY, cardWidth - 110, TOUCH, app.texts.format("hint.next", shown + 1, LEVELS)) {
                app.profile.hints++
                app.save()
                rebuild()
            }
        }
    }

    override fun paintBody(raster: Raster) {
        var y = bodyTop + 4
        for (index in hints.indices) {
            hints[index].draw(raster, cardLeft + 12, y, Palette.CREAM)
            y += hints[index].height + 10
        }
    }

    private companion object {
        const val LEVELS = 3
    }
}

/** Pause menu of the planning screen. */
class MenuPanel(app: App, private val mission: Mission, private val onClear: () -> Unit) : CardPanel(app, "menu.title", 330) {
    private var rows = 0

    /** The last row shares its line with the button that closes the card. */
    override val bodyHeight get() = rows * (TOUCH + 4) - (if (entryCount % 2 == 1) TOUCH else 0)

    private var entryCount = 0

    override fun build() {
        val entries = listOfNotNull(
            "menu.hint" to { app.open(HintPanel(app, mission)) },
            "menu.logic" to { app.open(LogicPanel(app, mission)) },
            if (mission.number >= Folder.FIRST) "menu.folder" to { app.open(FolderScreen(app)) } else null,
            "menu.clear" to {
                app.close()
                onClear()
            },
            "menu.settings" to { app.open(SettingsScreen(app)) },
            "menu.quit" to { app.title() },
        )
        entryCount = entries.size
        rows = (entryCount + 1) / 2
        val width = (cardWidth - 16) / 2
        entries.forEachIndexed { index, (key, action) ->
            buttons += Button(
                cardLeft + 6 + index % 2 * (width + 4), bodyTop + index / 2 * (TOUCH + 4), width, TOUCH, text(key), action = action,
            )
        }
    }

    override fun paintBody(raster: Raster) = Unit
}
