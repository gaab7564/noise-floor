package io.github.gaab7564.noisefloor.ui.audio

/** The four pieces of music. */
enum class Track { TITLE, PLAN, RUN, STORY }

/**
 * A piece of music that writes itself one sixteenth at a time and repeats after [length] sixteenths.
 */
abstract class Song(val beatsPerMinute: Float, val length: Int, val volume: Float) {
    val samplesPerStep: Int = (SAMPLE_RATE * 60f / beatsPerMinute / 4f).toInt()

    /** Seconds taken by a number of sixteenths. */
    protected fun seconds(steps: Float): Float = steps * samplesPerStep / SAMPLE_RATE

    /** Starts the notes of sixteenth number [step]. [tension] goes from 0 to 1. */
    abstract fun play(step: Int, synth: Synth, tension: Float)

    /** Repeatable dice: the same step always gives the same number, from 0 to 1. */
    protected fun chance(step: Int, salt: Int): Float {
        var hash = step * 374_761_393 + salt * 668_265_263
        hash = (hash xor (hash ushr 13)) * 1_274_126_177
        return ((hash xor (hash ushr 16)) and 0xFFFF) / 65_536f
    }

    companion object {
        fun of(track: Track): Song = when (track) {
            Track.TITLE -> TitleSong
            Track.PLAN -> PlanSong
            Track.RUN -> RunSong
            Track.STORY -> StorySong
        }
    }
}

private val PAD = Instrument(
    Wave.SAW, gain = 0.055f, attack = 1.6f, decay = 2f, sustain = 0.8f, release = 2.6f,
    detune = 0.004f, cutoff = 420f, cutoffSweep = 500f, room = 0.5f,
)
private val BELL = Instrument(
    Wave.SINE, gain = 0.09f, attack = 0.002f, decay = 1.6f, release = 0.8f,
    modulatorRatio = 3.5f, modulatorDepth = 0.22f, echo = 0.5f, room = 0.5f,
)
private val DEEP = Instrument(Wave.TRIANGLE, gain = 0.2f, attack = 0.03f, decay = 1.5f, sustain = 0.6f, release = 0.5f, cutoff = 300f)
private val KEYS = Instrument(
    Wave.SINE, gain = 0.1f, attack = 0.004f, decay = 1.9f, release = 0.5f,
    modulatorRatio = 1f, modulatorDepth = 0.3f, echo = 0.18f, room = 0.4f,
)
private val WIND = Instrument(
    Wave.NOISE, gain = 0.035f, attack = 3f, decay = 3f, sustain = 0.7f, release = 4f, cutoff = 300f, cutoffSweep = 500f, room = 0.3f,
)

/** Slow chords, a bell that climbs through them and wind. */
private object TitleSong : Song(beatsPerMinute = 76f, length = 256, volume = 2.1f) {
    private val chords = arrayOf(
        intArrayOf(38, 57, 60, 64, 65), intArrayOf(34, 57, 62, 65, 69),
        intArrayOf(31, 58, 62, 65, 69), intArrayOf(33, 57, 62, 64, 69),
    )
    private val climb = intArrayOf(1, 2, 3, 4, 3, 2, 4, 1)

    override fun play(step: Int, synth: Synth, tension: Float) {
        val chord = chords[step / 32 % 4]
        if (step % 32 == 0) {
            for (index in 1 until chord.size) synth.note(PAD, chord[index].toFloat(), seconds(31f), pan = 0.2f + 0.15f * index)
            synth.note(DEEP, chord[0].toFloat(), seconds(28f), 0.8f)
        }
        if (step % 64 == 16) synth.note(WIND, 60f, seconds(40f))
        // The second half of the piece is fuller than the first.
        val busy = step >= 128
        if (step % 4 == 0 && (busy || step % 8 == 0)) {
            val note = chord[climb[step / 4 % 8]] + if (busy && step % 32 >= 16) 12 else 0
            synth.note(BELL, note + 12f, seconds(3f), if (step % 16 == 0) 0.8f else 0.5f, pan = 0.35f + 0.3f * chance(step, 3))
        }
    }
}

/** Made to be forgotten: no pulse, few notes, and phrases of different lengths that rarely meet. */
private object PlanSong : Song(beatsPerMinute = 54f, length = 640, volume = 1.9f) {
    private val roots = intArrayOf(38, 41, 33, 43, 38)
    private val scale = intArrayOf(62, 65, 67, 69, 72, 74, 77)
    private val softPad = Instrument(
        Wave.TRIANGLE, gain = 0.12f, attack = 3.5f, decay = 3f, sustain = 0.8f, release = 5f,
        detune = 0.003f, cutoff = 500f, cutoffSweep = 300f, room = 0.6f,
    )
    private val drop = Instrument(
        Wave.SINE, gain = 0.075f, attack = 0.012f, decay = 2.2f, release = 1f,
        modulatorRatio = 2f, modulatorDepth = 0.08f, echo = 0.6f, room = 0.7f,
    )

