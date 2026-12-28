package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.issue.IssueKind
import io.github.gaab7564.noisefloor.core.issue.IssueReport
import io.github.gaab7564.noisefloor.core.issue.IssueTopic
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Paragraph
import io.github.gaab7564.noisefloor.ui.Screen
import io.github.gaab7564.noisefloor.ui.Skin
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.Touch
import io.github.gaab7564.noisefloor.ui.audio.Effect
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.math.abs

/** A report that is not finished yet. */
class IssueDraft {
    var kind = IssueKind.BUG
    var text = ""

    /** Null until the player says what the report is about. */
    var topic: IssueTopic? = null

    private var sentText = ""
    private var sentTopic: IssueTopic? = null

    val canRestore: Boolean get() = text.isEmpty() && sentText.isNotEmpty()

    /** Makes room for the next report. The browser does not say how it ended, so this one can still be called back. */
    fun clear() {
        sentText = text
        sentTopic = topic
        text = ""
        topic = null
    }

    fun restore() {
        text = sentText
        topic = sentTopic
    }
}

/**
 * Prepares a bug report or a suggestion. All that will leave the game is on the screen, and it leaves only
 * through the browser or the clipboard, when the player says so.
 */
class IssueScreen(app: App) : Screen(app) {
    private val draft = app.issue
    private lateinit var report: IssueReport

    /** On the left what the player wrote, on the right what the game adds. They scroll together. */
    private lateinit var words: Paragraph
    private lateinit var details: Paragraph
    private lateinit var heading: Paragraph
    private lateinit var advice: Paragraph
    private val scroll = Scroll()

    private var message = ""
    private var messageFor = 0f
    private var touchedX = 0
    private var touchedY = 0

    private val left get() = view.safeLeft + 12
    private val right get() = view.width - view.safeRight - 12
    private val fieldWidth get() = right - left - DETAILS - 12
    private val buttonsY get() = view.height - TOUCH - 6
    private val adviceY get() = buttonsY - 5 - advice.height
    private val bodyHeight get() = adviceY - 5 - TOP

    override fun layout() {
        report = IssueReport(draft.kind, draft.topic ?: IssueTopic.GAME, draft.text, app.platform.phone, app.profile)
        val kind = draft.kind.name.lowercase()
        words = Paragraph(report.text.ifEmpty { text("issue.empty.$kind") }, Font.SMALL, fieldWidth - 2 * PADDING)
        heading = Paragraph(report.title, Font.SMALL, DETAILS)
        details = Paragraph(report.details, Font.SMALL, DETAILS)
        advice = Paragraph(message.ifEmpty { text(if (report.isCut) "issue.cut" else "issue.warning") }, Font.SMALL, right - left)
        scroll.resize(content = maxOf(words.height, heading.height + details.height) + 2 * PADDING, window = bodyHeight)

        IssueKind.entries.forEachIndexed { index, option ->
            val x = right - (IssueKind.entries.size - index) * (KIND + 4) + 4
            val label = text("issue.${option.name.lowercase()}")
            buttons += Button(x, 4, KIND, TOUCH, label, skin = Skins.TAPE, isSelected = { draft.kind == option }) {
                draft.kind = option
                rebuild()
            }
        }

        val kinds = right - IssueKind.entries.size * (KIND + 4)
        buttons += Button(kinds - TOPIC, 4, TOPIC, TOUCH, text("issue.topic"), skin = Skins.TAPE) { chooseTopic {} }

        val width = (right - left + 4) / 4 - 4
        fun action(index: Int, key: String, skin: Skin, needsText: Boolean = false, action: () -> Unit) {
            val x = left + index * (width + 4)
            buttons += Button(x, buttonsY, width, TOUCH, text(key), skin = skin, isEnabled = { !needsText || report.text.isNotEmpty() }, action = action)
        }
        action(0, "common.back", Skins.TAPE) { app.close() }
        action(1, "issue.write", if (report.text.isEmpty()) Skins.MAIN else Skins.TAPE, action = ::write)
        if (draft.canRestore) action(2, "issue.restore", Skins.TAPE, action = ::restore) else action(2, "issue.copy", Skins.TAPE, needsText = true, action = ::copy)
        action(3, "issue.send", Skins.MAIN, needsText = true, action = ::send)
    }

    private fun write() {
        val question = text("issue.ask.${draft.kind.name.lowercase()}")
        app.open(
            WritingScreen(app, question, report.text, IssueReport.MAX_LENGTH, IssueReport::fits) { typed ->
                draft.text = typed.trim()
                scroll.toStart()
                say("")
            },
        )
    }

    /** Asks what the report is about, then goes on. */
    private fun chooseTopic(next: () -> Unit) = app.open(
        TopicPanel(app, draft.topic) {
            draft.topic = it
            rebuild()
            next()
        },
    )

    private fun restore() {
        draft.restore()
        say("")
    }

    private fun copy() {
        app.platform.copy(report.plainText)
        say(app.texts.format("issue.copied", IssueReport.ISSUES))
    }

    private fun send() {
        if (draft.topic == null) return chooseTopic(::send)
        if (app.platform.openBrowser(report.address)) {
            draft.clear()
            scroll.toStart()
            say(text("issue.sent"))
        } else {
            app.play(Effect.REFUSE)
            say(app.texts.format("issue.noBrowser", IssueReport.ISSUES))
        }
    }

    /** Takes the place of the warning for a while. */
    private fun say(words: String) {
        message = words
        messageFor = MESSAGE_SECONDS
        rebuild()
    }

    override fun update(seconds: Float) {
        if (message.isEmpty()) return
        messageFor -= seconds
        if (messageFor <= 0f) say("")
    }

    /** A tap on the text is another way to write; dragging scrolls. */
    override fun touch(kind: Touch, x: Int, y: Int) {
        if (kind == Touch.DOWN) {
            touchedX = x
            touchedY = y
        }
        scroll.touch(kind, y)
        val isTap = abs(x - touchedX) <= TAP_SLOP && abs(y - touchedY) <= TAP_SLOP
        if (kind == Touch.UP && isTap && x in left until left + fieldWidth && y in TOP until TOP + bodyHeight) write()
    }

    override fun paint(raster: Raster) {
        raster.fill(Palette.INK)
        raster.ditherRect(0, 0, raster.width, raster.height, Palette.NIGHT, 6)
        Font.STORY_BOLD.draw(raster, text("issue.title"), left, 14, Palette.LAMP)

        raster.fillRect(left, TOP, fieldWidth, bodyHeight, Palette.INK)
        raster.window(left, TOP, right - left, bodyHeight)
        val y = PADDING - scroll.offset
        words.draw(raster, PADDING, y, if (report.text.isEmpty()) Palette.HAZE else Palette.CREAM)
        heading.draw(raster, fieldWidth + 12, y, Palette.LAMP)
        details.draw(raster, fieldWidth + 12, y + heading.height, Palette.MIST)
        raster.fullWindow()
        raster.frame(left, TOP, fieldWidth, bodyHeight, Palette.DUSK)
        scroll.drawBar(raster, right + 5, TOP, bodyHeight)

        advice.draw(raster, left, adviceY, if (message.isEmpty()) Palette.MIST else Palette.SODIUM)
    }

    private companion object {
        const val TOP = 42
        const val PADDING = 6

        /** Width of what the game adds: 26 characters. */
        const val DETAILS = 156

        /** Width of the buttons that choose the kind of report. */
        const val KIND = 92

        /** Width of the button that chooses the topic. */
        const val TOPIC = 74
        const val TAP_SLOP = 6
        const val MESSAGE_SECONDS = 10f
    }
}
