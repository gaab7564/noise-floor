package io.github.gaab7564.noisefloor.ui.audio

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

/** Samples per second of everything the game plays. */
const val SAMPLE_RATE = 44_100

enum class Wave { SINE, TRIANGLE, SAW, PULSE, NOISE }

/**
 * The sound of a voice: two detuned oscillators or a pair of sines that modulate each other, an envelope
 * and a low-pass filter that closes together with the envelope. Times are in seconds, frequencies in hertz.
 */
class Instrument(
    val wave: Wave,
    val gain: Float,
    val attack: Float = 0.005f,
    val decay: Float = 0.3f,
    val sustain: Float = 0f,
    val release: Float = 0.2f,
    val detune: Float = 0f,
    val cutoff: Float = 8000f,
    val cutoffSweep: Float = 0f,
    val modulatorRatio: Float = 0f,
    val modulatorDepth: Float = 0f,
    val pitchDrop: Float = 0f,
    val echo: Float = 0f,
    val room: Float = 0f,
)

/** One sounding note. Voices are allocated once and reused. */
internal class Voice {
    var instrument: Instrument? = null
        private set
    private var frequency = 0f
    private var volume = 0f
    private var held = 0
    private var age = 0
    private var level = 0f
    private var phaseA = 0f
    private var phaseB = 0.5f
    private var modulator = 0f
    private var low = 0f
    private var band = 0f
    private var noise = 0x2545F491
    private var tone = 1f
    var pan = 0.5f
        private set

    val isFree: Boolean get() = instrument == null

    /** Loudness right now, used to choose which voice to steal. */
    val loudness: Float get() = level * volume

    fun start(sound: Instrument, note: Float, seconds: Float, velocity: Float, position: Float, brightness: Float) {
        instrument = sound
        frequency = 440f * 2f.pow((note - 69f) / 12f)
        volume = velocity * sound.gain
        held = (seconds * SAMPLE_RATE).toInt()
        pan = position
        tone = brightness
        age = 0
        level = 0f
        low = 0f
        band = 0f
    }

    fun stop() {
        instrument = null
    }

    /** Adds [frames] samples of this voice to [out]. */
    fun render(out: FloatArray, frames: Int) {
        val sound = instrument ?: return
        val attackStep = 1f / (sound.attack * SAMPLE_RATE).coerceAtLeast(1f)
        val decayKeep = exp(-1f / (sound.decay * SAMPLE_RATE / 3f))
        val releaseKeep = exp(-1f / (sound.release * SAMPLE_RATE / 3f))
        for (frame in 0 until frames) {
            level = when {
                age >= held -> level * releaseKeep
                age * attackStep < 1f -> maxOf(level, age * attackStep)
                else -> sound.sustain + (level - sound.sustain) * decayKeep
            }
            if (age > held && level < SILENCE || sound.sustain == 0f && age * attackStep > 1f && level < SILENCE) {
                stop()
                return
            }
            out[frame] += filter(sound, oscillate(sound)) * level * volume
            age++
        }
    }

    private fun oscillate(sound: Instrument): Float {
        val drop = if (sound.pitchDrop == 0f) 1f else 1f + sound.pitchDrop * exp(-age / (0.02f * SAMPLE_RATE))
        val step = frequency * drop / SAMPLE_RATE
        if (sound.modulatorRatio > 0f) {
            modulator = wrap(modulator + step * sound.modulatorRatio)
            phaseA = wrap(phaseA + step)
            return sine(wrap(phaseA + sine(modulator) * sound.modulatorDepth * level + 1f))
        }
        phaseA = wrap(phaseA + step * (1f + sound.detune))
        if (sound.detune == 0f) return shape(sound.wave, phaseA, step)
        phaseB = wrap(phaseB + step * (1f - sound.detune))
        return 0.5f * (shape(sound.wave, phaseA, step) + shape(sound.wave, phaseB, step))
    }

    private fun shape(wave: Wave, phase: Float, step: Float): Float = when (wave) {
        Wave.SINE -> sine(phase)
        Wave.TRIANGLE -> 4f * kotlin.math.abs(phase - 0.5f) - 1f
        Wave.SAW -> 2f * phase - 1f - smooth(phase, step)
        Wave.PULSE -> (if (phase < 0.5f) 1f else -1f) + smooth(phase, step) - smooth(wrap(phase + 0.5f), step)
        Wave.NOISE -> {
            noise = noise xor (noise shl 13)
            noise = noise xor (noise ushr 17)
            noise = noise xor (noise shl 5)
            noise / 2.1474836E9f
        }
    }

    /** Rounds the jump of a waveform (PolyBLEP), which would otherwise ring at frequencies nobody wrote. */
    private fun smooth(phase: Float, step: Float): Float = when {
        phase < step -> (phase / step).let { it + it - it * it - 1f }
        phase > 1f - step -> ((phase - 1f) / step).let { it * it + it + it + 1f }
        else -> 0f
    }

