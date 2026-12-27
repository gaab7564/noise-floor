package io.github.gaab7564.noisefloor.ui.scene

import io.github.gaab7564.noisefloor.core.missions.MicrophonePair
import io.github.gaab7564.noisefloor.core.missions.PassCheck
import io.github.gaab7564.noisefloor.core.missions.RadioLink
import io.github.gaab7564.noisefloor.core.sim.Device
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.RadioMonitor
import io.github.gaab7564.noisefloor.core.sim.Sensor
import io.github.gaab7564.noisefloor.core.sim.ThermalCamera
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
 * The building as a painted set. It is made once from the same data the rules use, with holes where the
 * sky shows through.
 *
 * @param scale pixels per metre
 */
class StageSet(private val mission: Mission, private val scale: Int) {
    private val building = mission.building

    /** The finished set; the pixels equal to [HOLE] are holes. */
    val picture = Raster(building.width * scale, building.height * scale + GROUND)
    private val set = picture

    init {
        for (room in building.rooms) paintRoom(room)
        paintGround()
        for (barrier in building.barriers) paintBarrier(barrier)
        for (ladder in building.ladders) paintLadder(ladder.x, ladder.top, ladder.bottom)
        for (device in mission.devices) paintDevice(device)
        for (sensor in mission.sensors) paintSensor(sensor)
        for (special in mission.specials) if (special is RadioLink) {
            paintAntenna(building.xOf(special.cell) * scale + scale / 2, building.yOf(special.cell) * scale + scale / 2)
        }
    }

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
            RoomStyle.LAB -> paintLab(x, y, w, h)
            RoomStyle.STORE -> paintStore(x, y, w, h)
            RoomStyle.DATA_HALL -> paintDataHall(x, y, w, h, isHot = room.air > 30)
            RoomStyle.PLANT -> paintPlant(x, y, w, h)
            RoomStyle.HANGAR -> paintHangar(x, y, w, h)
            RoomStyle.GANTRY -> paintGantry(x, y, w, h)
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
        paintFlower(x + scale * 3 / 2 + 6, y + h)
    }

    private fun paintBench(x: Int, floor: Int) {
        if (building.ladders.any { abs(it.x * scale - x) < 2 * scale }) return
        set.fillRect(x, floor - 9, scale, 3, Palette.RUST)
        set.horizontal(x, floor - 9, scale, Palette.EMBER)
        set.fillRect(x + 2, floor - 6, 2, 6, Palette.INK)
        set.fillRect(x + scale - 4, floor - 6, 2, 6, Palette.INK)
    }

    private fun paintFlower(x: Int, floor: Int) {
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

    /** Steel shelves up to the ceiling, with more boxes than anybody will ever open. */
    private fun paintStore(x: Int, y: Int, w: Int, h: Int) {
        paintWall(x, y, w, h, Palette.INDIGO, Palette.NIGHT, Palette.DUSK)
        val bay = scale * 2
        for (left in x + 4 until x + w - bay step bay) {
            set.fillRect(left, y + h / 5, 2, h * 4 / 5, Palette.HAZE)
            set.fillRect(left + bay - 4, y + h / 5, 2, h * 4 / 5, Palette.HAZE)
            for (shelf in 1..3) {
                val top = y + h / 5 + shelf * h / 5
                set.fillRect(left, top, bay - 2, 2, Palette.HAZE)
                for (box in 0 until 4) {
                    val dice = Noise.at(left / bay * 4 + box, shelf, 37)
                    if (dice < 0.2f) continue
                    val tall = 5 + (dice * (h / 5 - 9)).toInt()
                    val wide = (bay - 8) / 4
                    set.fillRect(left + 4 + box * wide, top - tall, wide - 2, tall, if (dice > 0.8f) Palette.RUST else if (dice > 0.5f) Palette.DUSK else Palette.INK)
                    set.fillRect(left + 6 + box * wide, top - tall / 2, wide - 6, 1, Palette.MIST)
                }
            }
        }
        for (lamp in x + scale * 2 until x + w - scale step scale * 5) paintLamp(lamp, y + 2, y + h, Palette.DUSK, Palette.INDIGO)
    }

    /** Two rows of cabinets full of small lights. In the hot aisle the air itself seems to glow. */
    private fun paintDataHall(x: Int, y: Int, w: Int, h: Int, isHot: Boolean) {
        paintWall(x, y, w, h, Palette.NIGHT, Palette.INK, Palette.INDIGO)
        val wide = scale * 9 / 8
        val tall = h * 3 / 4
        for (left in x + 3 until x + w - wide step wide + 2) {
            val top = y + h - tall
            set.fillRect(left, top, wide, tall, Palette.INK)
            set.frame(left, top, wide, tall, if (isHot) Palette.RUST else Palette.DUSK)
            for (row in top + 5 until y + h - 5 step 4) {
                set.fillRect(left + 3, row, wide - 6, 2, Palette.INDIGO)
                val dice = Noise.at(left, row, 53)
                if (dice > 0.35f) set.fillRect(left + 5, row, 2, 1, if (dice > 0.9f) Palette.SODIUM else Palette.AURORA)
                if (dice > 0.6f) set.fillRect(left + 9, row, 1, 1, Palette.GLOW)
            }
        }
        set.fillRect(x, y + 5, w, 4, Palette.INDIGO)
        set.horizontal(x, y + 5, w, Palette.HAZE)
        val near = if (isHot) Palette.EMBER else Palette.HAZE
        val far = if (isHot) Palette.RUST else Palette.DUSK
        for (lamp in x + scale * 2 until x + w - scale step scale * 4) paintLamp(lamp, y + 9, y + h, near, far)
        if (isHot) set.ditherRect(x, y + h - 14, w, 14, Palette.EMBER, 5)
    }

    /** Pipes, valves and a machine that has not been painted since the mine was open. */
    private fun paintPlant(x: Int, y: Int, w: Int, h: Int) {
        paintWall(x, y, w, h, Palette.INDIGO, Palette.INK, Palette.DUSK)
        for ((index, color) in intArrayOf(Palette.HAZE, Palette.RUST, Palette.DUSK).withIndex()) {
            val row = y + 6 + index * 7
            set.fillRect(x, row, w, 4, color)
            set.horizontal(x, row, w, if (color == Palette.RUST) Palette.EMBER else Palette.MIST)
            for (joint in x + 11 + index * 17 until x + w step scale * 3) set.fillRect(joint, row - 1, 4, 6, Palette.INK)
        }
        for ((index, left) in (x + scale until x + w - scale * 3 step scale * 5).withIndex()) {
            if (index % 2 == 0) paintValve(left, y + 24, y + h) else paintPump(left, y + h)
        }
        for (lamp in x + scale * 3 until x + w - scale step scale * 5) paintLamp(lamp, y + 27, y + h, Palette.EMBER, Palette.RUST)
    }

    private fun paintValve(x: Int, top: Int, floor: Int) {
        set.fillRect(x, top, 5, floor - top, Palette.DUSK)
        set.vertical(x, top, floor - top, Palette.HAZE)
        val wheel = (top + floor) / 2 - 4
        set.fillRect(x - 2, wheel - 4, 9, 9, Palette.INK)
        set.circle(x + 2, wheel, 6, Palette.EMBER)
        set.circle(x + 2, wheel, 5, Palette.EMBER)
        set.horizontal(x - 3, wheel, 11, Palette.EMBER)
    }

    private fun paintPump(x: Int, floor: Int) {
        val w = scale * 5 / 3
        set.fillRect(x, floor - scale, w, scale, Palette.PINE)
        set.fillRect(x, floor - scale, w, 2, Palette.MOSS)
        set.disc(x + w / 2, floor - scale / 2, scale / 3, Palette.INK)
        set.circle(x + w / 2, floor - scale / 2, scale / 3, Palette.MOSS)
        set.fillRect(x + w - 8, floor - scale - 9, 4, 9, Palette.HAZE)
        set.fillRect(x + 3, floor - scale + 5, 5, 3, Palette.SODIUM)
    }

    /** The hall where the ship waits on its cradle. */
    private fun paintHangar(x: Int, y: Int, w: Int, h: Int) {
        paintWall(x, y, w, h, Palette.DUSK, Palette.INDIGO, Palette.HAZE)
        for (beam in x until x + w step scale * 3) {
            set.fillRect(beam, y, 4, h, Palette.INDIGO)
            set.line(beam, y + h / 3, beam + scale, y, Palette.INDIGO)
        }
        for (lamp in x + scale until x + w step scale * 3) paintLamp(lamp, y + 2, y + h, Palette.MIST, Palette.HAZE)
        paintShip(x + w * 2 / 5, y + h - 8, minOf(w * 3 / 5, scale * 9))
    }

    /** A probe lying on its side: a body wrapped in gold foil, a long boom and a wide antenna. */
    private fun paintShip(x: Int, floor: Int, length: Int) {
        val tall = scale * 7 / 4
        val top = floor - tall - 6
        val body = length * 3 / 5
        for (column in 0 until body) for (row in 0 until tall) {
            val fold = Noise.rough((column + row * 0.6f) / 5f, 71) + (if (row < tall / 3) 0.2f else -0.1f)
            set.set(x + column, top + row, if (fold > 0.75f) Palette.LAMP else if (fold > 0.5f) Palette.SODIUM else if (fold > 0.3f) Palette.EMBER else Palette.RUST)
        }
        set.frame(x, top, body, tall, Palette.INK)
        for (row in -tall * 3 / 4..tall * 3 / 4) {
            val depth = 10 - 10 * row * row / (tall * tall * 9 / 16)
            set.horizontal(x - 12 + 10 - depth, top + tall / 2 + row, depth + 2, if (row < 0) Palette.CREAM else Palette.MIST)
        }
        set.line(x - 22, top + tall / 2, x - 8, top + tall / 2, Palette.CREAM)
        for (step in 0 until length - body step 8) {
            set.line(x + body + step, top + 6, x + body + step + 8, top + tall - 10, Palette.MIST)
            set.line(x + body + step, top + tall - 10, x + body + step + 8, top + 6, Palette.HAZE)
        }
        for (leg in intArrayOf(6, body - 12)) set.fillRect(x + leg, top + tall, 6, floor + 8 - top - tall, Palette.INK)
    }

    /** The launch tower: open steel, and the white side of the rocket behind it. */
    private fun paintGantry(x: Int, y: Int, w: Int, h: Int) {
        set.fillRect(x, y, w, h, HOLE)
        val hull = x + w / 2
        val wide = minOf(w / 2 - 6, scale * 3)
        for (column in 0 until wide) {
            val shade = column.toFloat() / wide
            for (row in 0 until h) set.set(hull + column, y + row, if (shade < 0.2f) Palette.CREAM else Dither.ramp(SNOW, shade * 0.6f, column, row))
        }
        for (ring in y + scale until y + h step scale * 2) set.fillRect(hull, ring, wide, 2, Palette.DUSK)
        for (row in 0 until h step scale) {
            set.horizontal(x, y + row, w / 2, Palette.INK)
            set.line(x + 4, y + row, x + w / 2 - 6, y + row + scale, Palette.INK)
            set.line(x + w / 2 - 6, y + row, x + 4, y + row + scale, Palette.INK)
        }
        for (post in intArrayOf(x + 3, x + w / 2 - 7)) set.fillRect(post, y, 4, h, Palette.INK)
        for (lamp in y + scale / 2 until y + h step scale * 2) set.fillRect(x + w / 2 - 7, lamp, 4, 3, Palette.SODIUM)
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

    private fun paintDevice(device: Device) {
        val x = building.xOf(device.cell) * scale
        val floor = (building.yOf(device.cell) + 1) * scale
        when (device.id) {
            "switch", "fan" -> paintWallBox(x, floor, isFan = device.id == "fan")
            "console", "printer" -> paintDesk(x, floor)
            "oven", "heater", "kettle" -> paintAppliance(x, floor)
            "safe" -> paintSafe(x, floor)
            "block" -> paintBlock(x, floor)
            "hatch" -> paintHatch(x, floor)
            else -> paintCabinet(x + 1, floor)
        }
    }

    private fun paintWallBox(x: Int, floor: Int, isFan: Boolean) {
        val top = floor - scale * 7 / 4
        set.fillRect(x + 4, top, scale - 8, scale * 4 / 5, Palette.HAZE)
        set.frame(x + 4, top, scale - 8, scale * 4 / 5, Palette.INK)
        if (isFan) {
            set.circle(x + scale / 2, top + scale * 2 / 5, scale / 4, Palette.INK)
            set.line(x + scale / 2 - 4, top + scale * 2 / 5 - 4, x + scale / 2 + 4, top + scale * 2 / 5 + 4, Palette.INK)
        } else {
            set.fillRect(x + scale / 2 - 2, top + 4, 4, scale / 2 - 2, Palette.INK)
            set.fillRect(x + scale / 2 - 2, top + 4, 4, 5, Palette.SODIUM)
        }
        set.fillRect(x + scale / 2, top + scale * 4 / 5, 1, floor - top - scale * 4 / 5, Palette.INK)
    }

    private fun paintDesk(x: Int, floor: Int) {
        val top = floor - scale * 4 / 5
        set.fillRect(x - 4, top, scale + 8, 3, Palette.MIST)
        set.fillRect(x - 2, top + 3, scale + 4, floor - top - 3, Palette.INDIGO)
        set.fillRect(x + 2, top - 15, scale - 4, 13, Palette.INK)
        set.fillRect(x + 4, top - 13, scale - 8, 9, Palette.MOSS)
        for (line in 0..2) set.horizontal(x + 5, top - 12 + line * 3, 5 + line * 3, Palette.GLOW)
    }

    private fun paintAppliance(x: Int, floor: Int) {
        val top = floor - scale * 4 / 5
        set.fillRect(x + 1, top, scale - 2, scale * 4 / 5, Palette.MIST)
        set.frame(x + 1, top, scale - 2, scale * 4 / 5, Palette.INK)
        set.fillRect(x + 4, top + 7, scale - 8, scale / 3, Palette.INK)
        set.fillRect(x + 4, top + 3, 3, 2, Palette.SODIUM)
        set.fillRect(x + 9, top + 3, scale - 13, 2, Palette.DUSK)
    }

    private fun paintSafe(x: Int, floor: Int) {
        val top = floor - scale * 5 / 4
        set.fillRect(x - 2, top, scale + 4, scale * 5 / 4, Palette.HAZE)
        set.frame(x - 2, top, scale + 4, scale * 5 / 4, Palette.INK)
        set.frame(x + 1, top + 3, scale - 2, scale * 5 / 4 - 6, Palette.DUSK)
        set.disc(x + scale / 2, top + scale / 2 + 2, 5, Palette.INK)
        set.circle(x + scale / 2, top + scale / 2 + 2, 4, Palette.CREAM)
    }

    private fun paintBlock(x: Int, floor: Int) {
        val top = floor - scale * 4 / 5
        set.fillRect(x - 6, top, scale + 12, 3, Palette.RUST)
        set.fillRect(x - 3, top + 3, 3, floor - top - 3, Palette.INK)
        set.fillRect(x + scale, top + 3, 3, floor - top - 3, Palette.INK)
        set.fillRect(x + 5, top - 8, scale - 10, 8, Palette.EMBER)
        set.fillRect(x + 5, top - 8, scale - 10, 2, Palette.SODIUM)
    }

    private fun paintHatch(x: Int, floor: Int) {
        val y = floor - scale * 5 / 4
        set.disc(x + scale / 2, y, scale / 3, Palette.INK)
        set.circle(x + scale / 2, y, scale / 3, Palette.CREAM)
        set.fillRect(x + scale / 2 - 2, y - 2, 4, 4, Palette.AURORA)
        for (step in 0..2) set.horizontal(x + 3, floor - 3 - step * 6, scale - 6, Palette.MIST)
    }

    private fun paintCabinet(x: Int, floor: Int) {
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

    private fun paintSensor(sensor: Sensor) {
        val x = building.xOf(sensor.cell) * scale + scale / 2
        val y = building.yOf(sensor.cell) * scale + scale / 2
        when (sensor) {
            is ThermalCamera -> paintCamera(x, y)
            is RadioMonitor -> paintAntenna(x, y)
            is PassCheck -> paintDish(x, y + scale / 2)
            is MicrophonePair -> {
                paintMicrophone(x, y)
                paintMicrophone(building.xOf(sensor.other) * scale + scale / 2, y)
            }
            else -> paintMicrophone(x, y)
        }
    }

    private fun paintMicrophone(x: Int, y: Int) {
        val ceiling = y - scale / 2 + 4
        set.fillRect(x, ceiling, 1, y - ceiling, Palette.MIST)
        set.fillRect(x - 2, y - 3, 5, 6, Palette.HAZE)
        set.fillRect(x - 2, y - 3, 5, 2, Palette.CREAM)
    }

    private fun paintCamera(x: Int, y: Int) {
        set.fillRect(x - 1, y - scale / 2 + 2, 2, scale / 2, Palette.MIST)
        set.fillRect(x - 6, y - 4, 13, 7, Palette.HAZE)
        set.fillRect(x - 6, y - 4, 13, 2, Palette.CREAM)
        set.fillRect(x + 7, y - 3, 2, 5, Palette.ROSE)
    }

    private fun paintAntenna(x: Int, y: Int) {
        set.fillRect(x, y - scale / 2 + 2, 1, scale, Palette.MIST)
        for (arm in 1..3) set.horizontal(x - arm * 2, y - 8 + arm * 4, arm * 4 + 1, Palette.CREAM)
    }

    private fun paintDish(x: Int, floor: Int) {
        set.fillRect(x - 1, floor - 8, 3, 8, Palette.HAZE)
        for (row in -7..7) set.horizontal(x - 6 + row * row / 9, floor - 14 + row, 3, Palette.CREAM)
        set.line(x - 4, floor - 14, x + 5, floor - 17, Palette.MIST)
    }

    companion object {
        /** Value of the pixels that let the sky through. */
        const val HOLE = 0

        /** Rows of ground under the building. */
        private const val GROUND = 60

        /** Snow, from the light to the dark. */
        val SNOW = intArrayOf(Palette.MIST, Palette.HAZE, Palette.DUSK, Palette.INDIGO, Palette.NIGHT)
    }
}
