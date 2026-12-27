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

import io.github.gaab7564.noisefloor.core.logic.Circuit
import io.github.gaab7564.noisefloor.core.logic.Gate
import io.github.gaab7564.noisefloor.core.logic.GateKind
import io.github.gaab7564.noisefloor.core.logic.Latch
import io.github.gaab7564.noisefloor.core.logic.SensorInput
import io.github.gaab7564.noisefloor.core.sim.Ambient
import io.github.gaab7564.noisefloor.core.sim.CoolingBlock
import io.github.gaab7564.noisefloor.core.sim.Device
import io.github.gaab7564.noisefloor.core.sim.Machine
import io.github.gaab7564.noisefloor.core.sim.Microphone
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.Par
import io.github.gaab7564.noisefloor.core.sim.ThermalCamera
import io.github.gaab7564.noisefloor.core.world.Building
import io.github.gaab7564.noisefloor.core.world.Material.CONCRETE
import io.github.gaab7564.noisefloor.core.world.Material.PARTITION
import io.github.gaab7564.noisefloor.core.world.RoomStyle
import io.github.gaab7564.noisefloor.core.world.building

/** Mission 9. */
internal object Mission09 {
    private const val SHIP = 0
    private const val BLOCK = 1
    private const val ARMED = 2
    private const val CRANE = 3

    class Numbers(
        val bench: Int,
        val blockTemperature: Double,
        val blockTime: Double,
        val shopAir: Double,
        val shopMicrophone: Int,
        val shopNoise: Double,
        val hangar: Int,
        val hangarAir: Double,
        val lockLength: Int,
        val hangarMicrophone: Int,
        val hangarNoise: Double,
        val craneNoise: Double,
        val craneSeconds: Int,
        val hatch: Int,
        val timeLimit: Int,
        val battery: Int,
        val par: Par,
    )

    private val variants = listOf(
        Numbers(12, 53.2, 13.5, 5.0, 10, 28.5, 18, -4.0, 3, 32, 25.4, 52.7, 11, 31, 77, 6000, Par(74, 5700, 77, 5160)),
        Numbers(9, 52.0, 15.3, 6.8, 6, 30.9, 16, -3.0, 2, 26, 26.7, 53.2, 8, 27, 79, 6100, Par(75, 6060, 79, 5160)),
        Numbers(11, 67.5, 12.9, 3.8, 6, 27.7, 18, -3.2, 2, 30, 26.5, 48.4, 10, 30, 75, 6550, Par(70, 6420, 75, 5340)),
    )

    private fun house(numbers: Numbers): Building = building(width = 36, height = 6) {
        val hangar = numbers.hangar

        room("yard", 0..1, 0..5, -20.0, RoomStyle.STREET)
        room("roof", 2..33, 0..2, -20.0, RoomStyle.ROOF)
        room("shop", 2 until hangar, 3..5, numbers.shopAir, RoomStyle.PLANT)
        room("hangar", hangar..33, 3..5, numbers.hangarAir, RoomStyle.HANGAR)
        room("escape", 34..35, 0..5, -20.0, RoomStyle.STREET)

        slab(3, 2..33, CONCRETE)
        wall(2, 3..5, CONCRETE)
        wall(hangar, 3..5, PARTITION)
        wall(34, 3..5, CONCRETE)
        floor(5, 0..35)
    }

    fun build(variant: Int, numbers: Numbers = variants[variant]): Mission {
        val house = house(numbers)
        val bench = house.cell(numbers.bench, 5)
        val block = CoolingBlock(BLOCK, bench, numbers.blockTemperature, numbers.blockTime)
        val crane = Machine("crane", CRANE, numbers.craneNoise, numbers.craneSeconds)
        return Mission(
            number = 9,
            variant = variant,
            building = house,
            start = house.cell(3, 5),
            exit = house.cell(35, 5),
            suitAtStart = numbers.shopAir,
            timeLimit = numbers.timeLimit,
            battery = numbers.battery,
            sensors = listOf(
                ThermalCamera("T1", house.cell(numbers.bench, 3), numbers.bench - 1, 3, numbers.bench + 2, 6, contrast = 3.0, block = block),
                Microphone("M1", house.cell(numbers.shopMicrophone, 3), Ambient(numbers.shopNoise)),
                ThermalCamera("T2", house.cell(33, 3), numbers.hangar + numbers.lockLength, 3, 34, 6, contrast = 3.0),
                Microphone("M2", house.cell(numbers.hangarMicrophone, 3), Ambient(numbers.hangarNoise, machine = crane)),
            ),
            devices = listOf(
                Device("block", bench, seconds = 3, sets = BLOCK),
                Device("hatch", house.cell(numbers.hatch, 5), seconds = 4, sets = SHIP),
            ),
            objective = 1 shl SHIP,
            par = numbers.par,
            circuit = Circuit(
                listOf(
                    SensorInput(0), SensorInput(1), SensorInput(2), SensorInput(3),
                    Latch(ARMED, 0), Gate(GateKind.NOT, 0), Gate(GateKind.AND, 4, 5), Latch(CRANE, 6),
                    Gate(GateKind.OR, 1, 2, 3),
                ),
            ),
        )
    }
}
