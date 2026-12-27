package io.github.gaab7564.noisefloor.ui.scene

import io.github.gaab7564.noisefloor.core.physics.Acoustics
import io.github.gaab7564.noisefloor.core.sim.Act
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.RunLog
import io.github.gaab7564.noisefloor.core.world.Barrier
import io.github.gaab7564.noisefloor.core.world.Material
import io.github.gaab7564.noisefloor.core.world.Room
import io.github.gaab7564.noisefloor.core.world.RoomStyle
import io.github.gaab7564.noisefloor.ui.gfx.Dither
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.math.abs
import kotlin.math.sin

/**
 * The building as the recorder sees it. The set is painted once from the same data the rules use, with
 * holes where the sky shows through; then the camera follows the runner across it.
 */
class Stage(private val mission: Mission, private val width: Int, private val height: Int) {
    private val building = mission.building

    /** Pixels per metre. */
    private val scale = if (height >= 260) 24 else 20
    private val set = Raster(building.width * scale, building.height * scale + GROUND)
    private val sky = Landscape(width, height, Hour.NIGHT, aurora = 0.9f)
    private val figure = Figure()
    private val cutout = Raster(CUTOUT, CUTOUT)
    private val pose = Pose()
    private var cameraX = Float.NaN
    private var cameraY = 0f
    private var facing = 1

    init {
        for (room in building.rooms) paintRoom(room)
        paintGround()
        for (barrier in building.barriers) paintBarrier(barrier)
        for (ladder in building.ladders) paintLadder(ladder.x, ladder.top, ladder.bottom)
        for (device in mission.devices) paintCabinet(building.xOf(device.cell), building.yOf(device.cell))
        for (sensor in mission.sensors) paintSensor(building.xOf(sensor.cell), building.yOf(sensor.cell))
    }

    // The set.

    private fun paintRoom(room: Room) {
        val x = room.left * scale
        val y = room.top * scale
        val w = (room.right - room.left) * scale
        val h = (room.bottom - room.top) * scale
        when (room.style) {
            RoomStyle.STREET -> paintYard(x, w, y + h)
            RoomStyle.ROOF -> paintRoof(x, w, y + h)
            RoomStyle.HALL -> paintHall(x, y, w, h)
            RoomStyle.OFFICE -> paintOffice(x, y, w, h)
            else -> paintLab(x, y, w, h)
        }
    }

    private fun paintWall(x: Int, y: Int, w: Int, h: Int, upper: Int, lower: Int, rail: Int) {
        set.fillRect(x, y, w, h, upper)
        set.fillRect(x, y + h - h * 2 / 5, w, h * 2 / 5, lower)
        set.fillRect(x, y + h - h * 2 / 5, w, 1, rail)
        set.ditherRect(x, y, w, h / 6, Palette.INK, 8)
    }

    /** An opening onto the sky, with bars. [star] hangs a paper star in it. */
    private fun paintWindow(x: Int, y: Int, w: Int, h: Int, star: Boolean) {
        set.fillRect(x - 2, y - 2, w + 4, h + 4, Palette.INK)
        set.fillRect(x, y, w, h, HOLE)
        set.fillRect(x + w / 2, y, 1, h, Palette.INK)
        set.fillRect(x, y + h / 2, w, 1, Palette.INK)
        set.fillRect(x - 3, y + h + 1, w + 6, 2, Palette.HAZE)
        if (star) {
            set.vertical(x + w / 2, y, h / 3, Palette.INK)
            ShotPainter.paperStar(set, x + w / 2, y + h / 2 - 1, scale * 2 / 5)
        }
    }

    /** A ceiling lamp and the light under it, which fades towards the floor and the edges. */
    private fun paintLamp(x: Int, y: Int, floor: Int, near: Int, far: Int) {
        set.fillRect(x - 7, y, 14, 3, Palette.INK)
        set.fillRect(x - 5, y + 3, 10, 1, Palette.CREAM)
        for (row in y + 4 until floor) {
            val depth = (row - y) / (floor - y).toFloat()
            val half = 7 + (row - y) * 3 / 5
            for (px in x - half..x + half) {
                if (set.get(px, row) == HOLE) continue
                val inside = 1f - abs(px - x) / (half + 1f)
                val level = (inside * 14f * (1.15f - depth)).toInt()
                if (Dither.covers(px, row, level)) set.set(px, row, if (inside > 0.45f && depth < 0.45f) near else far)
            }
        }
        set.ditherRect(x - (floor - y) / 2, floor - 1, floor - y, 1, near, 9)
    }

