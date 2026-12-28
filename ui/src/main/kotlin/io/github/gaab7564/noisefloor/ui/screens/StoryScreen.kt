package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.story.Line
import io.github.gaab7564.noisefloor.core.story.Question
import io.github.gaab7564.noisefloor.core.story.Scene
import io.github.gaab7564.noisefloor.core.story.Speaker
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
import io.github.gaab7564.noisefloor.ui.scene.ShotPainter
import io.github.gaab7564.noisefloor.ui.scene.Tape
import kotlin.math.ceil

/** A recorded conversation: the tape on the left, its label and the controls on the right. */
class StoryScreen(app: App, private val scene: Scene) : Screen(app) {
    private var lines = scene.lines(app.profile)
    private var index = app.profile.line.coerceIn(0, lines.size - 1)
    private var shown = 0f
    private var elapsed = 0f
    private var lastClick = 0

    private lateinit var painter: ShotPainter

    /** The current line, in pieces short enough for the box; most lines need only one. */
    private lateinit var pieces: List<Paragraph>
    private var piece = 0
    private lateinit var place: Paragraph
    private var speakerName = ""
    private var subtitleTop = 0
    private var subtitleLeft = 0

    private val line: Line get() = lines[index]
    private val tapeWidth get() = view.tapeWidth
    private val words get() = pieces[piece]
    private val isComplete get() = shown >= words.text.length

    override fun layout() {
        app.music(Track.STORY)
        painter = ShotPainter(tapeWidth, view.height)
        val x = tapeWidth + 6
        val last = view.height - 8 - TOUCH
        val middle = last - TOUCH - 6
        val first = middle - TOUCH - 6
        val width = view.rightFor(first, view.height - first) - x - 6
        buttons += Button(x, last, BACK, TOUCH, "", Icons.LEFT, Skins.TAPE, isEnabled = { index > 0 || piece > 0 }) { previous() }
        buttons += Button(x + BACK + 4, last, width - BACK - 4, TOUCH, text("common.next"), skin = Skins.MAIN) { next() }
        val half = (width - 4) / 2
        buttons += Button(x, middle, half, TOUCH, text("story.log"), skin = Skins.TAPE) {
            app.open(TranscriptPanel(app, lines.subList(0, index + 1)))
        }
        buttons += Button(x + half + 4, middle, width - half - 4, TOUCH, text("story.skip"), skin = Skins.TAPE) { skip() }
        buttons += Button(x, first, width, TOUCH, text("menu.quit"), skin = Skins.TAPE) { app.title() }
        prepare()
    }

    private fun prepare() {
        val height = LINES * Font.STORY.height + 24
        subtitleTop = view.height - height - 6
        subtitleLeft = view.leftFor(subtitleTop, height) + 6
        pieces = paragraphs(spoken(app, line), Font.STORY, tapeWidth - 2 * MARGIN + 6 - subtitleLeft, LINES)
        piece = piece.coerceAtMost(pieces.size - 1)
        place = Paragraph(text(line.shot.place), Font.SMALL, view.rightFor(0, LABEL) - tapeWidth - 12)
        speakerName = text(line.speaker.key)
    }

    override fun update(seconds: Float) {
        elapsed += seconds
        if (isComplete) return
        shown += seconds * (14f + app.profile.settings.textSpeed * 7f)
        if (shown.toInt() / 3 != lastClick) {
            lastClick = shown.toInt() / 3
            app.play(Effect.TYPE)
        }
    }

    override fun touch(kind: Touch, x: Int, y: Int) {
        if (kind == Touch.UP && x < tapeWidth) next()
    }

    private fun next() {
        if (!isComplete) {
            shown = words.text.length.toFloat()
            return
        }
        if (piece < pieces.size - 1) {
            piece++
            startTyping()
            return
        }
        val question = scene.pendingQuestion(app.profile)
        when {
            line.key == scene.callsignAfter && app.profile.needsCallsign -> askCallsign { advance() }
            question != null && isAsking(question) -> ask(question)
            else -> advance()
        }
    }

    /** What was said before, already complete. Answers given in the meantime are not forgotten. */
    private fun previous() {
        if (piece > 0) piece-- else {
            index--
            show()
            piece = pieces.size - 1
        }
        shown = words.text.length.toFloat()
    }

    /** A number that was wrong is asked again by the line that says so. */
    private fun isAsking(question: Question) = line.key == question.after || question.isNumber && index > indexOf(question.after)

    private fun indexOf(key: String) = lines.indexOfFirst { it.key == key }

