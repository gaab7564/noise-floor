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
import io.github.gaab7564.noisefloor.core.world.Building
import io.github.gaab7564.noisefloor.core.world.Material.CONCRETE
import io.github.gaab7564.noisefloor.core.world.Material.PARTITION
import io.github.gaab7564.noisefloor.core.world.RoomStyle
import io.github.gaab7564.noisefloor.core.world.building

private const val RESISTOR = 0

private class Numbers(
    val hallMicrophone: Int,
    val hallNoise: Double,
    val ladder: Int,
    val partition: Int,
    val labMicrophone: Int,
    val labNoise: Double,
    val cabinet: Int,
    val timeLimit: Int,
    val battery: Int,
    val par: Par,
)

private val VARIANTS = listOf(
    Numbers(7, 31.6, 13, 19, 24, 29.5, 25, 52, 8900, Par(50, 8460, 52, 7680)),
    Numbers(9, 28.4, 12, 20, 22, 26.7, 26, 59, 7400, Par(55, 7140, 59, 6420)),
    Numbers(10, 30.3, 12, 17, 23, 27.2, 21, 57, 8200, Par(54, 7740, 57, 6780)),
)

private fun house(numbers: Numbers): Building = building(width = 30, height = 9) {
    val ladder = numbers.ladder
    val partition = numbers.partition

    room("yard", 0..2, 0..8, -14.0, RoomStyle.STREET)
    room("roof", 3..27, 0..2, -14.0, RoomStyle.ROOF)
    room("escape", 28..29, 0..8, -14.0, RoomStyle.STREET)
    room("hall", 3..27, 6..8, 18.0, RoomStyle.HALL)
    room("corridor", 3 until partition, 3..5, 18.0, RoomStyle.OFFICE)
    room("lab", partition..27, 3..5, 18.0, RoomStyle.LAB)

    wall(3, 3..8, CONCRETE)
    wall(28, 3..8, CONCRETE)
    wall(partition, 3..5, PARTITION)
    slab(3, 3..27, CONCRETE)
    slab(6, 3..27, CONCRETE)

    floor(8, 0..ladder)
    ladder(ladder, 5..8)
    floor(5, ladder..28)
    ladder(28, 5..8)
    floor(8, 28..29)
}

/** Mission 1. */
fun mission01(variant: Int): Mission {
    val numbers = VARIANTS[variant]
    val house = house(numbers)
    return Mission(
        number = 1,
        variant = variant,
        building = house,
        start = house.cell(1, 8),
        exit = house.cell(29, 8),
        suitAtStart = -14.0,
        timeLimit = numbers.timeLimit,
        battery = numbers.battery,
        sensors = listOf(
            Microphone("M1", house.cell(numbers.hallMicrophone, 6), Ambient(numbers.hallNoise)),
            Microphone("M2", house.cell(numbers.labMicrophone, 3), Ambient(numbers.labNoise)),
        ),
        devices = listOf(Device("cabinet", house.cell(numbers.cabinet, 5), seconds = 3, sets = RESISTOR)),
        objective = 1 shl RESISTOR,
        par = numbers.par,
    )
}
