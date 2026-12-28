// SPDX-License-Identifier: MIT
//
// NOISE FLOOR - the order of things.
//
// The story is a list of stages. A stage is a scene with its lines, a briefing, a planning session or a
// report. The game walks through the list and saves the name of the current stage.
//
// A line has a speaker, a text key and a shot, which is what the camera shows while the line is spoken.
// The words are in the text folder and the drawings are in the ui module.
//
// Conventions
//   - Stage names are never shown to the player and must not change, or old saved games are lost.
//   - No bubble is longer than three lines on the smallest screen. The tests check it.
//
// Reading further spoils the story.

package io.github.gaab7564.noisefloor.core.story

import io.github.gaab7564.noisefloor.core.save.Profile

enum class Speaker(val key: String) { YLVA("speaker.ylva"), TOVE("speaker.tove"), BRANDT("speaker.brandt") }

/**
 * What the camera shows.
 *
 * @param isCold true outdoors in winter
 * @param people who can be seen
 */
enum class Shot(val place: String, val isCold: Boolean, val people: Set<Speaker>) {
    LAKE("place.lake", isCold = true, setOf(Speaker.TOVE, Speaker.YLVA)),
    CHOIR("place.street", isCold = true, setOf(Speaker.TOVE, Speaker.YLVA)),
    STREET("place.street", isCold = true, setOf(Speaker.TOVE, Speaker.YLVA)),
    FIREWORKS("place.street", isCold = true, setOf(Speaker.TOVE, Speaker.YLVA)),
    FENCE("place.fence", isCold = true, setOf(Speaker.TOVE, Speaker.YLVA)),
    BENCH("place.workshop", isCold = false, setOf(Speaker.TOVE)),
    RUNNER("place.workshop", isCold = false, setOf(Speaker.YLVA)),
    EYES("place.workshop", isCold = false, setOf(Speaker.YLVA)),
    RESISTOR("place.workshop", isCold = false, setOf(Speaker.YLVA)),
    PAPER("place.workshop", isCold = false, emptySet()),
    CRADLE("place.ship", isCold = true, setOf(Speaker.YLVA)),
    DESK("place.desk", isCold = false, setOf(Speaker.BRANDT)),
    WINDOW("place.desk", isCold = false, setOf(Speaker.BRANDT)),
    ;

    /** The people whose breath can be seen. */
    val breathing: Set<Speaker> = if (isCold) people - Speaker.YLVA else emptySet()
}

/** One thing said. [isSaid] decides from the saved game whether it belongs to this telling of the story. */
class Line(val speaker: Speaker, val key: String, val shot: Shot, val isSaid: (Profile) -> Boolean = { true })

sealed class Stage {
    abstract val name: String
}

/**
 * Something the player must answer before the story goes on. The answer is saved under [id].
 *
 * @param after key of the line that asks
 * @param isNumber false for two alternatives, true for a number, which is asked again until it is right
 */
class Question(val id: String, val after: String, val isNumber: Boolean = false)

/** A dialogue. After the line [callsignAfter] the player chooses a callsign. */
class Scene(
    override val name: String,
    val date: String,
    private val lines: List<Line>,
    val callsignAfter: String? = null,
    val question: Question? = null,
) : Stage() {
    /** What is said in the game saved in [profile]. An answer changes only the lines after its question. */
    fun lines(profile: Profile): List<Line> = lines.filter { it.isSaid(profile) }

    /** The question, if it has to be asked and has not been answered yet. */
    fun pendingQuestion(profile: Profile): Question? =
        question?.takeIf { asked -> !profile.hasAnswered(asked) && lines.any { it.key == asked.after && it.isSaid(profile) } }
}

/** A mission, from the briefing to the report. */
class Job(override val name: String, val mission: Int) : Stage()

/** The launch and what comes after it. */
class Finale(override val name: String) : Stage()

