package io.github.gaab7564.noisefloor.ui

import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Icon
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/** Smallest side of anything that can be touched: 48 dp on every screen the game is made for. */
const val TOUCH = 34

/** Colours of a group of controls. */
class Skin(val back: Int, val edge: Int, val text: Int, val active: Int, val activeText: Int, val off: Int)

object Skins {
    /** Planning tools: a phosphor screen. */
    val LAB = Skin(Palette.INK, Palette.MOSS, Palette.GLOW, Palette.AURORA, Palette.INK, Palette.MOSS)

    /** Story and execution: the menu of a tape recorder. */
    val TAPE = Skin(Palette.INK, Palette.DUSK, Palette.CREAM, Palette.CREAM, Palette.INK, Palette.DUSK)

    /** The one button that matters on a screen. */
    val MAIN = Skin(Palette.INK, Palette.SODIUM, Palette.LAMP, Palette.SODIUM, Palette.INK, Palette.DUSK)
}

/** When a button does its work. */
enum class Acts {
    WHEN_RELEASED,

    /** Like the keys of a typewriter. */
    AT_ONCE,

    /** At once, and again and again while it is held. */
    REPEATEDLY,
}

/**
 * A rectangle that can be pressed.
 *
 * @property holdSeconds if greater than zero, how long it must be held before [action] is called
 */
class Button(
    val x: Int,
    val y: Int,
    val w: Int,
    val h: Int,
    var label: String,
    val icon: Icon? = null,
    val skin: Skin = Skins.LAB,
    val font: Font = Font.SMALL,
    val holdSeconds: Float = 0f,
    val acts: Acts = Acts.WHEN_RELEASED,
    val isEnabled: () -> Boolean = { true },
    val isSelected: () -> Boolean = { false },
    val action: () -> Unit,
) {
    fun contains(px: Int, py: Int): Boolean = px in x until x + w && py in y until y + h

    fun draw(raster: Raster, pressed: Boolean, held: Float) {
        val enabled = isEnabled()
        val lit = enabled && (isSelected() || pressed && holdSeconds == 0f)
        raster.fillRect(x + 1, y + 1, w - 2, h - 2, if (lit) skin.active else skin.back)
        raster.frame(x + 1, y + 1, w - 2, h - 2, if (enabled) skin.edge else Palette.INDIGO)
        if (pressed && holdSeconds > 0f) {
            raster.fillRect(x + 2, y + 2, ((w - 4) * held).toInt(), h - 4, Palette.EMBER)
        }
        val color = if (!enabled) skin.off else if (lit) skin.activeText else skin.text
        drawContent(raster, color)
    }

    private fun drawContent(raster: Raster, color: Int) {
        if (icon == null) {
            font.drawCentered(raster, label, x, y + (h - font.height) / 2 + 1, w, color)
        } else if (label.isEmpty()) {
            icon.draw(raster, x + (w - icon.width) / 2, y + (h - icon.height) / 2, color)
        } else {
            val total = icon.height + 4 + Font.TINY.height
            val top = y + (h - total) / 2 + 1
            icon.draw(raster, x + (w - icon.width) / 2, top, color)
            Font.TINY.drawCentered(raster, label, x, top + icon.height + 3, w, color)
        }
    }
}

/** Widths of the buttons of a row: all equal, unless a label under its icon needs more than its share. */
fun shareWidth(total: Int, labels: List<String>): IntArray {
    val equal = total / labels.size
    val needs = labels.map { Font.TINY.width(it) + 2 }
    if (needs.all { it <= equal }) return IntArray(labels.size) { equal }
    val widths = IntArray(labels.size) { maxOf(TOUCH, needs[it]) }
    val spare = (total - widths.sum()) / labels.size
    return IntArray(labels.size) { widths[it] + spare }
}

/** Text broken into lines that fit a given width. Built once, drawn many times. */
class Paragraph(val text: String, val font: Font, val width: Int, private val leading: Int = 0) {
    private val starts: IntArray
    private val ends: IntArray

    init {
        val limit = (width / font.advance).coerceAtLeast(1)
        val from = ArrayList<Int>()
        val to = ArrayList<Int>()
        var start = 0
        while (start <= text.length) {
            val hardEnd = text.indexOf('\n', start).let { if (it < 0) text.length else it }
            var end = hardEnd
            if (end - start > limit) {
                var space = text.lastIndexOf(' ', start + limit)
                if (space > start && isBeforeUnit(space)) space = text.lastIndexOf(' ', space - 1)
                end = if (space > start) space else start + limit
            }
            from += start
            to += end
            start = if (end < text.length && (text[end] == ' ' || text[end] == '\n')) end + 1 else end
            if (end == text.length) break
        }
        starts = from.toIntArray()
        ends = to.toIntArray()
    }

    /** A number and its unit stay on the same line. */
    private fun isBeforeUnit(space: Int): Boolean {
        if (!text[space - 1].isDigit()) return false
        var end = space + 1
        while (end < text.length && text[end] !in " \n.,;:)") end++
        return text.substring(space + 1, end) in UNITS
    }

    val lines: Int get() = starts.size

    val lineHeight: Int get() = font.height + leading

    val height: Int get() = lines * lineHeight

    /** Position in [text] of the end of a line. */
    fun endOf(line: Int): Int = ends[line]

    /** Line where a cursor is shown when it is before the character at [place]. */
    fun lineOf(place: Int): Int {
        var line = starts.size - 1
        while (starts[line] > place) line--
        return line
    }

    /** Distance of a cursor from the left side. */
    fun xOf(place: Int): Int = (place - starts[lineOf(place)]) * font.advance

    /** Position in [text] nearest to a point of the paragraph. */
    fun placeAt(x: Int, y: Int): Int {
        val line = Math.floorDiv(y, lineHeight).coerceIn(0, starts.size - 1)
        return (starts[line] + Math.floorDiv(x + font.advance / 2, font.advance)).coerceIn(starts[line], ends[line])
    }

    /** Draws the first [characters] characters. */
    fun draw(raster: Raster, x: Int, y: Int, color: Int, characters: Int = text.length) {
        for (line in starts.indices) {
            if (starts[line] >= characters) return
            font.draw(raster, text, x, y + line * lineHeight, color, starts[line], minOf(ends[line], characters))
        }
    }

    fun drawCentered(raster: Raster, x: Int, y: Int, color: Int) {
        for (line in starts.indices) {
            val shift = (width - (ends[line] - starts[line]) * font.advance) / 2
            font.draw(raster, text, x + shift, y + line * lineHeight, color, starts[line], ends[line])
        }
    }

    private companion object {
        val UNITS = setOf("s", "min", "h", "m", "km", "dB", "K", "°C", "W", "kW", "mW", "mW/m²", "V", "A", "J", "kJ", "J/K", "Ω", "MHz", "Mbit", "%", "kg", "g", "cm")
    }
}

/** Divides a long [text] into paragraphs of at most [lines] lines, at the end of a sentence if there is one. */
fun paragraphs(text: String, font: Font, width: Int, lines: Int): List<Paragraph> = buildList {
    var rest = text
    while (true) {
        val whole = Paragraph(rest, font, width)
        if (whole.lines <= lines) {
            add(whole)
            return@buildList
        }
        val room = whole.endOf(lines - 1)
        val sentence = SENTENCE_END.findAll(rest).map { it.range.first + 1 }.lastOrNull { it <= room }
        add(Paragraph(rest.substring(0, sentence ?: room), font, width))
        rest = rest.substring(sentence ?: room).trimStart()
    }
}

private val SENTENCE_END = Regex("[.?!:](?= )")
