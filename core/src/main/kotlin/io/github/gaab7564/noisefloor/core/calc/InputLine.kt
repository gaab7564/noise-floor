package io.github.gaab7564.noisefloor.core.calc

/**
 * A line typed on the calculator, with a cursor. The name of a function and its bracket are typed with one
 * key, so they are also erased together and the cursor never stops inside them.
 */
class InputLine(initial: String = "") {
    var text = initial
        private set

    /** How many characters are before the cursor. */
    var cursor = initial.length
        private set

    /** Writes something else and puts the cursor at the end. */
    fun replace(with: String) {
        text = with
        cursor = with.length
    }

    /** Writes at the cursor, if the line does not get longer than [limit]. */
    fun insert(typed: String, limit: Int) {
        if (text.length + typed.length > limit) return
        text = text.substring(0, cursor) + typed + text.substring(cursor)
        cursor += typed.length
    }

    /** Erases what is before the cursor. */
    fun erase() {
        val end = cursor
        moveLeft()
        text = text.removeRange(cursor, end)
    }

    fun moveLeft() {
        if (cursor > 0) do cursor-- while (isInsideName(cursor))
    }

    fun moveRight() {
        if (cursor < text.length) do cursor++ while (isInsideName(cursor))
    }

    /** Goes as near as possible to a place in the line. */
    fun moveTo(place: Int) {
        cursor = place.coerceIn(0, text.length)
        if (isInsideName(cursor)) moveLeft()
    }

    private fun isInsideName(place: Int): Boolean =
        place in 1 until text.length && isName(text[place - 1]) && (isName(text[place]) || text[place] == '(')

    private fun isName(char: Char) = char in 'a'..'z' || char == '√'
}
