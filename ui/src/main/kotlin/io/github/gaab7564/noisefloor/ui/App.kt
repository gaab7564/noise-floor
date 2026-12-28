package io.github.gaab7564.noisefloor.ui

import io.github.gaab7564.noisefloor.core.missions.Missions
import io.github.gaab7564.noisefloor.core.save.Profile
import io.github.gaab7564.noisefloor.core.sim.CompiledPlan
import io.github.gaab7564.noisefloor.core.sim.Mission
import io.github.gaab7564.noisefloor.core.sim.PlanIssue
import io.github.gaab7564.noisefloor.core.sim.RunLog
import io.github.gaab7564.noisefloor.core.story.Ending
import io.github.gaab7564.noisefloor.core.story.Finale
import io.github.gaab7564.noisefloor.core.story.Folder
import io.github.gaab7564.noisefloor.core.story.Job
import io.github.gaab7564.noisefloor.core.story.Scene
import io.github.gaab7564.noisefloor.core.story.Script
import io.github.gaab7564.noisefloor.core.text.Language
import io.github.gaab7564.noisefloor.core.text.Texts
import io.github.gaab7564.noisefloor.ui.audio.Effect
import io.github.gaab7564.noisefloor.ui.audio.Mixer
import io.github.gaab7564.noisefloor.ui.audio.Track
import io.github.gaab7564.noisefloor.ui.gfx.Palette
import io.github.gaab7564.noisefloor.ui.gfx.Raster
import io.github.gaab7564.noisefloor.ui.screens.BriefingScreen
import io.github.gaab7564.noisefloor.ui.screens.FinaleScreen
import io.github.gaab7564.noisefloor.ui.screens.IssueDraft
import io.github.gaab7564.noisefloor.ui.screens.PlanScreen
import io.github.gaab7564.noisefloor.ui.screens.ReportScreen
import io.github.gaab7564.noisefloor.ui.screens.StoryScreen
import io.github.gaab7564.noisefloor.ui.screens.TitleScreen

/**
 * The game as the platform sees it: it takes touches and time and gives back a picture and sound.
 *
 * Everything here runs on one thread, except [mixer], which is read by the audio thread.
 */
class App(val platform: Platform) {
    val profile: Profile = Profile.decode(platform.storage.read())
    val mixer = Mixer()

    var texts = Texts(profile.settings.language)
        private set
    var view = Viewport.of(608, 288)
        private set
    var raster = Raster(view.width, view.height)
        private set

    /** Seconds since the app was opened; drives the animations. */
    var clock = 0f
        private set

    /** The report being written. It stays until the app is closed, so that nobody has to write it twice. */
    val issue = IssueDraft()

    private val stack = ArrayList<Screen>()

    /** Goes from 1 to 0 after a change of screen, while the new picture appears. */
    private var curtain = 0f

    val top: Screen get() = stack.last()

    /** The screen under all the panels. */
    val base: Screen get() = stack.first()

    init {
        applySettings()
        show(TitleScreen(this))
    }

    fun resize(viewport: Viewport) {
        view = viewport
        if (raster.width != viewport.width || raster.height != viewport.height) {
            raster = Raster(viewport.width, viewport.height)
        }
        stack.forEach { it.rebuild() }
    }

    /** Advances by [seconds] and returns the new picture. */
    fun frame(seconds: Float): Raster {
        val step = seconds.coerceIn(0f, LONGEST_FRAME)
        clock += step
        curtain = (curtain - step / CURTAIN_SECONDS).coerceAtLeast(0f)
        top.advance(step)

        raster.fullWindow()
        var base = stack.size - 1
        while (base > 0 && stack[base].isPanel) base--
        for (index in base until stack.size) {
            raster.fullWindow()
            stack[index].draw(raster)
        }
        raster.fullWindow()
        if (curtain > 0f) raster.ditherRect(0, 0, raster.width, raster.height, Palette.INK, (curtain * 17).toInt())
        return raster
    }

    fun touch(kind: Touch, x: Int, y: Int) = top.onTouch(kind, x, y)

    /** The Back gesture. */
    fun back() {
        if (top.back()) return
        if (stack.size > 1) close() else platform.leave()
    }

    fun pause() {
        save()
        mixer.pause()
    }

    fun resume() = mixer.resume()

    /** Replaces everything on screen. */
    fun show(screen: Screen) {
        stack.clear()
        curtain = 1f
        open(screen)
    }

    /** Puts a screen on top of the current one. */
    fun open(screen: Screen) {
        stack += screen
        screen.rebuild()
    }

    fun close() {
        stack.removeAt(stack.size - 1)
        top.rebuild()
    }

    fun play(effect: Effect) = mixer.play(effect)

    fun music(track: Track) = mixer.music(track)

    fun save() = platform.storage.write(profile.encode())

    fun changeLanguage(language: Language) {
        profile.settings.language = language
        texts = Texts(language)
        stack.forEach { it.rebuild() }
        save()
    }

    fun applySettings() {
        mixer.musicVolume = profile.settings.music / 10f
        mixer.effectVolume = profile.settings.effects / 10f
    }

    fun title() = show(TitleScreen(this))

    fun newGame() {
        profile.restart()
        begin(0)
    }

    private fun begin(stage: Int) {
        Script.begin(profile, stage)
        save()
        enterStage()
    }

    /** Goes back to a mission, or forward to one that was already reached. */
    fun replay(mission: Int, withStory: Boolean) {
        profile.started = true
        profile.startMission(mission)
        begin(Script.startOf(mission, withStory))
    }

    fun eraseProgress() {
        profile.erase()
        save()
        title()
    }

    /** Opens the stage where the saved game is. */
    fun enterStage() {
        when (val stage = Script.stages[Script.indexOf(profile.stage)]) {
            is Scene -> show(StoryScreen(this, stage))
            is Job -> enterJob(stage.mission)
            is Finale -> show(FinaleScreen(this))
        }
    }

    /** During a job the saved line is the part reached: briefing, plan or report. */
    private fun enterJob(number: Int) {
        if (profile.mission != number) profile.startMission(number)
        val mission = Missions.load(number, profile.variant)
        when (profile.line) {
            PLANNING -> show(PlanScreen(this, mission))
            COMMITTED -> show(report(mission) ?: PlanScreen(this, mission))
            else -> show(BriefingScreen(this, mission))
        }
    }

    /** Null if the saved plan is not one that could have been committed. */
    private fun report(mission: Mission): Screen? = CompiledPlan.of(mission, profile.draft.steps)
        ?.takeIf { it.issue == PlanIssue.NONE }
        ?.let { ReportScreen(this, RunLog.record(mission, it.strides)) }

    fun startPlanning() {
        profile.line = PLANNING
        save()
        enterStage()
    }

    /** From here on the result is known, so closing the app does not give a second chance. */
    fun committed() {
        profile.line = COMMITTED
        Folder.onCommit(profile)
        save()
    }

    /** After an alarm: the same building with the next set of numbers. The old plan stays as a draft. */
    fun retry() {
        profile.burnPlan(Missions.VARIANTS)
        startPlanning()
    }

    fun nextStage() = begin((Script.indexOf(profile.stage) + 1).coerceAtMost(Script.stages.size - 1))

    /** The end of the story: only the title screen remembers it. */
    fun finish() {
        profile.finish(Ending.memory(profile), platform.now())
        save()
        title()
    }

    private companion object {
        const val PLANNING = 1
        const val COMMITTED = 2

        const val CURTAIN_SECONDS = 0.35f

        /** After an interruption the game continues from where it was instead of jumping ahead. */
        const val LONGEST_FRAME = 0.1f
    }
}
