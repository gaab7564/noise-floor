package io.github.gaab7564.noisefloor.core.text

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** To add a language, write its table and list it here. */
enum class Language(val code: String, val label: String, val decimalSeparator: Char, internal val source: String) {
    ENGLISH("en", "English", '.', ENGLISH_TABLE),
    ITALIAN("it", "Italiano", ',', ITALIAN_TABLE),
    SWEDISH("sv", "Svenska", ',', SWEDISH_TABLE),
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

    /**
     * Up to six significant digits, without useless zeros. Numbers that are too large or too small to be read
     * at a glance get a power of ten, written so that the calculator understands it.
     */
    fun precise(value: Double): String {
        if (value == 0.0) return "0"
        val rounded = BigDecimal(value).round(MathContext(SIGNIFICANT)).stripTrailingZeros()
        val exponent = rounded.precision() - rounded.scale() - 1
        if (exponent in SMALLEST_PLAIN..LARGEST_PLAIN) return number(rounded.toDouble(), rounded.scale().coerceIn(0, MOST_DECIMALS))
        val factor = rounded.movePointLeft(exponent)
        return number(factor.toDouble(), factor.scale().coerceAtLeast(0)) + "×10^" + number(exponent.toDouble(), 0)
    }

    companion object {
        private const val SIGNIFICANT = 6
        private const val MOST_DECIMALS = 8

        /** Powers of ten between which a number is written with all its zeros. */
        private const val SMALLEST_PLAIN = -5
        private const val LARGEST_PLAIN = 9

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
