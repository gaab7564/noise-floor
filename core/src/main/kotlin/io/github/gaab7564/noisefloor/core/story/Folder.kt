// SPDX-License-Identifier: MIT
//
// NOISE FLOOR - the folder.
//
// The folder collects the papers that the runner brings back. It opens from the pause menu of the planning
// screen. A document has the number of the mission during which it is already there, and two text keys: the
// name in the list and the page itself.
//
// Halvard prints everything in English, so the pages are the same in every language of the game. The only
// exception is the form, which has three fields. What is typed there is saved as it is.
//
// Conventions
//   - A document never contains a hint about a mission.
//   - Typing in the form is never commented by the game.
//
// Reading further spoils the story.

package io.github.gaab7564.noisefloor.core.story

import io.github.gaab7564.noisefloor.core.save.Profile
import io.github.gaab7564.noisefloor.core.sim.Step

/** A paper in the folder. [id] is the end of its text keys. */
class Document(val id: String, val from: Int)

object Folder {
    /** First mission during which the folder can be opened. */
    const val FIRST = 3

    val FORM = Document("form", FIRST)

    private val documents = listOf(
        FORM, Document("survey", 3), Document("factors", 4), Document("mass", 5), Document("gyro", 6),
        Document("ledger", 7), Document("manifest", 8), Document("certificate", 9),
    )

    private const val EIGHTH = 8
    private const val LAST = 10

    /** What the fields should say, and how far from it is still right. */
    private val VALUES = doubleArrayOf(600.0, 12.0, 0.0)
    private val TOLERANCES = doubleArrayOf(10.0, 0.5, 5.0)

    fun at(mission: Int): List<Document> = documents.filter { it.from <= mission }

    /** Remembers what the end of the story needs from the plan that starts now. */
    fun onCommit(profile: Profile) {
        // The first plan of a mission played again counts from the start.
        if (profile.mission == EIGHTH) profile.hadGuessed = isRight(profile.form) || profile.hadGuessed && profile.failures > 0
        if (profile.mission == LAST) {
            profile.launchMinute = profile.draft.steps.filterIsInstance<Step.Use>().maxOf { it.setting }
        }
    }

    /** Numbers may have a point or a comma. */
    fun isRight(form: Array<String>): Boolean = VALUES.indices.all { field ->
        val typed = form[field].replace(',', '.').toDoubleOrNull()
        typed != null && typed in VALUES[field] - TOLERANCES[field]..VALUES[field] + TOLERANCES[field]
    }
}
