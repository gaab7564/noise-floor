package io.github.gaab7564.noisefloor.core.translate

import java.io.InputStream
import java.text.Normalizer

/**
 * Cuts a sentence into the pieces that the network knows, and puts pieces back together.
 *
 * The file is a model of SentencePiece: a list of pieces, each with a score, in the format of protocol
 * buffers. Among all the ways of cutting a sentence, the right one has the highest total score. A space is
 * written as [SPACE] and belongs to the word that follows.
 */
internal class Vocabulary private constructor(private val pieces: List<Piece>) {
    private class Piece(val text: String, val score: Float, val type: Int)

    private val numbers = HashMap<String, Int>(pieces.size * 2)
    private val longest = pieces.maxOf { it.text.length }

    /** Numbers of the 256 pieces that stand for one byte each. Not every vocabulary has them. */
    private val bytes: IntArray?
    private val unknownScore: Float

    init {
        val single = IntArray(256) { -1 }
        pieces.forEachIndexed { number, piece ->
            if (piece.type == NORMAL) numbers[piece.text] = number
            if (piece.type == BYTE) single[piece.text.substring(3, 5).toInt(16)] = number
        }
        bytes = single.takeIf { -1 !in it }
        unknownScore = pieces.minOf { it.score } - UNKNOWN_PENALTY
    }

    val size: Int get() = pieces.size

    /** Every sentence ends with this piece, and so does its translation. */
    val end: Int = pieces.indexOfFirst { it.type == CONTROL }

    private val unknown: Int = pieces.indexOfFirst { it.type == UNKNOWN }

    fun encode(sentence: String): List<Int> {
        val text = SPACE + Normalizer.normalize(sentence, Normalizer.Form.NFKC).trim().replace(BLANKS, SPACE)
        val best = FloatArray(text.length + 1) { Float.NEGATIVE_INFINITY }
        val from = IntArray(text.length + 1)
        val number = IntArray(text.length + 1)
        best[0] = 0f
        var start = 0
        while (start < text.length) {
            val next = start + Character.charCount(text.codePointAt(start))
            for (stop in start + 1..minOf(text.length, start + longest)) {
                val known = numbers[text.substring(start, stop)]
                val score = if (known != null) best[start] + pieces[known].score else if (stop == next) best[start] + unknownScore else continue
                if (score > best[stop]) {
                    best[stop] = score
                    from[stop] = start
                    number[stop] = known ?: unknown
                }
            }
            start = next
        }
        val result = ArrayList<Int>()
        var stop = text.length
        while (stop > 0) {
            if (number[stop] == unknown && bytes != null) {
                text.substring(from[stop], stop).encodeToByteArray().reversed().forEach { result += bytes[it.toInt() and 0xFF] }
            } else {
                result += number[stop]
            }
            stop = from[stop]
        }
        result.reverse()
        return result
    }

    fun decode(sentence: List<Int>): String {
        val out = java.io.ByteArrayOutputStream()
        for (number in sentence) {
            val piece = pieces[number]
            when (piece.type) {
                NORMAL -> out.write(piece.text.encodeToByteArray())
                BYTE -> out.write(piece.text.substring(3, 5).toInt(16))
            }
        }
        return out.toByteArray().decodeToString().replace(SPACE, " ").trim()
    }

    companion object {
        private const val SPACE = "\u2581"
        private val BLANKS = Regex("\\s+")
        private const val UNKNOWN_PENALTY = 10f

        // Types of pieces.
        private const val NORMAL = 1
        private const val UNKNOWN = 2
        private const val CONTROL = 3
        private const val BYTE = 6

        fun read(source: InputStream): Vocabulary {
            val pieces = ArrayList<Piece>()
            Message(source.readBytes()).forEachField { number, message ->
                if (number == 1 && message != null) pieces += readPiece(message)
            }
            return Vocabulary(pieces)
        }

        private fun readPiece(message: Message): Piece {
            var text = ""
            var score = 0f
            var type = NORMAL
            message.forEachField { number, content ->
                when (number) {
                    1 -> text = checkNotNull(content).text()
                    2 -> score = Float.fromBits(message.value.toInt())
                    3 -> type = message.value.toInt()
                }
            }
            return Piece(text, score, type)
        }
    }

    /** Just enough of protocol buffers to walk through a message. */
    private class Message(private val data: ByteArray, private var position: Int = 0, private val end: Int = data.size) {
        /** Value of the current field, if it is a number. */
        var value = 0L
            private set

        fun text(): String = data.decodeToString(position, end)

        /** Calls [action] with the number of each field and, if it is not a number, its content. */
        inline fun forEachField(action: (Int, Message?) -> Unit) {
            while (position < end) {
                val key = variable().toInt()
                var content: Message? = null
                when (key and 7) {
                    0 -> value = variable()
                    1 -> value = fixed(8)
                    2 -> {
                        val length = variable().toInt()
                        content = Message(data, position, position + length)
                        position += length
                    }
                    5 -> value = fixed(4)
                    else -> error("unknown field")
                }
                action(key ushr 3, content)
            }
        }

        fun variable(): Long {
            var result = 0L
            var shift = 0
            while (true) {
                val byte = data[position++].toInt()
                result = result or (byte.toLong() and 0x7F shl shift)
                if (byte >= 0) return result
                shift += 7
            }
        }

        fun fixed(size: Int): Long {
            var result = 0L
            for (index in 0 until size) result = result or (data[position++].toLong() and 0xFF shl 8 * index)
            return result
        }
    }
}
