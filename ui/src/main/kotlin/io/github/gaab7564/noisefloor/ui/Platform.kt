package io.github.gaab7564.noisefloor.ui

import io.github.gaab7564.noisefloor.core.issue.Phone
import io.github.gaab7564.noisefloor.core.save.Storage

/** Short vibrations. */
enum class Pulse { TOUCH, HOLD, ALARM }

/** What the game needs from the machine it runs on, besides a screen and a loudspeaker. */
interface Platform {
    val storage: Storage

    /** Milliseconds since 1970. */
    fun now(): Long

    fun vibrate(pulse: Pulse)

    /** Called when the player goes back from the title. */
    fun leave()

    /** What a report says about the machine. */
    val phone: Phone

    /** Lets the player write a longer text with the keyboard of the system, then calls [onDone] with it. */
    fun editText(title: String, text: String, maxLength: Int, onDone: (String) -> Unit)

    /** Opens a page in the browser and never in another app. Returns false if there is no browser. */
    fun openBrowser(address: String): Boolean

    fun copy(text: String)
}
