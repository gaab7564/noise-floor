package io.github.gaab7564.noisefloor.core.translate

import java.io.InputStream
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * The network that translates: an encoder of six layers that reads the whole sentence at once, and a decoder
 * of two layers that writes the translation one piece at a time.
 *
 * It is the "tiny" network of Firefox Translations, a transformer whose decoder remembers what it has written
 * with a simple recurrent unit. Every step of every layer ends in the same way: the input is added to the
 * result, which is then normalized.
 */
internal class Network(source: InputStream) {
    private val embeddings: Weights
    private val outputBias: FloatArray
    private val encoder: List<EncoderLayer>
    private val decoder: List<DecoderLayer>
    private val size: Int

    init {
        val file = ModelFile.read(source)
        embeddings = file.weights("Wemb")
        outputBias = file.vector("decoder_ff_logit_out_b")
        size = embeddings.columns
        encoder = List(ENCODER_LAYERS) { EncoderLayer(file, "encoder_l${it + 1}") }
        decoder = List(DECODER_LAYERS) { DecoderLayer(file, "decoder_l${it + 1}") }
    }

    /** Translates one sentence, always choosing the most likely piece. Both lists end with [end], the result without it. */
    fun translate(sentence: List<Int>, end: Int, isStopped: () -> Boolean): List<Int> {
        val pieces = sentence + end
        var read = Array(pieces.size) { position -> FloatArray(size).also { addPiece(it, pieces[position], position) } }
        for (layer in encoder) read = layer.run(read)
        for (layer in decoder) layer.start(read)

        val result = ArrayList<Int>()
        while (result.size < LONGEST_RATIO * pieces.size + SPARE_PIECES && !isStopped()) {
            var state = FloatArray(size)
            if (result.isEmpty()) addPosition(state, 0) else addPiece(state, result.last(), result.size)
            for (layer in decoder) state = layer.run(state)
            val next = mostLikely(state)
            if (next == end) break
            result += next
        }
        return result
    }

    private fun addPiece(target: FloatArray, piece: Int, position: Int) {
        val factor = sqrt(size.toFloat()) / embeddings.scale
        for (index in 0 until size) target[index] = embeddings.bytes[piece * size + index] * factor
        addPosition(target, position)
    }

    /** Waves of different lengths tell the network where a piece is in the sentence. */
    private fun addPosition(target: FloatArray, position: Int) {
        val half = size / 2
        for (index in 0 until half) {
            val angle = position / 10000f.pow(2f * index / size)
            target[index] += sin(angle)
            target[half + index] += cos(angle)
        }
    }

    /** The table that turns pieces into numbers also works the other way round. */
    private fun mostLikely(state: FloatArray): Int {
        val scores = multiply(state, embeddings, outputBias)
        var best = 0
        for (index in scores.indices) if (scores[index] > scores[best]) best = index
        return best
    }

    private companion object {
        const val ENCODER_LAYERS = 6
        const val DECODER_LAYERS = 2

        /** A translation longer than this has lost its way. */
        const val LONGEST_RATIO = 2
        const val SPARE_PIECES = 10
    }
}

private class EncoderLayer(file: ModelFile, name: String) {
    private val attention = Attention(file, "${name}_self")
    private val forward = Forward(file, "${name}_ffn")

    fun run(input: Array<FloatArray>): Array<FloatArray> {
        attention.look(input)
        return Array(input.size) { forward.run(attention.run(input[it])) }
    }
}

private class DecoderLayer(file: ModelFile, name: String) {
    private val input = file.transposed("${name}_rnn_W")
    private val gate = Linear(file, "${name}_rnn_Wf", "${name}_rnn_bf")
    private val normal = Normal(file, "${name}_rnn_ffn_ln")
    private val attention = Attention(file, "${name}_context")
    private val forward = Forward(file, "${name}_ffn")
    private var memory = FloatArray(input.rows)

    /** Forgets the last sentence and gets ready to translate another one. */
    fun start(read: Array<FloatArray>) {
        memory = FloatArray(input.rows)
        attention.look(read)
    }

    fun run(state: FloatArray): FloatArray {
        val news = multiply(state, input, null)
        val open = gate.run(state)
        val result = FloatArray(memory.size)
        for (index in memory.indices) {
            val kept = 1f / (1f + exp(-open[index]))
            memory[index] = kept * memory[index] + (1f - kept) * news[index]
            result[index] = memory[index].coerceAtLeast(0f)
        }
        return forward.run(attention.run(normal.run(result, state)))
    }
}