    private fun paintHall(x: Int, y: Int, w: Int, h: Int) {
        paintWall(x, y, w, h, Palette.INDIGO, Palette.NIGHT, Palette.DUSK)
        val bay = 5 * scale
        for (index in 0..w / bay) {
            val left = x + index * bay
            if (left + bay * 4 / 5 < x + w) paintWindow(left + scale * 3 / 2, y + scale / 2, scale * 2, scale * 5 / 4, star = index % 2 == 1)
            set.fillRect(left, y, scale / 3, h, Palette.NIGHT)
            set.vertical(left, y, h, Palette.DUSK)
            if (left + scale * 5 / 2 < x + w) paintBench(left + scale * 4, y + h)
        }
        for (index in 0..w / bay) {
            val at = x + index * bay + scale / 6
            if (index % 2 == 1 && at < x + w - scale) paintLamp(at, y + 2, y + h, Palette.EMBER, Palette.RUST)
        }
        paintPlant(x + scale * 3 / 2 + 6, y + h)
    }

    private fun paintBench(x: Int, floor: Int) {
        if (building.ladders.any { abs(it.x * scale - x) < 2 * scale }) return
        set.fillRect(x, floor - 9, scale, 3, Palette.RUST)
        set.horizontal(x, floor - 9, scale, Palette.EMBER)
        set.fillRect(x + 2, floor - 6, 2, 6, Palette.INK)
        set.fillRect(x + scale - 4, floor - 6, 2, 6, Palette.INK)
    }

    private fun paintPlant(x: Int, floor: Int) {
        set.fillRect(x - 4, floor - 9, 9, 9, Palette.RUST)
        set.horizontal(x - 5, floor - 10, 11, Palette.EMBER)
        for (leaf in -3..3) {
            set.line(x, floor - 10, x + leaf * 4, floor - 26 + abs(leaf) * 4, Palette.MOSS)
            set.line(x + 1, floor - 10, x + leaf * 4 + 1, floor - 25 + abs(leaf) * 4, Palette.PINE)
        }
    }

    private fun paintOffice(x: Int, y: Int, w: Int, h: Int) {
        paintWall(x, y, w, h, Palette.NIGHT, Palette.INK, Palette.INDIGO)
        val bay = 4 * scale
        for (index in 0..w / bay) {
            val left = x + index * bay + scale / 2
            if (left + scale * 5 / 2 > x + w) break
            if (index % 3 == 1) paintWindow(left + scale / 2, y + scale * 3 / 5, scale * 3 / 2, scale, star = true)
            else paintOfficeDoor(left + scale / 2, y + h, lit = index % 3 == 0)
            if (left + scale * 7 / 2 < x + w && index % 2 == 0) paintBinders(left + scale * 5 / 2, y + h)
        }
        for (index in 0..w / bay) {
            val at = x + index * bay + scale * 5 / 2
            if (index % 2 == 0 && at < x + w - scale) paintLamp(at, y + 2, y + h, Palette.EMBER, Palette.RUST)
        }
    }

    /** A closed door with a frosted pane; behind some of them somebody forgot the light on. */
    private fun paintOfficeDoor(x: Int, floor: Int, lit: Boolean) {
        val w = scale
        val h = scale * 2
        set.fillRect(x - 2, floor - h - 2, w + 4, h + 2, Palette.INK)
        set.fillRect(x, floor - h, w, h, Palette.INDIGO)
        set.fillRect(x + 4, floor - h + 5, w - 8, scale * 4 / 5, if (lit) Palette.SODIUM else Palette.DUSK)
        if (lit) set.ditherRect(x + 4, floor - h + 5, w - 8, scale * 4 / 5, Palette.LAMP, 8)
        set.fillRect(x + w - 5, floor - h / 2, 3, 2, Palette.MIST)
    }

