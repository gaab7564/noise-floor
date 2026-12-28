package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.missions.MicrophonePair
import io.github.gaab7564.noisefloor.core.missions.PassCheck
import io.github.gaab7564.noisefloor.core.missions.RadioLink
import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.Breaker
import io.github.gaab7564.noisefloor.core.sim.CompiledPlan
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.RadioMonitor
import io.github.gaab7564.noisefloor.core.sim.Sensor
import io.github.gaab7564.noisefloor.core.sim.Step
import io.github.gaab7564.noisefloor.core.sim.ThermalCamera
import io.github.gaab7564.noisefloor.core.world.Barrier
import io.github.gaab7564.noisefloor.core.world.Material
import io.github.gaab7564.noisefloor.core.world.RoomStyle
import io.github.gaab7564.noisefloor.ui.Viewport
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Icon
import io.github.gaab7564.noisefloor.ui.gfx.Icons
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.math.min

/**
 * The building as a drawing on a phosphor screen. What never changes is painted once; the plan, the
 * runner and the measures are drawn on top at every frame.
 *
 * @param x left edge of the area reserved for the map
 */
class MapView(private val mission: Mission, x: Int, y: Int, w: Int, h: Int, private val startLabel: String, private val exitLabel: String) {
    private val building = mission.building

    /** Pixels per metre. */
    val scale = min((w - 6) / building.width, (h - 10) / building.height)
    val left = x + (w - building.width * scale) / 2
    val top = y + (h - building.height * scale) / 2
    private val width = building.width * scale
    private val height = building.height * scale
    private val paper = Raster(width + 2 * BORDER, height + 2 * BORDER)

    init {
        paper.window(BORDER, BORDER, width + BORDER, height + BORDER)
        paintRooms()
        paintGrid()
        for (barrier in building.barriers) paintBarrier(barrier)
        paintViews()
        paintFloors()
        paintLadders()
        paintThings()
    }

    fun pixelX(metres: Double): Int = left + (metres * scale).toInt()

    fun pixelY(metres: Double): Int = top + (metres * scale).toInt()

    fun metresX(pixel: Int): Double = (pixel - left) / scale.toDouble()

    fun metresY(pixel: Int): Double = (pixel - top) / scale.toDouble()

    fun centerX(cell: Int): Int = pixelX(building.xOf(cell) + 0.5)

    fun centerY(cell: Int): Int = pixelY(building.yOf(cell) + 0.5)

    fun contains(px: Int, py: Int): Boolean = px in left - BORDER until left + width + BORDER && py in top - BORDER until top + height + BORDER

    fun draw(raster: Raster) = raster.blit(paper, 0, 0, paper.width, paper.height, left - BORDER, top - BORDER)

    private fun isCovered(view: Viewport): Boolean =
        view.leftFor(top - BORDER, paper.height) > maxOf(0, left - BORDER) ||
            view.rightFor(top - BORDER, paper.height) < minOf(view.width, left + width + BORDER)

    private fun paintRooms() {
        for (room in building.rooms) {
            val x = room.left * scale
            val y = room.top * scale
            val w = (room.right - room.left) * scale
            val h = (room.bottom - room.top) * scale
            if (room.style == RoomStyle.STREET || room.style == RoomStyle.ROOF) {
                paper.ditherRect(x, y, w, h, Palette.NIGHT, 5)
            } else {
                paper.fillRect(x, y, w, h, Palette.NIGHT)
            }
        }
    }

    private fun paintGrid() {
        for (gy in 0..building.height) for (gx in 0..building.width) {
            val strong = gx % 5 == 0
            paper.set(gx * scale, gy * scale, if (strong) Palette.MOSS else Palette.PINE)
        }
        for (gx in 0..building.width step 5) {
            paper.vertical(gx * scale, height, 3, Palette.MOSS)
        }
    }

    private fun paintBarrier(barrier: Barrier) {
        val from = barrier.from * scale
        val length = (barrier.to - barrier.from) * scale
        val at = barrier.line * scale
        when (barrier.material) {
            Material.CONCRETE -> stripe(barrier.vertical, at - 1, from - 1, length + 2, 3, Palette.MOSS)
            Material.PARTITION -> stripe(barrier.vertical, at, from, length, 1, Palette.AURORA)
            Material.GLASS -> for (step in 0 until length step 4) stripe(barrier.vertical, at, from + step, 2, 1, Palette.GLOW)
        }
        if (barrier.material == Material.CONCRETE) stripe(barrier.vertical, at, from, length, 1, Palette.PINE)
        if (barrier.vertical) paintDoors(barrier) else paintHatches(barrier)
    }

    private fun stripe(vertical: Boolean, across: Int, along: Int, length: Int, thickness: Int, color: Int) {
        if (vertical) paper.fillRect(across, along, thickness, length, color) else paper.fillRect(along, across, length, thickness, color)
    }

