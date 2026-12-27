package io.github.gaab7564.noisefloor.ui.scene

import io.github.gaab7564.noisefloor.core.physics.Acoustics
import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.RunLog
import io.github.gaab7564.noisefloor.core.world.RoomStyle
import io.github.gaab7564.noisefloor.ui.gfx.Dither
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import io.github.gaab7564.noisefloor.ui.screens.Playback
import kotlin.math.sin

/** The building as the recorder sees it: the camera follows the runner across the painted set. */
class Stage(private val mission: Mission, private val width: Int, private val height: Int) {
    private val building = mission.building

    /** Pixels per metre. */
    private val scale = if (height >= 260) 24 else 20
    private val set = StageSet(mission, scale).picture
    private val sky = Landscape(width, height, Hour.NIGHT, aurora = 0.9f)
    private val figure = Figure()
    private val cutout = Raster(CUTOUT, CUTOUT)
    private val pose = Pose()
    private var cameraX = Float.NaN
    private var cameraY = 0f
    private var facing = 1

    /**
     * Draws the second [now] of a run at the origin of the current window.
     *
     * @param tension 0 to 1, how close the nearest sensor is to its limit
     */
    fun draw(raster: Raster, playback: Playback, now: Float, clock: Float, tension: Float) {
        val log = playback.log
        val tick = now.toInt().coerceIn(0, log.ticks)
        val part = if (tick >= log.ticks) 0f else now - tick
        val from = log.states[tick].cell
        val stride = log.strides.getOrNull(tick).takeIf { tick < log.ticks }
        val progress = progressOf(log, tick, part)
        val to = if (stride?.act == Act.CREEP) creepTarget(log, tick) else stride?.to ?: from
        val origin = if (stride?.act == Act.CREEP) creepOrigin(log, tick) else from

        val x = mixed(building.xOf(origin), building.xOf(to), progress) + 0.5f
        val y = mixed(building.yOf(origin), building.yOf(to), progress) + 1f
        if (to != origin && building.xOf(to) != building.xOf(origin)) facing = if (building.xOf(to) > building.xOf(origin)) 1 else -1

        follow(x * scale, y * scale)
        val left = cameraX.toInt()
        val top = cameraY.toInt()
        drawSky(raster, clock, left, top)
        raster.blit(set, left, top, width, height, 0, 0, transparent = StageSet.HOLE)
        drawSensors(raster, playback, now, left, top, clock)
        drawSound(raster, stride?.act, x * scale - left, y * scale - top, part)

        poseFor(stride?.act, building.yOf(origin) != building.yOf(to), x, y, clock)
        val outside = building.rooms[building.roomIndex(from)].style == RoomStyle.STREET
        drawRunner(raster, (x * scale - left).toInt(), (y * scale - top).toInt(), if (outside) Palette.MIST else Palette.LAMP)
        drawVignette(raster, tension)
    }

    /**
     * A black suit in a dark building would be invisible, so the light behind it draws an outline: bright
     * where it comes from, faint on the other side.
     */
    private fun drawRunner(raster: Raster, x: Int, ground: Int, light: Int) {
        cutout.fill(StageSet.HOLE)
        figure.draw(cutout, pose, CUTOUT / 2f, CUTOUT - 4f, scale * 1.08f, facing, rim = 0)
        for (row in 1 until CUTOUT - 1) for (column in 1 until CUTOUT - 1) {
            val color = cutout.get(column, row)
            val shown = when {
                color != StageSet.HOLE -> color
                cutout.get(column + 1, row) != StageSet.HOLE || cutout.get(column, row + 1) != StageSet.HOLE -> light
                cutout.get(column - 1, row) != StageSet.HOLE -> Palette.DUSK
                else -> continue
            }
            raster.set(x - CUTOUT / 2 + column, ground - CUTOUT + 4 + row, shown)
        }
    }

    private fun mixed(a: Int, b: Int, t: Float): Float = a + (b - a) * t

    /** A creeping step lasts two ticks; the first ends where it began. */
    private fun isFirstHalf(log: RunLog, tick: Int): Boolean = log.strides[tick].to == log.states[tick].cell

    private fun creepOrigin(log: RunLog, tick: Int): Int = log.states[tick].cell

    private fun creepTarget(log: RunLog, tick: Int): Int = if (isFirstHalf(log, tick)) log.strides[tick].via else log.strides[tick].to

    private fun progressOf(log: RunLog, tick: Int, part: Float): Float {
        if (tick >= log.ticks || log.strides[tick].act != Act.CREEP) return part
        return if (isFirstHalf(log, tick)) part / 2 else 0.5f + part / 2
    }

