package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.missions.MicrophonePair
import io.github.gaab7564.noisefloor.core.missions.PassCheck
import io.github.gaab7564.noisefloor.core.missions.RadioLink
import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.AirShift
import io.github.gaab7564.noisefloor.core.sim.Breaker
import io.github.gaab7564.noisefloor.core.sim.Microphone
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.NoiseEvent
import io.github.gaab7564.noisefloor.core.sim.PowerBus
import io.github.gaab7564.noisefloor.core.sim.Probe
import io.github.gaab7564.noisefloor.core.sim.RadioMonitor
import io.github.gaab7564.noisefloor.core.sim.Sensor
import io.github.gaab7564.noisefloor.core.sim.ThermalCamera
import io.github.gaab7564.noisefloor.core.text.Texts
import io.github.gaab7564.noisefloor.core.world.Barrier
import io.github.gaab7564.noisefloor.core.world.Building
import kotlin.math.abs
import kotlin.math.hypot

private typealias Rows = List<Pair<String, String>>

/** A data sheet: everything the player may know about one thing. */
class Sheet(val title: String, val rows: Rows, val text: String)

/** Finds what is under a finger and describes it. */
class Sheets(private val mission: Mission, private val texts: Texts) {
    private val building: Building = mission.building

    /** Everything smaller than a wall, with the cell where it is. */
    private val things: List<Pair<Int, () -> Sheet>> =
        mission.sensors.map { it.cell to { sensor(it) } } +
            mission.sensors.filterIsInstance<MicrophonePair>().map { it.other to { sensor(it) } } +
            mission.specials.mapNotNull { special ->
                when (special) {
                    is RadioLink -> special.cell to { receiver(special) }
                    is Breaker -> special.cell to { breaker(special) }
                    else -> null
                }
            } +
            listOfNotNull(mission.bus).map { it.cell to { supply(it) } } +
            mission.devices.indices.map { mission.devices[it].cell to { device(it) } } +
            listOf(mission.start to ::start, mission.exit to ::exit)

    /** Sheet of the thing nearest to a point, in metres. Small things win over walls, and walls over rooms. */
    fun at(x: Double, y: Double): Sheet? {
        fun distance(cell: Int) = hypot(building.xOf(cell) + 0.5 - x, building.yOf(cell) + 0.5 - y)

        val (cell, sheet) = things.minBy { distance(it.first) }
        if (distance(cell) < REACH) return sheet()
        building.barriers.firstOrNull { distanceTo(it, x, y) < WALL_REACH }?.let { return barrier(it) }
        if (building.ladders.any { abs(it.x + 0.5 - x) < 0.6 && y in it.top + 0.0..it.bottom + 1.0 }) {
            return Sheet(texts["sheet.ladder"], emptyList(), texts["sheet.ladder.text"])
        }
        val room = building.rooms.indexOfFirst { it.contains(x.toInt(), y.toInt()) }
        return if (room < 0) null else room(room)
    }

    private fun distanceTo(barrier: Barrier, x: Double, y: Double): Double {
        val across = if (barrier.vertical) x else y
        val along = if (barrier.vertical) y else x
        return if (along >= barrier.from && along <= barrier.to) abs(across - barrier.line) else Double.MAX_VALUE
    }

    private fun row(key: String, value: String) = texts[key] to value

    private fun row(key: String, value: Double, decimals: Int, unit: String) = texts[key] to texts.number(value, decimals) + " " + unit

    private fun position(key: String, cell: Int) = row(
        key,
        texts.format("unit.position", texts.number(building.xOf(cell) + 0.5, 1), texts.number(building.yOf(cell) + 0.5, 1)),
    )

    private fun position(cell: Int) = position("sheet.position", cell)

    // Sensors.

    private fun sensor(sensor: Sensor): Sheet {
        val (kind, rows) = when (sensor) {
            is Microphone -> "microphone" to microphone(sensor)
            is MicrophonePair -> "pair" to pair(sensor)
            is ThermalCamera -> "camera" to camera(sensor)
            is RadioMonitor -> "monitor" to monitor(sensor)
            is PassCheck -> (if (sensor.above) "relay" else "observer") to satellite(sensor)
            else -> error("no data sheet for ${sensor.id}")
        }
        val supply = if (sensor.onBus) listOf(row("sheet.supply", texts["sheet.supply.bus"])) else emptyList()
        return Sheet(texts.format("sheet.$kind", sensor.id), rows + supply, texts["sheet.$kind.text"])
    }

    private fun microphone(sensor: Microphone): Rows {
        val machine = listOfNotNull(sensor.ambient.machine).map {
            texts.format("sheet.machine.${it.id}", it.seconds) to texts.number(it.level, 1) + " dB"
        }
        return listOf(position(sensor.cell), row("sheet.noise", sensor.ambient.steady, 1, "dB")) +
            sensor.events.map { event(it, texts.number(it.level, 1) + " dB") } + machine +
            row("sheet.margin", sensor.margin, 1, "dB") + row("sheet.trips", texts["sheet.trips.sound"])
    }

    private fun event(event: NoiseEvent, value: String) =
        texts.format("sheet.event.${event.id}", event.from, event.to, event.period) to value

    private fun pair(sensor: MicrophonePair): Rows = listOf(
        position("sheet.pair.first", sensor.cell),
        position("sheet.pair.second", sensor.other),
        row("sheet.noise", sensor.noise, 1, "dB"),
        row("sheet.margin", sensor.margin, 1, "dB"),
        row("sheet.trips", texts["sheet.pair.trips"]),
        row("sheet.pair.and", texts.format("sheet.pair.difference", texts.number(sensor.difference, 0))),
    )