    /** A door is drawn as a gap with a leaf wherever a walkway goes through the wall. */
    private fun paintDoors(barrier: Barrier) {
        for (walkway in building.walkways) {
            if (walkway.y !in barrier.from until barrier.to || barrier.line !in walkway.left + 1..walkway.right) continue
            val x = barrier.line * scale
            val bottom = (walkway.y + 1) * scale
            val tall = (scale * 1.9f).toInt()
            paper.fillRect(x - 1, bottom - tall, 3, tall, Palette.NIGHT)
            paper.horizontal(x - 2, bottom - tall, 5, Palette.AURORA)
            paper.dots(x, bottom - tall + 2, tall - 2, isVertical = true, gap = 3, Palette.AURORA)
        }
    }

    private fun paintHatches(barrier: Barrier) {
        for (ladder in building.ladders) {
            if (barrier.line !in ladder.top + 1..ladder.bottom || ladder.x !in barrier.from until barrier.to) continue
            paper.fillRect(ladder.x * scale + 2, barrier.line * scale - 1, scale - 3, 3, Palette.NIGHT)
        }
    }

    private fun paintFloors() {
        for (walkway in building.walkways) {
            paper.horizontal(walkway.left * scale, (walkway.y + 1) * scale - 1, (walkway.right - walkway.left + 1) * scale, Palette.AURORA)
        }
    }

    private fun paintLadders() {
        for (ladder in building.ladders) {
            val x = ladder.x * scale + scale / 2
            val from = (ladder.top + 1) * scale - scale / 2
            val to = (ladder.bottom + 1) * scale - 1
            paper.vertical(x - 3, from, to - from, Palette.MOSS)
            paper.vertical(x + 3, from, to - from, Palette.MOSS)
            for (y in from + 2 until to step 4) paper.horizontal(x - 2, y, 5, Palette.MOSS)
        }
    }

    /** What each camera sees, as a tinted area with a broken outline. */
    private fun paintViews() {
        for (camera in mission.sensors) {
            if (camera !is ThermalCamera) continue
            val x = camera.left * scale
            val y = camera.top * scale
            val w = (camera.right - camera.left) * scale
            val h = (camera.bottom - camera.top) * scale
            paper.ditherRect(x, y, w, h, Palette.WINE, 7)
            for (step in 0 until w step 6) {
                paper.horizontal(x + step, y + 1, min(3, w - step), Palette.BLUSH)
                paper.horizontal(x + step, y + h - 2, min(3, w - step), Palette.BLUSH)
            }
            for (step in 0 until h step 6) {
                paper.vertical(x + 1, y + step, min(3, h - step), Palette.BLUSH)
                paper.vertical(x + w - 2, y + step, min(3, h - step), Palette.BLUSH)
            }
        }
    }

    private fun paintThings() {
        for (sensor in mission.sensors) paintSensor(sensor)
        for (link in mission.specials) if (link is RadioLink) paintInstrument(link.cell, Icons.ANTENNA, link.id, Palette.LAMP)
        for (breaker in mission.specials) if (breaker is Breaker) paintInstrument(breaker.cell, Icons.FUSE, "", Palette.LAMP)
        mission.bus?.let { paintInstrument(it.cell, Icons.BATTERY, "", Palette.LAMP) }
        for (device in mission.devices) {
            val x = building.xOf(device.cell) * scale + scale / 2
            val floor = (building.yOf(device.cell) + 1) * scale - 1
            Icons.BOX.draw(paper, x - 4, floor - 8, Palette.LAMP)
        }
        label(mission.start, startLabel)
        label(mission.exit, exitLabel)
    }

    private fun paintSensor(sensor: Sensor) {
        when (sensor) {
            is ThermalCamera -> paintInstrument(sensor.cell, Icons.CAMERA, sensor.id, Palette.BLUSH)
            is RadioMonitor -> paintInstrument(sensor.cell, Icons.ANTENNA, sensor.id, Palette.GLOW)
            is PassCheck -> paintInstrument(sensor.cell, Icons.DISH, sensor.id, Palette.GLOW)
            is MicrophonePair -> {
                val y = building.yOf(sensor.cell) * scale + 2
                paper.dots(building.xOf(sensor.cell) * scale, y, (building.xOf(sensor.other) - building.xOf(sensor.cell)) * scale, isVertical = false, gap = 3, Palette.GLOW)
                paintInstrument(sensor.cell, Icons.MICROPHONE, sensor.id + "A", Palette.GLOW)
                paintInstrument(sensor.other, Icons.MICROPHONE, sensor.id + "B", Palette.GLOW)
            }
            else -> {
                paper.vertical(building.xOf(sensor.cell) * scale + scale / 2, building.yOf(sensor.cell) * scale, scale / 2, Palette.GLOW)
                paintInstrument(sensor.cell, Icons.MICROPHONE, sensor.id, Palette.GLOW)
            }
        }
    }

