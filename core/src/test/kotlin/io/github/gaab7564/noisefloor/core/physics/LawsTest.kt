package io.github.gaab7564.noisefloor.core.physics

import kotlin.math.exp
import kotlin.test.Test
import kotlin.test.assertEquals

class LawsTest {
    @Test
    fun `doubling the distance costs six decibels`() {
        assertEquals(-6.02, Acoustics.levelAt(44.0, 8.0) - Acoustics.levelAt(44.0, 4.0), 0.01)
    }

    @Test
    fun `sound is not louder below one metre`() {
        assertEquals(44.0, Acoustics.levelAt(44.0, 0.2))
    }

    @Test
    fun `distance and level are inverse`() {
        val distance = Acoustics.distanceFor(56.0, 33.0, barrierLoss = 10.0)
        assertEquals(33.0, Acoustics.levelAt(56.0, distance, barrierLoss = 10.0), 1e-9)
    }

    @Test
    fun `two equal noises are three decibels louder than one`() {
        assertEquals(43.01, Acoustics.sum(40.0, 40.0), 0.01)
        assertEquals(40.0, Acoustics.sum(40.0, Acoustics.SILENT))
        assertEquals(40.0, Acoustics.sum(Acoustics.SILENT, 40.0))
    }

    @Test
    fun `a warm body reaches the temperature predicted by the closed formula`() {
        val seconds = Heat.timeToReach(from = 30.0, to = 8.0, air = 5.0, timeConstant = 12.0)
        assertEquals(8.0, Heat.step(30.0, 5.0, 0.0, 600.0, exp(-seconds / 12.0)), 1e-9)
    }

    @Test
    fun `constant power settles at the predicted rise`() {
        // The step lasts a second, so a tenth of the power for a tenth of the time is the same as a finer step.
        var body = 5.0
        repeat(2000) { body = Heat.step(body, 5.0, 300.0 * 0.1, 600.0, exp(-0.1 / 12.0)) }
        assertEquals(Heat.settlingRise(300.0, 600.0, 12.0), body - 5.0, 0.1)

        // With the steps of the game the difference is still small.
        repeat(200) { body = Heat.step(body, 5.0, 300.0, 600.0, exp(-1.0 / 12.0)) }
        assertEquals(Heat.settlingRise(300.0, 600.0, 12.0), body - 5.0, 0.3)
    }

    @Test
    fun `hold-up of the sensor bus`() {
        assertEquals(8.3, Electricity.holdUp(24.0, 12.0, 12.0), 0.05)
        assertEquals(4.2, Electricity.holdUp(24.0, 12.0, 6.0), 0.05)
        assertEquals(12.0, Electricity.timeConstant(24.0, 17.2, 4.0), 0.05)
    }

    @Test
    fun `breaker currents`() {
        assertEquals(17.0, Electricity.current(3900.0, 230.0), 0.05)
        assertEquals(15.2, Electricity.current(3500.0, 230.0), 0.05)
        assertEquals(5.0, Electricity.parallel(10.0, 10.0), 1e-9)
    }

    @Test
    fun `flux density falls with the square of the distance`() {
        assertEquals(4.0, Radio.fluxDensity(250.0, 3.0) / Radio.fluxDensity(250.0, 6.0), 1e-9)
        assertEquals(2.2, Radio.fluxDensity(250.0, 3.0), 0.02)
        assertEquals(3.0, Radio.distanceFor(250.0, Radio.fluxDensity(250.0, 3.0)), 1e-9)
    }
}
