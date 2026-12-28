package io.github.gaab7564.noisefloor.core.issue

import io.github.gaab7564.noisefloor.core.missions.Missions
import io.github.gaab7564.noisefloor.core.save.Profile
import io.github.gaab7564.noisefloor.core.text.Language
import java.io.File
import java.net.URI
import java.net.URLDecoder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IssueReportTest {
    private val phone = Phone("1.2.3", "16", "Model & Co. #1")

    private fun report(text: String, kind: IssueKind = IssueKind.BUG, topic: IssueTopic = IssueTopic.GAME, edit: Profile.() -> Unit = {}) =
        IssueReport(kind, topic, text, phone, Profile().also(edit))

    /** Reads an address as a server does. */
    private fun fields(report: IssueReport): Map<String, String> {
        val address = URI(report.address)
        assertEquals("https", address.scheme)
        assertEquals("github.com", address.host)
        assertEquals("/gaab7564/noise-floor/issues/new", address.path)
        return address.rawQuery.split("&").associate { it.substringBefore("=") to URLDecoder.decode(it.substringAfter("="), "UTF-8") }
    }

    @Test
    fun `the address has everything that is on the screen and nothing else`() {
        val text = "100% wrong & odd: a=b?c#d + \"quotes\"\nè così… 日本 🚀 </textarea>"
        val report = report(text) {
            startMission(3)
            started = true
            variant = 1
            callsign = "SECRET"
            settings.language = Language.ITALIAN
        }
        val details = "Game version: 1.2.3\nAndroid version: 16\nPhone: Model & Co. #1\nLanguage: Italian\nMission: 3\nVariant: 2 of 3"
        assertEquals(
            mapOf("template" to "bug_report.yml", "title" to "[Bug] Game", "description" to text, "details" to details),
            fields(report),
        )
        assertEquals("[Bug] Game\n\n$text\n\n$details\n", report.plainText)
        assertFalse(report.isCut)
        assertFalse("SECRET" in report.address + report.plainText)
    }

    @Test
    fun `without a game there is no mission`() {
        val report = report("More music", IssueKind.IMPROVEMENT)
        assertEquals("[Improvement] Game", report.title)
        assertTrue(IssueTopic.all(Profile()).none { it.mission > 0 })
        assertTrue(report.details.endsWith("Mission: none\nVariant: none"))
        assertEquals("improvement.yml", fields(report)["template"])
    }

    @Test
    fun `the title says what the report is about`() {
        val profile = Profile().also {
            it.started = true
            it.startMission(3)
        }
        val topics = IssueTopic.all(profile)
        assertEquals(listOf("Mission 1", "Mission 2", "Mission 3"), topics.filter { it.mission > 0 }.map { it.title })
        assertEquals(topics.size, topics.map { it.title }.toSet().size)
        for (kind in IssueKind.entries) for (topic in topics) {
            assertEquals("[${kind.tag}] ${topic.title}", fields(report("x", kind, topic))["title"])
        }
        profile.startMission(Missions.count)
        assertEquals(Missions.count, IssueTopic.all(profile).count { it.mission > 0 })
    }

    @Test
    fun `an address is never too long`() {
        for (letter in listOf("a", " ", "\n", "è", "%", "日", "🚀", "\uD83D")) {
            val written = "." + letter.repeat(20_000) + "."
            val report = report(written)
            assertTrue(report.isCut)
            assertFalse(IssueReport.fits(written))
            assertTrue(IssueReport.fits(report.text))
            assertTrue(report.text.isNotEmpty() && report.text.length <= IssueReport.MAX_LENGTH)
            assertTrue(written.startsWith(report.text))
            assertTrue(report.address.length < 4000)
            // A login page gets the address as a value of its own.
            assertTrue(java.net.URLEncoder.encode(report.address, "UTF-8").length < 6500)
            if (letter == "🚀") assertEquals(report.text, fields(report)["description"])
        }
        assertEquals("a".repeat(1000), report("a".repeat(1000)).text)
        assertFalse(report("a".repeat(1000)).isCut)
    }

    @Test
    fun `spaces around the text do not count`() {
        val report = report("\r\n  one\r\n\ttwo \n ")
        assertEquals("one\n two", report.text)
        assertFalse(report.isCut)
        assertEquals("", report("  \n").text)
    }

    /** The names in the address must be those in the forms, or GitHub ignores them. */
    @Test
    fun `the forms on GitHub have the fields of the address`() {
        val labels = mapOf(IssueKind.BUG to "bug", IssueKind.IMPROVEMENT to "enhancement")
        for (kind in IssueKind.entries) {
            val form = File("../.github/ISSUE_TEMPLATE/${kind.template}").readText()
            for (line in listOf("labels: [\"${labels[kind]}\"]", "    id: description", "    id: details")) {
                assertEquals(1, form.lines().count { it == line }, "${kind.template}: $line")
            }
        }
        for (kind in IssueKind.entries) assertEquals(setOf("template", "title", "description", "details"), fields(report("x", kind)).keys)
    }
}
