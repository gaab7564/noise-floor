package io.github.gaab7564.noisefloor.core.translate

import io.github.gaab7564.noisefloor.core.text.Language
import java.io.InputStream

/**
 * Translates into English without leaving the phone. The models are files of Firefox Translations: see
 * CREDITS.md. One that is loaded takes about 25 MB of memory, so nobody should keep it for long.
 */
class Translator(model: InputStream, vocabulary: InputStream) {
    private val network = model.use { Network(it.buffered()) }
    private val vocabulary = vocabulary.use { Vocabulary.read(it) }

    /**
     * Keeps the lines as they are and translates one sentence at a time.
     *
     * @param onProgress is told how much is done, from 0 to 1
     * @param isStopped is asked often; after a yes the result makes no sense
     */
    fun translate(text: String, onProgress: (Float) -> Unit = {}, isStopped: () -> Boolean = { false }): String {
        var done = 0
        return text.lines().joinToString("\n") { line ->
            val sentences = line.split(SENTENCE_END)
            val translated = sentences.map { sentence ->
                translateSentence(sentence, isStopped).also {
                    done += sentence.length + 1
                    onProgress((done.toFloat() / text.length).coerceAtMost(1f))
                }
            }
            translated.filter { it.isNotEmpty() }.joinToString(" ")
        }
    }

    private fun translateSentence(sentence: String, isStopped: () -> Boolean): String {
        if (sentence.isBlank() || isStopped()) return ""
        return vocabulary.encode(sentence).chunked(LONGEST).joinToString(" ") { vocabulary.decode(network.translate(it, vocabulary.end, isStopped)) }
    }

    companion object {
        /** The languages that have a model. English needs none. */
        private val LANGUAGES = setOf(Language.ITALIAN, Language.SWEDISH)

        fun isFor(language: Language): Boolean = language in LANGUAGES

        fun load(language: Language): Translator = Translator(open("${language.code}.bin"), open("${language.code}.spm"))

        private fun open(name: String): InputStream =
            checkNotNull(Translator::class.java.getResourceAsStream("/translate/$name")) { "missing file $name" }

        private val SENTENCE_END = Regex("(?<=[.?!…:;])\\s+")

        /** The network has never seen longer sentences, in pieces. */
        private const val LONGEST = 100
    }
}
