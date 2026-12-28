// SPDX-License-Identifier: MIT
//
// NOISE FLOOR - tests.
//
// This file checks that the missions, the pages of the manual and the story agree with each other. A
// change in one of them can break something far away, and these tests notice.
//
// Conventions
//   - A failure names the mission by its number and never says what is expected of the player.
//   - Values are taken from the same tables as the game, so nothing is written twice.
//   - The names of the tests are neutral on purpose, because they appear in public logs.
//   - Both languages are always checked.
//   - The missions themselves are proved fair elsewhere, by the audit.
//
// Reading further spoils the story.

package io.github.gaab7564.noisefloor.core.story

import io.github.gaab7564.noisefloor.core.missions.Drilling
import io.github.gaab7564.noisefloor.core.missions.Missions
import io.github.gaab7564.noisefloor.core.physics.Daylight
import io.github.gaab7564.noisefloor.core.save.Memory
import io.github.gaab7564.noisefloor.core.save.Profile
import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.Engine
import io.github.gaab7564.noisefloor.core.sim.Step
import io.github.gaab7564.noisefloor.core.sim.Stride
import io.github.gaab7564.noisefloor.core.solver.Solver
import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.core.text.Texts
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ConsistencyTest {
    private val eighth = List(Missions.VARIANTS) { Missions.load(8, it) }

    @Test
    fun `mission 8 has no slack`() {
        for (mission in eighth) {
            assertNotNull(Solver(mission, stopAtFirst = true).solve().fastest)
            val warmer = Solver(mission.with(battery = Int.MAX_VALUE, timeLimit = mission.timeLimit * 3 / 2), extraHeat = 100.0, stopAtFirst = true)
            assertNull(warmer.solve().fastest)
        }
    }

    @Test
    fun `mission 8 has a single answer`() {
        for (mission in eighth) {
            val engine = Engine(mission)
            val cells = mission.specials.filterIsInstance<Drilling>().single().cells
            val quiet = cells.filter { cell ->
                val state = engine.newState().also { it.cell = cell }
                !engine.step(state, Stride(Act.DRILL, cell, cell))
            }
            assertEquals(1, quiet.size)
        }
    }

    @Test
    fun `the shots agree with the cast`() {
        for (shot in Shot.entries) {
            assertFalse(Speaker.YLVA in shot.breathing, shot.name)
            if (shot.isCold) assertTrue(shot.breathing.containsAll(shot.people - Speaker.YLVA), shot.name)
        }
    }

    @Test
    fun `the pages agree with the tables`() {
        for (texts in Language.entries.map { Texts(it) }) {
            val ignored = texts["page.heat.ignores"].lowercase()
            for (word in listOf("body", "rest", "person", "living", "corpo", "riposo", "umano", "100")) {
                assertFalse(Regex("""\b$word""").containsMatchIn(ignored), texts.language.label)
            }
            assertTrue("100 W" in texts["page.people.rule"], texts.language.label)
        }
    }

    @Test
    fun `every ending can be reached`() {
        fun ending(song: Int, tell: Int, channel: Int, form: List<String> = listOf("", "", "")): Pair<Ending, Memory> {
            val profile = Profile().apply { restart() }
            profile.answers["song"] = song
            profile.answers["channel"] = channel
            form.forEachIndexed { field, value -> profile.form[field] = value }
            profile.mission = 8
            Folder.onCommit(profile)
            if (!profile.wasTold) profile.answers["tell"] = tell
            return Ending.of(profile) to Ending.memory(profile)
        }
        assertEquals(Ending.KNOWING to Memory.DISTANCE, ending(song = 0, tell = 0, channel = 0))
        assertEquals(Ending.KNOWING to Memory.NONE, ending(song = 0, tell = 0, channel = 1))
        assertEquals(Ending.STAYING to Memory.DAYLIGHT, ending(song = 1, tell = 0, channel = 0))
        assertEquals(Ending.UNTOLD to Memory.DISTANCE, ending(song = 1, tell = 1, channel = 0))
        assertEquals(Ending.UNTOLD to Memory.NONE, ending(song = 0, tell = 1, channel = 1))
        assertEquals(Ending.STAYING to Memory.DAYLIGHT, ending(song = 1, tell = 1, channel = 0, listOf("600", "12", "0")))
    }

    @Test
    fun `the form can be filled in at any time before mission 8`() {
        assertTrue(Folder.isRight(arrayOf("600", "12", "0")))
        assertTrue(Folder.isRight(arrayOf("609,5", "11.6", "4")))
        assertFalse(Folder.isRight(arrayOf("600", "12", "")))
        assertFalse(Folder.isRight(arrayOf("600", "12", "100")))
        assertFalse(Folder.isRight(arrayOf("620", "12", "0")))
        for (mission in Folder.FIRST..8) assertTrue(Folder.FORM in Folder.at(mission))
        for (mission in Folder.FIRST..Missions.count) {
            val profile = Profile().apply { restart() }
            listOf("600", "12", "0").forEachIndexed { field, value -> profile.form[field] = value }
            profile.mission = mission
            profile.draft.steps += Step.Use(0, 235)
            Folder.onCommit(profile)
            assertEquals(mission == 8, profile.hadGuessed)
        }
    }

    @Test
    fun `a mission played again is judged again`() {
        val profile = Profile().apply { restart() }
        profile.startMission(8)
        fun commit(vararg form: String): Boolean {
            form.forEachIndexed { field, value -> profile.form[field] = value }
            Folder.onCommit(profile)
            return profile.hadGuessed
        }
        assertFalse(commit("", "", ""))
        profile.burnPlan(Missions.VARIANTS)
        assertTrue(commit("600", "12", "0"))
        // Within the same attempt it is enough to have been right once.
        profile.burnPlan(Missions.VARIANTS)
        assertTrue(commit("1", "2", "3"))
        profile.startMission(8)
        assertFalse(commit("1", "2", "3"))
    }

    @Test
    fun `the last morning agrees with the almanac`() {
        assertEquals(255.0, Daylight.sunrise, 2.0)
        assertEquals(57.0, Daylight.height(231.0), 2.0)
        assertEquals(22.0, Daylight.height(238.0), 2.0)
        assertEquals(0.0, Daylight.height(Daylight.sunrise + 1))
    }

    @Test
    fun `questions and answers have their texts`() {
        for (scene in Script.stages.filterIsInstance<Scene>()) {
            val question = scene.question ?: continue
            for (texts in Language.entries.map { Texts(it) }) {
                val keys = if (question.isNumber) listOf("choice.${question.id}") else List(2) { "choice.${question.id}.$it" }
                for (key in keys) assertTrue(texts.has(key), key)
            }
        }
    }
}
