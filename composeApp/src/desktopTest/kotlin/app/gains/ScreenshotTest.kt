package app.gains

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.click
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.hasClickAction
import app.gains.ui.components.NUMBER_PAD_TAG
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.printToString
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import app.gains.analysis.Dates
import app.gains.analysis.Dates.minusDays
import app.gains.analysis.Dates.plusDays
import app.gains.analysis.Streak
import app.gains.analysis.StreakStatus
import app.gains.auth.AccountRepository
import app.gains.catalogue.ExerciseCatalogue
import app.gains.data.BodyweightRepository
import app.gains.data.DatabaseDriverFactory
import app.gains.data.DesktopDriverFactory
import app.gains.data.ProgramRepository
import app.gains.data.SettingsRepository
import app.gains.data.ThemeMode
import app.gains.data.AppLanguage
import app.gains.di.initKoin
import app.gains.domain.BodyweightEntry
import app.gains.domain.ExerciseEntry
import app.gains.domain.Session
import app.gains.domain.SetEntry
import app.gains.domain.SetType
import app.gains.data.SessionRepository
import app.gains.domain.Experience
import app.gains.domain.Goal
import app.gains.domain.GoalProfile
import app.gains.importer.CsvFile
import app.gains.importer.ImportService
import app.gains.platform.CsvFilePicker
import app.gains.platform.IncomingFiles
import app.gains.platform.PhotoPicker
import app.gains.platform.PickedFile
import app.gains.platform.applyAppLanguage
import app.gains.ui.charts.BodyMapModel
import app.gains.ui.components.GainsLogo
import app.gains.ui.components.HoldPickerSheet
import app.gains.ui.components.StreakCard
import app.gains.ui.screens.ComebackCard
import app.gains.ui.screens.ExercisePickerSheet
import app.gains.ui.screens.LoggedAsSheet
import app.gains.program.Comeback
import app.gains.ui.theme.GainsTheme
import app.gains.ui.inject
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import java.awt.Color as AwtColor
import java.awt.GradientPaint
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.sin
import kotlin.test.Test

/**
 * The walk's window: an iPhone 17 Pro Max (440 × 956 pt, 3×) less its 62 pt status bar and 34 pt
 * home indicator, which the app pads for on iOS and tools/store_screenshots.py draws back around the
 * render. That leaves 440 × 860 dp, the height Home's fold is kept to (docs/design.md).
 */
private const val PHONE_DENSITY = 3f
private const val PHONE_WIDTH_PX = 440 * 3
private const val PHONE_HEIGHT_PX = (956 - 62 - 34) * 3

/**
 * Drives the whole app headlessly (sign-in, import, every tab) and saves a PNG of each screen.
 * The images end up in `build/screenshots` by default; the Screenshots workflow passes
 * `-Pgains.screenshotDir=docs/screenshots` to refresh the ones shown in the README.
 * Besides producing pictures this is the closest thing to an end-to-end smoke test of the UI.
 */
@OptIn(ExperimentalTestApi::class)
class ScreenshotTest {
    private val outDir = File(System.getProperty("gains.screenshotDir") ?: "build/screenshots").apply { mkdirs() }
    private val sampleCsv = File(System.getProperty("gains.sampleCsv") ?: "../samples/liftoff-export.csv")
    /**
     * Where the clips of the app's motion go, frame by frame, when `-Pgains.animationDir` asks for
     * them (the Screenshots workflow turns them into GIFs and videos). Unset, nothing is recorded and
     * the run is the plain screenshot run.
     */
    private val animationDir = System.getProperty("gains.animationDir")?.let { File(it).apply { mkdirs() } }

