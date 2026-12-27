package io.github.gaab7564.noisefloor.core.missions

import io.github.gaab7564.noisefloor.core.sim.Breaker
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.core.text.Texts
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MissionDataTest {
    private fun missions(): List<Mission> = (1..Missions.count).flatMap { number -> List(Missions.VARIANTS) { Missions.load(number, it) } }

    /** Two things in the same cell could not both be inspected. */
    @Test
    fun `everything has its own place`() {
        for (mission in missions()) {
            val special = mission.specials.mapNotNull { (it as? Breaker)?.cell ?: (it as? RadioLink)?.cell }
            val pairs = mission.sensors.mapNotNull { (it as? MicrophonePair)?.other }
            val cells = mission.sensors.map { it.cell } + pairs + mission.devices.map { it.cell } + special +
                listOfNotNull(mission.bus?.cell, mission.start, mission.exit)
            assertEquals(cells.size, cells.toSet().size, "mission ${mission.number}, variant ${mission.variant}")
        }
    }

    @Test
    fun `every mission has its texts`() {
        for (texts in Language.entries.map { Texts(it) }) for (number in 1..Missions.count) {
            val keys = listOf("where", "time", "goal", "hint.1", "hint.2", "hint.3").map { "mission.$number.$it" } +
                listOf("facts", "close", "medium", "far").map { "brandt.$number.$it" }
            for (key in keys) assertTrue(texts.has(key), "$key in ${texts.language.label}")
        }
    }
}
