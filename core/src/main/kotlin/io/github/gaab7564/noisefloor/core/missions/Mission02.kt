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
import io.github.gaab7564.noisefloor.core.sim.NoiseEvent
import io.github.gaab7564.noisefloor.core.sim.Par
import io.github.gaab7564.noisefloor.core.sim.ThermalCamera
import io.github.gaab7564.noisefloor.core.world.Building
import io.github.gaab7564.noisefloor.core.world.Material.CONCRETE
import io.github.gaab7564.noisefloor.core.world.Material.PARTITION
import io.github.gaab7564.noisefloor.core.world.RoomStyle
import io.github.gaab7564.noisefloor.core.world.building

/** Mission 2. */
internal object Mission02 {
    private const val TAPE = 0

    class Numbers(
        val lock: Int,
        val hallMicrophone: Int,
        val hallNoise: Double,
        val choirFrom: Int,
        val choirTo: Int,
        val choirInHall: Double,
        val aisleAir: Double,
        val aisleMicrophone: Int,
        val aisleNoise: Double,
        val choirInAisle: Double,
        val drive: Int,
        val timeLimit: Int,
        val battery: Int,
        val par: Par,
    )

    private val variants = listOf(
        Numbers(17, 12, 27.5, 4, 11, 53.4, 7.5, 25, 34.2, 38.0, 27, 63, 10300, Par(59, 10140, 63, 7620)),
        Numbers(16, 12, 27.3, 3, 12, 51.2, 7.1, 23, 33.7, 36.4, 28, 65, 9350, Par(61, 8580, 65, 6840)),
        Numbers(15, 11, 28.7, 3, 9, 51.7, 6.1, 21, 34.8, 37.1, 28, 66, 9450, Par(62, 8220, 66, 7260)),
    )

    private fun house(numbers: Numbers): Building = building(width = 32, height = 6) {
        val lock = numbers.lock
        val aisle = lock + 4

        room("roof", 0..29, 0..2, -12.0, RoomStyle.ROOF)
        room("vestry", 0..1, 3..5, 21.0, RoomStyle.OFFICE)
        room("escape", 30..31, 0..5, -12.0, RoomStyle.STREET)
        room("foyer", 2 until lock, 3..5, 21.0, RoomStyle.HALL)
        room("lock", lock until aisle, 3..5, numbers.aisleAir, RoomStyle.STORE)
        room("aisle", aisle..29, 3..5, numbers.aisleAir, RoomStyle.DATA_HALL)

        wall(2, 3..5, CONCRETE)
        wall(lock, 3..5, PARTITION)
        wall(aisle, 3..5, PARTITION)
        wall(30, 3..5, CONCRETE)
        slab(3, 0..29, CONCRETE)
        floor(5, 0..31)
    }

    fun build(variant: Int, numbers: Numbers = variants[variant]): Mission {
        val house = house(numbers)
        fun choir(level: Double) = listOf(NoiseEvent("choir", numbers.choirFrom, numbers.choirTo, level))
        return Mission(
            number = 2,
            variant = variant,
            building = house,
            start = house.cell(0, 5),
            exit = house.cell(31, 5),
            suitAtStart = 21.0,
            timeLimit = numbers.timeLimit,
            battery = numbers.battery,
            sensors = listOf(
                Microphone("M1", house.cell(numbers.hallMicrophone, 3), Ambient(numbers.hallNoise, choir(numbers.choirInHall))),
                Microphone("M2", house.cell(numbers.aisleMicrophone, 3), Ambient(numbers.aisleNoise, choir(numbers.choirInAisle))),
                ThermalCamera("T1", house.cell(numbers.lock + 4, 3), left = numbers.lock + 4, top = 3, right = 30, bottom = 6, contrast = 3.0),
            ),
            devices = listOf(Device("drive", house.cell(numbers.drive, 5), seconds = 4, sets = TAPE)),
            objective = 1 shl TAPE,
            par = numbers.par,
        )
    }
}
