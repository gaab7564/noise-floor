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
title.report = REPORT
title.tagline = stay below it
title.overwrite = This erases the current game.
title.overwrite.yes = START OVER
common.back = BACK
common.cancel = CANCEL
common.close = CLOSE
common.done = DONE
common.ok = OK
common.next = NEXT
common.mission = MISSION {0}

settings.title = SETTINGS
settings.language = Language
settings.music = Music
settings.effects = Effects
settings.textSpeed = Text speed
settings.calm = Reduce visual effects
settings.on = ON
settings.off = OFF

# Going back to a mission
progress.title = STORY PROGRESS
progress.choose = Choose where to start again.
progress.ask = Start mission {0} again? The plan you are working on will be lost. The missions of this list stay open.
progress.story = WITH THE STORY BEFORE IT
progress.mission = ONLY THE MISSION
progress.delete = DELETE EVERYTHING
progress.delete.ask = Delete the whole story? Missions, plans, notes and answers will be lost for good. The settings stay.
progress.delete.yes = DELETE

# The page that prepares a report for the developers
issue.title = REPORT
issue.bug = BUG
issue.improvement = IMPROVEMENT
issue.topic = TOPIC
issue.topic.ask = What is it about?
issue.topic.game = THE GAME
issue.topic.story = STORY
issue.topic.planning = PLANNING
issue.topic.calculator = CALCULATOR
issue.topic.manual = MANUAL
issue.topic.sound = SOUND
issue.topic.settings = SETTINGS
issue.topic.language = LANGUAGE
issue.topic.reports = REPORTS
issue.write = WRITE
issue.copy = COPY TEXT
issue.restore = RESTORE
issue.send = SEND
issue.translate = TRANSLATE
issue.original = ORIGINAL
issue.ask.bug = What went wrong?
issue.ask.improvement = What would you improve?
issue.empty.bug = Tap here and write what you did, what happened and what you expected.
issue.empty.improvement = Tap here and write what you would change and why.
issue.warning = SEND opens the internet browser on GitHub, where you need an account and can add pictures. The report will be public: do not write personal data.
issue.advice = Reports should be in English: TRANSLATE does it here, without internet.
issue.translating = Translating into English on this phone: {0} %
issue.translated = Translated on this phone, without internet. Read it again before you send it, because it can be wrong. ORIGINAL brings your words back.
issue.untranslated = The translation did not work. You can send the text as it is.
issue.sent = Finish the report in the browser: there you can also add pictures. Here the page is empty again: RESTORE brings the last text back.
issue.cut = Your text was too long: only the part shown here will be sent.
issue.copied = Text copied. Paste it on this page: {0}
issue.noBrowser = No browser found. Tap COPY TEXT and paste it on this page: {0}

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
date.2 = 13 DECEMBER 2091
date.3 = 16 DECEMBER 2091
date.4 = 18 DECEMBER 2091
date.5 = 20 DECEMBER 2091
date.6 = 21 DECEMBER 2091
date.7 = 24 DECEMBER 2091
date.8 = 31 DECEMBER 2091
date.9 = 2 JANUARY 2092
date.10 = 3 JANUARY 2092
place.lake = LAKE NATTVIK\n68° N
place.workshop = TOVE'S WORKSHOP\nOLD TOWN
place.street = CHURCH STREET\nOLD TOWN
place.fence = PAD FENCE\nEAST SHORE
place.ship = HALVARD\nASSEMBLY HALL
place.desk = HALVARD\nANALYST'S DESK

# Story controls
story.skip = SKIP
story.log = LOG
story.log.title = WHAT WAS SAID
story.callsign = YOUR CALLSIGN
story.callsign.default = CONTROL
keyboard.space = SPACE
speaker.ylva = YLVA
speaker.tove = TOVE
speaker.brandt = BRANDT

# Mission 1
briefing.time = TIME LIMIT
briefing.battery = BATTERY
briefing.battery.value = The suit carries {0} kJ.
briefing.plan = PLAN
mission.1.title = THE LAST HONEST OHM
mission.1.where = Halvard calibration lab, 22:40
mission.1.goal = Take the resistor from the cabinet on the upper floor and leave by the yard on the right.
mission.1.time = The yard lights stay off for {0} s.
mission.1.hint.1 = From how far away can each microphone hear each pace?
mission.1.hint.2 = Sound fades with distance and with every wall it crosses. The Sound page of the manual has the law. A microphone trips at N~+~M.
mission.1.hint.3 = For each microphone set L₁ − 20·log r − A equal to N~+~M and solve for r. That is one radius for each pace: draw it with the compass. Then creep only where you must, walk where you can, and run where nobody hears, because running buys back time.

# Mission 2
mission.2.title = CANDLES
mission.2.where = Halvard data hall, 19:05, Saint Lucia
mission.2.goal = Take the drive from the cold aisle and leave by the yard on the right.
mission.2.time = The loading door locks in {0} s.
mission.2.hint.1 = What is louder than Ylva tonight, and between which seconds?
mission.2.hint.2 = A microphone trips at N~+~M, and N is the sum of all the noises around it: see Adding noises in the manual. The camera compares the suit with the air of the aisle: see Heat.
mission.2.hint.3 = Add the choir to the ambient noise of M1 and find the distance at which running stays below N~+~M: that is what the song allows, and only while it lasts. Then compute t = τ·ln((T₀−Ta)/(T−Ta)), with T equal to the air of the aisle plus the contrast of the camera: that is how long the suit must cool before the aisle.

# Mission 3
mission.3.title = THE WARM SIDE
mission.3.where = Heat exchange of data hall 4, 23:10
mission.3.goal = Take the disk from the hot aisle and leave by the yard on the right.
mission.3.time = The yard door stays unlocked for {0} s.
mission.3.hint.1 = What does the camera see when a cold suit walks into a hot room?
mission.3.hint.2 = Heat. The camera trips on a difference, and the sign does not matter. Whatever Ylva does warms her suit: the suit table says by how many watts.
mission.3.hint.3 = One second of P watts warms the suit by P/C kelvin, while the air pulls it back. Work out how warm the suit must be when it enters the aisle, then how many seconds of running give that. Do the running where the microphones allow it.

