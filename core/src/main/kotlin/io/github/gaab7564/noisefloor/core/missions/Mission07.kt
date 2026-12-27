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
import io.github.gaab7564.noisefloor.core.sim.Ambient
import io.github.gaab7564.noisefloor.core.sim.Device
import io.github.gaab7564.noisefloor.core.sim.Microphone
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.NoiseEvent
import io.github.gaab7564.noisefloor.core.sim.Par
import io.github.gaab7564.noisefloor.core.sim.RadioMonitor
import io.github.gaab7564.noisefloor.core.world.Building
import io.github.gaab7564.noisefloor.core.world.Material.CONCRETE
import io.github.gaab7564.noisefloor.core.world.Material.GLASS
import io.github.gaab7564.noisefloor.core.world.Material.PARTITION
import io.github.gaab7564.noisefloor.core.world.RoomStyle
import io.github.gaab7564.noisefloor.core.world.building

/** Mission 7. */
internal object Mission07 {
    private const val MANIFEST = 0
    private const val LINK = 1

    class Numbers(
        val hallMicrophone: Int,
        val hallNoise: Double,
        val ladder: Int,
        val partition: Int,
        val receiver: Int,
        val window: Int,
        val monitor: Int,
        val upperMicrophone: Int,
        val upperNoise: Double,
        val data: Double,
        val radioNoise: Double,
        val stormFrom: Int,
        val stormTo: Int,
        val stormNoise: Double,
        val stormLimit: Double,
        val printer: Int,
        val timeLimit: Int,
        val battery: Int,
        val par: Par,
    )

    private val variants = listOf(
        Numbers(6, 30.8, 12, 16, 22, 22, 18, 14, 29.1, 45.0, 0.3, 24, 42, 1.2, 1.6, 17, 76, 11600, Par(73, 11580, 76, 11040)),
        Numbers(5, 28.2, 11, 14, 16, 18, 20, 11, 27.7, 35.0, 0.2, 19, 39, 0.8, 1.3, 20, 58, 10150, Par(55, 9720, 58, 8340)),
        Numbers(8, 29.4, 11, 15, 23, 21, 13, 16, 30.5, 40.0, 0.4, 31, 50, 1.0, 1.9, 15, 79, 9250, Par(76, 8700, 79, 8160)),
    )

    private fun house(numbers: Numbers): Building = building(width = 30, height = 9) {
        val ladder = numbers.ladder

        room("yard", 0..1, 0..8, -19.0, RoomStyle.STREET)
        room("roof", 2..27, 0..2, -19.0, RoomStyle.ROOF)
        room("escape", 28..29, 0..8, -19.0, RoomStyle.STREET)
        room("lobby", 2..27, 6..8, 19.0, RoomStyle.HALL)
        room("office", 2 until numbers.partition, 3..5, 19.0, RoomStyle.OFFICE)
        room("control", numbers.partition..27, 3..5, 17.0, RoomStyle.DATA_HALL)

        slab(3, 2..27, CONCRETE)
        slab(6, 2..27, CONCRETE)
        wall(2, 3..8, CONCRETE)
        wall(numbers.partition, 3..5, PARTITION)
        wall(numbers.window, 3..5, GLASS)
        wall(28, 3..8, CONCRETE)
        floor(8, 0..ladder)
        ladder(ladder, 5..8)
        floor(5, 2..28)
        ladder(28, 5..8)
        floor(8, 28..29)
    }

    fun build(variant: Int, numbers: Numbers = variants[variant]): Mission {
        val house = house(numbers)
        fun storm(level: Double) = NoiseEvent("storm", numbers.stormFrom, numbers.stormTo, level)
        return Mission(
            number = 7,
            variant = variant,
            building = house,
            start = house.cell(0, 8),
            exit = house.cell(29, 8),
            suitAtStart = -19.0,
            timeLimit = numbers.timeLimit,
            battery = numbers.battery,
            sensors = listOf(
                Microphone("M1", house.cell(numbers.hallMicrophone, 6), Ambient(numbers.hallNoise)),
                Microphone("M2", house.cell(numbers.upperMicrophone, 3), Ambient(numbers.upperNoise)),
                RadioMonitor("W1", house.cell(numbers.monitor, 3), sensitivity = 0.45, raised = storm(numbers.stormLimit)),
            ),
            devices = listOf(Device("printer", house.cell(numbers.printer, 5), seconds = 3, sets = MANIFEST, needs = 1 shl LINK)),
            objective = 1 shl MANIFEST,
            par = numbers.par,
            acts = Mission.BASIC_ACTS + Act.TRANSMIT,
            analogCount = 1,
            specials = listOf(
                RadioLink(
                    "RX", house.cell(numbers.receiver, 3), slot = 0, doneFlag = LINK, minimum = 1.8, bandwidth = 2.0,
                    data = numbers.data, noise = numbers.radioNoise, storm = storm(numbers.stormNoise),
                ),
            ),
        )
    }
}
