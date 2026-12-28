package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.core.calc.Expression
import io.github.gaab7564.noisefloor.core.calc.Formula
import io.github.gaab7564.noisefloor.core.calc.InputLine
import io.github.gaab7564.noisefloor.core.calc.Term
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Button
import io.github.gaab7564.noisefloor.ui.Screen
import io.github.gaab7564.noisefloor.ui.Skins
import io.github.gaab7564.noisefloor.ui.TOUCH
import io.github.gaab7564.noisefloor.ui.Touch
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Icon
import io.github.gaab7564.noisefloor.ui.gfx.Icons
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import kotlin.math.abs
import kotlin.math.roundToInt

/** What is written on the calculator. It is kept while the game is open, so closing the panel loses nothing. */
class CalculatorMemory {
    val expression = InputLine()
    var last = 0.0
    var formula: Formula? = null

    /** Text of each field of the open formula. */
    val fields = ArrayList<InputLine>()
    var field = 0
    var browsing = false

    /** First law shown in the list. */
    var firstShown = 0
}

/**
 * A scientific calculator with the laws of the manual ready to be filled in. It covers the right side of
 * the screen, so the map stays visible.
 */
class CalculatorPanel(app: App, private val memory: CalculatorMemory, private val formulas: List<Formula>) : Screen(app) {
    private var left = 0
    private var displayTop = 0
    private var result: Double? = null

    /** While positive, the answer deserves a towel. */
    private var towel = 0f

    override val isPanel get() = true

    private val columnWidth get() = ((view.safeWidth - DRAWER) / COLUMNS).coerceIn(TOUCH, 40)
    private val drawerWidth get() = minOf(DRAWER, view.safeWidth - columnWidth * COLUMNS)

    override fun layout() {
        val rowHeight = ((view.height - DISPLAY - 14) / (ROWS.size + 1)).coerceIn(TOUCH, 38)
        left = view.width - view.safeRight - columnWidth * COLUMNS - 3
        val top = view.height - rowHeight * (ROWS.size + 1) - 3
        displayTop = top - DISPLAY - 3
        if (!memory.browsing) {
            layoutEditing(top, rowHeight)
            ROWS.forEachIndexed { row, keys ->
                keys.forEachIndexed { column, key ->
                    val font = if (key.length > 2) Font.SMALL else Font.STORY
                    buttons += Button(left + column * columnWidth, top + (row + 1) * rowHeight, columnWidth, rowHeight, label(key), font = font) { press(key) }
                }
            }
        }
        buttons += Button(view.width - view.safeRight - 40 - 3, displayTop, 40, DISPLAY, "×", font = Font.STORY) { app.close() }
        buttons += Button(left - drawerWidth + 4, displayTop, drawerWidth - 6, TOUCH, text(if (isDrawerOpen) "calc.keys" else "calc.formulas"), skin = Skins.MAIN) { toggle() }
        if (memory.browsing) layoutList() else memory.formula?.let { layoutForm(it) }
        refresh()
    }

    /** The first row moves the cursor and erases: wider keys, because they are pressed many times in a row. */
    private fun layoutEditing(y: Int, height: Int) {
        val half = columnWidth / 2f
        fun key(from: Int, to: Int, label: String, icon: Icon? = null, isEnabled: () -> Boolean = { entry.text.isNotEmpty() }, action: () -> Unit) {
            val x = left + (from * half).toInt()
            buttons += Button(x, y, left + (to * half).toInt() - x, height, label, icon, font = Font.STORY, isEnabled = isEnabled, action = action)
        }
        key(0, 3, "", Icons.LEFT, { entry.cursor > 0 }) { move(entry::moveLeft) }
        key(3, 6, "", Icons.RIGHT, { entry.cursor < entry.text.length }) { move(entry::moveRight) }
        key(6, 10, "C") { press("C") }
        key(10, 14, "←", isEnabled = { entry.cursor > 0 }) { press("←") }
    }

    private fun move(by: () -> Unit) {
        by()
        freshField = false
        refresh()
    }

    private val isDrawerOpen get() = memory.browsing || memory.formula != null

    private fun label(key: String) = if (key == ".") app.texts.language.decimalSeparator.toString() else key

