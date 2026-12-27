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

import io.github.gaab7564.noisefloor.core.sim.Ambient
import io.github.gaab7564.noisefloor.core.sim.Device
import io.github.gaab7564.noisefloor.core.sim.Microphone
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.Par
import io.github.gaab7564.noisefloor.core.sim.ThermalCamera
import io.github.gaab7564.noisefloor.core.world.Building
import io.github.gaab7564.noisefloor.core.world.Material.CONCRETE
import io.github.gaab7564.noisefloor.core.world.Material.PARTITION
import io.github.gaab7564.noisefloor.core.world.RoomStyle
import io.github.gaab7564.noisefloor.core.world.building

/** Mission 3. */
internal object Mission03 {
    private const val DISK = 0

    class Numbers(
        val suit: Double,
        val tunnelAir: Double,
        val tunnelMicrophone: Int,
        val tunnelNoise: Double,
        val ladder: Int,
        val aisleAir: Double,
        val aisleMicrophone: Int,
        val aisleNoise: Double,
        val disk: Int,
        val timeLimit: Int,
        val battery: Int,
        val par: Par,
    )

    private val variants = listOf(
        Numbers(5.9, 25.2, 15, 28.6, 17, 35.4, 21, 41.1, 24, 49, 11900, Par(45, 11820, 49, 11100)),
        Numbers(11.6, 24.9, 16, 28.3, 18, 36.0, 23, 41.0, 23, 50, 11750, Par(46, 11640, 50, 10920)),
        Numbers(10.9, 22.6, 14, 31.4, 15, 37.1, 20, 42.6, 25, 48, 15300, Par(44, 15180, 48, 14460)),
    )

    private fun house(numbers: Numbers): Building = building(width = 30, height = 9) {
        val ladder = numbers.ladder
        val aisle = ladder + 2

        room("tunnel", 0..29, 6..8, numbers.tunnelAir, RoomStyle.PLANT)
        room("yard", 0..11, 0..5, -15.0, RoomStyle.STREET)
        room("roof", 12..27, 0..2, -15.0, RoomStyle.ROOF)
        room("landing", 12 until aisle, 3..5, numbers.tunnelAir, RoomStyle.STORE)
        room("aisle", aisle..27, 3..5, numbers.aisleAir, RoomStyle.DATA_HALL)
        room("escape", 28..29, 0..5, -15.0, RoomStyle.STREET)

        slab(6, 0..29, CONCRETE)
        slab(3, 12..27, CONCRETE)
        wall(12, 3..5, CONCRETE)
        wall(aisle, 3..5, PARTITION)
        wall(28, 3..5, CONCRETE)
        floor(8, 0..29)
        ladder(ladder, 5..8)
        floor(5, 12..29)
    }

    fun build(variant: Int, numbers: Numbers = variants[variant]): Mission {
        val house = house(numbers)
        return Mission(
            number = 3,
            variant = variant,
            building = house,
            start = house.cell(4, 8),
            exit = house.cell(29, 5),
            suitAtStart = numbers.suit,
            timeLimit = numbers.timeLimit,
            battery = numbers.battery,
            sensors = listOf(
                Microphone("M1", house.cell(numbers.tunnelMicrophone, 6), Ambient(numbers.tunnelNoise)),
                Microphone("M2", house.cell(numbers.aisleMicrophone, 3), Ambient(numbers.aisleNoise)),
                ThermalCamera("T1", house.cell(numbers.ladder + 2, 3), left = numbers.ladder + 2, top = 3, right = 28, bottom = 6, contrast = 3.0),
            ),
            devices = listOf(Device("disk", house.cell(numbers.disk, 5), seconds = 4, sets = DISK)),
            objective = 1 shl DISK,
            par = numbers.par,
        )
    }
}
