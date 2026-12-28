package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.issue.Phone
import io.github.gaab7564.noisefloor.core.save.Storage
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Platform
import io.github.gaab7564.noisefloor.ui.Pulse
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

/** A machine without screen, loudspeaker or disk. */
class FakePlatform(var saved: String? = null, var time: Long = 0L, model: String = "TEST-PHONE") : Platform {
    override val storage = object : Storage {
        override fun read(): String? = saved

        override fun write(text: String) {
            saved = text
        }
    }

    override fun now(): Long = time

    override fun vibrate(pulse: Pulse) = Unit

    override fun leave() = Unit

    override val phone = Phone("1.0.0", "16", model)

    /** What the next text field will be filled with. */
    var typing = ""

    /** Every page opened in the browser. Without one there is no browser. */
    val pages = ArrayList<String>()
    var hasBrowser = true
    var clipboard = ""

    override fun editText(title: String, text: String, maxLength: Int, onDone: (String) -> Unit) = onDone(typing.take(maxLength))

    override fun openBrowser(address: String): Boolean {
        if (hasBrowser) pages += address
        return hasBrowser
    }

    override fun copy(text: String) {
        clipboard = text
    }
}

/** Writes a picture enlarged by a whole factor, as the phone would show it. */
fun Raster.writePng(file: File, factor: Int = 2) {
    val image = BufferedImage(width * factor, height * factor, BufferedImage.TYPE_INT_RGB)
    for (y in 0 until image.height) for (x in 0 until image.width) {
        image.setRGB(x, y, pixels[y / factor * width + x / factor])
    }
    file.parentFile?.mkdirs()
    ImageIO.write(image, "png", file)
}

/** Lets some time pass at ten frames a second, like a very slow phone. */
fun App.play(seconds: Float): Raster {
    var last = frame(SLOW_FRAME)
    repeat((seconds / SLOW_FRAME).toInt()) { last = frame(SLOW_FRAME) }
    return last
}

private const val SLOW_FRAME = 0.1f
