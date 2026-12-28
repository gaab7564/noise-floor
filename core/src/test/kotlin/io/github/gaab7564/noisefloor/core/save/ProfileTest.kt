package io.github.gaab7564.noisefloor.core.save

import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.Step
import io.github.gaab7564.noisefloor.core.story.Script
import io.github.gaab7564.noisefloor.core.text.Language
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ProfileTest {
    private fun sample() = Profile().apply {
        restart()
        settings.language = Language.ITALIAN
        settings.music = 3
        callsign = "A=B %0A"
        stage = "somewhere"
        line = 4
        furthest = "elsewhere"
        again = "second"
        variant = 2
        failures = 5
        pagesRead += listOf("plan", "sound")
        draft.steps += listOf(Step.Go(Act.CREEP, 17), Step.Hold(Act.WAIT, 3), Step.Use(0))
        draft.circles += Circle(1.5, 2.5, 7.1)
        draft.notes += Note(3.0, 4.0, "two words")
        draft.markers += Marker(12, "door")
        draft.measures += listOf(4, 1)
        draft.steps += listOf(Step.Hold(Act.TRANSMIT, 4, 250), Step.Use(1, 235))
        answers["first"] = 1
        answers["second"] = 0
        form[1] = "11,5"
        hadGuessed = true
        launchMinute = 235
        memory = Memory.DISTANCE
        finishedAt = 1_800_000_000_000L
    }

    @Test
    fun `everything survives a round trip`() {
        val text = sample().encode()
        val back = Profile.decode(text)
        assertEquals(text, back.encode())
        assertEquals("A=B %0A", back.callsign)
        assertEquals("two words", back.draft.notes.single().text)
        assertEquals(Step.Hold(Act.TRANSMIT, 4, 250), back.draft.steps[3])
        assertEquals(mapOf("first" to 1, "second" to 0), back.answers.toMap())
        assertEquals(listOf("", "11,5", ""), back.form.toList())
        assertEquals(1_800_000_000_000L, back.finishedAt)
        assertEquals("elsewhere second", "${back.furthest} ${back.again}")
    }

    @Test
    fun `lines from a newer version are ignored`() {
        val back = Profile.decode(sample().encode() + "future=1\nnonsense\n")
        assertEquals(sample().encode(), back.encode())
    }

    @Test
    fun `a damaged file gives a new profile`() {
        assertFalse(Profile.decode("started=true\nline=x").started)
        assertFalse(Profile.decode(null).started)
    }

    @Test
    fun `a new game keeps the settings`() {
        val profile = sample().apply { restart() }
        assertEquals(3, profile.settings.music)
        assertEquals("", profile.callsign)
        assertEquals(0, profile.draft.steps.size + profile.draft.circles.size + profile.pagesRead.size)
    }

    @Test
    fun `a new game forgets the answers but not the last ending`() {
        val profile = sample().apply { restart() }
        assertEquals(0, profile.answers.size + profile.form.count { it.isNotEmpty() } + profile.launchMinute)
        assertFalse(profile.hadGuessed)
        assertEquals(Memory.DISTANCE, profile.memory)
    }

    @Test
    fun `deleting everything leaves only the settings`() {
        val profile = sample().apply { erase() }
        val fresh = Profile().apply {
            settings.language = Language.ITALIAN
            settings.music = 3
        }
        assertEquals(fresh.encode(), profile.encode())
        assertFalse(profile.hasProgress)
    }

    @Test
    fun `a game saved by the first preview goes on`() {
        assertEquals("before-2", Script.stages[Script.indexOf("preview")].name)
        assertEquals("opening", Script.stages[Script.indexOf("")].name)
    }
}