# Mission 4
mission.4.title = SIXTEEN AMPERES
mission.4.where = Halvard canteen and archive, 18:30
mission.4.goal = Take the folder from the archive upstairs and leave by the yard on the right.
mission.4.time = The cleaning machine starts its round in {0} s.
mission.4.hint.1 = What feeds the sensors upstairs, and what happens to them if that supply goes away?
mission.4.hint.2 = Power, then Discharge. Above its rated current the breaker opens. From then on the sensors live on their capacitors, until the generator starts.
mission.4.hint.3 = Add the watts and divide by the voltage: which appliances take the breaker above 16 A? With the probe read the voltage once: RC = t/ln(V₀/V). The sensors stop RC·ln(V₀/Vmin) seconds after the cut and wake up when the generator starts. Plan the archive between those two moments.

# Mission 5
mission.5.title = TEN SECONDS
mission.5.where = Halvard workshop, 04:20
mission.5.goal = Take the module from the vault and leave by the yard on the right.
mission.5.time = The morning shift arrives in {0} s.
mission.5.hint.1 = The generator is quick. Can the sensors be made to fail sooner?
mission.5.hint.2 = Parallel loads. Two equal resistors in parallel are one of half the value, and RC follows. Then look at what else that load does to the room.
mission.5.hint.3 = Compute the hold-up with RC and with RC/2, and compare both with the start of the generator. The load that helps also makes noise, which covers steps, and cools the workshop, which changes what the camera there compares the suit with.

# Mission 6
mission.6.title = TWO OUT OF THREE
mission.6.where = Halvard calibration store, 12:00, winter solstice
mission.6.goal = Take the ledger from the store and leave by the yard on the right.
mission.6.time = The snowplough passes in {0} s and covers every footprint.
mission.6.hint.1 = Does a sensor that trips always ring the alarm here?
mission.6.hint.2 = Logic. Read the diagram from the siren backwards. The probe tells what the unmarked gate is; the filter forgives trips that end soon.
mission.6.hint.3 = The filter rings after t = −τ·ln(1−s) seconds of continuous vote, sooner if it had no time to empty. Decide which sensor may stay tripped and what the others are then allowed to do. Walk in bursts shorter than t and let the filter empty in between.

# Mission 7
mission.7.title = CHRISTMAS POST
mission.7.where = Halvard control centre, 21:15, Christmas Eve
mission.7.goal = Send the request to the receiver RX, take the manifest from the printer and leave by the yard on the right.
mission.7.time = The control room stays empty for {0} s.
mission.7.hint.1 = From where does RX hear Ylva while W1 does not?
mission.7.hint.2 = Radio. The flux falls with the square of the distance, and walls divide it. The page about links says how long the transmission takes.
mission.7.hint.3 = For each power find the radius at which S is enough for RX and the one at which W1 trips; walls divide S before you compare. Then t = D/C, with C = B·log₂(1+S/N). During the storm W1 is less sensitive but N is higher: work out both cases.

# Mission 8
mission.8.title = FIREWORKS
mission.8.where = Halvard main office, 23:55, New Year's Eve
mission.8.goal = Drill for 8 s without a break, anywhere along the gallery, to cut the line of the safe. Then open the safe at the end of the corridor and leave by the yard on the left.
mission.8.time = The fireworks last {0} s.
mission.8.hint.1 = Where is a very loud noise the same for two microphones?
mission.8.hint.2 = Common mode. The pair only reacts to the difference between its two levels. What a wall takes away can be made up by distance: 6 dB is a factor of two.
mission.8.hint.3 = Write L₁ − 20·log r − A for each microphone and set the two equal: with the pane in front of one of them, the other must be further by the same decibels. Check that the difference stays below 1 dB. In the corridor, compare the contrast of the camera with P·τ/C for each action.

# Mission 9
mission.9.title = THE SHIP
mission.9.where = Halvard assembly hall, 02:40
mission.9.goal = Reach the hatch of the ship at the end of the hangar, look inside and leave by the yard on the right.
mission.9.time = The hangar is empty for {0} s.
mission.9.hint.1 = What could make a noise in the hangar at the right moment, with nobody touching it?
mission.9.hint.2 = Read the alarm logic: the crane moves when T1, after tripping, goes quiet again. Something hot in front of T1 cools down, and Heat says when.
mission.9.hint.3 = The block leaves the view of T1 when T₀−Ta has fallen to the contrast of the camera: t = τ·ln((T₀−Ta)/ΔT). From that second the crane covers M2 for a while. Count backwards from there: when must Ylva be next to the hatch, and at what temperature?

# Mission 10
mission.10.title = FIRST LIGHT
mission.10.where = Launch pad, 3 January, 07:30
mission.10.goal = Type the launch minute into the console, counted from 07:30, then reach the arm of the tower on the right.
mission.10.time = The pad crew returns in {0} s.
mission.10.hint.1 = Two satellites pass over the pad. When is one of them up and the other one down?
mission.10.hint.2 = Orbits: the altitude gives the period and how long a pass lasts. For everything else you already have the laws. Take the building one zone at a time.
mission.10.hint.3 = List the overhead passes of both satellites: first pass plus n periods. The relay must be up from two minutes before the launch to ten minutes after, the observer down for the same time. Only one stretch of the morning works. Then write the plan backwards from the switch: hold-up, generator, camera.

# Planning screen
tool.inspect = INSPECT
tool.suit = SUIT
tool.ruler = RULER
tool.compass = COMPASS
tool.calculator = CALC
tool.note = NOTE
tool.manual = MANUAL
tool.menu = MENU
tool.logic = LOGIC
tool.probe = PROBE
act.creep = CREEP
act.walk = WALK
act.run = RUN
act.wait = WAIT
act.use = USE
act.drill = DRILL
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
status.locked.printer = The printer has nothing to print before the link is complete.
status.locked.safe = The safe is still wired. The hole comes first.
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