    /** An instrument in the middle of its cell, with its name on the right, or on the left if something is there. */
    private fun paintInstrument(cell: Int, icon: Icon, name: String, color: Int) {
        val x = building.xOf(cell) * scale + scale / 2
        val y = building.yOf(cell) * scale + scale / 2
        paper.fillRect(x - icon.width / 2 - 1, y - icon.height / 2 - 1, icon.width + 2, icon.height + 2, Palette.NIGHT)
        icon.draw(paper, x - icon.width / 2, y - icon.height / 2, color)
        val isTaken = mission.sensors.any { it.cell in cell + 1..cell + 1 + Font.TINY.width(name) / scale } ||
            x + icon.width / 2 + 3 + Font.TINY.width(name) > paper.width
        if (name.isEmpty()) return
        val nameX = if (isTaken) x - icon.width / 2 - 3 - Font.TINY.width(name) else x + icon.width / 2 + 3
        paper.fillRect(nameX - 1, y - 4, Font.TINY.width(name) + 1, Font.TINY.height, Palette.NIGHT)
        Font.TINY.draw(paper, name, nameX, y - 4, color)
    }

    private fun label(cell: Int, text: String) {
        val x = building.xOf(cell) * scale + scale / 2
        val floor = (building.yOf(cell) + 1) * scale - 1
        Icons.FLAG.draw(paper, x - 3, floor - 8, Palette.GLOW)
        val textX = (x - Font.TINY.width(text) / 2).coerceIn(0, width - Font.TINY.width(text))
        Font.TINY.draw(paper, text, textX, floor + 2, Palette.GLOW)
    }

    /**
     * Draws the route of every step in its own pattern: dots for creeping, dashes for walking, a solid
     * double line for running. The step with index [highlight] is brighter.
     */
    fun drawPlan(raster: Raster, plan: CompiledPlan, highlight: Int) {
        for (index in 0 until plan.starts.size - 1) {
            val step = plan.steps[index]
            for (tick in plan.starts[index] until plan.starts[index + 1]) {
                val from = plan.timeline[tick].cell
                val to = plan.timeline[tick + 1].cell
                if (from != to) drawStretch(raster, from, to, plan.strides[tick].act, tick, index == highlight)
            }
            if (step !is Step.Go) drawStop(raster, plan.timeline[plan.starts[index]].cell, step, index == highlight)
        }
    }

    private fun drawStretch(raster: Raster, from: Int, to: Int, act: Act, tick: Int, bright: Boolean) {
        val y0 = centerY(from) + scale / 4
        val y1 = centerY(to) + scale / 4
        val color = if (bright) Palette.CREAM else if (act == Act.RUN) Palette.SODIUM else Palette.LAMP
        when (act) {
            Act.CREEP -> dots(raster, centerX(from), y0, centerX(to), y1, color)
            Act.WALK -> raster.line(centerX(from), y0, centerX(to), y1, color, dash = 4)
            else -> {
                raster.line(centerX(from), y0, centerX(to), y1, color)
                raster.line(centerX(from), y0 + 1, centerX(to), y1 + 1, color)
            }
        }
        if ((tick + 1) % 10 == 0) raster.fillRect(centerX(to) - 1, y1 - 1, 3, 3, Palette.CREAM)
    }

    /** One dot every four pixels, counted from the corner of the screen so that stretches join up. */
    private fun dots(raster: Raster, x0: Int, y0: Int, x1: Int, y1: Int, color: Int) {
        for (y in min(y0, y1)..maxOf(y0, y1)) for (x in min(x0, x1)..maxOf(x0, x1)) {
            if ((if (y0 == y1) x else y) % 4 == 0) raster.fillRect(x, y, 2, 2, color)
        }
    }

    private fun drawStop(raster: Raster, cell: Int, step: Step, bright: Boolean) {
        val x = centerX(cell)
        val y = centerY(cell) + scale / 4
        val color = if (bright) Palette.CREAM else Palette.LAMP
        raster.fillRect(x - 2, y - 2, 5, 5, color)
        if (step is Step.Hold) raster.fillRect(x - 1, y - 1, 3, 3, Palette.INK)
    }

    /** The runner at the time chosen on the time line. */
    fun drawRunner(raster: Raster, cell: Int, clock: Float) {
        val x = centerX(cell)
        val floor = pixelY(building.yOf(cell) + 1.0) - 2
        val tall = (scale * 1.5f).toInt()
        raster.fillRect(x - 2, floor - tall + 5, 5, tall - 5, Palette.CREAM)
        raster.fillRect(x - 2, floor - tall, 5, 4, Palette.SODIUM)
        raster.frame(x - 3, floor - tall - 1, 7, tall + 2, Palette.INK)
        if (clock % 1f < 0.5f) raster.frame(x - 5, floor - tall - 3, 11, tall + 5, Palette.LAMP)
    }

    companion object {
        /** Room around the plan for the labels under the ground floor. */
        private const val BORDER = 12

        /** A map as wide as its area, unless the camera covers a part of the building: then it goes beside it. */
        fun fitting(mission: Mission, view: Viewport, x: Int, y: Int, w: Int, h: Int, startLabel: String, exitLabel: String): MapView {
            val wide = MapView(mission, x, y, w, h, startLabel, exitLabel)
            if (!wide.isCovered(view)) return wide
            val left = maxOf(x, view.leftFor(y, h))
            return MapView(mission, left, y, minOf(x + w, view.rightFor(y, h)) - left, h, startLabel, exitLabel)
        }
    }
}