/** Lets each piece gather what it needs from all the pieces of the source, with eight points of view. */
private class Attention(file: ModelFile, name: String) {
    private val query = Linear(file, "${name}_Wq", "${name}_bq")
    private val key = Linear(file, "${name}_Wk", "${name}_bk")
    private val value = Linear(file, "${name}_Wv", "${name}_bv")
    private val output = Linear(file, "${name}_Wo", "${name}_bo")
    private val normal = Normal(file, "${name}_Wo_ln")

    private var keys = emptyArray<FloatArray>()
    private var values = emptyArray<FloatArray>()

    fun look(source: Array<FloatArray>) {
        keys = Array(source.size) { key.run(source[it]) }
        values = Array(source.size) { value.run(source[it]) }
    }

    fun run(state: FloatArray): FloatArray {
        val question = query.run(state)
        val gathered = FloatArray(question.size)
        val width = question.size / HEADS
        val weights = FloatArray(keys.size)
        for (from in question.indices step width) {
            for (index in keys.indices) weights[index] = product(question, keys[index], from, from + width) / sqrt(width.toFloat())
            toShares(weights)
            for (index in values.indices) for (at in from until from + width) gathered[at] += weights[index] * values[index][at]
        }
        return normal.run(output.run(gathered), state)
    }

    private fun product(a: FloatArray, b: FloatArray, from: Int, to: Int): Float {
        var sum = 0f
        for (index in from until to) sum += a[index] * b[index]
        return sum
    }

    /** Positive numbers with sum 1, larger where the values were larger. */
    private fun toShares(values: FloatArray) {
        val largest = values.max()
        var sum = 0f
        for (index in values.indices) {
            values[index] = exp(values[index] - largest)
            sum += values[index]
        }
        for (index in values.indices) values[index] /= sum
    }

    private companion object {
        const val HEADS = 8
    }
}

private class Forward(file: ModelFile, name: String) {
    private val widen = Linear(file, "${name}_W1", "${name}_b1")
    private val narrow = Linear(file, "${name}_W2", "${name}_b2")
    private val normal = Normal(file, "${name}_ffn_ln")

    fun run(state: FloatArray): FloatArray {
        val wide = widen.run(state)
        for (index in wide.indices) wide[index] = wide[index].coerceAtLeast(0f)
        return normal.run(narrow.run(wide), state)
    }
}

private class Linear(file: ModelFile, weights: String, bias: String) {
    private val weights = file.transposed(weights)
    private val bias = file.vector(bias)

    fun run(input: FloatArray): FloatArray = multiply(input, weights, bias)
}

/** Adds what a step started from to its result, then brings it back to the usual average and spread. */
private class Normal(file: ModelFile, name: String) {
    private val scale = file.vector("${name}_scale")
    private val bias = file.vector("${name}_bias")

    fun run(result: FloatArray, input: FloatArray): FloatArray {
        var sum = 0f
        for (index in result.indices) {
            result[index] += input[index]
            sum += result[index]
        }
        val mean = sum / result.size
        var squares = 0f
        for (value in result) squares += (value - mean) * (value - mean)
        val spread = sqrt(squares / result.size + 1e-9f)
        for (index in result.indices) result[index] = (result[index] - mean) / spread * scale[index] + bias[index]
        return result
    }
}

/** Multiplies each row of [weights] by [input] and adds [bias]. */
private fun multiply(input: FloatArray, weights: Weights, bias: FloatArray?): FloatArray {
    val columns = weights.columns
    val small = ByteArray(columns) { Math.round(input[it] * weights.inputScale).coerceIn(-127, 127).toByte() }
    val factor = 1f / (weights.inputScale * weights.scale)
    return FloatArray(weights.rows) { row -> product(small, weights.bytes, row * columns) * factor + (bias?.get(row) ?: 0f) }
}

/** Nearly all the time of a translation is spent here. Android turns this loop into vector instructions. */
private fun product(a: ByteArray, b: ByteArray, from: Int): Int {
    var sum = 0
    for (index in a.indices) sum += a[index] * b[from + index]
    return sum
}