# Transmitter, probe and keypad
transmit.title = TRANSMITTER
transmit.power = Power, in mW
transmit.seconds = Length
probe.title = PROBE
probe.discharge = Cut the supply for a test and read the voltage of the capacitors after some seconds. Halvard blames the weather, but not more than twice. Measurements left: {0}.
probe.discharge.result = After {0} s: {1} V
probe.pulse = Send a pulse to the inputs of the unmarked gate and read its output. More than two would be noticed. Measurements left: {0}.
probe.pulse.result = Pulse on {0}: output {1}
probe.measure = MEASURE
number.console = Launch minute, counted from 07:30
number.console.unit = min

# Data sheets
sheet.microphone = MICROPHONE {0}
sheet.position = Position
sheet.noise = Ambient noise N
sheet.margin = Margin M
sheet.trips = Trips when
sheet.trips.sound = L ≥ N~+~M
sheet.microphone.text = Compares every sound with the noise around it. Below N~+~M it hears only the building.
sheet.event.choir = Choir, seconds {0}–{1}
sheet.event.storm = Storm, seconds {0}–{1}
sheet.event.pump = Pump, s {0}–{1}, every {2}
sheet.machine.fan = With the fan on
sheet.machine.crane = Crane, for {0} s
sheet.supply = Supply
sheet.supply.bus = capacitor bus
sheet.pair = MICROPHONE PAIR {0}
sheet.pair.first = Microphone A
sheet.pair.second = Microphone B
sheet.pair.trips = L~≥~N~+~M in A or B
sheet.pair.and = and
sheet.pair.difference = |LA~−~LB| ≥ {0} dB
sheet.pair.text = Two microphones wired against each other. What reaches both at the same level cancels out, fireworks included.
sheet.camera = THERMAL CAMERA {0}
sheet.camera.view = Sees
sheet.camera.columns = x {0} to {1} m
sheet.camera.contrast = Contrast ΔT
sheet.trips.heat = |T~−~T air| ≥ ΔT
sheet.camera.text = Compares the suit with the air behind it. Too cold is as visible as too warm.
sheet.monitor = RADIO MONITOR {0}
sheet.monitor.text = Listens to every band and has no sense of humour.
sheet.receiver = RECEIVER {0}
sheet.receiver.minimum = Hears if
sheet.receiver.data = Data to send D
sheet.receiver.bandwidth = Bandwidth B
sheet.receiver.noise = Radio noise N
sheet.receiver.text = Belongs to the printer upstairs. The readout D above the map counts what has arrived.
sheet.relay = RELAY SATELLITE {0}
sheet.relay.text = Carries the voice of the ship during the climb. Without it the launch is called off.
sheet.observer = OBSERVATION SATELLITE {0}
sheet.observer.text = Belongs to Halvard and photographs whatever it flies over.
sheet.orbit.altitude = Altitude h
sheet.orbit.overhead = First overhead pass
sheet.orbit.window = From launch
sheet.orbit.minutes = −{0} to +{1} min
sheet.orbit.needed = It must be
sheet.orbit.above = above the horizon
sheet.orbit.below = below the horizon
sheet.breaker = BREAKER
sheet.breaker.voltage = Line voltage V
sheet.breaker.current = Opens above
sheet.breaker.base = Always on
sheet.breaker.text = Feeds the canteen and, through the capacitors, the sensors upstairs.
sheet.bus = SENSOR SUPPLY
sheet.bus.voltage = Voltage V₀
sheet.bus.minimum = Sensors stop below
sheet.bus.constant = Discharge RC
sheet.bus.generator = Generator, after cut
sheet.bus.text = When the mains fail the capacitors take over, until the generator starts.
sheet.bus.unknown = When the mains fail the capacitors take over, until the generator starts. Nobody wrote down RC: measure it with the PROBE.
sheet.load = Power
sheet.drain = Load on the bus
sheet.drain.value = R as the sensors
sheet.air.target = With the fan on
sheet.air.constant = reached with τ
sheet.block.temperature = Temperature T₀
sheet.block.constant = Cools with τ
sheet.device.drive = DRIVE
sheet.device.drive.text = Eleven years of measurements of how fast the old town sinks. Label: DO NOT REMOVE.
sheet.device.disk = DISK
sheet.device.disk.text = Correction factors of every heat meter in the city, with the date on which each became wrong.
sheet.device.oven = OVEN
sheet.device.oven.text = Somebody has written NOT FOR SOCKS on the door.
sheet.device.heater = HEATER
sheet.device.heater.text = Warms the cook. The cook has gone home.
sheet.device.kettle = KETTLE
sheet.device.kettle.text = Full. Halvard thinks of everything except the breaker.
sheet.device.folder = FOLDER
sheet.device.folder.text = DAYBREAK, MASS BUDGET, REVISION 9.
sheet.device.fan = FAN SWITCH
sheet.device.fan.text = Ventilation of the workshop. It hangs on the same bus as the sensors, because it was the nearest socket.
sheet.device.switch = MAINS SWITCH
sheet.device.switch.text = Cuts the mains of the sensor supply. The generator notices.
sheet.device.module = MODULE
sheet.device.module.text = Gyroscope, flight spare. There are two in the world. One is already on the ship.
sheet.device.ledger = LEDGER
sheet.device.ledger.text = Every instrument that Halvard has calibrated, by serial number. Paper, because paper has no password.
sheet.device.printer = PRINTER
sheet.device.printer.text = Prints what RX asks for. Out of cyan since October.
sheet.device.safe = SAFE
sheet.device.safe.text = Its alarm line runs under the gallery floor. Drill through it first.
sheet.device.block = STEEL BLOCK
sheet.device.block.text = Straight from the annealing oven. Ylva takes it out and puts it on the bench, in front of T1.
sheet.device.hatch = HATCH
sheet.device.hatch.text = The inspection hatch of the ship. It opens from the outside only.
sheet.device.console = LAUNCH CONSOLE
sheet.device.console.text = Asks for one number: the minute of launch, counted from 07:30. The pad closes at minute 255.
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
sheet.room.vestry = SIDE ROOM
sheet.room.foyer = FOYER
sheet.room.lock = AIR LOCK
sheet.room.aisle = SERVER AISLE
sheet.room.tunnel = SERVICE TUNNEL
sheet.room.landing = LANDING
sheet.room.canteen = CANTEEN
sheet.room.archive = ARCHIVE
sheet.room.workshop = WORKSHOP
sheet.room.vault = VAULT
sheet.room.office = OFFICE
sheet.room.store = CALIBRATION STORE
sheet.room.lobby = LOBBY
sheet.room.control = CONTROL ROOM
sheet.room.gallery = GALLERY
sheet.room.shop = HEAT TREATMENT SHOP
sheet.room.hangar = HANGAR
sheet.room.arm = LAUNCH TOWER
sheet.air = Air temperature
sheet.exit = EXIT
sheet.exit.text = The plan must end here.
sheet.start = START
sheet.start.text = Ylva waits here for the first second of the plan.
sheet.barrier = Takes away
sheet.barrier.radio = Divides radio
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
suit.shell = Outer shell: C = {0} J/K, τ = {1} s
suit.caption = Measured with the suit worn, during calibration.
material.concrete = concrete
material.partition = partition
material.glass = glass

