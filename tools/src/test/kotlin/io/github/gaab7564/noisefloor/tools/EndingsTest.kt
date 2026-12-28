package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.save.Memory
import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.ui.Viewport
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** Plays the whole game by touch, with different answers, up to the last page and back to the title. */
class EndingsTest {
    private val inspector = Inspector()

    private fun play(language: Language, answers: Answers): Memory {
        val platform = FakePlatform(time = 1_800_000_000_000L)
        val tour = Tour(platform, language, Viewport.of(1280, 720), answers, isQuick = true) { name, app ->
            inspector.inspect("${app.profile.stage} $name", app)
        }
        tour.run()
        inspector.assertNoProblems()
        assertFalse(tour.app.profile.started)
        assertEquals(platform.time, tour.app.profile.finishedAt)
        return tour.app.profile.memory
    }

    @Test
    fun `the game can be finished with the first answers`() {
        assertEquals(Memory.DISTANCE, play(Language.ENGLISH, Answers()))
    }

    @Test
    fun `the game can be finished with the second answers`() {
        assertEquals(Memory.NONE, play(Language.ITALIAN, Answers(song = 1, end = 1, channel = 1, tell = 1)))
    }

    @Test
    fun `the game can be finished with mixed answers`() {
        assertEquals(Memory.DAYLIGHT, play(Language.SWEDISH, Answers(song = 1, end = 1)))
    }

    @Test
    fun `the game can be finished with a complete form`() {
        assertEquals(Memory.DAYLIGHT, play(Language.ENGLISH, Answers(song = 1, tell = 1, form = listOf("600", "12", "0"))))
    }
}
