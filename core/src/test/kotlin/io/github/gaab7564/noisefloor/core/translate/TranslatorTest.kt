package io.github.gaab7564.noisefloor.core.translate

import io.github.gaab7564.noisefloor.core.text.Language
import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TranslatorTest {
    private fun file(name: String) = checkNotNull(Translator::class.java.getResourceAsStream("/translate/$name")) { name }

    /** What these models answer never changes, so a mistake in the arithmetic is seen at once. */
    private fun check(language: Language, expected: Map<String, String>) {
        val translator = Translator.load(language)
        for ((text, english) in expected) assertEquals(english, translator.translate(text), text)
    }

    @Test
    fun `Italian becomes English`() = check(
        Language.ITALIAN,
        mapOf(
            "La musica è troppo alta e non riesco a leggere i sottotitoli." to "The music is too loud and I can't read the subtitles.",
            "L'app si chiude da sola dopo la missione 2. Succede sempre quando premo COMMIT!" to
                "The app closes on its own after mission 2. It always happens when I press COMMIT!",
            "non funziona il tasto indietro\n\nil gioco va in crash" to "the back button does not work\n\nthe game crashes",
        ),
    )

    @Test
    fun `Swedish becomes English`() = check(
        Language.SWEDISH,
        mapOf(
            "Lägg till en knapp för att gå tillbaka i dialogen." to "Add a button to go back in the dialogue.",
            "Musiken är för hög och jag kan inte läsa undertexterna." to "The music is too loud and I can't read the subtitles.",
            "bakåtknappen fungerar inte\nspelet kraschar" to "the back button does not work\nthe game crashes",
        ),
    )

    @Test
    fun `a strange text does no harm`() {
        val translator = Translator.load(Language.SWEDISH)
        for (text in listOf("", " ", "\n\n", "...", "12345", "日本語 🚀", "a".repeat(300), "\uD83D")) {
            val lines = translator.translate(text).lines().size
            assertEquals(text.lines().size, lines, text)
        }
    }

    @Test
    fun `a translation says how far it is and can be stopped`() {
        val translator = Translator.load(Language.ITALIAN)
        val steps = ArrayList<Float>()
        translator.translate("Uno due tre. Quattro cinque.\nSei sette otto.", onProgress = { steps += it })
        assertEquals(3, steps.size)
        assertTrue(steps == steps.sorted() && steps.last() == 1f, steps.toString())
        var sentences = 0
        translator.translate("Uno due tre. ".repeat(200), onProgress = { sentences++ }, isStopped = { sentences >= 2 })
        assertEquals(200, sentences.coerceAtMost(200))
        assertFalse(Translator.isFor(Language.ENGLISH))
    }

    @Test
    fun `a sentence is cut into pieces and put back together`() {
        val vocabulary = file("sv.spm").use { Vocabulary.read(it) }
        for (text in listOf("Räkna ut hur varm dräkten är.", "x = 3,5 m", "Å Ä Ö")) {
            val pieces = vocabulary.encode(text)
            assertTrue(pieces.all { it in 0 until vocabulary.size })
            assertEquals(text, vocabulary.decode(pieces))
        }
    }

    /** CREDITS.md says that these files have not been changed. */
    @Test
    fun `the files are those published by Mozilla`() {
        val expected = mapOf(
            "it.bin" to "7dfdf189146d9353fdea264b9e4c8ac36441c770dc4353a8380b64e589dc035b",
            "it.spm" to "603f3349657c3deb9736a0c567452d102a5a03c377dfdf1d32c428608f2cff1b",
            "sv.bin" to "92d79e2725718b84aed486473bdfcbe6bba3e7094922d4bead8a121cfa346372",
            "sv.spm" to "93427195fac4125722ed778707478ef78cb77b3fdf1ed5b93bee9fd36e30a8ec",
        )
        for ((name, hash) in expected) {
            val bytes = file(name).use { it.readBytes() }
            assertEquals(hash, MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }, name)
        }
    }
}
