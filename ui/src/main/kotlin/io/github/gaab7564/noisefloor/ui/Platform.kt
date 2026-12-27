package io.github.gaab7564.noisefloor.ui

import io.github.gaab7564.noisefloor.core.save.Storage

/** Short vibrations. */
enum class Pulse { TOUCH, HOLD, ALARM }

/** What the game needs from the machine it runs on, besides a screen and a loudspeaker. */
interface Platform {
    val storage: Storage

    fun vibrate(pulse: Pulse)

    /** Called when the player goes back from the title. */
    fun leave()
}
