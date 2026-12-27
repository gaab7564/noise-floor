package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.ui.Paragraph
import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/**
 * A data sheet drawn as a card. The card keeps out of the way of what it describes: [onLeft] says on which
 * side of the map it goes.
 */
class SheetPanel(private val sheet: Sheet, maxWidth: Int) {
    private val wide = minOf(maxWidth, WIDTH)
    private val words = Paragraph(sheet.text, Font.SMALL, wide - 2 * PADDING)
    private val rowHeights = sheet.rows.map { (name, value) -> if (fitsOneLine(name, value)) 14 else 27 }

    val width: Int get() = wide
    val height: Int = 22 + rowHeights.sum() + (if (sheet.text.isEmpty()) 0 else words.height + 4) + 4

    private fun fitsOneLine(name: String, value: String) =
        Font.SMALL.width(name) + Font.SMALL.width(value) + 10 <= wide - 2 * PADDING

    fun draw(raster: Raster, x: Int, y: Int) {
        raster.fillRect(x, y, wide, height, Palette.INK)
        raster.frame(x, y, wide, height, Palette.AURORA)
        raster.fillRect(x, y, wide, 17, Palette.PINE)
        Font.SMALL.draw(raster, sheet.title, x + PADDING, y + 3, Palette.GLOW)
        var top = y + 21
        for (index in sheet.rows.indices) {
            val (name, value) = sheet.rows[index]
            Font.SMALL.draw(raster, name, x + PADDING, top, Palette.MIST)
            Font.SMALL.drawRight(raster, value, x + wide - PADDING, top + rowHeights[index] - 14, Palette.LAMP)
            top += rowHeights[index]
        }
        words.draw(raster, x + PADDING, top + 3, Palette.CREAM)
    }

    companion object {
        const val WIDTH = 216
        private const val PADDING = 7
    }
}