# Alarm logic
logic.title = ALARM LOGIC
logic.or = Any sensor that trips rings the alarm.
logic.alarm = ALARM
logic.machine = CRANE
logic.6 = Two votes out of three ring the alarm: the unmarked gate, M3 and T1. The filter, with τ = 5 s, waits until it is 60 % full, so short trips are forgiven.
logic.9 = T1 never rings the alarm. A latch remembers that T1 has tripped once; when T1 goes quiet again, the crane starts moving.

# Calculator
calc.formulas = LAWS
calc.keys = KEYS
calc.error = ?
calc.more = MORE LAWS
formula.level = Level at a distance
formula.distance = Distance for a level
formula.sum = Sum of two noises
formula.straight = Straight distance
formula.energy = Energy
formula.temperature = Temperature after a time
formula.cooling = Time to a temperature
formula.settling = Rise with constant power
formula.exposure = Daily noise exposure
formula.current = Current of a load
formula.voltage = Voltage after a time
formula.holdup = Time to a voltage
formula.constant = RC from a reading
formula.parallel = Two resistors in parallel
formula.filter = Time to fill a filter
formula.density = Flux at a distance
formula.range = Distance for a flux
formula.link = Length of a link
formula.period = Period of an orbit
formula.pass = Half length of a pass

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
report.closest.value = {0}: {1} below threshold at second {2}
report.closest.tripped = {0}: tripped for {1} s
report.closest.none = {0}: noticed nothing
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
brandt.closest = Closest reading: {0}, {1} below threshold, second {2}.
brandt.1.facts = Missing: 1 standard resistor.\nAlarms: 0.
brandt.1.close = So close to the threshold that the instrument itself hesitated. The hall door does not shut well. Cause: a draught.
brandt.1.medium = The microphones heard something and decided it was nothing. For tonight I agree. Cause: a draught.
brandt.1.far = Nothing worth calling a sound. A paperweight has gone missing. Cause: a draught, or somebody tidied up.
brandt.2.facts = Missing: 1 drive, ground survey.\nAlarms: 0.
brandt.2.close = The choir hides everything except the arithmetic. Whoever was here knew how long the song is, and used all of it.
brandt.2.medium = Somebody walked while the choir sang and stood still when it stopped. Good ear, or a good watch.
brandt.2.far = Forty people with candles passed under the window, and one more, perhaps, inside. The instruments counted only the forty.
brandt.3.facts = Missing: 1 disk, heat meters.\nAlarms: 0.
brandt.3.close = The camera in the hot aisle saw nothing by less than I would accept from an apprentice. Nothing is also a measurement.
brandt.3.medium = A warm thing in a warm room. The camera did its duty, and I keep looking at the frame in which nobody is standing.
brandt.3.far = No trace. I would like to blame the draught again, but in that aisle the air is above thirty-five degrees and does not move.
brandt.4.facts = Missing: 1 folder.\nBreaker: open.\nAlarms: 0.
brandt.4.close = The canteen breaker opened by itself, says the canteen. The last margin before it did is too small to be luck. Luck rounds better than that.
brandt.4.medium = Somebody made coffee, toast and a hole in our records. The hole lasted exactly as long as the capacitors had promised.
brandt.4.far = A power cut, a missing folder, and the only fingerprints are on the kettle. They belong to the cook.
brandt.5.facts = Missing: 1 gyroscope, flight spare.\nMains: cut.\nAlarms: 0.
brandt.5.close = The generator starts in ten seconds. We tested it. Nobody had tested the fan. Somebody reads our data sheets better than we do.
brandt.5.medium = With the fan on, the capacitors last half as long. It is on page 41. I had to look it up; they did not.
brandt.5.far = No reading worth the name. Ten seconds were supposed to be too few. I have asked for the drawings of the whole building.
brandt.6.facts = Missing: 1 ledger.\nSensors tripped: see graph.\nAlarms: 0.
brandt.6.close = They let a sensor see them, because they knew that one vote is not enough. This is not a thief. This is a reviewer.
brandt.6.medium = Two votes out of three. They spent the first and saved the second. I designed that voter, and I am a little proud and very annoyed.
brandt.6.far = Our sensors did speak. The logic decided that it was gossip. I will have the unmarked gate marked.
brandt.7.facts = Missing: 1 printout.\nForeign transmission: possible.\nAlarms: 0.
brandt.7.close = A link that lasted as long as it had to and not a second more. On Christmas Eve. I ate alone and thought about its power budget.
brandt.7.medium = They spoke quietly, from the only place where quietly was enough. I walked there with a ruler. It is a nice spot, next to the plant.
brandt.7.far = The monitor heard the aurora and nothing else. The printer counted one page more than we have.
brandt.8.facts = Opened: 1 safe.\nAlarms: 0.\nShell: 600 J/K, 12 s.\nAdult at rest: 100 W.\nRise: 100 · 12 / 600 = 2.0 K.\nCamera: 1.5 K.
brandt.8.close = I leaked this job and chose the camera myself. Nobody can walk down that corridor. Somebody did.
brandt.8.medium = I leaked this job and chose the camera myself. Nobody can walk down that corridor. Somebody did.
brandt.8.far = I leaked this job and chose the camera myself. Nobody can walk down that corridor. Somebody did.
brandt.9.facts = Missing: nothing.\nOn the bench: 1 steel block, cold.\nAlarms: 0.
brandt.9.close = Nothing was taken. Somebody came to look at the ship through the hatch and went away again. I have not written this page.
brandt.9.medium = A block of steel as a clock. No battery, no radio, no serial number. I have put it on my desk. This page stays in the drawer.
brandt.9.far = The crane moved by itself at 02:41. I know exactly why, and the report says maintenance.
brandt.10.facts = Launch console: 1 entry, accepted.\nAlarms: 0.
brandt.10.close = One number, typed once, and it is right. I have checked it three times, with less and less surprise.
brandt.10.medium = The relay is up, our satellite is down, and the pad is dark. I would have chosen the same minute.
brandt.10.far = I was in the control room. I saw no one. I looked very carefully in another direction.
brandt.habit.fast.0 = Time on site: {0} s. I have looked for a quicker way and I have not found one.
brandt.habit.fast.1 = {0} s in all. Somebody did the sums before, not after.
brandt.habit.fast.2 = {0} s, and none to spare. I would like to see that plan. As a colleague.
brandt.habit.burned.0 = Earlier attempts that rang the alarm: {0}. They learn from each one. I wish my directors did.
brandt.habit.burned.1 = Before this night: {0} false starts. I changed the numbers each time. It did not help.
brandt.habit.burned.2 = Alarms on the previous nights: {0}. A careful person in a hurry.
brandt.habit.wait.0 = For {0} s nothing happened at all. Whoever can wait that long has a reason.
brandt.habit.wait.1 = I count {0} s of perfect stillness. My people cannot do that. Nor can I.
brandt.habit.wait.2 = {0} s spent standing still. Not hesitation: arithmetic.
brandt.habit.run.0 = Long steps, for {0} s. Running, where nobody could hear it.
brandt.habit.run.1 = For {0} s somebody ran. Nobody runs in a building like this one without a calculation.
brandt.habit.run.2 = {0} s of running, all in the right places. The right places are not marked on our maps.
brandt.habit.creep.0 = Creeping for {0} s. It is the slowest way to be brave.
brandt.habit.creep.1 = {0} s of very small steps. The dust on the floor agrees.
brandt.habit.creep.2 = They crept for {0} s. I have paced it out myself. My knees object.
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

