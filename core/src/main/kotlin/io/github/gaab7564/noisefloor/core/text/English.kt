// SPDX-License-Identifier: MIT
//
// NOISE FLOOR - English texts.
//
// One "key = value" for each line. In a value, \n starts a new line and {0}, {1}... stand for numbers or
// names filled in by the game. Lines that start with # are comments.
//
// To translate the game, copy this file, translate the values, leave the keys and the placeholders as
// they are, and add the new table to Language in Texts.kt. The tests check that every table has the same
// keys and placeholders, that the fonts have every character and that every text fits in its place.
//
// Conventions
//   - Units and symbols are the same in every language.
//   - ~ is a space where the line must not break.
//   - Button labels are short: eight characters fit everywhere.
//
// Reading further spoils the story.

package io.github.gaab7564.noisefloor.core.text

internal const val ENGLISH_TABLE = """
# Title and menus
title.new = NEW GAME
title.continue = CONTINUE
title.settings = SETTINGS
title.tagline = stay below it
title.overwrite = This erases the current game.
title.overwrite.yes = START OVER
common.back = BACK
common.cancel = CANCEL
common.close = CLOSE
common.done = DONE
common.ok = OK
common.next = NEXT

settings.title = SETTINGS
settings.language = Language
settings.music = Music
settings.effects = Effects
settings.textSpeed = Text speed
settings.calm = Reduce visual effects
settings.on = ON
settings.off = OFF

menu.title = PAUSE
menu.hint = HINT
menu.logic = ALARM LOGIC
menu.clear = CLEAR PLAN
menu.settings = SETTINGS
menu.quit = TITLE

hint.title = HINTS
hint.none = Three hints: a question, the law to use, and how to set up the calculation. Never the numbers.
hint.next = SHOW HINT {0} OF {1}

# Units and places
unit.position = x {0} m, y {1} m
date.1 = 8 DECEMBER 2091
place.lake = LAKE NATTVIK\n68° N
place.workshop = TOVE'S WORKSHOP\nOLD TOWN

# Story controls
story.skip = SKIP
story.log = LOG
story.log.title = WHAT WAS SAID
story.callsign = YOUR CALLSIGN
story.callsign.default = CONTROL
keyboard.space = SPACE
speaker.ylva = YLVA
speaker.tove = TOVE

# Mission 1
briefing.time = TIME LIMIT
briefing.battery = BATTERY
briefing.plan = PLAN
mission.1.title = THE LAST HONEST OHM
mission.1.where = Halvard calibration lab, 22:40
mission.1.goal = Take the resistor from the cabinet on the upper floor and leave by the yard on the right.
mission.1.time = The yard lights stay off for {0} s.
mission.1.battery = The suit carries {0} kJ.
mission.1.hint.1 = From how far away can each microphone hear each pace?
mission.1.hint.2 = Sound fades with distance and with every wall it crosses. The Sound page of the manual has the law. A microphone trips at N~+~M.
mission.1.hint.3 = For each microphone set L₁ − 20·log r − A equal to N~+~M and solve for r. That is one radius for each pace: draw it with the compass. Then creep only where you must, walk where you can, and run where nobody hears, because running buys back time.

# Planning screen
tool.inspect = INSPECT
tool.suit = SUIT
tool.ruler = RULER
tool.compass = COMPASS
tool.calculator = CALC
tool.note = NOTE
tool.manual = MANUAL
tool.menu = MENU
act.creep = CREEP
act.walk = WALK
act.run = RUN
act.wait = WAIT
act.use = USE
act.drill = DRILL
act.heat = HEAT
act.transmit = SEND
plan.undo = UNDO
plan.redo = REDO
plan.delete = DELETE
plan.insert = + AFTER
plan.commit = COMMIT
read.silent = silent
status.step.go = {0} to {1}, {2}: {3} s
status.step.hold = {0} for {1} s
status.step.use = {0}: {1}, {2} s
status.nothing = There is nothing to use here.
status.nowhere = No way to get there from here.
status.issue.objective = The plan does not take what we came for.
status.issue.exit = The plan does not end at the exit.
status.issue.time = Too long: {0} s of {1}.
status.issue.battery = Not enough battery: {0} kJ of {1}.
status.issue.device = Nothing to use at this point of the plan.
status.issue.locked = This cannot be used yet.
status.issue.route = One step cannot be reached.
status.ready = The plan is complete. Hold COMMIT.
status.tooLong = A plan cannot be longer than {0} s.
status.inspect = Tap a sensor, a wall, a room or an object.
status.ruler.first = Tap the first point.
status.ruler.second = Tap the second point.
status.compass = Tap the centre, then set the radius.
status.note = Tap the map or the time line to write a note.
status.marker = Note at second {0}
coach.inspect = Start with INSPECT, then tap a microphone.
coach.manual = MANUAL explains the law. SUIT tells how loud each pace is.
coach.move = Choose a pace, then tap where Ylva should go.
coach.use = Bring her to the cabinet and press USE.
coach.exit = Now the exit, in the yard on the right.
ruler.result = {0} m, Δx {1}, Δy {2}
ruler.clear = nothing in between
ruler.through = through {0}
compass.radius = r = {0} m
compass.paste = r = LAST
note.title = NOTE
exit.label = EXIT
start.label = START

# Data sheets
sheet.microphone = MICROPHONE {0}
sheet.position = Position
sheet.noise = Ambient noise N
sheet.margin = Margin M
sheet.trips = Trips when
sheet.trips.sound = L ≥ N~+~M
sheet.microphone.text = Compares every sound with the noise around it. Below N~+~M it hears only the building.
sheet.device.cabinet = CABINET
sheet.device.cabinet.text = Second drawer. Take the small wooden box and leave the coffee cup.
sheet.use = To use it
sheet.use.value = {0} s, {1} dB at 1 m
sheet.room.yard = YARD
sheet.room.escape = YARD, EXIT SIDE
sheet.room.roof = ROOF
sheet.room.hall = GROUND FLOOR HALL
sheet.room.corridor = CORRIDOR
sheet.room.lab = CALIBRATION LAB
sheet.air = Air temperature
sheet.exit = EXIT
sheet.exit.text = The plan must end here.
sheet.start = START
sheet.start.text = Ylva waits here for the first second of the plan.
sheet.barrier = Takes away
sheet.barrier.concrete = CONCRETE
sheet.barrier.partition = PARTITION
sheet.barrier.glass = GLASS
sheet.barrier.text = Sound loses this much each time it goes through. Doors close by themselves and count like the wall.
sheet.ladder = LADDER
sheet.ladder.text = Climbed at CREEP or WALK pace. Nobody runs on a ladder.
suit.title = SUIT TABLE
suit.act = Action
suit.sound = dB at 1 m
suit.power = W
suit.speed = Speed
suit.speed.creep = 2 s per m
suit.speed.walk = 1 m/s
suit.speed.run = 2 m/s
suit.caption = Measured with the suit worn, during calibration.
material.concrete = concrete
material.partition = partition
material.glass = glass

# Alarm logic
logic.title = ALARM LOGIC
logic.or = Any sensor that trips rings the alarm.
logic.alarm = ALARM

# Calculator
calc.formulas = LAWS
calc.keys = KEYS
calc.error = ?
formula.level = Level at a distance
formula.distance = Distance for a level
formula.sum = Sum of two noises
formula.straight = Straight distance
formula.energy = Energy

# Execution
run.below = below threshold by
run.above = above threshold by
run.alarm = ALARM
run.quiet = QUIET
run.done = OUT

# Report
report.success = NOBODY WAS HERE
report.failure = THE PLAN IS BURNED
report.time = Time
report.energy = Energy
report.yours = You
report.fastest = Fastest
report.leanest = Leanest
report.closest.value = {0}: {1} dB below threshold at second {2}
report.closest.none = {0}: heard nothing
report.attempts = Plans burned: {0}
report.sensor = Sensor
report.second = Second
report.measured = Measured
report.limit = Threshold
report.ylva = Ylva is out and safe. Halvard has changed the numbers: same building, new data.
report.replay = REPLAY
report.continue = CONTINUE
report.retry = NEW PLAN
brandt.header = INCIDENT ANALYSIS
brandt.1.facts = Missing: 1 standard resistor.\nAlarms: 0.\nClosest reading: {0}, {1} dB below threshold, second {2}.
brandt.1.close = So close to the threshold that the instrument itself hesitated. The hall door does not shut well. Cause: a draught.
brandt.1.medium = The microphones heard something and decided it was nothing. For tonight I agree. Cause: a draught.
brandt.1.far = Nothing worth calling a sound. A paperweight has gone missing. Cause: a draught, or somebody tidied up.
brandt.sign = K. Brandt

# Manual
manual.title = MANUAL
manual.symbols = SYMBOLS
manual.rule = RULE OF THUMB
manual.example = EXAMPLE
manual.ignores = WHAT THE MODEL IGNORES
page.plan.title = Plans and seconds
page.plan.symbols = x, y: position in metres; one cell is 1 m\nr: distance between the centres of two cells, never less than 1 m\nP: power, in watts\nE: energy taken from the battery, in joules
page.plan.rule = Time runs in steps of one second. During a second every sensor judges the worst cell Ylva touches, including the one she leaves and the one she reaches.
page.plan.example = From the middle of a corridor to a sensor 5 m further on and 2 m higher: r = √(25 + 4) = 5.4 m. Walking for 6 s takes 300 · 6 = 1800 J.
page.plan.ignores = Starting and stopping take no time. Doors are silent. Everything happens at the centre of a cell.
page.sound.title = Sound and distance
page.sound.symbols = L: level at the microphone, in dB\nL₁: level at 1 m from the source, in dB\nr: distance, in metres\nA: loss of each wall crossed, in dB\nN: ambient noise at the microphone, in dB\nM: margin of the microphone, in dB
page.sound.rule = Twice the distance: 6 dB less. Ten times the distance: 20 dB less. The microphone trips when L reaches N~+~M.
page.sound.example = A drill makes 80 dB at 1 m. At 20 m, behind a 10 dB partition: 80 − 26 − 10 = 44 dB. Against 38 dB of ambient noise and a margin of 3 dB it is heard, because 44 is more than 41.
page.sound.ignores = Echoes, corridors that carry sound, pitch, and the direction the runner faces.

# Preview
preview.title = END OF THE PREVIEW
preview.text = The other jobs are still being planned. Thank you for keeping it quiet.

# Chapter 1
open.1 = That was the Sun. Half an hour of it. The next one is on the third of January.
open.2 = Twenty-five days without. I am making a list of things to look at when it comes back.
open.3 = Good. Lists keep. Come inside, there is somebody I want you to meet.
open.4 = Planner? Good, the line works. I am Tove. I used to calibrate every instrument in this city.
open.5 = This is Ylva. She goes in. You stay out and do the thinking.
open.6 = Hello. What do I call you?
open.7 = {0}. Short and clear. Thank you.
open.8 = Nattvik has no guards. Guards get tired. It has microphones, cameras and meters.
open.9 = Whatever she does leaves a trace, and a trace fades. If it reaches the sensor below the threshold, it never happened.
open.10 = You write the plan, second by second. After COMMIT the line goes quiet and I do exactly what it says.
open.11 = Exactly. So write what you mean. An instrument answers the question you asked, not the one you meant.
job.1.1 = First job. When I left Halvard Orbital they kept something of mine. A standard resistor.
job.1.2 = One ohm, good to a tenth of a millionth. The last honest ohm in Nattvik. They use it as a paperweight.
job.1.3 = So we are stealing a paperweight.
job.1.4 = We are stealing back a definition.
after.1.1 = One ohm. I expected it to be heavier.
after.1.2 = It weighs what it has to. On the bench, please. Not next to the coffee.
after.1.3 = Halvard owns the launch pad, the data halls and nearly every instrument in town.
after.1.4 = And who owns the instruments owns the truth. Now we own one ohm of it.
"""
