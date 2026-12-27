package io.github.gaab7564.noisefloor.core.save

import io.github.gaab7564.noisefloor.core.sim.Step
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

    fun clear() {
        steps.clear()
        circles.clear()
        notes.clear()
        markers.clear()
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

    var mission = 1
    var variant = 0

    /** Failed plans in the current mission. */
    var failures = 0

    /** Hints already asked for in the current mission. */
    var hints = 0

    /** Manual pages already opened once. The others are marked as new. */
    val pagesRead = LinkedHashSet<String>()

    val draft = Draft()

    /** Forgets the game but not the settings. */
    fun restart() {
        started = true
        callsign = ""
        stage = ""
        line = 0
        pagesRead.clear()
        startMission(1)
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
        put("mission", mission)
        put("variant", variant)
        put("failures", failures)
        put("hints", hints)
        put("pagesRead", pagesRead.joinToString(" "))
        put("steps", draft.steps.joinToString(";") { it.encode() })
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
            "mission" -> mission = value.toInt()
            "variant" -> variant = value.toInt()
            "failures" -> failures = value.toInt()
            "hints" -> hints = value.toInt()
            "pagesRead" -> pagesRead += value.split(" ").filter { it.isNotEmpty() }
            "steps" -> draft.steps += value.split(";").filter { it.isNotEmpty() }.map { Step.decode(it) }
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
