package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.RunLog
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Pulse
import io.github.gaab7564.noisefloor.ui.Screen
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.audio.Effect
import io.github.gaab7564.noisefloor.ui.audio.Track
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import io.github.gaab7564.noisefloor.ui.gfx.Segments
import io.github.gaab7564.noisefloor.ui.scene.Stage
import io.github.gaab7564.noisefloor.ui.scene.Tape
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Plays back a committed plan: the tape on the left, the oscilloscope on the right. Nothing can be changed
 * any more, so the screen has a single job, which is to make the player hold their breath.
 */
class RunScreen(app: App, private val log: RunLog) : Screen(app) {
    private val playback = Playback(log)
    private val scopes = playback.channels.map { Scope(it) }

    private lateinit var stage: Stage
    private var now = 0f
    private var speed = 1

    /** 1 while a moment is watched in slow motion. */
    private var zoom = 0f
    private var focus = 0
    private var tension = 0f
    private var endedFor = -1f
    private val clockText = StringBuilder()
    private var scopesRight = 0
    private var readoutRight = 0

    private val tapeWidth get() = view.tapeWidth
    private val panelLeft get() = tapeWidth + 1
    private val hasEnded get() = endedFor >= 0f

    override fun layout() {
        app.music(Track.RUN)
        stage = Stage(log.mission, tapeWidth, view.height)
        val y = view.height - TOUCH - 2
        scopesRight = view.rightFor(0, y - 2 - READOUT)
        readoutRight = view.rightFor(y - 2 - READOUT, READOUT)
        val width = view.rightFor(y, TOUCH) - panelLeft
        if (hasEnded) {
            buttons += Button(panelLeft, y, width, TOUCH, text("common.next"), skin = Skins.MAIN) { app.show(ReportScreen(app, log)) }
            return
        }
        SPEEDS.forEachIndexed { index, factor ->
            buttons += Button(panelLeft + index * width / 3, y, width / 3, TOUCH, "$factor×", skin = Skins.TAPE, isSelected = { speed == factor }) {
                speed = factor
            }
        }
    }

    override fun back(): Boolean {
        app.title()
        return true
    }

    override fun update(seconds: Float) {
        if (hasEnded) {
            endedFor += seconds
            settle(seconds, if (log.succeeded) 0f else 0.5f)
            return
        }
        val moment = playback.momentBetween(now - 0.7f, now + 0.8f + 0.7f * speed)
        if (moment != null) focus = moment.channel
        zoom += ((if (moment != null) 1f else 0f) - zoom) * (seconds * 5f).coerceAtMost(1f)

        val before = now
        now = (now + seconds * (speed + (SLOW - speed) * zoom)).coerceAtMost(playback.end)
        footsteps(before)
        if (log.succeeded && playback.momentBetween(before, now) != null) app.play(Effect.GRAZE)

        val ahead = playback.nearest(now + 0.6f)
        settle(seconds, playback.channels[ahead].closeness(now + 0.6f))
        if (now >= playback.end) finish()
    }

    private fun settle(seconds: Float, wanted: Float) {
        tension += (wanted - tension) * (seconds * 3f).coerceAtMost(1f)
        app.mixer.tension = tension
    }

    private fun footsteps(before: Float) {
        val act = log.strides.getOrNull(now.toInt())?.act ?: return
        val perSecond = if (act == Act.RUN) 4 else if (act == Act.WALK) 2 else return
        if (floor(before * perSecond) != floor(now * perSecond)) app.play(Effect.STEP)
    }

    private fun finish() {
        endedFor = 0f
        if (log.succeeded) app.play(Effect.SUCCESS) else {
            app.play(Effect.ALARM)
            app.platform.vibrate(Pulse.ALARM)
        }
        rebuild()
    }

    override fun paint(raster: Raster) {
        raster.fill(Palette.INK)
        paintTape(raster)
        paintPanel(raster)
    }

