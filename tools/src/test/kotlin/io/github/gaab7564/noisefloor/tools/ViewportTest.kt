package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.Viewport
import io.github.gaab7564.noisefloor.ui.screens.PlanScreen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ViewportTest {
    @Test
    fun `only the rows next to the camera have a margin`() {
        val left = Screens.HOLE_LEFT
        assertEquals(listOf(30, 30, 0, 0), listOf(left.safeLeft, left.leftFor(40, 1), left.leftFor(41, 200), left.safeRight))
        val right = Screens.HOLE_RIGHT
        assertEquals(listOf(608, 578, 578, 0), listOf(right.rightFor(0, 247), right.rightFor(200, 48), right.rightFor(287, 1), right.leftFor(0, 288)))
        assertEquals(30, right.safeRight)
    }

    /** The planning screen on a phone with a camera in a corner: only the numbers next to it have to move. */
    @Test
    fun `the plan uses the whole screen`() {
        for (viewport in listOf(Screens.HOLE_LEFT, Screens.HOLE_RIGHT, Viewport.of(3040, 1440))) {
            val app = App(FakePlatform())
            app.resize(viewport)
            app.newGame()
            app.profile.startMission(2)
            app.profile.stage = "job-2"
            app.startPlanning()
            val buttons = app.top.controls
            val hasCornerLeft = viewport === Screens.HOLE_RIGHT
            assertTrue((app.top as PlanScreen).map.left <= 6)
            assertTrue(buttons.filter { it.y == viewport.height - TOUCH }.minOf { it.x } <= 6)
            assertEquals(viewport.width, buttons.filter { it.y == 0 }.maxOf { it.x + it.w })
            assertEquals(!hasCornerLeft, buttons.filter { it.y == viewport.height - TOUCH }.maxOf { it.x + it.w } > viewport.width - 7)
        }
    }
}
