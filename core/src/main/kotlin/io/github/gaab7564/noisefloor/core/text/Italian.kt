// SPDX-License-Identifier: MIT
//
// NOISE FLOOR - Italian texts.
//
// Like Swedish.kt, this file is not in English. It has the same keys and the same placeholders as
// English.kt, where the format is described.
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
title.report = SEGNALA
title.tagline = resta sotto
title.overwrite = La partita in corso andrà persa.
title.overwrite.yes = RICOMINCIA
common.back = INDIETRO
common.cancel = ANNULLA
common.close = CHIUDI
common.done = FATTO
common.ok = OK
common.next = AVANTI
common.mission = MISSIONE {0}

settings.title = IMPOSTAZIONI
settings.language = Lingua
settings.music = Musica
settings.effects = Effetti
settings.textSpeed = Velocità del testo
settings.calm = Riduci gli effetti visivi
settings.on = SÌ
settings.off = NO

# Going back to a mission
progress.title = PROGRESSI STORIA
progress.choose = Scegli da dove ripartire.
progress.ask = Vuoi ripartire dalla missione {0}? Il piano su cui stai lavorando andrà perso. Le missioni di questo elenco restano aperte.
progress.story = CON LA STORIA CHE LA PRECEDE
progress.mission = SOLO LA MISSIONE
progress.delete = CANCELLA TUTTO
progress.delete.ask = Vuoi cancellare tutta la storia? Missioni, piani, note e risposte andranno persi per sempre. Le impostazioni restano.
progress.delete.yes = CANCELLA

# The page that prepares a report for the developers
issue.title = SEGNALA
issue.bug = ERRORE
issue.improvement = MIGLIORAMENTO
issue.topic = ARGOMENTO
issue.topic.ask = Di che cosa parli?
issue.topic.game = IL GIOCO
issue.topic.story = STORIA
issue.topic.planning = PIANO
issue.topic.calculator = CALCOLATRICE
issue.topic.manual = MANUALE
issue.topic.sound = SUONO
issue.topic.settings = IMPOSTAZIONI
issue.topic.language = LINGUA
issue.topic.reports = SEGNALAZIONI
issue.write = SCRIVI
issue.copy = COPIA TESTO
issue.restore = RIPRENDI
issue.send = INVIA
issue.translate = TRADUCI
issue.original = ORIGINALE
issue.ask.bug = Che cosa non va?
issue.ask.improvement = Che cosa miglioreresti?
issue.empty.bug = Tocca qui e scrivi che cosa hai fatto, che cosa è successo e che cosa ti aspettavi.
issue.empty.improvement = Tocca qui e scrivi che cosa cambieresti e perché.
issue.warning = INVIA apre internet nel browser, su GitHub, dove serve un account e si possono aggiungere immagini. La segnalazione sarà pubblica: non scrivere dati personali.
issue.advice = Le segnalazioni vanno scritte in inglese: TRADUCI ci pensa qui, senza internet.
issue.translating = Traduzione in inglese su questo telefono: {0} %
issue.translated = Tradotto su questo telefono, senza internet. Rileggi prima di inviare, perché può contenere errori. ORIGINALE riporta le tue parole.
issue.untranslated = La traduzione non è riuscita. Puoi inviare il testo così com'è.
issue.sent = Completa la segnalazione nel browser: lì puoi anche aggiungere immagini. Qui la pagina è di nuovo vuota: RIPRENDI riporta l'ultimo testo.
issue.cut = Il testo era troppo lungo: sarà inviata solo la parte che vedi qui.
issue.copied = Testo copiato. Incollalo in questa pagina: {0}
issue.noBrowser = Non c'è nessun browser. Tocca COPIA TESTO e incollalo in questa pagina: {0}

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
date.2 = 13 DICEMBRE 2091
date.3 = 16 DICEMBRE 2091
date.4 = 18 DICEMBRE 2091
date.5 = 20 DICEMBRE 2091
date.6 = 21 DICEMBRE 2091
date.7 = 24 DICEMBRE 2091
date.8 = 31 DICEMBRE 2091
date.9 = 2 GENNAIO 2092
date.10 = 3 GENNAIO 2092
place.lake = LAGO DI NATTVIK\n68° N
place.workshop = OFFICINA DI TOVE\nCITTÀ VECCHIA
place.street = VIA DELLA CHIESA\nCITTÀ VECCHIA
place.fence = RECINTO DELLA RAMPA\nRIVA EST
place.ship = HALVARD\nCAPANNONE DI MONTAGGIO
place.desk = HALVARD\nUFFICIO ANALISI

# Story controls
story.skip = SALTA
story.log = LOG
story.log.title = CHE COSA È STATO DETTO
story.callsign = IL TUO NOMINATIVO
story.callsign.default = CONTROL
keyboard.space = SPAZIO
speaker.ylva = YLVA
speaker.tove = TOVE
speaker.brandt = BRANDT

# Mission 1
briefing.time = TEMPO LIMITE
briefing.battery = BATTERIA
briefing.battery.value = La tuta ha {0} kJ di carica.
briefing.plan = PIANO
mission.1.title = L'ULTIMO OHM ONESTO
mission.1.where = Laboratorio di taratura Halvard, 22:40
mission.1.goal = Prendi il resistore dall'armadietto al piano di sopra ed esci dal cortile di destra.
mission.1.time = Le luci del cortile restano spente per {0} s.
mission.1.hint.1 = Da quale distanza ogni microfono sente ogni andatura?
mission.1.hint.2 = Il suono cala con la distanza e a ogni parete che attraversa. La legge è nel manuale, alla pagina sul suono. Un microfono scatta a N~+~M.
mission.1.hint.3 = Per ogni microfono poni L₁ − 20·log r − A uguale a N~+~M e ricava r. Ottieni un raggio per ogni andatura: disegnalo con il compasso. Poi passo felpato solo dove serve, passo normale dove si può, e di corsa dove nessuno sente, perché correre fa recuperare tempo.

# Mission 2
mission.2.title = CANDELE
mission.2.where = Sala dati Halvard, 19:05, Santa Lucia
mission.2.goal = Prendi il disco dalla corsia fredda ed esci dal cortile di destra.
mission.2.time = La porta di carico si blocca tra {0} s.
mission.2.hint.1 = Che cosa fa più rumore di Ylva stasera, e tra quali secondi?
mission.2.hint.2 = Un microfono scatta a N~+~M, e N è la somma di tutti i rumori che ha intorno: vedi Somma di rumori nel manuale. La termocamera confronta la tuta con l'aria della corsia: vedi Calore.
mission.2.hint.3 = Somma il coro al rumore ambientale di M1 e trova la distanza a cui la corsa resta sotto N~+~M: è quello che il canto permette, e solo finché dura. Poi calcola t = τ·ln((T₀−Ta)/(T−Ta)), con T uguale all'aria della corsia più il contrasto della termocamera: è il tempo che serve alla tuta per raffreddarsi prima di entrare.

