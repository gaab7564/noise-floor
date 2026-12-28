// SPDX-License-Identifier: MIT
//
// NOISE FLOOR - Swedish texts.
//
// Like Italian.kt, this file is not in English. It has the same keys and the same placeholders as
// English.kt, where the format is described.
//
// Conventions
//   - The text is rewritten, not translated word for word.
//   - The planner is the player: no word may give them a gender.
//   - Technical terms stay in English unless Swedish technicians really use a Swedish word.
//   - Documents printed by the company keep their English headings.
//   - Decimal commas inside the texts are written by hand; computed numbers get them from the game.
//
// Reading further spoils the story.

package io.github.gaab7564.noisefloor.core.text

internal const val SWEDISH_TABLE = """
# Title and menus
title.new = NYTT SPEL
title.continue = FORTSÄTT
title.settings = INSTÄLLNINGAR
title.report = RAPPORTERA
title.tagline = håll dig under
title.overwrite = Det pågående spelet raderas.
title.overwrite.yes = BÖRJA OM
common.back = TILLBAKA
common.cancel = AVBRYT
common.close = STÄNG
common.done = KLART
common.ok = OK
common.next = NÄSTA
common.mission = UPPDRAG {0}

settings.title = INSTÄLLNINGAR
settings.language = Språk
settings.music = Musik
settings.effects = Ljudeffekter
settings.textSpeed = Texthastighet
settings.calm = Minska visuella effekter
settings.on = PÅ
settings.off = AV

# Going back to a mission
progress.title = SPELFRAMSTEG
progress.choose = Välj var du vill börja om.
progress.ask = Börja om från uppdrag {0}? Planen du arbetar med går förlorad. Uppdragen i listan förblir öppna.
progress.story = MED SAMTALET FÖRE
progress.mission = BARA UPPDRAGET
progress.delete = RADERA ALLT
progress.delete.ask = Radera hela berättelsen? Uppdrag, planer, anteckningar och svar försvinner för gott. Inställningarna blir kvar.
progress.delete.yes = RADERA

# The page that prepares a report for the developers
issue.title = RAPPORT
issue.bug = FEL
issue.improvement = FÖRBÄTTRING
issue.topic = ÄMNE
issue.topic.ask = Vad handlar det om?
issue.topic.game = SPELET
issue.topic.story = BERÄTTELSEN
issue.topic.planning = PLANERING
issue.topic.calculator = RÄKNARE
issue.topic.manual = HANDBOK
issue.topic.sound = LJUD
issue.topic.settings = INSTÄLLNINGAR
issue.topic.language = SPRÅK
issue.topic.reports = RAPPORTER
issue.write = SKRIV
issue.copy = KOPIERA
issue.restore = ÅTERSTÄLL
issue.send = SKICKA
issue.translate = ÖVERSÄTT
issue.original = ORIGINAL
issue.ask.bug = Vad gick fel?
issue.ask.improvement = Vad skulle du vilja förbättra?
issue.empty.bug = Tryck här och skriv vad du gjorde, vad som hände och vad du hade väntat dig.
issue.empty.improvement = Tryck här och skriv vad du skulle ändra och varför.
issue.warning = SKICKA öppnar webbläsaren på GitHub, där det behövs ett konto och går att lägga till bilder. Rapporten blir offentlig: skriv inga personuppgifter.
issue.advice = Rapporter ska vara på engelska: ÖVERSÄTT ordnar det här, utan internet.
issue.translating = Översätter till engelska på den här telefonen: {0} %
issue.translated = Översatt på den här telefonen, utan internet. Läs igenom innan du skickar, för det kan ha blivit fel. ORIGINAL hämtar tillbaka dina egna ord.
issue.untranslated = Översättningen misslyckades. Du kan skicka texten som den är.
issue.sent = Gör klart rapporten i webbläsaren: där kan du också lägga till bilder. Här är sidan tom igen: ÅTERSTÄLL hämtar tillbaka den senaste texten.
issue.cut = Texten var för lång: bara den del som syns här skickas.
issue.copied = Texten är kopierad. Klistra in den på den här sidan: {0}
issue.noBrowser = Ingen webbläsare hittades. Tryck på KOPIERA och klistra in texten på den här sidan: {0}

menu.title = PAUS
menu.hint = LEDTRÅD
menu.logic = LARMLOGIK
menu.clear = TÖM PLANEN
menu.settings = INSTÄLLNINGAR
menu.quit = STARTSIDA

hint.title = LEDTRÅDAR
hint.none = Tre ledtrådar: en fråga, lagen du behöver och hur beräkningen ställs upp. Aldrig siffrorna.
hint.next = VISA LEDTRÅD {0} AV {1}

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
date.9 = 2 JANUARI 2092
date.10 = 3 JANUARI 2092
place.lake = SJÖN NATTVIK\n68° N
place.workshop = TOVES VERKSTAD\nGAMLA STAN
place.street = KYRKOGATAN\nGAMLA STAN
place.fence = RAMPENS STÄNGSEL\nÖSTRA STRANDEN
place.ship = HALVARD\nMONTERINGSHALL
place.desk = HALVARD\nANALYTIKERNS BORD

# Story controls
story.skip = HOPPA
story.log = LOGG
story.log.title = VAD SOM SAGTS
story.callsign = DIN ANROPSSIGNAL
story.callsign.default = KONTROLL
keyboard.space = SPACE
speaker.ylva = YLVA
speaker.tove = TOVE
speaker.brandt = BRANDT

# Mission 1
briefing.time = TIDSGRÄNS
briefing.battery = BATTERI
briefing.battery.value = Dräkten har {0} kJ med sig.
briefing.plan = PLANERA
mission.1.title = DEN SISTA ÄRLIGA OHMEN
mission.1.where = Halvards kalibreringslabb, 22:40
mission.1.goal = Ta motståndet ur skåpet på övervåningen och gå ut via gården till höger.
mission.1.time = Gårdsbelysningen är släckt i {0} s.
mission.1.hint.1 = På hur långt håll hör varje mikrofon varje sätt att gå?
mission.1.hint.2 = Ljud avtar med avståndet och med varje vägg det passerar. Lagen står på sidan om ljud i handboken. En mikrofon löser ut vid N~+~M.
mission.1.hint.3 = Sätt L₁ − 20·log r − A lika med N~+~M för varje mikrofon och lös ut r. Det blir en radie för varje sätt att gå: rita den med passaren. Smyg sedan bara där du måste, gå där du kan och spring där ingen hör, för det är löpningen som köper tillbaka tid.

# Mission 2
mission.2.title = LEVANDE LJUS
mission.2.where = Halvards datahall, 19:05, Lucia
mission.2.goal = Ta hårddisken från kallgången och gå ut via gården till höger.
mission.2.time = Lastporten låses om {0} s.
mission.2.hint.1 = Vad låter mer än Ylva i kväll, och mellan vilka sekunder?
mission.2.hint.2 = En mikrofon löser ut vid N~+~M, och N är summan av allt buller omkring den: se Addera buller i handboken. Kameran jämför dräkten med luften i gången: se Värme.
mission.2.hint.3 = Lägg kören till bakgrundsbullret vid M1 och räkna ut på vilket avstånd löpning håller sig under N~+~M: så mycket tillåter sången, och bara så länge den varar. Räkna sedan ut t = τ·ln((T₀−Ta)/(T−Ta)), där T är luften i gången plus kamerans kontrast: så länge måste dräkten svalna före gången.

# Mission 3
mission.3.title = DEN VARMA SIDAN
mission.3.where = Värmeväxlingen i datahall 4, 23:10
mission.3.goal = Ta skivan från varmgången och gå ut via gården till höger.
mission.3.time = Gårdsdörren är olåst i {0} s.
mission.3.hint.1 = Vad ser kameran när en kall dräkt går in i ett varmt rum?
mission.3.hint.2 = Värme. Kameran löser ut på en skillnad, och tecknet spelar ingen roll. Allt Ylva gör värmer dräkten: dräkttabellen säger med hur många watt.
mission.3.hint.3 = En sekund med P watt värmer dräkten P/C kelvin, medan luften drar den tillbaka. Räkna ut hur varm dräkten måste vara när den går in i gången, och sedan hur många sekunders löpning det kräver. Spring där mikrofonerna tillåter det.

# Mission 4
mission.4.title = SEXTON AMPERE
mission.4.where = Halvards matsal och arkiv, 18:30
mission.4.goal = Ta mappen från arkivet en trappa upp och gå ut via gården till höger.
mission.4.time = Städmaskinen börjar sin runda om {0} s.
mission.4.hint.1 = Vad matar sensorerna på övervåningen, och vad händer med dem om matningen försvinner?
mission.4.hint.2 = Effekt, sedan Urladdning. Över sin märkström löser säkringen ut. Från den stunden lever sensorerna på sina kondensatorer, tills generatorn startar.
mission.4.hint.3 = Summera watten och dela med spänningen: vilka apparater får säkringen över 16 A? Läs av spänningen en gång med proben: RC = t/ln(V₀/V). Sensorerna slocknar RC·ln(V₀/Vmin) sekunder efter avbrottet och vaknar när generatorn startar. Lägg arkivet mellan de två ögonblicken.

# Mission 5
mission.5.title = TIO SEKUNDER
mission.5.where = Halvards verkstad, 04:20
mission.5.goal = Ta modulen ur valvet och gå ut via gården till höger.
mission.5.time = Morgonskiftet kommer om {0} s.
mission.5.hint.1 = Generatorn är snabb. Går det att få sensorerna att slockna tidigare?
mission.5.hint.2 = Parallella laster. Två lika motstånd parallellt är ett med halva värdet, och RC följer med. Se sedan vad den lasten mer gör med rummet.
mission.5.hint.3 = Räkna ut hålltiden med RC och med RC/2 och jämför båda med generatorns starttid. Lasten som hjälper låter också, vilket döljer steg, och kyler verkstaden, vilket ändrar vad kameran där jämför dräkten med.

# Mission 6
mission.6.title = TVÅ AV TRE
mission.6.where = Halvards kalibreringsförråd, 12:00, vintersolståndet
mission.6.goal = Ta liggaren från förrådet och gå ut via gården till höger.
mission.6.time = Plogbilen passerar om {0} s och täcker alla fotspår.
mission.6.hint.1 = Går larmet här alltid när en sensor löser ut?
mission.6.hint.2 = Logik. Läs schemat baklänges från sirenen. Proben avslöjar vad den omärkta grinden är; filtret förlåter utlösningar som snart är över.
mission.6.hint.3 = Filtret larmar efter t = −τ·ln(1−s) sekunder av oavbruten röst, tidigare om det inte har hunnit tömmas. Bestäm vilken sensor som får vara utlöst och vad de andra då får göra. Gå i korta ryck, kortare än t, och låt filtret tömmas däremellan.

# Mission 7
mission.7.title = JULPOST
mission.7.where = Halvards kontrollcentral, 21:15, julafton
mission.7.goal = Skicka begäran till mottagaren RX, ta manifestet ur skrivaren och gå ut via gården till höger.
mission.7.time = Kontrollrummet är tomt i {0} s.
mission.7.hint.1 = Varifrån hör RX Ylva utan att W1 gör det?
mission.7.hint.2 = Radio. Effekttätheten avtar med kvadraten på avståndet, och väggar delar den. Sidan om länkar säger hur lång tid sändningen tar.
mission.7.hint.3 = Räkna för varje effekt ut radien där S räcker för RX och den där W1 löser ut; väggar delar S innan du jämför. Sedan t = D/C, med C = B·log₂(1+S/N). Under stormen är W1 mindre känslig men N är högre: räkna på båda fallen.

# Mission 8
mission.8.title = FYRVERKERI
mission.8.where = Halvards huvudkontor, 23:55, nyårsafton
mission.8.goal = Borra i 8 s utan avbrott, var som helst längs galleriet, för att kapa kassaskåpets larmledning. Öppna sedan kassaskåpet i slutet av korridoren och gå ut via gården till vänster.
mission.8.time = Fyrverkeriet varar i {0} s.
mission.8.hint.1 = Var låter ett mycket starkt ljud lika mycket för två mikrofoner?
mission.8.hint.2 = Common mode. Paret reagerar bara på skillnaden mellan sina två nivåer. Det en vägg tar bort kan avståndet ta igen: 6 dB är en faktor två.
mission.8.hint.3 = Skriv L₁ − 20·log r − A för varje mikrofon och sätt dem lika: med rutan framför den ena måste den andra vara längre bort med lika många decibel. Kontrollera att skillnaden håller sig under 1 dB. Jämför i korridoren kamerans kontrast med P·τ/C för varje handling.

# Mission 9
mission.9.title = SKEPPET
mission.9.where = Halvards monteringshall, 02:40
mission.9.goal = Ta dig till skeppets lucka längst in i hangaren, titta in och gå ut via gården till höger.
mission.9.time = Hangaren är tom i {0} s.
mission.9.hint.1 = Vad skulle kunna låta i hangaren i rätt ögonblick, utan att någon rör det?
mission.9.hint.2 = Läs larmlogiken: traversen rör sig när T1, efter att ha löst ut, blir tyst igen. Något hett framför T1 svalnar, och Värme säger när.
mission.9.hint.3 = Blocket försvinner för T1 när T₀−Ta har sjunkit till kamerans kontrast: t = τ·ln((T₀−Ta)/ΔT). Från den sekunden döljer traversen M2 en stund. Räkna baklänges därifrån: när måste Ylva stå vid luckan, och vid vilken temperatur?

# Mission 10
mission.10.title = FÖRSTA LJUSET
mission.10.where = Startrampen, 3 januari, 07:30
mission.10.goal = Skriv in startminuten på konsolen, räknat från 07:30, och ta dig sedan till tornets arm till höger.
mission.10.time = Rampens personal är tillbaka om {0} s.
mission.10.hint.1 = Två satelliter passerar över rampen. När är den ena uppe och den andra nere?
mission.10.hint.2 = Banor: höjden ger omloppstiden och hur länge en passage varar. Till allt annat har du redan lagarna. Ta byggnaden en zon i taget.
mission.10.hint.3 = Lista båda satelliternas passager rakt över: första passagen plus n omloppstider. Reläet måste vara uppe från två minuter före starten till tio minuter efter, observatören nere lika länge. Bara en stund av förmiddagen duger. Skriv sedan planen baklänges från brytaren: hålltid, generator, kamera.

# Planning screen
tool.inspect = GRANSKA
tool.suit = DRÄKT
tool.ruler = LINJAL
tool.compass = PASSARE
tool.calculator = RÄKNARE
tool.note = NOTIS
tool.manual = HANDBOK
tool.menu = MENY
tool.logic = LOGIK
tool.probe = PROB
act.creep = SMYG
act.walk = GÅ
act.run = SPRING
act.wait = VÄNTA
act.use = ANVÄND
act.drill = BORRA
act.transmit = SÄND
plan.undo = ÅNGRA
plan.redo = GÖR OM
plan.delete = TA BORT
plan.insert = + EFTER
plan.commit = COMMIT
read.silent = tyst
status.step.go = {0} till {1}, {2}: {3} s
status.step.hold = {0} i {1} s
status.step.use = {0}: {1}, {2} s
status.nothing = Här finns inget att använda.
status.nowhere = Det går inte att ta sig dit härifrån.
status.issue.objective = Planen tar inte det vi kom för.
status.issue.exit = Planen slutar inte vid utgången.
status.issue.time = För lång: {0} s av {1}.
status.issue.battery = Batteriet räcker inte: {0} kJ av {1}.
status.issue.device = Inget att använda på det här stället i planen.
status.locked.printer = Skrivaren har inget att skriva ut förrän länken är klar.
status.locked.safe = Kassaskåpet är fortfarande larmat. Hålet kommer först.
status.issue.route = Ett steg går inte att nå.
status.ready = Planen är komplett. Håll in COMMIT.
status.tooLong = En plan kan inte vara längre än {0} s.
status.inspect = Tryck på en sensor, en vägg, ett rum eller ett föremål.
status.ruler.first = Tryck på den första punkten.
status.ruler.second = Tryck på den andra punkten.
status.compass = Tryck på mittpunkten och ställ in radien.
status.note = Tryck på kartan eller tidslinjen för att skriva en notis.
status.marker = Notis vid sekund {0}
coach.inspect = Börja med GRANSKA och tryck på en mikrofon.
coach.manual = HANDBOK förklarar lagen. DRÄKT säger hur mycket varje steg låter.
coach.move = Välj hur Ylva ska gå och tryck dit hon ska.
coach.use = Ta henne till skåpet och tryck på ANVÄND.
coach.exit = Nu utgången, på gården till höger.
ruler.result = {0} m, Δx {1}, Δy {2}
ruler.clear = inget emellan
ruler.through = genom {0}
compass.radius = r = {0} m
compass.paste = r = LAST
note.title = NOTIS
exit.label = UTGÅNG
start.label = START

# Transmitter, probe and keypad
transmit.title = SÄNDARE
transmit.power = Effekt, i mW
transmit.seconds = Längd
probe.title = PROB
probe.discharge = Bryt matningen på prov och läs av kondensatorernas spänning efter några sekunder. Halvard skyller på vädret, men inte mer än två gånger. Mätningar kvar: {0}.
probe.discharge.result = Efter {0} s: {1} V
probe.pulse = Skicka en puls till den omärkta grindens ingångar och läs av utgången. Fler än två skulle märkas. Mätningar kvar: {0}.
probe.pulse.result = Puls på {0}: utgång {1}
probe.measure = MÄT
number.console = Startminut, räknat från 07:30
number.console.unit = min

# Data sheets
sheet.microphone = MIKROFON {0}
sheet.position = Läge
sheet.noise = Bakgrundsbuller N
sheet.margin = Marginal M
sheet.trips = Löser ut när
sheet.trips.sound = L ≥ N~+~M
sheet.microphone.text = Jämför varje ljud med bullret omkring. Under N~+~M hör den bara huset.
sheet.event.choir = Kör, sekund {0}–{1}
sheet.event.storm = Storm, sekund {0}–{1}
sheet.event.pump = Pump, s {0}–{1}, var {2}:e
sheet.machine.fan = Med fläkten på
sheet.machine.crane = Travers, i {0} s
sheet.supply = Matning
sheet.supply.bus = kondensatorbuss
sheet.pair = MIKROFONPAR {0}
sheet.pair.first = Mikrofon A
sheet.pair.second = Mikrofon B
sheet.pair.trips = L~≥~N~+~M i A eller B
sheet.pair.and = och
sheet.pair.difference = |LA~−~LB| ≥ {0} dB
sheet.pair.text = Två mikrofoner kopplade mot varandra. Det som når båda med samma nivå tar ut sig självt, även fyrverkerier.
sheet.camera = VÄRMEKAMERA {0}
sheet.camera.view = Ser
sheet.camera.columns = x {0} till {1} m
sheet.camera.contrast = Kontrast ΔT
sheet.trips.heat = |T~−~T luft| ≥ ΔT
sheet.camera.text = Jämför dräkten med luften bakom. För kallt syns lika väl som för varmt.
sheet.monitor = RADIOVAKT {0}
sheet.monitor.text = Lyssnar på alla band och saknar humor.
sheet.receiver = MOTTAGARE {0}
sheet.receiver.minimum = Hör om
sheet.receiver.data = Data att sända D
sheet.receiver.bandwidth = Bandbredd B
sheet.receiver.noise = Radiobrus N
sheet.receiver.text = Hör till skrivaren en trappa upp. Siffran D ovanför kartan räknar det som har kommit fram.
sheet.relay = RELÄSATELLIT {0}
sheet.relay.text = Bär skeppets röst under stigningen. Utan den ställs starten in.
sheet.observer = SPANINGSSATELLIT {0}
sheet.observer.text = Tillhör Halvard och fotograferar allt den flyger över.
sheet.orbit.altitude = Höjd h
sheet.orbit.overhead = Första passagen
sheet.orbit.window = Kring starten
sheet.orbit.minutes = −{0} till +{1} min
sheet.orbit.needed = Den ska vara
sheet.orbit.above = över horisonten
sheet.orbit.below = under horisonten
sheet.breaker = SÄKRING
sheet.breaker.voltage = Nätspänning V
sheet.breaker.current = Löser ut över
sheet.breaker.base = Alltid på
sheet.breaker.text = Matar matsalen och, genom kondensatorerna, sensorerna på övervåningen.
sheet.bus = SENSORMATNING
sheet.bus.voltage = Spänning V₀
sheet.bus.minimum = Sensorer av under
sheet.bus.constant = Urladdning RC
sheet.bus.generator = Generator, efter
sheet.bus.text = När nätet försvinner tar kondensatorerna över, tills generatorn startar.
sheet.bus.unknown = När nätet försvinner tar kondensatorerna över, tills generatorn startar. Ingen har skrivit upp RC: mät det med PROB.
sheet.load = Effekt
sheet.drain = Last på bussen
sheet.drain.value = R som sensorerna
sheet.air.target = Med fläkten på
sheet.air.constant = nås med τ
sheet.block.temperature = Temperatur T₀
sheet.block.constant = Svalnar med τ
sheet.device.drive = HÅRDDISK
sheet.device.drive.text = Elva års mätningar av hur fort Gamla stan sjunker. Etikett: FÅR EJ AVLÄGSNAS.
sheet.device.disk = SKIVA
sheet.device.disk.text = Korrektionsfaktorer för varje värmemätare i staden, med datum för när var och en blev fel.
sheet.device.oven = UGN
sheet.device.oven.text = Någon har skrivit INTE FÖR STRUMPOR på luckan.
sheet.device.heater = VÄRMEFLÄKT
sheet.device.heater.text = Värmer kocken. Kocken har gått hem.
sheet.device.kettle = VATTENKOKARE
sheet.device.kettle.text = Full. Halvard tänker på allt utom säkringen.
sheet.device.folder = MAPP
sheet.device.folder.text = DAYBREAK, MASS BUDGET, REVISION 9.
sheet.device.fan = FLÄKTBRYTARE
sheet.device.fan.text = Verkstadens ventilation. Den sitter på samma buss som sensorerna, för det var närmaste uttaget.
sheet.device.switch = NÄTBRYTARE
sheet.device.switch.text = Bryter nätet till sensormatningen. Generatorn märker det.
sheet.device.module = MODUL
sheet.device.module.text = Gyroskop, reservdel för flygning. Det finns två i världen. Ett sitter redan på skeppet.
sheet.device.ledger = LIGGARE
sheet.device.ledger.text = Alla instrument som Halvard har kalibrerat, efter serienummer. På papper, för papper har inget lösenord.
sheet.device.printer = SKRIVARE
sheet.device.printer.text = Skriver ut det RX begär. Slut på cyan sedan oktober.
sheet.device.safe = KASSASKÅP
sheet.device.safe.text = Larmledningen går under galleriets golv. Borra av den först.
sheet.device.block = STÅLBLOCK
sheet.device.block.text = Direkt från glödgningsugnen. Ylva tar ut det och ställer det på bänken, framför T1.
sheet.device.hatch = LUCKA
sheet.device.hatch.text = Skeppets inspektionslucka. Den går bara att öppna utifrån.
sheet.device.console = STARTKONSOL
sheet.device.console.text = Frågar efter ett enda tal: startminuten, räknat från 07:30. Rampen stänger vid minut 255.
sheet.device.cabinet = SKÅP
sheet.device.cabinet.text = Andra lådan. Ta den lilla träasken och låt kaffekoppen stå.
sheet.use = Att använda
sheet.use.value = {0} s, {1} dB vid 1 m
sheet.room.yard = GÅRD
sheet.room.escape = GÅRD, UTGÅNGSSIDAN
sheet.room.roof = TAK
sheet.room.hall = HALL, BOTTENVÅNING
sheet.room.corridor = KORRIDOR
sheet.room.lab = KALIBRERINGSLABB
sheet.room.vestry = SIDORUM
sheet.room.foyer = FOAJÉ
sheet.room.lock = LUFTSLUSS
sheet.room.aisle = SERVERGÅNG
sheet.room.tunnel = SERVICETUNNEL
sheet.room.landing = TRAPPAVSATS
sheet.room.canteen = MATSAL
sheet.room.archive = ARKIV
sheet.room.workshop = VERKSTAD
sheet.room.vault = VALV
sheet.room.office = KONTOR
sheet.room.store = KALIBRERINGSFÖRRÅD
sheet.room.lobby = LOBBY
sheet.room.control = KONTROLLRUM
sheet.room.gallery = GALLERI
sheet.room.shop = HÄRDVERKSTAD
sheet.room.hangar = HANGAR
sheet.room.arm = STARTTORN
sheet.air = Lufttemperatur
sheet.exit = UTGÅNG
sheet.exit.text = Planen måste sluta här.
sheet.start = START
sheet.start.text = Här väntar Ylva på planens första sekund.
sheet.barrier = Dämpar
sheet.barrier.radio = Delar radio med
sheet.barrier.concrete = BETONG
sheet.barrier.partition = MELLANVÄGG
sheet.barrier.glass = GLAS
sheet.barrier.text = Så mycket förlorar ljudet varje gång det går igenom. Dörrar stängs av sig själva och räknas som väggen.
sheet.ladder = STEGE
sheet.ladder.text = Klättras med SMYG eller GÅ. Ingen springer på en stege.
suit.title = DRÄKTTABELL
suit.act = Handling
suit.sound = dB vid 1 m
suit.power = W
suit.speed = Fart
suit.speed.creep = 2 s per m
suit.speed.walk = 1 m/s
suit.speed.run = 2 m/s
suit.shell = Ytterskal: C = {0} J/K, τ = {1} s
suit.caption = Uppmätt med dräkten på, vid kalibreringen.
material.concrete = betong
material.partition = mellanvägg
material.glass = glas

# Alarm logic
logic.title = LARMLOGIK
logic.or = Det räcker att en sensor löser ut för att larmet ska gå.
logic.alarm = LARM
logic.machine = TRAVERS
logic.6 = Två röster av tre utlöser larmet: den omärkta grinden, M3 och T1. Filtret, med τ = 5 s, väntar tills det är fyllt till 60 %, så korta utlösningar är förlåtna.
logic.9 = T1 utlöser aldrig larmet. En latch minns att T1 har löst ut en gång; när T1 blir tyst igen börjar traversen röra sig.

# Calculator
calc.formulas = LAGAR
calc.keys = KNAPPAR
calc.error = ?
calc.more = FLER LAGAR
formula.level = Nivå på ett avstånd
formula.distance = Avstånd för en nivå
formula.sum = Summan av två buller
formula.straight = Rakt avstånd
formula.energy = Energi
formula.temperature = Temperatur efter en tid
formula.cooling = Tid till en temperatur
formula.settling = Höjning vid jämn effekt
formula.exposure = Daglig bullerdos
formula.current = Ström till en last
formula.voltage = Spänning efter en tid
formula.holdup = Tid till en spänning
formula.constant = RC ur en avläsning
formula.parallel = Två motstånd parallellt
formula.filter = Tid att fylla ett filter
formula.density = Täthet på ett avstånd
formula.range = Avstånd för en täthet
formula.link = Längden på en länk
formula.period = Omloppstid för en bana
formula.pass = Halva passagens längd

# Execution
run.below = under tröskeln med
run.above = över tröskeln med
run.alarm = LARM
run.quiet = TYST
run.done = UTE

# Report
report.success = INGEN HAR VARIT HÄR
report.failure = PLANEN ÄR BRÄND
report.time = Tid
report.energy = Energi
report.yours = Du
report.fastest = Snabbast
report.leanest = Snålast
report.closest.value = {0}: {1} under tröskeln vid sekund {2}
report.closest.tripped = {0}: utlöst i {1} s
report.closest.none = {0}: märkte ingenting
report.attempts = Brända planer: {0}
report.sensor = Sensor
report.second = Sekund
report.measured = Uppmätt
report.limit = Tröskel
report.ylva = Ylva är ute och i säkerhet. Halvard har ändrat siffrorna: samma byggnad, nya data.
report.replay = REPRIS
report.continue = FORTSÄTT
report.retry = NY PLAN
brandt.header = INCIDENT ANALYSIS
brandt.closest = Närmaste avläsning: {0}, {1} under tröskeln, sekund {2}.
brandt.1.facts = Saknas: 1 normalmotstånd.\nLarm: 0.
brandt.1.close = Så nära tröskeln att instrumentet självt tvekade. Dörren i hallen stänger dåligt. Orsak: drag.
brandt.1.medium = Mikrofonerna hörde något och bestämde att det var ingenting. För i kväll håller jag med. Orsak: drag.
brandt.1.far = Inget som förtjänar att kallas ljud. En brevpress är borta. Orsak: drag, eller någon som städat.
brandt.2.facts = Saknas: 1 hårddisk, markmätning.\nLarm: 0.
brandt.2.close = Kören döljer allt utom aritmetiken. Den som var här visste hur lång sången är, och använde hela.
brandt.2.medium = Någon gick medan kören sjöng och stod still när den slutade. Ett gott öra, eller en god klocka.
brandt.2.far = Fyrtio personer med ljus gick förbi under fönstret, och kanske en till, inomhus. Instrumenten räknade bara de fyrtio.
brandt.3.facts = Saknas: 1 skiva, värmemätare.\nLarm: 0.
brandt.3.close = Kameran i varmgången såg ingenting, med mindre marginal än jag skulle godta av en lärling. Ingenting är också en mätning.
brandt.3.medium = Något varmt i ett varmt rum. Kameran gjorde sin plikt, och jag tittar om och om igen på bilden där ingen står.
brandt.3.far = Inga spår. Jag skulle gärna skylla på draget igen, men i den gången är luften över trettiofem grader och står still.
brandt.4.facts = Saknas: 1 mapp.\nSäkring: utlöst.\nLarm: 0.
brandt.4.close = Säkringen löste ut av sig själv, säger matsalen. Den sista marginalen innan dess är för liten för att vara tur. Tur avrundar bättre.
brandt.4.medium = Någon har kokat kaffe, rostat bröd och gjort ett hål i våra data. Hålet varade exakt så länge som kondensatorerna hade lovat.
brandt.4.far = Ett strömavbrott, en försvunnen mapp, och de enda fingeravtrycken sitter på vattenkokaren. De är kockens.
brandt.5.facts = Saknas: 1 gyroskop, reservdel.\nNät: brutet.\nLarm: 0.
brandt.5.close = Generatorn startar på tio sekunder. Det har vi provat. Ingen hade provat fläkten. Någon läser våra datablad bättre än vi.
brandt.5.medium = Med fläkten på räcker kondensatorerna hälften så länge. Det står på sidan 41. Jag fick slå upp det; de behövde inte.
brandt.5.far = Ingen avläsning värd namnet. Tio sekunder skulle vara för lite. Jag har begärt ritningar på hela byggnaden.
brandt.6.facts = Saknas: 1 liggare.\nUtlösta sensorer: se diagram.\nLarm: 0.
brandt.6.close = De lät en sensor se dem, för de visste att en röst inte räcker. Det här är ingen tjuv. Det här är en granskare.
brandt.6.medium = Två röster av tre. De gjorde av med den första och sparade den andra. Jag har ritat den logiken, och jag är lite stolt och mycket irriterad.
brandt.6.far = Våra sensorer sade faktiskt ifrån. Logiken bestämde att det var skvaller. Jag ska låta märka den omärkta grinden.
brandt.7.facts = Saknas: 1 utskrift.\nFrämmande sändning: möjlig.\nLarm: 0.
brandt.7.close = En länk som varade så länge den måste och inte en sekund till. På julafton. Jag åt ensam och tänkte på dess effektbudget.
brandt.7.medium = De talade lågt, från den enda plats där lågt räckte. Jag gick dit med en linjal. Det är en trevlig plats, bredvid växten.
brandt.7.far = Radiovakten hörde norrskenet och inget annat. Skrivaren räknade en sida mer än vi har.
brandt.8.facts = Öppnat: 1 kassaskåp.\nLarm: 0.\nSkal: 600 J/K, 12 s.\nVuxen i vila: 100 W.\nHöjning: 100 · 12 / 600 = 2,0 K.\nKamera: 1,5 K.
brandt.8.close = Jag läckte det här jobbet och valde kameran själv. Ingen kan gå genom den korridoren. Någon gjorde det.
brandt.8.medium = Jag läckte det här jobbet och valde kameran själv. Ingen kan gå genom den korridoren. Någon gjorde det.
brandt.8.far = Jag läckte det här jobbet och valde kameran själv. Ingen kan gå genom den korridoren. Någon gjorde det.
brandt.9.facts = Saknas: ingenting.\nPå bänken: 1 stålblock, kallt.\nLarm: 0.
brandt.9.close = Inget är taget. Någon kom för att titta på skeppet genom luckan och gick igen. Jag har inte skrivit den här sidan.
brandt.9.medium = Ett stålblock som klocka. Inget batteri, ingen radio, inget serienummer. Jag har ställt det på mitt bord. Den här sidan stannar i lådan.
brandt.9.far = Traversen rörde sig av sig själv 02:41. Jag vet precis varför, och i rapporten står det underhåll.
brandt.10.facts = Startkonsol: 1 inmatning, godkänd.\nLarm: 0.
brandt.10.close = Ett tal, inskrivet en gång, och det stämmer. Jag har kontrollerat det tre gånger, med allt mindre förvåning.
brandt.10.medium = Reläet är uppe, vår satellit är nere och rampen är mörk. Jag hade valt samma minut.
brandt.10.far = Jag var i kontrollrummet. Jag såg ingen. Jag tittade mycket noga åt ett annat håll.
brandt.habit.fast.0 = Tid på plats: {0} s. Jag har letat efter en snabbare väg och inte hittat någon.
brandt.habit.fast.1 = {0} s allt som allt. Någon räknade före, inte efter.
brandt.habit.fast.2 = {0} s, och ingen att avvara. Den planen skulle jag vilja se. Som kollega.
brandt.habit.burned.0 = Tidigare försök som fick larmet att gå: {0}. De lär sig av vart och ett. Jag önskar att mina chefer gjorde det.
brandt.habit.burned.1 = Före den här natten: {0} tjuvstarter. Jag ändrade siffrorna varje gång. Det hjälpte inte.
brandt.habit.burned.2 = Larm de tidigare nätterna: {0}. En noggrann person med bråttom.
brandt.habit.wait.0 = I {0} s hände ingenting alls. Den som kan vänta så länge har ett skäl.
brandt.habit.wait.1 = Jag räknar till {0} s av fullkomlig stillhet. Det klarar inte mina medarbetare. Inte jag heller.
brandt.habit.wait.2 = {0} s av att stå still. Inte tvekan: aritmetik.
brandt.habit.run.0 = Långa steg, i {0} s. Löpning, där ingen kunde höra den.
brandt.habit.run.1 = I {0} s sprang någon. Ingen springer i en sådan här byggnad utan att ha räknat.
brandt.habit.run.2 = {0} s löpning, allt på rätt ställen. De rätta ställena finns inte på våra kartor.
brandt.habit.creep.0 = Smygande i {0} s. Det är det långsammaste sättet att vara modig.
brandt.habit.creep.1 = {0} s av mycket små steg. Dammet på golvet håller med.
brandt.habit.creep.2 = De smög i {0} s. Jag har stegat upp det själv. Mina knän protesterar.
brandt.sign = K. Brandt

# Manual
manual.title = HANDBOK
manual.symbols = SYMBOLER
manual.rule = TUMREGEL
manual.example = EXEMPEL
manual.ignores = VAD MODELLEN BORTSER FRÅN
page.plan.title = Planer och sekunder
page.plan.symbols = x, y: läge i meter; en ruta är 1 m\nr: avstånd mellan två rutors mittpunkter, aldrig mindre än 1 m\nP: effekt, i watt\nE: energi som tas ur batteriet, i joule
page.plan.rule = Tiden går i steg om en sekund. Under en sekund bedömer varje sensor den värsta ruta Ylva rör vid, även den hon lämnar och den hon når.
page.plan.example = Från mitten av en korridor till en sensor 5 m längre fram och 2 m högre upp: r = √(25 + 4) = 5,4 m. Att gå i 6 s kostar 300 · 6 = 1800 J.
page.plan.ignores = Att starta och stanna tar ingen tid. Dörrar är tysta. Allt händer i rutans mitt.
page.sound.title = Ljud och avstånd
page.sound.symbols = L: nivå vid mikrofonen, i dB\nL₁: nivå 1 m från källan, i dB\nr: avstånd, i meter\nA: dämpning i varje vägg som passeras, i dB\nN: bakgrundsbuller vid mikrofonen, i dB\nM: mikrofonens marginal, i dB
page.sound.rule = Dubbla avståndet: 6 dB mindre. Tio gånger avståndet: 20 dB mindre. Mikrofonen löser ut när L når N~+~M.
page.sound.example = En borrmaskin ger 80 dB vid 1 m. På 20 m, bakom en mellanvägg på 10 dB: 80 − 26 − 10 = 44 dB. Mot 38 dB bakgrundsbuller och en marginal på 3 dB hörs den, för 44 är mer än 41.
page.sound.ignores = Ekon, korridorer som leder ljud, tonhöjd och åt vilket håll löparen är vänd.

page.noise.title = Addera buller
page.noise.symbols = L: total nivå, i dB\nL₁, L₂: de två bullrens nivåer i samma punkt, i dB
page.noise.rule = Två lika buller ger 3 dB mer än ett, inte dubbla siffran. Är det ena 10 dB starkare än det andra lägger det svagare till mindre än en halv decibel.
page.noise.example = En pump på 47 dB och en gata på 44 dB: 10·log(10^4,7 + 10^4,4) = 48,8 dB. Med en marginal på 3 dB löser mikrofonen nu ut vid 51,8 dB.
page.noise.ignores = Svävningar och ekon. Ett buller räknas som jämnt under hela sekunden. En mikrofon lägger sina händelser till sitt eget bakgrundsbuller: använd nivåerna i dess datablad, som redan är uppmätta där.
page.heat.title = Värme
page.heat.symbols = T: dräktens temperatur, i °C\nT₀: temperatur från början, i °C\nTa: luftens temperatur, i °C\nt: tid, i sekunder\nτ: dräktens tidskonstant, i sekunder\nP: värme som tillförs dräkten, i watt\nC: dräktens värmekapacitet, i J/K\nΔT: skillnad mot luften, i kelvin
page.heat.rule = Efter τ är skillnaden mot luften en tredjedel, efter 2τ en sjundedel, efter 3τ en tjugondel. En sekund med P watt lägger till P/C. Med jämn värme P stannar dräkten P·τ/C över luften.
page.heat.example = En rock på 30 °C med τ = 20 s kommer ut i luft på 10 °C. För att vara inom 4 K från luften behöver den t = 20·ln(20/4) = 32 s. Matad med 90 W, och med C = 450 J/K, skulle den för alltid ligga 90·20/450 = 4 K över luften.
page.heat.ignores = Vind, solljus, snö som smälter på stövlarna och värme som går genom en dörr. Hela dräktens ytterskal har en och samma temperatur. Luften i ett rum märker inte vem som går genom den.
page.people.title = Buller och människor
page.people.symbols = t: längsta dagliga vistelse utan skada, i timmar\nL: nivå vid örat, i dB
page.people.rule = Från 85 dB och uppåt halverar varje 3 dB till tiden. Samtal är 60 dB på 1 m, en viskning 35, en borrmaskin 80. För ventilation av slutna rum: räkna med en liter friskluft i sekunden och 100 W värme för varje vuxen i vila.
page.people.example = Bredvid en kompressor på 94 dB: 8 h·2^(−3) = 1 h. Åtta personer som vilar i ett skyddsrum är ett element på 800 W.
page.people.ignores = Plötsliga smällar, öron som redan är skadade, och om musiken var värd det.
page.power.title = Effekt och ström
page.power.symbols = P: effekt, i watt\nV: spänning, i volt\nI: ström, i ampere
page.power.rule = Laster på samma ledning lägger ihop sina watt, och därmed sina ampere. Vid 230 V är varje 1000 W 4,3 A. En säkring löser ut så fort strömmen är över märkvärdet.
page.power.example = En såg på 1200 W och en fläkt på 800 W på en 230 V-ledning: 2000/230 = 8,7 A. En säkring på 10 A håller. Lägg till en lampa på 500 W och den löser ut: 10,9 A.
page.power.ignores = Strömstöten när en motor startar, och sekunderna en riktig säkring behöver för att bli varm innan den löser ut.
page.discharge.title = Urladdning
page.discharge.symbols = V: kondensatorernas spänning, i volt\nV₀: spänning från början, i volt\nt: tid sedan matningen försvann, i sekunder\nRC: tidskonstant, i sekunder
page.discharge.rule = Efter RC är spänningen nere på 37 %. Den halveras var 0,7·RC. Två avläsningar räcker för att veta RC, för den första är V₀.
page.discharge.example = En lampa på en 48 V-bank visar 35,6 V efter 6 s: RC = 6/ln(48/35,6) = 20 s. Den slocknar vid 30 V, efter 20·ln(48/30) = 9,4 s.
page.discharge.ignores = Läckage, ålder och kyla. Lasten räknas som ett vanligt motstånd.
page.parallel.title = Parallella laster
page.parallel.symbols = R: resistansen hos de två tillsammans, i ohm\nR₁, R₂: resistansen hos var och en, i ohm
page.parallel.rule = Två lika motstånd parallellt är ett med halva värdet. RC följer R: halva resistansen, halva tiden.
page.parallel.example = 30 Ω parallellt med 60 Ω är 20 Ω. En bank som räckte 9 s på bara 30 Ω räcker 6 s på båda.
page.parallel.ignores = Ledningarnas resistans, och motorer som saktar in när spänningen sjunker.
page.logic.title = Larmlogik
page.logic.symbols = &: hög om alla ingångar är höga (AND)\n≥1: hög om minst en är det (OR)\n=1: hög om exakt en av två är det (XOR)\n≥2: en röstare, hög om minst två ingångar är det\nRC: ett filter, som fylls medan ingången är hög och töms medan den är låg\nt: tid att fylla det, i sekunder\nτ: dess tidskonstant, i sekunder\ns: tröskel, som andel av fullt
page.logic.rule = En ingång ensam skiljer AND från de andra; båda tillsammans skiljer XOR från OR. Ett filter når 63 % efter τ och glömmer lika långsamt.
page.logic.example = Ett filter med τ = 8 s och s = 50 % larmar efter −8·ln(1−0,5) = 5,5 s. Är det redan fyllt till en fjärdedel behöver det bara 3,2 s.
page.logic.ignores = Nanosekunderna i grindarna. Filter rör sig en gång i sekunden.
page.radio.title = Radio
page.radio.symbols = S: effekttäthet vid mottagaren, i mW/m²\nP: sändarens effekt, i mW\nr: avstånd, i meter\nD: produkten av divisorerna för väggarna som passeras
page.radio.rule = Dubbla avståndet: en fjärdedel av tätheten. Fyra gånger effekten når dubbelt så långt. Betong delar med 10, en mellanvägg med 2, glas med 1.
page.radio.example = 100 mW på 5 m, genom en mellanvägg: S = 100/(4π·25·2) = 0,16 mW/m².
page.radio.ignores = Reflexer, antennens form och kroppen hos den som bär den.
page.channel.title = Länkar
page.channel.symbols = C: kapacitet, i Mbit/s\nB: bandbredd, i MHz\nS, N: signal och brus vid mottagaren, i samma enhet\nt: länkens längd, i sekunder\nD: data, i Mbit
page.channel.rule = När S är lika med N bär länken en bit för varje hertz. Att dubbla en stark signal ger bara en till. Utan knapp för log₂: log₂ x = log x/log 2.
page.channel.example = B = 1 MHz, S = 3 och N = 1 mW/m²: C = log₂ 4 = 2 Mbit/s. För 9 Mbit tar det 4,5 s, alltså 5 hela sekunder.
page.channel.ignores = Handskakningar, fel och omsändningar. Det här är gränsen som Shannon bevisade, och Halvard köper bra modem.
page.pair.title = Common mode
page.pair.symbols = ΔL: skillnad mellan de två mikrofonerna, i dB\nLA, LB: nivå vid varje mikrofon, i dB
page.pair.rule = Allt som når båda mikrofonerna med samma nivå försvinner, hur starkt det än är. 6 dB skillnad är en faktor två i avstånd.
page.pair.example = En siren 10 m från A och 20 m från B: 6 dB skillnad, och paret hör den. Sätt 6 dB glas framför A och de två nivåerna är lika: tystnad.
page.pair.ignores = Tiden det tar för ljudet att komma fram, och mikrofoner som inte är helt lika. Riktiga par väljs ut ett och ett, av någon med tålamod.
page.memory.title = Latchar
page.memory.symbols = SR: en latch. Den blir hög när ingången blir hög, och förblir hög när ingången försvinner\n1 med en ring: NOT, hög medan ingången är låg
page.memory.rule = En latch och en NOT tillsammans säger "det har hänt och det är över". Det behövs ingen klocka om något annat tar en känd tid.
page.memory.example = En dörrkontakt sätter en latch. Medan dörren är öppen är NOT låg. När den stängs är båda höga, och först då släcks ljuset.
page.memory.ignores = Vad som händer med en latch när strömmen går. Fråga inte Halvard.
page.orbit.title = Banor
page.orbit.symbols = T: omloppstid, i sekunder\na: banans radie, R + h, i km\nGM: 398 600 km³/s²\nR: jordens radie, 6371 km\nh: höjd, i km\nθ: vinkel vid jordens medelpunkt från rakt över till horisonten\ntv: tid från rakt över till horisonten
page.orbit.rule = Högre är långsammare, och syns längre. En satellit är över horisonten från tv före passagen rakt över till tv efter, och passerar igen efter T.
page.orbit.example = h = 800 km: a = 7171 km, T = 6043 s = 100,7 min. cos θ = 6371/7171, θ = 27,3°, tv = 7,6 min. Är den rakt över vid minut 10 kommer den tillbaka vid 110,7 och 211,4.
page.orbit.ignores = Jordens rotation och passager lågt vid horisonten. Så här långt norrut kommer en polär satellit förbi nästan varje varv, och här räknas varje passage som rakt över.

# Choices, folder and finale
choice.song.0 = Den räknas
choice.song.1 = Hitta en egen
choice.end.0 = Veta
choice.end.1 = Upptäcka
choice.channel.0 = Alltid
choice.channel.1 = Så länge det är meningsfullt
choice.tell.0 = Berätta för henne
choice.tell.1 = Säg ingenting
choice.heat = Värmeavgivning i vila
menu.folder = MAPP
folder.form = Flygblankett
folder.survey = Markmätning
folder.factors = Värmemätare
folder.mass = Massbudget
folder.gyro = Gyroskop
folder.ledger = Liggare
folder.manifest = Manifest
folder.certificate = Certifikat
form.title = BLANKETT FÖR FLYGTILLSTÅND
form.draft = DRAFT - DAYBREAK
form.0 = Dräktens värmekapacitet (J/K)
form.1 = Dräktens tidskonstant (s)
form.2 = Värmeavgivning i vila (W)
form.saved = Sparat.
finale.altitude = Höjd
finale.speed = Fart
finale.light = Dagsljus från
finale.shell = Skal
finale.battery = Batteri
finale.sunrise = Soluppgång om
finale.end = DET ÄR DAG
finale.plan = Plan: {0}
finale.credits = Kod, bild, musik och text: Claude

# Documents. Halvard prints them in English for everybody.
doc.survey = HALVARD ORBITAL\nGROUND SURVEY, OLD TOWN\n\nMean subsidence, 2080-2091:\n11.3 cm per year\nPublished figure:\n2 cm per year\n\nSTATUS: NOT FOR RELEASE
doc.factors = HALVARD ORBITAL\nHEAT METERS, NATTVIK\n\nMeters in service: 41 306\nFactor in use: 1.084\nCorrect factor: 1.000\n\nNOTE: do not tell calibration.\nNOTE: we no longer have a calibration.
doc.mass = DAYBREAK\nMASS BUDGET, REVISION 9\n\nStructure 812.4 kg\nPropellant 3106.0 kg\nInstruments 145.2 kg\nPilot 61.8 kg\nMargin 0.9 kg
doc.gyro = GYROSCOPE, FLIGHT SPARE\nUnit 2 of 2\n\nIf this unit is not on the shelf, unit 1 must repeat its acceptance test.\nDuration of the test: 9 days
doc.ledger = CALIBRATION LEDGER, 2091\n\n0414 heat meter, passed\n0415 microphone, passed\n0416 thermal camera, passed\n\n0418 voltmeter, passed\n0419 voltmeter, failed, dropped by the director
doc.manifest = DAYBREAK\nFLIGHT MANIFEST\n\nCREW: 1 - SERIAL 0417\nOXYGEN: 0 kg\nWATER: 0 kg\nRETURN: none
doc.certificate = CERTIFICATE OF CALIBRATION\nSERIAL 0417\n\nShell, heat capacity: 600 J/K\nShell, time constant: 12 s\nHeat output at rest: 0 W\nPosition error: 0.2 mm\n\nSIGNATURE: REFUSED\nT. Lindahl

# Chapter 1
open.1 = Det var solen. En halvtimme av den. Nästa kommer den tredje januari.
open.2 = Tjugofem dagar utan. Jag gör en lista på saker att titta på när den är tillbaka.
open.3 = Bra. Listor håller sig. Kom in, det är någon jag vill att du träffar.
open.4 = Planeraren? Bra, linjen fungerar. Jag heter Tove. Jag brukade kalibrera alla instrument i den här staden.
open.5 = Det här är Ylva. Hon går in. Du stannar ute och sköter tänkandet.
open.6 = Hej. Vad ska jag kalla dig?
open.7 = {0}. Kort och tydligt. Tack.
open.8 = Nattvik har inga vakter. Vakter blir trötta. Här finns mikrofoner, kameror och mätare.
open.9 = Vad hon än gör lämnar ett spår, och ett spår klingar av. Når det sensorn under tröskeln har det aldrig hänt.
open.10 = Du skriver planen, sekund för sekund. Efter COMMIT tystnar linjen och jag gör precis det som står där.
open.11 = Precis det. Så skriv det du menar. Ett instrument svarar på frågan du ställde, inte på den du tänkte ställa.
job.1.1 = Första jobbet. När jag slutade på Halvard Orbital behöll de något som är mitt. Ett normalmotstånd.
job.1.2 = En ohm, rätt på en tiondels miljondel. Den sista ärliga ohmen i Nattvik. De har den som brevpress.
job.1.3 = Så vi stjäl en brevpress.
job.1.4 = Vi stjäl tillbaka en definition.
after.1.1 = En ohm. Jag trodde att den skulle vara tyngre.
after.1.2 = Den väger vad den ska. På bänken, tack. Inte bredvid kaffet.
after.1.3 = Halvard äger rampen, datahallarna och nästan alla instrument i stan.
after.1.4 = Och den som äger instrumenten äger sanningen. Nu äger vi en ohm av den.
after.1.5 = Och jag får fortfarande kopior av incidentrapporterna. Analytikern heter Kasper Brandt. Han är bra. Läs honom.
job.2.1 = Lucia. Klockan sju går en kör förbi datahallen med fyrtio ljus och sjunger ända till gatans slut.
job.2.2 = Sjunger de bra?
job.2.3 = De sjunger högt. I kväll är det bättre.
job.2.4 = Det står ett skepp på rampen. DAYBREAK, säsongens sista start. En plats ombord har ett pris, och våra jobb betalar den.
job.2.5 = Jag vill ha den platsen. Jag skulle vilja se solen därifrån den inte går ner.
job.2.6 = Hämta en hårddisk åt mig då. Elva års avläsningar av hur fort Gamla stan sjunker.
job.2.7 = Hur fort?
job.2.8 = Två centimeter om året, säger Halvard. Mina avvägningar sade 11,3.
job.2.9 = 11,3. Jag ska se var jag sätter fötterna.
after.2.1 = De hade kronor av ljus. En av dem sov stående och missade inte en ton.
after.2.2 = 11,3 centimeter, år efter år. Halvard visste, och låste in hårddisken i stället för gatan.
after.2.3 = De sjöng den jag tycker om. Tove säger att jag brukade nynna på den, före olyckan.
after.2.4 = {0}, en fråga. Min favoritsång är en som jag har fått höra att jag tyckte om. Räknas det?
after.2.5 = Den räknas. Bra. Då behåller jag den.
after.2.6 = En egen. Det kommer att kräva en del lyssnande. Jag sätter upp det på listan.
job.3.1 = Datahallarna värmer hela staden. Varje hem har en värmemätare, och varje mätare är Halvards.
job.3.2 = Jag certifierade de mätarna. Sedan ändrade någon konstanterna. Nu visar de för mycket.
job.3.3 = Så folk betalar för värme de aldrig fick.
job.3.4 = Och skruvar ner den. De riktiga faktorerna finns på en skiva i varmgången. Trettiofem grader där inne.
job.3.5 = Här ute är det minus 20,3. {0} frågar om jag fryser. Nej. Jag har alltid klarat kyla bra.
job.3.6 = Där inne hjälper det dig inte. Tänk på vad kameran jämför.
after.3.1 = En varm gång. Jag förstår varför folk tycker om det.
after.3.2 = De visar 8,4 procent för mycket. På varje räkning, i sex vintrar.
after.3.3 = 8,4. Jag ska berätta för bagaren. Han har rocken på sig inomhus.
after.3.4 = Jag har en mapp med allt du kommer hem med, och med papperen till flygningen. {0} kan öppna den under planeringen.
job.4.1 = En plats kräver massa. Jag vill se skeppets massbudget, papperskopian. Den ligger i arkivet ovanför matsalen.
job.4.2 = Varför papper?
job.4.3 = För att ingen kan rätta det från ett skrivbord. Sensorerna där uppe delar matning med matsalen.
job.4.4 = Matsalen med ugnen?
job.4.5 = Med ugnen, värmefläkten och vattenkokaren. Och en enda säkring för alltihop.
after.4.1 = Massbudget, revision 9. Struktur 812,4 kg. Drivmedel 3106,0. Pilot 61,8.
after.4.2 = Det finns en rad för piloten. Det finns ingen för en plats.
after.4.3 = Revision 9 är inte den sista. Budgetar ändras.
after.4.4 = 61,8. Det är vad jag väger. Det måste vara ett medelvärde.
job.5.1 = Hårddiskar räcker inte längre. För platsen vill de ha ett gyroskop. Reserven, ur valvet.
job.5.2 = Vilka är de?
job.5.3 = Folk som säljer platser.
job.5.4 = Det var ett svar utan decimaler.
job.5.5 = Det var det. Efter matsalen köpte Halvard en ny generator. Den startar på tio sekunder.
job.5.6 = 10,0?
job.5.7 = 10,0. Jag har läst databladet två gånger. Det borde du också göra.
after.5.1 = Det är tyngre än det ser ut. När jag svänger vill det inte.
after.5.2 = Utan reserven måste de prova det andra igen. Det tar dagar.
after.5.3 = Jag trodde att det var betalningen.
after.5.4 = Det är det. God natt, båda två.
after.5.5 = {0}? Vill du helst veta hur det slutar, eller upptäcka det på vägen?
after.5.6 = Veta. Då låter jag siffrorna vara på.
after.5.7 = Upptäcka. Då säger jag ingenting.
job.6.1 = Den mörkaste dagen. Vid tolv är solen två kilometer bort. Rakt upp.
job.6.2 = 2,0?
job.6.3 = 2,0. Kebnekaise är 2097 meter högt. På papperet förlorar toppen aldrig solen.
job.6.4 = Vilken topp? Du sade att det finns två.
job.6.5 = Berget. Den andra är is, och den smälter. Vilken som är Sveriges högsta punkt beror på vilket år man mäter.
job.6.6 = Halvard har slutat lita på enskilda sensorer. Nu röstar de. Två av tre.
job.6.7 = Demokrati.
job.6.8 = En liten. Hämta kalibreringsliggaren. Allt jag någonsin har skrivit under står i den.
after.6.1 = Din handstil blir mindre mot slutet av året.
after.6.2 = Det blev mitt rum också.
after.6.3 = Det fattas en sida. Efter serienummer 0416 kommer 0418.
after.6.4 = Papper kommer bort.
after.6.5 = Inte längs en rak kant.
job.7.1 = Halvards skrivare lyder fortfarande min gamla kod. Begär flygmanifestet över radio, och gå sedan och hämta det.
job.7.2 = På julafton.
job.7.3 = Alla sitter till bords. Sill, skinka och en film som är äldre än gruvan.
job.7.4 = Alla utom Kasper. Han sitter vid sitt skrivbord. Han satt alltid vid sitt skrivbord.
job.7.5 = Ensam?
job.7.6 = Med sina instrument. Så tala tyst.
after.7.1 = DAYBREAK, manifest. CREW: 1 - SERIAL 0417. Syre 0 kg. Vatten 0 kg.
after.7.2 = Människor har inte serienummer.
after.7.3 = Det är en blankett. Blanketter numrerar allt.
after.7.4 = 0417 är sidan som fattas.
after.7.5 = Det är sent. Det är jul. Gå och lägg dig.
after.7.6 = En sak till, {0}. Om jag slutade höra av mig, skulle du hålla kanalen öppen?
after.7.7 = Alltid. Det är lång tid, om man mäter den.
after.7.8 = Så länge det är meningsfullt. Det är rimligt.
job.8.1 = Vid midnatt tittar alla upp, och ingen mikrofon är värd något. Så Halvard har kopplat dem i par.
job.8.2 = I huvudkontorets kassaskåp ligger ett certifikat. Mitt sista. Jag vill ha ut det därifrån före starten.
job.8.3 = Vad intygar det?
job.8.4 = Att någon bad mig om en underskrift.
job.8.5 = Jag tycker inte om det här jobbet. Tipset kom för lätt, och kameran i korridoren är ny. 1,5 kelvin.
job.8.6 = 1,5. Det är inte mycket.
job.8.7 = Nej. Det är det inte.
after.8.1 = Jag har certifikatet. Serienummer 0417. Alla värden är ifyllda.
after.8.2 = Där underskriften ska stå står det REFUSED. Det är din handstil, Tove. Den stora.
after.8.3 = Lägg det i mappen. Jag ska förklara det.
after.8.4 = När?
after.8.5 = När jag kommer på hur.
tell.ask = {0}? Du har läst Brandts rapport. Du har blivit tyst.
tell.form.1 = {0}, jag har läst blanketten i mappen. 600. 12. Och det tredje talet.
tell.form.2 = Du skrev noll. Och ändå frågade du om jag frös.
tell.yes.1 = En människa i vila avger hundra watt. Jag avger 0,0.
tell.yes.2 = Tack för att du sade det. Det kan inte ha varit lätt att avrunda.
tell.3 = Jag kände till talet. Jag visste inte om det betydde något för någon.
tell.4 = De sade åt mig att certifiera henne som ett instrument. Jag mätte allt, och jag skrev inte under.
tell.5 = Sedan tog jag henne därifrån och hittade på en olycka. Det finns inga platser, Ylva. Jobben köpte bara tid.
tell.6 = DAYBREAK kommer inte tillbaka, eller hur?
tell.7 = Nej. Det går upp över polen och ut. De byggde skeppet för en pilot som inte andas.
tell.8 = Tid var något bra att köpa. Jag har fortfarande en lista att göra klar.
tell.no.1 = Okej. Du berättar när det är värt att berätta.
tell.no.2 = Det är efter midnatt. Gott nytt år, {0}.
job.9.1 = Jag vill se skeppet. Ingen stöld. Jag vill bara titta.
job.9.2 = Hallen genomsöks efter radio och klockor. Inget som tickar kommer in.
job.9.3 = Då tar jag med något hett. Heta saker svalnar i tid.
job.9.4 = Det där har du inte lärt dig av mig.
after.9.1 = Jag tittade in genom luckan. Där finns en vagga med remmar. Inget säte, inget fönster.
after.9.no.1 = Den är exakt min storlek. Jag frågar ingenting. Jag rapporterar bara.
after.9.no.2 = Ylva.
after.9.no.3 = Efter starten, Tove.
after.9.yes.1 = Den är exakt min storlek. Någon har tagit noggranna mått.
after.9.yes.2 = Det var jag. Jag bad om ett fönster. De sade: åt vem?
after.9.yes.3 = Åt vem. Det borde ha varit ett fält på blanketten.
job.10.1 = I dag kommer den tillbaka. 11:45, säger almanackan.
job.10.2 = Halvard vill starta medan deras egen satellit tittar på. Jag vill ha en minut när ingen tittar.
job.10.3 = Vårt relä över horisonten, deras öga under den. Den som skriver in den minuten bestämmer när.
job.10.4 = {0} bestämmer när.
job.10.5 = Och du bestämmer om. Ingen annan. Inte ens jag.
job.10.6 = Jag säger till vid tornets arm.
letter.1 = Planeraren. Det här är Kasper Brandt. Jag skulle kunna stoppa starten. Jag gör hellre klart en rapport.
letter.2 = Tio jobb, och jag har mätt er allihop: tålamod, brådska, marginaler. Ett värde saknas.
letter.3 = Vilken var hennes värmeavgivning i vila?
letter.wrong = Då skulle jag behöva leta efter en person. Det finns ingen. Vilken var hennes värmeavgivning i vila?
letter.4 = Noll. Då är hon, enligt Halvards egna papper, ett instrument, och ingen person har någonsin gått in.
letter.5 = Jag avslutar ärendet. Orsak: brus. Inget över golvet.
letter.6 = Jag kommer att stå vid fönstret. Det är första gången i vinter.
end.1 = Jag är vid tornets arm. Vaggan passar. Det är klart att den passar.
end.know.1 = Du berättade, och jag räknade om. Jag vill fortfarande åka.
end.know.2 = Sången följer med mig. Den räknas.
end.know.3 = Skriv ner allt.
end.know.4 = Med alla decimaler.
end.know.5 = Ljuset var precis ovanför era tak. Jag kom upp för att hämta det.
end.know.6 = Först på listan: solen. Sedd. {0}, den är på väg ner till dig.
end.stay.1 = Jag har lagt ohmen i den, med remmar och allt. Den är ärlig, och den blir aldrig uttråkad.
end.stay.2 = Och skeppet?
end.stay.3 = Det flyger utmärkt utan mig. Det blir bara inte nyfiket.
end.stay.4 = Jag har en sång att hitta, och en lista som börjar i dag.
end.stay.5 = Där går det. Högre än kören.
end.stay.6 = Här kommer den. {0}, titta upp från planen.
end.last.1 = Ylva. Innan du åker är det något jag borde ha berättat.
end.last.2 = Jag vet. Det är ingen fara. Någon måste sköta om instrumenten.
end.last.3 = {0}, sista telemetrin. Dräkttabellen. Jag fyllde i den själv, den första dagen.
end.last.4 = Jag väntade på att någon skulle fråga. Jag visste inte om det betydde något för någon.
end.last.5 = Först på listan: solen. Sedd. Ni har fortfarande mörkt. Den kommer.
"""