    private fun paintTape(raster: Raster) {
        val calm = app.profile.settings.calmEffects
        raster.window(0, 0, tapeWidth, view.height)
        stage.draw(raster, playback, now, app.clock, if (calm) 0f else tension)
        if (hasEnded && !log.succeeded) paintAlarm(raster, calm)
        raster.fullWindow()
        Tape.wear(raster, 0, 0, tapeWidth, view.height, app.clock, calm)

        val x = view.leftFor(8, Font.SMALL.height) + 10
        Font.SMALL.draw(raster, if (hasEnded) "■" else if (zoom > 0.5f) "½" else "▶", x, 8, Palette.CREAM)
        clockText.setLength(0)
        StoryScreen.appendClock(clockText, now)
        Font.SMALL.draw(raster, clockText, x + 12, 8, Palette.CREAM)
        if (hasEnded) {
            val title = text(if (log.succeeded) "run.done" else "run.alarm")
            val width = Font.LARGE.width(title) + 24
            raster.fillRect((tapeWidth - width) / 2, view.height - 46, width, 28, Palette.INK)
            Font.LARGE.drawCentered(raster, title, 0, view.height - 42, tapeWidth, if (log.succeeded) Palette.GLOW else Palette.SODIUM)
        }
    }

    /** A red glow that comes and goes slowly: never a flash. */
    private fun paintAlarm(raster: Raster, calm: Boolean) {
        val strength = if (calm) 0.5f else 0.5f + 0.35f * sin(endedFor * 4f)
        raster.shadeRect(0, 0, tapeWidth, view.height, Palette.ALARM, (strength * 110).toInt())
    }

    private fun paintPanel(raster: Raster) {
        val x = panelLeft
        val bottom = view.height - TOUCH - 4
        val scopesBottom = bottom - READOUT
        val width = scopesRight - x

        // The channel in focus takes most of the room while the others shrink.
        val total = scopes.size + 2 * zoom
        var top = 0f
        for (index in scopes.indices) {
            val share = if (index == focus) 1 + 2 * zoom else 1f
            val height = scopesBottom * share / total
            scopes[index].draw(
                raster, x, top.roundToInt(), width, (top + height).roundToInt() - top.roundToInt() - 1,
                now, if (index == focus) zoom else 0f, app.clock,
            )
            top += height
        }
        paintReadout(raster, x, scopesBottom, readoutRight - x)
    }

    private fun paintReadout(raster: Raster, x: Int, y: Int, width: Int) {
        val channel = playback.channels[if (zoom > 0.5f) focus else playback.nearest(now)]
        val margin = channel.margin(now)
        val meter = channel.meter
        val isHeard = margin < meter.span
        val color = if (margin <= 0.0) Palette.ALARM else if (margin < meter.near) Palette.SODIUM else Palette.GLOW
        raster.fillRect(x, y, width, READOUT, Palette.INK)
        Font.TINY.draw(raster, text(if (!isHeard) "run.quiet" else if (margin <= 0.0) "run.above" else "run.below"), x + 4, y + 4, Palette.MIST)
        val shift = if (meter.decimals == 0) 1 else if (meter.decimals == 1) 10 else 100
        val digits = if (isHeard) abs(margin * shift).roundToInt() else Int.MAX_VALUE
        val right = x + width - 40
        Segments.draw(raster, digits, meter.decimals, right, y + 16, 16, 28, color, Palette.NIGHT, app.texts.language.decimalSeparator == ',')
        Font.SMALL.draw(raster, meter.unit, right + 6, y + 31, Palette.MIST)
        Font.SMALL.draw(raster, channel.id, right + 6, y + 16, if (isHeard) color else Palette.MOSS)
    }

    private companion object {
        val SPEEDS = listOf(1, 2, 4)

        /** Speed of slow motion, whatever speed was chosen. */
        const val SLOW = 0.3f

        /** Height of the large digits and their caption. */
        const val READOUT = 50
    }
}
