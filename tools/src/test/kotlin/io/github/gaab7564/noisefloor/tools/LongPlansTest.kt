package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.missions.Missions
import io.github.gaab7564.noisefloor.core.save.Draft
import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.CompiledPlan
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.Step
import io.github.gaab7564.noisefloor.core.sim.Transmitter
import io.github.gaab7564.noisefloor.core.story.Job
import io.github.gaab7564.noisefloor.core.story.Script
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Viewport
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import io.github.gaab7564.noisefloor.ui.screens.Edit
import io.github.gaab7564.noisefloor.ui.screens.PlanEditor
import io.github.gaab7564.noisefloor.ui.screens.PlanScreen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** A plan of 240 seconds is accepted; a longer one is refused, whatever makes it longer, and the old one stays. */
class LongPlansTest {
    private val missions = (1..Missions.count).flatMap { number -> List(Missions.VARIANTS) { Missions.load(number, it) } }

    private fun forEachMission(check: Mission.() -> Unit) {
        val problems = missions.mapNotNull { mission ->
            runCatching { mission.check() }.exceptionOrNull()?.let { "mission ${mission.number} variant ${mission.variant}: $it" }
        }
        assertEquals("", problems.joinToString("\n"))
    }

    /** A plan that waits first and then does [steps], so that it lasts [seconds] in all. */
    private fun Mission.lasting(seconds: Int, vararg steps: Step): PlanEditor {
        val rest = PlanEditor(this, Draft().also { it.steps += steps }).plan.seconds
        return PlanEditor(this, Draft().also { it.steps += listOf(Step.Hold(Act.WAIT, seconds - rest)) + steps }).also {
            assertEquals(seconds, it.plan.seconds)
        }
    }

    private fun PlanEditor.accepts(edit: PlanEditor.() -> Edit) {
        assertEquals(Edit.DONE, edit())
        assertEquals(LIMIT, plan.seconds)
    }

    private fun PlanEditor.refuses(edit: PlanEditor.() -> Edit) {
        fun state() = listOf(steps.toList(), plan.steps, plan.seconds, caret, selected, canUndo, canRedo)
        val before = state()
        assertEquals(Edit.TOO_LONG, edit())
        assertEquals(before, state())
    }

    /** Seconds of a walk from the start, or -1. */
    private fun Mission.steps(to: Int): Int = building.route(start, to)?.size ?: -1

    /** A cell at [distance] steps from the start. */
    private fun Mission.cellAt(distance: Int): Int = (0 until building.cellCount).first { steps(it) == distance }

    @Test
    fun `standing still`() = forEachMission {
        for (act in acts.filter { !it.isPace && it != Act.USE && it != Act.TRANSMIT }) {
            lasting(LIMIT - 1).accepts { hold(act) }
            lasting(LIMIT).refuses { hold(act) }
            lasting(LIMIT - 1, Step.Hold(act, 3)).accepts { hold(act) }
            lasting(LIMIT, Step.Hold(act, 3)).refuses { hold(act) }
            lasting(LIMIT - 1, Step.Hold(act, 3)).accepts { nudge(1) }
            lasting(LIMIT, Step.Hold(act, 3)).refuses { nudge(1) }
            lasting(LIMIT, Step.Hold(act, 3)).refuses { select(1).let { nudge(1) }.also { select(1) } }
        }
    }

    @Test
    fun `moving`() = forEachMission {
        val near = cellAt(1)
        val far = (0 until building.cellCount).maxBy { steps(it) }
        lasting(LIMIT - 1).accepts { go(Act.WALK, near) }
        lasting(LIMIT - 2).accepts { go(Act.CREEP, near) }
        lasting(LIMIT - 1).refuses { go(Act.CREEP, near) }
        for (pace in acts.filter { it.isPace }) {
            lasting(LIMIT).refuses { go(pace, near) }
            lasting(LIMIT).refuses { go(pace, far) }
        }
    }

