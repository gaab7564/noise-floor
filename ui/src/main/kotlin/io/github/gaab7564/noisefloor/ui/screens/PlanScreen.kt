package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.calc.Formulas
import io.github.gaab7564.noisefloor.core.missions.RadioLink
import io.github.gaab7564.noisefloor.core.physics.Acoustics
import io.github.gaab7564.noisefloor.core.save.Circle
import io.github.gaab7564.noisefloor.core.save.Marker
import io.github.gaab7564.noisefloor.core.save.Note
import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.PlanIssue
import io.github.gaab7564.noisefloor.core.sim.RunLog
import io.github.gaab7564.noisefloor.core.sim.Step
import io.github.gaab7564.noisefloor.core.sim.Transmitter
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Screen
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.shareWidth
import io.github.gaab7564.noisefloor.ui.Touch
import io.github.gaab7564.noisefloor.ui.audio.Effect
import io.github.gaab7564.noisefloor.ui.audio.Track
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Icon
import io.github.gaab7564.noisefloor.ui.gfx.Icons
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import io.github.gaab7564.noisefloor.ui.screens.Timeline.Companion.act
import kotlin.math.abs
import kotlin.math.hypot

/** What a tap on the map means. */
private enum class Tool { MOVE, INSPECT, RULER, COMPASS, NOTE }

/** Where the player spends most of the game: the building, the plan and the instruments to reason about them. */
class PlanScreen(app: App, private val mission: Mission) : Screen(app) {
    private val draft = app.profile.draft
    val editor = PlanEditor(mission, draft)
    private val calculator = CalculatorMemory()

    lateinit var map: MapView
        private set
    lateinit var timeline: Timeline
        private set
    private lateinit var sheets: Sheets
    private var statusY = 0
    private var statusX = 0
    private var readoutX = 0
    private var mapRight = 0

    private var tool = Tool.MOVE
    private var pace = Act.WALK

    /** Second shown on the map, moved by dragging on the time line. */
    private var cursor = 0
    private var scrubbing = false
    private var touchedX = 0

    private var sheet: SheetPanel? = null
    private var sheetX = 0
    private var hasInspected = false
    private var rulerFrom = -1
    private var rulerTo = -1
    private var circle = -1

    private var message = ""
    private var messageFor = 0f
    private var status = ""
    private var readout = ""

    init {
        cursor = editor.plan.seconds
        if (editor.wasCut) sayTooLong()
    }

    override fun layout() {
        app.music(Track.PLAN)
        val actionsY = view.height - TOUCH
        val timelineY = actionsY - TOUCH - 1
        statusY = timelineY - 16
        val toolsRight = view.rightFor(0, timelineY)
        mapRight = toolsRight - TOOLBAR

        map = MapView.fitting(mission, view, 0, MAP_TOP, mapRight, statusY - MAP_TOP, text("start.label"), text("exit.label"))
        val timelineLeft = view.leftFor(timelineY, TOUCH + 1)
        timeline = Timeline(timelineLeft, timelineY, view.rightFor(timelineY, TOUCH + 1) - timelineLeft, TOUCH + 1, mission.timeLimit, mission.events)
        readoutX = view.leftFor(0, MAP_TOP) + 4
        statusX = view.leftFor(statusY, Font.SMALL.height) + 4
        sheets = Sheets(mission, app.texts)
        hasNewPages = Manual.pagesFor(mission.number).any { it.id !in app.profile.pagesRead }
        sheet = null

        layoutTools(toolsRight, timelineY - 1)
        val left = view.leftFor(actionsY, TOUCH)
        val right = view.rightFor(actionsY, TOUCH)
        if (tool == Tool.COMPASS) layoutCompass(left, right, actionsY) else layoutActions(left, right, actionsY)
        timeline.reveal(cursor)
        refresh()
    }

    /** A button of the toolbar. If it chooses what a tap on the map means, [tool] is that meaning. */
    private class Entry(val icon: Icon, val key: String, val tool: Tool? = null, val action: () -> Unit)

