package io.github.gaab7564.noisefloor.core.calc

import io.github.gaab7564.noisefloor.core.physics.Acoustics
import io.github.gaab7564.noisefloor.core.physics.Electricity
import io.github.gaab7564.noisefloor.core.physics.Heat
import io.github.gaab7564.noisefloor.core.physics.Periods
import io.github.gaab7564.noisefloor.core.physics.Radio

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
        Formula(
            "temperature", "heat", Term("T", "°C", 0.0),
            listOf(Term("T₀", "°C", 20.0), Term("Ta", "°C", 5.0), Term("t", "s", 10.0), Term("τ", "s", 12.0)),
        ) { (start, air, seconds, constant) -> air + Heat.rise(start - air, seconds, constant) },
        Formula(
            "cooling", "heat", Term("t", "s", 0.0),
            listOf(Term("T₀", "°C", 20.0), Term("Ta", "°C", 5.0), Term("T", "°C", 8.0), Term("τ", "s", 12.0)),
        ) { (start, air, end, constant) -> Heat.timeToReach(start, end, air, constant) },
        Formula(
            "settling", "heat", Term("ΔT", "K", 0.0),
            listOf(Term("P", "W", 300.0), Term("τ", "s", 12.0), Term("C", "J/K", 600.0)),
        ) { (power, constant, capacity) -> Heat.settlingRise(power, capacity, constant) },
        Formula(
            "exposure", "people", Term("t", "h", 0.0), listOf(Term("L", "dB", 85.0)),
        ) { (level) -> Acoustics.dailyExposure(level) },
        Formula(
            "current", "power", Term("I", "A", 0.0), listOf(Term("ΣP", "W", 2000.0), Term("V", "V", 230.0)),
        ) { (power, volts) -> Electricity.current(power, volts) },
        Formula(
            "voltage", "discharge", Term("V", "V", 0.0),
            listOf(Term("V₀", "V", 24.0), Term("t", "s", 5.0), Term("RC", "s", 10.0)),
        ) { (volts, seconds, constant) -> Electricity.discharge(volts, seconds, constant) },
        Formula(
            "holdup", "discharge", Term("t", "s", 0.0),
            listOf(Term("V₀", "V", 24.0), Term("V", "V", 12.0), Term("RC", "s", 10.0)),
        ) { (from, to, constant) -> Electricity.holdUp(from, to, constant) },
        Formula(
            "constant", "discharge", Term("RC", "s", 0.0),
            listOf(Term("V₀", "V", 24.0), Term("V", "V", 18.0), Term("t", "s", 3.0)),
        ) { (before, after, seconds) -> Electricity.timeConstant(before, after, seconds) },
        Formula(
            "parallel", "parallel", Term("R", "Ω", 0.0), listOf(Term("R₁", "Ω", 30.0), Term("R₂", "Ω", 60.0)),
        ) { (first, second) -> Electricity.parallel(first, second) },
        Formula(
            "filter", "logic", Term("t", "s", 0.0), listOf(Term("τ", "s", 5.0), Term("s", "%", 50.0)),
        ) { (constant, level) -> Electricity.chargeTime(level / 100, constant) },
        Formula(
            "density", "radio", Term("S", "mW/m²", 0.0),
            listOf(Term("P", "mW", 100.0), Term("r", "m", 2.0), Term("D", "", 1.0)),
        ) { (power, distance, divisor) -> Radio.fluxDensity(power, distance, divisor) },
        Formula(
            "range", "radio", Term("r", "m", 0.0),
            listOf(Term("P", "mW", 100.0), Term("S", "mW/m²", 1.0), Term("D", "", 1.0)),
        ) { (power, density, divisor) -> Radio.distanceFor(power, density, divisor) },
        Formula(
            "link", "channel", Term("t", "s", 0.0),
            listOf(Term("D", "Mbit", 20.0), Term("B", "MHz", 2.0), Term("S", "mW/m²", 3.0), Term("N", "mW/m²", 1.0)),
        ) { (data, bandwidth, signal, noise) -> data / Radio.capacity(bandwidth, signal, noise) },
        Formula("period", "orbit", Term("T", "min", 0.0), listOf(Term("h", "km", 800.0))) { (altitude) -> Periods.period(altitude) },
        Formula("pass", "orbit", Term("tv", "min", 0.0), listOf(Term("h", "km", 800.0))) { (altitude) -> Periods.halfPass(altitude) },
    )
}
