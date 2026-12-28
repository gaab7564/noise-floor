package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.issue.Writing
import io.github.gaab7564.noisefloor.ui.Acts
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Paragraph
import io.github.gaab7564.noisefloor.ui.Screen
import io.github.gaab7564.noisefloor.ui.Skin
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.Touch
import io.github.gaab7564.noisefloor.ui.audio.Effect
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Icon
import io.github.gaab7564.noisefloor.ui.gfx.Icons
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.math.abs

/**
 * A page to write a longer text on, with its own keyboard. However it is closed, nothing is lost.
 *
 * @param question what the text is about
 * @param maxLength shown to the player, while [fits] decides
 */
class WritingScreen(
    app: App,
    private val question: String,
    initial: String,
    private val maxLength: Int,
    fits: (String) -> Boolean,
    private val onDone: (String) -> Unit,
) : Screen(app) {
    /** A key that writes something else after the shift key. */
    private class Letter(val key: Button, val small: String, val capital: String)

    private val writing = Writing(initial, fits)
    private val letters = ArrayList<Letter>()
    private val scroll = Scroll()
    private lateinit var words: Paragraph
    private var count = ""

    private var isCapital = false
    private var hasSymbols = false
    private var touchedX = 0
    private var touchedY = 0

    private val rowHeight get() = ((view.height - 100) / ROWS).coerceIn(TOUCH, 44)
    private val keysTop get() = view.height - ROWS * rowHeight - 3

    private val left get() = view.leftFor(TOP, keysTop - TOP) + 8
    private val right get() = view.rightFor(TOP, keysTop - TOP) - 12
    private val fieldHeight get() = keysTop - 5 - TOP

    override val isKeyboard get() = true

    override fun layout() {
        letters.clear()
        val from = view.leftFor(keysTop, view.height - keysTop) + 4
        val to = view.rightFor(keysTop, view.height - keysTop) - 4
        val width = minOf(to - from, WIDEST)
        val rows = if (hasSymbols) SYMBOLS else lettersOf(app.texts.language)
        val units = rows.maxOf { it.length }.coerceAtLeast(10).toFloat()
        val start = (from + to - width) / 2

        /** Places a key between two points of a row, which are counted in keys. */
        fun key(row: Int, from: Float, to: Float, label: String, icon: Icon? = null, skin: Skin = Skins.TAPE, font: Font = Font.STORY, acts: Acts = Acts.AT_ONCE, isSelected: () -> Boolean = { false }, action: () -> Unit): Button {
            val x = start + (from * width / units).toInt()
            val end = start + (to * width / units).toInt()
            return Button(x, keysTop + row * rowHeight, end - x, rowHeight, label, icon, skin, font, acts = acts, isSelected = isSelected, action = action).also { buttons += it }
        }

        /** Places the keys of a row and returns where the first one starts. */
        fun keys(row: Int, unit: Float): Float {
            val indent = (units - rows[row].length * unit) / 2
            rows[row].forEachIndexed { column, char ->
                val small = char.toString()
                val at = indent + column * unit
                val key = key(row, at, at + unit, small) { type(if (isCapital) small.uppercase() else small) }
                letters += Letter(key, small, small.uppercase())
            }
            return indent
        }
        keys(0, 1f)
        keys(1, 1f)
        // Two keys more on the last row of letters.
        val side = keys(2, minOf(1f, (units - 2) / rows[2].length))
        if (!hasSymbols) key(2, 0f, side, "", Icons.SHIFT, isSelected = { isCapital }) { shift() }
        key(2, units - side, units, "←", acts = Acts.REPEATEDLY) { edit(writing::erase) }

        val share = units / 11
        key(3, 0f, 1.5f * share, if (hasSymbols) "ABC" else "?123", font = Font.SMALL, acts = Acts.WHEN_RELEASED) { turn() }
        key(3, 1.5f * share, 2.5f * share, "'") { type("'") }
        key(3, 2.5f * share, 3.5f * share, ",") { type(",") }
        key(3, 3.5f * share, 5.5f * share, text("keyboard.space"), font = Font.TINY) { type(" ") }
        key(3, 5.5f * share, 6.5f * share, ".") { type(".") }
        key(3, 6.5f * share, 7.5f * share, "", Icons.ENTER) { type("\n") }
        key(3, 7.5f * share, 8.5f * share, "", Icons.LEFT, acts = Acts.REPEATEDLY) { edit(writing::moveLeft) }
        key(3, 8.5f * share, 9.5f * share, "", Icons.RIGHT, acts = Acts.REPEATEDLY) { edit(writing::moveRight) }
        key(3, 9.5f * share, units, text("common.done"), skin = Skins.MAIN, font = Font.SMALL, acts = Acts.WHEN_RELEASED) { finish() }
        refresh()
    }

    /** From the letters to the symbols and back. */
    private fun turn() {
        hasSymbols = !hasSymbols
        rebuild()
    }

    private fun type(text: String) {
        if (!writing.insert(text)) app.play(Effect.REFUSE)
        refresh()
    }

    private fun edit(change: () -> Unit) {
        change()
        refresh()
    }

    private fun shift() {
        isCapital = !isCapital
        showLetters()
    }

    private fun showLetters() {
        for (letter in letters) letter.key.label = if (isCapital) letter.capital else letter.small
    }

    /** After every key: the page follows the cursor and a sentence starts with a capital. */
    private fun refresh() {
        words = Paragraph(writing.text, Font.SMALL, right - left - 2 * PADDING)
        count = "${writing.text.length}/$maxLength"
        val y = words.lineOf(writing.cursor) * words.lineHeight
        scroll.resize(content = words.height + 2 * PADDING, window = fieldHeight)
        scroll.show(y, y + words.lineHeight + 2 * PADDING)
        isCapital = !hasSymbols && writing.isAtStartOfSentence
        showLetters()
    }

    private fun finish() {
        app.close()
        onDone(writing.text)
    }

    override fun back(): Boolean {
        finish()
        return true
    }

    /** A tap moves the cursor; dragging scrolls. */
    override fun touch(kind: Touch, x: Int, y: Int) {
        if (kind == Touch.DOWN) {
            touchedX = x
            touchedY = y
        }
        if (touchedY !in TOP until TOP + fieldHeight) return
        val offset = scroll.offset
        scroll.touch(kind, y)
        if (kind != Touch.UP || abs(x - touchedX) > TAP_SLOP || abs(y - touchedY) > TAP_SLOP) return
        edit { writing.moveTo(words.placeAt(x - left - PADDING, y - TOP - PADDING + offset)) }
    }

    override fun paint(raster: Raster) {
        raster.fill(Palette.INK)
        raster.ditherRect(0, 0, raster.width, raster.height, Palette.NIGHT, 6)
        Font.SMALL.draw(raster, question, view.leftFor(0, TOP) + 8, 4, Palette.LAMP)
        Font.SMALL.drawRight(raster, count, view.rightFor(0, TOP) - 12, 4, Palette.MIST)

        raster.fillRect(left, TOP, right - left, fieldHeight, Palette.INK)
        raster.window(left, TOP, right - left, fieldHeight)
        val y = PADDING - scroll.offset
        words.draw(raster, PADDING, y, Palette.CREAM)
        if (app.clock % 1f < 0.6f) {
            raster.fillRect(PADDING - 1 + words.xOf(writing.cursor), y + words.lineOf(writing.cursor) * words.lineHeight, 1, words.lineHeight, Palette.SODIUM)
        }
        raster.fullWindow()
        raster.frame(left, TOP, right - left, fieldHeight, Palette.DUSK)
        scroll.drawBar(raster, right + 4, TOP, fieldHeight)
    }

    private companion object {
        const val ROWS = 4
        const val TOP = 20
        const val PADDING = 5
        const val TAP_SLOP = 6

        /** On a wide screen the keys at the ends should not be too far from the thumbs. */
        const val WIDEST = 660
        val SYMBOLS = listOf("1234567890", "-/:;()!?\"+", "#%=*&@_°")
    }
}
