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
import io.github.gaab7564.noisefloor.core.sim.NumberField
import io.github.gaab7564.noisefloor.core.sim.Par
import io.github.gaab7564.noisefloor.core.sim.PowerBus
import io.github.gaab7564.noisefloor.core.sim.ThermalCamera
import io.github.gaab7564.noisefloor.core.world.Building
import io.github.gaab7564.noisefloor.core.world.Material.CONCRETE
import io.github.gaab7564.noisefloor.core.world.Material.PARTITION
import io.github.gaab7564.noisefloor.core.world.RoomStyle
import io.github.gaab7564.noisefloor.core.world.building

/** Mission 10. */
internal object Mission10 {
    private const val COUNTDOWN = 0
    private const val CUT = 1

    /** Index of the console in the list of devices. */
    private const val CONSOLE = 1

    /** Seconds between two starts of the pump. */
    private const val PUMP_CYCLE = 24

    class Numbers(
        val relayAltitude: Int,
        val relayOverhead: Int,
        val observerAltitude: Int,
        val observerOverhead: Int,
        val minute: Int,
        val tunnelMicrophone: Int,
        val tunnelNoise: Double,
        val pumpFrom: Int,
        val pumpSeconds: Int,
        val pumpNoise: Double,
        val ladder: Int,
        val timeConstant: Double,
        val generatorDelay: Int,
        val controlAir: Double,
        val controlNoise: Double,
        val armAir: Double,
        val armMicrophone: Int,
        val armNoise: Double,
        val timeLimit: Int,
        val battery: Int,
        val par: Par,
    )

    private val variants = listOf(
        Numbers(1100, 31, 500, 37, 241, 13, 30.2, 19, 8, 49.5, 16, 12.3, 19, 23.8, 29.2, -10.5, 33, 30.1, 92, 9650, Par(87, 9540, 92, 7680)),
        Numbers(1150, 18, 500, 26, 231, 12, 27.6, 16, 6, 49.8, 17, 12.2, 20, 26.6, 29.3, -9.1, 32, 28.2, 90, 11100, Par(86, 10080, 89, 9180)),
        Numbers(1150, 27, 600, 33, 240, 7, 31.7, 8, 9, 48.4, 16, 10.8, 19, 26.9, 29.3, -12.3, 31, 29.7, 86, 12900, Par(82, 11700, 86, 10260)),
    )

    private const val TUNNEL_AIR = 15.0

    private fun house(numbers: Numbers): Building = building(width = 36, height = 9) {
        val control = numbers.ladder + 2
        val lock = control + 7
        val arm = lock + 3

        room("tunnel", 0..35, 6..8, TUNNEL_AIR, RoomStyle.PLANT)
        room("yard", 0..11, 0..5, numbers.armAir, RoomStyle.STREET)
        room("roof", 12 until arm, 0..2, numbers.armAir, RoomStyle.ROOF)
        room("landing", 12 until control, 3..5, TUNNEL_AIR, RoomStyle.STORE)
        room("control", control until lock, 3..5, numbers.controlAir, RoomStyle.LAB)
        room("lock", lock until arm, 3..5, numbers.armAir, RoomStyle.STORE)
        room("arm", arm..35, 0..5, numbers.armAir, RoomStyle.GANTRY)

        slab(6, 0..35, CONCRETE)
        slab(3, 12 until arm, CONCRETE)
        wall(12, 3..5, CONCRETE)
        wall(control, 3..5, PARTITION)
        wall(lock, 3..5, PARTITION)
        wall(arm, 3..5, PARTITION)
        floor(8, 0..numbers.ladder)
        ladder(numbers.ladder, 5..8)
        floor(5, 12..35)
    }

    fun relay(numbers: Numbers) = Orbit(numbers.relayAltitude.toDouble(), numbers.relayOverhead.toDouble())

    fun observer(numbers: Numbers) = Orbit(numbers.observerAltitude.toDouble(), numbers.observerOverhead.toDouble())

    fun build(variant: Int, numbers: Numbers = variants[variant]): Mission {
        val house = house(numbers)
        val control = numbers.ladder + 2
        val pump = NoiseEvent("pump", numbers.pumpFrom, numbers.pumpFrom + numbers.pumpSeconds, numbers.pumpNoise, PUMP_CYCLE)
        return Mission(
            number = 10,
            variant = variant,
            building = house,
            start = house.cell(1, 8),
            exit = house.cell(35, 5),
            suitAtStart = TUNNEL_AIR,
            timeLimit = numbers.timeLimit,
            battery = numbers.battery,
            sensors = listOf(
                Microphone("M1", house.cell(numbers.tunnelMicrophone, 6), Ambient(numbers.tunnelNoise, listOf(pump))),
                ThermalCamera("T1", house.cell(control, 3), control, 3, control + 7, 6, contrast = 3.0, onBus = true),
                Microphone("M2", house.cell(control + 4, 3), Ambient(numbers.controlNoise), onBus = true),
                ThermalCamera("T2", house.cell(34, 1), control + 10, 0, 36, 6, contrast = 3.0),
                Microphone("M3", house.cell(numbers.armMicrophone, 3), Ambient(numbers.armNoise)),
                PassCheck("S1", house.cell(control + 2, 0), CONSOLE, relay(numbers), above = true),
                PassCheck("S2", house.cell(control + 5, 0), CONSOLE, observer(numbers), above = false),
            ),
            devices = listOf(
                Device("switch", house.cell(numbers.ladder, 5), seconds = 2, sets = CUT),
                Device("console", house.cell(control + 4, 5), seconds = 4, sets = COUNTDOWN, number = NumberField(digits = 3, answer = numbers.minute)),
            ),
            objective = 1 shl COUNTDOWN,
            par = numbers.par,
            analogCount = 1,
            bus = PowerBus(
                cell = house.cell(13, 3), slot = 0, volts = 24.0, minimum = 12.0, timeConstant = numbers.timeConstant,
                cutFlag = CUT, generatorDelay = numbers.generatorDelay,
            ),
        )
    }
}