    private fun camera(sensor: ThermalCamera): Rows = listOf(
        row("sheet.camera.view", texts.format("sheet.camera.columns", sensor.left, sensor.right)),
        row("sheet.camera.contrast", sensor.contrast, 1, "K"),
        row("sheet.trips", texts["sheet.trips.heat"]),
    )

    private fun monitor(sensor: RadioMonitor): Rows =
        listOf(position(sensor.cell), row("sheet.trips", "S ≥ " + density(sensor.sensitivity))) +
            sensor.events.map { event(it, "S ≥ " + density(it.level)) }

    private fun density(value: Double) = texts.number(value, 2) + " mW/m²"

    private fun satellite(sensor: PassCheck): Rows = listOf(
        row("sheet.orbit.altitude", sensor.orbit.altitude, 0, "km"),
        row("sheet.orbit.overhead", sensor.orbit.overhead, 0, "min"),
        row("sheet.orbit.window", texts.format("sheet.orbit.minutes", sensor.before, sensor.after)),
        row("sheet.orbit.needed", texts[if (sensor.above) "sheet.orbit.above" else "sheet.orbit.below"]),
    )

    // Other instruments.

    private fun receiver(link: RadioLink): Sheet = Sheet(
        texts.format("sheet.receiver", link.id),
        listOf(
            position(link.cell),
            row("sheet.receiver.minimum", "S ≥ " + density(link.minimum)),
            row("sheet.receiver.data", link.data, 0, "Mbit"),
            row("sheet.receiver.bandwidth", link.bandwidth, 0, "MHz"),
            row("sheet.receiver.noise", density(link.noise)),
        ) + listOfNotNull(link.storm).map { event(it, density(it.level)) },
        texts["sheet.receiver.text"],
    )

    private fun breaker(breaker: Breaker): Sheet = Sheet(
        texts["sheet.breaker"],
        listOf(
            row("sheet.breaker.voltage", breaker.volts.toDouble(), 0, "V"),
            row("sheet.breaker.current", breaker.amperes.toDouble(), 0, "A"),
            row("sheet.breaker.base", breaker.base.toDouble(), 0, "W"),
        ),
        texts["sheet.breaker.text"],
    )

    private fun supply(bus: PowerBus): Sheet {
        val isMeasured = mission.probe is Probe.Discharge
        return Sheet(
            texts["sheet.bus"],
            listOf(
                row("sheet.bus.voltage", bus.volts, 1, "V"),
                row("sheet.bus.minimum", bus.minimum, 1, "V"),
                row("sheet.bus.constant", if (isMeasured) UNKNOWN else texts.number(bus.timeConstant, 1) + " s"),
                row("sheet.bus.generator", bus.generatorDelay.toDouble(), 0, "s"),
            ),
            texts[if (isMeasured) "sheet.bus.unknown" else "sheet.bus.text"],
        )
    }

    // Everything else.

    private fun device(index: Int): Sheet {
        val device = mission.devices[index]
        val use = texts.format("sheet.use.value", device.seconds, texts.number(Act.USE.sound, 0))
        return Sheet(
            texts["sheet.device.${device.id}"],
            listOf(position(device.cell), row("sheet.use", use)) + effects(device.sets),
            texts["sheet.device.${device.id}.text"],
        )
    }

    /** What changes in the building when a flag is raised. */
    private fun effects(flag: Int): Rows {
        val load = mission.specials.filterIsInstance<Breaker>().flatMap { it.loads }.filter { it.flag == flag }
        val air = mission.airShifts.filter { it.flag == flag }
        val blocks = mission.sensors.mapNotNull { (it as? ThermalCamera)?.block }.filter { it.flag == flag }
        return load.map { row("sheet.load", it.watts.toDouble(), 0, "W") } +
            (if (mission.bus?.drainFlag == flag) listOf(row("sheet.drain", texts["sheet.drain.value"])) else emptyList()) +
            air.flatMap { airRows(it) } +
            blocks.flatMap {
                listOf(row("sheet.block.temperature", it.temperature, 1, "°C"), row("sheet.block.constant", it.timeConstant, 1, "s"))
            }
    }

    private fun airRows(shift: AirShift): Rows = listOf(
        row("sheet.air.target", shift.target, 1, "°C"), row("sheet.air.constant", shift.timeConstant, 1, "s"),
    )

    private fun room(index: Int): Sheet {
        val room = building.rooms[index]
        val shifts = mission.airShifts.filter { it.room == index }.flatMap { airRows(it) }
        return Sheet(texts["sheet.room.${room.id}"], listOf(row("sheet.air", room.air, 1, "°C")) + shifts, "")
    }

    private fun start() = Sheet(texts["sheet.start"], listOf(position(mission.start)), texts["sheet.start.text"])

    private fun exit() = Sheet(texts["sheet.exit"], listOf(position(mission.exit)), texts["sheet.exit.text"])

    private fun barrier(barrier: Barrier): Sheet {
        val radio = if (Act.TRANSMIT in mission.acts) listOf(row("sheet.barrier.radio", "S ÷ " + texts.number(barrier.material.radioDivisor, 0))) else emptyList()
        return Sheet(
            texts["sheet.barrier.${barrier.material.name.lowercase()}"],
            listOf(row("sheet.barrier", barrier.material.soundLoss, 0, "dB")) + radio,
            texts["sheet.barrier.text"],
        )
    }

    private companion object {
        /** Something the sheet does not say. */
        const val UNKNOWN = "???"

        /** How far from a small thing a finger can land, in metres. */
        const val REACH = 1.3
        const val WALL_REACH = 0.7
    }
}
