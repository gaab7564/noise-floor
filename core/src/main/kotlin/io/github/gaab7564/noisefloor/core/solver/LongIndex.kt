package io.github.gaab7564.noisefloor.core.solver

/** Open addressing map from Long keys to Int values. No boxing, and it can be emptied and used again. */
internal class LongIndex(capacity: Int = 1 shl 12) {
    private var keys = LongArray(capacity)
    private var values = IntArray(capacity) { EMPTY }
    private var size = 0

    fun clear() {
        if (size > 0) values.fill(EMPTY)
        size = 0
    }

    /** Value stored for [key], or [EMPTY]. */
    operator fun get(key: Long): Int {
        var slot = slotOf(key, keys.size)
        while (values[slot] != EMPTY) {
            if (keys[slot] == key) return values[slot]
            slot = (slot + 1) and (keys.size - 1)
        }
        return EMPTY
    }

    /** Adds a key that is not in the map yet. */
    fun add(key: Long, value: Int) {
        if (size * 2 >= keys.size) grow()
        insert(key, value)
        size++
    }

    private fun insert(key: Long, value: Int) {
        var slot = slotOf(key, keys.size)
        while (values[slot] != EMPTY) slot = (slot + 1) and (keys.size - 1)
        keys[slot] = key
        values[slot] = value
    }

    private fun grow() {
        val oldKeys = keys
        val oldValues = values
        keys = LongArray(oldKeys.size * 2)
        values = IntArray(oldKeys.size * 2) { EMPTY }
        for (slot in oldKeys.indices) if (oldValues[slot] != EMPTY) insert(oldKeys[slot], oldValues[slot])
    }

    private fun slotOf(key: Long, capacity: Int): Int {
        val mixed = key * -0x61c8864680b583ebL
        return (mixed ushr 32).toInt() and (capacity - 1)
    }

    companion object {
        const val EMPTY = -1
    }
}