    /** The laws take the place of the keys while one is being chosen. If there are too many, the last cell turns the list. */
    private fun layoutList() {
        val top = displayTop + DISPLAY + 3
        val rows = (view.height - top) / TOUCH
        val cells = rows * LIST_COLUMNS
        val shown = if (formulas.size <= cells) cells else cells - 1
        val width = (view.width - view.safeRight - 3 - (left - drawerWidth + 4)) / LIST_COLUMNS

        fun cell(index: Int, label: String, action: () -> Unit) {
            val x = left - drawerWidth + 4 + index / rows * width
            buttons += Button(x, top + index % rows * TOUCH, width, TOUCH, label, font = Font.TINY, action = action)
        }
        val from = memory.firstShown
        for (index in from until minOf(from + shown, formulas.size)) cell(index - from, text("formula.${formulas[index].id}")) { choose(formulas[index]) }
        if (formulas.size > cells) cell(cells - 1, text("calc.more")) {
            memory.firstShown = if (from + shown < formulas.size) from + shown else 0
            rebuild()
        }
    }

    private fun choose(formula: Formula) {
        memory.browsing = false
        memory.formula = formula
        memory.fields.clear()
        formula.inputs.forEach { memory.fields += InputLine(app.texts.number(it.initial, 0)) }
        openField(0)
        rebuild()
    }

    private fun layoutForm(formula: Formula) {
        formula.inputs.forEachIndexed { index, _ ->
            buttons += Button(left - drawerWidth + 4, displayTop + (index + 1) * (TOUCH + 2), drawerWidth - 6, TOUCH, "", isSelected = { memory.field == index }) {
                openField(index)
                refresh()
            }
        }
    }

    /** The first key pressed in a field replaces its content, as on a real form. */
    private var freshField = true

    private fun openField(index: Int) {
        memory.field = index
        freshField = true
        entry.moveTo(entry.text.length)
    }

    private fun toggle() {
        if (isDrawerOpen) {
            memory.browsing = false
            memory.formula = null
        } else {
            memory.browsing = true
        }
        rebuild()
    }

    /** The line being written: the sum, or a field of the open law. */
    private val entry: InputLine get() = if (memory.formula != null) memory.fields[memory.field] else memory.expression

    private fun press(key: String) {
        when (key) {
            "C" -> entry.replace("")
            "←" -> entry.erase()
            "=" -> {
                conclude()
                return
            }
            "LAST" -> type(reusable(memory.last))
            "10^x" -> type("10^(")
            "x²" -> type("^2")
            "e^x" -> type("exp(")
            "log", "ln", "√" -> type("$key(")
            "." -> type(app.texts.language.decimalSeparator.toString())
            else -> type(key)
        }
        freshField = false
        refresh()
    }

    private fun type(text: String) {
        if (memory.formula != null && freshField) entry.replace("")
        entry.insert(text, if (memory.formula == null) MAX_LENGTH else FIELD_LENGTH)
    }

    /** Computes the expression, or moves to the next field of the form. */
    private fun conclude() {
        if (memory.formula != null) {
            openField((memory.field + 1) % memory.fields.size)
        } else {
            val value = Expression.evaluate(memory.expression.text) ?: return
            memory.last = value
            memory.expression.replace(reusable(value))
            celebrate(value)
        }
        refresh()
    }

    /** A number as it goes back into a sum. A power of ten needs brackets, or another power would not see all of it. */
    private fun reusable(value: Double): String = app.texts.precise(value).let { if ('×' in it && memory.formula == null) "($it)" else it }

    private fun celebrate(value: Double) {
        if (abs(value - 42.0) < 1e-9) towel = 1f
    }

    private fun refresh() {
        val formula = memory.formula
        result = if (formula == null) Expression.evaluate(memory.expression.text) else {
            val values = memory.fields.map { Expression.evaluate(it.text) }
            if (values.any { it == null }) null else formula.compute(DoubleArray(values.size) { values[it]!! }).takeIf { it.isFinite() }
        }
        if (formula != null) result?.let {
            if (it != memory.last) celebrate(it)
            memory.last = it
        }
        resultText = result?.let { app.texts.precise(it) } ?: text("calc.error")
        // Only a part of a long line fits on the display: the one around the cursor.
        val room = (displayWidth - 10) / Font.SMALL.advance
        first = first.coerceIn(0, (entry.text.length - room).coerceAtLeast(0)).coerceIn((entry.cursor - room).coerceAtLeast(0), entry.cursor)
    }

    private var resultText = ""

    /** First character on the display. */
    private var first = 0

    private val displayWidth get() = view.width - view.safeRight - 40 - 6 - left

