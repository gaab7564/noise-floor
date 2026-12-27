package io.github.gaab7564.noisefloor.core.missions

import io.github.gaab7564.noisefloor.core.solver.Audit
import kotlin.test.Test
import kotlin.test.assertEquals

/** The details of a failure spoil the mission, so only the names of the checks are reported. */
abstract class MissionAudit(private val numbers: IntProgression) {
    @Test
    fun `every mission passes its audit`() {
        for (number in numbers) {
            val failed = Audit(List(Missions.VARIANTS) { Missions.load(number, it) }).run().filter { !it.passed }
            assertEquals(emptyList(), failed.map { it.check }, "mission $number")
        }
    }
}

// The audits take the longest of all tests: two classes can run at the same time.

class OddMissionsAuditTest : MissionAudit(1..Missions.count step 2)

class EvenMissionsAuditTest : MissionAudit(2..Missions.count step 2)
