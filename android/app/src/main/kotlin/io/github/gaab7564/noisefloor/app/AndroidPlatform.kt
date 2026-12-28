package io.github.gaab7564.noisefloor.app

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.AtomicFile
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.View
import io.github.gaab7564.noisefloor.BuildConfig
import io.github.gaab7564.noisefloor.core.issue.Phone
import io.github.gaab7564.noisefloor.core.save.Storage
import io.github.gaab7564.noisefloor.ui.Platform
import io.github.gaab7564.noisefloor.ui.Pulse
import java.io.File
import java.io.IOException
import java.util.concurrent.Executors

class AndroidPlatform(override val storage: Storage, private val view: View, private val onLeave: () -> Unit) : Platform {
    override fun now(): Long = System.currentTimeMillis()

    /** Haptic feedback, unlike the vibrator, needs no permission and follows the settings of the phone. */
    override fun vibrate(pulse: Pulse) {
        val constant = when (pulse) {
            Pulse.TOUCH -> HapticFeedbackConstants.KEYBOARD_TAP
            Pulse.HOLD -> HapticFeedbackConstants.LONG_PRESS
            Pulse.ALARM -> if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(constant)
    }

    override fun leave() = onLeave()

    override val phone = Phone(BuildConfig.VERSION_NAME, Build.VERSION.RELEASE, Build.MODEL)

    /**
     * The selector decides who can open the page: only apps that open any address, which are the browsers. Without
     * it the app of GitHub could take the page and forget what is already filled in.
     */
    override fun openBrowser(address: String): Boolean {
        val anyPage = Intent(Intent.ACTION_VIEW, Uri.fromParts("https", "", null)).addCategory(Intent.CATEGORY_BROWSABLE)
        val page = Intent(Intent.ACTION_VIEW, Uri.parse(address)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        page.selector = anyPage
        return try {
            view.context.startActivity(page)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    override fun copy(text: String) {
        view.context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Noise Floor", text))
    }
}

/** The saved game. It is written after every change, on another thread so that no frame has to wait. */
class SaveFile(folder: File) : Storage {
    private val file = AtomicFile(File(folder, "save.txt"))
    private val writer = Executors.newSingleThreadExecutor()

    override fun read(): String? = try {
        file.readFully().decodeToString()
    } catch (_: IOException) {
        null
    }

    override fun write(text: String) {
        writer.execute { store(text) }
    }

    private fun store(text: String) {
        try {
            val out = file.startWrite()
            try {
                out.write(text.encodeToByteArray())
                file.finishWrite(out)
            } catch (error: IOException) {
                file.failWrite(out)
                throw error
            }
        } catch (error: IOException) {
            // A full disk is no reason to stop the game.
            Log.w("NoiseFloor", "the game could not be saved", error)
        }
    }

    /** Waits until everything has been written. */
    fun flush() {
        writer.submit {}.get()
    }

    /** Ends the thread that writes. Nothing can be saved afterwards. */
    fun close() = writer.shutdown()
}
