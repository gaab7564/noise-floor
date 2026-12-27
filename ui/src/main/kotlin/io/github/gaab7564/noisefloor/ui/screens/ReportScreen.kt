package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.RunLog
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Paragraph
import io.github.gaab7564.noisefloor.ui.Screen
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.audio.Track
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/** What happened, in numbers. After a failure it says what was measured, never what to do about it. */
class ReportScreen(app: App, private val log: RunLog) : Screen(app) {
    private class Row(val cells: List<String>, val isHeading: Boolean = false)

    private val mission = log.mission
    private val playback = Playback(log)

    private var rows: List<Row> = emptyList()
    private var notes: List<Paragraph> = emptyList()
    private var scope: Scope? = null
    private lateinit var facts: Paragraph
    private lateinit var comment: Paragraph
    private var habit: Paragraph? = null

    private val left get() = view.safeLeft + 12
    private val right get() = view.width - view.safeRight - 12

    /** The sheet of paper on the right; the numbers take the rest. */
    private val paperWidth get() = (view.safeWidth * 43 / 100).coerceIn(212, 250)
    private val paperTop get() = if (view.height < 260) 6 else 12
    private val paperHeight get() = view.height - 2 * paperTop
    private val columnWidth get() = right - paperWidth - 10 - left

    override fun layout() {
        app.music(Track.STORY)
        app.mixer.tension = 0f
        if (log.succeeded) describeSuccess() else describeFailure()
        val y = view.height - TOUCH - 8
        val half = (columnWidth - 6) / 2
        buttons += Button(left, y, half, TOUCH, text("report.replay"), skin = Skins.TAPE) { app.show(RunScreen(app, log)) }
        buttons += Button(left + half + 6, y, half, TOUCH, text(if (log.succeeded) "report.continue" else "report.retry"), skin = Skins.MAIN) {
            if (log.succeeded) app.nextStage() else app.retry()
        }
    }

    private fun describeSuccess() {
        val par = mission.par
        rows = listOf(
            Row(listOf("", text("report.time"), text("report.energy")), isHeading = true),
            Row(listOf(text("report.yours"), "${log.ticks} s", kilojoules(log.states.last().joules))),
            Row(listOf(text("report.fastest"), "${par.seconds} s", kilojoules(par.joules))),
            Row(listOf(text("report.leanest"), "${par.leanSeconds} s", kilojoules(par.leanJoules))),
        )
        // The most interesting ones are enough: the paper is not endless.
        val burned = if (app.profile.failures > 0) listOf(note(app.texts.format("report.attempts", app.profile.failures))) else emptyList()
        var room = view.height - TOUCH - 12 - notesTop - burned.sumOf { it.height + NOTE_GAP }
        val approaches = mission.sensors.indices.sortedByDescending { nearness(it) }.map { it to note(describeApproach(it)) }.takeWhile { (_, words) ->
            room -= words.height + NOTE_GAP
            room >= 0
        }
        notes = approaches.take(MAX_APPROACHES).sortedBy { it.first }.map { it.second } + burned

        // A sensor that tripped on purpose was not close to its limit: it was over it.
        val silent = mission.sensors.indices.filter { (log.closest(it)?.margin ?: 0.0) > 0.0 }
        val closest = silent.maxByOrNull { nearness(it) }?.let { log.closest(it) }
        val nearness = closest?.let { nearness(it.sensor) } ?: 0f
        val key = "brandt.${mission.number}"
        val distance = if (nearness > 0.87f) "close" else if (nearness > 0.62f) "medium" else "far"
        val measured = closest?.let { "\n" + app.texts.format("brandt.closest", mission.sensors[it.sensor].id, reading(it.sensor, it.margin), it.tick) }
        facts = Paragraph(text("$key.facts") + measured.orEmpty(), Font.SMALL, paperWidth - 24)
        comment = Paragraph(text("$key.$distance"), Font.SMALL, paperWidth - 24)
        val written = facts.height + comment.height
        habit = describeHabit()?.let { Paragraph(it, Font.SMALL, paperWidth - 24) }?.takeIf { written + it.height + PAPER_FIXED <= paperHeight }
    }

    /**
     * One more remark about how the plan was carried out, if something in it stands out. When several things do,
     * different missions pick different ones: whoever always plays in the same way still reads something new.
     */
    private fun describeHabit(): String? {
        if (mission.number == MISSION_WITH_OWN_REMARKS) return null
        val seconds = log.strides.groupingBy { it.act }.eachCount()
        val failures = app.profile.failures
        val habits = listOfNotNull(
            ("fast" to log.ticks).takeIf { log.ticks <= mission.par.seconds },
            ("burned" to failures).takeIf { failures >= 2 },
            ("run" to (seconds[Act.RUN] ?: 0)).takeIf { it.second >= 3 },
            ("wait" to (seconds[Act.WAIT] ?: 0)).takeIf { it.second >= 6 },
            ("creep" to (seconds[Act.CREEP] ?: 0)).takeIf { it.second >= 10 },
        )
        if (habits.isEmpty()) return null
        val (name, number) = habits[mission.number / REMARKS % habits.size]
        return app.texts.format("brandt.habit.$name.${mission.number % REMARKS}", number)
    }

    private fun note(words: String) = Paragraph(words, Font.SMALL, columnWidth)

    private val notesTop get() = 34 + rows.size * ROW + 6

    /** 1 for a sensor that reached its threshold, 0 for one that never came near it. */
    private fun nearness(sensor: Int): Float = log.closest(sensor)?.let { Meter.of(mission.sensors[sensor]).closeness(it.margin) } ?: 0f