    private fun entries(): List<Entry> = listOfNotNull(
        Entry(Icons.INSPECT, "tool.inspect", Tool.INSPECT) { choose(Tool.INSPECT) },
        Entry(Icons.SUIT, "tool.suit") { app.open(SuitPanel(app, mission)) },
        Entry(Icons.RULER, "tool.ruler", Tool.RULER) { choose(Tool.RULER) },
        Entry(Icons.COMPASS, "tool.compass", Tool.COMPASS) { choose(Tool.COMPASS) },
        Entry(Icons.CALCULATOR, "tool.calculator") { app.open(CalculatorPanel(app, calculator, formulas())) },
        Entry(Icons.NOTE, "tool.note", Tool.NOTE) { choose(Tool.NOTE) },
        Entry(Icons.MANUAL, "tool.manual") { app.open(ManualScreen(app)) },
        if (mission.hasLogic) Entry(Icons.LOGIC, "tool.logic") { app.open(LogicPanel(app, mission)) } else null,
        if (mission.probe != null) Entry(Icons.PROBE, "tool.probe") { app.open(ProbePanel(app, mission)) } else null,
        Entry(Icons.MENU, "tool.menu") { app.open(MenuPanel(app, mission, ::clear)) },
    )

    private fun layoutTools(right: Int, bottom: Int) {
        val entries = entries()
        val height = bottom / ((entries.size + 1) / 2)
        entries.forEachIndexed { index, entry ->
            // With an odd number of tools the last one takes the whole row.
            val width = if (index == entries.size - 1 && index % 2 == 0) TOOLBAR else TOOLBAR / 2
            buttons += Button(
                right - TOOLBAR + index % 2 * (TOOLBAR / 2), index / 2 * height, width, height, text(entry.key), entry.icon,
                isSelected = { entry.tool != null && entry.tool == tool }, action = entry.action,
            )
            if (entry.icon == Icons.MANUAL) manualButton = buttons.last()
        }
    }

    /** A light on the button says that the manual has a page nobody has opened yet. */
    private var hasNewPages = false

    private lateinit var manualButton: Button

    /** The laws of the pages unlocked so far, the newest first. */
    private fun formulas() = Manual.pagesFor(mission.number).asReversed().flatMap { page -> Formulas.ALL.filter { it.page == page.id } }

    private fun layoutActions(left: Int, right: Int, y: Int) {
        val special = mission.acts.firstOrNull { it == Act.DRILL || it == Act.TRANSMIT }
        val specialKey = if (special == Act.DRILL) "act.drill" else if (special == Act.TRANSMIT) "act.transmit" else null
        val lastKey = if (editor.selected >= 0) "plan.insert" else "plan.commit"
        val keys = listOfNotNull(
            "act.creep", "act.walk", "act.run", "act.wait", specialKey, "act.use", "", "", "plan.undo", "plan.redo", "plan.delete", lastKey,
        )
        val widths = shareWidth(right - left, keys.map { if (it.isEmpty()) "" else text(it) })
        var x = left + (right - left - widths.sum()) / 2
        var next = 0

        fun add(key: String, icon: Icon, isEnabled: () -> Boolean = { true }, isSelected: () -> Boolean = { false }, action: () -> Unit) {
            val width = widths[next++]
            buttons += Button(x, y, width, TOUCH, if (key.isEmpty()) "" else text(key), icon, isEnabled = isEnabled, isSelected = isSelected, action = action)
            x += width
        }
        for ((act, key, icon) in listOf(
            Triple(Act.CREEP, "act.creep", Icons.CREEP), Triple(Act.WALK, "act.walk", Icons.WALK), Triple(Act.RUN, "act.run", Icons.RUN),
        )) {
            add(key, icon, isSelected = { shownPace == act }) { choosePace(act) }
        }
        add("act.wait", Icons.WAIT) { edit(editor.hold(Act.WAIT)) }
        if (special == Act.DRILL) add("act.drill", Icons.DRILL) { edit(editor.hold(Act.DRILL)) }
        if (special == Act.TRANSMIT) add("act.transmit", Icons.TRANSMIT) { transmit() }
        add("act.use", Icons.USE) { use() }
        add("", Icons.LEFT, { editor.focus >= 0 }) { edit(editor.nudge(-1)) }
        add("", Icons.RIGHT, { editor.focus >= 0 }) { edit(editor.nudge(1)) }
        add("plan.undo", Icons.UNDO, { editor.canUndo }) { travel(editor::undo) }
        add("plan.redo", Icons.REDO, { editor.canRedo }) { travel(editor::redo) }
        add("plan.delete", Icons.DELETE, { editor.focus >= 0 }) { edit(editor.delete(), Effect.ERASE) }
        val width = widths.last()
        if (editor.selected >= 0) {
            buttons += Button(x, y, width, TOUCH, text(lastKey), skin = Skins.MAIN, font = Font.TINY) {
                editor.insertAfterSelected()
                cursor = editor.plan.starts[editor.caret]
                rebuild()
            }
        } else {
            buttons += Button(x, y, width, TOUCH, text(lastKey), skin = Skins.MAIN, font = if (width >= 44) Font.SMALL else Font.TINY, holdSeconds = 1.5f, isEnabled = { editor.isReady }) { commit() }
        }
    }