# Mission 3
mission.3.title = IL LATO CALDO
mission.3.where = Scambiatore della sala dati 4, 23:10
mission.3.goal = Prendi il disco dalla corsia calda ed esci dal cortile di destra.
mission.3.time = La porta del cortile resta aperta per {0} s.
mission.3.hint.1 = Che cosa vede la termocamera quando una tuta fredda entra in una stanza calda?
mission.3.hint.2 = Calore. La termocamera scatta su una differenza, e il segno non conta. Tutto quello che Ylva fa scalda la tuta: la tabella dice di quanti watt.
mission.3.hint.3 = Un secondo a P watt scalda la tuta di P/C kelvin, mentre l'aria la riporta indietro. Trova quanto deve essere calda la tuta quando entra nella corsia, poi quanti secondi di corsa servono per arrivarci. Corri dove i microfoni lo permettono.

# Mission 4
mission.4.title = SEDICI AMPERE
mission.4.where = Mensa e archivio Halvard, 18:30
mission.4.goal = Prendi la cartella dall'archivio al piano di sopra ed esci dal cortile di destra.
mission.4.time = La lavapavimenti comincia il giro tra {0} s.
mission.4.hint.1 = Che cosa alimenta i sensori di sopra, e che cosa succede se quell'alimentazione sparisce?
mission.4.hint.2 = Potenza, poi Scarica. Sopra la corrente nominale il magnetotermico si apre. Da lì in poi i sensori vivono dei loro condensatori, finché non parte il generatore.
mission.4.hint.3 = Somma i watt e dividi per la tensione: quali apparecchi portano il magnetotermico sopra i 16 A? Con la sonda leggi la tensione una volta: RC = t/ln(V₀/V). I sensori si fermano RC·ln(V₀/Vmin) secondi dopo il distacco e si svegliano quando parte il generatore. L'archivio va attraversato tra quei due istanti.

# Mission 5
mission.5.title = DIECI SECONDI
mission.5.where = Officina Halvard, 04:20
mission.5.goal = Prendi il modulo dal caveau ed esci dal cortile di destra.
mission.5.time = Il turno del mattino arriva tra {0} s.
mission.5.hint.1 = Il generatore è veloce. Si può fare in modo che i sensori cedano prima?
mission.5.hint.2 = Carichi in parallelo. Due resistenze uguali in parallelo ne fanno una che vale la metà, e RC la segue. Poi guarda che cos'altro fa quel carico alla stanza.
mission.5.hint.3 = Calcola l'hold-up con RC e con RC/2 e confronta entrambi con la partenza del generatore. Il carico che aiuta fa anche rumore, che copre i passi, e raffredda l'officina, che cambia l'aria con cui la termocamera confronta la tuta.

# Mission 6
mission.6.title = DUE SU TRE
mission.6.where = Magazzino di taratura Halvard, 12:00, solstizio d'inverno
mission.6.goal = Prendi il registro dal magazzino ed esci dal cortile di destra.
mission.6.time = Lo spazzaneve passa tra {0} s e copre ogni impronta.
mission.6.hint.1 = Qui un sensore che scatta fa sempre suonare l'allarme?
mission.6.hint.2 = Logica. Leggi lo schema dalla sirena all'indietro. La sonda dice che cos'è la porta senza nome; il filtro perdona gli scatti che finiscono presto.
mission.6.hint.3 = Il filtro suona dopo t = −τ·ln(1−s) secondi di voto continuo, prima se non ha avuto il tempo di svuotarsi. Decidi quale sensore può restare scattato e che cosa è permesso agli altri. Muoviti a tratti più corti di t e lascia che il filtro si svuoti tra uno e l'altro.

# Mission 7
mission.7.title = POSTA DI NATALE
mission.7.where = Centro di controllo Halvard, 21:15, vigilia di Natale
mission.7.goal = Invia la richiesta al ricevitore RX, prendi il manifesto dalla stampante ed esci dal cortile di destra.
mission.7.time = La sala di controllo resta vuota per {0} s.
mission.7.hint.1 = Da dove RX sente Ylva mentre W1 non la sente?
mission.7.hint.2 = Radio. Il flusso cala con il quadrato della distanza e le pareti lo dividono. La pagina sui link dice quanto deve durare la trasmissione.
mission.7.hint.3 = Per ogni potenza trova il raggio entro cui S basta a RX e quello entro cui scatta W1; le pareti dividono S prima del confronto. Poi t = D/C, con C = B·log₂(1+S/N). Durante la tempesta W1 è meno sensibile ma N è più alto: calcola tutti e due i casi.

# Mission 8
mission.8.title = FUOCHI D'ARTIFICIO
mission.8.where = Sede Halvard, 23:55, notte di San Silvestro
mission.8.goal = Trapana per 8 s senza pause, in un punto qualsiasi della galleria, per tagliare la linea della cassaforte. Poi apri la cassaforte in fondo al corridoio ed esci dal cortile di sinistra.
mission.8.time = I fuochi durano {0} s.
mission.8.hint.1 = Dov'è che un rumore fortissimo è uguale per due microfoni?
mission.8.hint.2 = Modo comune. La coppia reagisce solo alla differenza tra i suoi due livelli. Quello che toglie una parete si può compensare con la distanza: 6 dB sono un fattore due.
mission.8.hint.3 = Scrivi L₁ − 20·log r − A per ogni microfono e metti i due livelli uguali: con il vetro davanti a uno, l'altro deve essere più lontano degli stessi decibel. Controlla che la differenza resti sotto 1 dB. Nel corridoio confronta il contrasto della termocamera con P·τ/C di ogni azione.

# Mission 9
mission.9.title = LA NAVE
mission.9.where = Capannone di montaggio Halvard, 02:40
mission.9.goal = Raggiungi il portello della nave in fondo all'hangar, guarda dentro ed esci dal cortile di destra.
mission.9.time = L'hangar resta vuoto per {0} s.
mission.9.hint.1 = Che cosa potrebbe fare rumore nell'hangar al momento giusto, senza che nessuno lo tocchi?
mission.9.hint.2 = Leggi la logica d'allarme: la gru parte quando T1, dopo essere scattata, torna a riposo. Qualcosa di caldo davanti a T1 si raffredda, e la pagina sul calore dice quando.
mission.9.hint.3 = Il blocco esce dalla vista di T1 quando T₀−Ta è sceso al contrasto della termocamera: t = τ·ln((T₀−Ta)/ΔT). Da quel secondo la gru copre M2 per un po'. Conta all'indietro da lì: quando deve trovarsi Ylva accanto al portello, e a che temperatura?

# Mission 10
mission.10.title = PRIMA LUCE
mission.10.where = Rampa di lancio, 3 gennaio, 07:30
mission.10.goal = Scrivi nella console il minuto del lancio, contato dalle 07:30, poi raggiungi il braccio della torre a destra.
mission.10.time = La squadra della rampa torna tra {0} s.
mission.10.hint.1 = Due satelliti passano sopra la rampa. Quando uno è alto e l'altro è tramontato?
mission.10.hint.2 = Orbite: la quota dà il periodo e quanto dura un passaggio. Per tutto il resto le leggi le hai già. Affronta l'edificio una zona alla volta.
mission.10.hint.3 = Elenca i passaggi allo zenit dei due satelliti: il primo più n periodi. Il ripetitore deve essere sopra l'orizzonte da due minuti prima del lancio a dieci dopo, l'osservatore sotto per lo stesso tempo. In tutta la mattina funziona un solo intervallo. Poi scrivi il piano all'indietro a partire dall'interruttore: hold-up, generatore, termocamera.

