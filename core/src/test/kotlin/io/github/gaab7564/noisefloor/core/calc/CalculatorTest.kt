package io.github.gaab7564.noisefloor.core.calc

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class CalculatorTest {
    private fun assertValue(expected: Double, text: String) = assertEquals(expected, assertNotNull(Expression.evaluate(text), text), 1e-6, text)

    @Test
    fun `operators follow the usual order`() {
        assertValue(14.0, "2+3×4")
        assertValue(20.0, "(2+3)×4")
        assertValue(512.0, "2^3^2")
        assertValue(-9.0, "−3^2")
        assertValue(2.5, "10÷4")
    }

    @Test
    fun `functions work on angles brackets and roots`() {
        assertValue(2.0, "log(100)")
        assertValue(1.0, "ln(exp(1))")
        assertValue(5.0, "√(9+16)")
        assertValue(Math.PI, "π")
        assertValue(1.0, "cos(0)")
    }

    @Test
    fun `both decimal separators are accepted`() {
        assertValue(1.5, "1.5")
        assertValue(1.5, "1,5")
    }

    @Test
    fun `brackets left open are closed at the end`() = assertValue(2.0, "log(100")

    @Test
    fun `an unfinished or impossible expression has no value`() {
        for (text in listOf("", "2+", "2)", "1÷0", "log(0)", "√(0−1)", "1.2.3", "abc")) assertNull(Expression.evaluate(text), text)
    }

    @Test
    fun `the laws agree with the examples of the manual`() {
        fun compute(id: String, vararg inputs: Double) = Formulas.ALL.first { it.id == id }.compute(inputs)
        assertEquals(44.0, compute("level", 80.0, 20.0, 10.0), 0.1)
        assertEquals(20.0, compute("distance", 80.0, 44.0, 10.0), 0.1)
        assertEquals(5.4, compute("straight", 5.0, 2.0), 0.05)
    }

    private fun InputLine.shown() = text.substring(0, cursor) + "|" + text.substring(cursor)

    @Test
    fun `text can be typed and erased anywhere in a line`() {
        val line = InputLine("12+5")
        repeat(2) { line.moveLeft() }
        line.insert("3", 40)
        assertEquals("123|+5", line.shown())
        repeat(2) { line.erase() }
        assertEquals("1|+5", line.shown())
        line.moveTo(99)
        line.moveRight()
        assertEquals("1+5|", line.shown())
        line.moveTo(-1)
        line.moveLeft()
        line.erase()
        assertEquals("|1+5", line.shown())
        line.insert("12345", 7)
        assertEquals("|1+5", line.shown())
    }

    @Test
    fun `the name of a function is a single key`() {
        val line = InputLine("2×log(√(9)")
        line.moveLeft()
        line.moveLeft()
        assertEquals("2×log(√(|9)", line.shown())
        line.moveLeft()
        assertEquals("2×log(|√(9)", line.shown())
        line.moveLeft()
        assertEquals("2×|log(√(9)", line.shown())
        line.moveRight()
        assertEquals("2×log(|√(9)", line.shown())
        line.moveTo(4)
        assertEquals("2×|log(√(9)", line.shown())
        line.moveTo(8)
        line.erase()
        line.erase()
        assertEquals("2×|9)", line.shown())
    }
}