    private fun paintBinders(x: Int, floor: Int) {
        val w = scale * 5 / 4
        val h = scale * 3 / 2
        set.fillRect(x, floor - h, w, h, Palette.INK)
        for (row in 0..2) for (binder in 0 until w / 4) {
            val color = when ((Noise.at(x + binder, row, 91) * 4).toInt()) {
                0 -> Palette.WINE
                1 -> Palette.PINE
                2 -> Palette.DUSK
                else -> Palette.INDIGO
            }
            set.fillRect(x + 2 + binder * 4, floor - h + 3 + row * (h / 3), 3, h / 3 - 4, color)
        }
        set.frame(x, floor - h, w, h, Palette.INDIGO)
    }

    private fun paintLab(x: Int, y: Int, w: Int, h: Int) {
        paintWall(x, y, w, h, Palette.PINE, Palette.NIGHT, Palette.MOSS)
        for (column in x until x + w step scale / 2) set.vertical(column, y, h * 3 / 5, Palette.NIGHT)
        var at = x + scale / 2
        var index = 0
        while (at + scale * 2 < x + w) {
            val cell = at / scale
            val taken = mission.devices.any { building.xOf(it.cell) in cell - 1..cell + 2 && building.yOf(it.cell) * scale in y until y + h }
            if (!taken) paintWorkbench(at, y + h, index)
            at += scale * 5 / 2
            index++
        }
        var lamp = x + scale * 3 / 2
        while (lamp < x + w - scale) {
            paintLamp(lamp, y + 2, y + h, Palette.AURORA, Palette.MOSS)
            lamp += scale * 4
        }
    }

    private fun paintWorkbench(x: Int, floor: Int, index: Int) {
        val w = scale * 2
        val top = floor - scale * 9 / 10
        set.fillRect(x, top, w, 3, Palette.HAZE)
        set.horizontal(x, top, w, Palette.MIST)
        set.fillRect(x + 3, top + 3, 3, floor - top - 3, Palette.INK)
        set.fillRect(x + w - 6, top + 3, 3, floor - top - 3, Palette.INK)
        set.fillRect(x + 9, top + 8, w - 18, floor - top - 8, Palette.INDIGO)
        // An instrument with a green screen, and a stack of smaller boxes.
        set.fillRect(x + 4, top - 15, 20, 15, Palette.INK)
        set.fillRect(x + 6, top - 13, 11, 8, Palette.MOSS)
        for (dot in 0 until 11) set.set(x + 6 + dot, top - 9 + (2 * sin(dot * 1.1f + index)).toInt(), Palette.GLOW)
        set.fillRect(x + 19, top - 12, 2, 2, Palette.SODIUM)
        set.fillRect(x + 19, top - 8, 2, 2, Palette.MIST)
        set.fillRect(x + 28, top - 7 - index % 2 * 4, 13, 7 + index % 2 * 4, Palette.DUSK)
        set.horizontal(x + 28, top - 7 - index % 2 * 4, 13, Palette.HAZE)
        set.fillRect(x + 31, top - 4, 6, 1, Palette.LAMP)
        // A shelf on the wall.
        set.fillRect(x + 2, top - scale * 5 / 4, w - 4, 2, Palette.HAZE)
        for (box in 0..3) {
            val tall = 5 + (Noise.at(box, index, 17) * 7).toInt()
            set.fillRect(x + 4 + box * 10, top - scale * 5 / 4 - tall, 8, tall, if (box % 2 == 0) Palette.INK else Palette.INDIGO)
        }
    }

    private fun paintYard(x: Int, w: Int, floor: Int) {
        // A street lamp, a fence half buried in snow, and tracks nobody will ask about.
        val pole = x + w / 2 + 4
        set.fillRect(pole, floor - scale * 3, 2, scale * 3, Palette.INK)
        set.fillRect(pole - 8, floor - scale * 3, 11, 2, Palette.INK)
        set.fillRect(pole - 10, floor - scale * 3 + 2, 7, 2, Palette.DUSK)
        for (post in x until x + w step 9) set.fillRect(post, floor - 15, 2, 15, Palette.INK)
        set.fillRect(x, floor - 12, w, 1, Palette.INK)
        set.fillRect(x, floor - 7, w, 1, Palette.INK)
    }

