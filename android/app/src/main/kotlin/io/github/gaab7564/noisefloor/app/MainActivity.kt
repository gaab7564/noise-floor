package io.github.gaab7564.noisefloor.app

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager.LayoutParams
import android.window.OnBackInvokedDispatcher
import io.github.gaab7564.noisefloor.ui.App

/** Connects the game to Android: full screen, Back, pause and resume. */
class MainActivity : Activity() {
    private lateinit var saves: SaveFile
    private lateinit var game: App
    private lateinit var view: GameView
    private lateinit var speaker: Speaker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        saves = SaveFile(filesDir)
        view = GameView(this)
        game = App(AndroidPlatform(saves, view, ::finish))
        view.game = game
        speaker = Speaker(game.mixer)
        setContentView(view)
        useWholeScreen()
        if (Build.VERSION.SDK_INT >= 33) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT) { game.back() }
        }
    }

    /** Since Android 13 the callback registered in [onCreate] is used instead. */
    @Deprecated("Deprecated in Java")
    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    @SuppressLint("GestureBackNavigation")
    override fun onBackPressed() = game.back()

    override fun onResume() {
        super.onResume()
        game.resume()
        speaker.start()
        view.resume()
    }

    override fun onPause() {
        view.pause()
        game.pause()
        speaker.stop()
        // The system may close the app at any time from now on.
        saves.flush()
        super.onPause()
    }

    override fun onDestroy() {
        saves.close()
        super.onDestroy()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideBars()
    }

    /** Draws behind the bars and around the camera; the game keeps its controls away from the hole. */
    private fun useWholeScreen() {
        if (Build.VERSION.SDK_INT >= 28) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    if (Build.VERSION.SDK_INT >= 30) LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                    else LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        hideBars()
    }

    private fun hideBars() {
        if (Build.VERSION.SDK_INT >= 30) {
            // From Android 15 on this is the only behaviour there is.
            @Suppress("DEPRECATION")
            if (Build.VERSION.SDK_INT < 35) window.setDecorFitsSystemWindows(false)
            window.insetsController?.apply {
                hide(WindowInsets.Type.systemBars())
                systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            hideBarsBeforeAndroid11()
        }
    }

    @Suppress("DEPRECATION")
    private fun hideBarsBeforeAndroid11() {
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
    }
}