    private fun ask(question: Question) {
        if (question.isNumber) {
            app.open(NumberPanel(app, text("choice.${question.id}"), "W", "", digits = 6, isWhole = false) { typed ->
                // Only zero is right, so any other number is remembered as something above it.
                answer(question, ceil(parseNumber(typed) ?: 1.0).toInt())
            })
        } else {
            app.open(ChoicePanel(app, spoken(app, line), List(2) { text("choice.${question.id}.$it") }) { answer(question, it) })
        }
    }

    /** What is said next depends on the answer. */
    private fun answer(question: Question, value: Int) {
        app.profile.answer(question, value)
        lines = scene.lines(app.profile)
        index = indexOf(question.after)
        advance()
    }

    private fun advance() {
        if (index == lines.size - 1) {
            app.nextStage()
            return
        }
        index++
        show()
    }

    private fun show() {
        piece = 0
        startTyping()
        app.profile.line = index
        app.save()
        prepare()
    }

    private fun startTyping() {
        shown = 0f
        lastClick = 0
    }

    /** Nothing can be skipped that needs an answer. */
    private fun skip() {
        val question = scene.pendingQuestion(app.profile)
        when {
            scene.callsignAfter != null && app.profile.needsCallsign -> askCallsign { app.nextStage() }
            question != null -> {
                index = maxOf(index, indexOf(question.after))
                show()
                shown = words.text.length.toFloat()
                ask(question)
            }
            else -> app.nextStage()
        }
    }

    private fun askCallsign(then: () -> Unit) {
        val fallback = app.profile.callsign.ifEmpty { text("story.callsign.default") }
        app.open(KeyboardPanel(app, text("story.callsign"), "", maxLength = 10, fallback = fallback) { name ->
            app.profile.sign(name)
            app.save()
            then()
        })
    }

    override fun back(): Boolean {
        app.title()
        return true
    }

    override fun paint(raster: Raster) {
        raster.fill(Palette.INK)
        raster.window(0, 0, tapeWidth, view.height)
        painter.draw(raster, line.shot, app.clock, line.speaker, !isComplete)
        raster.window(0, 0, tapeWidth, view.height)
        Tape.wear(raster, 0, 0, tapeWidth, view.height, app.clock, app.profile.settings.calmEffects)
        subtitle(raster)
        raster.fullWindow()
        label(raster)
    }

    private fun subtitle(raster: Raster) {
        val height = LINES * words.lineHeight + 24
        val top = subtitleTop
        val left = subtitleLeft
        raster.shadeRect(left, top, tapeWidth - left - 6, height, Palette.INK, 214)
        val color = colorOf(line.speaker)
        raster.fillRect(left, top, 3, height, color)
        Font.SMALL.draw(raster, speakerName, left + 10, top + 4, color)
        words.draw(raster, left + 10, top + 19, Palette.CREAM, shown.toInt())
        if (isComplete && elapsed % 1f < 0.6f) Font.SMALL.draw(raster, "▼", tapeWidth - 20, view.height - 22, Palette.LAMP)
    }

    /** What a video recorder would write on the side of the picture. */
    private fun label(raster: Raster) {
        val x = tapeWidth + 8
        raster.vertical(tapeWidth, 0, view.height, Palette.INDIGO)
        Font.SMALL.draw(raster, text(scene.date), x, 10, Palette.LAMP)
        place.draw(raster, x, 28, Palette.MIST)
        val y = 28 + place.height + 12
        if (app.clock % 1.2f < 0.8f) raster.disc(x + 4, y + 5, 3, Palette.ALARM)
        counter.setLength(0)
        appendClock(counter, elapsed)
        Font.SMALL.draw(raster, counter, x + 14, y, Palette.CREAM)
    }

    private val counter = StringBuilder()

    companion object {
        private const val MARGIN = 18
        private const val LINES = 3

        /** Width of the button that goes back by one line. */
        private const val BACK = 40

        /** Rows for the date, the place and the counter. */
        private const val LABEL = 90

        fun colorOf(speaker: Speaker): Int = when (speaker) {
            Speaker.YLVA -> Palette.SODIUM
            Speaker.TOVE -> Palette.AURORA
            Speaker.BRANDT -> Palette.MIST
        }

        fun spoken(app: App, line: Line): String =
            app.texts.format(line.key, app.profile.callsign.ifEmpty { app.texts["story.callsign.default"] })

        /** Minutes, seconds and hundredths, without creating strings. */
        fun appendClock(out: StringBuilder, seconds: Float) {
            val hundredths = (seconds * 100).toInt()
            appendTwo(out, hundredths / 6000 % 100).append(':')
            appendTwo(out, hundredths / 100 % 60).append(':')
            appendTwo(out, hundredths % 100)
        }

        private fun appendTwo(out: StringBuilder, value: Int): StringBuilder =
            out.append('0' + value / 10).append('0' + value % 10)
    }
}
