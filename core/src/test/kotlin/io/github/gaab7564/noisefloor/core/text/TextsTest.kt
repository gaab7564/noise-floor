package io.github.gaab7564.noisefloor.core.text

import io.github.gaab7564.noisefloor.core.story.Script
import io.github.gaab7564.noisefloor.core.story.Scene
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
        for (scene in Script.stages.filterIsInstance<Scene>()) for (line in scene.lines) {
            for (table in tables) assertTrue(table.has(line.key), line.key)
        }
    }

    @Test
    fun `numbers follow the language`() {
        assertEquals("\u22120.4", Texts(Language.ENGLISH).number(-0.36, 1))
        assertEquals("12,50", Texts(Language.ITALIAN).number(12.5, 2))
        assertEquals("0", Texts(Language.ENGLISH).number(-0.2, 0))
    }
}
