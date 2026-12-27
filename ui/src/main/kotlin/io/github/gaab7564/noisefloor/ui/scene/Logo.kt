package io.github.gaab7564.noisefloor.ui.scene

import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster

/**
 * The title, standing in noise up to its ankles: below a fixed level the letters break up into the same
 * grain that surrounds them.
 */
class Logo(private val scale: Int) {
    private val letterWidth = 6 * scale
    private val advance = letterWidth + scale + scale / 2
    private val letterHeight = 9 * scale
    private val gap = 3 * scale

    val width: Int get() = 5 * advance - (advance - letterWidth)
    val height: Int get() = 2 * letterHeight + gap

    private val letters = Raster(width, letterHeight * 2 + gap)

    init {
        word("NOISE", 0)
        word("FLOOR", letterHeight + gap)
    }

    private fun word(text: String, y: Int) {
        text.forEachIndexed { index, letter -> letter(letter, index * advance, y) }
    }

    /** Letters are bars two units thick on a grid of six by nine, with the outer corners cut. */
    private fun letter(letter: Char, x: Int, y: Int) {
        val shape = SHAPES.getValue(letter)
        for (row in 0 until 9) for (column in 0 until 6) {
            if (shape[row][column] == '#') letters.fillRect(x + column * scale, y + row * scale, scale, scale, SOLID)
        }
        for (i in 0 until scale) {
            // Cut corners.
            letters.fillRect(x, y + i, scale - i, 1, 0)
            letters.fillRect(x + letterWidth - scale + i, y + letterHeight - 1 - i, scale - i, 1, 0)
        }
    }

    fun draw(raster: Raster, x: Int, y: Int, clock: Float, calm: Boolean) {
        val drawing = if (calm) 0 else (clock * 10).toInt()
        val floor = height - letterHeight * 3 / 9
        for (row in 0 until height) {
            val depth = (row - floor) / (height - floor).toFloat()
            val shift = if (depth > 0f) ((Noise.at(row, drawing) - 0.5f) * depth * 9f).toInt() else 0
            for (column in 0 until width) {
                if (letters.pixels[row * width + column] == 0) continue
                if (depth > 0f && Noise.at(column, row, drawing) < depth * 0.55f) continue
                raster.set(x + column + shift + 1, y + row + 1, Palette.INK)
                raster.set(x + column + shift, y + row, if (depth > 0.35f) Palette.AURORA else if (depth > 0f) Palette.GLOW else Palette.CREAM)
            }
        }
        grain(raster, x - 14, y + floor, width + 28, height - floor + 10, drawing)
        raster.line(x - 14, y + floor, x + width + 13, y + floor, Palette.SODIUM, dash = 3)
    }

    private fun grain(raster: Raster, x: Int, y: Int, w: Int, h: Int, drawing: Int) {
        for (row in 1 until h) for (column in 0 until w) {
            val density = 0.03f + 0.22f * row / h
            val edge = minOf(column, w - column).coerceAtMost(14) / 14f
            val dice = Noise.at(column + 500, row, drawing + 3)
            if (dice < density * edge) raster.set(x + column, y + row, if (dice < density * 0.3f) Palette.AURORA else Palette.MOSS)
        }
    }

    private companion object {
        const val SOLID = -1

        val SHAPES = mapOf(
            'N' to listOf("##..##", "###.##", "###.##", "######", "######", "##.###", "##.###", "##..##", "##..##"),
            'O' to listOf("######", "######", "##..##", "##..##", "##..##", "##..##", "##..##", "######", "######"),
            'I' to listOf("..##..", "..##..", "..##..", "..##..", "..##..", "..##..", "..##..", "..##..", "..##.."),
            'S' to listOf("######", "######", "##....", "######", "######", "....##", "....##", "######", "######"),
            'E' to listOf("######", "######", "##....", "#####.", "#####.", "##....", "##....", "######", "######"),
            'F' to listOf("######", "######", "##....", "#####.", "#####.", "##....", "##....", "##....", "##...."),
            'L' to listOf("##....", "##....", "##....", "##....", "##....", "##....", "##....", "######", "######"),
            'R' to listOf("######", "######", "##..##", "##..##", "######", "#####.", "##.##.", "##..##", "##..##"),
        )
    }
}
