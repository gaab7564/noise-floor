package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.physics.Daylight
import io.github.gaab7564.noisefloor.core.story.Ending
import io.github.gaab7564.noisefloor.core.story.Line
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Paragraph
import io.github.gaab7564.noisefloor.ui.Screen
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.Touch
import io.github.gaab7564.noisefloor.ui.audio.Effect
import io.github.gaab7564.noisefloor.ui.audio.Track
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Icons
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import io.github.gaab7564.noisefloor.ui.paragraphs
import io.github.gaab7564.noisefloor.ui.scene.FinaleOpening
import io.github.gaab7564.noisefloor.ui.scene.FinaleClosing
import io.github.gaab7564.noisefloor.ui.scene.Tape

/**
 * The last recording. It has four parts: the ground, the flight, the light and a last page. The first and
 * the third wait for the player, the flight also needs its time.
 */
class FinaleScreen(app: App) : Screen(app) {
    private enum class Part { GROUND, FLIGHT, LIGHT, PAGE }

    private val ending = Ending.of(app.profile)
    private val minute = app.profile.launchMinute.toDouble()

    /** One of the answers decides whether the instruments stay on. */
    private val hasNumbers = app.profile.answers["end"] != 1

    private var part = Part.GROUND
    private var index = 0

    /** Seconds since the part began. */
    private var elapsed = 0f
    private var shown = 0f

    private lateinit var opening: FinaleOpening
    private lateinit var closing: FinaleClosing
    private lateinit var instruments: Instruments
    private var pieces: List<Paragraph> = emptyList()
    private var piece = 0
    private var credits: List<String> = emptyList()

    private val lines: List<Line>
        get() = when (part) {
            Part.GROUND -> ending.before
            Part.FLIGHT -> ending.flight
            else -> listOf(ending.close)
        }

    private val words get() = pieces[piece]
    private val isTyped get() = shown >= words.text.length
    private val textWidth get() = subtitleRight - subtitleLeft - 2 * MARGIN - BACK - BUTTON - 28

    // The box of the words, and where the camera leaves room for it.
    private val subtitleHeight get() = LINES * Font.STORY.height + 24
    private val subtitleTop get() = view.height - subtitleHeight - 6
    private val subtitleLeft get() = view.leftFor(subtitleTop, subtitleHeight + 6)
    private val subtitleRight get() = view.rightFor(subtitleTop, subtitleHeight + 6)

    override fun layout() {
        app.music(if (part == Part.GROUND) Track.STORY else Track.TITLE)
        opening = FinaleOpening(view.width, view.height, Daylight.height(minute))
        closing = FinaleClosing(view.width, view.height, ending.isLeaving)
        instruments = Instruments(app, minute, ending.isLeaving)
        val right = subtitleRight - 8
        if (part == Part.PAGE) {
            credits = listOf(app.texts.format("finale.plan", app.profile.callsign), text("finale.credits"))
            buttons += Button(right - 130, view.height - TOUCH - 10, 130, TOUCH, text("menu.quit"), skin = Skins.TAPE) { app.finish() }
            return
        }
        val y = view.height - TOUCH - 12
        buttons += Button(right - BUTTON, y, BUTTON, TOUCH, text("common.next"), skin = Skins.TAPE) { next() }
        buttons += Button(right - BUTTON - BACK - 4, y, BACK, TOUCH, "", Icons.LEFT, Skins.TAPE, isEnabled = { index > 0 || piece > 0 }) { previous() }
        buttons += Button(view.rightFor(0, TOUCH + 12) - 8 - BUTTON, 8, BUTTON, TOUCH, text("menu.quit"), skin = Skins.TAPE) { app.title() }
        prepare()
    }

    private fun prepare() {
        pieces = paragraphs(StoryScreen.spoken(app, lines[index]), Font.STORY, textWidth, LINES)
        piece = piece.coerceAtMost(pieces.size - 1)
    }

    override fun update(seconds: Float) {
        elapsed += seconds
        if (part == Part.PAGE) return
        shown += seconds * (14f + app.profile.settings.textSpeed * 7f)
    }

    override fun touch(kind: Touch, x: Int, y: Int) {
        if (kind == Touch.UP && part != Part.PAGE) next()
    }

    private fun next() {
        when {
            !isTyped -> shown = words.text.length.toFloat()
            piece < pieces.size - 1 -> say(index, piece + 1)
            index < lines.size - 1 -> say(index + 1, 0)
            part != Part.FLIGHT || elapsed >= FLIGHT_SECONDS -> advance()
        }
    }

    /** Only within the current part: the pictures go forward. */
    private fun previous() {
        if (piece > 0) piece-- else {
            say(index - 1, 0)
            piece = pieces.size - 1
        }
        shown = words.text.length.toFloat()
    }

    private fun say(line: Int, from: Int) {
        index = line
        piece = from
        shown = 0f
        prepare()
    }

    private fun advance() {
        part = Part.entries[part.ordinal + 1]
        if (part == Part.FLIGHT) app.play(Effect.LAUNCH)
        elapsed = 0f
        index = 0
        piece = 0
        shown = 0f
        rebuild()
    }

    override fun back(): Boolean {
        app.title()
        return true
    }

    private val instrumentsLeft get() = view.leftFor(0, INSTRUMENTS) + 10

    override fun paint(raster: Raster) {
        when (part) {
            Part.GROUND -> opening.ground(raster, app.clock)
            Part.FLIGHT -> opening.flight(raster, elapsed / FLIGHT_SECONDS, app.clock)
            else -> closing.draw(raster, if (part == Part.PAGE) 1f else (elapsed / LIGHT_SECONDS).coerceAtMost(1f), app.clock)
        }
        Tape.wear(raster, 0, 0, raster.width, raster.height, app.clock, app.profile.settings.calmEffects)
        if (part == Part.PAGE) {
            lastPage(raster)
            return
        }
        if (hasNumbers) instruments.draw(raster, instrumentsLeft, 10, part.ordinal, elapsed, FLIGHT_SECONDS)
        subtitle(raster)
    }

    private fun subtitle(raster: Raster) {
        val height = subtitleHeight
        val top = subtitleTop
        val left = subtitleLeft + 6
        val color = StoryScreen.colorOf(lines[index].speaker)
        raster.shadeRect(left, top, subtitleRight - left - 4, height, Palette.INK, 200)
        raster.fillRect(left, top, 3, height, color)
        Font.SMALL.draw(raster, text(lines[index].speaker.key), left + 10, top + 4, color)
        words.draw(raster, left + 10, top + 19, Palette.CREAM, shown.toInt())
    }

    private fun lastPage(raster: Raster) {
        // High in the sky, away from what is happening on the horizon.
        val top = 6
        raster.shadeRect(0, top, raster.width, 86, Palette.INK, 170)
        Font.LARGE.drawCentered(raster, text("finale.end"), 0, top + 12, raster.width, Palette.LAMP)
        for (row in credits.indices) Font.SMALL.drawCentered(raster, credits[row], 0, top + 46 + row * 16, raster.width, Palette.CREAM)
    }

    private companion object {
        const val MARGIN = 14
        const val LINES = 3

        /** Rows for the numbers of the flight. */
        const val INSTRUMENTS = 100

        /** Widths of the buttons. */
        const val BUTTON = 84
        const val BACK = 40

        const val FLIGHT_SECONDS = 14f
        const val LIGHT_SECONDS = 9f
    }
}
