package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.missions.Missions
import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.ui.Viewport
import java.io.File
import kotlin.system.exitProcess

private const val USAGE = """usage:
  audit <mission> <report file>      check a mission; the report contains spoilers
  shots <folder> <language> <width> <height> [first mission] [last mission] [answers]
                                     visit every screen and save a picture; some contain spoilers
  sounds <folder>                    export music and effects as WAV files and measure them
  font <bdf> <fallback bdf> <file>   convert an X11 bitmap font"""

fun main(args: Array<String>) {
    when (args.firstOrNull()) {
        "audit" -> audit(args[1].toInt(), File(args[2]))
        "shots" -> {
            val language = Language.entries.first { it.code == args[2] }
            val first = args.getOrNull(5)?.toInt() ?: 1
            val last = args.getOrNull(6)?.toInt() ?: Missions.count
            takePictures(File(args[1]), language, Viewport.of(args[3].toInt(), args[4].toInt()), factor = 2, missions = first..last, answers = Answers.of(args.getOrElse(7) { "0000" }))
        }
        "sounds" -> exportSounds(File(args[1]))
        "font" -> convertFont(File(args[1]), File(args[2]), File(args[3]))
        else -> {
            println(USAGE)
            exitProcess(2)
        }
    }
}
