package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.ui.audio.Effect
import io.github.gaab7564.noisefloor.ui.audio.Mixer
import io.github.gaab7564.noisefloor.ui.audio.SAMPLE_RATE
import io.github.gaab7564.noisefloor.ui.audio.Song
import io.github.gaab7564.noisefloor.ui.audio.Track
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.sqrt

/** What the ear would complain about, in numbers. Levels are in decibels below full scale. */
class SoundCheck(val peak: Double, val loudness: Double, val clipped: Int, val seamJump: Double, val usualJump: Double) {
    /** A click at the loop point would be a jump larger than any other in the piece. */
    val hasSeam: Boolean get() = seamJump > usualJump

    override fun toString(): String =
        "peak %6.1f dB  rms %6.1f dB  clipped %d  seam %s".format(Locale.ROOT, peak, loudness, clipped, if (hasSeam) "AUDIBLE" else "clean")
}

/** Renders a piece twice in a row, as the game plays it. The execution music gets tenser along the way. */
fun renderTrack(track: Track): ShortArray {
    val song = Song.of(track)
    val mixer = Mixer().apply {
        musicVolume = 1f
        music(track)
    }
    val loop = song.samplesPerStep * song.length
    val out = ShortArray(2 * 2 * loop)
    val block = ShortArray(2 * BLOCK)
    for (start in 0 until 2 * loop step BLOCK) {
        mixer.tension = start / (2f * loop)
        val frames = minOf(BLOCK, 2 * loop - start)
        mixer.render(block, frames)
        block.copyInto(out, start * 2, 0, frames * 2)
    }
    return out
}

fun check(samples: ShortArray): SoundCheck {
    val frames = samples.size / 2
    fun left(frame: Int) = samples[frame * 2] / 32768.0
    val peak = samples.maxOf { abs(it.toInt()) } / 32768.0
    val rms = sqrt(samples.sumOf { (it / 32768.0) * (it / 32768.0) } / samples.size)

    // How much the slope changes from one sample to the next, around the loop point and everywhere else.
    fun bend(frame: Int) = abs(left(frame + 1) - 2 * left(frame) + left(frame - 1))
    val seam = frames / 2
    val near = SAMPLE_RATE / 50
    return SoundCheck(
        peak = 20 * log10(peak), loudness = 20 * log10(rms),
        clipped = samples.count { abs(it.toInt()) >= 32_000 },
        seamJump = (seam - near until seam + near).maxOf(::bend),
        usualJump = (SAMPLE_RATE until seam - near).maxOf(::bend),
    )
}

/** Exports every piece and every effect and prints their measures. */
fun exportSounds(folder: File) {
    folder.mkdirs()
    for (track in Track.entries) {
        val samples = renderTrack(track)
        writeWav(File(folder, "${track.name.lowercase()}.wav"), samples)
        println("${track.name.padEnd(8)} ${check(samples)}")
    }
    for (effect in Effect.entries) {
        val mixer = Mixer().apply { effectVolume = 1f }
        mixer.play(effect)
        val samples = ShortArray(2 * 2 * SAMPLE_RATE).also { mixer.render(it, it.size / 2) }
        writeWav(File(folder, "effect-${effect.name.lowercase()}.wav"), samples)
        println("${effect.name.padEnd(8)} peak %6.1f dB".format(Locale.ROOT, 20 * log10(samples.maxOf { abs(it.toInt()) } / 32768.0)))
    }
}

private const val BLOCK = 480

private fun writeWav(file: File, samples: ShortArray) {
    val bytes = samples.size * 2
    val buffer = ByteBuffer.allocate(44 + bytes).order(ByteOrder.LITTLE_ENDIAN)
    buffer.put("RIFF".toByteArray()).putInt(36 + bytes).put("WAVEfmt ".toByteArray())
    buffer.putInt(16).putShort(1).putShort(2).putInt(SAMPLE_RATE).putInt(SAMPLE_RATE * 4).putShort(4).putShort(16)
    buffer.put("data".toByteArray()).putInt(bytes)
    samples.forEach { buffer.putShort(it) }
    file.writeBytes(buffer.array())
}