object Script {
    val stages: List<Stage> = listOf(
        Scene(
            "opening", "date.1",
            listOf(
                Line(Speaker.TOVE, "open.1", Shot.LAKE),
                Line(Speaker.YLVA, "open.2", Shot.LAKE),
                Line(Speaker.TOVE, "open.3", Shot.LAKE),
                Line(Speaker.TOVE, "open.4", Shot.BENCH),
                Line(Speaker.TOVE, "open.5", Shot.RUNNER),
                Line(Speaker.YLVA, "open.6", Shot.RUNNER),
                Line(Speaker.YLVA, "open.7", Shot.RUNNER),
                Line(Speaker.TOVE, "open.8", Shot.BENCH),
                Line(Speaker.TOVE, "open.9", Shot.BENCH),
                Line(Speaker.YLVA, "open.10", Shot.RUNNER),
                Line(Speaker.TOVE, "open.11", Shot.BENCH),
                Line(Speaker.TOVE, "job.1.1", Shot.BENCH),
                Line(Speaker.TOVE, "job.1.2", Shot.BENCH),
                Line(Speaker.YLVA, "job.1.3", Shot.RUNNER),
                Line(Speaker.TOVE, "job.1.4", Shot.BENCH),
            ),
            callsignAfter = "open.6",
        ),
        Job("job-1", mission = 1),
        Scene(
            "after-1", "date.1",
            listOf(
                Line(Speaker.YLVA, "after.1.1", Shot.RESISTOR),
                Line(Speaker.TOVE, "after.1.2", Shot.RESISTOR),
                Line(Speaker.TOVE, "after.1.3", Shot.BENCH),
                Line(Speaker.TOVE, "after.1.4", Shot.BENCH),
                Line(Speaker.TOVE, "after.1.5", Shot.BENCH),
            ),
        ),
        Scene(
            "before-2", "date.2",
            listOf(
                Line(Speaker.TOVE, "job.2.1", Shot.CHOIR),
                Line(Speaker.YLVA, "job.2.2", Shot.CHOIR),
                Line(Speaker.TOVE, "job.2.3", Shot.CHOIR),
                Line(Speaker.TOVE, "job.2.4", Shot.BENCH),
                Line(Speaker.YLVA, "job.2.5", Shot.RUNNER),
                Line(Speaker.TOVE, "job.2.6", Shot.BENCH),
                Line(Speaker.YLVA, "job.2.7", Shot.RUNNER),
                Line(Speaker.TOVE, "job.2.8", Shot.BENCH),
                Line(Speaker.YLVA, "job.2.9", Shot.RUNNER),
            ),
        ),
        Job("job-2", mission = 2),
        Scene(
            "after-2", "date.2",
            listOf(
                Line(Speaker.YLVA, "after.2.1", Shot.CHOIR),
                Line(Speaker.TOVE, "after.2.2", Shot.BENCH),
                Line(Speaker.YLVA, "after.2.3", Shot.RUNNER),
                Line(Speaker.YLVA, "after.2.4", Shot.RUNNER),
                Line(Speaker.YLVA, "after.2.5", Shot.RUNNER, { it.answers["song"] == 0 }),
                Line(Speaker.YLVA, "after.2.6", Shot.RUNNER, { it.answers["song"] == 1 }),
            ),
            question = Question("song", after = "after.2.4"),
        ),
        Scene(
            "before-3", "date.3",
            listOf(
                Line(Speaker.TOVE, "job.3.1", Shot.BENCH),
                Line(Speaker.TOVE, "job.3.2", Shot.BENCH),
                Line(Speaker.YLVA, "job.3.3", Shot.RUNNER),
                Line(Speaker.TOVE, "job.3.4", Shot.BENCH),
                Line(Speaker.YLVA, "job.3.5", Shot.LAKE),
                Line(Speaker.TOVE, "job.3.6", Shot.LAKE),
            ),
        ),
        Job("job-3", mission = 3),
        Scene(
            "after-3", "date.3",
            listOf(
                Line(Speaker.YLVA, "after.3.1", Shot.RUNNER),
                Line(Speaker.TOVE, "after.3.2", Shot.BENCH),
                Line(Speaker.YLVA, "after.3.3", Shot.RUNNER),
                Line(Speaker.TOVE, "after.3.4", Shot.PAPER),
            ),
        ),
        Scene(
            "before-4", "date.4",
            listOf(
                Line(Speaker.TOVE, "job.4.1", Shot.BENCH),
                Line(Speaker.YLVA, "job.4.2", Shot.RUNNER),
                Line(Speaker.TOVE, "job.4.3", Shot.BENCH),
                Line(Speaker.YLVA, "job.4.4", Shot.RUNNER),
                Line(Speaker.TOVE, "job.4.5", Shot.BENCH),
            ),
        ),
        Job("job-4", mission = 4),
        Scene(
            "after-4", "date.4",
            listOf(
                Line(Speaker.YLVA, "after.4.1", Shot.PAPER),
                Line(Speaker.YLVA, "after.4.2", Shot.PAPER),
                Line(Speaker.TOVE, "after.4.3", Shot.BENCH),
                Line(Speaker.YLVA, "after.4.4", Shot.RUNNER),
            ),
        ),
        Scene(
            "before-5", "date.5",
            listOf(
                Line(Speaker.TOVE, "job.5.1", Shot.BENCH),
                Line(Speaker.YLVA, "job.5.2", Shot.RUNNER),
                Line(Speaker.TOVE, "job.5.3", Shot.BENCH),
                Line(Speaker.YLVA, "job.5.4", Shot.RUNNER),
                Line(Speaker.TOVE, "job.5.5", Shot.BENCH),
                Line(Speaker.YLVA, "job.5.6", Shot.RUNNER),
                Line(Speaker.TOVE, "job.5.7", Shot.BENCH),
            ),
        ),
        Job("job-5", mission = 5),
        Scene(
            "after-5", "date.5",
            listOf(
                Line(Speaker.YLVA, "after.5.1", Shot.RUNNER),
                Line(Speaker.TOVE, "after.5.2", Shot.BENCH),
                Line(Speaker.YLVA, "after.5.3", Shot.RUNNER),
                Line(Speaker.TOVE, "after.5.4", Shot.BENCH),
                Line(Speaker.YLVA, "after.5.5", Shot.RUNNER),
                Line(Speaker.YLVA, "after.5.6", Shot.RUNNER, { it.answers["end"] == 0 }),
                Line(Speaker.YLVA, "after.5.7", Shot.RUNNER, { it.answers["end"] == 1 }),
            ),
            question = Question("end", after = "after.5.5"),
        ),
        Scene(
            "before-6", "date.6",
            listOf(
                Line(Speaker.TOVE, "job.6.1", Shot.LAKE),
                Line(Speaker.YLVA, "job.6.2", Shot.LAKE),
                Line(Speaker.TOVE, "job.6.3", Shot.LAKE),
                Line(Speaker.YLVA, "job.6.4", Shot.LAKE),
                Line(Speaker.TOVE, "job.6.5", Shot.LAKE),
                Line(Speaker.TOVE, "job.6.6", Shot.BENCH),
                Line(Speaker.YLVA, "job.6.7", Shot.RUNNER),
                Line(Speaker.TOVE, "job.6.8", Shot.BENCH),
            ),
        ),
        Job("job-6", mission = 6),
        Scene(
            "after-6", "date.6",
            listOf(
                Line(Speaker.YLVA, "after.6.1", Shot.PAPER),
                Line(Speaker.TOVE, "after.6.2", Shot.BENCH),
                Line(Speaker.YLVA, "after.6.3", Shot.PAPER),
                Line(Speaker.TOVE, "after.6.4", Shot.BENCH),
                Line(Speaker.YLVA, "after.6.5", Shot.RUNNER),
            ),
        ),
        Scene(
            "before-7", "date.7",
            listOf(
                Line(Speaker.TOVE, "job.7.1", Shot.STREET),
                Line(Speaker.YLVA, "job.7.2", Shot.STREET),
                Line(Speaker.TOVE, "job.7.3", Shot.STREET),
                Line(Speaker.TOVE, "job.7.4", Shot.BENCH),
                Line(Speaker.YLVA, "job.7.5", Shot.RUNNER),
                Line(Speaker.TOVE, "job.7.6", Shot.BENCH),
            ),
        ),
        Job("job-7", mission = 7),
        Scene(
            "after-7", "date.7",
            listOf(
                Line(Speaker.YLVA, "after.7.1", Shot.PAPER),
                Line(Speaker.YLVA, "after.7.2", Shot.RUNNER),
                Line(Speaker.TOVE, "after.7.3", Shot.BENCH),
                Line(Speaker.YLVA, "after.7.4", Shot.RUNNER),
                Line(Speaker.TOVE, "after.7.5", Shot.BENCH),
                Line(Speaker.YLVA, "after.7.6", Shot.RUNNER),
                Line(Speaker.YLVA, "after.7.7", Shot.RUNNER, { it.answers["channel"] == 0 }),
                Line(Speaker.YLVA, "after.7.8", Shot.RUNNER, { it.answers["channel"] == 1 }),
            ),
            question = Question("channel", after = "after.7.6"),
        ),
        Scene(
            "before-8", "date.8",
            listOf(
                Line(Speaker.TOVE, "job.8.1", Shot.FIREWORKS),
                Line(Speaker.TOVE, "job.8.2", Shot.BENCH),
                Line(Speaker.YLVA, "job.8.3", Shot.RUNNER),
                Line(Speaker.TOVE, "job.8.4", Shot.BENCH),
                Line(Speaker.TOVE, "job.8.5", Shot.BENCH),
                Line(Speaker.YLVA, "job.8.6", Shot.RUNNER),
                Line(Speaker.TOVE, "job.8.7", Shot.BENCH),
            ),
        ),
        Job("job-8", mission = 8),
        Scene(
            "after-8", "date.8",
            listOf(
                Line(Speaker.YLVA, "after.8.1", Shot.PAPER),
                Line(Speaker.YLVA, "after.8.2", Shot.PAPER),
                Line(Speaker.TOVE, "after.8.3", Shot.BENCH),
                Line(Speaker.YLVA, "after.8.4", Shot.RUNNER),
                Line(Speaker.TOVE, "after.8.5", Shot.BENCH),
                Line(Speaker.YLVA, "tell.ask", Shot.RUNNER, { !it.hadGuessed }),
                Line(Speaker.YLVA, "tell.form.1", Shot.PAPER, { it.hadGuessed }),
                Line(Speaker.YLVA, "tell.form.2", Shot.EYES, { it.hadGuessed }),
                Line(Speaker.YLVA, "tell.yes.1", Shot.RUNNER, { it.wasTold && !it.hadGuessed }),
                Line(Speaker.YLVA, "tell.yes.2", Shot.EYES, { it.wasTold && !it.hadGuessed }),
                Line(Speaker.YLVA, "tell.3", Shot.EYES, { it.wasTold }),
                Line(Speaker.TOVE, "tell.4", Shot.BENCH, { it.wasTold }),
                Line(Speaker.TOVE, "tell.5", Shot.BENCH, { it.wasTold }),
                Line(Speaker.YLVA, "tell.6", Shot.RUNNER, { it.wasTold }),
                Line(Speaker.TOVE, "tell.7", Shot.BENCH, { it.wasTold }),
                Line(Speaker.YLVA, "tell.8", Shot.RUNNER, { it.wasTold }),
                Line(Speaker.YLVA, "tell.no.1", Shot.RUNNER, { it.answers["tell"] == 1 && !it.hadGuessed }),
                Line(Speaker.YLVA, "tell.no.2", Shot.FIREWORKS, { it.answers["tell"] == 1 && !it.hadGuessed }),
            ),
            question = Question("tell", after = "tell.ask"),
        ),
        Scene(
            "before-9", "date.9",
            listOf(
                Line(Speaker.YLVA, "job.9.1", Shot.RUNNER),
                Line(Speaker.TOVE, "job.9.2", Shot.BENCH),
                Line(Speaker.YLVA, "job.9.3", Shot.RUNNER),
                Line(Speaker.TOVE, "job.9.4", Shot.BENCH),
            ),
        ),
        Job("job-9", mission = 9),
        Scene(
            "after-9", "date.9",
            listOf(
                Line(Speaker.YLVA, "after.9.1", Shot.CRADLE),
                Line(Speaker.YLVA, "after.9.no.1", Shot.CRADLE, { !it.wasTold }),
                Line(Speaker.TOVE, "after.9.no.2", Shot.BENCH, { !it.wasTold }),
                Line(Speaker.YLVA, "after.9.no.3", Shot.RUNNER, { !it.wasTold }),
                Line(Speaker.YLVA, "after.9.yes.1", Shot.CRADLE, { it.wasTold }),
                Line(Speaker.TOVE, "after.9.yes.2", Shot.BENCH, { it.wasTold }),
                Line(Speaker.YLVA, "after.9.yes.3", Shot.RUNNER, { it.wasTold }),
            ),
        ),
        Scene(
            "before-10", "date.10",
            listOf(
                Line(Speaker.YLVA, "job.10.1", Shot.FENCE),
                Line(Speaker.TOVE, "job.10.2", Shot.FENCE),
                Line(Speaker.TOVE, "job.10.3", Shot.FENCE),
                Line(Speaker.YLVA, "job.10.4", Shot.FENCE),
                Line(Speaker.TOVE, "job.10.5", Shot.FENCE),
                Line(Speaker.YLVA, "job.10.6", Shot.FENCE),
            ),
        ),
        Job("job-10", mission = 10),
        Scene(
            "letter", "date.10",
            listOf(
                Line(Speaker.BRANDT, "letter.1", Shot.DESK),
                Line(Speaker.BRANDT, "letter.2", Shot.DESK),
                Line(Speaker.BRANDT, "letter.3", Shot.DESK),
                Line(Speaker.BRANDT, "letter.wrong", Shot.DESK, { (it.answers["heat"] ?: 0) != 0 }),
                Line(Speaker.BRANDT, "letter.4", Shot.DESK),
                Line(Speaker.BRANDT, "letter.5", Shot.DESK),
                Line(Speaker.BRANDT, "letter.6", Shot.WINDOW),
            ),
            question = Question("heat", after = "letter.3", isNumber = true),
        ),
        Finale("finale"),
    )