# Planning screen
tool.inspect = ESAMINA
tool.suit = TUTA
tool.ruler = RIGHELLO
tool.compass = COMPASSO
tool.calculator = CALC
tool.note = NOTA
tool.manual = MANUALE
tool.menu = MENU
tool.logic = LOGICA
tool.probe = SONDA
act.creep = FELPATO
act.walk = PASSO
act.run = CORSA
act.wait = ATTESA
act.use = USA
act.drill = TRAPANO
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
status.locked.printer = Finché il link non è completo la stampante non ha niente da stampare.
status.locked.safe = La cassaforte è ancora collegata. Prima il foro.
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

# Transmitter, probe and keypad
transmit.title = TRASMETTITORE
transmit.power = Potenza, in mW
transmit.seconds = Durata
probe.title = SONDA
probe.discharge = Stacca per prova l'alimentazione e leggi la tensione dei condensatori dopo qualche secondo. Halvard dà la colpa al maltempo, ma non più di due volte. Misure rimaste: {0}.
probe.discharge.result = Dopo {0} s: {1} V
probe.pulse = Manda un impulso agli ingressi della porta senza nome e leggi la sua uscita. Più di due si noterebbero. Misure rimaste: {0}.
probe.pulse.result = Impulso su {0}: uscita {1}
probe.measure = MISURA
number.console = Minuto del lancio, contato dalle 07:30
number.console.unit = min

# Data sheets
sheet.microphone = MICROFONO {0}
sheet.position = Posizione
sheet.noise = Rumore ambientale N
sheet.margin = Margine M
sheet.trips = Scatta quando
sheet.trips.sound = L ≥ N~+~M
sheet.microphone.text = Confronta ogni suono con il rumore che ha intorno. Sotto N~+~M sente solo l'edificio.
sheet.event.choir = Coro, secondi {0}–{1}
sheet.event.storm = Tempesta, s {0}–{1}
sheet.event.pump = Pompa, s {0}–{1}, ogni {2}
sheet.machine.fan = Con la ventola accesa
sheet.machine.crane = Gru, per {0} s
sheet.supply = Alimentazione
sheet.supply.bus = bus tamponato
sheet.pair = COPPIA DIFFERENZIALE {0}
sheet.pair.first = Microfono A
sheet.pair.second = Microfono B
sheet.pair.trips = L~≥~N~+~M in A o B
sheet.pair.and = e insieme
sheet.pair.difference = |LA~−~LB| ≥ {0} dB
sheet.pair.text = Due microfoni collegati uno contro l'altro. Quello che arriva a entrambi allo stesso livello si cancella, fuochi d'artificio compresi.
sheet.camera = TERMOCAMERA {0}
sheet.camera.view = Vede
sheet.camera.columns = x da {0} a {1} m
sheet.camera.contrast = Contrasto ΔT
sheet.trips.heat = |T~−~T aria| ≥ ΔT
sheet.camera.text = Confronta la tuta con l'aria che ha dietro. Troppo fredda si vede quanto troppo calda.
sheet.monitor = MONITOR RADIO {0}
sheet.monitor.text = Ascolta tutte le bande e non ha senso dell'umorismo.
sheet.receiver = RICEVITORE {0}
sheet.receiver.minimum = Riceve se
sheet.receiver.data = Dati da inviare D
sheet.receiver.bandwidth = Banda B
sheet.receiver.noise = Rumore radio N
sheet.receiver.text = È quello della stampante di sopra. La lettura D in alto conta quanto è arrivato.
sheet.relay = SATELLITE RIPETITORE {0}
sheet.relay.text = Porta la voce della nave durante la salita. Senza, il lancio si annulla.
sheet.observer = SATELLITE OSSERVATORE {0}
sheet.observer.text = È di Halvard e fotografa tutto quello che sorvola.
sheet.orbit.altitude = Quota h
sheet.orbit.overhead = Primo passaggio
sheet.orbit.window = Dal lancio
sheet.orbit.minutes = da −{0} a +{1} min
sheet.orbit.needed = Deve stare
sheet.orbit.above = sopra l'orizzonte
sheet.orbit.below = sotto l'orizzonte
sheet.breaker = MAGNETOTERMICO
sheet.breaker.voltage = Tensione di linea V
sheet.breaker.current = Si apre sopra
sheet.breaker.base = Sempre acceso
sheet.breaker.text = Alimenta la mensa e, attraverso i condensatori, i sensori di sopra.
sheet.bus = ALIMENTAZIONE SENSORI
sheet.bus.voltage = Tensione V₀
sheet.bus.minimum = Sensori spenti sotto
sheet.bus.constant = Scarica RC
sheet.bus.generator = Generatore, dopo
sheet.bus.text = Quando manca la rete ci pensano i condensatori, finché non parte il generatore.
sheet.bus.unknown = Quando manca la rete ci pensano i condensatori, finché non parte il generatore. Nessuno ha scritto RC: misuralo con la SONDA.
sheet.load = Potenza
sheet.drain = Carico sul bus
sheet.drain.value = R come i sensori
sheet.air.target = Con la ventola accesa
sheet.air.constant = ci arriva con τ
sheet.block.temperature = Temperatura T₀
sheet.block.constant = Si raffredda con τ
sheet.device.drive = DISCO
sheet.device.drive.text = Undici anni di misure di quanto sprofonda la città vecchia. Etichetta: NON RIMUOVERE.
sheet.device.disk = DISCO
sheet.device.disk.text = I fattori di correzione di tutti i contatori di calore della città, con la data in cui ciascuno è diventato sbagliato.
sheet.device.oven = FORNO
sheet.device.oven.text = Sullo sportello qualcuno ha scritto NON È PER I CALZINI.
sheet.device.heater = STUFA
sheet.device.heater.text = Scalda chi cucina. Chi cucina è andato a casa.
sheet.device.kettle = BOLLITORE
sheet.device.kettle.text = Pieno. Halvard pensa a tutto tranne che al magnetotermico.
sheet.device.folder = CARTELLA
sheet.device.folder.text = DAYBREAK, MASS BUDGET, REVISION 9.
sheet.device.fan = INTERRUTTORE VENTOLA
sheet.device.fan.text = Ventilazione dell'officina. È attaccata allo stesso bus dei sensori, perché era la presa più vicina.
sheet.device.switch = INTERRUTTORE DI RETE
sheet.device.switch.text = Toglie la rete all'alimentazione dei sensori. Il generatore se ne accorge.
sheet.device.module = MODULO
sheet.device.module.text = Giroscopio, ricambio di volo. Al mondo ce ne sono due. Uno è già sulla nave.
sheet.device.ledger = REGISTRO
sheet.device.ledger.text = Tutti gli strumenti tarati da Halvard, per numero di serie. Di carta, perché la carta non ha password.
sheet.device.printer = STAMPANTE
sheet.device.printer.text = Stampa quello che chiede RX. Senza ciano da ottobre.
sheet.device.safe = CASSAFORTE
sheet.device.safe.text = La sua linea d'allarme passa sotto il pavimento della galleria. Prima bisogna forarla.
sheet.device.block = BLOCCO D'ACCIAIO
sheet.device.block.text = Appena uscito dal forno di ricottura. Ylva lo prende e lo posa sul banco, davanti a T1.
sheet.device.hatch = PORTELLO
sheet.device.hatch.text = Il portello d'ispezione della nave. Si apre solo da fuori.
sheet.device.console = CONSOLE DI LANCIO
sheet.device.console.text = Chiede un solo numero: il minuto del lancio, contato dalle 07:30. La rampa chiude al minuto 255.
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
sheet.room.vestry = STANZINO
sheet.room.foyer = INGRESSO
sheet.room.lock = BUSSOLA
sheet.room.aisle = CORSIA DEI SERVER
sheet.room.tunnel = CUNICOLO DI SERVIZIO
sheet.room.landing = PIANEROTTOLO
sheet.room.canteen = MENSA
sheet.room.archive = ARCHIVIO
sheet.room.workshop = OFFICINA
sheet.room.vault = CAVEAU
sheet.room.office = UFFICIO
sheet.room.store = MAGAZZINO DI TARATURA
sheet.room.lobby = ATRIO
sheet.room.control = SALA DI CONTROLLO
sheet.room.gallery = GALLERIA
sheet.room.shop = REPARTO TRATTAMENTI
sheet.room.hangar = HANGAR
sheet.room.arm = TORRE DI LANCIO
sheet.air = Temperatura dell'aria
sheet.exit = USCITA
sheet.exit.text = Il piano deve finire qui.
sheet.start = INIZIO
sheet.start.text = Ylva aspetta qui il primo secondo del piano.
sheet.barrier = Toglie
sheet.barrier.radio = Divide la radio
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
suit.shell = Guscio esterno: C = {0} J/K, τ = {1} s
suit.caption = Valori misurati con la tuta indossata, durante la calibrazione.
material.concrete = cemento
material.partition = tramezzo
material.glass = vetro