    private fun paintRoof(x: Int, w: Int, floor: Int) {
        set.fillRect(x, floor - 4, w, 4, Palette.MIST)
        for (column in 0 until w) {
            val drift = (Noise.smooth(column / 23f, 12) * 6).toInt()
            set.vertical(x + column, floor - 4 - drift, drift, if (drift > 4) Palette.CREAM else Palette.MIST)
        }
        val unit = x + w * 2 / 3
        set.fillRect(unit, floor - 22, 34, 18, Palette.INDIGO)
        set.fillRect(unit, floor - 25, 34, 3, Palette.MIST)
        for (slot in 0..3) set.horizontal(unit + 4, floor - 18 + slot * 4, 26, Palette.INK)
        val mast = x + w / 5
        set.vertical(mast, floor - scale * 2, scale * 2 - 4, Palette.DUSK)
        set.line(mast, floor - scale * 2, mast - 10, floor - 4, Palette.INDIGO)
        set.line(mast, floor - scale * 2, mast + 10, floor - 4, Palette.INDIGO)
        for (arm in 1..3) set.horizontal(mast - 5, floor - scale * 2 + arm * 6, 11, Palette.HAZE)
    }

    private fun paintGround() {
        val floor = building.height * scale
        for (column in 0 until set.width) {
            val room = building.rooms.firstOrNull { it.contains(column / scale, building.height - 1) }
            val isOutside = room == null || room.style == RoomStyle.STREET
            for (row in 0 until GROUND) {
                val color = when {
                    !isOutside -> if (row < 5) Palette.DUSK else Palette.INK
                    row < 3 -> Palette.CREAM
                    else -> Dither.ramp(SNOW, (row - 3) / 26f, column, row)
                }
                set.set(column, floor + row, color)
            }
        }
    }

    private fun paintBarrier(barrier: Barrier) {
        val from = barrier.from * scale
        val length = (barrier.to - barrier.from) * scale
        val at = barrier.line * scale
        val half = when (barrier.material) {
            Material.CONCRETE -> 4
            Material.PARTITION -> 2
            Material.GLASS -> 1
        }
        val color = if (barrier.material == Material.GLASS) Palette.HAZE else Palette.INK
        if (!barrier.vertical) {
            set.fillRect(from, at - half + 2, length, half * 2, color)
            // The top of a slab is the floor of the storey above and catches the light.
            if (barrier.line > building.walkways.minOf { it.y }) set.fillRect(from, at - half + 2, length, 1, Palette.HAZE)
            return
        }
        set.fillRect(at - half, from, half * 2, length, color)
        set.vertical(at - half, from, length, if (barrier.material == Material.GLASS) Palette.GLOW else Palette.DUSK)
        for (walkway in building.walkways) {
            if (walkway.y !in barrier.from until barrier.to || barrier.line !in walkway.left + 1..walkway.right) continue
            val tall = scale * 2
            val top = (walkway.y + 1) * scale - tall
            set.fillRect(at - half - 2, top - 2, half * 2 + 4, 2, Palette.HAZE)
            set.fillRect(at - half, top, half * 2, tall, Palette.INDIGO)
            set.fillRect(at - half + 1, top + 4, maxOf(1, half * 2 - 2), scale / 2, Palette.DUSK)
            set.fillRect(at - half, top + scale, 1, 3, Palette.LAMP)
        }
    }

    private fun paintLadder(column: Int, top: Int, bottom: Int) {
        val x = column * scale + scale / 2
        val from = top * scale + scale / 4
        val to = (bottom + 1) * scale
        // The hatch in the slab.
        for (line in top + 1..bottom) set.fillRect(x - 9, line * scale - 4, 18, 9, Palette.NIGHT)
        for (y in from + 3 until to step 6) set.horizontal(x - 5, y, 11, Palette.HAZE)
        set.vertical(x - 6, from, to - from, Palette.MIST)
        set.vertical(x + 6, from, to - from, Palette.MIST)
    }