    /** Where a saved game continues. Version 0.1.0 ended with a stage that no longer exists. */
    fun indexOf(name: String): Int =
        stages.indexOfFirst { it.name == if (name == "preview") "before-2" else name }.coerceAtLeast(0)

    /** Goes to the beginning of a stage. What it asks is asked again even if there is an answer from an earlier time. */
    fun begin(profile: Profile, index: Int) {
        val stage = stages[index]
        profile.furthest = stages[maxOf(furthest(profile), index)].name
        profile.stage = stage.name
        profile.line = 0
        profile.again = if (stage !is Scene) "" else if (stage.callsignAfter != null) Profile.CALLSIGN else stage.question?.id.orEmpty()
    }

    /** Games saved before version 1.1.0 only have the current stage. */
    private fun furthest(profile: Profile): Int = maxOf(indexOf(profile.furthest), indexOf(profile.stage))

    private fun indexOf(mission: Int): Int = stages.indexOfFirst { it is Job && it.mission == mission }

    /** The conversation before a mission is part of it. */
    fun startOf(mission: Int, withStory: Boolean): Int = indexOf(mission) - if (withStory) 1 else 0

    /** How many missions the player has reached, or at least the conversation before them. */
    fun missionsReached(profile: Profile): Int =
        if (!profile.hasProgress) 0 else stages.count { it is Job && startOf(it.mission, withStory = true) <= furthest(profile) }

    /** False if only the conversation before the mission has been reached. */
    fun hasSeen(profile: Profile, mission: Int): Boolean = profile.hasProgress && indexOf(mission) <= furthest(profile)
}
