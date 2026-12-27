package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.core.missions.Missions
import io.github.gaab7564.noisefloor.core.solver.Audit
import java.io.File

/** Checks a mission. Only the totals are printed, because the details give the solution away. */
fun audit(number: Int, report: File) {
    val findings = Audit(List(Missions.VARIANTS) { Missions.load(number, it) }).run()
    report.writeText(findings.joinToString("\n", postfix = "\n") { "${if (it.passed) "ok  " else "FAIL"} ${it.check}: ${it.detail}" })
    val failed = findings.count { !it.passed }
    println("mission $number: ${findings.size - failed} passed, $failed failed")
}
