package io.github.gaab7564.noisefloor.ui.screens

import io.github.gaab7564.noisefloor.ui.gfx.Font
import io.github.gaab7564.noisefloor.ui.gfx.Fraction
import io.github.gaab7564.noisefloor.ui.gfx.MathBox
import io.github.gaab7564.noisefloor.ui.gfx.Root
import io.github.gaab7564.noisefloor.ui.gfx.Script
import io.github.gaab7564.noisefloor.ui.gfx.Sequence
import io.github.gaab7564.noisefloor.ui.gfx.Symbol

/** A page of the manual. [mission] is the first mission that needs it. */
class ManualPage(val id: String, val mission: Int, val formulas: List<MathBox>)

/** The laws of the game, with their formulas. The words are in the text tables. */
object Manual {
    private fun large(text: String) = Symbol(text)

    private fun small(text: String) = Symbol(text, Font.SMALL)

    /** A letter with an index. */
    private fun indexed(letter: String, index: String) = Script(large(letter), below = small(index))

    private fun raised(base: String, exponent: String) = Script(large(base), above = small(exponent))

    private fun over(above: String, below: String) = Fraction(large(above), large(below))

    private fun row(vararg parts: Any) = Sequence(*Array(parts.size) { parts[it] as? MathBox ?: large(parts[it] as String) })

    private val pages = listOf(
        ManualPage("plan", 1, listOf(row("r = ", Root(row(raised("Δx", "2"), " + ", raised("Δy", "2")))), row("E = ΣPΔt"))),
        ManualPage(
            "sound", 1,
            listOf(
                row("L = ", indexed("L", "1"), " − 20·log ", over("r", "1 m"), " − ΣA"),
                row("r = ", raised("10", "(L₁−ΣA−L)/20"), " m"),
            ),
        ),
        ManualPage("noise", 2, listOf(row("L = 10·log (", raised("10", "L₁/10"), " + ", raised("10", "L₂/10"), ")"))),
        ManualPage(
            "heat", 2,
            listOf(
                row("T = ", indexed("T", "a"), " + (", indexed("T", "0"), " − ", indexed("T", "a"), ")·", raised("e", "−t/τ")),
                row("t = τ·ln ", Fraction(row(indexed("T", "0"), " − ", indexed("T", "a")), row("T − ", indexed("T", "a")))),
                row("ΔT = ", over("P·τ", "C")),
            ),
        ),
        ManualPage("people", 3, listOf(row("t = 8 h · ", raised("2", "−(L−85)/3")))),
        ManualPage("power", 4, listOf(row("P = V·I"), row("I = ", over("ΣP", "V")))),
        ManualPage(
            "discharge", 4,
            listOf(
                row("V = ", indexed("V", "0"), "·", raised("e", "−t/RC")),
                row("t = RC·ln ", Fraction(indexed("V", "0"), large("V"))),
                row("RC = t / ln ", Fraction(indexed("V", "0"), large("V"))),
            ),
        ),
        ManualPage("parallel", 5, listOf(row(over("1", "R"), " = ", Fraction(large("1"), indexed("R", "1")), " + ", Fraction(large("1"), indexed("R", "2"))))),
        ManualPage("logic", 6, listOf(row("t = −τ·ln (1 − s)"))),
        ManualPage(
            "radio", 7,
            listOf(row("S = ", Fraction(large("P"), row("4π·", raised("r", "2"), "·D"))), row("r = ", Root(over("P", "4π·S·D")))),
        ),
        ManualPage("channel", 7, listOf(row("C = B·", indexed("log", "2"), " (1 + ", over("S", "N"), ")"), row("t = ", over("D", "C")))),
        ManualPage("pair", 8, listOf(row("ΔL = |", indexed("L", "A"), " − ", indexed("L", "B"), "|"))),
        ManualPage("memory", 9, emptyList()),
        ManualPage(
            "orbit", 10,
            listOf(
                row("T = 2π·", Root(Fraction(raised("a", "3"), large("GM")))),
                row("cos θ = ", over("R", "R + h")),
                row(indexed("t", "v"), " = ", over("T·θ", "360°")),
            ),
        ),
    )

    fun pagesFor(mission: Int): List<ManualPage> = pages.filter { it.mission <= mission }
}