    @Test
    fun `changing a movement`() = forEachMission {
        val near = cellAt(3)
        val next = cellAt(4)
        val change = Step.Go(Act.WALK, near)
        lasting(LIMIT - 1, change).also { it.select(1) }.accepts { go(Act.WALK, next) }
        lasting(LIMIT, change).also { it.select(1) }.refuses { go(Act.WALK, next) }
        lasting(LIMIT - 3, change).also { it.select(1) }.accepts { setPace(Act.CREEP) }
        lasting(LIMIT - 2, change).also { it.select(1) }.refuses { setPace(Act.CREEP) }
        lasting(LIMIT, change).also { it.select(1) }.refuses { setPace(Act.CREEP) }
        for (by in listOf(1, -1)) {
            val target = (0 until building.cellCount).firstOrNull {
                val beside = building.neighbour(it, by, 0)
                steps(it) > 0 && beside >= 0 && steps(beside) == steps(it) + 1
            } ?: continue
            lasting(LIMIT - 1, Step.Go(Act.WALK, target)).accepts { nudge(by) }
            lasting(LIMIT, Step.Go(Act.WALK, target)).refuses { nudge(by) }
        }
    }

    @Test
    fun `using a device`() = forEachMission {
        for ((index, device) in devices.withIndex()) {
            val approach = if (device.cell == start) emptyArray() else arrayOf<Step>(Step.Go(Act.WALK, device.cell))
            if (devices.indexOfFirst { it.cell == device.cell } != index) continue
            lasting(LIMIT - device.seconds, *approach).accepts { use(1) }
            lasting(LIMIT - device.seconds + 1, *approach).refuses { use(1) }
            lasting(LIMIT, *approach).refuses { use(1) }
        }
    }

    @Test
    fun `transmitting`() = forEachMission {
        if (Act.TRANSMIT !in acts) return@forEachMission
        for (power in Transmitter.POWERS) {
            lasting(LIMIT - 5).accepts { transmit(5, power) }
            lasting(LIMIT - 4).refuses { transmit(5, power) }
            lasting(LIMIT - 1, Step.Hold(Act.TRANSMIT, 2, power)).also { it.select(1) }.accepts { transmit(3, power) }
            lasting(LIMIT, Step.Hold(Act.TRANSMIT, 2, power)).also { it.select(1) }.refuses { transmit(3, power) }
        }
    }

    @Test
    fun `writing in the middle of a plan`() = forEachMission {
        fun plan(seconds: Int) = lasting(seconds, Step.Go(Act.WALK, cellAt(2))).also {
            it.select(0)
            it.insertAfterSelected()
        }
        plan(LIMIT - 1).accepts { hold(Act.WAIT) }
        plan(LIMIT).refuses { hold(Act.WAIT) }
        plan(LIMIT).refuses { nudge(1) }
        // The detour is two seconds longer: one to go away and one to come back.
        val away = (0 until building.cellCount).firstOrNull { steps(it) == 1 && building.route(it, cellAt(2))?.size == 3 } ?: return@forEachMission
        plan(LIMIT - 2).accepts { go(Act.WALK, away) }
        plan(LIMIT - 1).refuses { go(Act.WALK, away) }
    }

    /** Without a quick step the slow one that follows has farther to go. */
    @Test
    fun `deleting a step`() = forEachMission {
        val route = checkNotNull(building.route(start, cellAt(5)))
        val steps = arrayOf<Step>(Step.Go(Act.WALK, route[3]), Step.Go(Act.CREEP, route[4]))
        // Four seconds of walk and two of creep become ten of creep.
        val gained = 4
        lasting(LIMIT - gained, *steps).also { it.select(1) }.accepts { delete() }
        lasting(LIMIT - gained + 1, *steps).also { it.select(1) }.refuses { delete() }
        lasting(LIMIT, *steps).also { it.select(1) }.refuses { delete() }
    }

    @Test
    fun `undo and redo still work after a refusal`() = forEachMission {
        val editor = lasting(LIMIT - 1)
        editor.accepts { hold(Act.WAIT) }
        editor.refuses { hold(Act.WAIT) }
        editor.undo()
        assertEquals(LIMIT - 1, editor.plan.seconds)
        editor.refuses { go(Act.CREEP, cellAt(1)) }
        editor.redo()
        assertEquals(LIMIT, editor.plan.seconds)
    }

