// SPDX-License-Identifier: MIT
//
// NOISE FLOOR - mission data.
//
// Every file in this folder describes one mission: the building, the instruments, the devices and three
// sets of numbers. The structure is the same in the three variants and only the numbers change, so a
// player who fails cannot succeed by trying again without thinking.
//
// Conventions
//   - Coordinates are metres from the top left corner of the map. Rows grow downwards.
//   - A storey is three metres high and its floor is the lowest of its three rows.
//   - Levels are in decibels, temperatures in degrees Celsius, energies in joules, times in seconds.
//   - "par" holds the best results found by the solver. The tests compute them again.
//
// Reading further spoils the mission.

package io.github.gaab7564.noisefloor.core.missions

import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.Device
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.Par
import io.github.gaab7564.noisefloor.core.sim.ThermalCamera
import io.github.gaab7564.noisefloor.core.world.Building
import io.github.gaab7564.noisefloor.core.world.Material
import io.github.gaab7564.noisefloor.core.world.Material.CONCRETE
import io.github.gaab7564.noisefloor.core.world.RoomStyle
import io.github.gaab7564.noisefloor.core.world.building

/** Mission 8. */
internal object Mission08 {
    private const val CERTIFICATE = 0
    private const val HOLE = 1

    /** Seconds of drilling. */
    private const val DEPTH = 8

    class Numbers(
        val first: Int,
        val second: Int,
        val pairNoise: Double,
        val pane: Int,
        val paneMaterial: Material,
        val upperAir: Double,
        val ladder: Int,
        val corridorAir: Double,
        val timeLimit: Int,
        val battery: Int,
        val par: Par,
    )

    private val variants = listOf(
        Numbers(3, 24, 29.4, 19, Material.GLASS, 14.5, 24, 4.7, 112, 8200, Par(105, 8160, 112, 6720)),
        Numbers(6, 25, 28.8, 20, Material.GLASS, 18.6, 19, 5.8, 96, 5950, Par(91, 5580, 96, 4860)),
        Numbers(5, 29, 31.7, 22, Material.GLASS, 14.5, 22, 2.6, 91, 6750, Par(86, 6540, 91, 5460)),
    )

    /** Length of the corridor in front of the camera, in metres. */
    private const val CORRIDOR = 12

    private fun house(numbers: Numbers): Building = building(width = 32, height = 9) {
        val ladder = numbers.ladder

        room("escape", 0..1, 0..8, -21.0, RoomStyle.STREET)
        room("roof", 2..31, 0..2, -21.0, RoomStyle.ROOF)
        room("gallery", 2..31, 3..5, numbers.upperAir, RoomStyle.PLANT)
        room("vault", 2..2, 6..8, numbers.corridorAir, RoomStyle.STORE)
        room("corridor", 3..2 + CORRIDOR, 6..8, numbers.corridorAir, RoomStyle.STORE)
        room("lock", 3 + CORRIDOR..31, 6..8, numbers.corridorAir, RoomStyle.LAB)

        slab(3, 2..31, CONCRETE)
        slab(6, 2..31, CONCRETE)
        wall(2, 3..8, CONCRETE)
        wall(numbers.pane, 3..5, numbers.paneMaterial)
        wall(3 + CORRIDOR, 6..8, CONCRETE)
        floor(5, 2..31)
        ladder(ladder, 5..8)
        floor(8, 0..ladder)
    }

    fun build(variant: Int, numbers: Numbers = variants[variant]): Mission {
        val house = house(numbers)
        return Mission(
            number = 8,
            variant = variant,
            building = house,
            start = house.cell(30, 5),
            exit = house.cell(0, 8),
            suitAtStart = numbers.upperAir,
            timeLimit = numbers.timeLimit,
            battery = numbers.battery,
            sensors = listOf(
                MicrophonePair("P1", house.cell(numbers.first, 3), house.cell(numbers.second, 3), numbers.pairNoise),
                ThermalCamera("T1", house.cell(3, 6), left = 3, top = 6, right = 3 + CORRIDOR, bottom = 9, contrast = 1.5),
            ),
            devices = listOf(Device("safe", house.cell(3, 8), seconds = 4, sets = CERTIFICATE, needs = 1 shl HOLE)),
            objective = 1 shl CERTIFICATE,
            par = numbers.par,
            acts = Mission.BASIC_ACTS + Act.DRILL,
            analogCount = 1,
            specials = listOf(Drilling((3..29).map { house.cell(it, 5) }.toSet(), DEPTH, slot = 0, doneFlag = HOLE)),
        )
    }
}
