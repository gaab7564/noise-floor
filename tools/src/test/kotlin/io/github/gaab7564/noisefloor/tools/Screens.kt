package io.github.gaab7564.noisefloor.tools

import io.github.gaab7564.noisefloor.ui.Hole
import io.github.gaab7564.noisefloor.ui.Viewport

/** The screens that the tests look at. The holes are where real phones have them, turned to each side. */
object Screens {
    val HOLE_LEFT = Viewport.of(3040, 1440, listOf(Hole(0, 0, 149, 203)))
    val HOLE_RIGHT = Viewport.of(3040, 1440, listOf(Hole(2891, 1237, 3040, 1440)))
    val HOLE_IN_THE_MIDDLE = Viewport.of(2340, 1080, listOf(Hole(0, 480, 120, 600)))
    val NOTCH_RIGHT = Viewport.of(2340, 1080, listOf(Hole(2240, 270, 2340, 810)))
    val SMALLEST = Viewport.of(1280, 720)
    val TABLET = Viewport.of(2560, 1600)

    val ALL = listOf(HOLE_LEFT, HOLE_RIGHT, HOLE_IN_THE_MIDDLE, NOTCH_RIGHT, SMALLEST, TABLET)
}
