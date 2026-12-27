package io.github.gaab7564.noisefloor.ui.scene

import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

/**
 * Angles of a body seen from the side, in degrees. Zero hangs straight down, positive swings forwards.
 * Limbs are given as upper and lower part, first the ones on the side of the viewer.
 */
class Pose {
    var lean = 0f
    var nod = 0f
    val nearArm = FloatArray(2)
    val farArm = FloatArray(2)
    val nearLeg = FloatArray(2)
    val farLeg = FloatArray(2)

    fun stand(breath: Float) {
        lean = 2f + breath
        nod = 0f
        set(nearArm, -4f, 8f); set(farArm, 6f, 14f)
        set(nearLeg, 3f, -2f); set(farLeg, -5f, -8f)
    }

    /** [phase] goes from 0 to 1 over two steps. */
    fun walk(phase: Float) = stride(phase, swing = 26f, bend = 48f, lean = 5f, arms = 24f, elbow = 18f)

    fun run(phase: Float) = stride(phase, swing = 46f, bend = 88f, lean = 17f, arms = 48f, elbow = 78f)

    fun creep(phase: Float) {
        stride(phase, swing = 20f, bend = 26f, lean = 30f, arms = 10f, elbow = 46f)
        nod = -18f
        nearLeg[0] += 32f; farLeg[0] += 32f
        nearLeg[1] -= 34f; farLeg[1] -= 34f
        nearArm[0] += 26f; farArm[0] += 30f
        nearArm[1] += 26f; farArm[1] += 30f
    }

    /** Hands and feet take turns on the rungs. */
    fun climb(phase: Float) {
        val wave = sin(phase * TURN)
        lean = 6f
        nod = -14f
        set(nearArm, 128f + 22f * wave, 158f + 10f * wave)
        set(farArm, 128f - 22f * wave, 158f - 10f * wave)
        set(nearLeg, 38f - 30f * wave, -20f + 12f * wave)
        set(farLeg, 38f + 30f * wave, -20f - 12f * wave)
    }

    /** One hand holds the antenna up and keeps it pointed. */
    fun transmit(phase: Float) {
        stand(0f)
        nod = 10f
        set(nearArm, 116f + 3f * sin(phase * TURN), 138f)
        set(farArm, 40f, 92f)
    }

    /** Both hands on something at chest height. */
    fun use(phase: Float) {
        stand(0f)
        lean = 9f
        nod = 8f
        set(nearArm, 38f + 4f * sin(phase * TURN), 92f + 6f * sin(phase * TURN * 2))
        set(farArm, 46f, 88f - 5f * sin(phase * TURN))
    }

    private fun stride(phase: Float, swing: Float, bend: Float, lean: Float, arms: Float, elbow: Float) {
        this.lean = lean
        nod = 0f
        val wave = sin(phase * TURN)
        leg(nearLeg, wave, cos(phase * TURN), swing, bend)
        leg(farLeg, -wave, -cos(phase * TURN), swing, bend)
        set(nearArm, -wave * arms - lean * 0.3f, -wave * arms + elbow)
        set(farArm, wave * arms - lean * 0.3f, wave * arms + elbow)
    }

    /** The knee bends while the leg swings forwards and is almost straight while it carries the weight. */
    private fun leg(leg: FloatArray, wave: Float, speed: Float, swing: Float, bend: Float) {
        val thigh = wave * swing + 4f
        set(leg, thigh, thigh - 6f - bend * max(0f, speed))
    }

    private fun set(limb: FloatArray, upper: Float, lower: Float) {
        limb[0] = upper
        limb[1] = lower
    }

    companion object {
        const val TURN = (2 * PI).toFloat()
    }
}

/** Draws the runner at any size as a dark shape with a lit edge. */
class Figure {
    private val quad = IntArray(8)

    /** Set by each drawing so that lights and sounds can be placed on the body. */
    var headX = 0
        private set
    var headY = 0
        private set

    /**
     * @param x middle of the body
     * @param ground row of the soles
     * @param scale pixels per metre
     * @param facing 1 to the right, -1 to the left
     * @param rim colour of the light behind the runner
     */
    fun draw(raster: Raster, pose: Pose, x: Float, ground: Float, scale: Float, facing: Int, rim: Int) {
        // The hip is as high as the longer leg allows, so the feet never sink and never float.
        val hip = ground - max(reach(pose.nearLeg), reach(pose.farLeg)) * scale - FOOT * scale
        val neckX = x + sin(rad(pose.lean)) * TORSO * scale * facing
        val neckY = hip - cos(rad(pose.lean)) * TORSO * scale
        val shoulderX = x + (neckX - x) * 0.88f
        val shoulderY = hip + (neckY - hip) * 0.88f

        limb(raster, pose.farArm, shoulderX, shoulderY, ARM, scale, facing, 0.085f, Palette.INK, 0, false)
        limb(raster, pose.farLeg, x, hip, LEG, scale, facing, 0.12f, Palette.INK, 0, true)
        pack(raster, x, hip, neckX, neckY, scale, facing)
        torso(raster, x, hip, neckX, neckY, scale, rim)
        limb(raster, pose.nearLeg, x, hip, LEG, scale, facing, 0.135f, Palette.NIGHT, rim, true)
        head(raster, pose, neckX, neckY, scale, facing, rim)
        limb(raster, pose.nearArm, shoulderX, shoulderY, ARM, scale, facing, 0.095f, Palette.NIGHT, rim, false)
    }

