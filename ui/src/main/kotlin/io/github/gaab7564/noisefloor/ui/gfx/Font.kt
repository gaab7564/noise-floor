package io.github.gaab7564.noisefloor.ui.gfx

import java.io.DataInputStream

/**
 * A fixed width bitmap font. The files are made by the "font" command of the tools module from the
 * public domain X11 fonts: cell width, cell height, ascent, number of glyphs, then for each glyph its
 * character and one 16 bit row of pixels for each line of the cell, leftmost pixel in the highest bit.
 */
class Font private constructor(val advance: Int, val height: Int, val ascent: Int, private val rows: Array<ShortArray?>) {

    fun has(char: Char): Boolean = char.code < rows.size && rows[char.code] != null

    fun width(text: CharSequence): Int = text.length * advance

    /** Draws one line; [y] is the top of the cell. Returns the x of the next character. */
    fun draw(raster: Raster, text: CharSequence, x: Int, y: Int, color: Int, from: Int = 0, to: Int = text.length): Int {
        raster.announce(text, x, y, (to - from) * advance, height)
        var pen = x
        for (index in from until to) {
            glyph(raster, text[index], pen, y, color)
            pen += advance
        }
        return pen
    }

    fun glyph(raster: Raster, char: Char, x: Int, y: Int, color: Int) {
        val bitmap = (if (has(char)) rows[char.code] else rows[MISSING.code]) ?: return
        for (row in bitmap.indices) {
            var bits = bitmap[row].toInt() and 0xFFFF
            var column = 0
            while (bits != 0) {
                if (bits and 0x8000 != 0) raster.set(x + column, y + row, color)
                bits = bits shl 1 and 0xFFFF
                column++
            }
        }
    }

    fun drawCentered(raster: Raster, text: CharSequence, x: Int, y: Int, w: Int, color: Int) {
        draw(raster, text, x + (w - width(text)) / 2, y, color)
    }

    fun drawRight(raster: Raster, text: CharSequence, right: Int, y: Int, color: Int) {
        draw(raster, text, right - width(text), y, color)
    }

    companion object {
        const val MISSING = '?'

        /** Labels of the instruments. */
        val TINY = load("5x8")

        /** Everything on the planning screens. */
        val SMALL = load("6x13")

        /** Dialogue and headings. */
        val STORY = load("9x15")
        val STORY_BOLD = load("9x15B")

        /** Formulas and large figures. */
        val LARGE = load("10x20")

        val ALL = listOf(TINY, SMALL, STORY, STORY_BOLD, LARGE)

        private fun load(name: String): Font {
            val stream = checkNotNull(Font::class.java.getResourceAsStream("/fonts/$name.fnt")) { "missing font $name" }
            return DataInputStream(stream.buffered()).use { input ->
                val advance = input.readUnsignedByte()
                val height = input.readUnsignedByte()
                val ascent = input.readUnsignedByte()
                val count = input.readUnsignedShort()
                val glyphs = List(count) { input.readChar() to ShortArray(height) { input.readShort() } }
                val rows = arrayOfNulls<ShortArray>(glyphs.maxOf { it.first.code } + 1)
                for ((char, bitmap) in glyphs) rows[char.code] = bitmap
                Font(advance, height, ascent, rows)
            }
        }
    }
}
