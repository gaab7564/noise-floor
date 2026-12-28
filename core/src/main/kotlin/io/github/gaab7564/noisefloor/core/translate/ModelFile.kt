package io.github.gaab7564.noisefloor.core.translate

import java.io.DataInputStream
import java.io.InputStream

/**
 * A matrix of 8 bit weights. What multiplies it is turned into 8 bit numbers as well, so that nearly all the
 * arithmetic is done with small whole numbers.
 *
 * @property bytes one row after the other; each byte is a weight multiplied by [scale]
 * @property inputScale the same factor for the numbers that the matrix is multiplied by
 */
internal class Weights(val bytes: ByteArray, val rows: Int, val columns: Int, val scale: Float, val inputScale: Float)

/**
 * Reads the files of the Marian translation toolkit, version 1. All numbers have the lowest byte first:
 *
 *  - the version and how many tensors there are;
 *  - four numbers for each tensor: length of its name, type, number of dimensions, length of its data;
 *  - all the names, then all the dimensions, then some padding with its length before it;
 *  - all the data, in the same order.
 *
 * The 8 bit tensors end with the factor that the weights were multiplied by. The factor for the other side of
 * the multiplication is in a tensor of its own, whose name ends with [INPUT_SCALE].
 */
internal class ModelFile private constructor(private val matrices: Map<String, Matrix>, private val vectors: Map<String, FloatArray>) {
    private class Matrix(val bytes: ByteArray, val rows: Int, val columns: Int, val scale: Float)

    private class Entry(val nameLength: Int, val type: Int, val dimensions: Int, val size: Int)

    fun vector(name: String): FloatArray = checkNotNull(vectors[name]) { "missing vector $name" }

    /** A matrix as it is in the file. */
    fun weights(name: String): Weights {
        val matrix = checkNotNull(matrices[name]) { "missing matrix $name" }
        return Weights(matrix.bytes, matrix.rows, matrix.columns, matrix.scale, inputScale(name))
    }

    /**
     * A matrix with rows and columns exchanged. Except for the embeddings this is how the bytes already are,
     * whatever the dimensions in the file say, so that a product goes through them in order.
     */
    fun transposed(name: String): Weights = weights(name).let { Weights(it.bytes, it.columns, it.rows, it.scale, it.inputScale) }

    /** The factor of the embeddings was stored like a weight: one byte, always 127, and its own factor. */
    private fun inputScale(name: String): Float =
        vectors[name + INPUT_SCALE]?.get(0) ?: matrices.getValue(name + INPUT_SCALE).let { it.bytes[0] / it.scale }

    companion object {
        private const val INPUT_SCALE = "_QuantMultA"
        private const val VERSION = 1L
        private const val FLOATS = 0x404
        private const val WEIGHTS = 0x4101

        fun read(source: InputStream): ModelFile {
            val input = DataInputStream(source)
            fun number() = java.lang.Long.reverseBytes(input.readLong())

            check(number() == VERSION) { "unknown version" }
            val entries = List(number().toInt()) { Entry(number().toInt(), number().toInt(), number().toInt(), number().toInt()) }
            val names = entries.map { entry -> bytes(input, entry.nameLength).decodeToString().trimEnd('\u0000') }
            val shapes = entries.map { entry -> IntArray(entry.dimensions) { Integer.reverseBytes(input.readInt()) } }
            bytes(input, number().toInt())

            val matrices = HashMap<String, Matrix>()
            val vectors = HashMap<String, FloatArray>()
            entries.forEachIndexed { index, entry ->
                val shape = shapes[index]
                val count = shape.fold(1, Int::times)
                when (entry.type) {
                    FLOATS -> bytes(input, entry.size).let { data -> vectors[names[index]] = FloatArray(count) { float(data, 4 * it) } }
                    WEIGHTS -> {
                        // The weights go straight into their array: a copy would double the memory for a moment.
                        val weights = bytes(input, count)
                        val rest = bytes(input, entry.size - count)
                        matrices[names[index]] = Matrix(weights, shape[0], shape[1], float(rest, 0))
                    }
                    else -> bytes(input, entry.size)
                }
            }
            return ModelFile(matrices, vectors)
        }

        private fun bytes(input: DataInputStream, count: Int) = ByteArray(count).also { input.readFully(it) }

        private fun float(data: ByteArray, at: Int): Float = Float.fromBits(
            (data[at].toInt() and 0xFF) or (data[at + 1].toInt() and 0xFF shl 8) or
                (data[at + 2].toInt() and 0xFF shl 16) or (data[at + 3].toInt() shl 24),
        )
    }
}