    /** The camera glides behind the runner and stops at the edges of the set. */
    private fun follow(x: Float, y: Float) {
        val wantedX = (x - width * 0.5f + facing * width * 0.08f).coerceIn(0f, maxOf(0f, set.width - width.toFloat()))
        // A low building stays at the bottom of the picture, with more sky above it.
        val lowest = building.height * scale + GROUND_SHOWN - height.toFloat()
        val wantedY = (y - height * 0.66f).coerceIn(minOf(-height * 0.2f, lowest), lowest)
        if (cameraX.isNaN()) {
            cameraX = wantedX
            cameraY = wantedY
        }
        cameraX += (wantedX - cameraX) * 0.05f
        cameraY += (wantedY - cameraY) * 0.05f
    }

    private fun drawSky(raster: Raster, clock: Float, left: Int, top: Int) {
        raster.fill(Palette.INK)
        sky.update(clock)
        val lift = ((building.height * scale - top) - sky.horizon).coerceIn(-60, 80) / 2
        raster.shift(0, lift)
        sky.draw(raster, clock, drift = left * 0.12f, withIce = false)
        raster.shift(0, -lift)
        val shore = sky.horizon + lift + 2
        for (row in shore until height) for (column in 0 until width) {
            raster.set(column, row, Dither.ramp(StageSet.SNOW, 0.35f + (row - shore) / 90f, column, row))
        }
        for (flake in 0 until 50) {
            val speed = 16f + Noise.at(flake, 71) * 18f
            val x = (Noise.at(flake, 72) * width + sin(clock * 0.7f + flake) * 9f - left * 0.6f).mod(width.toFloat())
            val y = (Noise.at(flake, 73) * height + clock * speed).mod(height.toFloat())
            raster.set(x.toInt(), y.toInt(), if (flake % 4 == 0) Palette.CREAM else Palette.MIST)
        }
    }

    /** The light on each sensor changes colour and rhythm as the trace gets close to the threshold. */
    private fun drawSensors(raster: Raster, playback: Playback, now: Float, left: Int, top: Int, clock: Float) {
        for (index in mission.sensors.indices) {
            val cell = mission.sensors[index].cell
            val x = building.xOf(cell) * scale + scale / 2 - left
            val y = building.yOf(cell) * scale + scale / 2 - top
            val closeness = playback.closeness(index, now)
            val color = when {
                closeness >= 1f -> Palette.ALARM
                closeness > 0.6f -> if (clock % 0.5f < 0.3f) Palette.SODIUM else Palette.EMBER
                else -> if (clock % 2f < 0.2f) Palette.GLOW else Palette.MOSS
            }
            raster.fillRect(x - 1, y + 1, 3, 2, color)
        }
    }

    /** Rings that leave the feet of the runner: the louder the act, the further they get. */
    private fun drawSound(raster: Raster, act: Act?, x: Float, y: Float, part: Float) {
        if (act == null || act.sound == Acoustics.SILENT) return
        val reach = ((act.sound - 24.0) / 32.0 * 3.4 * scale).toFloat()
        for (ring in 0..1) {
            val age = (part + ring * 0.5f) % 1f
            val radius = (4 + age * reach).toInt()
            val color = if (age < 0.35f) Palette.GLOW else if (age < 0.7f) Palette.AURORA else Palette.MOSS
            raster.circle(x.toInt(), y.toInt() - 3, radius, color, dash = 1 + (age * 4).toInt())
        }
    }

    private fun poseFor(act: Act?, climbing: Boolean, x: Float, y: Float, clock: Float) {
        val drawing = (clock * Sky.DRAWINGS_PER_SECOND).toInt() / Sky.DRAWINGS_PER_SECOND
        val travelled = x + y
        when {
            climbing -> pose.climb((y * 1.1f).mod(1f))
            act == Act.CREEP -> pose.creep(quantized(travelled * 0.85f))
            act == Act.WALK -> pose.walk(quantized(travelled * 0.68f))
            act == Act.RUN -> pose.run(quantized(travelled * 0.42f))
            act == Act.TRANSMIT -> pose.transmit(drawing * 0.6f % 1f)
            act == Act.USE || act == Act.DRILL -> pose.use(drawing * (if (act == Act.DRILL) 1.7f else 0.6f) % 1f)
            else -> pose.stand(0.8f * sin(drawing * 1.4f))
        }
    }

    /** Eight drawings for each cycle, as on paper. */
    private fun quantized(phase: Float): Float = (phase.mod(1f) * 8).toInt() / 8f * facing.let { if (it > 0) 1f else -1f }

    /** The edges of the picture close in when something is about to be heard. */
    private fun drawVignette(raster: Raster, tension: Float) {
        val depth = (tension * 46).toInt()
        for (edge in 0 until depth) {
            val level = (depth - edge) / 4
            raster.ditherRect(edge, 0, 1, height, Palette.INK, level)
            raster.ditherRect(width - 1 - edge, 0, 1, height, Palette.INK, level)
        }
    }

    private companion object {
        /** Rows of ground that the camera shows under the building. */
        const val GROUND_SHOWN = 42

        /** Side of the picture the runner is drawn in before being outlined. */
        const val CUTOUT = 96
    }
}
