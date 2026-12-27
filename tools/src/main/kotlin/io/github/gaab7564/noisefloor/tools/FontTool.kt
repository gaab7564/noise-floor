package io.github.gaab7564.noisefloor.tools

import java.io.DataOutputStream
import java.io.File

/** Characters kept in the game: Latin-1, the Greek letters of the formulas and a few symbols. */
private val REPERTOIRE: List<Char> = buildList {
    addAll(' '..'~')
    addAll('\u00A0'..'\u00FF')
    addAll('\u0391'..'\u03A1')
    addAll('\u03A3'..'\u03A9')
    addAll('\u03B1'..'\u03C9')
    addAll("‘’“”„–—…•·√≥≤≈≠−×÷∞∑∫∂½⁻←↑→↓↔▲▼◀▶△▽■□●○◆◇█▌▐░▒▓─│┌┐└┘├┤┬┴┼✓₀₁₂₃₄".toList())
}.distinct().sorted()

private class Bdf(val width: Int, val height: Int, val ascent: Int, val glyphs: Map<Char, ShortArray>)

/** Converts a BDF font. Glyphs missing from it are taken from [fallback], which must have the same cell. */
fun convertFont(source: File, fallback: File, target: File) {
    val main = readBdf(source)
    val spare = readBdf(fallback)
    require(main.width == spare.width && main.height == spare.height) { "different cells" }
    val glyphs = REPERTOIRE.mapNotNull { char -> (main.glyphs[char] ?: spare.glyphs[char])?.let { char to it } }
    DataOutputStream(target.outputStream().buffered()).use { out ->
        out.writeByte(main.width)
        out.writeByte(main.height)
        out.writeByte(main.ascent)
        out.writeShort(glyphs.size)
        for ((char, rows) in glyphs) {
            out.writeChar(char.code)
            rows.forEach { out.writeShort(it.toInt()) }
        }
    }
    println("${target.name}: ${glyphs.size} glyphs, missing ${REPERTOIRE.filter { char -> glyphs.none { it.first == char } }}")
}

private fun readBdf(file: File): Bdf {
    val lines = file.readLines(Charsets.ISO_8859_1)
    val box = lines.first { it.startsWith("FONTBOUNDINGBOX") }.split(" ").drop(1).map { it.toInt() }
    val (width, height, _, descent) = box
    val ascent = height + descent
    val glyphs = HashMap<Char, ShortArray>()
    var code = -1
    var bounds = box
    var index = 0
    while (index < lines.size) {
        val line = lines[index++]
        when {
            line.startsWith("ENCODING") -> code = line.substringAfter(" ").toInt()
            line.startsWith("BBX") -> bounds = line.split(" ").drop(1).map { it.toInt() }
            line == "BITMAP" -> {
                val rows = ShortArray(height)
                for (row in 0 until bounds[1]) {
                    val text = lines[index++]
                    val bits = text.toInt(16) shl (16 - text.length * 4) shr bounds[2]
                    val target = ascent - bounds[3] - bounds[1] + row
                    if (target in 0 until height) rows[target] = bits.toShort()
                }
                if (code in 0..0xFFFF) glyphs[code.toChar()] = rows
            }
        }
    }
    return Bdf(width, height, ascent, glyphs)
}