# Alarm logic
logic.title = LOGICA D'ALLARME
logic.or = Basta un sensore che scatta per far suonare l'allarme.
logic.alarm = ALLARME
logic.machine = GRU
logic.6 = Due voti su tre fanno suonare l'allarme: la porta senza nome, M3 e T1. Il filtro, con τ = 5 s, aspetta di essere pieno al 60 %, quindi gli scatti brevi sono perdonati.
logic.9 = T1 non fa mai suonare l'allarme. Un latch ricorda che T1 è scattata una volta; quando T1 torna a riposo, la gru si mette in moto.

# Calculator
calc.formulas = LEGGI
calc.keys = TASTI
calc.error = ?
calc.more = ALTRE LEGGI
formula.level = Livello a una distanza
formula.distance = Distanza per un livello
formula.sum = Somma di due rumori
formula.straight = Distanza in linea retta
formula.energy = Energia
formula.temperature = Temperatura dopo un tempo
formula.cooling = Tempo per una temperatura
formula.settling = Salto a potenza costante
formula.exposure = Esposizione al rumore
formula.current = Corrente di un carico
formula.voltage = Tensione dopo un tempo
formula.holdup = Tempo per una tensione
formula.constant = RC da una lettura
formula.parallel = Due R in parallelo
formula.filter = Tempo di un filtro
formula.density = Flusso a una distanza
formula.range = Distanza per un flusso
formula.link = Durata di un link
formula.period = Periodo di un'orbita
formula.pass = Metà di un passaggio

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
report.closest.value = {0}: {1} sotto la soglia al secondo {2}
report.closest.tripped = {0}: scattato per {1} s
report.closest.none = {0}: non ha notato niente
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
brandt.closest = Lettura più vicina: {0}, {1} sotto la soglia, secondo {2}.
brandt.1.facts = Manca: 1 resistore campione.\nAllarmi: 0.
brandt.1.close = Così vicino alla soglia che anche lo strumento ha esitato. La porta dell'atrio chiude male. Causa: uno spiffero.
brandt.1.medium = I microfoni hanno sentito qualcosa e hanno deciso che non era niente. Per stasera sono d'accordo. Causa: uno spiffero.
brandt.1.far = Niente che meriti il nome di suono. È sparito un fermacarte. Causa: uno spiffero, o qualcuno ha riordinato.
brandt.2.facts = Manca: 1 disco, rilievi del terreno.\nAllarmi: 0.
brandt.2.close = Il coro nasconde tutto tranne l'aritmetica. Chi è stato qui sapeva quanto dura il canto, e l'ha usato fino in fondo.
brandt.2.medium = Qualcuno ha camminato finché il coro cantava e si è fermato quando ha smesso. Buon orecchio, o un buon orologio.
brandt.2.far = Quaranta persone con le candele sono passate sotto la finestra, e forse una in più, dentro. Gli strumenti ne hanno contate quaranta.
brandt.3.facts = Manca: 1 disco, contatori di calore.\nAllarmi: 0.
brandt.3.close = La termocamera della corsia calda non ha visto niente, per uno scarto che non accetterei da un apprendista. Anche niente è una misura.
brandt.3.medium = Una cosa calda in una stanza calda. La termocamera ha fatto il suo dovere, e io continuo a guardare il fotogramma in cui non c'è nessuno.
brandt.3.far = Nessuna traccia. Vorrei dare di nuovo la colpa allo spiffero, ma in quella corsia l'aria passa i trentacinque gradi e non si muove.
brandt.4.facts = Manca: 1 cartella.\nMagnetotermico: aperto.\nAllarmi: 0.
brandt.4.close = Il magnetotermico della mensa si è aperto da solo, dice la mensa. L'ultimo margine prima del distacco è troppo piccolo per essere fortuna. La fortuna arrotonda meglio.
brandt.4.medium = Qualcuno ha fatto il caffè, il pane tostato e un buco nelle nostre registrazioni. Il buco è durato esattamente quanto avevano promesso i condensatori.
brandt.4.far = Un distacco, una cartella sparita, e le uniche impronte sono sul bollitore. Sono di chi cucina.
brandt.5.facts = Manca: 1 giroscopio, ricambio di volo.\nRete: staccata.\nAllarmi: 0.
brandt.5.close = Il generatore parte in dieci secondi. L'avevamo provato. Nessuno aveva provato la ventola. Qualcuno legge i nostri datasheet meglio di noi.
brandt.5.medium = Con la ventola accesa i condensatori durano la metà. È a pagina 41. Io ho dovuto cercarlo, loro no.
brandt.5.far = Nessuna lettura degna del nome. Dieci secondi dovevano essere troppo pochi. Ho chiesto i disegni di tutto l'edificio.
brandt.6.facts = Manca: 1 registro.\nSensori scattati: vedi grafico.\nAllarmi: 0.
brandt.6.close = Si sono fatti vedere da un sensore, perché sapevano che un voto non basta. Questo non è un furto. È una revisione.
brandt.6.medium = Due voti su tre. Hanno speso il primo e risparmiato il secondo. Quel voter l'ho progettato io: ne vado un po' fiero e mi dà molto fastidio.
brandt.6.far = I nostri sensori hanno parlato. La logica ha deciso che erano pettegolezzi. Farò mettere un nome alla porta che non ce l'ha.
brandt.7.facts = Manca: 1 stampa.\nTrasmissione estranea: possibile.\nAllarmi: 0.
brandt.7.close = Un link durato quanto doveva e non un secondo di più. La vigilia di Natale. Ho cenato da solo pensando al suo bilancio di potenza.
brandt.7.medium = Hanno parlato piano, dall'unico punto in cui piano bastava. Ci sono andato con un righello. È un bel posto, vicino alla pianta.
brandt.7.far = Il monitor ha sentito l'aurora e nient'altro. La stampante ha contato una pagina più di quelle che abbiamo.
brandt.8.facts = Aperta: 1 cassaforte.\nAllarmi: 0.\nGuscio: 600 J/K, 12 s.\nAdulto a riposo: 100 W.\nSalto: 100 · 12 / 600 = 2,0 K.\nTermocamera: 1,5 K.
brandt.8.close = Questo lavoro l'ho fatto trapelare io, e la termocamera l'ho scelta io. Nessuno può percorrere quel corridoio. Qualcuno l'ha percorso.
brandt.8.medium = Questo lavoro l'ho fatto trapelare io, e la termocamera l'ho scelta io. Nessuno può percorrere quel corridoio. Qualcuno l'ha percorso.
brandt.8.far = Questo lavoro l'ho fatto trapelare io, e la termocamera l'ho scelta io. Nessuno può percorrere quel corridoio. Qualcuno l'ha percorso.
brandt.9.facts = Manca: niente.\nSul banco: 1 blocco d'acciaio, freddo.\nAllarmi: 0.
brandt.9.close = Non è stato preso niente. Qualcuno è venuto a guardare la nave dal portello e se n'è andato. Questa pagina non l'ho scritta.
brandt.9.medium = Un blocco d'acciaio come orologio. Niente batteria, niente radio, niente numero di serie. L'ho messo sulla mia scrivania. Questa pagina resta nel cassetto.
brandt.9.far = Alle 02:41 la gru si è mossa da sola. So esattamente perché, e il rapporto dice manutenzione.
brandt.10.facts = Console di lancio: 1 dato, accettato.\nAllarmi: 0.
brandt.10.close = Un numero, scritto una volta sola, ed è giusto. L'ho controllato tre volte, con sempre meno sorpresa.
brandt.10.medium = Il ripetitore è alto, il nostro satellite è tramontato e la rampa è al buio. Avrei scelto lo stesso minuto.
brandt.10.far = Ero in sala di controllo. Non ho visto nessuno. Ho guardato con molta attenzione da un'altra parte.
brandt.habit.fast.0 = Tempo sul posto: {0} s. Ho cercato una strada più veloce e non l'ho trovata.
brandt.habit.fast.1 = {0} s in tutto. Qualcuno ha fatto i conti prima, non dopo.
brandt.habit.fast.2 = {0} s, e nessuno di troppo. Quel piano mi piacerebbe vederlo. Da collega.
brandt.habit.burned.0 = Tentativi precedenti finiti in allarme: {0}. Imparano da ognuno. Magari lo facesse la direzione.
brandt.habit.burned.1 = Prima di stanotte: {0} partenze a vuoto. Ogni volta ho cambiato i numeri. Non è servito.
brandt.habit.burned.2 = Allarmi nelle notti precedenti: {0}. Prudenza, ma con una certa fretta.
brandt.habit.wait.0 = Per {0} s non è successo niente. Chi sa aspettare così a lungo ha un motivo.
brandt.habit.wait.1 = Conto {0} s di immobilità perfetta. I miei non ci riescono. Nemmeno io.
brandt.habit.wait.2 = {0} s senza muoversi. Non è esitazione: è aritmetica.
brandt.habit.run.0 = Passi lunghi, per {0} s. Una corsa, dove nessuno poteva sentirla.
brandt.habit.run.1 = Per {0} s qualcuno ha corso. In un edificio così non si corre senza aver fatto un calcolo.
brandt.habit.run.2 = {0} s di corsa, tutti nei posti giusti. I posti giusti sulle nostre mappe non ci sono.
brandt.habit.creep.0 = {0} s a passo furtivo. È il modo più lento di avere coraggio.
brandt.habit.creep.1 = {0} s di passi piccolissimi. La polvere sul pavimento conferma.
brandt.habit.creep.2 = In punta di piedi per {0} s. Ci ho provato anch'io. Le mie ginocchia non sono d'accordo.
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

