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
import io.github.gaab7564.noisefloor.core.sim.Breaker
import io.github.gaab7564.noisefloor.core.sim.Device
import io.github.gaab7564.noisefloor.core.sim.Load
import io.github.gaab7564.noisefloor.core.sim.Microphone
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.Par
import io.github.gaab7564.noisefloor.core.sim.PowerBus
import io.github.gaab7564.noisefloor.core.sim.Probe
import io.github.gaab7564.noisefloor.core.sim.ThermalCamera
import io.github.gaab7564.noisefloor.core.world.Building
import io.github.gaab7564.noisefloor.core.world.Material.CONCRETE
import io.github.gaab7564.noisefloor.core.world.Material.PARTITION
import io.github.gaab7564.noisefloor.core.world.RoomStyle
import io.github.gaab7564.noisefloor.core.world.building

/** Mission 4. */
internal object Mission04 {
    private const val FOLDER = 0
    private const val CUT = 1
    private const val OVEN = 2
    private const val HEATER = 3
    private const val KETTLE = 4

    class Numbers(
        val base: Int,
        val ovenAt: Int,
        val oven: Int,
        val heaterAt: Int,
        val heater: Int,
        val kettleAt: Int,
        val kettle: Int,
        val officeMicrophone: Int,
        val officeNoise: Double,
        val ladder: Int,
        val timeConstant: Double,
        val minimum: Double,
        val generatorDelay: Int,
        val viewTo: Int,
        val archiveMicrophone: Int,
        val archiveNoise: Double,
        val folder: Int,
        val timeLimit: Int,
        val battery: Int,
        val par: Par,
    )

    private val variants = listOf(
        Numbers(800, 10, 2100, 4, 1400, 13, 900, 7, 32.5, 15, 11.3, 11.3, 17, 23, 23, 24.2, 24, 50, 11800, Par(47, 11700, 50, 10740)),
        Numbers(800, 8, 2000, 6, 1200, 14, 1000, 6, 28.5, 16, 14.3, 11.5, 20, 22, 27, 26.2, 26, 54, 11100, Par(51, 10980, 54, 10020)),
        Numbers(600, 14, 1800, 5, 1500, 10, 800, 12, 31.8, 17, 11.9, 13.9, 16, 25, 25, 26.6, 24, 51, 11400, Par(48, 11100, 51, 10560)),
    )

    private fun house(numbers: Numbers): Building = building(width = 30, height = 9) {
        val ladder = numbers.ladder
        val archive = ladder + 2

        room("yard", 0..1, 0..8, -16.0, RoomStyle.STREET)
        room("roof", 2..27, 0..2, -16.0, RoomStyle.ROOF)
        room("escape", 28..29, 0..8, -16.0, RoomStyle.STREET)
        room("canteen", 2..27, 6..8, 20.0, RoomStyle.OFFICE)
        room("landing", 2 until archive, 3..5, 20.0, RoomStyle.HALL)
        room("archive", archive..27, 3..5, 7.0, RoomStyle.STORE)

        slab(3, 2..27, CONCRETE)
        slab(6, 2..27, CONCRETE)
        wall(2, 3..8, CONCRETE)
        wall(archive, 3..5, PARTITION)
        wall(28, 3..8, CONCRETE)
        floor(8, 0..ladder)
        ladder(ladder, 5..8)
        floor(5, ladder..28)
        ladder(28, 5..8)
        floor(8, 28..29)
    }

    fun build(variant: Int, numbers: Numbers = variants[variant]): Mission {
        val house = house(numbers)
        val bus = PowerBus(
            cell = house.cell(numbers.ladder - 3, 3), slot = 0, volts = 24.0, minimum = numbers.minimum, timeConstant = numbers.timeConstant,
            cutFlag = CUT, generatorDelay = numbers.generatorDelay,
        )
        val loads = listOf(Load(OVEN, numbers.oven), Load(HEATER, numbers.heater), Load(KETTLE, numbers.kettle))
        return Mission(
            number = 4,
            variant = variant,
            building = house,
            start = house.cell(0, 8),
            exit = house.cell(29, 8),
            suitAtStart = -16.0,
            timeLimit = numbers.timeLimit,
            battery = numbers.battery,
            sensors = listOf(
                Microphone("M1", house.cell(numbers.officeMicrophone, 6), Ambient(numbers.officeNoise)),
                Microphone("M2", house.cell(numbers.archiveMicrophone, 3), Ambient(numbers.archiveNoise), onBus = true),
                ThermalCamera("T1", house.cell(numbers.ladder + 2, 3), numbers.ladder + 2, 3, numbers.viewTo, 6, contrast = 3.0, onBus = true),
            ),
            devices = listOf(
                Device("oven", house.cell(numbers.ovenAt, 8), seconds = 2, sets = OVEN),
                Device("heater", house.cell(numbers.heaterAt, 8), seconds = 2, sets = HEATER),
                Device("kettle", house.cell(numbers.kettleAt, 8), seconds = 2, sets = KETTLE),
                Device("folder", house.cell(numbers.folder, 5), seconds = 3, sets = FOLDER),
            ),
            objective = 1 shl FOLDER,
            par = numbers.par,
            analogCount = 1,
            bus = bus,
            specials = listOf(Breaker(house.cell(2, 7), volts = 230, amperes = 16, base = numbers.base, loads = loads, cutFlag = CUT)),
            probe = Probe.Discharge(bus),
        )
    }
}
