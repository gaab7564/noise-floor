package io.github.gaab7564.noisefloor.core.text

import io.github.gaab7564.noisefloor.core.calc.Expression
import io.github.gaab7564.noisefloor.core.save.Profile
import io.github.gaab7564.noisefloor.core.story.Ending
import io.github.gaab7564.noisefloor.core.story.Scene
import io.github.gaab7564.noisefloor.core.story.Script
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TextsTest {
    private val tables = Language.entries.map { Texts(it) }

    @Test
    fun `every table has the same keys`() {
        for (table in tables) assertEquals(tables[0].keys, table.keys, table.language.label)
    }

    @Test
    fun `every table has the same placeholders`() {
        for (key in tables[0].keys) {
            val expected = placeholders(tables[0][key])
            for (table in tables) assertEquals(expected, placeholders(table[key]), "$key in ${table.language.label}")
        }
    }

    private fun placeholders(text: String) = Regex("""\{\d}""").findAll(text).map { it.value }.sorted().toList()

    @Test
    fun `the script has a text for every line`() {
        // The lines depend on the answers, so every combination is tried.
        for (answers in 0 until 16) {
            val profile = Profile().apply { restart() }
            listOf("song", "end", "channel", "tell").forEachIndexed { bit, id -> profile.answers[id] = answers shr bit and 1 }
            profile.answers["heat"] = 0
            val lines = Script.stages.filterIsInstance<Scene>().flatMap { it.lines(profile) } + Ending.of(profile).let { it.before + it.flight + it.close }
            for (line in lines) for (table in tables) assertTrue(table.has(line.key), line.key)
        }
    }

    @Test
    fun `the texts are short enough to be read`() {
        for (table in tables) {
            val spoken = table.keys.filter { it.substringBefore('.') in setOf("open", "job", "after", "tell", "letter", "end", "brandt", "doc") }
            assertTrue(spoken.sumOf { key -> table[key].split(' ').size } <= 4000, table.language.label)
        }
    }

    @Test
    fun `numbers follow the language`() {
        assertEquals("\u22120.4", Texts(Language.ENGLISH).number(-0.36, 1))
        assertEquals("12,50", Texts(Language.ITALIAN).number(12.5, 2))
        assertEquals("0", Texts(Language.ENGLISH).number(-0.2, 0))
    }

    @Test
    fun `calculated numbers are never too long`() {
        val english = Texts(Language.ENGLISH)
        val expected = mapOf(
            0.0 to "0", 42.0 to "42", -0.5 to "\u22120.5", 1.0 / 3 to "0.333333", 1234567.0 to "1234570", 9.87654e9 to "9876540000",
            1e10 to "1×10^10", -1.0e100 to "\u22121×10^100", 1.234567e-5 to "0.00001235", 1.234567e-6 to "1.23457×10^\u22126", 9.999999e9 to "1×10^10",
        )
        for ((value, text) in expected) assertEquals(text, english.precise(value))
        assertEquals("1,5×10^12", Texts(Language.ITALIAN).precise(1.5e12))
        for (value in listOf(Double.MAX_VALUE, -Double.MAX_VALUE, Double.MIN_VALUE, -1.23456789e-300)) assertTrue(english.precise(value).length <= 16)
    }

    @Test
    fun `the calculator reads what it writes`() {
        for (table in tables) for (value in listOf(1.5e12, -2.5e-9, 1e300, 0.001, 123456.0)) {
            assertEquals(1.0, Expression.evaluate(table.precise(value))!! / value, 1e-5)
        }
    }
}
