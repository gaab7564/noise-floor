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

enum class Speaker(val key: String) { YLVA("speaker.ylva"), TOVE("speaker.tove") }

/** What the camera shows. */
enum class Shot(val place: String) {
    LAKE("place.lake"),
    BENCH("place.workshop"),
    RUNNER("place.workshop"),
    RESISTOR("place.workshop"),
}

class Line(val speaker: Speaker, val key: String, val shot: Shot)

sealed class Stage {
    abstract val name: String
}

/** A dialogue. After the line [callsignAfter] the player chooses a callsign. */
class Scene(override val name: String, val date: String, val lines: List<Line>, val callsignAfter: String? = null) : Stage()

/** A mission, from the briefing to the report. */
class Job(override val name: String, val mission: Int) : Stage()

/** The last stage written so far. */
class Preview(override val name: String) : Stage()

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
            ),
        ),
        Preview("preview"),
    )

    fun indexOf(name: String): Int = stages.indexOfFirst { it.name == name }.coerceAtLeast(0)
}