page.noise.title = Somma di rumori
page.noise.symbols = L: livello totale, in dB\nL₁, L₂: livelli dei due rumori nello stesso punto, in dB
page.noise.rule = Due rumori uguali fanno 3 dB in più di uno solo, non il doppio del numero. Se uno supera l'altro di 10 dB, il più debole aggiunge meno di mezzo decibel.
page.noise.example = Una pompa a 47 dB e una strada a 44 dB: 10·log(10^4,7 + 10^4,4) = 48,8 dB. Con un margine di 3 dB il microfono adesso scatta a 51,8 dB.
page.noise.ignores = Battimenti ed eco. Un rumore si considera costante per tutto il secondo. Un microfono somma gli eventi al proprio rumore ambientale: usa i livelli della sua scheda, già misurati lì.
page.heat.title = Calore
page.heat.symbols = T: temperatura della tuta, in °C\nT₀: temperatura iniziale, in °C\nTa: temperatura dell'aria, in °C\nt: tempo, in secondi\nτ: costante di tempo della tuta, in secondi\nP: calore che entra nella tuta, in watt\nC: capacità termica della tuta, in J/K\nΔT: distanza dall'aria, in kelvin
page.heat.rule = Dopo τ la differenza dall'aria è un terzo, dopo 2τ un settimo, dopo 3τ un ventesimo. Un secondo a P watt aggiunge P/C. Con un calore costante P la tuta si assesta P·τ/C sopra l'aria.
page.heat.example = Un cappotto a 30 °C con τ = 20 s esce in un'aria a 10 °C. Per arrivare a 4 K dall'aria gli servono t = 20·ln(20/4) = 32 s. Con 90 W che entrano, e C = 450 J/K, resterebbe per sempre 90·20/450 = 4 K sopra l'aria.
page.heat.ignores = Il vento, il sole, la neve che si scioglie sugli stivali e il calore che passa da una porta. Tutto il guscio esterno della tuta ha la stessa temperatura. L'aria di una stanza non si accorge di chi passa.
page.people.title = Rumore e persone
page.people.symbols = t: massima esposizione giornaliera senza danni, in ore\nL: livello all'orecchio, in dB
page.people.rule = Da 85 dB in su, ogni 3 dB in più dimezzano il tempo. Parlare sono 60 dB a 1 m, un sussurro 35, un trapano 80. Per ventilare i locali chiusi conta un litro d'aria fresca al secondo e 100 W di calore per ogni adulto a riposo.
page.people.example = Accanto a un compressore da 94 dB: 8 h·2^(−3) = 1 h. Otto persone che riposano in un rifugio sono una stufa da 800 W.
page.people.ignores = I botti improvvisi, le orecchie già rovinate e se la musica ne valeva la pena.
page.power.title = Potenza e corrente
page.power.symbols = P: potenza, in watt\nV: tensione, in volt\nI: corrente, in ampere
page.power.rule = I carichi sulla stessa linea sommano i watt, e quindi gli ampere. A 230 V ogni 1000 W sono 4,3 A. Un magnetotermico si apre appena la corrente supera quella nominale.
page.power.example = Una sega da 1200 W e un ventilatore da 800 W su una linea a 230 V: 2000/230 = 8,7 A. Un magnetotermico da 10 A tiene. Aggiungi un faro da 500 W e si apre: 10,9 A.
page.power.ignores = Lo spunto dei motori e i secondi che un magnetotermico vero impiega a scaldarsi prima di aprirsi.
page.discharge.title = Scarica
page.discharge.symbols = V: tensione dei condensatori, in volt\nV₀: tensione iniziale, in volt\nt: tempo da quando manca l'alimentazione, in secondi\nRC: costante di tempo, in secondi
page.discharge.rule = Dopo RC la tensione è scesa al 37 %. Si dimezza ogni 0,7·RC. Per conoscere RC bastano due letture, perché la prima è V₀.
page.discharge.example = Una lampada su un banco da 48 V legge 35,6 V dopo 6 s: RC = 6/ln(48/35,6) = 20 s. Si spegne a 30 V, dopo 20·ln(48/30) = 9,4 s.
page.discharge.ignores = Perdite, età e freddo. Il carico si considera una semplice resistenza.
page.parallel.title = Carichi in parallelo
page.parallel.symbols = R: resistenza dei due insieme, in ohm\nR₁, R₂: resistenza di ciascuno, in ohm
page.parallel.rule = Due resistenze uguali in parallelo ne fanno una che vale la metà. RC segue R: metà resistenza, metà tempo.
page.parallel.example = 30 Ω in parallelo con 60 Ω fanno 20 Ω. Un banco che con i soli 30 Ω durava 9 s, con tutti e due dura 6 s.
page.parallel.ignores = La resistenza dei fili e i motori che rallentano quando la tensione cala.
page.logic.title = Logica d'allarme
page.logic.symbols = &: alto se tutti gli ingressi sono alti (AND)\n≥1: alto se almeno uno lo è (OR)\n=1: alto se lo è esattamente uno dei due (XOR)\n≥2: un voter, alto se lo sono almeno due ingressi\nRC: un filtro, che si riempie finché l'ingresso è alto e si svuota finché è basso\nt: tempo per riempirlo, in secondi\nτ: la sua costante di tempo, in secondi\ns: soglia, come frazione del pieno
page.logic.rule = Un solo ingresso distingue AND dagli altri; tutti e due insieme distinguono XOR da OR. Un filtro arriva al 63 % dopo τ e dimentica con la stessa lentezza.
page.logic.example = Un filtro con τ = 8 s e s = 50 % suona dopo −8·ln(1−0,5) = 5,5 s. Se è già pieno per un quarto gli bastano 3,2 s.
page.logic.ignores = I nanosecondi nelle porte. I filtri si aggiornano una volta al secondo.
page.radio.title = Radio
page.radio.symbols = S: densità di flusso al ricevitore, in mW/m²\nP: potenza del trasmettitore, in mW\nr: distanza, in metri\nD: prodotto dei divisori delle pareti attraversate
page.radio.rule = A distanza doppia, un quarto del flusso. Con una potenza quattro volte maggiore si arriva due volte più lontano. Il cemento divide per 10, un tramezzo per 2, il vetro per 1.
page.radio.example = 100 mW a 5 m, attraverso un tramezzo: S = 100/(4π·25·2) = 0,16 mW/m².
page.radio.ignores = Le riflessioni, la forma dell'antenna e il corpo di chi la porta.
page.channel.title = Link
page.channel.symbols = C: capacità, in Mbit/s\nB: banda, in MHz\nS, N: segnale e rumore al ricevitore, nella stessa unità\nt: durata del link, in secondi\nD: dati, in Mbit
page.channel.rule = Con S uguale a N il link porta un bit per ogni hertz. Raddoppiare un segnale già forte ne aggiunge solo un altro. Senza il tasto log₂: log₂ x = log x/log 2.
page.channel.example = B = 1 MHz, S = 3 e N = 1 mW/m²: C = log₂ 4 = 2 Mbit/s. Per 9 Mbit servono 4,5 s, quindi 5 secondi interi.
page.channel.ignores = Handshake, errori e ripetizioni. Questo è il limite dimostrato da Shannon, e Halvard compra ottimi modem.
page.pair.title = Modo comune
page.pair.symbols = ΔL: differenza tra i due microfoni, in dB\nLA, LB: livello a ciascun microfono, in dB
page.pair.rule = Quello che arriva ai due microfoni allo stesso livello sparisce, per quanto sia forte. 6 dB di differenza sono un fattore due in distanza.
page.pair.example = Una sirena a 10 m da A e a 20 m da B: 6 dB di differenza, e la coppia la sente. Metti 6 dB di vetro davanti ad A e i due livelli diventano uguali: silenzio.
page.pair.ignores = Il tempo che il suono impiega ad arrivare e i microfoni non perfettamente uguali. Le coppie vere si scelgono una per una, con molta pazienza.
page.memory.title = Latch
page.memory.symbols = SR: un latch. Va alto quando il suo ingresso va alto, e resta alto quando l'ingresso se ne va\n1 con un cerchietto: NOT, alto finché il suo ingresso è basso
page.memory.rule = Un latch e un NOT insieme dicono «è successo ed è finito». Non serve un orologio, se qualcos'altro impiega un tempo noto.
page.memory.example = Il contatto di una porta alza un latch. Finché la porta è aperta il NOT è basso. Quando si chiude sono alti tutti e due, e solo allora si spegne la luce.
page.memory.ignores = Che cosa succede a un latch quando manca la corrente. Meglio non chiederlo a Halvard.
page.orbit.title = Orbite
page.orbit.symbols = T: periodo, in secondi\na: raggio dell'orbita, R + h, in km\nGM: 398 600 km³/s²\nR: raggio della Terra, 6371 km\nh: quota, in km\nθ: angolo tra lo zenit e l'orizzonte, visto dal centro della Terra\ntv: tempo dallo zenit all'orizzonte
page.orbit.rule = Più in alto è più lento, e resta in vista più a lungo. Un satellite sta sopra l'orizzonte da tv prima del passaggio allo zenit a tv dopo, e ripassa dopo T.
page.orbit.example = h = 800 km: a = 7171 km, T = 6043 s = 100,7 min. cos θ = 6371/7171, θ = 27,3°, tv = 7,6 min. Se è allo zenit al minuto 10, torna a 110,7 e a 211,4.
page.orbit.ignores = La rotazione della Terra e i passaggi bassi sull'orizzonte. Così a nord un satellite polare ripassa quasi a ogni giro, e qui ogni passaggio si considera allo zenit.