    private fun describeApproach(sensor: Int): String {
        val closest = log.closest(sensor)
        val id = mission.sensors[sensor].id
        return when {
            closest == null -> app.texts.format("report.closest.none", id)
            closest.margin <= 0.0 -> app.texts.format("report.closest.tripped", id, (1..log.ticks).count { log.tripped[it - 1][sensor] })
            else -> app.texts.format("report.closest.value", id, reading(sensor, closest.margin), closest.tick)
        }
    }

    /** A value of a sensor with its unit. */
    private fun reading(sensor: Int, value: Double): String {
        val meter = Meter.of(mission.sensors[sensor])
        return app.texts.number(value, meter.decimals) + " " + meter.unit
    }

    private fun describeFailure() {
        val sensor = log.culprits.first()
        rows = listOf(
            Row(listOf(text("report.sensor"), log.culprits.joinToString(" + ") { mission.sensors[it].id })),
            Row(listOf(text("report.second"), log.alarmTick.toString())),
            Row(listOf(text("report.measured"), reading(sensor, log.values[log.alarmTick - 1][sensor]))),
            Row(listOf(text("report.limit"), reading(sensor, log.limits[log.alarmTick - 1][sensor]))),
        )
        notes = listOf(Paragraph(text("report.ylva"), Font.SMALL, columnWidth))
        scope = playback.channelOf(sensor)?.let { Scope(it) }
    }

    private fun kilojoules(joules: Int) = app.texts.number(joules / 1000.0, 2) + " kJ"

    override fun back(): Boolean {
        app.title()
        return true
    }

    override fun paint(raster: Raster) {
        raster.fill(Palette.INK)
        raster.ditherRect(0, 0, raster.width, raster.height, Palette.NIGHT, 6)
        val title = text(if (log.succeeded) "report.success" else "report.failure")
        val font = if (Font.STORY_BOLD.width(title) <= columnWidth) Font.STORY_BOLD else Font.SMALL
        font.draw(raster, title, left, 10, if (log.succeeded) Palette.GLOW else Palette.SODIUM)
        paintRows(raster)
        if (log.succeeded) paintPaper(raster) else paintTrace(raster)
    }

    private fun paintRows(raster: Raster) {
        var y = 34
        for (index in rows.indices) {
            val row = rows[index]
            val color = if (row.isHeading) Palette.AURORA else Palette.CREAM
            Font.SMALL.draw(raster, row.cells[0], left, y, Palette.MIST)
            for (column in 1 until row.cells.size) {
                val end = left + columnWidth * (if (row.cells.size == 2) 100 else 25 + column * 37) / 100
                Font.SMALL.drawRight(raster, row.cells[column], end, y, color)
            }
            raster.horizontal(left, y + 14, columnWidth, Palette.INDIGO)
            y += ROW
        }
        y = notesTop
        for (index in notes.indices) {
            notes[index].draw(raster, left, y, Palette.CREAM)
            y += notes[index].height + NOTE_GAP
        }
    }

    /** The analyst's page, still in the light of their desk lamp. */
    private fun paintPaper(raster: Raster) {
        val x = right - paperWidth
        val top = paperTop
        val height = paperHeight
        raster.fillRect(x + 4, top + 4, paperWidth, height, Palette.INK)
        raster.fillRect(x, top, paperWidth, height, Palette.CREAM)
        for (level in 1..4) raster.ditherRect(x, top + height - level * 14, paperWidth, 14, Palette.LAMP, 6 - level)
        raster.fillRect(x + paperWidth / 2 - 12, top - 5, 24, 9, Palette.HAZE)
        raster.fillRect(x + paperWidth / 2 - 9, top - 3, 18, 2, Palette.MIST)

        Font.SMALL.draw(raster, text("brandt.header"), x + 12, top + 14, Palette.WINE)
        raster.horizontal(x + 12, top + 29, paperWidth - 24, Palette.WINE)
        facts.draw(raster, x + 12, top + 33, Palette.INK)
        val y = top + 33 + facts.height + 6
        raster.horizontal(x + 12, y - 4, paperWidth - 24, Palette.MIST)
        comment.draw(raster, x + 12, y + 2, Palette.INK)
        habit?.draw(raster, x + 12, y + 2 + comment.height + 6, Palette.INK)
        if (facts.height + comment.height + PAPER_FIXED > paperHeight) {
            // A long report on a small screen leaves no room for the signature at the bottom.
            Font.SMALL.drawRight(raster, text("brandt.sign"), x + paperWidth - 12, top + 14, Palette.INDIGO)
            return
        }
        Font.STORY.drawRight(raster, text("brandt.sign"), x + paperWidth - 14, top + height - 21, Palette.INDIGO)
        val signature = x + paperWidth - 14 - Font.STORY.width(text("brandt.sign"))
        raster.line(signature - 6, top + height - 5, x + paperWidth - 20, top + height - 7, Palette.INDIGO)
    }

    /** The last seconds of the trace that rang the alarm. */
    private fun paintTrace(raster: Raster) {
        val x = right - paperWidth
        val height = view.height - 24
        scope?.draw(raster, x, 12, paperWidth, height, playback.end, TRACE_ZOOM, app.clock)
    }

    private companion object {
        /** How many ways there are to remark on each habit. */
        const val REMARKS = 3

        /** Height of a row of the table. */
        const val ROW = 18
        const val NOTE_GAP = 4

        /** Enough to see the crossing without losing the seconds before it. */
        const val TRACE_ZOOM = 0.55f

        /** Height of the page that is not text: heading, spaces and signature. */
        const val PAPER_FIXED = 33 + 8 + 6 + 24

        /** This report has so much to say that nothing is added to it. */
        const val MISSION_WITH_OWN_REMARKS = 8

        /** Sensors listed after a success. */
        const val MAX_APPROACHES = 4
    }
}