    private fun layoutCompass(left: Int, right: Int, y: Int) {
        val width = (right - left) / 7
        var x = left
        fun add(label: String, isEnabled: () -> Boolean = { circle >= 0 }, action: () -> Unit) {
            buttons += Button(x, y, width, TOUCH, label, isEnabled = isEnabled, action = action)
            x += width
        }
        for (step in listOf(-1.0, -0.1, 0.1, 1.0)) {
            val label = (if (step > 0) "+" else "") + app.texts.number(step, if (abs(step) < 1) 1 else 0)
            add(label) { resize(draft.circles[circle].radius + step) }
        }
        add(text("compass.paste")) { resize(calculator.last) }
        add(text("plan.delete")) {
            draft.circles.removeAt(circle)
            circle = -1
            app.save()
            refresh()
        }
        add(text("common.done"), { true }) { choose(Tool.COMPASS) }
    }

    /** Pace highlighted on the buttons: that of the selected step, or the one for the next step. */
    private val shownPace: Act get() = (editor.steps.getOrNull(editor.selected) as? Step.Go)?.pace ?: pace

    private fun choose(next: Tool) {
        tool = if (tool == next) Tool.MOVE else next
        rulerFrom = -1
        rulerTo = -1
        circle = -1
        rebuild()
    }

    private fun choosePace(act: Act) {
        if (tool != Tool.MOVE) choose(tool)
        if (editor.selected >= 0) edit(editor.setPace(act)) else pace = act
        refresh()
    }

    private fun transmit() {
        val old = editor.transmission
        app.open(TransmitPanel(app, old?.seconds ?: 1, old?.setting ?: Transmitter.POWERS.first()) { seconds, power -> edit(editor.transmit(seconds, power)) })
    }

    /** Some devices ask for a number before they do anything. */
    private fun use() {
        val device = mission.devices.getOrNull(editor.deviceAtHand)
        val field = device?.number ?: return edit(editor.use())
        val typed = editor.numbered?.setting?.toString().orEmpty()
        app.open(NumberPanel(app, text("number.${device.id}"), text("number.${device.id}.unit"), typed, field.digits, isWhole = true) {
            edit(editor.use(it.toInt()))
        })
    }

    private fun edit(result: Edit, effect: Effect = Effect.PLACE) {
        when (result) {
            Edit.DONE -> {
                cursor = editor.plan.starts[if (editor.selected >= 0) editor.selected + 1 else editor.caret]
                app.save()
                app.play(effect)
                rebuild()
            }
            Edit.IGNORED -> Unit
            Edit.NOTHING_TO_USE -> say(text("status.nothing"))
            Edit.NO_ROUTE -> say(text("status.nowhere"))
            Edit.TOO_LONG -> sayTooLong()
        }
    }

    private fun travel(move: () -> Unit) {
        move()
        cursor = editor.plan.seconds
        app.save()
        rebuild()
    }

    private fun clear() {
        editor.clear()
        cursor = 0
        app.save()
        rebuild()
    }

    private fun sayTooLong() = say(app.texts.format("status.tooLong", Mission.MAX_TICKS))

    private fun say(words: String) {
        message = words
        messageFor = 3.5f
        app.play(Effect.REFUSE)
    }

    private fun commit() {
        app.play(Effect.COMMIT)
        val log = RunLog.record(mission, editor.plan.strides)
        app.committed()
        app.show(RunScreen(app, log))
    }

    override fun back(): Boolean {
        when {
            sheet != null -> sheet = null
            tool != Tool.MOVE -> choose(tool)
            editor.selected >= 0 -> select(-1)
            else -> app.open(MenuPanel(app, mission, ::clear))
        }
        return true
    }

    private fun select(index: Int) {
        editor.select(index)
        rebuild()
    }

    // Touches.

