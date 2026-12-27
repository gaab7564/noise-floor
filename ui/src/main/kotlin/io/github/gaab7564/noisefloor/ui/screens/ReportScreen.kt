package io.github.gaab7564.noisefloor.ui.screens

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

    private val left get() = view.safeLeft + 12
    private val right get() = view.width - view.safeRight - 12

    /** The sheet of paper on the right; the numbers take the rest. */
    private val paperWidth get() = (view.safeWidth * 43 / 100).coerceIn(180, 250)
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
        val approaches = mission.sensors.indices.map { index ->
            val closest = log.closest(index)
            val id = mission.sensors[index].id
            if (closest == null) app.texts.format("report.closest.none", id)
            else app.texts.format("report.closest.value", id, app.texts.number(closest.margin, 1), closest.tick)
        }
        val burned = if (app.profile.failures > 0) listOf(app.texts.format("report.attempts", app.profile.failures)) else emptyList()
        notes = (approaches + burned).map { Paragraph(it, Font.SMALL, columnWidth) }

        val closest = mission.sensors.indices.mapNotNull { log.closest(it) }.minByOrNull { it.margin }
        val margin = closest?.margin ?: Double.MAX_VALUE
        val key = "brandt.${mission.number}"
        val distance = if (margin < 1.0) "close" else if (margin < 3.0) "medium" else "far"
        facts = Paragraph(
            app.texts.format(
                "$key.facts", closest?.let { mission.sensors[it.sensor].id } ?: "-",
                closest?.let { app.texts.number(it.margin, 1) } ?: "-", closest?.tick ?: "-",
            ),
            Font.SMALL, paperWidth - 24,
        )
        comment = Paragraph(text("$key.$distance"), Font.SMALL, paperWidth - 24)
    }

    private fun describeFailure() {
        val sensor = log.culprits.first()
        val unit = playback.meters[sensor].unit
        rows = listOf(
            Row(listOf(text("report.sensor"), mission.sensors[sensor].id)),
            Row(listOf(text("report.second"), log.alarmTick.toString())),
            Row(listOf(text("report.measured"), app.texts.number(log.values[log.alarmTick - 1][sensor], 1) + " " + unit)),
            Row(listOf(text("report.limit"), app.texts.number(log.limits[log.alarmTick - 1][sensor], 1) + " " + unit)),
        )
        notes = listOf(Paragraph(text("report.ylva"), Font.SMALL, columnWidth))
        scope = Scope(playback, sensor)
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
            y += 18
        }
        y += 6
        for (index in notes.indices) {
            notes[index].draw(raster, left, y, Palette.CREAM)
            y += notes[index].height + 4
        }
    }

    /** The analyst's page, still in the light of their desk lamp. */
    private fun paintPaper(raster: Raster) {
        val x = right - paperWidth
        val top = if (view.height < 260) 6 else 12
        val height = view.height - 2 * top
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
        /** Enough to see the crossing without losing the seconds before it. */
        const val TRACE_ZOOM = 0.55f
    }
}
