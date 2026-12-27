package io.github.gaab7564.noisefloor.ui.audio

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/** Short sounds, computed the first time they are needed. */
enum class Effect(private val seconds: Float, private val wave: (t: Float, noise: Float) -> Float) {
    CLICK(0.04f, { t, noise -> 0.16f * noise * exp(-t * 180f) + 0.16f * tone(1500f, t) * exp(-t * 120f) }),
    PLACE(0.10f, { t, _ -> 0.2f * tone(660f + 440f * t / 0.1f, t) * exp(-t * 35f) }),
    ERASE(0.12f, { t, _ -> 0.2f * tone(520f - 260f * t / 0.12f, t) * exp(-t * 28f) }),
    REFUSE(0.20f, { t, _ -> 0.16f * square(150f, t) * exp(-t * 14f) }),
    TYPE(0.025f, { t, noise -> 0.07f * (noise * 0.6f + tone(2100f, t)) * exp(-t * 220f) }),
    COMMIT(0.9f, { t, noise -> 0.45f * tone(70f + 90f * exp(-t * 18f), t) * exp(-t * 6f) + 0.12f * noise * exp(-t * 30f) }),
    STEP(0.06f, { t, noise -> 0.1f * noise * exp(-t * 90f) + 0.14f * tone(110f, t) * exp(-t * 60f) }),
    GRAZE(0.7f, { t, _ -> 0.16f * tone(1760f, t) * exp(-t * 7f) + 0.08f * tone(2637f, t) * exp(-t * 9f) }),
    ALARM(1.6f, { t, noise ->
        val pitch = if ((t * 5f).toInt() % 2 == 0) 740f else 554f
        (0.24f * square(pitch, t) + 0.05f * noise) * (1f - t / 1.6f)
    }),
    SUCCESS(1.4f, { t, _ ->
        0.13f * tone(587f, t) * exp(-t * 3f) + (if (t > 0.16f) 0.13f * tone(880f, t) * exp(-(t - 0.16f) * 3f) else 0f) +
            (if (t > 0.32f) 0.13f * tone(1319f, t) * exp(-(t - 0.32f) * 2.5f) else 0f)
    }),
    LAUNCH(9f, { t, noise ->
        val swell = (t / 1.2f).coerceAtMost(1f) * (1f - t / 9f)
        swell * (0.5f * noise + 0.22f * tone(38f, t) + 0.12f * tone(55f + 3f * sin(t * 2.2f), t))
    }),
    TAPE(0.35f, { t, noise -> 0.14f * noise * sin(PI.toFloat() * t / 0.35f) + 0.1f * square(60f, t) * exp(-t * 20f) }),
    ;

    internal val samples: FloatArray by lazy(::synthesize)

    private fun synthesize(): FloatArray {
        val size = (seconds * SAMPLE_RATE).toInt()
        var noise = 0x1234567
        var smooth = 0f
        return FloatArray(size) { index ->
            noise = noise xor (noise shl 13)
            noise = noise xor (noise ushr 17)
            noise = noise xor (noise shl 5)
            smooth += (noise / 2.1474836E9f - smooth) * 0.4f
            // The last few milliseconds fade out so that no sound ends with a click.
            val tail = ((size - index) / 200f).coerceAtMost(1f)
            wave(index / SAMPLE_RATE.toFloat(), smooth) * tail
        }
    }
}

private fun tone(frequency: Float, t: Float): Float = sin(2f * PI.toFloat() * frequency * t)

private fun square(frequency: Float, t: Float): Float = if ((frequency * t) % 1f < 0.5f) 1f else -1f
