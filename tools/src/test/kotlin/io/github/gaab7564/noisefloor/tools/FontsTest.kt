package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.core.text.Texts
import io.github.gaab7564.noisefloor.ui.gfx.Font
import kotlin.test.Test
import kotlin.test.assertEquals

class FontsTest {
    @Test
    fun `the fonts have every character`() {
        val used = Language.entries.flatMap { language -> Texts(language).let { texts -> texts.keys.flatMap { texts[it].toList() } } }
        val required = "ÀÈÉÌÒÙàèéìòùåäöÅÄÖΔΣτθΩπ«»°²√≥−×÷·≤₁"
        for (font in Font.ALL) {
            val missing = (used + required.toList()).toSet().filter { it != '\n' && !font.has(it) }
            assertEquals("", missing.joinToString(""), "advance ${font.advance}")
        }
    }
}