    override fun play(step: Int, synth: Synth, tension: Float) {
        val root = roots[step / 128 % 5]
        if (step % 64 == 0) {
            synth.note(softPad, root + 12f, seconds(60f), 0.9f, pan = 0.4f)
            synth.note(softPad, root + 19f, seconds(60f), 0.7f, pan = 0.6f)
            synth.note(softPad, root + 26f, seconds(52f), 0.45f, pan = 0.5f)
        }
        if (step % 128 == 32) synth.note(WIND, 60f, seconds(48f), 0.6f)
        if (step % 5 == 2 && chance(step, 7) < 0.32f) {
            val note = scale[(chance(step, 11) * scale.size).toInt()]
            synth.note(drop, note.toFloat(), seconds(4f), 0.4f + 0.5f * chance(step, 5), pan = 0.25f + 0.5f * chance(step, 9))
        }
    }
}

/** Distorted bass and drums. Tension opens the filters and adds layers. */
private object RunSong : Song(beatsPerMinute = 126f, length = 256, volume = 1.7f) {
    private val bass = Instrument(
        Wave.SAW, gain = 0.24f, attack = 0.003f, decay = 0.16f, sustain = 0.25f, release = 0.05f,
        detune = 0.006f, cutoff = 260f, cutoffSweep = 1500f,
    )
    private val kick = Instrument(Wave.SINE, gain = 0.5f, attack = 0.001f, decay = 0.22f, release = 0.05f, pitchDrop = 5f)
    private val snare = Instrument(Wave.NOISE, gain = 0.2f, attack = 0.001f, decay = 0.16f, release = 0.05f, cutoff = 5200f, room = 0.25f)
    private val hat = Instrument(Wave.NOISE, gain = 0.06f, attack = 0.001f, decay = 0.05f, release = 0.02f, cutoff = 11_000f)
    private val pulse = Instrument(
        Wave.PULSE, gain = 0.05f, attack = 0.002f, decay = 0.14f, release = 0.05f, detune = 0.003f, cutoff = 900f, cutoffSweep = 2600f, echo = 0.5f,
    )
    private val siren = Instrument(
        Wave.SAW, gain = 0.045f, attack = 0.5f, decay = 1f, sustain = 0.8f, release = 0.6f, detune = 0.012f, cutoff = 700f, cutoffSweep = 1200f, room = 0.4f,
    )
    private val roots = intArrayOf(26, 26, 29, 24)
    private val line = intArrayOf(0, -1, 0, 12, -1, 0, 0, -1, 10, -1, 0, 0, 12, -1, 7, 10)

    override fun play(step: Int, synth: Synth, tension: Float) {
        val beat = step % 16
        val root = roots[step / 64 % 4]
        synth.brightness = 0.75f + tension * 1.6f

        val interval = line[beat]
        if (interval >= 0) synth.note(bass, (root + interval).toFloat(), seconds(0.8f), if (beat % 4 == 0) 1f else 0.8f)
        if (beat % 8 == 0 || beat == 10 || tension > 0.6f && beat % 4 == 0) synth.note(kick, 33f, seconds(1f))
        if (beat % 8 == 4) synth.note(snare, 60f, seconds(1f))
        if (beat % 4 == 2 || tension > 0.35f && beat % 2 == 0 || tension > 0.75f) {
            synth.note(hat, 60f, seconds(0.5f), if (beat % 4 == 2) 1f else 0.6f, pan = 0.6f)
        }
        if (step % 64 == 0) {
            synth.note(siren, root + 36f, seconds(30f), 0.5f + 0.5f * tension, pan = 0.35f)
            synth.note(siren, root + 43f, seconds(30f), 0.4f + 0.6f * tension, pan = 0.65f)
        }
        if (tension > 0.25f && beat % 3 == 0) {
            synth.note(pulse, root + 36f + PENTATONIC[(step / 3) % PENTATONIC.size], seconds(0.7f), tension, pan = 0.3f + 0.4f * (beat / 16f))
        }
    }

    private val PENTATONIC = intArrayOf(0, 3, 7, 10, 12, 7, 3, 15)
}

/** An electric piano on a tape that has been played too many times. */
private object StorySong : Song(beatsPerMinute = 66f, length = 256, volume = 2.7f) {
    private val chords = arrayOf(
        intArrayOf(41, 57, 60, 64), intArrayOf(40, 55, 59, 62), intArrayOf(38, 53, 57, 64), intArrayOf(36, 52, 59, 62),
    )
    private val melody = mapOf(4 to 69, 10 to 72, 14 to 71, 40 to 67, 46 to 69, 76 to 74, 80 to 72, 86 to 69, 108 to 67, 116 to 64)

    override fun play(step: Int, synth: Synth, tension: Float) {
        val chord = chords[step / 32 % 4]
        val position = step % 32
        if (position == 0) {
            synth.note(DEEP, chord[0].toFloat(), seconds(24f), 0.7f)
            for (index in 1 until chord.size) synth.note(PAD, chord[index].toFloat(), seconds(30f), 0.5f, pan = 0.2f + 0.2f * index)
        }
        if (position == 0 || position == 14 || position == 22) {
            for (index in 1 until chord.size) {
                synth.note(KEYS, chord[index].toFloat(), seconds(8f), if (position == 0) 0.7f else 0.42f, pan = 0.3f + 0.13f * index)
            }
        }
        // The melody is heard only once every two rounds.
        if (step >= 128) melody[step - 128]?.let { synth.note(KEYS, it + 12f, seconds(6f), 0.75f, pan = 0.55f) }
    }
}
