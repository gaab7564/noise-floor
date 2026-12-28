package io.github.gaab7564.noisefloor.core.issue

import io.github.gaab7564.noisefloor.core.missions.Missions
import io.github.gaab7564.noisefloor.core.save.Profile
import io.github.gaab7564.noisefloor.core.story.Script
import java.net.URLEncoder

/** Each kind has its own form in .github/ISSUE_TEMPLATE, which adds the label. */
enum class IssueKind(val tag: String, val template: String) {
    BUG("Bug", "bug_report.yml"),
    IMPROVEMENT("Improvement", "improvement.yml"),
}

/**
 * What a report is about: the end of its title.
 *
 * @property name the end of the key of its label; those of the missions are all the same
 * @property mission zero if it is not about a mission
 */
class IssueTopic private constructor(val name: String, val title: String, val mission: Int = 0) {
    companion object {
        val GAME = IssueTopic("game", "Game")

        private val GENERAL = listOf(
            GAME,
            IssueTopic("story", "Story"),
            IssueTopic("planning", "Planning"),
            IssueTopic("calculator", "Calculator"),
            IssueTopic("manual", "Manual"),
            IssueTopic("sound", "Sound"),
            IssueTopic("settings", "Settings"),
            IssueTopic("language", "Language"),
            IssueTopic("reports", "Reports"),
        )

        /** Missions are named by number only, and never those that are still to come, so nothing is given away. */
        fun all(profile: Profile): List<IssueTopic> =
            GENERAL + (1..Script.missionsReached(profile)).map { IssueTopic("mission", "Mission $it", it) }
    }
}

/** The machine the game runs on. Nothing else about it is ever read. */
class Phone(val gameVersion: String, val androidVersion: String, val model: String)

/**
 * What the player wants to tell the developers. The game never sends it: it only prepares the address of a
 * page of GitHub where everything is already written, or a text to copy.
 *
 * Titles and [details] are always in English, like the pages they end up on.
 */
class IssueReport(kind: IssueKind, topic: IssueTopic, written: String, phone: Phone, profile: Profile) {
    val title: String = "[${kind.tag}] ${topic.title}"

    /** What the player wrote, as much as the address can hold. */
    val text: String = limited(tidy(written))

    val isCut: Boolean = text.length < tidy(written).length

    val details: String = listOf(
        "Game version" to phone.gameVersion,
        "Android version" to phone.androidVersion,
        "Phone" to phone.model,
        "Language" to profile.settings.language.name.lowercase().replaceFirstChar { it.uppercase() },
        "Mission" to if (profile.started) "${profile.mission}" else "none",
        "Variant" to if (profile.started) "${profile.variant + 1} of ${Missions.VARIANTS}" else "none",
    ).joinToString("\n") { (name, value) -> "$name: $value" }

    /** The names after "template" and "title" are those of the fields of the form. */
    val address: String = "https://$ISSUES/new?" + listOf(
        "template" to kind.template,
        "title" to title,
        "description" to text,
        "details" to details,
    ).joinToString("&") { (name, value) -> "$name=${encode(value)}" }

    /** The same things for those who prefer to paste them. */
    val plainText: String = "$title\n\n$text\n\n$details\n"

    companion object {
        /** Where the reports are, for people. */
        const val ISSUES = "github.com/gaab7564/noise-floor/issues"

        /** Longest text, in characters. */
        const val MAX_LENGTH = 1000

        /**
         * Longest text once it is encoded, which makes some alphabets nine times longer. Whoever has to log in
         * first gets the address encoded a second time, and servers refuse what is longer than about 8000.
         */
        const val MAX_ENCODED = 3000

        /** False if a text would be cut. */
        fun fits(text: String): Boolean = limited(text).length == text.length

        private fun tidy(text: String) = text.replace("\r\n", "\n").replace('\t', ' ').trim()

        private fun limited(text: String): String {
            var length = 0
            var encoded = 0
            while (length < text.length) {
                val next = length + Character.charCount(text.codePointAt(length))
                encoded += encode(text.substring(length, next)).length
                if (next > MAX_LENGTH || encoded > MAX_ENCODED) break
                length = next
            }
            return text.substring(0, length)
        }

        private fun encode(text: String): String = URLEncoder.encode(text, "UTF-8").replace("+", "%20")
    }
}
