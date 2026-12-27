package io.github.gaab7564.noisefloor.tools

import com.sun.management.ThreadMXBean
import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.ui.App
import io.github.gaab7564.noisefloor.ui.Viewport
import io.github.gaab7564.noisefloor.ui.screens.ReportScreen
import io.github.gaab7564.noisefloor.ui.screens.RunScreen
import io.github.gaab7564.noisefloor.ui.screens.SettingsScreen
import io.github.gaab7564.noisefloor.ui.screens.TitleScreen
import java.lang.management.ManagementFactory
import kotlin.test.Test
import kotlin.test.assertEquals

class SessionTest {
    private val viewport = Viewport.of(3040, 1440)

    /** Screens of the same kind behave in the same way, so one in each chapter is enough. */
    private val seen = HashSet<String>()

    private fun isNew(name: String, app: App) = seen.add("${app.profile.stage} $name")

    @Test
    fun `the game resumes from every screen after being closed`() {
        val problems = LinkedHashSet<String>()
        val platform = FakePlatform()
        Tour(platform, Language.ENGLISH, viewport) { name, app ->
            // The system may close the app without warning, so only what is already saved counts.
            if (app.top !is TitleScreen && app.profile.started && isNew(name, app)) {
                val again = App(FakePlatform(platform.saved)).also { it.resize(viewport) }
                Robot(again).press("title.continue")
                again.play(0.1f)
                val expected = if (app.base is RunScreen) ReportScreen::class else app.base::class
                if (again.top::class != expected && app.base !is SettingsScreen) problems += "$name: ${again.top::class.simpleName}"
                if (again.profile.encode() != app.profile.encode()) problems += "$name: something was not saved"
            }
        }.run()
        assertEquals("", problems.joinToString("\n"))
    }

    @Test
    fun `drawing does not create garbage`() {
        val threads = ManagementFactory.getThreadMXBean() as ThreadMXBean
        val thread = Thread.currentThread().id
        val problems = LinkedHashSet<String>()
        Tour(FakePlatform(), Language.ITALIAN, viewport) { name, app ->
            if (!isNew(name, app)) return@Tour
            // The first frames of a screen prepare its scenery.
            repeat(30) { app.frame(FRAME) }
            val before = threads.getThreadAllocatedBytes(thread)
            repeat(60) { app.frame(FRAME) }
            val perFrame = (threads.getThreadAllocatedBytes(thread) - before) / 60
            if (perFrame > ALLOWED) problems += "$name: $perFrame bytes for each frame"
        }.run()
        assertEquals("", problems.joinToString("\n"))
    }

    private companion object {
        const val FRAME = 1f / 60f

        /** The profiler itself needs a few bytes; one small object for each frame would already be more. */
        const val ALLOWED = 8
    }
}
