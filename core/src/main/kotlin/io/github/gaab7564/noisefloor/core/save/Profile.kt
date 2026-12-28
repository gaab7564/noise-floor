package io.github.gaab7564.noisefloor.core.save

import io.github.gaab7564.noisefloor.core.sim.Step
import io.github.gaab7564.noisefloor.core.story.Question
import io.github.gaab7564.noisefloor.core.text.Language

/** Where the saved game lives. The platform decides how; writing must never leave half a file behind. */
interface Storage {
    fun read(): String?

    fun write(text: String)
}

class Settings {
    var language = Language.ENGLISH

    /** Volumes and text speed go from 0 to [MAX]. */
    var music = 7
    var effects = 7
    var textSpeed = 6
    var calmEffects = false

    companion object {
        const val MAX = 10
    }
}

/** How the title screen looks after the end of a game. */
enum class Memory { NONE, DISTANCE, DAYLIGHT }

/** A circle drawn with the compass. Positions and radius are in metres. */
data class Circle(val x: Double, val y: Double, val radius: Double)

/** A note on the map. */
data class Note(val x: Double, val y: Double, val text: String)

/** A marker on the time line. */
data class Marker(val second: Int, val text: String)

/** What the player has written on the planning screen. */
class Draft {
    val steps = ArrayList<Step>()
    val circles = ArrayList<Circle>()
    val notes = ArrayList<Note>()
    val markers = ArrayList<Marker>()

    /** What was chosen for each measurement with the probe. The results follow from the mission. */
    val measures = ArrayList<Int>()

    fun clear() {
        steps.clear()
        circles.clear()
        notes.clear()
        markers.clear()
        measures.clear()
    }
}

/**
 * Everything that survives when the app is closed.
 *
 * The file has one "key=value" for each line, so an unknown key from a newer version can simply be
 * skipped. Texts typed by the player are escaped.
 */
class Profile {
    val settings = Settings()

    /** False until the first new game. */
    var started = false
    var callsign = ""

    /** Where to resume: the name of the stage of the story and the line reached in it. */
    var stage = ""
    var line = 0

    /** The last stage ever reached. It stays when the player goes back to an earlier mission. */
    var furthest = ""

    /** What the current stage asks once more although it already has an answer: a question or the [CALLSIGN]. */
    var again = ""

    var mission = 1
    var variant = 0

    /** Failed plans in the current mission. */
    var failures = 0

    /** Hints already asked for in the current mission. */
    var hints = 0

    /** Manual pages already opened once. The others are marked as new. */
    val pagesRead = LinkedHashSet<String>()

    /** Answers given in the story, by the name of the question. */
    val answers = LinkedHashMap<String, Int>()

    /** What is written in the empty fields of the form in the folder. */
    val form = arrayOf("", "", "")

    /** True if the form was right when the eighth plan was committed. */
    var hadGuessed = false

    /** What was typed in the last console. */
    var launchMinute = 0

    /** What the title screen remembers of the last game that was finished. A new game does not erase it. */
    var memory = Memory.NONE

    /** When the last game was finished, in milliseconds since 1970. */
    var finishedAt = 0L

    val draft = Draft()

    val wasTold: Boolean get() = hadGuessed || answers["tell"] == 0

    /** False until there is something to continue, to play again or to delete. */
    val hasProgress: Boolean get() = started || stage.isNotEmpty()

    fun hasAnswered(question: Question): Boolean =
        again != question.id && answers[question.id].let { it != null && (!question.isNumber || it == 0) }

    fun answer(question: Question, value: Int) {
        answers[question.id] = value
        again = ""
    }

    val needsCallsign: Boolean get() = callsign.isEmpty() || again == CALLSIGN

    fun sign(name: String) {
        callsign = name
        again = ""
    }

    /** Forgets the game but not the settings. */
    fun restart() {
        started = true
        callsign = ""
        stage = ""
        line = 0
        furthest = ""
        again = ""
        pagesRead.clear()
        answers.clear()
        form.fill("")
        hadGuessed = false
        launchMinute = 0
        startMission(1)
    }

    /** Forgets everything but the settings, as if the game had never been opened. */
    fun erase() {
        restart()
        started = false
        memory = Memory.NONE
        finishedAt = 0L
    }

    /** After the last page there is nothing to continue. */
    fun finish(memory: Memory, now: Long) {
        started = false
        this.memory = memory
        finishedAt = now
    }

    fun startMission(number: Int) {
        mission = number
        variant = 0
        failures = 0
        hints = 0
        draft.clear()
    }