    /** A game saved while a plan of [seconds] was on the screen, or already [committed]. */
    private fun Mission.saved(seconds: Int, committed: Boolean = false): App {
        val before = App(FakePlatform())
        val profile = before.profile
        profile.restart()
        profile.stage = Script.stages.first { it is Job && it.mission == number }.name
        profile.startMission(number)
        profile.variant = variant
        profile.line = if (committed) 2 else 1
        profile.draft.steps += Step.Hold(Act.WAIT, seconds - 1)
        profile.draft.steps += Step.Go(Act.WALK, cellAt(1))
        return App(FakePlatform(profile.encode())).also { it.resize(Viewport.of(3040, 1440)) }
    }

    private fun App.isShowing(words: String): Boolean {
        var found = false
        val raster = Raster(view.width, view.height)
        raster.onText = { text, _, _, _, _, _ -> if (words in text) found = true }
        top.draw(raster)
        return found
    }

    @Test
    fun `the screen says why a plan cannot grow`() = forEachMission {
        val app = saved(LIMIT)
        val robot = Robot(app)
        robot.press("title.continue")
        val steps = app.profile.draft.steps.toList()
        assertEquals(LIMIT, (app.top as PlanScreen).editor.plan.seconds)
        val words = app.texts.format("status.tooLong", LIMIT)
        assertTrue(!app.isShowing(words))
        robot.press("act.wait")
        assertTrue(app.isShowing(words))
        assertEquals(steps, app.profile.draft.steps)
    }

    @Test
    fun `a saved plan that is too long does not stop the game`() = forEachMission {
        for (seconds in listOf(LIMIT, LIMIT + 1, 1000, Int.MAX_VALUE)) {
            val app = saved(seconds)
            Robot(app).press("title.continue")
            app.play(0.5f)
            val editor = assertIs<PlanScreen>(app.top).editor
            assertTrue(editor.plan.seconds <= LIMIT)
            assertEquals(editor.steps, editor.plan.steps)
            assertEquals(if (seconds == LIMIT) 2 else if (seconds == LIMIT + 1) 1 else 0, editor.steps.size)

            // It cannot have been committed either, so there is no report to show.
            val committed = saved(seconds, committed = true)
            Robot(committed).press("title.continue")
            committed.play(0.5f)
            assertIs<PlanScreen>(committed.top)
        }
    }

    /** After an alarm the steps are kept for the next set of numbers, where a wall may have moved and made them longer. */
    @Test
    fun `an old plan that became too long is cut and the screen says so`() {
        var cut = 0
        forEachMission {
            val next = Missions.load(number, (variant + 1) % Missions.VARIANTS)
            assertEquals(building.cellCount, next.building.cellCount)
            assertEquals(devices.map { it.id }, next.devices.map { it.id })
            assertTrue(timeLimit <= LIMIT)
            // Back and forth where the next numbers make the way longest compared to these.
            val cells = (0 until building.cellCount).filter { steps(it) >= 0 }
            var worst = 1.0
            var walk = start to start
            for (from in cells) for (to in cells) {
                val now = building.route(from, to)?.size ?: 0
                val then = next.building.route(from, to)?.size ?: 0
                if (now > 0 && then > worst * now) {
                    worst = then.toDouble() / now
                    walk = from to to
                }
            }
            val (from, to) = walk

            val app = saved(1)
            app.enterStage()
            app.profile.draft.steps.clear()
            if (from != start) app.profile.draft.steps += Step.Go(Act.WALK, from)
            for (turn in 0 until LIMIT) {
                val longer = app.profile.draft.steps + Step.Go(Act.WALK, if (turn % 2 == 0) to else from)
                if ((CompiledPlan.of(this, longer)?.seconds ?: LIMIT) > timeLimit) break
                app.profile.draft.steps += longer.last()
            }
            val written = app.profile.draft.steps.toList()
            app.retry()
            app.play(0.5f)
            val editor = assertIs<PlanScreen>(app.top).editor
            assertTrue(editor.plan.seconds <= LIMIT)
            assertEquals(written.take(editor.steps.size), editor.steps)
            assertEquals(editor.steps.size < written.size, app.isShowing(app.texts.format("status.tooLong", LIMIT)))
            if (editor.steps.size < written.size) cut++
        }
        assertTrue(cut > 0)
    }

    private companion object {
        const val LIMIT = Mission.MAX_TICKS
    }
}