    /** State variable filter. */
    private fun filter(sound: Instrument, input: Float): Float {
        val cutoff = ((sound.cutoff + sound.cutoffSweep * level) * tone).coerceIn(40f, 12_000f)
        val f = 2f * sin(PI.toFloat() * cutoff / SAMPLE_RATE / 2f)
        repeat(2) {
            low += f * band
            band += f * (input - low - RESONANCE_DAMPING * band)
        }
        return low
    }

    private companion object {
        const val SILENCE = 0.0008f
        const val RESONANCE_DAMPING = 1.1f

        private const val TABLE_SIZE = 2048
        private val SINE_TABLE = FloatArray(TABLE_SIZE + 1) { sin(2.0 * PI * it / TABLE_SIZE).toFloat() }

        fun wrap(phase: Float): Float = phase - kotlin.math.floor(phase)

        fun sine(phase: Float): Float {
            val position = phase * TABLE_SIZE
            val index = position.toInt().coerceIn(0, TABLE_SIZE - 1)
            return SINE_TABLE[index] + (SINE_TABLE[index + 1] - SINE_TABLE[index]) * (position - index)
        }
    }
}

/** A set of voices with an echo and a small room, mixed in stereo. */
class Synth {
    private val voices = Array(28) { Voice() }
    private val mono = FloatArray(BLOCK)
    private val echo = FloatArray(MAX_ECHO)
    private var echoAt = 0
    private val room = Room()

    /** Length of the echo in samples; a song sets it to fit its tempo. */
    var echoLength = SAMPLE_RATE / 3

    /** Multiplies the filter cut-off of the notes started from now on. */
    var brightness = 1f

    fun note(sound: Instrument, note: Float, seconds: Float, velocity: Float = 1f, pan: Float = 0.5f) {
        val voice = voices.firstOrNull { it.isFree } ?: voices.minBy { it.loudness }
        voice.start(sound, note, seconds, velocity, pan, brightness)
    }

    fun silence() {
        for (voice in voices) voice.stop()
        echo.fill(0f)
        room.clear()
    }

    /** Adds up to [BLOCK] frames to [left] and [right]. */
    fun render(left: FloatArray, right: FloatArray, frames: Int) {
        room.begin(frames)
        val echoInput = room.echoInput
        echoInput.fill(0f, 0, frames)
        for (voice in voices) {
            val sound = voice.instrument ?: continue
            mono.fill(0f, 0, frames)
            val pan = voice.pan
            voice.render(mono, frames)
            for (frame in 0 until frames) {
                val sample = mono[frame]
                left[frame] += sample * (1f - pan)
                right[frame] += sample * pan
                echoInput[frame] += sample * sound.echo
                room.input[frame] += sample * sound.room
            }
        }
        for (frame in 0 until frames) {
            val delayed = echo[echoAt]
            echo[echoAt] = echoInput[frame] + delayed * 0.42f
            echoAt = (echoAt + 1) % echoLength.coerceAtMost(MAX_ECHO)
            // The repetitions lean to one side, the notes stay in the middle.
            left[frame] += delayed * 0.35f
            right[frame] += delayed * 0.55f
            room.input[frame] += delayed * 0.3f
        }
        room.render(left, right, frames)
    }

    companion object {
        const val BLOCK = 512
        private const val MAX_ECHO = SAMPLE_RATE
    }
}

/** A plain reverberator: four combs in parallel and two all-pass filters for each side. */
private class Room {
    val input = FloatArray(Synth.BLOCK)
    val echoInput = FloatArray(Synth.BLOCK)
    private val leftSide = Side(0)
    private val rightSide = Side(23)

    fun begin(frames: Int) = input.fill(0f, 0, frames)

    fun clear() {
        leftSide.clear()
        rightSide.clear()
    }

    fun render(left: FloatArray, right: FloatArray, frames: Int) {
        leftSide.render(input, left, frames)
        rightSide.render(input, right, frames)
    }

    private class Side(spread: Int) {
        private val combs = intArrayOf(1557, 1617, 1491, 1422).map { FloatArray(it + spread) }.toTypedArray()
        private val combAt = IntArray(4)
        private val combLow = FloatArray(4)
        private val passes = intArrayOf(556, 225).map { FloatArray(it + spread) }.toTypedArray()
        private val passAt = IntArray(2)

        fun clear() {
            combs.forEach { it.fill(0f) }
            passes.forEach { it.fill(0f) }
            combLow.fill(0f)
        }

        fun render(input: FloatArray, out: FloatArray, frames: Int) {
            for (frame in 0 until frames) {
                var sum = 0f
                for (index in 0 until 4) {
                    val line = combs[index]
                    val value = line[combAt[index]]
                    combLow[index] = value * 0.7f + combLow[index] * 0.3f
                    line[combAt[index]] = input[frame] + combLow[index] * 0.86f
                    combAt[index] = (combAt[index] + 1) % line.size
                    sum += value
                }
                for (index in 0 until 2) {
                    val line = passes[index]
                    val value = line[passAt[index]]
                    line[passAt[index]] = sum + value * 0.5f
                    passAt[index] = (passAt[index] + 1) % line.size
                    sum = value - sum * 0.5f
                }
                out[frame] += sum * 0.18f
            }
        }
    }
}
