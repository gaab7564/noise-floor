package io.github.gaab7564.noisefloor.core.calc

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Evaluates what is typed on the calculator: + − × ÷ ^, brackets, π and a few functions. Both decimal
 * separators are accepted, missing closing brackets are added at the end, and a product sign can be left
 * out before a bracket, a function or π.
 */
class Expression private constructor(private val text: String) {
    private var position = 0

    private fun sum(): Double {
        var result = product()
        while (true) {
            result = when {
                take('+') -> result + product()
                take('-') -> result - product()
                else -> return result
            }
        }
    }

    private fun product(): Double {
        var result = signed()
        while (true) {
            result = when {
                take('*') -> result * signed()
                take('/') -> result / signed()
                startsFactor() -> result * power()
                else -> return result
            }
        }
    }

    /** The sign binds less tightly than the power, as on paper: -2^2 is -4. */
    private fun signed(): Double = if (take('-')) -signed() else if (take('+')) signed() else power()

    private fun power(): Double {
        val base = factor()
        return if (take('^')) base.pow(signed()) else base
    }

    private fun factor(): Double {
        for ((name, function) in FUNCTIONS) {
            if (text.startsWith(name, position)) {
                position += name.length
                return function(factor())
            }
        }
        if (take('(')) {
            val result = sum()
            if (!take(')') && position < text.length) throw ArithmeticException()
            return result
        }
        if (take('π')) return PI
        return number()
    }

    private fun number(): Double {
        val start = position
        while (position < text.length && (text[position].isDigit() || text[position] == '.')) position++
        return text.substring(start, position).toDoubleOrNull() ?: throw ArithmeticException()
    }

    private fun startsFactor(): Boolean =
        position < text.length && (text[position] == '(' || text[position] == 'π' || text[position].isLetter() || text[position] == '√')

    private fun take(symbol: Char): Boolean {
        if (position >= text.length || text[position] != symbol) return false
        position++
        return true
    }

    companion object {
        private val FUNCTIONS: List<Pair<String, (Double) -> Double>> = listOf(
            "log" to ::log10,
            "ln" to ::ln,
            "exp" to ::exp,
            "cos" to { degrees -> cos(degrees * PI / 180) },
            "√" to ::sqrt,
        )

        /** Value of the expression, or null if it is incomplete or has no finite value. */
        fun evaluate(text: String): Double? {
            val normalized = text.filter { !it.isWhitespace() }
                .replace(',', '.').replace('\u2212', '-').replace('×', '*').replace('÷', '/')
            return try {
                val expression = Expression(normalized)
                val value = expression.sum()
                value.takeIf { expression.position == normalized.length && it.isFinite() }
            } catch (_: ArithmeticException) {
                null
            }
        }
    }
}
