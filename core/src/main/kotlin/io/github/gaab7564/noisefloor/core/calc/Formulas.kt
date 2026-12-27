package io.github.gaab7564.noisefloor.core.calc

import io.github.gaab7564.noisefloor.core.physics.Acoustics

/** One entry of a formula form: a symbol, its unit and the number shown when the form is opened. */
class Term(val symbol: String, val unit: String, val initial: Double)

/**
 * A law ready to be filled in. The calculator does the arithmetic; choosing the law and the numbers is
 * up to the player.
 *
 * @property page manual page that explains the law; the formula is available once that page is
 */
class Formula(
    val id: String,
    val page: String,
    val result: Term,
    val inputs: List<Term>,
    val compute: (DoubleArray) -> Double,
)

object Formulas {
    val ALL = listOf(
        Formula(
            "level", "sound", Term("L", "dB", 0.0),
            listOf(Term("L₁", "dB", 44.0), Term("r", "m", 1.0), Term("A", "dB", 0.0)),
        ) { (source, distance, loss) -> Acoustics.levelAt(source, distance, loss) },
        Formula(
            "distance", "sound", Term("r", "m", 0.0),
            listOf(Term("L₁", "dB", 44.0), Term("L", "dB", 30.0), Term("A", "dB", 0.0)),
        ) { (source, level, loss) -> Acoustics.distanceFor(source, level, loss) },
        Formula(
            "sum", "sum", Term("L", "dB", 0.0),
            listOf(Term("L₁", "dB", 40.0), Term("L₂", "dB", 40.0)),
        ) { (first, second) -> Acoustics.sum(first, second) },
        Formula(
            "straight", "plan", Term("d", "m", 0.0),
            listOf(Term("Δx", "m", 3.0), Term("Δy", "m", 4.0)),
        ) { (across, up) -> kotlin.math.hypot(across, up) },
        Formula(
            "energy", "plan", Term("E", "J", 0.0),
            listOf(Term("P", "W", 300.0), Term("Δt", "s", 10.0)),
        ) { (power, seconds) -> power * seconds },
    )
}
