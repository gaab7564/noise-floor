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
import io.github.gaab7564.noisefloor.core.logic.Filter
import io.github.gaab7564.noisefloor.core.logic.Gate
import io.github.gaab7564.noisefloor.core.logic.GateKind
import io.github.gaab7564.noisefloor.core.logic.SensorInput
import io.github.gaab7564.noisefloor.core.logic.Voter
import io.github.gaab7564.noisefloor.core.sim.Ambient
import io.github.gaab7564.noisefloor.core.sim.Device
import io.github.gaab7564.noisefloor.core.sim.Microphone
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.Par
import io.github.gaab7564.noisefloor.core.sim.Probe
import io.github.gaab7564.noisefloor.core.sim.ThermalCamera
import io.github.gaab7564.noisefloor.core.world.Building
import io.github.gaab7564.noisefloor.core.world.Material.CONCRETE
import io.github.gaab7564.noisefloor.core.world.Material.PARTITION
import io.github.gaab7564.noisefloor.core.world.RoomStyle
import io.github.gaab7564.noisefloor.core.world.building

/** Mission 6. */
internal object Mission06 {
    private const val LEDGER = 0
    private const val OFFICE_AIR = 19.0

    class Numbers(
        val gate: GateKind,
        val first: Int,
        val firstNoise: Double,
        val second: Int,
        val secondNoise: Double,
        val store: Int,
        val storeAir: Double,
        val third: Int,
        val thirdNoise: Double,
        val ledger: Int,
        val timeLimit: Int,
        val battery: Int,
        val par: Par,
    )

    private val variants = listOf(
        Numbers(GateKind.OR, 11, 31.7, 18, 30.8, 9, 8.3, 23, 29.5, 27, 37, 8800, Par(34, 8460, 37, 7500)),
        Numbers(GateKind.OR, 10, 29.1, 14, 28.4, 9, 5.4, 20, 27.3, 24, 36, 9000, Par(34, 8460, 36, 7680)),
        Numbers(GateKind.XOR, 9, 27.7, 16, 29.7, 8, 4.2, 22, 27.3, 22, 38, 8650, Par(36, 8100, 38, 7320)),
    )

    private fun house(numbers: Numbers): Building = building(width = 32, height = 6) {
        val store = numbers.store
        room("yard", 0..1, 0..5, -18.0, RoomStyle.STREET)
        room("roof", 2..29, 0..2, -18.0, RoomStyle.ROOF)
        room("escape", 30..31, 0..5, -18.0, RoomStyle.STREET)
        room("office", 2 until store, 3..5, OFFICE_AIR, RoomStyle.OFFICE)
        room("store", store..29, 3..5, numbers.storeAir, RoomStyle.STORE)

        slab(3, 2..29, CONCRETE)
        wall(2, 3..5, CONCRETE)
        wall(store, 3..5, PARTITION)
        wall(30, 3..5, CONCRETE)
        floor(5, 0..31)
    }

    fun build(variant: Int, numbers: Numbers = variants[variant]): Mission {
        val house = house(numbers)
        return Mission(
            number = 6,
            variant = variant,
            building = house,
            start = house.cell(3, 5),
            exit = house.cell(31, 5),
            suitAtStart = OFFICE_AIR,
            timeLimit = numbers.timeLimit,
            battery = numbers.battery,
            sensors = listOf(
                Microphone("M1", house.cell(numbers.first, 3), Ambient(numbers.firstNoise)),
                Microphone("M2", house.cell(numbers.second, 3), Ambient(numbers.secondNoise)),
                Microphone("M3", house.cell(numbers.third, 3), Ambient(numbers.thirdNoise)),
                ThermalCamera("T1", house.cell(numbers.store, 3), numbers.store, 3, 30, 6, contrast = 3.0),
            ),
            devices = listOf(Device("ledger", house.cell(numbers.ledger, 5), seconds = 3, sets = LEDGER)),
            objective = 1 shl LEDGER,
            par = numbers.par,
            circuit = Circuit(
                listOf(
                    SensorInput(0), SensorInput(1), SensorInput(2), SensorInput(3),
                    Gate(numbers.gate, 0, 1), Voter(2, 4, 2, 3), Filter(slot = 0, input = 5, timeConstant = 5.0, level = 0.6),
                ),
            ),
            analogCount = 1,
            probe = Probe.Pulse(node = 4, kind = numbers.gate),
        )
    }
}