    override fun touch(kind: Touch, x: Int, y: Int) {
        if (kind == Touch.DOWN) {
            touchedX = x
            scrubbing = timeline.contains(x, y)
        }
        if (scrubbing) touchTimeline(kind, x) else if (x < mapRight && y < statusY) touchMap(kind, map.metresX(x), map.metresY(y), x)
    }

    private fun touchTimeline(kind: Touch, x: Int) {
        val second = timeline.secondAt(x)
        cursor = second.coerceIn(0, editor.plan.seconds)
        refresh()
        if (kind != Touch.UP || abs(x - touchedX) > TAP_SLOP) return
        if (tool == Tool.NOTE) editMarker(cursor) else select(timeline.stepAt(editor.plan, x))
    }

    private fun touchMap(kind: Touch, x: Double, y: Double, pixel: Int) {
        when (tool) {
            Tool.MOVE -> if (kind == Touch.UP) edit(editor.go(pace, mission.building.nearestReachable(x, y)))
            Tool.INSPECT -> if (kind != Touch.UP) inspect(x, y, pixel)
            Tool.RULER -> if (kind == Touch.UP) measure(cellAt(x, y))
            Tool.COMPASS -> draw(kind, x, y)
            Tool.NOTE -> if (kind == Touch.UP) editNote(x, y)
        }
    }

    private fun inspect(x: Double, y: Double, pixel: Int) {
        val found = sheets.at(x, y) ?: return
        hasInspected = true
        val left = view.leftFor(MAP_TOP, statusY - MAP_TOP)
        sheet = SheetPanel(found, mapRight - left - 8)
        val room = mapRight - sheet!!.width - 4
        sheetX = if (pixel > (left + mapRight) / 2) left + 4 else room
        refresh()
    }

    /** The instruments work from the middle of a cell, like the sensors. */
    private fun cellAt(x: Double, y: Double): Int {
        val building = mission.building
        return building.cell(x.toInt().coerceIn(0, building.width - 1), y.toInt().coerceIn(0, building.height - 1))
    }

    private fun measure(cell: Int) {
        if (rulerFrom < 0 || rulerTo >= 0) {
            rulerFrom = cell
            rulerTo = -1
        } else {
            rulerTo = cell
        }
        app.play(Effect.PLACE)
        refresh()
    }

    /** A tap puts a circle on a cell or picks an old one; dragging away from the centre sets its radius. */
    private fun draw(kind: Touch, x: Double, y: Double) {
        if (kind == Touch.DOWN) {
            val cell = cellAt(x, y)
            val centerX = mission.building.xOf(cell) + 0.5
            val centerY = mission.building.yOf(cell) + 0.5
            circle = draft.circles.indexOfFirst { hypot(it.x - centerX, it.y - centerY) < 0.8 }
            if (circle < 0 && draft.circles.size < MAX_CIRCLES) {
                draft.circles += Circle(centerX, centerY, 3.0)
                circle = draft.circles.size - 1
                app.play(Effect.PLACE)
            }
        } else if (circle >= 0) {
            val radius = hypot(x - draft.circles[circle].x, y - draft.circles[circle].y)
            if (radius > 1.2) resize(radius)
        }
        refresh()
    }

    private fun resize(radius: Double) {
        val rounded = Math.round(radius.coerceIn(0.1, 60.0) * 10) / 10.0
        draft.circles[circle] = draft.circles[circle].copy(radius = rounded)
        app.save()
        refresh()
    }

    private fun editNote(x: Double, y: Double) {
        val old = draft.notes.firstOrNull { abs(it.x - x) < 1.5 && abs(it.y - y) < 1.0 }
        app.open(KeyboardPanel(app, text("note.title"), old?.text.orEmpty(), NOTE_LENGTH) { words ->
            draft.notes.remove(old)
            if (words.isNotEmpty()) draft.notes += Note(old?.x ?: x, old?.y ?: y, words)
            app.save()
        })
    }

    private fun editMarker(second: Int) {
        val old = draft.markers.firstOrNull { abs(it.second - second) <= 1 }
        app.open(KeyboardPanel(app, app.texts.format("status.marker", old?.second ?: second), old?.text.orEmpty(), NOTE_LENGTH) { words ->
            draft.markers.remove(old)
            if (words.isNotEmpty()) draft.markers += Marker(old?.second ?: second, words)
            app.save()
        })
    }

    // Words.

    override fun update(seconds: Float) {
        messageFor = (messageFor - seconds).coerceAtLeast(0f)
    }

