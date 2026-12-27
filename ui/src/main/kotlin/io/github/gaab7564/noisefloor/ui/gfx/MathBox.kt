package io.github.gaab7564.noisefloor.ui.gfx

/** A piece of a formula, laid out around a baseline like the letters of a line of text. */
abstract class MathBox(val width: Int, val ascent: Int, val descent: Int) {
    val height: Int get() = ascent + descent

    abstract fun draw(raster: Raster, x: Int, baseline: Int, color: Int)
}

class Symbol(private val text: String, private val font: Font = Font.LARGE) :
    MathBox(font.width(text), font.ascent, font.height - font.ascent) {
    override fun draw(raster: Raster, x: Int, baseline: Int, color: Int) {
        font.draw(raster, text, x, baseline - font.ascent, color)
    }
}

class Sequence(private vararg val parts: MathBox) :
    MathBox(parts.sumOf { it.width }, parts.maxOf { it.ascent }, parts.maxOf { it.descent }) {
    override fun draw(raster: Raster, x: Int, baseline: Int, color: Int) {
        var pen = x
        for (part in parts) {
            part.draw(raster, pen, baseline, color)
            pen += part.width
        }
    }
}

class Fraction(private val above: MathBox, private val below: MathBox) :
    MathBox(maxOf(above.width, below.width) + 8, above.height + AXIS + 1, below.height - AXIS + 2) {
    override fun draw(raster: Raster, x: Int, baseline: Int, color: Int) {
        val bar = baseline - AXIS
        above.draw(raster, x + (width - above.width) / 2, bar - 1 - above.descent, color)
        raster.fillRect(x + 1, bar, width - 2, 1, color)
        below.draw(raster, x + (width - below.width) / 2, bar + 2 + below.ascent, color)
    }

    private companion object {
        /** Height of the fraction bar above the baseline: the middle of a minus sign. */
        const val AXIS = 6
    }
}

/** A base with an exponent and an index. */
class Script(private val base: MathBox, private val above: MathBox? = null, private val below: MathBox? = null) : MathBox(
    base.width + maxOf(above?.width ?: 0, below?.width ?: 0) + 1,
    maxOf(base.ascent, if (above == null) 0 else base.ascent - DROP + above.height),
    maxOf(base.descent, if (below == null) 0 else below.descent + LOWER),
) {
    override fun draw(raster: Raster, x: Int, baseline: Int, color: Int) {
        base.draw(raster, x, baseline, color)
        above?.draw(raster, x + base.width + 1, baseline - base.ascent + DROP - above.descent, color)
        below?.draw(raster, x + base.width + 1, baseline + LOWER, color)
    }

    private companion object {
        const val DROP = 10
        const val LOWER = 5
    }
}

class Root(private val content: MathBox) : MathBox(content.width + 12, content.ascent + 3, content.descent) {
    override fun draw(raster: Raster, x: Int, baseline: Int, color: Int) {
        val top = baseline - content.ascent - 2
        val bottom = baseline + content.descent - 2
        raster.line(x + 1, bottom - 7, x + 3, bottom - 9, color)
        raster.line(x + 3, bottom - 9, x + 6, bottom, color)
        raster.line(x + 6, bottom, x + 10, top, color)
        raster.horizontal(x + 10, top, content.width + 2, color)
        content.draw(raster, x + 11, baseline, color)
    }
}