page.noise.title = Adding noises
page.noise.symbols = L: total level, in dB\nL₁, L₂: levels of the two noises at the same point, in dB
page.noise.rule = Two equal noises make 3 dB more than one, not twice the number. If one is 10 dB louder than the other, the weaker one adds less than half a decibel.
page.noise.example = A pump at 47 dB and a street at 44 dB: 10·log(10^4.7 + 10^4.4) = 48.8 dB. With a margin of 3 dB the microphone now trips at 51.8 dB.
page.noise.ignores = Beats and echoes. A noise is taken as steady for the whole second. A microphone adds its events to its own ambient noise: use the levels of its data sheet, already measured there.
page.heat.title = Heat
page.heat.symbols = T: temperature of the suit, in °C\nT₀: temperature at the start, in °C\nTa: temperature of the air, in °C\nt: time, in seconds\nτ: time constant of the suit, in seconds\nP: heat put into the suit, in watts\nC: heat capacity of the suit, in J/K\nΔT: distance from the air, in kelvin
page.heat.rule = After τ the difference from the air is a third, after 2τ a seventh, after 3τ a twentieth. One second of P watts adds P/C. With a constant heat P the suit settles P·τ/C above the air.
page.heat.example = A coat at 30 °C with τ = 20 s goes out into air at 10 °C. To be within 4 K of the air it needs t = 20·ln(20/4) = 32 s. Fed with 90 W, and with C = 450 J/K, it would stay 90·20/450 = 4 K above the air for ever.
page.heat.ignores = Wind, sunlight, snow melting on the boots, and heat that crosses a door. The whole outer shell of the suit has one temperature. The air of a room does not notice who walks through it.
page.people.title = Noise and people
page.people.symbols = t: longest daily exposure without harm, in hours\nL: level at the ear, in dB
page.people.rule = From 85 dB on, every 3 dB more halve the time. Talking is 60 dB at 1 m, a whisper 35, a drill 80. For the ventilation of closed rooms count one litre of fresh air a second and 100 W of heat for each adult at rest.
page.people.example = Next to a compressor at 94 dB: 8 h·2^(−3) = 1 h. Eight people resting in a shelter are an 800 W heater.
page.people.ignores = Sudden bangs, ears that are already damaged, and whether the music was worth it.
page.power.title = Power and current
page.power.symbols = P: power, in watts\nV: voltage, in volts\nI: current, in amperes
page.power.rule = Loads on the same line add their watts, and so their amperes. At 230 V every 1000 W are 4.3 A. A breaker opens as soon as the current is above its rating.
page.power.example = A 1200 W saw and an 800 W fan on a 230 V line: 2000/230 = 8.7 A. A 10 A breaker holds. Add a 500 W lamp and it opens: 10.9 A.
page.power.ignores = The surge when a motor starts, and the seconds a real breaker takes to warm up before it opens.
page.discharge.title = Discharge
page.discharge.symbols = V: voltage of the capacitors, in volts\nV₀: voltage at the start, in volts\nt: time since the supply went away, in seconds\nRC: time constant, in seconds
page.discharge.rule = After RC the voltage is down to 37 %. It is halved every 0.7·RC. Two readings are enough to know RC, because the first is V₀.
page.discharge.example = A lamp on a 48 V bank reads 35.6 V after 6 s: RC = 6/ln(48/35.6) = 20 s. It goes out at 30 V, after 20·ln(48/30) = 9.4 s.
page.discharge.ignores = Leaks, age and cold. The load is taken as a plain resistor.
page.parallel.title = Parallel loads
page.parallel.symbols = R: resistance of the two together, in ohms\nR₁, R₂: resistance of each one, in ohms
page.parallel.rule = Two equal resistors in parallel are one of half the value. RC follows R: half the resistance, half the time.
page.parallel.example = 30 Ω in parallel with 60 Ω are 20 Ω. A bank that lasted 9 s on the 30 Ω alone lasts 6 s on both.
page.parallel.ignores = The resistance of the wires, and motors that slow down as the voltage falls.
page.logic.title = Alarm logic
page.logic.symbols = &: high if all its inputs are high (AND)\n≥1: high if at least one is (OR)\n=1: high if exactly one of two is (XOR)\n≥2: a voter, high if at least two inputs are\nRC: a filter, which fills up while its input is high and empties while it is low\nt: time to fill it, in seconds\nτ: its time constant, in seconds\ns: threshold, as a fraction of full
page.logic.rule = One input alone tells AND from the others; both together tell XOR from OR. A filter reaches 63 % after τ and forgets just as slowly.
page.logic.example = A filter with τ = 8 s and s = 50 % rings after −8·ln(1−0.5) = 5.5 s. If it is already a quarter full it needs only 3.2 s.
page.logic.ignores = The nanoseconds in the gates. Filters move once for each second.
page.radio.title = Radio
page.radio.symbols = S: flux density at the receiver, in mW/m²\nP: power of the transmitter, in mW\nr: distance, in metres\nD: product of the divisors of the walls crossed
page.radio.rule = Twice the distance: a quarter of the flux. Four times the power reaches twice as far. Concrete divides by 10, a partition by 2, glass by 1.
page.radio.example = 100 mW at 5 m, through one partition: S = 100/(4π·25·2) = 0.16 mW/m².
page.radio.ignores = Reflections, the shape of the antenna, and the body of whoever carries it.
page.channel.title = Links
page.channel.symbols = C: capacity, in Mbit/s\nB: bandwidth, in MHz\nS, N: signal and noise at the receiver, in the same unit\nt: length of the link, in seconds\nD: data, in Mbit
page.channel.rule = With S equal to N the link carries one bit for each hertz. Doubling a strong signal adds only one more. Without a log₂ key: log₂ x = log x/log 2.
page.channel.example = B = 1 MHz, S = 3 and N = 1 mW/m²: C = log₂ 4 = 2 Mbit/s. For 9 Mbit it takes 4.5 s, so 5 whole seconds.
page.channel.ignores = Handshakes, errors and repetitions. This is the limit that Shannon proved, and Halvard buys good modems.
page.pair.title = Common mode
page.pair.symbols = ΔL: difference between the two microphones, in dB\nLA, LB: level at each microphone, in dB
page.pair.rule = Whatever reaches both microphones at the same level disappears, however loud it is. 6 dB of difference are a factor of two in distance.
page.pair.example = A siren 10 m from A and 20 m from B: 6 dB of difference, and the pair hears it. Put 6 dB of glass in front of A and the two levels are the same: silence.
page.pair.ignores = The time sound takes to arrive, and microphones that are not perfectly equal. Real pairs are chosen one by one, by somebody patient.
page.memory.title = Latches
page.memory.symbols = SR: a latch. It goes high when its input does, and stays high when the input goes away\n1 with a circle: NOT, high while its input is low
page.memory.rule = A latch and a NOT together say "it has happened and it is over". No clock is needed if something else takes a known time.
page.memory.example = A door contact sets a latch. While the door is open the NOT is low. When it shuts, both are high, and only then the light goes off.
page.memory.ignores = What happens to a latch when the power fails. Do not ask Halvard.
page.orbit.title = Orbits
page.orbit.symbols = T: period, in seconds\na: radius of the orbit, R + h, in km\nGM: 398 600 km³/s²\nR: radius of the Earth, 6371 km\nh: altitude, in km\nθ: angle at the centre of the Earth from overhead to the horizon\ntv: time from overhead to the horizon
page.orbit.rule = Higher is slower, and stays in view longer. A satellite is above the horizon from tv before the overhead pass to tv after it, and passes again after T.
page.orbit.example = h = 800 km: a = 7171 km, T = 6043 s = 100.7 min. cos θ = 6371/7171, θ = 27.3°, tv = 7.6 min. If it is overhead at minute 10, it returns at 110.7 and 211.4.
page.orbit.ignores = The rotation of the Earth and passes low on the horizon. This far north a polar satellite comes over at almost every turn, and here every pass is taken as overhead.

