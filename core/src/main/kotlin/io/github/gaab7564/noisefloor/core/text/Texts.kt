package io.github.gaab7564.noisefloor.core.text

import java.math.RoundingMode
import java.math.BigDecimal

/** To add a language, write its table and list it here. */
enum class Language(val code: String, val label: String, val decimalSeparator: Char, internal val source: String) {
    ENGLISH("en", "English", '.', ENGLISH_TABLE),
    ITALIAN("it", "Italiano", ',', ITALIAN_TABLE),
}

/**
 * All the texts of one language.
 *
 * The tables are plain text with one "key = value" for each line. In a value, "\n" starts a new line and
 * {0}, {1}... are replaced by arguments. Empty lines and lines that start with # are ignored.
 */
class Texts(val language: Language) {
    private val values: Map<String, String> = parse(language.source)

    val keys: Set<String> get() = values.keys

    operator fun get(key: String): String = checkNotNull(values[key]) { "missing text: $key" }

    fun has(key: String): Boolean = key in values

    fun format(key: String, vararg arguments: Any): String {
        var text = get(key)
        arguments.forEachIndexed { index, argument -> text = text.replace("{$index}", argument.toString()) }
        return text
    }

    /** Fixed number of decimals, the separator of the language and a real minus sign. */
    fun number(value: Double, decimals: Int): String {
        val rounded = BigDecimal(value).setScale(decimals, RoundingMode.HALF_UP)
        val digits = rounded.abs().toPlainString().replace('.', language.decimalSeparator)
        return if (rounded.signum() < 0) MINUS + digits else digits
    }

    companion object {
        const val MINUS = "\u2212"
        private const val NO_BREAK_SPACE = '\u00A0'

        internal fun parse(source: String): Map<String, String> {
            val values = LinkedHashMap<String, String>()
            for (line in source.lineSequence()) {
                val text = line.trim()
                if (text.isEmpty() || text.startsWith("#")) continue
                val key = text.substringBefore(" =")
                require(values.put(key, text.substringAfter(" =").trim().replace("\\n", "\n").replace('~', NO_BREAK_SPACE)) == null) { "repeated key: $key" }
            }
            return values
        }
    }
}