    /** A tap on the display moves the cursor there, and so does dragging. */
    override fun touch(kind: Touch, x: Int, y: Int) {
        if (memory.browsing || y !in displayTop until displayTop + DISPLAY || x !in left until left + displayWidth) return
        move { entry.moveTo(first + ((x - left - 6) / Font.SMALL.advance.toFloat()).roundToInt()) }
    }

    override fun update(seconds: Float) {
        towel = (towel - seconds).coerceAtLeast(0f)
    }

    override fun paint(raster: Raster) {
        val panelLeft = if (isDrawerOpen) left - drawerWidth else left
        raster.fillRect(panelLeft, displayTop - 4, view.width - panelLeft, view.height - displayTop + 4, Palette.INK)
        raster.frame(panelLeft, displayTop - 4, view.width - view.safeRight - panelLeft, view.height - displayTop + 4, Palette.MOSS)
        val width = displayWidth
        raster.fillRect(left + 2, displayTop, width, DISPLAY, Palette.PINE)
        if (!memory.browsing) drawLine(raster)
        if (memory.formula == null) Font.LARGE.drawRight(raster, resultText, left + width - 4, displayTop + 17, Palette.CREAM)
        if (towel > 0f) drawTowel(raster, left + 8, displayTop + 18)
    }

    private fun drawLine(raster: Raster) {
        val room = (displayWidth - 10) / Font.SMALL.advance
        Font.SMALL.draw(raster, entry.text, left + 6, displayTop + 3, Palette.GLOW, first, minOf(entry.text.length, first + room))
        if (app.clock % 1f < 0.6f) raster.fillRect(left + 5 + (entry.cursor - first) * Font.SMALL.advance, displayTop + 2, 1, 14, Palette.LAMP)
    }

    override fun paintOver(raster: Raster) {
        val formula = memory.formula ?: return
        val x = left - drawerWidth + 12
        val right = left - 10
        for (index in formula.inputs.indices) {
            val term = formula.inputs[index]
            val y = displayTop + (index + 1) * (TOUCH + 2)
            val active = memory.field == index
            val color = if (active) Palette.INK else Palette.GLOW
            Font.STORY.draw(raster, term.symbol, x, y + 10, color)
            Font.SMALL.drawRight(raster, term.unit, right, y + 12, color)
            drawNumber(raster, memory.fields[index].text, Font.STORY, x + SYMBOL, right - unitWidth(term), y + 10, color)
        }
        val y = displayTop + (formula.inputs.size + 1) * (TOUCH + 2) + 4
        Font.STORY_BOLD.draw(raster, formula.result.symbol, x, y + 4, Palette.LAMP)
        Font.SMALL.drawRight(raster, formula.result.unit, right, y + 6, Palette.LAMP)
        drawNumber(raster, resultText, Font.STORY_BOLD, x + SYMBOL, right - unitWidth(formula.result), y + 4, Palette.CREAM)
    }

    /** Long numbers get smaller letters. */
    private fun drawNumber(raster: Raster, number: String, font: Font, left: Int, right: Int, y: Int, color: Int) {
        if (font.width(number) <= right - left) font.drawRight(raster, number, right, y, color)
        else Font.SMALL.drawRight(raster, number, right, y + 2, color)
    }

    private fun unitWidth(term: Term) = maxOf(20, Font.SMALL.width(term.unit) + 4)

    private fun drawTowel(raster: Raster, x: Int, y: Int) {
        raster.fillRect(x, y, 16, 2, Palette.LAMP)
        raster.fillRect(x + 2, y + 2, 12, 13, Palette.BLUSH)
        raster.fillRect(x + 2, y + 11, 12, 1, Palette.ROSE)
        raster.fillRect(x + 2, y + 13, 12, 1, Palette.ROSE)
    }

    private companion object {
        const val COLUMNS = 7
        const val DISPLAY = 40
        const val DRAWER = 178

        /** Columns of the list of laws. */
        const val LIST_COLUMNS = 3

        /** Room for the symbol in front of a field. */
        const val SYMBOL = 20

        /** Longest expression, and longest number in a field of a law: a negative one with a power of ten. */
        const val MAX_LENGTH = 40
        const val FIELD_LENGTH = 16

        val ROWS = listOf(
            listOf("7", "8", "9", "÷", "(", ")", "×10^"),
            listOf("4", "5", "6", "×", "^", "√", "LAST"),
            listOf("1", "2", "3", "−", "log", "10^x", "π"),
            listOf("0", ".", "=", "+", "ln", "e^x", "x²"),
        )
    }
}
