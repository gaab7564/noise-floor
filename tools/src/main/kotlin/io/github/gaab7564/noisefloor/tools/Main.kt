package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.ui.Viewport
import java.io.File
import kotlin.system.exitProcess

private const val USAGE = """usage:
  audit <mission> <report file>      check a mission; the report contains spoilers
  shots <folder> <language> <width> <height>
                                     visit every screen and save a picture; some contain spoilers
  sounds <folder>                    export music and effects as WAV files and measure them
  font <bdf> <fallback bdf> <file>   convert an X11 bitmap font"""

fun main(args: Array<String>) {
    when (args.firstOrNull()) {
        "audit" -> audit(args[1].toInt(), File(args[2]))
        "shots" -> {
            val language = Language.entries.first { it.code == args[2] }
            takePictures(File(args[1]), language, Viewport.of(args[3].toInt(), args[4].toInt()), factor = 2)
        }
        "sounds" -> exportSounds(File(args[1]))
        "font" -> convertFont(File(args[1]), File(args[2]), File(args[3]))
        else -> {
            println(USAGE)
            exitProcess(2)
        }
    }
}