    private fun paintCabinet(column: Int, row: Int) {
        val x = column * scale + 1
        val floor = (row + 1) * scale
        val h = scale * 5 / 4
        set.fillRect(x, floor - h, scale - 2, h, Palette.DUSK)
        set.frame(x, floor - h, scale - 2, h, Palette.HAZE)
        for (drawer in 1..3) {
            val y = floor - h + drawer * h / 4
            set.horizontal(x + 1, y, scale - 4, Palette.INK)
            set.fillRect(x + scale / 2 - 3, y - 4, 5, 1, Palette.LAMP)
        }
        set.fillRect(x + 4, floor - h - 5, 5, 5, Palette.CREAM)
    }

    private fun paintSensor(column: Int, row: Int) {
        val x = column * scale + scale / 2
        val y = row * scale + scale / 2
        set.fillRect(x, row * scale + 4, 1, y - row * scale - 4, Palette.MIST)
        set.fillRect(x - 2, y - 3, 5, 6, Palette.HAZE)
        set.fillRect(x - 2, y - 3, 5, 2, Palette.CREAM)
    }

    // The recording.

    /**
     * Draws the second [now] of a run at the origin of the current window.
     *
     * @param tension 0 to 1, how close the nearest sensor is to its limit
     */
    fun draw(raster: Raster, log: RunLog, now: Float, clock: Float, tension: Float) {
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
        raster.blit(set, left, top, width, height, 0, 0, transparent = HOLE)
        drawSensors(raster, log, tick, left, top, clock)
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
        cutout.fill(HOLE)
        figure.draw(cutout, pose, CUTOUT / 2f, CUTOUT - 4f, scale * 1.08f, facing, rim = 0)
        for (row in 1 until CUTOUT - 1) for (column in 1 until CUTOUT - 1) {
            val color = cutout.get(column, row)
            val shown = when {
                color != HOLE -> color
                cutout.get(column + 1, row) != HOLE || cutout.get(column, row + 1) != HOLE -> light
                cutout.get(column - 1, row) != HOLE -> Palette.DUSK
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
        val wantedY = (y - height * 0.66f).coerceIn(-height * 0.2f, building.height * scale + GROUND_SHOWN - height.toFloat())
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
            raster.set(column, row, Dither.ramp(SNOW, 0.35f + (row - shore) / 90f, column, row))
        }
        for (flake in 0 until 50) {
            val speed = 16f + Noise.at(flake, 71) * 18f
            val x = (Noise.at(flake, 72) * width + sin(clock * 0.7f + flake) * 9f - left * 0.6f).mod(width.toFloat())
            val y = (Noise.at(flake, 73) * height + clock * speed).mod(height.toFloat())
            raster.set(x.toInt(), y.toInt(), if (flake % 4 == 0) Palette.CREAM else Palette.MIST)
        }
    }

    /** The light on each sensor changes colour and rhythm as the trace gets close to the threshold. */
    private fun drawSensors(raster: Raster, log: RunLog, tick: Int, left: Int, top: Int, clock: Float) {
        for (index in mission.sensors.indices) {
            val cell = mission.sensors[index].cell
            val x = building.xOf(cell) * scale + scale / 2 - left
            val y = building.yOf(cell) * scale + scale / 2 - top
            val margin = if (tick < log.ticks) log.margin(index, tick + 1) else Double.MAX_VALUE
            val color = when {
                margin <= 0 -> Palette.ALARM
                margin < 3 -> if (clock % 0.5f < 0.3f) Palette.SODIUM else Palette.EMBER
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
            act == Act.USE || act == Act.DRILL -> pose.use(drawing * 0.6f % 1f)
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
        /** Value of the pixels of the set that let the sky through. */
        const val HOLE = 0

        /** Rows of ground under the building, and how many of them the camera shows. */
        const val GROUND = 60
        const val GROUND_SHOWN = 42

        /** Side of the picture the runner is drawn in before being outlined. */
        const val CUTOUT = 96

        val SNOW = intArrayOf(Palette.MIST, Palette.HAZE, Palette.DUSK, Palette.INDIGO, Palette.NIGHT)
    }
}
