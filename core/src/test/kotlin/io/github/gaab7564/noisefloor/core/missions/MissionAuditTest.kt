package io.github.gaab7564.noisefloor.core.missions

import io.github.gaab7564.noisefloor.core.solver.Audit
import kotlin.test.Test
import kotlin.test.assertEquals

/** The details of a failure spoil the mission, so only the names of the checks are reported. */
class MissionAuditTest {
    @Test
    fun `every mission passes its audit`() {
        for (number in 1..Missions.count) {
            val failed = Audit(List(Missions.VARIANTS) { Missions.load(number, it) }).run().filter { !it.passed }
            assertEquals(emptyList(), failed.map { it.check }, "mission $number")
        }
    }
}