    /** Rebuilds the two lines of text. They change only after a touch, so nothing is created while drawing. */
    private fun refresh() {
        status = describe()
        readout = readings()
    }

    private fun describe(): String = when (tool) {
        Tool.INSPECT -> if (sheet == null) text("status.inspect") else ""
        Tool.RULER -> describeRuler()
        Tool.COMPASS -> if (circle < 0) text("status.compass") else {
            app.texts.format("compass.radius", app.texts.number(draft.circles[circle].radius, 1))
        }
        Tool.NOTE -> text("status.note")
        Tool.MOVE -> if (editor.selected >= 0) describeStep(editor.selected) else describePlan()
    }

    private fun describeRuler(): String {
        if (rulerFrom < 0) return text("status.ruler.first")
        if (rulerTo < 0) return text("status.ruler.second")
        val building = mission.building
        val crossed = ArrayList<String>()
        building.forEachCrossing(rulerFrom, rulerTo) { crossed += text("material.${it.material.name.lowercase()}") }
        val distance = app.texts.format(
            "ruler.result", app.texts.number(building.distance(rulerFrom, rulerTo), 1),
            abs(building.xOf(rulerFrom) - building.xOf(rulerTo)), abs(building.yOf(rulerFrom) - building.yOf(rulerTo)),
        )
        val walls = if (crossed.isEmpty()) text("ruler.clear") else {
            val grouped = crossed.groupingBy { it }.eachCount().map { (name, count) -> if (count > 1) "$count × $name" else name }
            app.texts.format("ruler.through", grouped.joinToString(" + "))
        }
        return "$distance, $walls"
    }

    private fun describeStep(index: Int): String {
        val plan = editor.plan
        val seconds = plan.starts[index + 1] - plan.starts[index]
        return when (val step = editor.steps[index]) {
            is Step.Go -> app.texts.format("status.step.go", nameOf(step.act), "x ${metres(step.target)}", "y ${metresDown(step.target)}", seconds)
            is Step.Hold -> {
                val name = if (step.act == Act.TRANSMIT) nameOf(step.act) + " " + milliwatts(step.setting) else nameOf(step.act)
                app.texts.format("status.step.hold", name, seconds)
            }
            is Step.Use -> {
                val device = mission.devices[step.device]
                val number = if (device.number == null) "" else " " + step.setting
                app.texts.format("status.step.use", nameOf(Act.USE), text("sheet.device.${device.id}") + number, seconds)
            }
        }
    }

    private fun milliwatts(power: Int) = "$power mW"

    private fun nameOf(act: Act) = text("act.${act.name.lowercase()}")

    private fun metres(cell: Int) = app.texts.number(mission.building.xOf(cell) + 0.5, 1)

    private fun metresDown(cell: Int) = app.texts.number(mission.building.yOf(cell) + 0.5, 1)

    /** What is missing. In the first mission the same line also teaches the controls. */
    private fun describePlan(): String {
        val plan = editor.plan
        if (mission.number == 1 && editor.steps.isEmpty()) {
            return text(if (!hasInspected) "coach.inspect" else if ("sound" !in app.profile.pagesRead) "coach.manual" else "coach.move")
        }
        return when (plan.issue) {
            PlanIssue.NONE -> text("status.ready")
            PlanIssue.UNREACHABLE -> text("status.issue.route")
            PlanIssue.DEVICE_NOT_HERE -> text("status.issue.device")
            PlanIssue.DEVICE_LOCKED -> text("status.locked." + mission.devices[(plan.steps[plan.issueStep] as Step.Use).device].id)
            PlanIssue.NO_OBJECTIVE -> text(if (mission.number == 1) "coach.use" else "status.issue.objective")
            PlanIssue.NOT_AT_EXIT -> text(if (mission.number == 1) "coach.exit" else "status.issue.exit")
            PlanIssue.TOO_LONG -> app.texts.format("status.issue.time", plan.seconds, mission.timeLimit)
            PlanIssue.BATTERY -> app.texts.format("status.issue.battery", kilojoules(plan.timeline.last().joules), kilojoules(mission.battery))
        }
    }

    private fun kilojoules(joules: Int) = app.texts.number(joules / 1000.0, 2)