    @Test
    fun captureEveryScreen() = runDesktopComposeUiTest(width = PHONE_WIDTH_PX, height = PHONE_HEIGHT_PX) {
        val dbFile = File.createTempFile("gains-screenshots", ".db").apply { delete(); deleteOnExit() }
        stopKoin()
        // Walking every screen is also a run of every model's actions: none of them may fail unseen.
        val reporter = RecordingReporter()
        initKoin(module {
            single<DatabaseDriverFactory> { DesktopDriverFactory(dbFile) }
            single<ErrorReporter> { reporter }
        })
        val csv = endingYesterday(sampleCsv.readText())

        // Drive the clock by hand from the very first composition. With autoAdvance the framework
        // cancels infinite animations and waits for the scene to stop invalidating before every node
        // lookup, which never happens while anything animates.
        mainClock.autoAdvance = false

        // An iPhone 17 Pro Max's screen between its status bar and home indicator, at its own 3× density,
        // so tools/store_screenshots.py can put these renders in Apple's bezel as they are.
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(PHONE_DENSITY)) {
                App(
                    filePicker = CsvFilePicker { onResult -> onResult(emptyList()) },
                    // No photo library on a headless runner: the summary's picker gets a drawn stand-in.
                    photoPicker = PhotoPicker { onResult -> onResult(standInPhoto()) },
                )
            }
        }

        val watchdog = Thread {
            try { Thread.sleep(4 * 60_000L) } catch (_: InterruptedException) { return@Thread }
            println("screenshot test still running after 4 minutes; thread dump follows")
            for ((thread, stack) in Thread.getAllStackTraces()) {
                println("--- ${thread.name} (${thread.state})")
                stack.take(25).forEach { println("    at $it") }
            }
        }.apply { isDaemon = true; start() }

        /**
         * Frames are only delivered when the scene renders, so advance one frame at a time to let animations finish.
         * Long enough for the longest one-off motion (Motion.REVEAL: charts, meters, the summary's count-up) to land.
         */
        fun settle(millis: Long = 800) = repeat((millis / 16).toInt()) { mainClock.advanceTimeByFrame() }
        // Recording: every second frame of a clip is saved, so a clip plays back at 31.25 frames a second.
        var recording: File? = null
        var frameNo = 0
        fun capture() {
            val dir = recording ?: return
            ImageIO.write(onAllNodes(isRoot()).onFirst().captureToImage().toAwtImage(), "png", File(dir, "%04d.png".format(++frameNo)))
        }
        /** Lets [millis] of the app run: recorded frame by frame inside a [clip], simply settled outside one. */
        fun hold(millis: Long) {
            if (recording == null) return settle(millis)
            repeat((millis / 16).toInt()) { i ->
                mainClock.advanceTimeByFrame()
                if (i % 2 == 1) capture()
            }
        }
        /** Records what [block] does on screen as the clip [name], when clips are asked for; otherwise just does it. */
        fun clip(name: String, block: () -> Unit) {
            recording = animationDir?.let { File(it, "frames/$name").apply { deleteRecursively(); mkdirs() } }
            frameNo = 0
            try {
                capture()
                block()
            } finally {
                recording = null
                println("clip: $name ($frameNo frames)")
            }
        }
        val recordingClips = animationDir != null
        fun tap(matcher: SemanticsMatcher) = onAllNodes(matcher).onFirst().performClick()
        /** Section headers are shown in upper case, so text is matched ignoring case. */
        fun text(value: String) = hasText(value, substring = true, ignoreCase = true)
        fun exists(matcher: SemanticsMatcher) = onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
        /** Polls in real time (the framework's waitUntil measures virtual time and never gives up). */
        fun await(matcher: SemanticsMatcher, timeoutMillis: Long = 30_000): Boolean {
            val start = System.nanoTime()
            var frames = 0
            while (!exists(matcher)) {
                mainClock.advanceTimeByFrame()
                frames++
                if (System.nanoTime() - start > timeoutMillis * 1_000_000L) {
                    println("timed out after $frames frames waiting for ${matcher.description}; on screen:")
                    println(onRoot().printToString())
                    return false
                }
            }
            println("found ${matcher.description} after $frames frames")
            return true
        }
        fun require(matcher: SemanticsMatcher, timeoutMillis: Long = 30_000) =
            check(await(matcher, timeoutMillis)) { "Gave up waiting for ${matcher.description}" }
        fun shot(name: String) {
            settle()
            // A bottom sheet or dialog is a root of its own; the scene is rendered whole and cropped to the first
            // root's bounds, which are the full window, so onRoot() (exactly one root) is not used here.
            ImageIO.write(onAllNodes(isRoot()).onFirst().captureToImage().toAwtImage(), "png", File(outDir, "$name.png"))
            println("screenshot: $name")
        }
        fun tab(label: String) {
            onNode(hasContentDescription(label) and hasClickAction()).performClick()
            settle()
        }
        /**
         * Scrolls the first node matching [matcher] into its list's viewport. performScrollTo() is no use
         * here: it repeats the list's scroll action until the node is in view, but a LazyColumn scrolls
         * with an animation and the clock is manual, so that loop never ends. Scroll once, then run frames.
         */
        fun scrollIntoView(matcher: SemanticsMatcher) {
            val target = onAllNodes(matcher).onFirst().fetchSemanticsNode("Nothing to scroll to: ${matcher.description}")
            var scrollable: SemanticsNode? = target.parent
            while (scrollable != null && SemanticsActions.ScrollBy !in scrollable.config) scrollable = scrollable.parent
            val list = checkNotNull(scrollable) { "${matcher.description} is not inside a scrollable list" }
            val viewport = list.boundsInRoot
            val top = target.positionInRoot.y
            val bottom = top + target.size.height
            // Room for a row to appear above the target (ticking a set inserts the rest countdown).
            val margin = 240f
            val dy = when {
                bottom > viewport.bottom -> bottom - viewport.bottom + margin
                top < viewport.top -> top - viewport.top - margin
                else -> return
            }
            runOnUiThread { list.config[SemanticsActions.ScrollBy].action?.invoke(0f, dy) }
            settle(1_500)
        }
        /**
         * Pages the list containing [inList] down half a viewport at a time until a node matches [target].
         * A LazyColumn only composes the rows in view, so a row below the fold cannot be found, let
         * alone scrolled to with [scrollIntoView]; the list is paged until the row appears. Half a
         * viewport per step so that no row can pass through the viewport between two looks.
         */
        /** Scrolls the list containing [inList] back to its top. */
        fun scrollToTop(inList: SemanticsMatcher) {
            var scrollable: SemanticsNode? = onAllNodes(inList).onFirst().fetchSemanticsNode("Nothing to scroll from: ${inList.description}")
            while (scrollable != null && SemanticsActions.ScrollBy !in scrollable.config) scrollable = scrollable.parent
            val list = checkNotNull(scrollable) { "${inList.description} is not inside a scrollable list" }
            repeat(4) { runOnUiThread { list.config[SemanticsActions.ScrollBy].action?.invoke(0f, -100_000f) }; settle(300) }
            settle(1_000)
        }
        fun scrollUntil(inList: SemanticsMatcher, target: SemanticsMatcher, pages: Int = 12) {
            val inside = onAllNodes(inList).onFirst().fetchSemanticsNode("Nothing to page from: ${inList.description}")
            var scrollable: SemanticsNode? = inside
            while (scrollable != null && SemanticsActions.ScrollBy !in scrollable.config) scrollable = scrollable.parent
            val list = checkNotNull(scrollable) { "${inList.description} is not inside a scrollable list" }
            val page = list.size.height / 2f
            repeat(pages) {
                if (exists(target)) return
                runOnUiThread { list.config[SemanticsActions.ScrollBy].action?.invoke(0f, page) }
                settle(1_500)
            }
            check(exists(target)) { "Paged $pages half-screens without finding ${target.description}" }
        }

        // 1. Welcome / sign-in gate.
        require(text("Continue as guest"))
        settle(1_500)
        shot("01-welcome")
        onNode(text("Continue as guest") and hasClickAction()).performClick()
        if (!await(text("Skip for now"), 15_000)) {
            println("guest sign-in through the UI did not switch screens; signing in through the repository")
            runBlocking { inject<AccountRepository>().continueAsGuest() }
            require(text("Skip for now"))
        }

        // 1b. Goal onboarding: answer the first question for the picture, then skip the rest.
        settle(1_000)
        clip("onboarding") {
            hold(300)
            onNode(text("Get stronger") and hasClickAction()).performClick()
            hold(700)
            if (recordingClips) {
                // The questions page like screens, and the step dot stretches with them.
                tap(hasText("Next") and hasClickAction())
                hold(800)
                tap(hasText("Back") and hasClickAction())
                hold(900)
            }
        }
        settle()
        shot("01b-onboarding")
        onNode(text("Skip for now") and hasClickAction()).performClick()
        if (!await(text("No workouts yet"), 15_000)) {
            println("skipping onboarding through the UI did not switch screens; marking it done through the repository")
            runBlocking { inject<ProgramRepository>().markOnboardingDone() }
            require(text("No workouts yet"))
        }

        // 2. Import preview: hand the app a file the way the share sheet would.
        IncomingFiles.offer(PickedFile("liftoff-export.csv", csv))
        val importButton = text("Import ") and hasClickAction()
        require(text("Summary"), 60_000)
        require(importButton, 60_000)
        settle(800)
        shot("02-import")
        val committedThroughUi = runCatching {
            onNode(hasScrollAction()).performScrollToNode(importButton)
            onNode(importButton).performClick()
            require(text("Imported"), 60_000)
            onNode(text("Done") and hasClickAction()).performClick()
        }.isSuccess
        if (!committedThroughUi) {
            // Fall back to the service so the remaining screens still get their data.
            val service = inject<ImportService>()
            runBlocking { service.commit(service.preview(listOf(CsvFile("liftoff-export.csv", csv))), emptySet()) }
            tab("Home")
        }

        // 3. Home insights.
        require(text("What's moving"), 60_000)
        settle(1_500)
        shot("03-home")
        // The insight cards below the fold, with the links to the sessions they name.
        val sessionLink = hasText("Session ", substring = true) and hasClickAction()
        scrollUntil(text("What's moving"), sessionLink)
        scrollIntoView(sessionLink)
        shot("03b-home-insights")
        scrollToTop(text("What's moving"))

        // 4. History.
        tab("History")
        require(text("Calendar"))
        settle(1_500)
        shot("04-history")
        // View all: every month as a calendar, this one first.
        onNode(text("View all") and hasClickAction()).performClick()
        require(text("sessions on record"))
        settle(1_500)
        shot("04b-calendar")
        onNode(hasContentDescription("Back") and hasClickAction()).performClick()
        require(text("Calendar"))

        // 5. Lifts list and a lift's detail.
        tab("Lifts")
        require(text("Bench Press"))
        settle(1_500)
        shot("05-lifts")
        onAllNodes(text("Bench Press")).onFirst().performClick()
        // The records and rep maxes now sit above the chart, so the top of the page is what is waited for.
        require(text("All-time best"))
        settle(1_500)
        shot("06-lift-detail")

        // 6. Weekly volume per muscle group.
        tab("Volume")
        require(text("This week"))
        settle(1_500)
        shot("07-volume")
        // 6b. Tap the left pec on the muscle map: the chest is outlined and the list narrows to it.
        val map = onNode(hasContentDescription("Muscle map"))
        val mapScale = map.fetchSemanticsNode().size.width / BodyMapModel.TOTAL_WIDTH
        map.performTouchInput { click(Offset(310f * mapScale, 375f * mapScale)) }
        require(text("Show all"))
        require(text("Chest"))
        settle(1_500)
        shot("07b-volume-muscle")
        // The pill sits under the map, below the fold on a phone-sized window: clicked through its semantics.
        onNode(text("Show all") and hasClickAction()).performSemanticsAction(SemanticsActions.OnClick)
        settle()
        check(!exists(text("Show all"))) { "Show all did not clear the muscle-map selection" }
        if (recordingClips) clip("volume-weeks") {
            // The chip's pill slides to the week picked and the body's shading washes over to it.
            hold(200)
            tap(text("w avg") and hasClickAction())
            hold(1_000)
            tap(hasText("Last week") and hasClickAction())
            hold(1_000)
            tap(hasText("This week") and hasClickAction())
            hold(1_000)
        }

        // 7. Bodyweight, with a few months of entries.
        val bodyweight = inject<BodyweightRepository>()
        val today = Dates.today()
        runBlocking {
            // From yesterday back: today is left open, so the summary after a workout has one to record.
            for (daysAgo in 1 until 90 step 2) {
                val kg = 82.0 - (90 - daysAgo) * 0.03 + sin(daysAgo / 3.0) * 0.4
                bodyweight.upsert(BodyweightEntry(today.minus(daysAgo, DateTimeUnit.DAY), (kg * 10).toInt() / 10.0))
            }
        }
        tab("Body")
        require(text("Trend"))
        settle(1_500)
        shot("08-body")
        // The chart narrowed to the last month, then back to everything.
        tap(hasText("1M") and hasClickAction())
        settle(1_500)
        shot("08b-body-month")
        tap(hasText("All") and hasClickAction())
        settle(500)
        if (recordingClips) clip("navigation") {
            // Tabs slide the way the bar goes and the pill follows; a pushed screen and Back swap the
            // top bar's wordmark and arrow while the pill fades out and back.
            fun tapTab(label: String) = onNode(hasContentDescription(label) and hasClickAction()).performClick()
            hold(300)
            tapTab("Home"); hold(800)
            tapTab("Volume"); hold(800)
            tapTab("History"); hold(800)
            tapTab("Body"); hold(800)
            onNode(hasContentDescription("Settings") and hasClickAction()).performClick(); hold(800)
            onNode(hasContentDescription("Back") and hasClickAction()).performClick(); hold(1_000)
        }

        // 8. Settings, then the light theme.
        onNode(hasContentDescription("Settings") and hasClickAction()).performClick()
        require(text("Appearance"))
        settle(1_000)
        shot("09-settings")

        // 8b. Programs: set a goal, pick GZCLP, activate it and open its first day pre-filled.
        val programs = inject<ProgramRepository>()
        runBlocking { programs.setProfile(GoalProfile(Goal.GET_STRONGER, Experience.BEGINNER, 3)) }
        onAllNodes(text("Change") and hasClickAction()).onFirst().performClick()
        require(text("Built-in"))
        settle(1_000)
        shot("12-programs")
        // The programs that are not a fit wait, folded, under "More programs".
        onNode(text("More programs") and hasClickAction()).performSemanticsAction(SemanticsActions.OnClick)
        settle(1_000)
        shot("12b-programs-more")
        onNode(hasText("GZCLP") and hasClickAction()).performClick()
        require(text("Activate") and hasClickAction())
        onNode(text("Activate") and hasClickAction()).performClick()
        require(text("Deactivate"))
        settle(1_000)
        shot("13-program-detail")
        onNode(hasText("A1") and hasClickAction()).performClick()
        require(text("5 sets of 3+"))
        // The day says where it falls in the rotation, in Home's words.
        require(text("Week 1 of 4 · Cycle 1"))
        // A day opens ready, with the plan to look over; nothing runs until Start is pressed.
        val startButton = hasContentDescription("Start workout") and hasClickAction()
        require(startButton)
        settle(1_000)
        shot("14-program-day-ready")
        clip("start-workout") {
            // Start hands the Ready card over to the clock and the plan fades to life.
            hold(300)
            onNode(startButton).performClick()
            hold(1_300)
        }
        // Start runs it as a timed workout: the clock is pinned under the list and ticking a set starts the rest countdown.
        require(text("Total"))
        // The clock and day notes push the first work set below the fold, so bring it into view before tapping.
        val firstSet = hasContentDescription("Set 1 not done") and hasClickAction()
        scrollIntoView(firstSet)
        clip("tick-set") {
            // The check pops, the row takes its tint and the rest starts running down.
            hold(300)
            onAllNodes(firstSet).onFirst().performClick()
            hold(1_800)
        }
        require(hasContentDescription("Set 1 done"))
        // The clock's card keeps its height when the rest starts, so the ticked row is where it was; make sure of it anyway.
        scrollIntoView(hasContentDescription("Set 1 done"))
        settle(1_000)
        shot("14-program-day")
        // Reps go in on the app's own pad, under the clock so the rest stays in sight; the tabs fold away for it.
        val nextReps = hasContentDescription("Reps for set 2,", substring = true) and hasClickAction()
        scrollIntoView(nextReps)
        val planned = onAllNodes(nextReps).onFirst().fetchSemanticsNode().config[SemanticsProperties.ContentDescription].first().substringAfterLast(", ")
        fun padKey(label: String) = onAllNodes((hasText(label) or hasContentDescription(label)) and hasClickAction() and hasAnyAncestor(hasTestTag(NUMBER_PAD_TAG))).onFirst()
        clip("number-pad") {
            // The pad rises under the clock as the tabs fold; the planned reps read as selected, so the first key
            // replaces them, ±1 steps them, Next walks on down the table and the chevron puts it all away.
            hold(400)
            onAllNodes(nextReps).onFirst().performClick()
            hold(900)
            if (!recordingClips) shot("14a-number-pad")
            padKey("8").performClick(); hold(500)
            padKey("One more").performClick(); hold(500)
            padKey("Erase").performClick(); hold(400)
            // Back to what was planned, so the rest of the walk sees the workout as it was.
            for (digit in planned) { padKey(digit.toString()).performClick(); hold(400) }
            padKey("Next").performClick(); hold(800)
            padKey("Hide keyboard").performClick(); hold(900)
        }
        if (recordingClips) {
            // The still is taken outside the clip, so a recorded run has it too.
            onAllNodes(nextReps).onFirst().performClick()
            require(hasContentDescription("Hide keyboard"))
            shot("14a-number-pad")
            onNode(hasContentDescription("Hide keyboard") and hasClickAction()).performClick()
        }
        settle(1_000)
        // The weight of a set is picked on a wheel rather than typed.
        onAllNodes(hasContentDescription("Weight for set 1,", substring = true) and hasClickAction()).onFirst().performClick()
        require(text("No weight"))
        settle(1_000)
        shot("14b-weight-picker")
        onNode(hasText("Done") and hasClickAction()).performClick()
        settle(1_500)
        // A lift's notes open from the clock at the end of its note line: a default note, shown on the card
        // whenever a workout has no note of its own, over every note written before, newest first.
        val notesButton = hasContentDescription("Notes on this exercise") and hasClickAction()
        scrollIntoView(notesButton)
        onAllNodes(notesButton).onFirst().performClick()
        require(text("Past notes"))
        onNode(hasContentDescription("Default note") and hasSetTextAction()).performTextInput("Seat on 4, grip a finger wider")
        settle(1_000)
        shot("14c-exercise-notes")
        onNode(hasText("Done") and hasClickAction()).performClick()
        settle(1_500)
        require(text("Seat on 4, grip a finger wider"))
        // How a lift is logged changes from its card's menu, a built-in's too: timed holds in place of reps.
        val options = hasContentDescription("Options for", substring = true) and hasClickAction()
        scrollIntoView(options)
        onAllNodes(options).onFirst().performClick()
        settle()
        onNode(hasText("How it's logged") and hasClickAction()).performClick()
        require(text("For this workout and every one after it"))
        settle(1_000)
        shot("14d-how-its-logged")
        onNode(hasText("Isometric") and hasClickAction()).performClick()
        settle(1_000)
        onNode(hasText("Done") and hasClickAction()).performClick()
        settle(1_500)
        require(hasText("Time"))
        shot("14e-logged-as-hold")
        // And back, so the rest of the walk sees the lift as the catalogue has it.
        scrollIntoView(options)
        onAllNodes(options).onFirst().performClick()
        settle()
        onNode(hasText("How it's logged") and hasClickAction()).performClick()
        require(text("For this workout and every one after it"))
        settle(1_000)
        onNode(hasText("Weighted") and hasClickAction()).performClick()
        settle(1_000)
        onNode(hasText("Done") and hasClickAction()).performClick()
        settle(1_500)
        require(hasText("End") and hasClickAction())
        // Leaving with Back keeps the workout running; every other screen shows it above the tabs.
        onNode(hasContentDescription("Back") and hasClickAction()).performClick()
        settle()
        tab("Home")
        require(text("Up next"), 60_000)
        require(text("Resume"))
        settle(1_000)
        shot("15-home-program")
        // 9. Logging a past workout: the date, time and duration are chosen, not typed.
        onNode(hasContentDescription("Add") and hasClickAction()).performClick()
        require(text("Log past workout"))
        onNode(text("Log past workout") and hasClickAction()).performClick()
        require(text("Not timed"))
        settle(1_000)
        shot("16-log-workout")
        onNode(hasContentDescription("Date:", substring = true) and hasClickAction()).performClick()
        require(hasText("Done") and hasClickAction())
        settle(1_000)
        shot("16b-date-picker")
        onNode(hasText("Done") and hasClickAction()).performClick()
        settle(1_500)
        // A hold is chosen on minutes and seconds wheels, not typed on a keypad.
        onNode(text("Add exercise") and hasClickAction()).performClick()
        val search = hasSetTextAction() and text("Search")
        require(search)
        onNode(search).performTextInput("Plank")
        settle(1_000)
        // The search box holds "Plank" too; the row is the clickable one that is not a text field.
        onAllNodes(hasText("Plank") and hasClickAction() and !hasSetTextAction()).onFirst().performClick()
        // Ticking a row reaches the Add button a frame later.
        settle(500)
        onNode(text("Add 1") and hasClickAction()).performClick()
        require(hasContentDescription("Hold for set 1,", substring = true) and hasClickAction())
        onNode(hasContentDescription("Hold for set 1,", substring = true) and hasClickAction()).performSemanticsAction(SemanticsActions.OnClick)
        require(hasText("+15 s") and hasClickAction())
        // The sheet is still rising; wait for it before the chips are tapped.
        settle(1_000)
        repeat(3) { onNode(hasText("+15 s") and hasClickAction()).performClick(); settle(300) }
        require(hasText("45 s"))
        settle(1_000)
        shot("16c-hold-picker")
        onAllNodes(hasText("Done") and hasClickAction()).onLast().performClick()
        settle(1_500)
        require(hasContentDescription("Hold for set 1, 45 s"))
        scrollIntoView(hasContentDescription("Hold for set 1, 45 s"))
        shot("16d-log-workout-hold")
        onNode(hasText("Cancel") and hasClickAction()).performSemanticsAction(SemanticsActions.OnClick)
        require(text("Up next"), 60_000)
        // Back into the workout through the bar, then end it: the stored session takes the timed duration.
        onNode(text("Resume") and hasClickAction()).performClick()
        require(text("Total"))
        require(hasContentDescription("Set 1 done"))
        onNode(hasText("End") and hasClickAction()).performClick()
        // Only one set was ticked, so ending asks about the rest; keep them all.
        require(text("aren't ticked off"))
        clip("workout-summary") {
            // The summary makes its entrance: sections rise in and the figures count up.
            hold(200)
            onNode(text("Save all") and hasClickAction()).performClick()
            hold(2_600)
        }

        // 9b. The ended workout hands over to its summary: how long it took, the day's body weight
        // and a caption with a photo to fill in, then what it trained. Everything here edits the
        // session already stored.
        require(text("Workout logged"), 60_000)
        settle(1_500)
        shot("17-summary")
        // The duration is the clock's, and a tap puts it on the wheels.
        onAllNodes(text("Tap to change")).onFirst().performTouchInput { click() }
        require(text("Leave at zero"))
        settle(1_000)
        shot("17b-summary-duration")
        // The sheet is a root of its own, added after the screen's, so its Done is the last one.
        onAllNodes(hasText("Done") and hasClickAction()).onLast().performClick()
        settle(1_500)
        // The last body weight is filled in, ready to be recorded against the day that was trained.
        // A row is paged to before it is scrolled into view: the list composes a little past its
        // viewport, so a row that exists may still be under the tab bar, where a tap never reaches it.
        scrollUntil(text("Workout logged"), hasText("Save") and hasClickAction())
        scrollIntoView(hasText("Save") and hasClickAction())
        onNode(hasText("Save") and hasClickAction()).performClick()
        require(hasText("Saved"))
        // A caption and a photo to remember the session by.
        scrollUntil(hasText("Saved"), hasContentDescription("Add photo"))
        scrollIntoView(hasContentDescription("Add photo"))
        onNode(hasContentDescription("Add photo") and hasClickAction()).performClick()
        require(hasContentDescription("Workout photo"))
        settle(1_000)
        scrollIntoView(hasSetTextAction())
        onNode(hasSetTextAction()).performClick()
        onNode(hasSetTextAction()).performTextInput("Squats moved well, bench felt heavy.")
        settle(1_500)
        scrollIntoView(hasContentDescription("Workout photo"))
        settle(1_000)
        shot("17c-summary-photo")
        // The body it trained sits below what there is to fill in.
        scrollUntil(hasContentDescription("Workout photo"), hasContentDescription("Muscle map"))
        scrollIntoView(hasContentDescription("Muscle map"))
        settle(1_500)
        shot("17d-summary-muscles")
        scrollUntil(hasContentDescription("Muscle map"), hasText("Done") and hasClickAction())
        scrollIntoView(hasText("Done") and hasClickAction())
        clip("home-after-workout") {
            // Back on Home, what the workout changed is seen changing: the day fills in, the rotation moves on.
            onNode(hasText("Done") and hasClickAction()).performClick()
            hold(2_000)
        }

        require(text("What's moving"), 60_000)
        settle(1_000)
        check(!exists(text("Resume"))) { "The resume bar is still showing after the session was ended" }
        // 9c. The level at the end of Home opens the trophies: every ladder with the rung ahead, and
        // the records lately set. The imported history has earned a few rungs already.
        scrollUntil(text("What's moving"), text("Level ") and hasClickAction())
        onNode(text("Level ") and hasClickAction()).performClick()
        require(text("Trophies"), 60_000)
        require(text("Achievements"))
        settle(1_500)
        shot("19-trophies")
        scrollUntil(text("Achievements"), text("Recent records"))
        scrollIntoView(text("Recent records"))
        settle(1_000)
        shot("19b-trophies-records")
        onNode(hasContentDescription("Back") and hasClickAction()).performClick()
        // Home comes back where it was left, at its end by the level: back up to the top of it.
        require(text("Level "), 60_000)
        scrollToTop(text("Level "))
        require(text("What's moving"), 60_000)
        // 9d. "+ → New exercise" makes a custom exercise by hand: how it is logged and what it trains,
        // one tap for a main muscle and two for a secondary one. It opens on its own page.
        onNode(hasContentDescription("Add") and hasClickAction()).performClick()
        require(text("New exercise"))
        onNode(text("New exercise") and hasClickAction()).performClick()
        require(hasText("Logged as", ignoreCase = true))
        onAllNodes(hasSetTextAction()).onLast().performTextInput("Bouldering")
        // The clock is driven by hand, so a frame is let through after every tap: picking Cardio
        // swaps in a longer hint that moves the muscle chips down, and a tap made before that layout
        // lands where a chip used to be.
        onAllNodes(hasText("Cardio") and hasClickAction()).onLast().performClick()
        settle(800)
        for (muscle in listOf("Forearms", "Lats", "Biceps", "Biceps")) {
            onAllNodes(hasText(muscle) and hasClickAction()).onLast().performClick()
            settle(100)
        }
        settle(1_000)
        shot("21-new-exercise")
        onAllNodes(hasText("Create") and hasClickAction()).onLast().performClick()
        require(hasText("How to do it", ignoreCase = true))
        require(text("Forearms · Lats · Biceps"))
        settle(1_000)
        shot("21b-new-exercise-page")
        // A name the app already knows is not made twice: for one of the lifter's own, the dialog offers to edit it.
        onNode(hasContentDescription("Add") and hasClickAction()).performClick()
        require(text("New exercise"))
        onNode(text("New exercise") and hasClickAction()).performClick()
        require(hasText("Logged as", ignoreCase = true))
        onAllNodes(hasSetTextAction()).onLast().performTextInput("bouldering")
        require(text("You already made"))
        require(hasText("Edit it") and hasClickAction())
        check(!exists(hasText("Create") and hasClickAction())) { "The dialog offers to make an exercise that already exists" }
        // The note and the button that replaced Create have changed the dialog's size: let it settle
        // first, or the tap lands where Cancel was a frame ago and the dialog stays.
        settle()
        onNode(hasText("Cancel") and hasClickAction()).performClick()
        settle()
        onNode(hasContentDescription("Back") and hasClickAction()).performClick()
        require(text("What's moving"), 60_000)
        // The ended workout is an ordinary logged session in history, tagged with its day. The session
        // rows sit below the calendar and the weekly chart, past the end of the list's first viewport.
        tab("History")
        require(text("Calendar"))
        scrollUntil(text("Calendar"), text("logged"))
        onNode(hasContentDescription("Settings") and hasClickAction()).performClick()
        require(text("Appearance"))
        // Appearance sits below the fold of Settings on a phone-sized window: chosen through its semantics.
        onNode(text("Light") and hasClickAction()).performSemanticsAction(SemanticsActions.OnClick)
        settle()
        tab("Home")
        require(text("What's moving"), 60_000)
        settle(1_500)
        shot("10-home-light")
        scrollUntil(text("What's moving"), sessionLink)
        scrollIntoView(sessionLink)
        shot("10b-home-insights-light")
        scrollToTop(text("What's moving"))
        tab("Lifts")
        require(text("Bench Press"))
        onAllNodes(text("Bench Press")).onFirst().performClick()
        // The records and rep maxes now sit above the chart, so the top of the page is what is waited for.
        require(text("All-time best"))
        settle(1_500)
        shot("11-lift-detail-light")
        watchdog.interrupt()
        reporter.assertNone()
    }

    /**
     * The streak card in three of its states, side by side: at risk on a day the nudge fires, safe,
     * and a full week. The end-to-end run above can only ever show one of these, because it can only
     * show the week it happens to run in.
     */
    @Test
    fun captureTheStreakCardInEveryState() = runDesktopComposeUiTest(width = 960, height = 1800) {
        mainClock.autoAdvance = false
        // Saturday of a week with nothing in it: the ring around today is breathing.
        val atRisk = Streak(weeks = 12, best = 12, sessionsThisWeek = 0, goalPerWeek = 3, daysLeftInWeek = 2, status = StreakStatus.AT_RISK, nextMilestone = 26)
        val states = listOf(
            "At risk — Saturday, nothing logged" to atRisk,
            "Safe, one short of the week's goal" to Streak(
                weeks = 13, best = 13, sessionsThisWeek = 2, goalPerWeek = 3, daysLeftInWeek = 3,
                status = StreakStatus.SAFE, thisWeekSessions = listOf(1, 0, 1, 0, 0, 0, 0), restWeeksInHand = 1, nextMilestone = 26,
            ),
            "A full week, and a milestone with it" to Streak(
                weeks = 26, best = 26, sessionsThisWeek = 4, goalPerWeek = 4, daysLeftInWeek = 2,
                status = StreakStatus.SAFE, thisWeekSessions = listOf(1, 0, 1, 0, 2, 0, 0), atMilestone = true, nextMilestone = 52,
            ),
        )
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(2f)) {
                GainsTheme(darkTheme = true) {
                    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            for ((caption, streak) in states) {
                                Text(caption.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                StreakCard(streak, Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
            }
        }
        // The at-risk ring is a slow pulse; land on a frame where it is drawn close to full.
        repeat(90) { mainClock.advanceTimeByFrame() }
        ImageIO.write(onAllNodes(isRoot()).onFirst().captureToImage().toAwtImage(), "png", File(outDir, "18-streak-states.png"))
    }

    /**
     * The exercise picker with the whole built-in catalogue, as "Add exercises" opens it, then filtered
     * to chest: the rows Everkinetic draws show the start position, the rest their initials.
     */
    @Test
    fun captureTheExercisePicker() = runDesktopComposeUiTest(width = 960, height = 1720) {
        mainClock.autoAdvance = false
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(2f)) {
                GainsTheme(darkTheme = true) {
                    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        ExercisePickerSheet(
                            catalogue = ExerciseCatalogue.builtIn, recent = emptyList(), alreadyAdded = emptySet(),
                            onAdd = {}, onCreated = null, onDismiss = {},
                        )
                    }
                }
            }
        }
        /** The thumbnails decode off the main thread, so frames run until real time has passed too. */
        fun settle() {
            val until = System.nanoTime() + 1_500_000_000L
            while (System.nanoTime() < until) { mainClock.advanceTimeByFrame(); Thread.sleep(5) }
        }
        fun shot(name: String) {
            settle()
            ImageIO.write(onAllNodes(isRoot()).onFirst().captureToImage().toAwtImage(), "png", File(outDir, "$name.png"))
        }
        shot("20-exercise-picker")
        onNode(hasText("Chest") and hasClickAction()).performClick()
        shot("20b-exercise-picker-chest")
    }

    /** The hold chooser on the light theme, then in Russian on the dark one: the walk above shows it dark in English. */
    @Test
    fun captureTheHoldPicker() {
        for ((name, dark, language) in listOf(Triple("16e-hold-picker-light", false, null), Triple("16f-hold-picker-ru", true, "ru"))) {
            applyAppLanguage(language)
            try {
                runDesktopComposeUiTest(width = 960, height = 1720) {
                    mainClock.autoAdvance = false
                    setContent {
                        CompositionLocalProvider(LocalDensity provides Density(2f)) {
                            GainsTheme(darkTheme = dark) {
                                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                                    HoldPickerSheet(value = "90", title = "Plank", subtitle = null, onPick = {}, onDismiss = {})
                                }
                            }
                        }
                    }
                    repeat(90) { mainClock.advanceTimeByFrame() }
                    ImageIO.write(onAllNodes(isRoot()).onFirst().captureToImage().toAwtImage(), "png", File(outDir, "$name.png"))
                }
            } finally {
                applyAppLanguage(null)
            }
        }
    }

    /** "How it's logged" on the light theme, then in Russian on the dark one: the walk above shows it dark in English. */
    @Test
    fun captureHowItsLogged() {
        for ((name, dark, language) in listOf(Triple("14h-how-its-logged-light", false, null), Triple("14i-how-its-logged-ru", true, "ru"))) {
            applyAppLanguage(language)
            try {
                runDesktopComposeUiTest(width = 960, height = 1720) {
                    stopKoin()
                    initKoin(module {
                        single<DatabaseDriverFactory> { DesktopDriverFactory(null) }
                        single<ErrorReporter> { RecordingReporter() }
                    })
                    mainClock.autoAdvance = false
                    val abs = checkNotNull(ExerciseCatalogue.byId("abdominal_set")).copy(isBuiltIn = true)
                    setContent {
                        CompositionLocalProvider(LocalDensity provides Density(2f)) {
                            GainsTheme(darkTheme = dark) {
                                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                                    LoggedAsSheet(abs, onSaved = {}, onDismiss = {})
                                }
                            }
                        }
                    }
                    repeat(90) { mainClock.advanceTimeByFrame() }
                    ImageIO.write(onAllNodes(isRoot()).onFirst().captureToImage().toAwtImage(), "png", File(outDir, "$name.png"))
                }
            } finally {
                applyAppLanguage(null)
                stopKoin()
            }
        }
    }

    /**
     * Back after 16 days off: GZCLP's next day opens with the offer to ease back in, then with the
     * lighter plan once it is taken. Dark and light in English, and dark in Russian, each from a fresh
     * database: the main walk above has trained yesterday, so it never sees a break.
     */
    @Test
    fun captureEasingBackIn() {
        class Variant(val offer: String, val plan: String, val light: Boolean, val language: String?)
        val variants = listOf(
            Variant("22-ease-back", "22b-ease-back-plan", light = false, language = null),
            Variant("22c-ease-back-light", "22d-ease-back-plan-light", light = true, language = null),
            Variant("22e-ease-back-ru", "22f-ease-back-plan-ru", light = false, language = "ru"),
        )
        for (variant in variants) {
            val light = variant.light
            val language = variant.language
            applyAppLanguage(language)
            try {
                runDesktopComposeUiTest(width = 960, height = 1720) {
                    val dbFile = File.createTempFile("gains-comeback", ".db").apply { delete(); deleteOnExit() }
                    stopKoin()
                    val reporter = RecordingReporter()
                    initKoin(module {
                        single<DatabaseDriverFactory> { DesktopDriverFactory(dbFile) }
                        single<ErrorReporter> { reporter }
                    })
                    runBlocking {
                        inject<AccountRepository>().continueAsGuest()
                        val programs = inject<ProgramRepository>()
                        programs.markOnboardingDone()
                        programs.setProfile(GoalProfile(Goal.GET_STRONGER, Experience.BEGINNER, 3))
                        programs.setActive("gzclp")
                        if (light) inject<SettingsRepository>().setThemeMode(ThemeMode.LIGHT)
                        // The app applies the stored language as it starts, over the one set for the test.
                        if (language == "ru") inject<SettingsRepository>().setLanguage(AppLanguage.RUSSIAN)
                        val service = inject<ImportService>()
                        service.commit(service.preview(listOf(CsvFile("liftoff-export.csv", endingDaysAgo(sampleCsv.readText(), 16)))), emptySet())
                    }
                    mainClock.autoAdvance = false
                    setContent {
                        CompositionLocalProvider(LocalDensity provides Density(2f)) {
                            App(filePicker = CsvFilePicker { it(emptyList()) }, photoPicker = PhotoPicker { it(standInPhoto()) })
                        }
                    }
                    fun settle(millis: Long = 1_200) = repeat((millis / 16).toInt()) { mainClock.advanceTimeByFrame() }
                    fun await(matcher: SemanticsMatcher) {
                        val until = System.currentTimeMillis() + 60_000
                        while (onAllNodes(matcher).fetchSemanticsNodes().isEmpty()) {
                            check(System.currentTimeMillis() < until) { "Timed out waiting for ${matcher.description}" }
                            mainClock.advanceTimeByFrame()
                        }
                    }
                    fun shot(file: String) {
                        settle()
                        ImageIO.write(onAllNodes(isRoot()).onFirst().captureToImage().toAwtImage(), "png", File(outDir, "$file.png"))
                        println("screenshot: $file")
                    }
                    val ru = language == "ru"
                    val start = hasText(if (ru) "Начать: A1" else "Start A1") and hasClickAction()
                    await(start)
                    settle()
                    onAllNodes(start).onFirst().performClick()
                    await(hasText(if (ru) "16 дней без тренировок" else "16 days since your last workout"))
                    shot(variant.offer)
                    onNode(hasText(if (ru) "Вернуться плавно" else "Ease back in") and hasClickAction()).performClick()
                    await(hasText(if (ru) "после перерыва" else "back after 16 days", substring = true))
                    shot(variant.plan)
                    reporter.assertNone()
                }
            } finally {
                applyAppLanguage(null)
            }
        }
    }

    /**
     * A free workout of a row and a bench press, both done before: the rower's last time reads as
     * distance over time on two lines, a tap on it fills the row's empty cells, and the time is
     * chosen on hours, minutes and seconds wheels. Dark in English only: each variant walks a fresh app,
     * and the test task's ten minutes have little to spare on CI. Add one to [variants] to look at
     * the light theme ("-light", true, null) or Russian ("-ru", false, "ru").
     */
    @Test
    fun captureCardioAndLastTime() {
        class Variant(val suffix: String, val light: Boolean, val language: String?)
        val variants = listOf(Variant("", false, null))
        for (variant in variants) {
            val ru = variant.language == "ru"
            applyAppLanguage(variant.language)
            try {
                runDesktopComposeUiTest(width = PHONE_WIDTH_PX, height = PHONE_HEIGHT_PX) {
                    val dbFile = File.createTempFile("gains-cardio", ".db").apply { delete(); deleteOnExit() }
                    stopKoin()
                    val reporter = RecordingReporter()
                    initKoin(module {
                        single<DatabaseDriverFactory> { DesktopDriverFactory(dbFile) }
                        single<ErrorReporter> { reporter }
                    })
                    runBlocking {
                        inject<AccountRepository>().continueAsGuest()
                        inject<ProgramRepository>().markOnboardingDone()
                        if (variant.light) inject<SettingsRepository>().setThemeMode(ThemeMode.LIGHT)
                        if (ru) inject<SettingsRepository>().setLanguage(AppLanguage.RUSSIAN)
                        val day = Dates.today().minusDays(2)
                        inject<SessionRepository>().upsert(
                            Session(
                                "cardio-last", kotlinx.datetime.LocalDateTime(day.year, day.month, day.day, 18, 0), 40,
                                listOf(
                                    ExerciseEntry("rowing", listOf(SetEntry(0, SetType.CARDIO, seconds = 300, distanceKm = 1.3), SetEntry(1, SetType.CARDIO, seconds = 3930, distanceKm = 12.5))),
                                    ExerciseEntry("bench_press", listOf(SetEntry(0, SetType.WEIGHTED, 60.0, 5), SetEntry(1, SetType.WEIGHTED, 60.0, 5))),
                                ),
                                source = Session.MANUAL,
                            ),
                        )
                    }
                    mainClock.autoAdvance = false
                    setContent {
                        CompositionLocalProvider(LocalDensity provides Density(PHONE_DENSITY)) {
                            App(filePicker = CsvFilePicker { it(emptyList()) }, photoPicker = PhotoPicker { it(standInPhoto()) })
                        }
                    }
                    fun settle(millis: Long = 1_200) = repeat((millis / 16).toInt()) { mainClock.advanceTimeByFrame() }
                    fun await(matcher: SemanticsMatcher) {
                        val until = System.currentTimeMillis() + 60_000
                        while (onAllNodes(matcher).fetchSemanticsNodes().isEmpty()) {
                            check(System.currentTimeMillis() < until) { "Timed out waiting for ${matcher.description}" }
                            mainClock.advanceTimeByFrame()
                        }
                    }
                    fun shot(file: String) {
                        settle()
                        ImageIO.write(onAllNodes(isRoot()).onFirst().captureToImage().toAwtImage(), "png", File(outDir, "$file${variant.suffix}.png"))
                        println("screenshot: $file${variant.suffix}")
                    }
                    fun tapText(value: String) = onAllNodes(hasText(value, substring = true) and hasClickAction() and !hasSetTextAction()).onFirst().performClick()
                    val add = hasContentDescription(if (ru) "Добавить" else "Add") and hasClickAction()
                    await(add)
                    settle()
                    onAllNodes(add).onFirst().performClick()
                    val startItem = hasText(if (ru) "Начать тренировку" else "Start workout") and hasClickAction()
                    await(startItem)
                    onAllNodes(startItem).onFirst().performClick()
                    // Nothing can be added until the workout is started.
                    val start = hasContentDescription(if (ru) "Начать тренировку" else "Start workout") and hasClickAction()
                    await(start)
                    settle()
                    onAllNodes(start).onFirst().performClick()
                    settle()
                    for (name in listOf(if (ru) "Гребной тренажёр" else "Rowing Machine", if (ru) "Жим лёжа" else "Bench Press")) {
                        val addExercise = hasText(if (ru) "Добавить упражнение" else "Add exercise", substring = true) and hasClickAction()
                        await(addExercise)
                        onAllNodes(addExercise).onFirst().performClick()
                        // The picker's search box, not a card's note line.
                        val search = hasSetTextAction() and hasText(if (ru) "Поиск" else "Search", substring = true)
                        await(search)
                        onAllNodes(search).onFirst().performTextInput(name)
                        settle()
                        await(hasText(name) and hasClickAction() and !hasSetTextAction())
                        onAllNodes(hasText(name) and hasClickAction() and !hasSetTextAction()).onFirst().performClick()
                        settle(500)
                        tapText(if (ru) "Добавить: 1" else "Add 1")
                        settle()
                    }
                    // Two sets of the rower, so the second shows a time past the hour.
                    val addSet = hasText(if (ru) "Добавить подход" else "Add set", substring = true) and hasClickAction()
                    await(addSet)
                    onAllNodes(addSet).onFirst().performClick()
                    settle()
                    shot("16g-cardio-last-time")
                    // A tap on last time's set fills the row.
                    val fill = hasClickAction() and hasContentDescription(if (ru) "Прошлый подход 1" else "Previous set 1", substring = true)
                    await(fill)
                    onAllNodes(fill).onFirst().performSemanticsAction(SemanticsActions.OnClick)
                    settle()
                    val time = hasContentDescription(if (ru) "Время подхода 1, 5:00" else "Time for set 1, 5:00") and hasClickAction()
                    await(time)
                    shot("16h-cardio-filled")
                    onAllNodes(time).onFirst().performSemanticsAction(SemanticsActions.OnClick)
                    val plusFive = hasText(if (ru) "+5 мин" else "+5 min") and hasClickAction()
                    await(plusFive)
                    settle()
                    onAllNodes(plusFive).onFirst().performClick()
                    settle(500)
                    shot("16i-cardio-time-picker")
                    onAllNodes(hasText(if (ru) "Готово" else "Done") and hasClickAction()).onLast().performClick()
                    settle(1_500)
                    // The bench press's first set filled the same way: weight and reps from last time.
                    val list = hasScrollAction()
                    val benchFill = hasClickAction() and hasContentDescription(if (ru) "Прошлый подход 1, 60×5" else "Previous set 1, 60×5")
                    repeat(12) {
                        if (onAllNodes(benchFill).fetchSemanticsNodes().isEmpty()) {
                            onAllNodes(list).onFirst().performTouchInput { swipeUp(startY = bottom * 0.7f, endY = bottom * 0.4f) }
                            settle(600)
                        }
                    }
                    onAllNodes(benchFill).onFirst().performSemanticsAction(SemanticsActions.OnClick)
                    await(hasContentDescription(if (ru) "Повторы подхода 1, 5" else "Reps for set 1, 5", substring = true))
                    // Bring the bench press's rows up into view for the picture.
                    repeat(2) { onAllNodes(list).onFirst().performTouchInput { swipeUp(startY = bottom * 0.7f, endY = bottom * 0.3f) }; settle(600) }
                    shot("16j-bench-filled")
                    reporter.assertNone()
                }
            } finally {
                applyAppLanguage(null)
            }
        }
    }

    /** The offer on its own in Russian at 390 dp, the narrowest phone the words are checked at: its two answers wrap. */
    @Test
    fun captureTheComebackCardNarrow() {
        applyAppLanguage("ru")
        try {
            runDesktopComposeUiTest(width = 780, height = 640) {
                mainClock.autoAdvance = false
                setContent {
                    CompositionLocalProvider(LocalDensity provides Density(2f)) {
                        GainsTheme(darkTheme = true) {
                            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                                Column(Modifier.padding(20.dp)) {
                                    ComebackCard(Comeback.Gap(kotlinx.datetime.LocalDateTime(2026, 10, 20, 18, 0), 16), onEase = {}, onCarryOn = {})
                                }
                            }
                        }
                    }
                }
                repeat(60) { mainClock.advanceTimeByFrame() }
                ImageIO.write(onAllNodes(isRoot()).onFirst().captureToImage().toAwtImage(), "png", File(outDir, "22g-ease-back-ru-390.png"))
            }
        } finally {
            applyAppLanguage(null)
        }
    }

    private fun endingYesterday(csv: String): String = endingDaysAgo(csv, 1)

    /**
     * The sample export ends whenever it was generated, which after a few weeks is a lifter who has
     * stopped training: every picture would show an empty week and a streak of zero. Each row is
     * moved forward by the same number of days so the history ends [days] ago (yesterday for the main
     * walk), which leaves the shape of the eight months exactly as it was and makes the screenshots
     * look like a log in use.
     */
    private fun endingDaysAgo(csv: String, days: Int): String {
        val rows = csv.lines()
        fun dateOf(row: String) = row.take(10).takeIf { it.length == 10 && it[4] == '-' }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        val last = rows.drop(1).mapNotNull(::dateOf).maxOrNull() ?: return csv
        val shift = last.daysUntil(Dates.today().minusDays(days))
        if (shift == 0) return csv
        return rows.joinToString("\n") { row ->
            val date = dateOf(row) ?: return@joinToString row
            (if (shift > 0) date.plusDays(shift) else date.minusDays(-shift)).toString() + row.drop(10)
        }
    }

    /**
     * A picture for the summary's photo slot: there is no library on a headless runner, and a drawn
     * one keeps the screenshots the same from run to run.
     */
    private fun standInPhoto(): ByteArray {
        val image = BufferedImage(1200, 900, BufferedImage.TYPE_INT_RGB)
        val g = image.createGraphics()
        g.paint = GradientPaint(0f, 0f, AwtColor(0x1B, 0x1E, 0x22), 1200f, 900f, AwtColor(0x2A, 0x3A, 0x32))
        g.fillRect(0, 0, 1200, 900)
        g.color = AwtColor(0xF2, 0xF0, 0xEB)
        g.fillRoundRect(120, 380, 960, 60, 30, 30)
        for (x in intArrayOf(60, 1020)) g.fillRoundRect(x, 300, 120, 220, 24, 24)
        g.dispose()
        return ByteArrayOutputStream().also { ImageIO.write(image, "jpg", it) }.toByteArray()
    }

    @Test
    fun renderLogo() = runDesktopComposeUiTest(width = 1024, height = 1024) {
        mainClock.autoAdvance = false
        setContent { GainsLogo(size = 1024.dp) }
        repeat(5) { mainClock.advanceTimeByFrame() }
        ImageIO.write(onRoot().captureToImage().toAwtImage(), "png", File(outDir, "logo.png"))
    }
}
