// SPDX-License-Identifier: MIT
//
// NOISE FLOOR - Italian texts.
//
// This is the only file of the project that is not in English. It has the same keys and the same
// placeholders as English.kt, where the format is described.
//
// Conventions
//   - The text is rewritten, not translated word for word.
//   - The planner is the player: no word may give them a gender.
//   - Technical terms stay in English unless Italian technicians really use an Italian word.
//   - Documents printed by the company keep their English headings.
//   - Decimal commas inside the texts are written by hand; computed numbers get them from the game.
//
// Reading further spoils the story.

package io.github.gaab7564.noisefloor.core.text

internal const val ITALIAN_TABLE = """
# Title and menus
title.new = NUOVA PARTITA
title.continue = CONTINUA
title.settings = IMPOSTAZIONI
title.tagline = resta sotto
title.overwrite = La partita in corso andrà persa.
title.overwrite.yes = RICOMINCIA
common.back = INDIETRO
common.cancel = ANNULLA
common.close = CHIUDI
common.done = FATTO
common.ok = OK
common.next = AVANTI

settings.title = IMPOSTAZIONI
settings.language = Lingua
settings.music = Musica
settings.effects = Effetti
settings.textSpeed = Velocità del testo
settings.calm = Riduci gli effetti visivi
settings.on = SÌ
settings.off = NO

menu.title = PAUSA
menu.hint = AIUTO
menu.logic = LOGICA D'ALLARME
menu.clear = CANCELLA IL PIANO
menu.settings = IMPOSTAZIONI
menu.quit = TITOLO

hint.title = AIUTI
hint.none = Tre aiuti: una domanda, la legge da usare e come impostare il calcolo. Mai i numeri.
hint.next = MOSTRA L'AIUTO {0} DI {1}

# Units and places
unit.position = x {0} m, y {1} m
date.1 = 8 DICEMBRE 2091
place.lake = LAGO DI NATTVIK\n68° N
place.workshop = OFFICINA DI TOVE\nCITTÀ VECCHIA

# Story controls
story.skip = SALTA
story.log = LOG
story.log.title = CHE COSA È STATO DETTO
story.callsign = IL TUO NOMINATIVO
story.callsign.default = CONTROL
keyboard.space = SPAZIO
speaker.ylva = YLVA
speaker.tove = TOVE

# Mission 1
briefing.time = TEMPO LIMITE
briefing.battery = BATTERIA
briefing.plan = PIANO
mission.1.title = L'ULTIMO OHM ONESTO
mission.1.where = Laboratorio di taratura Halvard, 22:40
mission.1.goal = Prendi il resistore dall'armadietto al piano di sopra ed esci dal cortile di destra.
mission.1.time = Le luci del cortile restano spente per {0} s.
mission.1.battery = La tuta ha {0} kJ di carica.
mission.1.hint.1 = Da quale distanza ogni microfono sente ogni andatura?
mission.1.hint.2 = Il suono cala con la distanza e a ogni parete che attraversa. La legge è nel manuale, alla pagina sul suono. Un microfono scatta a N~+~M.
mission.1.hint.3 = Per ogni microfono poni L₁ − 20·log r − A uguale a N~+~M e ricava r. Ottieni un raggio per ogni andatura: disegnalo con il compasso. Poi passo felpato solo dove serve, passo normale dove si può, e di corsa dove nessuno sente, perché correre fa recuperare tempo.

# Planning screen
tool.inspect = ESAMINA
tool.suit = TUTA
tool.ruler = RIGHELLO
tool.compass = COMPASSO
tool.calculator = CALC
tool.note = NOTA
tool.manual = MANUALE
tool.menu = MENU
act.creep = FELPATO
act.walk = PASSO
act.run = CORSA
act.wait = ATTESA
act.use = USA
act.drill = TRAPANO
act.heat = SCALDA
act.transmit = INVIA
plan.undo = ANNULLA
plan.redo = RIPETI
plan.delete = ELIMINA
plan.insert = + DOPO
plan.commit = COMMIT
read.silent = silenzio
status.step.go = {0} fino a {1}, {2}: {3} s
status.step.hold = {0} per {1} s
status.step.use = {0}: {1}, {2} s
status.nothing = Qui non c'è niente da usare.
status.nowhere = Da qui non ci si arriva.
status.issue.objective = Il piano non prende quello per cui siamo qui.
status.issue.exit = Il piano non finisce all'uscita.
status.issue.time = Troppo lungo: {0} s su {1}.
status.issue.battery = Batteria insufficiente: {0} kJ su {1}.
status.issue.device = In questo punto del piano non c'è niente da usare.
status.issue.locked = Non si può ancora usare.
status.issue.route = Un passaggio non è raggiungibile.
status.ready = Il piano è completo. Tieni premuto COMMIT.
status.tooLong = Un piano non può superare {0} s.
status.inspect = Tocca un sensore, una parete, una stanza o un oggetto.
status.ruler.first = Tocca il primo punto.
status.ruler.second = Tocca il secondo punto.
status.compass = Tocca il centro, poi regola il raggio.
status.note = Tocca la mappa o la linea del tempo per scrivere una nota.
status.marker = Nota al secondo {0}
coach.inspect = Comincia da ESAMINA, poi tocca un microfono.
coach.manual = La legge è nel MANUALE. TUTA dice quanto rumore fa ogni andatura.
coach.move = Scegli un'andatura, poi tocca dove deve andare Ylva.
coach.use = Portala all'armadietto e premi USA.
coach.exit = Adesso l'uscita, nel cortile di destra.
ruler.result = {0} m, Δx {1}, Δy {2}
ruler.clear = niente in mezzo
ruler.through = attraverso {0}
compass.radius = r = {0} m
compass.paste = r = LAST
note.title = NOTA
exit.label = USCITA
start.label = INIZIO

# Data sheets
sheet.microphone = MICROFONO {0}
sheet.position = Posizione
sheet.noise = Rumore ambientale N
sheet.margin = Margine M
sheet.trips = Scatta quando
sheet.trips.sound = L ≥ N~+~M
sheet.microphone.text = Confronta ogni suono con il rumore che ha intorno. Sotto N~+~M sente solo l'edificio.
sheet.device.cabinet = ARMADIETTO
sheet.device.cabinet.text = Secondo cassetto. Prendi la scatolina di legno e lascia la tazza del caffè.
sheet.use = Per usarlo
sheet.use.value = {0} s, {1} dB a 1 m
sheet.room.yard = CORTILE
sheet.room.escape = CORTILE, LATO USCITA
sheet.room.roof = TETTO
sheet.room.hall = ATRIO AL PIANO TERRA
sheet.room.corridor = CORRIDOIO
sheet.room.lab = LABORATORIO DI TARATURA
sheet.air = Temperatura dell'aria
sheet.exit = USCITA
sheet.exit.text = Il piano deve finire qui.
sheet.start = INIZIO
sheet.start.text = Ylva aspetta qui il primo secondo del piano.
sheet.barrier = Toglie
sheet.barrier.concrete = CEMENTO
sheet.barrier.partition = TRAMEZZO
sheet.barrier.glass = VETRO
sheet.barrier.text = Il suono perde questi dB ogni volta che la attraversa. Le porte si chiudono da sole e contano come la parete.
sheet.ladder = SCALA
sheet.ladder.text = Si sale con passo FELPATO o PASSO normale. Su una scala non si corre.
suit.title = TABELLA DELLA TUTA
suit.act = Azione
suit.sound = dB a 1 m
suit.power = W
suit.speed = Velocità
suit.speed.creep = 2 s per m
suit.speed.walk = 1 m/s
suit.speed.run = 2 m/s
suit.caption = Valori misurati con la tuta indossata, durante la calibrazione.
material.concrete = cemento
material.partition = tramezzo
material.glass = vetro

# Alarm logic
logic.title = LOGICA D'ALLARME
logic.or = Basta un sensore che scatta per far suonare l'allarme.
logic.alarm = ALLARME

# Calculator
calc.formulas = LEGGI
calc.keys = TASTI
calc.error = ?
formula.level = Livello a una distanza
formula.distance = Distanza per un livello
formula.sum = Somma di due rumori
formula.straight = Distanza in linea retta
formula.energy = Energia

# Execution
run.below = sotto soglia di
run.above = sopra soglia di
run.alarm = ALLARME
run.quiet = SILENZIO
run.done = FUORI

# Report
report.success = QUI NON C'È STATO NESSUNO
report.failure = IL PIANO È BRUCIATO
report.time = Tempo
report.energy = Energia
report.yours = Tu
report.fastest = Più rapido
report.leanest = Più sobrio
report.closest.value = {0}: {1} dB sotto la soglia al secondo {2}
report.closest.none = {0}: non ha sentito niente
report.attempts = Piani bruciati: {0}
report.sensor = Sensore
report.second = Secondo
report.measured = Misurato
report.limit = Soglia
report.ylva = Ylva è fuori, sana e salva. Halvard ha cambiato i numeri: stesso edificio, dati nuovi.
report.replay = RIVEDI
report.continue = CONTINUA
report.retry = NUOVO PIANO
brandt.header = INCIDENT ANALYSIS
brandt.1.facts = Manca: 1 resistore campione.\nAllarmi: 0.\nLettura più vicina: {0}, {1} dB sotto la soglia, secondo {2}.
brandt.1.close = Così vicino alla soglia che anche lo strumento ha esitato. La porta dell'atrio chiude male. Causa: uno spiffero.
brandt.1.medium = I microfoni hanno sentito qualcosa e hanno deciso che non era niente. Per stasera sono d'accordo. Causa: uno spiffero.
brandt.1.far = Niente che meriti il nome di suono. È sparito un fermacarte. Causa: uno spiffero, o qualcuno ha riordinato.
brandt.sign = K. Brandt

# Manual
manual.title = MANUALE
manual.symbols = SIMBOLI
manual.rule = REGOLA PRATICA
manual.example = ESEMPIO
manual.ignores = CHE COSA IGNORA IL MODELLO
page.plan.title = Piani e secondi
page.plan.symbols = x, y: posizione in metri; una cella è 1 m\nr: distanza tra i centri di due celle, mai meno di 1 m\nP: potenza, in watt\nE: energia presa dalla batteria, in joule
page.plan.rule = Il tempo va avanti di un secondo alla volta. In ogni secondo ciascun sensore giudica la cella peggiore tra quelle toccate da Ylva, comprese quella che lascia e quella in cui arriva.
page.plan.example = Dal centro di un corridoio a un sensore 5 m più avanti e 2 m più in alto: r = √(25 + 4) = 5,4 m. Camminare per 6 s costa 300 · 6 = 1800 J.
page.plan.ignores = Partire e fermarsi non richiede tempo. Le porte non fanno rumore. Tutto succede al centro di una cella.
page.sound.title = Suono e distanza
page.sound.symbols = L: livello al microfono, in dB\nL₁: livello a 1 m dalla sorgente, in dB\nr: distanza, in metri\nA: perdita di ogni parete attraversata, in dB\nN: rumore ambientale al microfono, in dB\nM: margine del microfono, in dB
page.sound.rule = A distanza doppia, 6 dB in meno. A distanza dieci volte maggiore, 20 dB in meno. Il microfono scatta quando L arriva a N~+~M.
page.sound.example = Un trapano fa 80 dB a 1 m. A 20 m, dietro un tramezzo da 10 dB: 80 − 26 − 10 = 44 dB. Con 38 dB di rumore ambientale e un margine di 3 dB si sente, perché 44 è più di 41.
page.sound.ignores = L'eco, i corridoi che portano il suono, le frequenze e la direzione in cui guarda la runner.

# Preview
preview.title = FINE DELL'ANTEPRIMA
preview.text = Gli altri lavori sono ancora in preparazione. Grazie per il silenzio.

# Chapter 1
open.1 = Quello era il sole. Mezz'ora in tutto. Il prossimo è il tre gennaio.
open.2 = Venticinque giorni senza. Sto facendo una lista di cose da guardare quando torna.
open.3 = Brava. Le liste si conservano bene. Vieni dentro, devo presentarti a qualcuno.
open.4 = Planner? Bene, la linea funziona. Sono Tove. Una volta taravo tutti gli strumenti di questa città.
open.5 = Lei è Ylva. È lei che entra. Tu resti fuori e pensi.
open.6 = Ciao. Come ti chiamo?
open.7 = {0}. Corto e chiaro. Grazie.
open.8 = A Nattvik non ci sono guardie. Le guardie si stancano. Ci sono microfoni, termocamere, misuratori.
open.9 = Qualunque cosa faccia lascia una traccia, e una traccia si affievolisce. Se arriva al sensore sotto la soglia, non è mai successa.
open.10 = Tu scrivi il piano, secondo per secondo. Dopo il COMMIT la linea tace e io faccio esattamente quello che c'è scritto.
open.11 = Esattamente. Quindi scrivi bene. Uno strumento risponde alla domanda che hai fatto, non a quella che avevi in mente.
job.1.1 = Primo lavoro. Quando ho lasciato la Halvard Orbital si sono tenuti una cosa mia. Un resistore campione.
job.1.2 = Un ohm, preciso al decimo di milionesimo. L'ultimo ohm onesto di Nattvik. Lo usano come fermacarte.
job.1.3 = Quindi rubiamo un fermacarte.
job.1.4 = Ci riprendiamo una definizione.
after.1.1 = Un ohm. Lo immaginavo più pesante.
after.1.2 = Pesa quanto deve. Sul banco, per favore. Non vicino al caffè.
after.1.3 = Halvard ha la rampa di lancio, le sale dati e quasi tutti gli strumenti della città.
after.1.4 = E chi possiede gli strumenti possiede la verità. Adesso ne abbiamo un ohm anche noi.
"""
