// SPDX-License-Identifier: MIT
//
// NOISE FLOOR - mission catalogue.
//
// The rest of the game asks this file for a mission by number and variant and never refers to the files
// of the single missions. To add a mission, write its file and add it to the list.
//
// Conventions
//   - Missions are numbered from 1.
//   - Variants are numbered from 0. After a failure the game loads the next one and starts again from
//     the first after the last.
//   - A mission is built when it is needed: its tables take a few hundred kilobytes.
//
// The files in this folder spoil the game.

package io.github.gaab7564.noisefloor.core.missions

import io.github.gaab7564.noisefloor.core.sim.Mission

object Missions {
    const val VARIANTS = 3

    private val builders: List<(variant: Int) -> Mission> = listOf(
        { Mission01.build(it) },
        { Mission02.build(it) },
        { Mission03.build(it) },
        { Mission04.build(it) },
        { Mission05.build(it) },
        { Mission06.build(it) },
        { Mission07.build(it) },
        { Mission08.build(it) },
        { Mission09.build(it) },
        { Mission10.build(it) },
    )

    val count: Int get() = builders.size

    fun load(number: Int, variant: Int): Mission = builders[number - 1](variant)
}
