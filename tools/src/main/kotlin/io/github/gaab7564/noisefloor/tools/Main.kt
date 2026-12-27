package io.github.gaab7564.noisefloor.tools

import java.io.File
import kotlin.system.exitProcess

private const val USAGE = """usage:
  audit <mission> <report file>   check a mission; the report contains spoilers"""

fun main(args: Array<String>) {
    when (args.firstOrNull()) {
        "audit" -> audit(args[1].toInt(), File(args[2]))
        else -> {
            println(USAGE)
            exitProcess(2)
        }
    }
}