    /** As many numbers as fit above the map, the most useful first. */
    private fun readings(): String {
        val state = editor.plan.timeline[cursor]
        val stride = editor.plan.strides.getOrNull(cursor - 1)
        val pieces = listOfNotNull(
            "t $cursor/${mission.timeLimit} s",
            "E ${kilojoules(state.joules)}/${kilojoules(mission.battery)} kJ",
            "T ${app.texts.number(state.suit, 1)} °C",
            mission.specials.firstNotNullOfOrNull { it as? RadioLink }?.let { link ->
                "D ${app.texts.number(state.analog[link.slot], 1)}/${app.texts.number(link.data, 0)} Mbit"
            },
            if (stride?.act == Act.TRANSMIT) "P " + milliwatts(stride.setting) else "L₁ " + loudness(stride?.act),
            "x ${metres(state.cell)}",
        )
        val room = (mapRight - readoutX) / Font.SMALL.advance
        return pieces.reduce { line, piece -> if (line.length + 2 + piece.length <= room) "$line  $piece" else line }
    }

    private fun loudness(act: Act?): String =
        if (act == null || act.sound == Acoustics.SILENT) text("read.silent") else app.texts.number(act.sound, 0) + " dB"

    // Drawing.

    override fun paint(raster: Raster) {
        raster.fill(Palette.INK)
        map.draw(raster)
        drawCircles(raster)
        map.drawPlan(raster, editor.plan, editor.selected)
        for (index in draft.notes.indices) drawNote(raster, draft.notes[index])
        drawRuler(raster)
        map.drawRunner(raster, editor.plan.timeline[cursor].cell, app.clock)
        Font.SMALL.draw(raster, readout, readoutX, 1, Palette.LAMP)

        val showCaret = editor.selected < 0 && editor.caret < editor.steps.size
        timeline.draw(
            raster, editor.plan, draft.markers, editor.focus, editor.selected,
            if (showCaret) editor.plan.starts[editor.caret] else -1, cursor,
        )
        val line = if (messageFor > 0f) message else status
        Font.SMALL.draw(raster, line, statusX, statusY + 1, if (messageFor > 0f) Palette.SODIUM else Palette.GLOW)
    }

    override fun paintOver(raster: Raster) {
        if (hasNewPages && app.clock % 1f < 0.6f) raster.fillRect(manualButton.x + manualButton.w - 9, manualButton.y + 5, 5, 5, Palette.SODIUM)
        val card = sheet ?: return
        if (tool == Tool.INSPECT) card.draw(raster, sheetX, 16)
    }

    private fun drawCircles(raster: Raster) {
        raster.window(0, MAP_TOP, mapRight, statusY - MAP_TOP)
        raster.shift(0, -MAP_TOP)
        for (index in draft.circles.indices) {
            val drawn = draft.circles[index]
            val x = map.pixelX(drawn.x)
            val y = map.pixelY(drawn.y)
            val color = if (index == circle) Palette.CREAM else Palette.MIST
            raster.circle(x, y, (drawn.radius * map.scale).toInt(), color, if (index == circle) 0 else 3)
            raster.horizontal(x - 2, y, 5, color)
            raster.vertical(x, y - 2, 5, color)
        }
        raster.fullWindow()
    }

    private fun drawNote(raster: Raster, note: Note) {
        val x = map.pixelX(note.x)
        val y = map.pixelY(note.y)
        val width = Font.TINY.width(note.text) + 5
        val left = x.coerceAtMost(mapRight - width)
        raster.fillRect(left, y - 5, width, 11, Palette.BLUSH)
        Font.TINY.draw(raster, note.text, left + 3, y - 3, Palette.INK)
    }

    private fun drawRuler(raster: Raster) {
        if (tool != Tool.RULER || rulerFrom < 0) return
        val x = map.centerX(rulerFrom)
        val y = map.centerY(rulerFrom)
        raster.frame(x - 3, y - 3, 7, 7, Palette.CREAM)
        if (rulerTo < 0) return
        raster.line(x, y, map.centerX(rulerTo), map.centerY(rulerTo), Palette.CREAM)
        raster.frame(map.centerX(rulerTo) - 3, map.centerY(rulerTo) - 3, 7, 7, Palette.CREAM)
    }

    private companion object {
        const val TOOLBAR = 90

        /** Rows for the numbers above the map. */
        const val MAP_TOP = 14
        const val TAP_SLOP = 5
        const val MAX_CIRCLES = 10
        const val NOTE_LENGTH = 12
    }
}