# Choices, folder and finale
choice.song.0 = Vale
choice.song.1 = Trovane una tua
choice.end.0 = Saperlo
choice.end.1 = Scoprirlo
choice.channel.0 = Sempre
choice.channel.1 = Finché ha senso
choice.tell.0 = Diglielo
choice.tell.1 = Non dire niente
choice.heat = Potenza termica a riposo
menu.folder = CARTELLA
folder.form = Modulo di volo
folder.survey = Rilievi
folder.factors = Contatori
folder.mass = Mass budget
folder.gyro = Giroscopio
folder.ledger = Registro
folder.manifest = Manifesto
folder.certificate = Certificato
form.title = MODULO DI IDONEITÀ AL VOLO
form.draft = DRAFT - DAYBREAK
form.0 = Capacità termica della tuta (J/K)
form.1 = Costante di tempo della tuta (s)
form.2 = Potenza termica a riposo (W)
form.saved = Salvato.
finale.altitude = Quota
finale.speed = Velocità
finale.light = Luce da
finale.shell = Guscio
finale.battery = Batteria
finale.sunrise = Alba tra
finale.end = È GIORNO
finale.plan = Piano: {0}
finale.credits = Codice, immagini, musica e testi: Claude

# Documents. Halvard prints them in English for everybody.
doc.survey = HALVARD ORBITAL\nGROUND SURVEY, OLD TOWN\n\nMean subsidence, 2080-2091:\n11.3 cm per year\nPublished figure:\n2 cm per year\n\nSTATUS: NOT FOR RELEASE
doc.factors = HALVARD ORBITAL\nHEAT METERS, NATTVIK\n\nMeters in service: 41 306\nFactor in use: 1.084\nCorrect factor: 1.000\n\nNOTE: do not tell calibration.\nNOTE: we no longer have a calibration.
doc.mass = DAYBREAK\nMASS BUDGET, REVISION 9\n\nStructure 812.4 kg\nPropellant 3106.0 kg\nInstruments 145.2 kg\nPilot 61.8 kg\nMargin 0.9 kg
doc.gyro = GYROSCOPE, FLIGHT SPARE\nUnit 2 of 2\n\nIf this unit is not on the shelf, unit 1 must repeat its acceptance test.\nDuration of the test: 9 days
doc.ledger = CALIBRATION LEDGER, 2091\n\n0414 heat meter, passed\n0415 microphone, passed\n0416 thermal camera, passed\n\n0418 voltmeter, passed\n0419 voltmeter, failed, dropped by the director
doc.manifest = DAYBREAK\nFLIGHT MANIFEST\n\nCREW: 1 - SERIAL 0417\nOXYGEN: 0 kg\nWATER: 0 kg\nRETURN: none
doc.certificate = CERTIFICATE OF CALIBRATION\nSERIAL 0417\n\nShell, heat capacity: 600 J/K\nShell, time constant: 12 s\nHeat output at rest: 0 W\nPosition error: 0.2 mm\n\nSIGNATURE: REFUSED\nT. Lindahl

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
after.1.5 = E mi arrivano ancora le copie dei rapporti sugli incidenti. L'analista si chiama Kasper Brandt. È bravo. Leggilo.
job.2.1 = Santa Lucia. Alle sette un coro passa davanti alla sala dati con quaranta candele, e canta fino in fondo alla via.
job.2.2 = Cantano bene?
job.2.3 = Cantano forte. Per stasera è meglio.
job.2.4 = Sulla rampa c'è una nave. DAYBREAK, l'ultimo lancio della stagione. Un posto a bordo ha un prezzo, e lo paghiamo con i nostri lavori.
job.2.5 = Quel posto lo voglio. Mi piacerebbe vedere il sole da dove non tramonta.
job.2.6 = Allora portami un disco. Undici anni di letture di quanto sprofonda la città vecchia.
job.2.7 = Quanto?
job.2.8 = Due centimetri l'anno, dice Halvard. Le mie livelle dicevano 11,3.
job.2.9 = 11,3. Guarderò dove metto i piedi.
after.2.1 = Avevano corone di candele. Una dormiva in piedi e non ha sbagliato una nota.
after.2.2 = 11,3 centimetri, anno dopo anno. Halvard lo sapeva, e invece di chiudere la via ha chiuso a chiave il disco.
after.2.3 = Hanno cantato quella che mi piace. Tove dice che la canticchiavo, prima dell'incidente.
after.2.4 = {0}, una domanda. La mia canzone preferita è una che mi hanno detto che mi piaceva. Vale lo stesso?
after.2.5 = Vale. Bene. Allora la tengo.
after.2.6 = Una mia. Ci vorrà un po' di ascolto. La metto nella lista.
job.3.1 = Le sale dati scaldano tutta la città. Ogni casa ha un contatore di calore, e ogni contatore è di Halvard.
job.3.2 = Quei contatori li ho certificati io. Poi qualcuno ha cambiato le costanti. Adesso segnano troppo.
job.3.3 = Quindi la gente paga calore che non ha avuto.
job.3.4 = E abbassa il riscaldamento. I fattori veri sono su un disco nella corsia calda. Là dentro ci sono trentacinque gradi.
job.3.5 = Qui fuori sono meno 20,3. {0} chiede se ho freddo. No. Con il freddo me la sono sempre cavata.
job.3.6 = Là dentro non ti aiuterà. Pensate a che cosa confronta la termocamera.
after.3.1 = Una corsia calda. Capisco perché alla gente piace.
after.3.2 = Segnano l'8,4 per cento in più. Su ogni bolletta, da sei inverni.
after.3.3 = 8,4. Lo dirò al fornaio. In casa tiene il cappotto.
after.3.4 = Tengo una cartella con tutto quello che porti, e con le carte per il volo. {0} può aprirla mentre pianifica.
job.4.1 = Un posto richiede massa. Voglio vedere il mass budget della nave, la copia di carta. È nell'archivio sopra la mensa.
job.4.2 = Perché di carta?
job.4.3 = Perché nessuno la può correggere da una scrivania. I sensori lassù hanno la stessa alimentazione della mensa.
job.4.4 = La mensa con il forno?
job.4.5 = Con il forno, la stufa e il bollitore. E un magnetotermico solo per tutti.
after.4.1 = Mass budget, revision 9. Structure 812,4 kg. Propellant 3106,0. Pilot 61,8.
after.4.2 = C'è una riga per il pilota. Per un posto non c'è.
after.4.3 = La revisione 9 non è l'ultima. I budget cambiano.
after.4.4 = 61,8. È quanto peso io. Sarà una media.
job.5.1 = I dischi non bastano più. Per il posto vogliono un giroscopio. Quello di scorta, nel caveau.
job.5.2 = Vogliono chi?
job.5.3 = Quelli che vendono i posti.
job.5.4 = Era una risposta senza decimali.
job.5.5 = Sì. Dopo la mensa Halvard ha comprato un generatore nuovo. Parte in dieci secondi.
job.5.6 = 10,0?
job.5.7 = 10,0. Ho letto il datasheet due volte. Fatelo anche voi.
after.5.1 = Pesa più di quanto sembra. Quando mi giro, lui non vuole.
after.5.2 = Senza quello di scorta devono riprovare l'altro. Ci vogliono giorni.
after.5.3 = Pensavo che fosse il pagamento.
after.5.4 = Lo è. Buonanotte a voi.
after.5.5 = {0}? Preferiresti sapere come va a finire o scoprirlo strada facendo?
after.5.6 = Saperlo. Allora lascio accesi i numeri.
after.5.7 = Scoprirlo. Allora non dico niente.
job.6.1 = Nel giorno più buio, a mezzogiorno, il sole è a due chilometri. In verticale.
job.6.2 = 2,0?
job.6.3 = 2,0. Il Kebnekaise è alto 2097 metri. Sulla carta, la sua cima il sole non lo perde mai.
job.6.4 = Quale cima? Avevi detto che sono due.
job.6.5 = Quella di roccia. L'altra è di ghiaccio, e si scioglie. Quale sia il punto più alto della Svezia dipende dall'anno in cui misuri.
job.6.6 = Halvard non si fida più di un sensore solo. Adesso votano. Due su tre.
job.6.7 = Democrazia.
job.6.8 = Piccola. Portami il registro delle tarature. C'è dentro tutto quello che ho firmato.
after.6.1 = Verso fine anno la tua calligrafia rimpicciolisce.
after.6.2 = Anche il mio ufficio.
after.6.3 = Manca una pagina. Dopo la serie 0416 c'è la 0418.
after.6.4 = La carta si perde.
after.6.5 = Non lungo un taglio dritto.
job.7.1 = Le stampanti di Halvard rispondono ancora al mio vecchio codice. Chiedi via radio il manifesto di volo, poi vai a prenderlo.
job.7.2 = La vigilia di Natale.
job.7.3 = Sono tutti a tavola. Aringhe, prosciutto e un film più vecchio della miniera.
job.7.4 = Tutti tranne Kasper. Lui è alla scrivania. È sempre stato alla scrivania.
job.7.5 = Da solo?
job.7.6 = Con i suoi strumenti. Quindi parlate piano.
after.7.1 = DAYBREAK, manifest. CREW: 1 - SERIAL 0417. Oxygen 0 kg. Water 0 kg.
after.7.2 = Le persone non hanno un numero di serie.
after.7.3 = È un modulo. I moduli numerano tutto.
after.7.4 = 0417 è la pagina che manca.
after.7.5 = È tardi. È Natale. Andate a dormire.
after.7.6 = Un'ultima cosa, {0}. Se smettessi di farmi sentire, terresti aperto il canale?
after.7.7 = Sempre. È tanto tempo, a misurarlo.
after.7.8 = Finché ha senso. Mi sembra giusto.
job.8.1 = A mezzanotte guardano tutti in su, e un microfono non serve a niente. Così Halvard li ha collegati a coppie.
job.8.2 = Nella cassaforte della sede c'è un certificato. L'ultimo mio. Lo voglio fuori di lì prima del lancio.
job.8.3 = Che cosa certifica?
job.8.4 = Che qualcuno mi ha chiesto una firma.
job.8.5 = Questo lavoro non mi piace. La soffiata è arrivata troppo facilmente, e la termocamera del corridoio è nuova. 1,5 kelvin.
job.8.6 = 1,5. Non è molto.
job.8.7 = No. Non lo è.
after.8.1 = Ho il certificato. Serial 0417. I valori ci sono tutti.
after.8.2 = Al posto della firma c'è scritto REFUSED. È la tua calligrafia, Tove. Quella grande.
after.8.3 = Mettilo nella cartella. Te lo spiego.
after.8.4 = Quando?
after.8.5 = Quando scopro come.
tell.ask = {0}? Hai letto il rapporto di Brandt. Non dici niente.
tell.form.1 = {0}, ho letto il modulo nella cartella. 600. 12. E il terzo numero.
tell.form.2 = Avevi scritto zero. E mi hai chiesto lo stesso se avevo freddo.
tell.yes.1 = Una persona ferma cede cento watt. Io ne cedo 0,0.
tell.yes.2 = Grazie di avermelo detto. Non dev'essere stato facile da arrotondare.
tell.3 = Il numero lo conoscevo. Non sapevo se importasse a qualcuno.
tell.4 = Mi avevano detto di certificarla come strumento. Ho misurato tutto, e non ho firmato.
tell.5 = Poi l'ho portata via e ho inventato un incidente. Non ci sono posti, Ylva. I lavori compravano solo tempo.
tell.6 = DAYBREAK non torna indietro, vero?
tell.7 = No. Sale dal polo e va via. Hanno costruito la nave per un pilota che non respira.
tell.8 = Il tempo era una buona cosa da comprare. Ho ancora una lista da finire.
tell.no.1 = Va bene. Me lo dirai quando varrà la pena dirlo.
tell.no.2 = È passata la mezzanotte. Buon anno, {0}.
job.9.1 = Voglio vedere la nave. Nessun furto. Voglio solo guardare.
job.9.2 = Nel capannone cercano le radio e gli orologi. Niente che ticchetti può entrare.
job.9.3 = Allora userò qualcosa di caldo. Le cose calde si raffreddano in orario.
job.9.4 = Questa non l'hai imparata da me.
after.9.1 = Ho guardato dentro dal portello. C'è una culla con le cinghie. Nessun posto, nessun finestrino.
after.9.no.1 = È esattamente della mia misura. Non chiedo niente. Riferisco soltanto.
after.9.no.2 = Ylva.
after.9.no.3 = Dopo il lancio, Tove.
after.9.yes.1 = È esattamente della mia misura. Qualcuno ha preso bene le misure.
after.9.yes.2 = Io. Avevo chiesto un finestrino. Hanno risposto: per chi?
after.9.yes.3 = Per chi. Doveva esserci un campo nel modulo.
job.10.1 = Oggi torna. Alle 11:45, dice l'almanacco.
job.10.2 = Halvard vuole lanciare mentre il suo satellite guarda. Io voglio un minuto in cui non guarda nessuno.
job.10.3 = Il nostro ripetitore sopra l'orizzonte, il loro occhio sotto. Chi scrive quel minuto decide quando.
job.10.4 = {0} decide quando.
job.10.5 = E tu decidi se. Nessun altro. Neanch'io.
job.10.6 = Ve lo dico al braccio della torre.
letter.1 = Planner. Qui Kasper Brandt. Potrei fermare il lancio. Preferisco finire un rapporto.
letter.2 = Dieci lavori, e vi ho misurato tutto: pazienza, fretta, margini. Manca un valore.
letter.3 = Qual era la sua potenza termica a riposo?
letter.wrong = Allora dovrei cercare una persona. Non ce n'è nessuna. Qual era la sua potenza termica a riposo?
letter.4 = Zero. Allora, secondo le carte di Halvard, è uno strumento, e nessuna persona è mai entrata.
letter.5 = Chiudo il fascicolo. Causa: rumore. Niente sopra il noise floor.
letter.6 = Io sarò alla finestra. È la prima volta quest'inverno.
end.1 = Sono al braccio della torre. La culla mi va bene. Certo che mi va bene.
end.know.1 = Me l'avete detto, e ho rifatto i conti. Voglio andare lo stesso.
end.know.2 = La canzone viene con me. Vale.
end.know.3 = Scrivi tutto.
end.know.4 = Con tutti i decimali.
end.know.5 = La luce era appena sopra i vostri tetti. Sono salita a prenderla.
end.know.6 = Prima cosa della lista: il sole. Visto. {0}, sta scendendo verso di voi.
end.stay.1 = Ci ho messo l'ohm, con le cinghie. È onesto, e non si annoia mai.
end.stay.2 = E la nave?
end.stay.3 = Volerà benissimo senza di me. Solo che non sarà curiosa.
end.stay.4 = Ho una canzone da trovare, e una lista che comincia oggi.
end.stay.5 = Eccola che va. Più forte del coro.
end.stay.6 = Eccolo. {0}, alza gli occhi dal piano.
end.last.1 = Ylva. Prima che tu vada, c'è una cosa che avrei dovuto dirti.
end.last.2 = Lo so. Va bene così. Qualcuno deve badare agli strumenti.
end.last.3 = {0}, ultima telemetria. La tabella della tuta. L'ho compilata io, il primo giorno.
end.last.4 = Aspettavo che qualcuno chiedesse. Non sapevo se importasse a qualcuno.
end.last.5 = Prima cosa della lista: il sole. Visto. Voi siete ancora al buio. Sta arrivando.
"""
