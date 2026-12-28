package io.github.gaab7564.noisefloor.core.issue

/**
 * A text being written, with a cursor.
 *
 * @param fits says if a text is not too long
 */
class Writing(initial: String, private val fits: (String) -> Boolean) {
    var text = initial
        private set

    /** How many characters are before the cursor. */
    var cursor = initial.length
        private set

    /** Writes at the cursor. Returns false if there is no room left. */
    fun insert(typed: String): Boolean {
        val longer = text.substring(0, cursor) + typed + text.substring(cursor)
        if (!fits(longer)) return false
        text = longer
        cursor += typed.length
        return true
    }

    /** Erases what is before the cursor. */
    fun erase() {
        val end = cursor
        moveLeft()
        text = text.removeRange(cursor, end)
    }

    /** Some characters are made of two, and the cursor never stops between them. */
    fun moveLeft() {
        if (cursor > 0) cursor = text.offsetByCodePoints(cursor, -1)
    }

    fun moveRight() {
        if (cursor < text.length) cursor = text.offsetByCodePoints(cursor, 1)
    }

    fun moveTo(place: Int) {
        cursor = place.coerceIn(0, text.length)
        if (cursor in 1 until text.length && text[cursor].isLowSurrogate() && text[cursor - 1].isHighSurrogate()) cursor--
    }

    /** True if the next letter should be a capital. */
    val isAtStartOfSentence: Boolean
        get() {
            var last = cursor - 1
            while (last >= 0 && text[last] == ' ') last--
            return last < 0 || text[last] == '\n' || last < cursor - 1 && text[last] in ".!?"
        }
}
