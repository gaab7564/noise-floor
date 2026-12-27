package io.github.gaab7564.noisefloor.app

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Process
import io.github.gaab7564.noisefloor.ui.audio.Mixer
import io.github.gaab7564.noisefloor.ui.audio.SAMPLE_RATE

/** Plays what the mixer renders, from [start] to [stop], on a thread of its own. */
class Speaker(private val mixer: Mixer) {
    private var worker: Worker? = null

    fun start() {
        if (worker == null) worker = Worker().also { it.start() }
    }

    fun stop() {
        worker?.isStopping = true
        worker?.join()
        worker = null
    }

    private inner class Worker : Thread("speaker") {
        @Volatile var isStopping = false

        override fun run() {
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
            val track = open()
            val block = ShortArray(2 * FRAMES)
            track.play()
            while (!isStopping) {
                mixer.render(block, FRAMES)
                if (track.write(block, 0, block.size) < 0) break
            }
            track.pause()
            track.flush()
            track.release()
        }

        private fun open(): AudioTrack {
            val smallest = AudioTrack.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_OUT_STEREO, AudioFormat.ENCODING_PCM_16BIT)
            return AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .build(),
                )
                .setBufferSizeInBytes(maxOf(2 * smallest, 8 * FRAMES))
                .build()
        }
    }

    private companion object {
        /** About 12 ms of sound for each call. */
        const val FRAMES = 512
    }
}
