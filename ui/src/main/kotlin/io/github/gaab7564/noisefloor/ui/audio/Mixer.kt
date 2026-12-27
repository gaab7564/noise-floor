package io.github.gaab7564.noisefloor.ui.audio

import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicIntegerArray
import kotlin.math.abs
import kotlin.math.tanh

/**
 * Produces everything the loudspeaker plays. The game thread only leaves requests; [render] is called by
 * the audio thread and never waits or allocates.
 */
class Mixer {
    @Volatile var musicVolume = 0.7f

    @Volatile var effectVolume = 0.7f

    /** How close a trace is to its threshold, from 0 to 1. Only the execution music listens to it. */
    @Volatile var tension = 0f

    @Volatile private var wanted: Track? = null

    @Volatile private var paused = false

    private val synth = Synth()
    private var song: Song? = null
    private var playing: Track? = null
    private var step = 0
    private var untilStep = 0
    private var fade = 0f
    private var smoothTension = 0f

    private val requests = AtomicIntegerArray(16)
    private val requested = AtomicInteger()
    private var served = 0

    private val left = FloatArray(Synth.BLOCK)
    private val right = FloatArray(Synth.BLOCK)
    private val samples = arrayOfNulls<FloatArray>(MAX_EFFECTS)
    private val positions = IntArray(MAX_EFFECTS)

    fun music(track: Track?) {
        wanted = track
    }

    fun play(effect: Effect) {
        val slot = requested.getAndIncrement()
        requests.set(slot and (requests.length() - 1), effect.ordinal)
    }

    fun pause() {
        paused = true
    }

    fun resume() {
        paused = false
    }

    /** Fills [out] with [frames] frames of interleaved stereo. */
    fun render(out: ShortArray, frames: Int) {
        var done = 0
        while (done < frames) {
            val count = minOf(frames - done, Synth.BLOCK)
            if (paused) out.fill(0, done * 2, (done + count) * 2) else {
                left.fill(0f, 0, count)
                right.fill(0f, 0, count)
                addMusic(count)
                addEffects(count)
                write(out, done, count)
            }
            done += count
        }
    }

    private fun addMusic(frames: Int) {
        smoothTension += (tension - smoothTension) * 0.05f
        if (playing != wanted) {
            fade -= frames / (SAMPLE_RATE * FADE_SECONDS)
            if (fade <= 0f) changeSong()
        } else {
            fade = (fade + frames / (SAMPLE_RATE * FADE_SECONDS)).coerceAtMost(1f)
        }
        val current = song ?: return
        var done = 0
        while (done < frames) {
            if (untilStep == 0) {
                current.play(step, synth, smoothTension)
                step = (step + 1) % current.length
                untilStep = current.samplesPerStep
            }
            val count = minOf(untilStep, frames - done)
            renderSynth(done, count)
            untilStep -= count
            done += count
        }
        val volume = musicVolume * musicVolume * current.volume * fade.coerceIn(0f, 1f)
        for (frame in 0 until frames) {
            left[frame] = drive(left[frame]) * volume
            right[frame] = drive(right[frame]) * volume
        }
    }

    private val partLeft = FloatArray(Synth.BLOCK)
    private val partRight = FloatArray(Synth.BLOCK)

    private fun renderSynth(from: Int, count: Int) {
        partLeft.fill(0f, 0, count)
        partRight.fill(0f, 0, count)
        synth.render(partLeft, partRight, count)
        partLeft.copyInto(left, from, 0, count)
        partRight.copyInto(right, from, 0, count)
    }

    /** The execution music is pushed into saturation; the others are only kept from clipping. */
    private fun drive(sample: Float): Float = if (playing == Track.RUN) tanh(sample * 2.4f) * 0.62f else tanh(sample * 1.5f) * 0.8f

    private fun changeSong() {
        playing = wanted
        song = playing?.let { Song.of(it) }
        synth.silence()
        synth.brightness = 1f
        song?.let { synth.echoLength = (it.samplesPerStep * 3).coerceAtMost(SAMPLE_RATE) }
        step = 0
        untilStep = 0
        fade = 0f
    }

    private fun addEffects(frames: Int) {
        while (served != requested.get()) {
            val effect = Effect.entries[requests.get(served and (requests.length() - 1))]
            val free = samples.indexOfFirst { it == null }.takeIf { it >= 0 } ?: 0
            samples[free] = effect.samples
            positions[free] = 0
            served++
        }
        val volume = effectVolume * effectVolume * EFFECT_GAIN
        for (slot in samples.indices) {
            val sound = samples[slot] ?: continue
            val count = minOf(frames, sound.size - positions[slot])
            for (frame in 0 until count) {
                val sample = sound[positions[slot] + frame] * volume
                left[frame] += sample
                right[frame] += sample
            }
            positions[slot] += count
            if (positions[slot] == sound.size) samples[slot] = null
        }
    }

    private fun write(out: ShortArray, from: Int, count: Int) {
        for (frame in 0 until count) {
            out[(from + frame) * 2] = toShort(left[frame])
            out[(from + frame) * 2 + 1] = toShort(right[frame])
        }
    }

    /** Transparent up to 0.8, then bends instead of clipping. */
    private fun toShort(sample: Float): Short {
        val size = abs(sample)
        val limited = if (size <= 0.8f) sample else (0.8f + 0.2f * tanh((size - 0.8f) / 0.2f)) * if (sample < 0) -1 else 1
        return (limited * 32_000f).toInt().toShort()
    }

    private companion object {
        const val MAX_EFFECTS = 8

        /** Puts the effects slightly in front of the music. */
        const val EFFECT_GAIN = 1.6f
        const val FADE_SECONDS = 0.6f
    }
}
