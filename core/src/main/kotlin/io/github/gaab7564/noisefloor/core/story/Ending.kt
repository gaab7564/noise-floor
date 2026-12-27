// SPDX-License-Identifier: MIT
//
// NOISE FLOOR - the last pages.
//
// The last stage has no choices of its own: it follows from the answers given on the way. It has three
// parts, and each part has its lines, in the format used by the rest of the story.
//
//   before   what is said on the ground
//   flight   what is said after the start
//   close    the last words
//
// The pictures are in the ui module and the words are in the text folder.
//
// Conventions
//   - No line contains a digit, because one of the answers takes the numbers off the screen.
//   - Every ending can be reached. The tests play all of them.
//
// Reading further spoils the story.

package io.github.gaab7564.noisefloor.core.story

import io.github.gaab7564.noisefloor.core.save.Memory
import io.github.gaab7564.noisefloor.core.save.Profile

enum class Ending(val before: List<Line>, val flight: List<Line>, val close: Line) {
    KNOWING(
        listOf(said("end.1"), said("end.know.1"), said("end.know.2"), said("end.know.3", Speaker.TOVE), said("end.know.4")),
        listOf(said("end.know.5")),
        said("end.know.6"),
    ),
    STAYING(
        listOf(said("end.1"), said("end.stay.1"), said("end.stay.2", Speaker.TOVE), said("end.stay.3"), said("end.stay.4")),
        listOf(said("end.stay.5")),
        said("end.stay.6"),
    ),
    UNTOLD(
        listOf(said("end.1"), said("end.last.1", Speaker.TOVE), said("end.last.2")),
        listOf(said("end.last.3"), said("end.last.4")),
        said("end.last.5"),
    ),
    ;

    val isLeaving: Boolean get() = this != STAYING

    companion object {
        fun of(profile: Profile): Ending = when {
            !profile.wasTold -> UNTOLD
            profile.answers["song"] == 1 -> STAYING
            else -> KNOWING
        }

        /** What stays on the title screen. */
        fun memory(profile: Profile): Memory = when {
            !of(profile).isLeaving -> Memory.DAYLIGHT
            profile.answers["channel"] == 0 -> Memory.DISTANCE
            else -> Memory.NONE
        }
    }
}

private fun said(key: String, speaker: Speaker = Speaker.YLVA) = Line(speaker, key, Shot.FENCE)
