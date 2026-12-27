package io.github.gaab7564.noisefloor.ui

import io.github.gaab7564.noisefloor.ui.audio.Effect
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/**
 * One page of the game, or a panel on top of another page.
 *
 * [layout] builds the controls. It is called when the screen opens and whenever the size of the picture or
 * the language changes, so everything that depends on them must be computed there.
 */
abstract class Screen(protected val app: App) {
    protected val buttons = ArrayList<Button>()

    private var pressed: Button? = null
    private var heldFor = 0f

    /** False if the finger came down on a button, which then keeps it even if it slides away. */
    private var isOnPage = false

    /** Panels are drawn over the screen below, which stays visible. */
    open val isPanel: Boolean = false

    protected val view: Viewport get() = app.view

    protected fun text(key: String): String = app.texts[key]

    fun rebuild() {
        buttons.clear()
        pressed = null
        isOnPage = false
        layout()
    }

    protected abstract fun layout()

    protected abstract fun paint(raster: Raster)

    open fun update(seconds: Float) = Unit

    /** Returns false if the screen has no use for the gesture. */
    open fun back(): Boolean = false

    /** Touches that no button wants. */
    protected open fun touch(kind: Touch, x: Int, y: Int) = Unit

    fun draw(raster: Raster) {
        paint(raster)
        for (index in buttons.indices) {
            val button = buttons[index]
            val held = if (button === pressed && button.holdSeconds > 0) heldFor / button.holdSeconds else 0f
            button.draw(raster, button === pressed, held)
        }
        paintOver(raster)
    }

    /** Drawn after the buttons. */
    protected open fun paintOver(raster: Raster) = Unit

    fun advance(seconds: Float) {
        holdButton(seconds)
        update(seconds)
    }

    private fun holdButton(seconds: Float) {
        val button = pressed ?: return
        if (button.holdSeconds == 0f) return
        heldFor += seconds
        if (heldFor >= button.holdSeconds) {
            pressed = null
            app.platform.vibrate(Pulse.HOLD)
            button.action()
        }
    }

    fun onTouch(kind: Touch, x: Int, y: Int) {
        when (kind) {
            Touch.DOWN -> {
                pressed = buttons.lastOrNull { it.contains(x, y) && it.isEnabled() }
                heldFor = 0f
                isOnPage = buttons.none { it.contains(x, y) }
                if (isOnPage) touch(kind, x, y)
                if (pressed != null) app.platform.vibrate(Pulse.TOUCH)
            }
            Touch.MOVE -> if (isOnPage) touch(kind, x, y) else if (pressed?.contains(x, y) == false) pressed = null
            Touch.CANCEL -> {
                pressed = null
                isOnPage = false
            }
            Touch.UP -> {
                val button = pressed
                pressed = null
                if (isOnPage) {
                    isOnPage = false
                    touch(kind, x, y)
                } else if (button != null && button.holdSeconds == 0f && button.contains(x, y)) {
                    app.play(Effect.CLICK)
                    button.action()
                }
            }
        }
    }

    /** Lets the tests reach every control. */
    val controls: List<Button> get() = buttons
}

/** [CANCEL] means that the system took the finger away, for example for a gesture of its own. */
enum class Touch { DOWN, MOVE, UP, CANCEL }
