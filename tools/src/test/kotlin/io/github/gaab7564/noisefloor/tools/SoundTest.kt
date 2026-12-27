package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.ui.audio.Track
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SoundTest {
    private val checks = Track.entries.associateWith { check(renderTrack(it)) }

    @Test
    fun `no piece is distorted or clicks when it starts again`() {
        for ((track, check) in checks) {
            assertEquals(0, check.clipped, "$track clips")
            assertFalse(check.hasSeam, "$track has an audible seam")
        }
    }

    @Test
    fun `the pieces are about as loud as each other`() {
        val levels = checks.values.map { it.loudness }
        assertTrue(levels.max() - levels.min() < 5.0, "from ${levels.min()} to ${levels.max()}")
    }
}
