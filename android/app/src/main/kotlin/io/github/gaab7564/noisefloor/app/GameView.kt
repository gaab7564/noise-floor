package io.github.gaab7564.noisefloor.app

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Rect
import android.os.Build
import android.view.Choreographer
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.WindowInsets
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Hole
import io.github.gaab7564.noisefloor.ui.Touch
import io.github.gaab7564.noisefloor.ui.Viewport

/**
 * Shows the small picture made by the game, enlarged by a whole factor, and passes on the touches.
 *
 * Everything happens on the main thread, once for each refresh of the screen: a frame takes a few
 * milliseconds, and without other threads there is nothing to synchronize.
 */
class GameView(context: Context) : SurfaceView(context), SurfaceHolder.Callback, Choreographer.FrameCallback {
    lateinit var game: App

    private var isResumed = false
    private var hasSurface = false

    /** What the system says about the camera: how much it takes on each side, and the shape of every hole. */
    private var cutoutLeft = 0
    private var cutoutRight = 0
    private var cutouts: List<Rect> = emptyList()

    private var bitmap: Bitmap? = null
    private var opaque = IntArray(0)
    private val target = Rect()
    private val paint = Paint().apply { isFilterBitmap = false }
    private var lastFrame = 0L
    private var lastTouch = 0L

    /** The finger that the game follows. */
    private var finger = NO_FINGER

    init {
        holder.addCallback(this)
        isHapticFeedbackEnabled = true
    }

    fun resume() {
        isResumed = true
        lastTouch = System.nanoTime()
        schedule()
    }

    fun pause() {
        isResumed = false
        Choreographer.getInstance().removeFrameCallback(this)
    }

    private fun schedule() {
        Choreographer.getInstance().removeFrameCallback(this)
        lastFrame = 0L
        if (isResumed && hasSurface) Choreographer.getInstance().postFrameCallback(this)
    }

    override fun surfaceCreated(holder: SurfaceHolder) = Unit

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        hasSurface = true
        fit()
        schedule()
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        hasSurface = false
        schedule()
    }

    /** The camera hole changes side when the phone is turned around. */
    override fun onApplyWindowInsets(insets: WindowInsets): WindowInsets {
        if (Build.VERSION.SDK_INT >= 28) {
            val cutout = insets.displayCutout
            cutoutLeft = cutout?.safeInsetLeft ?: 0
            cutoutRight = cutout?.safeInsetRight ?: 0
            cutouts = cutout?.boundingRects.orEmpty()
            if (hasSurface) fit()
        }
        return super.onApplyWindowInsets(insets)
    }

    /**
     * The holes on the short sides. One in the middle of a long side takes no room from the controls. If the
     * system does not say how high a hole is, the whole side is kept free.
     */
    private fun holes(): List<Hole> {
        val onLeft = cutouts.filter { it.right <= cutoutLeft }.ifEmpty { listOf(Rect(0, 0, cutoutLeft, height)) }
        val onRight = cutouts.filter { it.left >= width - cutoutRight }.ifEmpty { listOf(Rect(width - cutoutRight, 0, width, height)) }
        return (onLeft + onRight).filter { !it.isEmpty }.map { Hole(it.left, it.top, it.right, it.bottom) }
    }

    private fun fit() {
        val view = Viewport.of(width, height, holes())
        game.resize(view)
        bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        opaque = IntArray(view.width * view.height)
        target.set(view.offsetX, view.offsetY, view.offsetX + view.width * view.factor, view.offsetY + view.height * view.factor)
    }

    override fun doFrame(frameTimeNanos: Long) {
        Choreographer.getInstance().postFrameCallback(this)
        val seconds = if (lastFrame == 0L) 0f else (frameTimeNanos - lastFrame) / 1e9f
        lastFrame = frameTimeNanos
        show(game.frame(seconds).pixels)
        // A plan takes minutes of thought, but a forgotten phone should still go to sleep.
        val isUsed = frameTimeNanos - lastTouch < AWAKE_NANOS
        if (keepScreenOn != isUsed) keepScreenOn = isUsed
    }

    private fun show(pixels: IntArray) {
        val picture = bitmap ?: return
        for (index in pixels.indices) opaque[index] = pixels[index] or OPAQUE
        picture.setPixels(opaque, 0, picture.width, 0, 0, picture.width, picture.height)
        val canvas = holder.lockHardwareCanvas() ?: return
        try {
            canvas.drawColor(BORDER)
            canvas.drawBitmap(picture, null, target, paint)
        } finally {
            holder.unlockCanvasAndPost(canvas)
        }
    }

    /**
     * The game has no use for more than one finger, so only the first one counts. On a keyboard it is the last
     * one instead: whoever types with two thumbs touches a key before leaving the one before.
     */
    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        lastTouch = System.nanoTime()
        val changed = event.actionIndex
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> press(event, changed)
            MotionEvent.ACTION_POINTER_DOWN -> if (game.top.isKeyboard) {
                val last = event.findPointerIndex(finger)
                if (last >= 0) pass(Touch.UP, event, last)
                press(event, changed)
            }
            MotionEvent.ACTION_MOVE -> {
                val index = event.findPointerIndex(finger)
                if (index >= 0) pass(Touch.MOVE, event, index)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> if (event.getPointerId(changed) == finger) {
                finger = NO_FINGER
                pass(Touch.UP, event, changed)
            }
            MotionEvent.ACTION_CANCEL -> {
                finger = NO_FINGER
                pass(Touch.CANCEL, event, 0)
            }
        }
        return true
    }

    private fun press(event: MotionEvent, index: Int) {
        finger = event.getPointerId(index)
        pass(Touch.DOWN, event, index)
    }

    private fun pass(kind: Touch, event: MotionEvent, index: Int) {
        game.touch(kind, game.view.toPictureX(event.getX(index)), game.view.toPictureY(event.getY(index)))
    }

    private companion object {
        const val NO_FINGER = -1
        const val OPAQUE = 0xFF shl 24
        const val BORDER = 0xFF07080F.toInt()
        const val AWAKE_NANOS = 300_000_000_000L
    }
}