    private fun reach(leg: FloatArray): Float = (cos(rad(leg[0])) + cos(rad(leg[1]))) * LEG

    private fun limb(
        raster: Raster, angles: FloatArray, x: Float, y: Float, length: Float, scale: Float, facing: Int,
        width: Float, color: Int, rim: Int, foot: Boolean,
    ) {
        val jointX = x + sin(rad(angles[0])) * length * scale * facing
        val jointY = y + cos(rad(angles[0])) * length * scale
        val endX = jointX + sin(rad(angles[1])) * length * scale * facing
        val endY = jointY + cos(rad(angles[1])) * length * scale
        bone(raster, x, y, jointX, jointY, width * scale, width * 0.85f * scale, color, rim)
        bone(raster, jointX, jointY, endX, endY, width * 0.85f * scale, width * 0.65f * scale, color, rim)
        if (foot) {
            val sole = max(1f, FOOT * scale)
            val left = if (facing > 0) endX - 0.05f * scale else endX - 0.17f * scale
            raster.fillRect(left.toInt(), (endY - 0.5f).toInt(), max(3, (0.22f * scale).toInt()), sole.toInt() + 1, color)
        }
    }

    private fun torso(raster: Raster, hipX: Float, hipY: Float, neckX: Float, neckY: Float, scale: Float, rim: Int) {
        bone(raster, hipX, hipY + 0.04f * scale, neckX, neckY, 0.20f * scale, 0.27f * scale, Palette.INK, rim)
        // Belt: the only horizontal line on the suit, it helps to read the lean.
        raster.fillRect((hipX - 0.10f * scale).toInt(), (hipY - 0.03f * scale).toInt(), max(2, (0.20f * scale).toInt()), max(1, (0.035f * scale).toInt()), Palette.DUSK)
    }

    private fun pack(raster: Raster, hipX: Float, hipY: Float, neckX: Float, neckY: Float, scale: Float, facing: Int) {
        val x = (hipX + neckX) / 2 - facing * 0.17f * scale
        val y = (hipY + neckY) / 2 - 0.06f * scale
        val w = max(2, (0.13f * scale).toInt())
        raster.fillRect((x - w / 2f).toInt(), (y - 0.12f * scale).toInt(), w, (0.30f * scale).toInt(), Palette.INDIGO)
        raster.fillRect((x - w / 2f).toInt(), (y - 0.06f * scale).toInt(), max(1, w / 2), max(1, (0.03f * scale).toInt()), Palette.AURORA)
    }

    private fun head(raster: Raster, pose: Pose, neckX: Float, neckY: Float, scale: Float, facing: Int, rim: Int) {
        val tilt = rad(pose.lean * 0.4f + pose.nod)
        val cx = neckX + sin(tilt) * 0.17f * scale * facing + 0.02f * scale * facing
        val cy = neckY - cos(tilt) * 0.17f * scale
        headX = cx.toInt()
        headY = cy.toInt()
        val radius = max(3, (0.135f * scale).toInt())
        if (rim != 0) raster.disc(headX - 1, headY - 1, radius, rim)
        raster.disc(headX, headY, radius, Palette.INK)
        val visorWidth = max(3, (radius * 1.1f).toInt())
        val visorX = if (facing > 0) headX + radius - visorWidth + 1 else headX - radius
        val visorY = headY - radius / 3
        val visorHeight = max(2, radius * 2 / 3)
        raster.fillRect(visorX, visorY, visorWidth, visorHeight, Palette.SODIUM)
        raster.horizontal(visorX, visorY, visorWidth - 1, Palette.LAMP)
    }

    /** A tapered bar. The rim is the same bar one pixel up and to the left, painted first. */
    private fun bone(raster: Raster, ax: Float, ay: Float, bx: Float, by: Float, wide: Float, narrow: Float, color: Int, rim: Int) {
        val length = max(0.01f, hypot(bx - ax, by - ay))
        val nx = -(by - ay) / length / 2
        val ny = (bx - ax) / length / 2
        val w = max(1.6f, wide)
        val n = max(1.4f, narrow)
        quad[0] = round(ax + nx * w); quad[1] = round(ay + ny * w)
        quad[2] = round(ax - nx * w); quad[3] = round(ay - ny * w)
        quad[4] = round(bx - nx * n); quad[5] = round(by - ny * n)
        quad[6] = round(bx + nx * n); quad[7] = round(by + ny * n)
        if (rim != 0) raster.polygon(quad, -1, -1, rim)
        raster.polygon(quad, 0, 0, color)
        // A polygon thinner than a row leaves nothing behind when the bar is horizontal.
        if (abs(by - ay) < 2f) raster.line(round(ax), round(ay), round(bx), round(by), color)
    }

    private fun round(value: Float): Int = Math.round(value)

    private fun rad(degrees: Float): Float = degrees * (PI / 180).toFloat()

    private companion object {
        const val TORSO = 0.52f
        const val LEG = 0.42f
        const val ARM = 0.27f
        const val FOOT = 0.07f
    }
}