# Choices, folder and finale
choice.song.0 = It counts
choice.song.1 = Find your own
choice.end.0 = Know
choice.end.1 = Find out
choice.channel.0 = Always
choice.channel.1 = As long as it makes sense
choice.tell.0 = Tell her
choice.tell.1 = Say nothing
choice.heat = Resting heat output
menu.folder = FOLDER
folder.form = Flight form
folder.survey = Ground survey
folder.factors = Heat meters
folder.mass = Mass budget
folder.gyro = Gyroscope
folder.ledger = Ledger
folder.manifest = Manifest
folder.certificate = Certificate
form.title = FLIGHT CLEARANCE FORM
form.draft = DRAFT - DAYBREAK
form.0 = Suit heat capacity (J/K)
form.1 = Suit time constant (s)
form.2 = Resting heat output (W)
form.saved = Saved.
finale.altitude = Altitude
finale.speed = Speed
finale.light = Daylight from
finale.shell = Shell
finale.battery = Battery
finale.sunrise = Sunrise in
finale.end = IT IS DAY
finale.plan = Plan: {0}
finale.credits = Code, pictures, music and words: Claude

# Documents. Halvard prints them in English for everybody.
doc.survey = HALVARD ORBITAL\nGROUND SURVEY, OLD TOWN\n\nMean subsidence, 2080-2091:\n11.3 cm per year\nPublished figure:\n2 cm per year\n\nSTATUS: NOT FOR RELEASE
doc.factors = HALVARD ORBITAL\nHEAT METERS, NATTVIK\n\nMeters in service: 41 306\nFactor in use: 1.084\nCorrect factor: 1.000\n\nNOTE: do not tell calibration.\nNOTE: we no longer have a calibration.
doc.mass = DAYBREAK\nMASS BUDGET, REVISION 9\n\nStructure 812.4 kg\nPropellant 3106.0 kg\nInstruments 145.2 kg\nPilot 61.8 kg\nMargin 0.9 kg
doc.gyro = GYROSCOPE, FLIGHT SPARE\nUnit 2 of 2\n\nIf this unit is not on the shelf, unit 1 must repeat its acceptance test.\nDuration of the test: 9 days
doc.ledger = CALIBRATION LEDGER, 2091\n\n0414 heat meter, passed\n0415 microphone, passed\n0416 thermal camera, passed\n\n0418 voltmeter, passed\n0419 voltmeter, failed, dropped by the director
doc.manifest = DAYBREAK\nFLIGHT MANIFEST\n\nCREW: 1 - SERIAL 0417\nOXYGEN: 0 kg\nWATER: 0 kg\nRETURN: none
doc.certificate = CERTIFICATE OF CALIBRATION\nSERIAL 0417\n\nShell, heat capacity: 600 J/K\nShell, time constant: 12 s\nHeat output at rest: 0 W\nPosition error: 0.2 mm\n\nSIGNATURE: REFUSED\nT. Lindahl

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
after.1.5 = And I still get copies of the incident reports. The analyst is Kasper Brandt. He is good. Read him.
job.2.1 = Lucia. At seven a choir walks past the data hall with forty candles, and sings to the end of the street.
job.2.2 = Do they sing well?
job.2.3 = They sing loudly. For tonight that is better.
job.2.4 = There is a ship on the pad. DAYBREAK, the last launch of the season. A seat on it has a price, and our jobs pay for it.
job.2.5 = I want that seat. I would like to see the Sun from where it does not set.
job.2.6 = Then bring me a drive. Eleven years of readings of how fast the old town is sinking.
job.2.7 = How fast?
job.2.8 = Two centimetres a year, says Halvard. My levels said 11.3.
job.2.9 = 11.3. I will look where I put my feet.
after.2.1 = They wore crowns of candles. One of them was asleep on her feet and did not miss a note.
after.2.2 = 11.3 centimetres, year after year. Halvard knew, and locked the drive away instead of the street.
after.2.3 = They sang the one I like. Tove says I used to hum it, before the accident.
after.2.4 = {0}, a question. My favourite song is one I was told I liked. Does that count?
after.2.5 = It counts. Good. Then I keep it.
after.2.6 = One of my own. That will take some listening. I am putting it on the list.
job.3.1 = The data halls heat the whole city. Every home has a heat meter, and every meter belongs to Halvard.
job.3.2 = I certified those meters. Then somebody changed the constants. Now they read high.
job.3.3 = So people pay for heat they never got.
job.3.4 = And turn it down. The true factors are on a disk in the hot aisle. Thirty-five degrees in there.
job.3.5 = Out here it is minus 20.3. {0} is asking if I am cold. No. I have always been good with cold.
job.3.6 = In there it will not help you. Think about what the camera compares.
after.3.1 = A warm aisle. I can see why people like it.
after.3.2 = They read 8.4 per cent high. On every bill, for six winters.
after.3.3 = 8.4. I will tell the baker. He keeps his coat on indoors.
after.3.4 = I keep a folder with everything you bring back, and with the papers for the flight. {0} can open it while planning.
job.4.1 = A seat needs mass. I want to see the mass budget of the ship, the paper copy. It is in the archive above the canteen.
job.4.2 = Why paper?
job.4.3 = Because nobody can correct it from a desk. The sensors up there share a supply with the canteen.
job.4.4 = The canteen with the oven?
job.4.5 = With the oven, the heater and the kettle. And one breaker for all of them.
after.4.1 = Mass budget, revision 9. Structure 812.4 kg. Propellant 3106.0. Pilot 61.8.
after.4.2 = There is a line for the pilot. There is none for a seat.
after.4.3 = Revision 9 is not the last one. Budgets change.
after.4.4 = 61.8. That is what I weigh. It must be an average.
job.5.1 = Disks are not enough any more. For the seat they want a gyroscope. The spare one, from the vault.
job.5.2 = Who are they?
job.5.3 = People who sell seats.
job.5.4 = That was an answer without decimals.
job.5.5 = It was. After the canteen Halvard bought a new generator. It starts in ten seconds.
job.5.6 = 10.0?
job.5.7 = 10.0. I have read the data sheet twice. So should you.
after.5.1 = It is heavier than it looks. When I turn, it does not want to.
after.5.2 = Without the spare they must test the other one again. That takes days.
after.5.3 = I thought it was the payment.
after.5.4 = It is. Good night, both of you.
after.5.5 = {0}? Would you rather know how it ends, or find out on the way?
after.5.6 = Know. Then I will leave the numbers on.
after.5.7 = Find out. Then I will not say anything.
job.6.1 = The darkest day. At noon the Sun is two kilometres away. Straight up.
job.6.2 = 2.0?
job.6.3 = 2.0. Kebnekaise is 2097 metres high. On paper, its top never loses the Sun.
job.6.4 = Which top? You said there are two.
job.6.5 = The rock. The other is ice, and it melts. Which one is the highest point in Sweden depends on the year you measure.
job.6.6 = Halvard has stopped trusting single sensors. Now they vote. Two out of three.
job.6.7 = Democracy.
job.6.8 = A small one. Bring me the calibration ledger. Everything I ever signed is in it.
after.6.1 = Your handwriting gets smaller towards the end of the year.
after.6.2 = So did my office.
after.6.3 = A page is missing. After serial 0416 comes 0418.
after.6.4 = Paper gets lost.
after.6.5 = Not along a straight edge.
job.7.1 = Halvard's printers still answer to my old code. Ask for the flight manifest by radio, then go and pick it up.
job.7.2 = On Christmas Eve.
job.7.3 = Everybody is at the table. Herring, ham, and a film older than the mine.
job.7.4 = Everybody but Kasper. He is at his desk. He was always at his desk.
job.7.5 = Alone?
job.7.6 = With his instruments. So talk quietly.
after.7.1 = DAYBREAK, manifest. CREW: 1 - SERIAL 0417. Oxygen 0 kg. Water 0 kg.
after.7.2 = People do not have serial numbers.
after.7.3 = It is a form. Forms number everything.
after.7.4 = 0417 is the page that is missing.
after.7.5 = It is late. It is Christmas. Go to sleep.
after.7.6 = One more thing, {0}. If I stopped calling in, would you keep the channel open?
after.7.7 = Always. That is a long time, if you measure it.
after.7.8 = As long as it makes sense. That is fair.
job.8.1 = At midnight they all look up, and no microphone is worth anything. So Halvard has wired them in pairs.
job.8.2 = In the safe of the main office there is a certificate. My last one. I want it out of there before the launch.
job.8.3 = What does it certify?
job.8.4 = That somebody asked me for a signature.
job.8.5 = I do not like this job. The tip came too easily, and the camera in the corridor is new. 1.5 kelvin.
job.8.6 = 1.5. That is not much.
job.8.7 = No. It is not.
after.8.1 = I have the certificate. Serial 0417. Every value is filled in.
after.8.2 = Where the signature goes it says REFUSED. It is your handwriting, Tove. The large one.
after.8.3 = Put it in the folder. I will explain it.
after.8.4 = When?
after.8.5 = When I find out how.
tell.ask = {0}? You have read Brandt's report. You have gone quiet.
tell.form.1 = {0}, I have read the form in the folder. 600. 12. And the third number.
tell.form.2 = You wrote zero. And you still asked me if I was cold.
tell.yes.1 = A person at rest gives off a hundred watts. I give off 0.0.
tell.yes.2 = Thank you for saying it. It cannot have been easy to round.
tell.3 = I knew the number. I did not know whether it mattered to anybody.
tell.4 = They told me to certify her as an instrument. I measured everything, and I did not sign.
tell.5 = Then I took her out of there and invented an accident. There are no seats, Ylva. The jobs only bought time.
tell.6 = DAYBREAK does not come back, does it?
tell.7 = No. It goes up over the pole and out. They built the ship for a pilot who does not breathe.
tell.8 = Time was a good thing to buy. I still have a list to finish.
tell.no.1 = All right. You will tell me when it is worth telling.
tell.no.2 = It is past midnight. Happy new year, {0}.
job.9.1 = I want to see the ship. No theft. I only want to look.
job.9.2 = The hall is searched for radios and for clocks. Nothing that ticks gets in.
job.9.3 = Then I will take something hot. Hot things cool down on time.
job.9.4 = That one you did not learn from me.
after.9.1 = I looked in through the hatch. There is a cradle with straps. No seat, no window.
after.9.no.1 = It is exactly my size. I am not asking anything. I am only reporting.
after.9.no.2 = Ylva.
after.9.no.3 = After the launch, Tove.
after.9.yes.1 = It is exactly my size. Somebody took good measurements.
after.9.yes.2 = I did. I asked for a window. They said: for whom?
after.9.yes.3 = For whom. That should have been a field on the form.
job.10.1 = Today it comes back. 11:45, says the almanac.
job.10.2 = Halvard wants to launch while its own satellite watches. I want a minute when nobody is watching.
job.10.3 = Our relay above the horizon, their eye below it. Whoever types that minute decides when.
job.10.4 = {0} decides when.
job.10.5 = And you decide whether. Nobody else. Not even me.
job.10.6 = I will tell you at the arm of the tower.
letter.1 = Planner. This is Kasper Brandt. I could stop the launch. I would rather finish a report.
letter.2 = Ten jobs, and I have measured all of you: patience, haste, margins. One value is missing.
letter.3 = What was her resting heat output?
letter.wrong = Then I would have to look for a person. There isn't one. What was her resting heat output?
letter.4 = Zero. Then, on Halvard's own papers, she is an instrument, and no person ever went in.
letter.5 = I am closing the file. Cause: noise. Nothing above the floor.
letter.6 = I will be at the window. It is the first time this winter.
end.1 = I am at the arm of the tower. The cradle fits. Of course it fits.
end.know.1 = You told me, and I counted again. I still want to go.
end.know.2 = The song comes with me. It counts.
end.know.3 = Write everything down.
end.know.4 = With all the decimals.
end.know.5 = The light was just above your roofs. I came up to get it.
end.know.6 = First thing on the list: the Sun. Seen. {0}, it is on its way down to you.
end.stay.1 = I have put the ohm in it, straps and all. It is honest, and it never gets bored.
end.stay.2 = And the ship?
end.stay.3 = It will fly very well without me. It just will not be curious.
end.stay.4 = I have a song to find, and a list that starts today.
end.stay.5 = There it goes. Louder than the choir.
end.stay.6 = Here it comes. {0}, look up from the plan.
end.last.1 = Ylva. Before you go, there is something I should have told you.
end.last.2 = I know. It is all right. Somebody has to mind the instruments.
end.last.3 = {0}, last telemetry. The suit table. I filled it in myself, on the first day.
end.last.4 = I was waiting for somebody to ask. I did not know whether it mattered to anyone.
end.last.5 = First thing on the list: the Sun. Seen. You are still in the dark. It is coming.
"""
