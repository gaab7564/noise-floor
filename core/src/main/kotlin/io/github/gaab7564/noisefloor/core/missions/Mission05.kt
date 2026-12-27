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

import io.github.gaab7564.noisefloor.core.sim.AirShift
import io.github.gaab7564.noisefloor.core.sim.Ambient
import io.github.gaab7564.noisefloor.core.sim.Device
import io.github.gaab7564.noisefloor.core.sim.Machine
import io.github.gaab7564.noisefloor.core.sim.Microphone
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.Par
import io.github.gaab7564.noisefloor.core.sim.PowerBus
import io.github.gaab7564.noisefloor.core.sim.ThermalCamera
import io.github.gaab7564.noisefloor.core.world.Building
import io.github.gaab7564.noisefloor.core.world.Material.CONCRETE
import io.github.gaab7564.noisefloor.core.world.Material.PARTITION
import io.github.gaab7564.noisefloor.core.world.RoomStyle
import io.github.gaab7564.noisefloor.core.world.building

/** Mission 5. */
internal object Mission05 {
    private const val MODULE = 0
    private const val CUT = 1
    private const val FAN = 2

    /** Index in the list of rooms. */
    private const val WORKSHOP = 0

    class Numbers(
        val fan: Int,
        val fanNoise: Double,
        val fanAir: Double,
        val airTime: Double,
        val workshopMicrophone: Int,
        val workshopNoise: Double,
        val viewFrom: Int,
        val switch: Int,
        val timeConstant: Double,
        val vaultViewTo: Int,
        val vaultMicrophone: Int,
        val vaultNoise: Double,
        val module: Int,
        val timeLimit: Int,
        val battery: Int,
        val par: Par,
    )

    private val variants = listOf(
        Numbers(6, 47.4, 10.7, 11.6, 8, 28.7, 10, 16, 12.5, 22, 23, 24.5, 22, 48, 8650, Par(45, 8520, 48, 7320)),
        Numbers(4, 46.5, 10.8, 10.9, 5, 29.3, 11, 15, 12.4, 22, 24, 27.6, 23, 46, 9000, Par(43, 8460, 46, 7500)),
        Numbers(4, 44.7, 4.6, 9.5, 6, 29.2, 10, 15, 10.6, 20, 22, 24.8, 23, 62, 10050, Par(57, 9960, 61, 7080)),
    )

    private const val VAULT = 17

    private fun house(numbers: Numbers): Building = building(width = 30, height = 6) {
        room("workshop", 2 until VAULT, 3..5, 19.0, RoomStyle.PLANT)
        room("vault", VAULT..27, 3..5, 12.0, RoomStyle.STORE)
        room("yard", 0..1, 0..5, -11.0, RoomStyle.STREET)
        room("roof", 2..27, 0..2, -11.0, RoomStyle.ROOF)
        room("escape", 28..29, 0..5, -11.0, RoomStyle.STREET)

        slab(3, 2..27, CONCRETE)
        wall(2, 3..5, CONCRETE)
        wall(VAULT, 3..5, PARTITION)
        wall(28, 3..5, CONCRETE)
        floor(5, 0..29)
    }

    fun build(variant: Int, numbers: Numbers = variants[variant]): Mission {
        val house = house(numbers)
        val fan = Machine("fan", FAN, numbers.fanNoise)
        return Mission(
            number = 5,
            variant = variant,
            building = house,
            start = house.cell(0, 5),
            exit = house.cell(29, 5),
            suitAtStart = -11.0,
            timeLimit = numbers.timeLimit,
            battery = numbers.battery,
            sensors = listOf(
                Microphone("M1", house.cell(numbers.workshopMicrophone, 3), Ambient(numbers.workshopNoise, machine = fan)),
                ThermalCamera("T1", house.cell(numbers.viewFrom, 3), numbers.viewFrom, 3, VAULT, 6, contrast = 3.0),
                Microphone("M2", house.cell(numbers.vaultMicrophone, 3), Ambient(numbers.vaultNoise), onBus = true),
                ThermalCamera("T2", house.cell(VAULT, 3), VAULT, 3, numbers.vaultViewTo, 6, contrast = 3.0, onBus = true),
            ),
            devices = listOf(
                Device("fan", house.cell(numbers.fan, 5), seconds = 2, sets = FAN),
                Device("switch", house.cell(numbers.switch, 5), seconds = 2, sets = CUT),
                Device("module", house.cell(numbers.module, 5), seconds = 2, sets = MODULE),
            ),
            objective = 1 shl MODULE,
            par = numbers.par,
            analogCount = 1,
            bus = PowerBus(
                cell = house.cell(3, 3), slot = 0, volts = 24.0, minimum = 12.0, timeConstant = numbers.timeConstant,
                cutFlag = CUT, generatorDelay = 10, drainFlag = FAN,
            ),
            airShifts = listOf(AirShift(WORKSHOP, FAN, numbers.fanAir, numbers.airTime)),
        )
    }
}
