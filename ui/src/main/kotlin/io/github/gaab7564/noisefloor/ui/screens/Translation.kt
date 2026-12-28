package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.core.translate.Translator
import kotlin.concurrent.thread

/** A translation in progress. It takes some seconds, so it has a thread of its own and the picture never stops. */
class Translation(language: Language, text: String) {
    /** From 0 to 100. */
    @Volatile
    var percent = 0
        private set

    /** Null until [isOver], and also after it if something went wrong. */
    @Volatile
    var result: String? = null
        private set

    @Volatile
    var isOver = false
        private set

    @Volatile
    private var isStopped = false

    init {
        thread(name = "translation", isDaemon = true) {
            try {
                result = Translator.load(language).translate(text, onProgress = { percent = (it * 100).toInt() }, isStopped = { isStopped })
            } catch (_: Exception) {
                // The page says that it did not work and keeps the text as it was.
            } catch (_: OutOfMemoryError) {
                // The same: only this thread needed so much.
            }
            isOver = true
        }
    }

    fun stop() {
        isStopped = true
    }
}