    /** Moves on to the next set of numbers. The steps stay as a draft; the measures are no longer true. */
    fun burnPlan(variants: Int) {
        failures++
        variant = (variant + 1) % variants
        draft.circles.clear()
        draft.notes.clear()
        draft.markers.clear()
        draft.measures.clear()
    }

    fun encode(): String = buildString {
        fun put(key: String, value: Any) {
            append(key).append('=').append(value).append('\n')
        }
        put("version", VERSION)
        put("language", settings.language.code)
        put("music", settings.music)
        put("effects", settings.effects)
        put("textSpeed", settings.textSpeed)
        put("calmEffects", settings.calmEffects)
        put("started", started)
        put("callsign", escape(callsign))
        put("stage", stage)
        put("line", line)
        put("furthest", furthest)
        put("again", again)
        put("mission", mission)
        put("variant", variant)
        put("failures", failures)
        put("hints", hints)
        put("pagesRead", pagesRead.joinToString(" "))
        answers.forEach { (question, answer) -> put("answer", "$question $answer") }
        put("form", form.joinToString(";"))
        put("hadGuessed", hadGuessed)
        put("launchMinute", launchMinute)
        put("memory", memory.name)
        put("finishedAt", finishedAt)
        put("steps", draft.steps.joinToString(";") { it.encode() })
        put("measures", draft.measures.joinToString(" "))
        draft.circles.forEach { put("circle", "${it.x} ${it.y} ${it.radius}") }
        draft.notes.forEach { put("note", "${it.x} ${it.y} ${escape(it.text)}") }
        draft.markers.forEach { put("marker", "${it.second} ${escape(it.text)}") }
    }

    private fun decodeLine(key: String, value: String) {
        when (key) {
            "language" -> settings.language = Language.entries.first { it.code == value }
            "music" -> settings.music = value.toInt().coerceIn(0, Settings.MAX)
            "effects" -> settings.effects = value.toInt().coerceIn(0, Settings.MAX)
            "textSpeed" -> settings.textSpeed = value.toInt().coerceIn(0, Settings.MAX)
            "calmEffects" -> settings.calmEffects = value.toBoolean()
            "started" -> started = value.toBoolean()
            "callsign" -> callsign = unescape(value)
            "stage" -> stage = value
            "line" -> line = value.toInt()
            "furthest" -> furthest = value
            "again" -> again = value
            "mission" -> mission = value.toInt()
            "variant" -> variant = value.toInt()
            "failures" -> failures = value.toInt()
            "hints" -> hints = value.toInt()
            "pagesRead" -> pagesRead += value.split(" ").filter { it.isNotEmpty() }
            "answer" -> value.split(" ").let { (question, answer) -> answers[question] = answer.toInt() }
            "form" -> value.split(";").forEachIndexed { index, text -> form[index] = text }
            "hadGuessed" -> hadGuessed = value.toBoolean()
            "launchMinute" -> launchMinute = value.toInt()
            "memory" -> memory = Memory.entries.first { it.name == value }
            "finishedAt" -> finishedAt = value.toLong()
            "steps" -> draft.steps += value.split(";").filter { it.isNotEmpty() }.map { Step.decode(it) }
            "measures" -> draft.measures += value.split(" ").filter { it.isNotEmpty() }.map { it.toInt() }
            "circle" -> value.split(" ").map { it.toDouble() }.let { (x, y, radius) -> draft.circles += Circle(x, y, radius) }
            "note" -> value.split(" ", limit = 3).let { (x, y, text) ->
                draft.notes += Note(x.toDouble(), y.toDouble(), unescape(text))
            }
            "marker" -> value.split(" ", limit = 2).let { (second, text) ->
                draft.markers += Marker(second.toInt(), unescape(text))
            }
        }
    }

    companion object {
        private const val VERSION = 1

        /** Stands for the callsign among the names of the questions. */
        const val CALLSIGN = "callsign"

        /** Reads a saved game. A damaged file gives a new profile instead of a game that cannot start. */
        fun decode(text: String?): Profile {
            val profile = Profile()
            if (text == null) return profile
            return try {
                for (line in text.lineSequence()) {
                    if ('=' in line) profile.decodeLine(line.substringBefore('='), line.substringAfter('='))
                }
                profile
            } catch (_: RuntimeException) {
                Profile()
            }
        }

        private fun escape(text: String) = text.replace("%", "%25").replace("\n", "%0A")

        private fun unescape(text: String) = text.replace("%0A", "\n").replace("%25", "%")
    }
}
