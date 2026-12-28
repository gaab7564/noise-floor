package io.github.gaab7564.noisefloor.core.issue

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WritingTest {
    private fun Writing.shown() = text.substring(0, cursor) + "|" + text.substring(cursor)

    @Test
    fun `text can be written and erased anywhere`() {
        val writing = Writing("one three") { it.length <= 14 }
        writing.moveTo(3)
        assertTrue(writing.insert(" two"))
        assertEquals("one two| three", writing.shown())
        assertFalse(writing.insert("!!"))
        assertEquals("one two| three", writing.shown())
        repeat(4) { writing.erase() }
        assertEquals("one| three", writing.shown())
        repeat(9) { writing.moveLeft() }
        writing.erase()
        assertEquals("|one three", writing.shown())
        repeat(20) { writing.moveRight() }
        assertEquals("one three|", writing.shown())
        writing.moveTo(-5)
        assertEquals(0, writing.cursor)
        writing.moveTo(99)
        assertEquals(9, writing.cursor)
    }

    @Test
    fun `characters made of two stay whole`() {
        val writing = Writing("a\uD83D\uDE80b") { true }
        writing.moveTo(2)
        assertEquals(1, writing.cursor)
        writing.moveRight()
        assertEquals(3, writing.cursor)
        writing.erase()
        assertEquals("a|b", writing.shown())
    }

    @Test
    fun `a sentence starts with a capital`() {
        val capitals = listOf("", "  ", "It works. ", "Why? ", "Stop!  ", "One\n", "One.\n")
        val others = listOf("a", "a ", "3.", "3.5", "one, ", "one.two ")
        for (text in capitals) assertTrue(Writing(text) { true }.isAtStartOfSentence, text)
        for (text in others) assertFalse(Writing(text) { true }.isAtStartOfSentence, text)
    }
}
