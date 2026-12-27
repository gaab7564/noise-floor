package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.Microphone
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.Sensor
import io.github.gaab7564.noisefloor.core.text.Texts
import io.github.gaab7564.noisefloor.core.world.Barrier
import io.github.gaab7564.noisefloor.core.world.Building
import kotlin.math.abs
import kotlin.math.hypot

/** A data sheet: everything the player may know about one thing. */
class Sheet(val title: String, val rows: List<Pair<String, String>>, val text: String)

/** Finds what is under a finger and describes it. */
class Sheets(private val mission: Mission, private val texts: Texts) {
    private val building: Building = mission.building

    /** Sheet of the thing nearest to a point, in metres. Small things win over walls, and walls over rooms. */
    fun at(x: Double, y: Double): Sheet? {
        fun distance(cell: Int) = hypot(building.xOf(cell) + 0.5 - x, building.yOf(cell) + 0.5 - y)

        val things: List<Pair<Double, () -> Sheet>> =
            mission.sensors.map { distance(it.cell) to { sensor(it) } } +
                mission.devices.indices.map { distance(mission.devices[it].cell) to { device(it) } } +
                listOf(distance(mission.start) to ::start, distance(mission.exit) to ::exit)
        val nearest = things.minBy { it.first }
        if (nearest.first < REACH) return nearest.second()
        building.barriers.firstOrNull { distanceTo(it, x, y) < WALL_REACH }?.let { return barrier(it) }
        if (building.ladders.any { abs(it.x + 0.5 - x) < 0.6 && y in it.top + 0.0..it.bottom + 1.0 }) {
            return Sheet(texts["sheet.ladder"], emptyList(), texts["sheet.ladder.text"])
        }
        val room = building.rooms.firstOrNull { it.contains(x.toInt(), y.toInt()) } ?: return null
        val air = texts["sheet.air"] to texts.number(room.air, 0) + " °C"
        return Sheet(texts["sheet.room.${room.id}"], listOf(air), "")
    }

    private fun distanceTo(barrier: Barrier, x: Double, y: Double): Double {
        val across = if (barrier.vertical) x else y
        val along = if (barrier.vertical) y else x
        return if (along >= barrier.from && along <= barrier.to) abs(across - barrier.line) else Double.MAX_VALUE
    }

    private fun position(cell: Int) = texts["sheet.position"] to texts.format(
        "unit.position", texts.number(building.xOf(cell) + 0.5, 1), texts.number(building.yOf(cell) + 0.5, 1),
    )

    private fun sensor(sensor: Sensor): Sheet = when (sensor) {
        is Microphone -> Sheet(
            texts.format("sheet.microphone", sensor.id),
            listOf(
                position(sensor.cell),
                texts["sheet.noise"] to texts.number(sensor.ambient.steady, 1) + " dB",
                texts["sheet.margin"] to texts.number(sensor.margin, 1) + " dB",
                texts["sheet.trips"] to texts["sheet.trips.sound"],
            ),
            texts["sheet.microphone.text"],
        )
        else -> error("no data sheet for ${sensor.id}")
    }

    private fun device(index: Int): Sheet {
        val device = mission.devices[index]
        val use = texts.format("sheet.use.value", device.seconds, texts.number(Act.USE.sound, 0))
        return Sheet(
            texts["sheet.device.${device.id}"],
            listOf(position(device.cell), texts["sheet.use"] to use),
            texts["sheet.device.${device.id}.text"],
        )
    }

    private fun start() = Sheet(texts["sheet.start"], listOf(position(mission.start)), texts["sheet.start.text"])

    private fun exit() = Sheet(texts["sheet.exit"], listOf(position(mission.exit)), texts["sheet.exit.text"])

    private fun barrier(barrier: Barrier) = Sheet(
        texts["sheet.barrier.${barrier.material.name.lowercase()}"],
        listOf(texts["sheet.barrier"] to texts.number(barrier.material.soundLoss, 0) + " dB"),
        texts["sheet.barrier.text"],
    )

    companion object {
        /** How far from a small thing a finger can land, in metres. */
        private const val REACH = 1.3
        private const val WALL_REACH = 0.7
    }
}
