package io.github.gaab7564.noisefloor.core.sim

import io.github.gaab7564.noisefloor.core.logic.Circuit
import io.github.gaab7564.noisefloor.core.logic.SensorInput
import io.github.gaab7564.noisefloor.core.logic.Voter
import io.github.gaab7564.noisefloor.core.world.Building
import io.github.gaab7564.noisefloor.core.world.RoomStyle
import io.github.gaab7564.noisefloor.core.world.building
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EngineTest {
    private val corridor: Building = building(20, 3) {
        room("warm", 0..9, 0..2, 20.0, RoomStyle.HALL)
        room("cold", 10..19, 0..2, 5.0, RoomStyle.DATA_HALL)
        floor(2, 0..19)
    }

    private fun mission(
        vararg sensors: Sensor,
        bus: PowerBus? = null,
        airShifts: List<AirShift> = emptyList(),
        devices: List<Device> = listOf(Device("switch", corridor.cell(2, 2), 1, sets = 0)),
    ) = Mission(
        number = 0, variant = 0, building = corridor, start = corridor.cell(2, 2), exit = corridor.cell(19, 2),
        suitAtStart = 20.0, timeLimit = 60, battery = 9000, sensors = sensors.toList(), devices = devices,
        objective = 0, par = Par(0, 0, 0, 0), bus = bus, airShifts = airShifts, analogCount = if (bus == null) 0 else 1,
    )

    private fun go(pace: Act, x: Int) = Step.Go(pace, corridor.cell(x, 2))

    private fun compile(mission: Mission, steps: List<Step>) = checkNotNull(CompiledPlan.of(mission, steps))

    private fun play(mission: Mission, vararg steps: Step) = RunLog.record(mission, compile(mission, steps.toList()).strides)

    @Test
    fun `each pace takes its time and its energy`() {
        val mission = mission()
        fun cost(pace: Act) = compile(mission, listOf(go(pace, 8))).let { it.seconds to it.timeline.last().joules }
        assertEquals(12 to 720, cost(Act.CREEP))
        assertEquals(6 to 1800, cost(Act.WALK))
        assertEquals(3 to 3600, cost(Act.RUN))
    }

    @Test
    fun `the microphone judges the nearest cell touched`() {
        val microphone = Microphone("M", corridor.cell(6, 2), Ambient(30.0))
        val log = play(mission(microphone), go(Act.WALK, 3))
        assertEquals(44.0 - 9.54, log.values[0][0], 0.01)
        assertEquals(33.0, log.limits[0][0], 1e-9)
        assertEquals(1, log.alarmTick)
    }

    @Test
    fun `scheduled noise raises the limit`() {
        val ambient = Ambient(30.0, listOf(NoiseEvent("bell", 2, 4, 50.0)))
        val log = play(mission(Microphone("M", corridor.cell(19, 2), ambient)), Step.Hold(Act.WAIT, 6))
        assertEquals(listOf(33.0, 33.0, 53.04, 53.04, 33.0, 33.0), log.limits.map { Math.round(it[0] * 100) / 100.0 })
    }

    @Test
    fun `periodic noise repeats`() {
        val event = NoiseEvent("pump", 3, 5, 50.0, period = 10)
        assertEquals(listOf(4, 5, 14, 15, 24), (1..24).filter { event.covers(it) })
    }

    @Test
    fun `a camera compares the suit with the room behind it`() {
        val camera = ThermalCamera("C", corridor.cell(19, 0), 10, 0, 20, 3, contrast = 3.0)
        val log = play(mission(camera), go(Act.CREEP, 14))
        assertEquals(10, log.states[log.alarmTick - 1].cell.let { corridor.xOf(it) + 1 })
        assertEquals(0.0, log.values[0][0])
        assertTrue(log.values[log.alarmTick - 1][0] > 10)
    }

    @Test
    fun `the block fades from the view of the camera`() {
        val block = CoolingBlock(flag = 0, cell = corridor.cell(12, 2), temperature = 60.0, timeConstant = 15.0)
        val camera = ThermalCamera("C", corridor.cell(19, 0), 10, 0, 20, 3, contrast = 3.0, block = block)
        val mission = mission(camera).with(circuit = Circuit(
            listOf(SensorInput(0), Voter(2, 0)),
        ))
        val log = play(mission, Step.Use(0), Step.Hold(Act.WAIT, 50))
        assertEquals(43.6, log.tripped.count { it[0] }.toDouble(), 1.0)
    }

    @Test
    fun `sensors on the bus work until their capacitors are empty`() {
        val microphone = Microphone("M", corridor.cell(2, 1), Ambient(20.0), onBus = true)
        val bus = PowerBus(cell = 0, slot = 0, volts = 24.0, minimum = 12.0, timeConstant = 12.0, cutFlag = 0, generatorDelay = 20)
        val mission = mission(microphone, bus = bus)
        val deaf = compile(mission, listOf(Step.Hold(Act.WAIT, 1))).strides
        assertEquals(1, deaf.size)
        val engine = Engine(mission)
        val state = engine.newState()
        engine.step(state, Stride(Act.WAIT, state.cell, state.cell, device = 0))
        val walk = Stride(Act.WALK, state.cell, state.cell)
        val alarms = (1..25).map { engine.step(state, walk) }
        assertEquals((1..25).map { it <= 8 || it >= 20 }, alarms)
    }

    @Test
    fun `the air of a room drifts after the switch`() {
        val mission = mission(airShifts = listOf(AirShift(room = 0, flag = 0, target = 10.0, timeConstant = 20.0)))
        val log = play(mission, Step.Use(0), Step.Hold(Act.WAIT, 100))
        assertEquals(10.0, log.states.last().suit, 0.5)
    }

    @Test
    fun `plans that cannot be executed say why`() {
        val mission = mission()
        fun issue(vararg steps: Step) = compile(mission, steps.toList()).issue
        assertEquals(PlanIssue.NOT_AT_EXIT, issue(go(Act.WALK, 8)))
        assertEquals(PlanIssue.DEVICE_NOT_HERE, issue(go(Act.WALK, 8), Step.Use(0)))
        assertEquals(PlanIssue.UNREACHABLE, issue(Step.Go(Act.WALK, corridor.cell(8, 0))))
        assertEquals(PlanIssue.TOO_LONG, issue(Step.Hold(Act.WAIT, 60), go(Act.WALK, 19)))
        assertEquals(PlanIssue.BATTERY, issue(go(Act.RUN, 19)))
        assertEquals(PlanIssue.NONE, issue(go(Act.WALK, 19)))
    }

    @Test
    fun `steps survive a round trip through text`() {
        val steps = listOf(go(Act.CREEP, 5), Step.Hold(Act.TRANSMIT, 7, 250), Step.Use(2))
        assertEquals(steps, steps.map { Step.decode(it.encode()) })
    }

    @Test
    fun `the log finds the closest approach`() {
        val microphone = Microphone("M", corridor.cell(10, 0), Ambient(30.0))
        val log = play(mission(microphone), Step.Hold(Act.WAIT, 1), go(Act.CREEP, 19))
        val closest = log.closest(0)!!
        assertEquals(33.0 - (32.0 - 6.02), closest.margin, 0.01)
        assertTrue(log.succeeded)
        assertNull(play(mission(microphone), Step.Hold(Act.WAIT, 3)).closest(0))
        assertFalse(play(mission(microphone), Step.Hold(Act.WAIT, 3)).succeeded)
    }
}
