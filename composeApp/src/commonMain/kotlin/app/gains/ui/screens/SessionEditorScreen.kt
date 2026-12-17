package app.gains.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.ui.draw.scale
import app.gains.ui.theme.LocalReduceMotion
import app.gains.ui.theme.Motion
import app.gains.ui.theme.fadeThrough
import app.gains.ui.theme.popIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gains.analysis.Dates
import app.gains.analysis.ExerciseNotes
import app.gains.analysis.Format
import app.gains.analysis.PreviousSets
import app.gains.analysis.RecordHolder
import app.gains.analysis.RecordKind
import app.gains.analysis.Records
import app.gains.analysis.TrainingData
import app.gains.analysis.TrainingSnapshot
import app.gains.analysis.UnitLabels
import app.gains.data.LiveSessionRepository
import app.gains.data.ProgramRepository
import app.gains.data.SessionRepository
import app.gains.data.SettingsRepository
import app.gains.domain.Caution
import app.gains.domain.RepTarget
import app.gains.domain.ExerciseSlot
import app.gains.program.DayEstimate
import app.gains.domain.Exercise
import app.gains.domain.ExerciseEntry
import app.gains.domain.LiveExercise
import app.gains.domain.LiveSession
import app.gains.domain.Modality
import app.gains.domain.Program
import app.gains.domain.ProgramDay
import app.gains.domain.ProgramDayRef
import app.gains.domain.ProgramLink
import app.gains.domain.RestTimer
import app.gains.domain.Session
import app.gains.domain.SetDraft
import app.gains.domain.SetEntry
import app.gains.domain.SetsReps
import app.gains.domain.SlotReason
import app.gains.domain.WeightUnit
import app.gains.program.Comeback
import app.gains.program.DayPlanner
import app.gains.program.Gzclp
import app.gains.program.PlanOptions
import app.gains.program.Progression
import app.gains.program.Rotation
import app.gains.ErrorReporter
import app.gains.platform.LocalWatchPairing
import app.gains.platform.WatchStatus
import app.gains.ui.ScreenModel
import app.gains.ui.components.ChooserRow
import app.gains.ui.components.DatePickerSheet
import app.gains.ui.components.Dp16
import app.gains.ui.components.DurationPickerSheet
import app.gains.ui.components.DurationWheels
import app.gains.ui.components.GainsCard
import app.gains.ui.components.CardioTimePickerSheet
import app.gains.ui.components.HoldPickerSheet
import app.gains.ui.components.NumberPad
import app.gains.ui.components.NumberPadField
import app.gains.ui.components.NumberPadState
import app.gains.ui.components.Pill
import app.gains.ui.components.Tag
import app.gains.ui.components.PrimaryButton
import app.gains.ui.components.TrophyIcon
import app.gains.ui.components.SecondaryButton
import app.gains.ui.components.SectionHeader
import app.gains.ui.components.TimePickerSheet
import app.gains.ui.components.WeightPickerSheet
import app.gains.ui.demo.ExerciseDemoSheet
import app.gains.ui.demo.ExerciseThumbnail
import app.gains.ui.demo.hasThumbnail
import app.gains.resources.Res
import app.gains.resources.*
import app.gains.ui.i18n.*
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import app.gains.ui.inject
import app.gains.ui.launchAction
import app.gains.ui.reportingHandler
import app.gains.ui.nowMs
import app.gains.ui.rememberScreenModel
import app.gains.ui.theme.GainsColors
import app.gains.watch.WatchCommand
import app.gains.watch.WatchPlan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

internal data class ExerciseDraft(val exercise: Exercise, val sets: List<SetDraft>, val note: String = "") {
    val warmups: List<SetDraft> get() = sets.filter { it.isWarmup }
    val workSets: List<SetDraft> get() = sets.filter { !it.isWarmup }

    /** "W1, W2…" for the warm-ups and "1, 2…" for the work sets, in row order. */
    val labels: List<String> get() {
        var warmup = 0
        var work = 0
        return sets.map { if (it.isWarmup) "W${++warmup}" else (++work).toString() }
    }

    /**
     * What each row was last time, in row order: the same-numbered warm-up or work set of [previous]
     * as "60×5", or null where last time had no such set. All null without a previous session.
     */
    fun previousLabels(previous: ExerciseEntry?, unit: WeightUnit, labels: UnitLabels): List<String?> =
        previousSets(previous).map { set -> set?.let { PreviousSets.label(it, exercise.modality, unit, labels) } }

    /** The set of [previous] each row lines up with, in row order; see [previousLabels]. */
    fun previousSets(previous: ExerciseEntry?): List<SetEntry?> {
        var warmup = 0
        var work = 0
        return sets.map { set ->
            val ordinal = if (set.isWarmup) ++warmup else ++work
            PreviousSets.matching(previous, set.isWarmup, ordinal)
        }
    }

    /**
     * The card with one more warm-up. It goes right after the last warm-up, so the warm-ups stay
     * together above the work sets, and is filled like that one, unticked, as [SessionEditorModel.addSet]
     * copies the last work set; the first warm-up starts blank at the top of the table.
     */
    fun addingWarmup(): ExerciseDraft {
        val last = sets.indexOfLast { it.isWarmup }
        val row = if (last >= 0) sets[last].copy(done = false) else SetDraft(isWarmup = true)
        return copy(sets = sets.toMutableList().apply { add(last + 1, row) })
    }
}

/**
 * A past session the PREV column can read: the lift's sets in it, its date, and what it was logged
 * as, the tier or scheme of its program slot ("T2", "3 × 10"). [scheme] is null and [free] set for
 * a workout logged without a program day.
 */
internal data class PastSession(val entry: ExerciseEntry, val date: LocalDate, val scheme: String?, val free: Boolean = false)

/**
 * The two sessions a program card's PREV column can show, when they differ: [slot], the last one
 * logged on this slot's scheme (a GZCLP T1 squat's last T1 squat), and [latest], the lift's last
 * session from anywhere (the T2 squat two days ago). [slot] is null before the slot's first session,
 * when the column can only show [latest] and says where it came from.
 */
internal data class PreviousSources(val slot: PastSession?, val latest: PastSession)

/** A program day the workout can be tagged with: "GZCLP · A1". */
internal data class ProgramDayOption(val ref: ProgramDayRef, val programName: String, val dayName: String) {
    val label: String get() = "$programName · $dayName"
}

/** The sets and reps a program slot asks for today, and whether its last set is as many as possible. */
internal data class PlanTarget(val target: SetsReps, val lastSetAmrap: Boolean)

internal data class EditorState(
    val loading: Boolean = true,
    val isNew: Boolean = true,
    val id: String? = null,
    /** When the workout was, for a logged one; a timed workout takes its clock's start instead. */
    val date: LocalDate? = null,
    val time: LocalTime? = null,
    val durationMinutes: Int? = null,
    val exercises: List<ExerciseDraft> = emptyList(),
    val unit: WeightUnit = WeightUnit.KG,
    val catalogue: List<Exercise> = emptyList(),
    /** Most recently trained first; the picker shows these on top. */
    val recent: List<Exercise> = emptyList(),
    /** Set when a save found nothing to store: the screen says so. */
    val error: Boolean = false,
    val saved: Boolean = false,
    /**
     * The caption written on the summary screen, carried through the editor so that editing a
     * workout does not drop it. Changed on the summary screen, never here.
     */
    val caption: String? = null,
    /** The id an ended timed workout was stored under; the screen hands it to its summary. */
    val endedId: String? = null,
    /**
     * The program day this workout counts towards. Set when started from a program day, and editable:
     * a free workout tagged with a day drives that day's progression like one started from it.
     */
    val programDay: ProgramDayRef? = null,
    val title: String = "",
    /** Every day of every program, for the tag picker. */
    val programDays: List<ProgramDayOption> = emptyList(),
    /** exercise id -> the sets and reps the plan asks for, put in words on the card ("3 sets of 8–12"). */
    val targets: Map<String, PlanTarget> = emptyMap(),
    /** exercise id -> why the program day has it as it does: added for a focus, or swapped or cued for a caution. */
    val reasons: Map<String, SlotReason> = emptyMap(),
    /** What the lifter is careful with, for the line that opens the guidance; only on a program day. */
    val cautions: Set<Caution> = emptySet(),
    /** exercise id -> the progression hint ("Last: 60 kg × 5,5,5 → try 62.5 kg"), worded on screen. */
    val hints: Map<String, Progression.Hint> = emptyMap(),
    /** exercise id -> the exercise's most recent session before this one, for the PREV column of its set table. */
    val previous: Map<String, ExerciseEntry> = emptyMap(),
    /**
     * exercise id -> where its PREV column can read from, for a program card whose slot's last session
     * is not the lift's last session: a GZCLP lift alternates between T1 and T2, and each wants its own.
     */
    val previousSources: Map<String, PreviousSources> = emptyMap(),
    /** Program cards switched to compare with the lift's last session from anywhere rather than their slot's. */
    val previousLatest: Set<String> = emptySet(),
    /** exercise id -> its standing records before this workout, for the star on a set that beats one. */
    val standing: Map<String, Map<RecordKind, RecordHolder>> = emptyMap(),
    /** exercise id -> program note */
    val notes: Map<String, String> = emptyMap(),
    /** Exercises whose weights were borrowed from a session outside this slot's scheme; the card offers to clear them. */
    val seeded: Set<String> = emptySet(),
    /** exercise id -> where the borrowed weights came from, for the "estimated from…" line. */
    val sources: Map<String, Progression.Source> = emptyMap(),
    /** exercise id -> GZCLP tier of its slot, which sets the rest guidance and the timer length. */
    val tiers: Map<String, Gzclp.Tier> = emptyMap(),
    /** Exercises whose warm-up rows are folded away. */
    val collapsedWarmups: Set<String> = emptySet(),
    val restTimer: RestTimer? = null,
    /** Set when Save found filled work sets that were never ticked: how many, while the lifter decides. */
    val untickedOnSave: Int? = null,
    /**
     * Opened to run a workout against the clock rather than log a past one. The plan can be looked
     * over and adjusted first; nothing runs, ticks or is stored until Start is pressed.
     */
    val timed: Boolean = false,
    /**
     * Set once Start was pressed: when the clock started. The total time counts from it, it becomes
     * the session's timestamp, and the editor is stored to survive the app being killed.
     */
    val startedAtMs: Long? = null,
    /** A different workout is already in progress; the lifter picks which one to keep. */
    val conflict: LiveSession? = null,
    /** The timer ran past three hours: the minutes it measured, awaiting confirmation before the session is stored. */
    val longSessionMinutes: Int? = null,
    /** Where this workout falls in its program's rotation, as Home words it ("Week 2 of 4 · Cycle 1"); null outside a longer rotation. */
    val programPosition: Rotation.Position? = null,
    /** A break since the last workout, not yet answered: the editor offers to ease back in (see [Comeback]). */
    val comeback: Comeback.Gap? = null,
) {
    val programDayOption: ProgramDayOption? get() = programDay?.let { ref -> programDays.firstOrNull { it.ref == ref } }

    /**
     * The session the PREV column of [exerciseId]'s card reads: the slot's own last session unless the
     * card was switched to the latest one, and the lift's last session from anywhere otherwise.
     */
    fun previousShown(exerciseId: String): ExerciseEntry? {
        val sources = previousSources[exerciseId]
        val slot = sources?.slot
        return if (slot != null && exerciseId !in previousLatest) slot.entry else previous[exerciseId]
    }

    /** The clock is running. */
    val isRunning: Boolean get() = startedAtMs != null
    /** Whether the plan can be changed: always for a logged workout, and once started for a timed one. */
    val editable: Boolean get() = !timed || isRunning

    /**
     * The exercise at [index] swapped for [exercise], with its sets, ticks and note kept: the same
     * work under another name. What described the slot stays with it (target, program note, tier,
     * folded warm-ups, a running rest); what described the old exercise's history goes (the hint,
     * the borrowed-weights offer) and the PREV column takes [previous], the new exercise's last
     * session. Unchanged when [exercise] is already in the workout or [index] is out of range.
     */
    fun replacing(index: Int, exercise: Exercise, previous: ExerciseEntry?): EditorState {
        val old = exercises.getOrNull(index) ?: return this
        val from = old.exercise.id
        val to = exercise.id
        if (from == to || exercises.any { it.exercise.id == to }) return this
        fun <V> Map<String, V>.rekeyed(): Map<String, V> = this[from]?.let { (this - from) + (to to it) } ?: this
        return copy(
            exercises = exercises.mapIndexed { i, e -> if (i == index) e.copy(exercise = exercise) else e },
            targets = targets.rekeyed(), notes = notes.rekeyed(), tiers = tiers.rekeyed(),
            hints = hints - from, reasons = reasons - from,
            seeded = seeded - from, sources = sources - from,
            collapsedWarmups = if (from in collapsedWarmups) collapsedWarmups - from + to else collapsedWarmups,
            previous = if (previous != null) (this.previous - from) + (to to previous) else this.previous - from,
            // The slot was written for the old lift: the new one has no history on it to choose from.
            previousSources = previousSources - from, previousLatest = previousLatest - from,
            restTimer = restTimer?.let { if (it.exerciseId == from) it.copy(exerciseId = to) else it },
        )
    }

    /** The exercise at [index] moved [delta] places (−1 up, +1 down); unchanged when that leaves the list. */
    fun moved(index: Int, delta: Int): EditorState {
        val target = index + delta
        if (index !in exercises.indices || target !in exercises.indices) return this
        return copy(exercises = exercises.toMutableList().apply { add(target, removeAt(index)) })
    }

    /** The editor as a workout in progress, or null when there is nothing to keep. */
    fun toLive(): LiveSession? {
        val started = startedAtMs ?: return null
        if (loading || conflict != null) return null
        return LiveSession(
            startedAtMs = started, title = title, program = programDay, rest = restTimer,
            exercises = exercises.map { e ->
                LiveExercise(e.exercise.id, e.sets, e.note, seeded = e.exercise.id in seeded, warmupsCollapsed = e.exercise.id in collapsedWarmups)
            },
        )
    }
}

internal class SessionEditorModel(
    private val sessionId: String?,
    private val programDay: ProgramDayRef? = null,
    /** Open a timed workout, ready to start (or resume the one running), rather than log a past one. */
    private val live: Boolean = false,
    /** The titles and day tags the model makes. */
    private val texts: Texts,
    private val sessions: SessionRepository,
    private val liveSessions: LiveSessionRepository,
    private val settings: SettingsRepository,
    trainingData: TrainingData,
    private val programs: ProgramRepository,
    reporter: ErrorReporter,
) : ScreenModel(reporter) {
    private val _state = MutableStateFlow(EditorState())
    val state: StateFlow<EditorState> = _state

    /** Each exercise's default note, shown on its card while the workout's own note is empty. */
    val defaultNotes: StateFlow<Map<String, String>> = settings.observeExerciseNotes().stateIn(scope, SharingStarted.Eagerly, emptyMap())

    /** The notes written on [exerciseId] in workouts before this one, newest first. */
    fun pastNotes(exerciseId: String): List<ExerciseNotes.Past> = context?.pastNotes?.get(exerciseId).orEmpty()

    /** Keeps [note] as the default note of [exerciseId]; a blank one removes it. */
    fun setDefaultNote(exerciseId: String, note: String) = scope.launchAction { settings.setExerciseNote(exerciseId, note) }

    /** What the planner and the restore need, kept for a resume after the conflict dialog. */
    /** The editor's fixed titles, read from the resources once when the model starts. */
    private class Titles(val logWorkout: String, val editWorkout: String, val workout: String)

    private class Context(
        val snapshot: TrainingSnapshot, val unit: WeightUnit, val planOptions: PlanOptions, val programs: List<Program>, val dayOptions: List<ProgramDayOption>,
        val titles: Titles,
        /** program day id -> its name on screen, for the title of a planned workout. */
        private val dayNames: Map<String, String>,
        /** The workout being edited, when it is a logged one: its own sets are not "previous", nor are any logged after it. */
        val editing: Session? = null,
        val cautions: Set<Caution> = emptySet(),
        val links: List<ProgramLink> = emptyList(),
        /** When each program was last started over, by id; see [Rotation.run]. */
        val starts: Map<String, LocalDateTime> = emptyMap(),
        /** The answers after each break, and the one easing lifts today: set again when the lifter answers. */
        var comebacks: List<Comeback.Answer> = emptyList(),
        var easing: Comeback.Answer? = null,
    ) {
        fun dayName(day: ProgramDay): String = dayNames[day.id] ?: day.name

        /**
         * Where a workout counting towards [ref] falls in its program's rotation: counted from the
         * sessions of the program's current run before this one, as Home counts the next workout, so a
         * workout opened from Home's Start shows what Home showed. Null for a rotation of two days or
         * fewer, where Home counts nothing either.
         */
        fun positionFor(ref: ProgramDayRef?): Rotation.Position? {
            val program = programs.firstOrNull { it.id == ref?.programId }?.takeIf { it.days.size > 2 } ?: return null
            val before = Rotation.run(program, links, starts[program.id])
                .filter { editing == null || (it.sessionId != editing.id && it.timestamp < editing.timestamp) }
            return Rotation.position(program, before)
        }

        /**
         * The sets a lift added outside the program's plan starts with while easing back in: last time's
         * sets before the break, lighter, with the hint that says so. Null when it does not ease.
         */
        fun freeEase(exercise: Exercise): Pair<List<SetDraft>, Progression.Hint>? {
            val easing = easing ?: return null
            val ease = Comeback.freeCard(snapshot, exercise, easing, unit) ?: return null
            val weight = Format.weightValue(ease.weightKg, unit)
            return ease.reps.map { SetDraft(weight = weight, reps = it.takeIf { r -> r > 0 }?.toString() ?: "") } to ease.hint
        }

        /** The exercise's last session before this workout, for the PREV column; null when it has never been trained. */
        fun previousFor(exerciseId: String): ExerciseEntry? =
            PreviousSets.lastEntry(snapshot, exerciseId, before = editing?.timestamp, excludeSessionId = editing?.id)

        /**
         * Where the PREV column of [exerciseId] can read from when the workout counts towards [ref]: null
         * outside a program, for a lift the day has no slot for, or when the slot's last session is the
         * lift's last session anyway, so there is nothing to choose.
         */
        fun previousSources(exerciseId: String, ref: ProgramDayRef?): PreviousSources? {
            if (ref == null) return null
            val program = programs.firstOrNull { it.id == ref.programId } ?: return null
            val slot = program.day(ref.dayId)?.slots?.firstOrNull { it.exerciseId == exerciseId } ?: return null
            val latest = PreviousSets.lastSession(snapshot, exerciseId, editing?.timestamp, editing?.id) ?: return null
            val own = PreviousSets.lastSession(snapshot, exerciseId, editing?.timestamp, editing?.id) { DayPlanner.onSameScheme(program, slot, it) }
            if (own?.id == latest.id) return null
            return PreviousSources(own?.let { past(it, exerciseId) }, past(latest, exerciseId))
        }

        private fun past(session: Session, exerciseId: String): PastSession {
            val slot = DayPlanner.loggedSlot(programs, session, exerciseId)
            return PastSession(
                session.exercises.first { it.exerciseId == exerciseId }, session.date,
                scheme = slot?.let { Gzclp.tierOf(it)?.label ?: it.targetLabel }, free = session.program == null,
            )
        }

        /** Every lift's notes from other workouts, newest first, for its card's notes sheet. */
        val pastNotes: Map<String, List<ExerciseNotes.Past>> by lazy { ExerciseNotes.byExercise(snapshot.sessions, editing?.id) }

        /** Every lift's standing records before this workout, so a set can be starred as it is ticked. */
        val standing: Map<String, Map<RecordKind, RecordHolder>> by lazy {
            val before = editing
            val past = if (before == null) snapshot.sessions else snapshot.sessions.filter { it.id != before.id && it.timestamp < before.timestamp }
            Records.standing(past, snapshot.exercisesById)
        }
    }
    private var context: Context? = null
    private var persistJob: Job? = null
    /** Set once the workout was stored or discarded, so nothing writes it back afterwards. */
    private var finished = false
    /** Set once the duration was chosen here; the stored one then no longer flows in over it. */
    private var durationTouched = false
    /** The answer to the unticked-sets question, carried through the long-session question to the store. */
    private var includeUntickedOnEnd = false

    init {
        scope.launchAction {
            val snapshot = trainingData.snapshot.first()
            val unit = settings.observeUnit().first()
            val planOptions = PlanOptions(barKg = settings.observeBarWeightKg().first(), warmups = settings.observeAutoWarmups().first())
            // The raw session carries only the warm-up flags the lifter set; the snapshot adds inferred ones,
            // which must not be frozen into the row on save.
            val existing = sessionId?.let { id -> sessions.observeRawSessions().first().firstOrNull { it.id == id } }
            val programList = programs.observePrograms().first()
            val dayOptions = programList.flatMap { p -> val programName = p.resolvedName(texts); p.days.map { ProgramDayOption(ProgramDayRef(p.id, it.id), programName, it.resolvedName(texts)) } }
            val titles = Titles(texts.get(Res.string.log_workout), texts.get(Res.string.edit_workout), texts.get(Res.string.workout))
            val today = Dates.today()
            val comebacks = programs.observeComebacks().first()
            val ctx = Context(
                snapshot, unit, planOptions, programList, dayOptions, titles, dayOptions.associate { it.ref.dayId to it.dayName }, editing = existing,
                cautions = programs.observeCautions().first(), links = sessions.observeProgramLinks().first(), starts = programs.observeState().first().starts,
                comebacks = comebacks,
                // A logged workout being changed is not planned, so nothing in it eases.
                easing = if (existing == null) Comeback.active(comebacks, today) else null,
            )
            context = ctx
            val stored = if (live && existing == null) liveSessions.load() else null
            _state.value = when {
                existing != null -> EditorState(
                    loading = false, isNew = false, id = existing.id, date = existing.date,
                    time = LocalTime(existing.timestamp.hour, existing.timestamp.minute),
                    durationMinutes = existing.durationMinutes,
                    exercises = existing.exercises.mapNotNull { entry ->
                        snapshot.exercisesById[entry.exerciseId]?.let { ex -> ExerciseDraft(ex, entry.sets.map { SetDraft.from(it, unit) }, entry.note ?: "") }
                    },
                    unit = unit, catalogue = snapshot.exercises.sortedBy { it.name }, recent = snapshot.trainedExercises.take(12),
                    programDay = existing.program, title = ctx.titles.editWorkout, programDays = ctx.dayOptions,
                    caption = existing.caption,
                )
                // Coming back to the running workout, whether from the resume bar, a relaunch or the same day's Start.
                stored != null && (programDay == null || stored.program == programDay) -> restored(ctx, stored)
                // Any other day opens ready to start; a different workout still running is asked about at Start.
                programDay != null -> planned(ctx, programDay).copy(timed = live)
                live -> fresh(ctx).copy(title = ctx.titles.workout, timed = true)
                else -> fresh(ctx).copy(title = ctx.titles.logWorkout)
            }.withPrevious(ctx).withPosition(ctx).let { s ->
                // Asked when a new workout is opened after a break; a workout already running was planned before.
                if (s.isNew && !s.isRunning) s.copy(comeback = Comeback.gap(snapshot.sessions, today, comebacks)) else s
            }
            if (live) persistWhileRunning()
            if (existing != null) followStoredSummary(existing.id)
        }
    }

    /**
     * The summary screen changes a stored workout's duration and caption while its editor waits
     * underneath, so the editor follows them rather than saving what it read when it opened. A
     * duration chosen here wins: that is an edit of its own, not yet saved.
     */
    private fun followStoredSummary(id: String) {
        scope.launchAction {
            sessions.observeRawSessions()
                .map { list -> list.firstOrNull { it.id == id } }
                .map { it?.let { s -> s.durationMinutes to s.caption } }
                .distinctUntilChanged()
                .collect { stored ->
                    if (stored == null || finished) return@collect
                    update { s -> s.copy(durationMinutes = if (durationTouched) s.durationMinutes else stored.first, caption = stored.second) }
                }
        }
    }

    private fun fresh(ctx: Context): EditorState {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        return EditorState(
            loading = false, isNew = true, date = now.date, time = LocalTime(now.hour, now.minute),
            unit = ctx.unit, catalogue = ctx.snapshot.exercises.sortedBy { it.name }, recent = ctx.snapshot.trainedExercises.take(12),
            programDays = ctx.dayOptions, title = ctx.titles.logWorkout,
        )
    }

    /** A fresh editor pre-filled from a program day; a plain fresh one when the day no longer exists. */
    private fun planned(ctx: Context, ref: ProgramDayRef?): EditorState {
        val base = fresh(ctx)
        if (ref == null) return base
        val program = ctx.programs.firstOrNull { it.id == ref.programId }
        val day = program?.day(ref.dayId) ?: return base
        val plan = DayPlanner.plan(program, day, ctx.snapshot, ctx.unit, ctx.planOptions, easing = ctx.easing, comebacks = ctx.comebacks)
        return base.copy(
            programDay = ref, title = ctx.dayName(day),
            exercises = plan.exercises.map { pe ->
                ExerciseDraft(pe.exercise, pe.sets.map { ps ->
                    SetDraft(
                        weight = ps.weightKg?.let { Format.weightValue(it, ctx.unit) } ?: "",
                        reps = ps.reps?.toString() ?: "",
                        seconds = ps.seconds?.toString() ?: "",
                        isWarmup = ps.isWarmup,
                    )
                })
            },
            targets = plan.exercises.associate { it.exercise.id to PlanTarget(it.target, it.slot.lastSetAmrap) },
            reasons = plan.exercises.mapNotNull { pe -> pe.slot.reason?.let { pe.exercise.id to it } }.toMap(),
            cautions = ctx.cautions,
            hints = plan.exercises.mapNotNull { pe -> pe.hint?.let { pe.exercise.id to it } }.toMap(),
            notes = plan.exercises.mapNotNull { pe -> pe.slot.note?.let { pe.exercise.id to it } }.toMap(),
            seeded = plan.exercises.filter { it.seeded }.map { it.exercise.id }.toSet(),
            sources = plan.exercises.mapNotNull { pe -> pe.source?.let { pe.exercise.id to it } }.toMap(),
            tiers = plan.exercises.mapNotNull { pe -> pe.tier?.let { pe.exercise.id to it } }.toMap(),
        )
    }

    /**
     * The stored workout back in the editor. The plan's guidance (targets, hints, tiers) is recomputed
     * from the day; the sets, ticks, notes and the clock are exactly as they were left.
     */
    private fun restored(ctx: Context, stored: LiveSession): EditorState = planned(ctx, stored.program).copy(
        timed = true, programDay = stored.program, title = stored.title, startedAtMs = stored.startedAtMs, restTimer = stored.rest,
        exercises = stored.exercises.mapNotNull { le -> ctx.snapshot.exercisesById[le.exerciseId]?.let { ExerciseDraft(it, le.sets, le.note) } },
        seeded = stored.exercises.filter { it.seeded }.map { it.exerciseId }.toSet(),
        collapsedWarmups = stored.exercises.filter { it.warmupsCollapsed }.map { it.exerciseId }.toSet(),
    )

    /** Writes the running workout to the database shortly after every change, so a kill loses at most a moment's typing. */
    private fun persistWhileRunning() {
        persistJob = scope.launchAction {
            _state.map { it.toLive() }.distinctUntilChanged().collectLatest { snapshot ->
                if (snapshot == null) return@collectLatest
                delay(PERSIST_DELAY_MS)
                // A newer change waits for this write rather than racing it.
                withContext(NonCancellable) { liveSessions.save(snapshot) }
            }
        }
    }

    /** The PREV column's data for every exercise in the editor. */
    private fun EditorState.withPrevious(ctx: Context): EditorState =
        copy(previous = exercises.mapNotNull { e -> ctx.previousFor(e.exercise.id)?.let { e.exercise.id to it } }.toMap(), standing = ctx.standing)
            .withPreviousSources(ctx)

    /** Which past sessions each card's PREV column can choose between, for the day the workout counts towards. */
    private fun EditorState.withPreviousSources(ctx: Context): EditorState =
        copy(previousSources = exercises.mapNotNull { e -> ctx.previousSources(e.exercise.id, programDay)?.let { e.exercise.id to it } }.toMap())

    private fun EditorState.withPosition(ctx: Context): EditorState = copy(programPosition = ctx.positionFor(programDay))

    private fun update(f: (EditorState) -> EditorState) { _state.value = f(_state.value) }

    /**
     * An edit of the plan: exercises, sets, values, ticks and notes. A timed workout is read-only
     * until Start, so the plan can be looked over but not changed; the screen shows it all disabled.
     */
    private fun edit(f: (EditorState) -> EditorState) = update { s -> if (s.editable) f(s) else s }
    fun setDate(v: LocalDate) = update { it.copy(date = v) }
    fun setTime(v: LocalTime) = update { it.copy(time = v) }
    fun setDuration(v: Int?) {
        durationTouched = true
        update { it.copy(durationMinutes = v?.takeIf { m -> m > 0 }) }
    }

    /**
     * Starts the clock. A different workout still running is asked about first rather than silently
     * replaced; the one for this very day would have been resumed when the editor opened.
     */
    fun start() {
        val s = _state.value
        if (!s.timed || s.isRunning || s.conflict != null) return
        scope.launchAction {
            val running = liveSessions.load()
            if (running != null) update { it.copy(conflict = running) }
            else update { it.copy(startedAtMs = nowMs(), error = false) }
        }
    }

    fun addExercise(exercise: Exercise) = edit { s ->
        if (s.exercises.any { it.exercise.id == exercise.id }) s
        else {
            val previous = context?.previousFor(exercise.id)
            val sources = context?.previousSources(exercise.id, s.programDay)
            val ease = context?.freeEase(exercise)
            s.copy(
                exercises = s.exercises + ExerciseDraft(exercise, ease?.first ?: listOf(SetDraft())),
                hints = if (ease != null) s.hints + (exercise.id to ease.second) else s.hints,
                previous = if (previous != null) s.previous + (exercise.id to previous) else s.previous,
                previousSources = if (sources != null) s.previousSources + (exercise.id to sources) else s.previousSources,
            )
        }
    }

    fun addExercises(picked: List<Exercise>) = picked.forEach { addExercise(it) }

    /**
     * The answer to the offer after a break: [ease] to start the lifts lighter and climb back, or
     * not, to carry on as before. Either is stored so the offer is not made again. Easing re-plans
     * only the cards still as they were planned or added: what was typed or ticked stays.
     */
    fun answerComeback(ease: Boolean) {
        val ctx = context ?: return
        val gap = _state.value.comeback ?: return
        val answer = Comeback.Answer(gap.after, gap.days, Dates.today(), ease)
        val asPlanned = _state.value.programDay?.let { planned(ctx, it) }
        ctx.comebacks = Comeback.answering(ctx.comebacks, answer)
        ctx.easing = if (ease) answer else null
        update { s -> (if (ease) s.easedBackIn(ctx, asPlanned) else s).copy(comeback = null) }
        scope.launchAction { programs.answerComeback(answer) }
    }

    /**
     * [EditorState] with its untouched cards planned again now that the lifts ease (see
     * [answerComeback]); [asPlanned] is the plan as it was before, to tell untouched cards apart.
     */
    private fun EditorState.easedBackIn(ctx: Context, asPlanned: EditorState?): EditorState {
        val plan = programDay?.let { planned(ctx, it) }
        var hints = hints
        val exercises = exercises.map { draft ->
            val id = draft.exercise.id
            if (draft.sets.any { it.done }) return@map draft
            val planned = plan?.exercises?.firstOrNull { it.exercise.id == id }
            if (planned != null) {
                if (asPlanned?.exercises?.firstOrNull { it.exercise.id == id }?.sets != draft.sets) return@map draft
                hints = plan.hints[id]?.let { hints + (id to it) } ?: (hints - id)
                return@map draft.copy(sets = planned.sets)
            }
            // Outside the plan: only a card still as it was added, one empty set, is filled in.
            val ease = ctx.freeEase(draft.exercise)
            if (ease == null || draft.sets.any { it.hasValues }) return@map draft
            hints = hints + (id to ease.second)
            draft.copy(sets = ease.first)
        }
        return copy(exercises = exercises, hints = hints)
    }

    /** A custom exercise made from the picker's search box (the form stored it): listed so the picker can tick it. */
    fun exerciseMade(exercise: Exercise) = update { it.copy(catalogue = (it.catalogue + exercise).distinctBy { e -> e.id }.sortedBy { e -> e.name }) }

    /**
     * An exercise changed from its card's menu (the form or the "How it's logged" sheet stored it): its
     * card, the picker's list and the recent row take the new name, logging and muscles. The sets typed
     * so far stay, less any value the new logging has no cell for, which would otherwise be saved unseen.
     */
    fun exerciseEdited(exercise: Exercise) = update { s ->
        fun List<Exercise>.swapped() = map { if (it.id == exercise.id) exercise else it }
        s.copy(
            exercises = s.exercises.map { draft ->
                when {
                    draft.exercise.id != exercise.id -> draft
                    draft.exercise.modality == exercise.modality -> draft.copy(exercise = exercise)
                    else -> draft.copy(exercise = exercise, sets = draft.sets.map { it.shownAs(exercise.modality) })
                }
            },
            catalogue = s.catalogue.swapped().sortedBy { it.name },
            recent = s.recent.swapped(),
        )
    }

    fun removeExercise(index: Int) = edit { it.copy(exercises = it.exercises.filterIndexed { i, _ -> i != index }) }

    /** Swap the exercise of a card for another, keeping its sets, ticks and note (see [EditorState.replacing]). */
    fun replaceExercise(index: Int, exercise: Exercise) = edit { it.replacing(index, exercise, context?.previousFor(exercise.id)) }

    /** Move a card up (−1) or down (+1) the workout. */
    fun moveExercise(index: Int, delta: Int) = edit { it.moved(index, delta) }

    /** Tag the workout with a program day, or none for a free workout. */
    fun setProgramDay(ref: ProgramDayRef?) = update { s ->
        val tagged = s.copy(programDay = ref)
        context?.let { tagged.withPreviousSources(it).withPosition(it) } ?: tagged
    }

    /** Point a card's PREV column at its slot's last session, or with [latest] at the lift's last session from anywhere. */
    fun showLatestPrevious(index: Int, latest: Boolean) = update { s ->
        val id = s.exercises.getOrNull(index)?.exercise?.id ?: return@update s
        s.copy(previousLatest = if (latest) s.previousLatest + id else s.previousLatest - id)
    }

    /** Drop the weights borrowed from outside the slot's scheme; sets and reps stay as prescribed. Warm-ups built on those weights go too. */
    fun startBlank(index: Int) = edit { s ->
        s.copy(
            exercises = s.exercises.mapIndexed { i, e -> if (i != index) e else e.copy(sets = e.workSets.map { it.copy(weight = "") }) },
            seeded = s.seeded - s.exercises[index].exercise.id,
        )
    }

    fun toggleWarmups(index: Int) = update { s ->
        val id = s.exercises[index].exercise.id
        s.copy(collapsedWarmups = if (id in s.collapsedWarmups) s.collapsedWarmups - id else s.collapsedWarmups + id)
    }

    fun removeWarmups(index: Int) = edit { s ->
        s.copy(exercises = s.exercises.mapIndexed { i, e -> if (i != index) e else e.copy(sets = e.workSets) })
    }

    /**
     * Tick a set off, or un-tick it. Ticking starts the rest timer at the tier's short end (warm-ups get
     * the warm-up rest, exercises with no tier a default); un-ticking leaves the timer alone. An empty
     * set cannot be ticked: there is nothing to record. A timed workout ticks only once it has started.
     */
    fun toggleDone(exerciseIndex: Int, setIndex: Int) = edit { s ->
        val exercise = s.exercises[exerciseIndex]
        val set = exercise.sets[setIndex]
        if (!set.done && !set.hasValues) return@edit s
        val done = !set.done
        val seconds = WatchPlan.restSeconds(s.tiers[exercise.exercise.id], set.isWarmup)
        s.copy(
            exercises = s.exercises.mapIndexed { i, e ->
                if (i != exerciseIndex) e else e.copy(sets = e.sets.mapIndexed { j, d -> if (j == setIndex) d.copy(done = done) else d })
            },
            restTimer = if (done) RestTimer(exercise.exercise.id, nowMs() + seconds * 1000L, seconds) else s.restTimer,
        )
    }

    fun dismissRest() = update { it.copy(restTimer = null) }

    /**
     * "Skip rest" from the platform's notice. True when the workout runs in this editor, which then
     * drops the rest (and writes it out with the next persist); false when the running workout is
     * not this editor's, so the caller has to change it in the database instead.
     */
    fun skipRest(): Boolean {
        val s = _state.value
        if (!live || finished || !s.isRunning || s.conflict != null) return false
        dismissRest()
        return true
    }

    /**
     * A tick, an undo or a change to the rest from the Apple Watch (docs/watch.md). True when the
     * workout runs in this editor, which then carries it out exactly as the database path would
     * ([WatchPlan.apply]) and writes it out with the next persist; false when the running workout
     * is not this editor's, so the caller applies it to the database instead. A command that does
     * not fit (a set already ticked, a lift since removed) is taken and ignored.
     */
    fun applyWatch(command: WatchCommand): Boolean {
        val s = _state.value
        if (!live || finished || !s.isRunning || s.conflict != null) return false
        edit { current ->
            val session = current.toLive() ?: return@edit current
            val changed = WatchPlan.apply(session, command, nowMs()) { id, warmup -> WatchPlan.restSeconds(current.tiers[id], warmup) }
                ?: return@edit current
            current.copy(
                exercises = current.exercises.mapIndexed { i, e -> e.copy(sets = changed.exercises[i].sets) },
                restTimer = changed.rest,
            )
        }
        return true
    }
    fun setNote(index: Int, note: String) = edit { it.copy(exercises = it.exercises.mapIndexed { i, e -> if (i == index) e.copy(note = note) else e }) }

    /** Adds a work set like the last one (never a copy of a warm-up). */
    fun addSet(index: Int) = edit { s ->
        s.copy(exercises = s.exercises.mapIndexed { i, e ->
            if (i != index) e else e.copy(sets = e.sets + (e.workSets.lastOrNull()?.copy(done = false) ?: SetDraft()))
        })
    }

    /**
     * Adds a warm-up set after the exercise's last one (see [ExerciseDraft.addingWarmup]): how a free
     * workout, or a day the planner gave none, gets its warm-ups. Folded warm-ups unfold so the new row shows.
     */
    fun addWarmup(index: Int) = edit { s ->
        s.copy(
            exercises = s.exercises.mapIndexed { i, e -> if (i != index) e else e.addingWarmup() },
            collapsedWarmups = s.collapsedWarmups - s.exercises[index].exercise.id,
        )
    }

    /** Clearing every field of a ticked set un-ticks it: an empty set cannot count as done. */
    fun updateSet(exerciseIndex: Int, setIndex: Int, draft: SetDraft) = edit { s ->
        val next = if (draft.done && !draft.hasValues) draft.copy(done = false) else draft
        s.copy(exercises = s.exercises.mapIndexed { i, e ->
            if (i != exerciseIndex) e else e.copy(sets = e.sets.mapIndexed { j, d -> if (j == setIndex) next else d })
        })
    }

    fun removeSet(exerciseIndex: Int, setIndex: Int) = edit { s ->
        s.copy(exercises = s.exercises.mapIndexed { i, e ->
            if (i != exerciseIndex) e else e.copy(sets = e.sets.filterIndexed { j, _ -> j != setIndex })
        })
    }

    /**
     * Filled work sets that were ticked off, or every set when ticking was not used or the lifter asked
     * for them all (see [untickedWorkSets]). Null, with the error shown, when nothing is left.
     */
    private fun entries(s: EditorState, includeUnticked: Boolean): List<ExerciseEntry>? {
        val unticked = untickedWorkSets(s.exercises, s.unit)
        val entries = s.exercises.mapNotNull { draft ->
            val sets = draft.sets
                .filter { includeUnticked || unticked == 0 || it.isWarmup || it.done }
                .mapIndexedNotNull { i, d -> d.toSet(i, s.unit) }.mapIndexed { i, set -> set.copy(order = i) }
            if (sets.isEmpty()) null else ExerciseEntry(draft.exercise.id, sets, draft.note.ifBlank { null })
        }
        if (entries.isEmpty()) { update { it.copy(error = true) }; return null }
        return entries
    }

    /**
     * True when the lifter must first be asked about filled work sets that were never ticked: some
     * sets were ticked and others not, the answer is not in yet, and the question is not already up.
     */
    private fun askAboutUnticked(s: EditorState, includeUnticked: Boolean): Boolean {
        val unticked = untickedWorkSets(s.exercises, s.unit)
        if (unticked == 0 || includeUnticked || s.untickedOnSave != null) return false
        update { it.copy(untickedOnSave = unticked) }
        return true
    }

    /**
     * Save the workout. When some work sets were ticked off and others with values were not, the
     * lifter is asked first whether the unticked ones count (see [untickedWorkSets]); a workout where
     * nothing was ticked saves every set, as a log typed in after the fact would expect.
     */
    fun save(includeUnticked: Boolean = false) {
        val s = _state.value
        if (s.timed) return endSession(includeUnticked)
        // Both are set with the editor and only ever replaced through the choosers.
        val date = s.date ?: return
        val time = s.time ?: return
        if (askAboutUnticked(s, includeUnticked)) return
        val entries = entries(s, includeUnticked)
        update { it.copy(untickedOnSave = null) }
        if (entries == null) return
        val timestamp = LocalDateTime(date, time)
        val session = Session(
            id = s.id ?: timestamp.toString(),
            timestamp = timestamp,
            durationMinutes = s.durationMinutes?.takeIf { it > 0 },
            exercises = entries,
            source = Session.MANUAL,
            program = s.programDay,
            caption = s.caption,
        )
        scope.launchAction {
            // Ids are minute-precision timestamps; two workouts saved in the same minute must not replace each other.
            val id = s.id ?: uniqueId(timestamp.toString(), sessions.ids())
            sessions.upsert(session.copy(id = id))
            update { it.copy(saved = true, error = false) }
        }
    }

    /**
     * Ends the timed workout: the clock's minutes become the duration and its start the timestamp.
     * Unticked work sets are asked about as on save; past three hours the lifter is also asked whether
     * the timer was left running.
     */
    fun endSession(includeUnticked: Boolean = false) {
        val s = _state.value
        val started = s.startedAtMs ?: return
        if (askAboutUnticked(s, includeUnticked)) return
        val entries = entries(s, includeUnticked)
        update { it.copy(untickedOnSave = null) }
        if (entries == null) return
        includeUntickedOnEnd = includeUnticked
        val minutes = LiveSession.durationMinutes(nowMs() - started)
        if (LiveSession.isLong(nowMs() - started)) update { it.copy(longSessionMinutes = minutes, error = false) }
        else finish(minutes)
    }

    /** Leave the unticked sets in the editor and drop the save prompt. */
    fun dismissSavePrompt() = update { it.copy(untickedOnSave = null) }

    /** The answer to the long-session question: the duration to store. */
    fun confirmEnd(minutes: Int) { update { it.copy(longSessionMinutes = null) }; finish(minutes) }
    fun cancelEnd() = update { it.copy(longSessionMinutes = null) }

    private fun finish(minutes: Int) {
        val s = _state.value
        val started = s.startedAtMs ?: return
        val entries = entries(s, includeUntickedOnEnd) ?: return
        val startedAt = Instant.fromEpochMilliseconds(started).toLocalDateTime(TimeZone.currentSystemDefault())
        val timestamp = LocalDateTime(startedAt.date, LocalTime(startedAt.hour, startedAt.minute))
        finished = true
        scope.launchAction {
            // Runs to the end even if the screen is left meanwhile: a session must never be stored
            // with its live copy still around. Any write in flight lands first.
            withContext(NonCancellable) {
                persistJob?.cancelAndJoin()
                val id = uniqueId(timestamp.toString(), sessions.ids())
                sessions.upsert(Session(id, timestamp, minutes, entries, Session.MANUAL, s.programDay))
                liveSessions.clear()
                update { it.copy(endedId = id) }
            }
            update { it.copy(saved = true, error = false) }
        }
    }

    /** Throws the timed workout away. */
    fun discardLive() {
        finished = true
        scope.launchAction {
            withContext(NonCancellable) {
                persistJob?.cancelAndJoin()
                liveSessions.clear()
            }
            update { it.copy(saved = true) }
        }
    }

    /** Conflict dialog: go back to the workout that was already running. */
    fun resumeStored() {
        val ctx = context ?: return
        val stored = _state.value.conflict ?: return
        _state.value = restored(ctx, stored)
    }

    /** Conflict dialog: drop the running workout and start the one that was asked for. */
    fun discardStoredAndStart() {
        scope.launchAction {
            liveSessions.clear()
            update { it.copy(conflict = null, startedAtMs = nowMs()) }
        }
    }

    /** Conflict dialog dismissed: stay on this day, still not started, with the other workout untouched. */
    fun dismissConflict() = update { it.copy(conflict = null) }

    override fun onCleared() {
        // Leaving the screen keeps the workout running; make sure the last change reaches the database.
        val pending = persistJob
        val last = if (finished) null else _state.value.toLive()
        super.onCleared()
        if (last != null) flushScope.launch(reportingHandler(reporter)) { pending?.join(); liveSessions.save(last) }
    }

    companion object {
        const val PERSIST_DELAY_MS = 300L

        /** Outlives the screen: a write started as the editor leaves must not be cancelled with it. */
        private val flushScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        /**
         * Work sets with values that were not ticked off, when at least one work set was. Zero when
         * nothing was ticked: then ticking was not used and every set counts. Warm-ups never count here;
         * they are saved as entered either way, since nothing is analysed from them.
         */
        fun untickedWorkSets(exercises: List<ExerciseDraft>, unit: WeightUnit): Int {
            val work = exercises.flatMap { it.workSets }.filter { it.toSet(0, unit) != null }
            if (work.none { it.done }) return 0
            return work.count { !it.done }
        }

        fun uniqueId(base: String, taken: Set<String>): String {
            if (base !in taken) return base
            var n = 2
            while ("$base-$n" in taken) n++
            return "$base-$n"
        }
    }

    fun delete() {
        val id = _state.value.id ?: return
        scope.launchAction { sessions.deleteSession(id); update { it.copy(saved = true) } }
    }
}

/**
 * [onEnded] is called instead of [onDone] when a timed workout was ended and stored, with the id it
 * was stored under, so the session can hand over to its summary rather than simply closing.
 */
@Composable
internal fun SessionEditorScreen(
    sessionId: String?,
    programDay: ProgramDayRef? = null,
    live: Boolean = false,
    onDone: () -> Unit,
    onEnded: (String) -> Unit = { onDone() },
    onOpenSummary: (String) -> Unit = {},
) {
    val texts = rememberTexts()
    val model = rememberScreenModel(sessionId, programDay, live) { SessionEditorModel(sessionId, programDay, live, texts, inject(), inject(), inject(), inject(), inject(), inject()) }
    val state by model.state.collectAsState()
    val defaultNotes by model.defaultNotes.collectAsState()
    val palette = GainsColors.palette
    var pickerOpen by remember { mutableStateOf(false) }
    /** The exercise whose notes sheet is open: its default note and the notes of past workouts. */
    var notesTarget by remember { mutableStateOf<Exercise?>(null) }
    /** The exercise whose "Change exercise" picker is open: its index in the workout. */
    var replaceTarget by remember { mutableStateOf<Int?>(null) }
    /** Index of the exercise whose demo sheet is open. */
    var demoTarget by remember { mutableStateOf<Int?>(null) }
    /** The custom exercise whose form is open from its card's menu. */
    var editTarget by remember { mutableStateOf<Exercise?>(null) }
    /** The exercise whose "How it's logged" sheet is open. */
    var loggedAsTarget by remember { mutableStateOf<Exercise?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmDiscard by remember { mutableStateOf(false) }
    var dayPickerOpen by remember { mutableStateOf(false) }
    var datePickerOpen by remember { mutableStateOf(false) }
    var timePickerOpen by remember { mutableStateOf(false) }
    var durationPickerOpen by remember { mutableStateOf(false) }
    /** The set whose weight chooser is open: exercise index to set index. */
    var weightTarget by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    /** The isometric set whose hold chooser is open, the same way. */
    var holdTarget by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var guideOpen by remember { mutableStateOf(false) }
    val watch = LocalWatchPairing.current
    val watchStatus by watch.status.collectAsState()
    val watchNudge = rememberWatchNudge()
    /** The field the number pad types into, if one is focused. */
    val pad = remember { NumberPadState() }
    if (state.loading) return
    if (state.saved) {
        val ended = state.endedId
        if (ended != null) onEnded(ended) else onDone()
        return
    }
    val startedAt = state.startedAtMs

    Column(Modifier.fillMaxSize()) {
        val reduce = LocalReduceMotion.current
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp)) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(state.title, style = MaterialTheme.typography.headlineLarge)
                        if (state.programDays.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            val tag = state.programDayOption
                            Pill(tag?.label ?: stringResource(Res.string.not_part_of_a_program), if (tag != null) palette.volt else MaterialTheme.colorScheme.onSurfaceVariant, onClick = { dayPickerOpen = true })
                            // The same line as under Home's next day, so the two never disagree about where the lifter is.
                            if (tag != null) state.programPosition?.let {
                                Spacer(Modifier.height(12.dp))
                                Text(programPositionText(it), style = MaterialTheme.typography.labelSmall, color = palette.volt)
                            }
                        }
                    }
                    if (!state.isNew) TextButton(onClick = { confirmDelete = true }) { Text(stringResource(Res.string.delete), color = palette.coral) }
                }
                Spacer(Modifier.height(12.dp))
                when {
                    startedAt != null -> {
                        val started = Instant.fromEpochMilliseconds(startedAt).toLocalDateTime(TimeZone.currentSystemDefault())
                        Text(
                            stringResource(Res.string.started_at, clock(started.hour, started.minute)),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    state.timed -> Text(
                        stringResource(Res.string.look_over_the_plan),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    else -> WhenCard(
                        state.date, state.time, state.durationMinutes,
                        onDate = { datePickerOpen = true }, onTime = { timePickerOpen = true }, onDuration = { durationPickerOpen = true },
                        onSummary = state.id?.let { id -> { onOpenSummary(id) } },
                    )
                }
                // On a program day fitted to the lifter's cautions, the way to how to train with them.
                // One line that is also the link: what the day is adjusted for, then the tips, in the accent.
                if (state.programDay != null) cautionsSummary(state.cautions)?.let { careful ->
                    val tips = stringResource(Res.string.how_to_train_with_it)
                    Text(
                        androidx.compose.ui.text.buildAnnotatedString {
                            append("$careful · ")
                            pushStyle(androidx.compose.ui.text.SpanStyle(color = palette.volt)); append("$tips ›"); pop()
                        },
                        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).clickable { guideOpen = true }.padding(vertical = 12.dp),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                state.comeback?.let { gap ->
                    Spacer(Modifier.height(12.dp))
                    ComebackCard(gap, onEase = { model.answerComeback(true) }, onCarryOn = { model.answerComeback(false) })
                }
                // A timed workout is when the watch would help: offered once while it is paired without Gains on it.
                if (state.timed && watchStatus == WatchStatus.NOT_INSTALLED && watchNudge.shown) {
                    Spacer(Modifier.height(12.dp))
                    WatchNudgeCard(onOpenWatchApp = { watch.openWatchApp() }, onNotNow = watchNudge.dismiss)
                }
                SectionHeader(stringResource(Res.string.exercises_section), action = {
                    TextButton(onClick = { pickerOpen = true }, enabled = state.editable) { Text(stringResource(Res.string.plus_add_exercise), color = if (state.editable) palette.volt else disabledColor()) }
                })
                if (state.exercises.isEmpty()) {
                    Text(stringResource(Res.string.add_an_exercise_note, state.unit.label()), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            itemsIndexed(state.exercises, key = { _, e -> e.exercise.id }) { exerciseIndex, draft ->
                ExerciseCard(
                    exerciseIndex, draft, state.unit, model,
                    state.targets[draft.exercise.id], state.hints[draft.exercise.id], state.notes[draft.exercise.id],
                    reason = state.reasons[draft.exercise.id],
                    seeded = draft.exercise.id in state.seeded,
                    source = state.sources[draft.exercise.id],
                    tier = state.tiers[draft.exercise.id],
                    warmupsCollapsed = draft.exercise.id in state.collapsedWarmups,
                    previous = state.previousShown(draft.exercise.id),
                    previousSources = state.previousSources[draft.exercise.id],
                    previousLatest = draft.exercise.id in state.previousLatest,
                    standing = state.standing[draft.exercise.id],
                    editable = state.editable,
                    count = state.exercises.size,
                    onPickWeight = { setIndex -> weightTarget = exerciseIndex to setIndex },
                    onPickHold = { setIndex -> holdTarget = exerciseIndex to setIndex },
                    onChangeExercise = { replaceTarget = exerciseIndex },
                    onShowDemo = { demoTarget = exerciseIndex },
                    onEditExercise = { editTarget = draft.exercise },
                    onLoggedAs = { loggedAsTarget = draft.exercise },
                    defaultNote = defaultNotes[draft.exercise.id],
                    onShowNotes = { notesTarget = draft.exercise },
                    pad = pad,
                    // A moved card slides to its new place rather than jumping, so the eye can follow it.
                    modifier = Modifier.animateItem(),
                )
            }
            item {
                AnimatedVisibility(state.error, enter = if (reduce) EnterTransition.None else fadeIn(tween(Motion.STANDARD)), exit = if (reduce) ExitTransition.None else fadeOut(tween(Motion.EXIT))) {
                    Text(stringResource(Res.string.add_at_least_one_exercise), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 8.dp))
                }
                Spacer(Modifier.height(12.dp))
                when {
                    startedAt != null -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SecondaryButton(stringResource(Res.string.discard), { confirmDiscard = true }, Modifier.weight(1f))
                        PrimaryButton(stringResource(Res.string.end_session), { model.endSession() }, Modifier.weight(1f))
                    }
                    // Not started: Start stays pinned above the list, so nothing is needed down here.
                    state.timed -> {}
                    else -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SecondaryButton(stringResource(Res.string.cancel), onDone, Modifier.weight(1f))
                        PrimaryButton(if (state.isNew) stringResource(Res.string.save_workout) else stringResource(Res.string.save_changes), { model.save() }, Modifier.weight(1f))
                    }
                }
            }
        }
        // Pinned under the list however far it is scrolled, where the thumb rests: Start until the clock
        // runs, then the clock with Skip and End. Start is the moment the plan comes alive, so the one
        // card hands over to the other.
        val header = when {
            startedAt != null -> EditorHeader.CLOCK
            state.timed -> EditorHeader.READY
            else -> EditorHeader.NONE
        }
        AnimatedContent(header, transitionSpec = { fadeThrough(reduce) }, label = "editor-header") { shown ->
            when (shown) {
                EditorHeader.CLOCK -> state.startedAtMs?.let { SessionClock(it, state.restTimer, onSkipRest = model::dismissRest, onEnd = model::endSession) }
                EditorHeader.READY -> ReadyCard(state.exercises, state.programDay?.let { estimateMinutes(state.exercises) }, onStart = model::start)
                EditorHeader.NONE -> {}
            }
        }
        // Under the clock, so the rest stays in sight while the reps go in; the frame folds the tabs away for it.
        NumberPad(pad)
    }

    if (pickerOpen) ExercisePickerSheet(
        catalogue = state.catalogue,
        recent = state.recent,
        alreadyAdded = state.exercises.map { it.exercise.id }.toSet(),
        onAdd = model::addExercises,
        onCreated = model::exerciseMade,
        onDismiss = { pickerOpen = false },
    )
    replaceTarget?.let { index ->
        // The same picker, single-select: the tapped exercise takes the card over and its sets stay as typed.
        val current = state.exercises.getOrNull(index)
        if (current == null) replaceTarget = null
        else ExercisePickerSheet(
            catalogue = state.catalogue,
            recent = state.recent,
            alreadyAdded = state.exercises.map { it.exercise.id }.toSet(),
            onAdd = { picked -> picked.firstOrNull()?.let { model.replaceExercise(index, it) } },
            onCreated = model::exerciseMade,
            onDismiss = { replaceTarget = null },
            single = true,
            title = stringResource(Res.string.replace_named, current.exercise.displayName()),
        )
    }
    notesTarget?.let { exercise ->
        ExerciseNotesSheet(
            exercise, defaultNotes[exercise.id].orEmpty(), remember(exercise.id) { model.pastNotes(exercise.id) },
            onSaveDefault = { model.setDefaultNote(exercise.id, it) },
            onDismiss = { notesTarget = null },
        )
    }
    demoTarget?.let { index ->
        val draft = state.exercises.getOrNull(index)
        if (draft == null) demoTarget = null
        else ExerciseDemoSheet(draft.exercise, onDismiss = { demoTarget = null })
    }
    loggedAsTarget?.let { exercise ->
        LoggedAsSheet(exercise, onSaved = { model.exerciseEdited(it) }, onDismiss = { loggedAsTarget = null })
    }
    editTarget?.let { exercise ->
        ExerciseDialog(
            onDismiss = { editTarget = null },
            onSaved = { editTarget = null; model.exerciseEdited(it) },
            editing = exercise,
        )
    }
    if (dayPickerOpen) ProgramDayDialog(
        options = state.programDays,
        selected = state.programDay,
        onSelect = { model.setProgramDay(it); dayPickerOpen = false },
        onDismiss = { dayPickerOpen = false },
    )
    if (datePickerOpen) state.date?.let { DatePickerSheet(it, onPick = model::setDate, onDismiss = { datePickerOpen = false }) }
    if (timePickerOpen) state.time?.let { TimePickerSheet(it, onPick = model::setTime, onDismiss = { timePickerOpen = false }) }
    if (durationPickerOpen) DurationPickerSheet(state.durationMinutes, onPick = model::setDuration, onDismiss = { durationPickerOpen = false })
    weightTarget?.let { (exerciseIndex, setIndex) ->
        val draft = state.exercises.getOrNull(exerciseIndex)
        val set = draft?.sets?.getOrNull(setIndex)
        if (draft != null && set != null) WeightPickerSheet(
            value = set.weight, unit = state.unit, title = draft.exercise.displayName(),
            subtitle = (if (set.isWarmup) stringResource(Res.string.warm_up_n, draft.labels[setIndex].trimStart('W')) else stringResource(Res.string.set_n, draft.labels[setIndex])) + if (draft.exercise.isDumbbell) stringResource(Res.string.per_dumbbell_suffix) else "",
            onPick = { model.updateSet(exerciseIndex, setIndex, set.copy(weight = it)) },
            onDismiss = { weightTarget = null },
        )
    }
    holdTarget?.let { (exerciseIndex, setIndex) ->
        val draft = state.exercises.getOrNull(exerciseIndex)
        val set = draft?.sets?.getOrNull(setIndex)
        if (draft != null && set != null) {
            val subtitle = if (set.isWarmup) stringResource(Res.string.warm_up_n, draft.labels[setIndex].trimStart('W')) else stringResource(Res.string.set_n, draft.labels[setIndex])
            val onPick = { seconds: String -> model.updateSet(exerciseIndex, setIndex, set.copy(seconds = seconds)) }
            // A cardio set's time can run past an hour, so it takes an hours wheel as well.
            if (draft.exercise.modality == Modality.CARDIO) CardioTimePickerSheet(set.seconds, draft.exercise.displayName(), subtitle, onPick, onDismiss = { holdTarget = null })
            else HoldPickerSheet(set.seconds, draft.exercise.displayName(), subtitle, onPick, onDismiss = { holdTarget = null })
        }
    }
    if (guideOpen) CautionGuideDialog(state.cautions) { guideOpen = false }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            shape = MaterialTheme.shapes.large,
            title = { Text(stringResource(Res.string.delete_this_workout)) },
            text = { Text(stringResource(Res.string.delete_this_workout_body)) },
            confirmButton = { PrimaryButton(stringResource(Res.string.delete), onClick = { model.delete(); confirmDelete = false }) },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(Res.string.cancel)) } },
        )
    }
    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            shape = MaterialTheme.shapes.large,
            title = { Text(stringResource(Res.string.discard_this_workout)) },
            text = { Text(stringResource(Res.string.discard_this_workout_body)) },
            confirmButton = { PrimaryButton(stringResource(Res.string.discard), onClick = { model.discardLive(); confirmDiscard = false }) },
            dismissButton = { TextButton(onClick = { confirmDiscard = false }) { Text(stringResource(Res.string.keep_going)) } },
        )
    }
    state.untickedOnSave?.let { count ->
        // Liftoff drops unfinished sets on finish; here the lifter chooses, since a set may have been done and just not ticked.
        AlertDialog(
            onDismissRequest = model::dismissSavePrompt,
            shape = MaterialTheme.shapes.large,
            title = { Text(pluralStringResource(Res.plurals.sets_not_ticked, count, count)) },
            text = { Text(pluralStringResource(Res.plurals.leave_out_or_save, count, count)) },
            confirmButton = { PrimaryButton(stringResource(Res.string.leave_out), onClick = { model.save(includeUnticked = false) }) },
            dismissButton = { TextButton(onClick = { model.save(includeUnticked = true) }) { Text(stringResource(Res.string.save_all), color = palette.volt) } },
        )
    }
    state.conflict?.let { running ->
        val elapsed = LiveSession.durationMinutes(running.elapsedMs(nowMs()))
        AlertDialog(
            onDismissRequest = model::dismissConflict,
            shape = MaterialTheme.shapes.large,
            title = { Text(stringResource(Res.string.workout_in_progress)) },
            text = { Text(stringResource(Res.string.conflict_body, running.title, minutesText(elapsed), state.title)) },
            confirmButton = { PrimaryButton(stringResource(Res.string.resume_named, running.title), onClick = model::resumeStored) },
            dismissButton = { TextButton(onClick = model::discardStoredAndStart) { Text(stringResource(Res.string.discard_and_start, state.title), color = palette.coral) } },
        )
    }
    state.longSessionMinutes?.let { timed -> LongSessionDialog(timed, onConfirm = model::confirmEnd, onCancel = model::cancelEnd) }
}

/** What is pinned above the workout: nothing for a logged one, Start before a timed one runs, then its clock. */
private enum class EditorHeader { NONE, READY, CLOCK }

/** "18:05" */
private fun clock(hour: Int, minute: Int) = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

/** "Today", "Yesterday", otherwise "Wed 17 Sep", with the year once it is not this one. */
@Composable
private fun dateLabel(date: LocalDate): String {
    val today = Dates.today()
    return when (Dates.daysBetween(date, today)) {
        0 -> stringResource(Res.string.today)
        1 -> stringResource(Res.string.yesterday)
        else -> dateWithWeekday(date, today)
    }
}

/**
 * When a logged workout was and how long it took, as three rows that open a chooser each: a
 * calendar for the date, wheels for the time and the duration. Nothing is typed.
 */
@Composable
private fun WhenCard(
    date: LocalDate?,
    time: LocalTime?,
    durationMinutes: Int?,
    onDate: () -> Unit,
    onTime: () -> Unit,
    onDuration: () -> Unit,
    /** Set for a workout that is already stored: its summary, with the muscles it trained and its photo. */
    onSummary: (() -> Unit)? = null,
) {
    val hairline = MaterialTheme.colorScheme.outlineVariant
    GainsCard(Modifier.fillMaxWidth(), contentPadding = Dp16.Tight) {
        ChooserRow(stringResource(Res.string.date), date?.let { dateLabel(it) } ?: "", onClick = onDate)
        HorizontalDivider(color = hairline)
        ChooserRow(stringResource(Res.string.time), time?.let { clock(it.hour, it.minute) } ?: "", onClick = onTime)
        HorizontalDivider(color = hairline)
        ChooserRow(stringResource(Res.string.duration), durationMinutes?.let { minutesText(it) } ?: stringResource(Res.string.not_timed), onClick = onDuration, muted = durationMinutes == null)
        if (onSummary != null) {
            HorizontalDivider(color = hairline)
            ChooserRow(stringResource(Res.string.summary), stringResource(Res.string.summary_row), onClick = onSummary, muted = true)
        }
    }
}

/**
 * The timer ran past three hours, which usually means it was left running. The measured time is
 * offered as the duration and can be turned to something else before the session is stored.
 */
@Composable
private fun LongSessionDialog(timedMinutes: Int, onConfirm: (Int) -> Unit, onCancel: () -> Unit) {
    var minutes by remember(timedMinutes) { mutableStateOf(timedMinutes) }
    AlertDialog(
        onDismissRequest = onCancel,
        shape = MaterialTheme.shapes.large,
        title = { Text(stringResource(Res.string.long_session)) },
        text = {
            Column {
                Text(stringResource(Res.string.long_session_body, minutesText(timedMinutes)))
                Spacer(Modifier.height(12.dp))
                // The dialog's own surface, so the wheel's ends fade into it.
                DurationWheels(minutes, onChange = { minutes = it }, fadeColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                Spacer(Modifier.height(8.dp))
                Text(
                    when {
                        minutes <= 0 -> stringResource(Res.string.turn_the_wheels)
                        minutes == timedMinutes -> stringResource(Res.string.kept_as_timed)
                        else -> stringResource(Res.string.stored_as, minutesText(minutes))
                    },
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = { PrimaryButton(stringResource(Res.string.save_session), onClick = { onConfirm(minutes) }, enabled = minutes > 0) },
        dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(Res.string.back_to_workout)) } },
    )
}

/**
 * Pinned under a timed workout that has not started, above the tabs: what is planned, and the one
 * button that starts the clock. It sits where the clock will, so the card simply changes over on Start.
 */
/** About how long the planned sets take, from what is on the screen now: see [DayEstimate]. */
private fun estimateMinutes(exercises: List<ExerciseDraft>): Int = DayEstimate.minutes(
    ProgramDay("", "", exercises.map { e ->
        ExerciseSlot(e.exercise.id, e.workSets.size, RepTarget.Fixed(e.workSets.firstOrNull()?.reps?.toIntOrNull() ?: 10))
    }),
)

@Composable
private fun ReadyCard(exercises: List<ExerciseDraft>, minutes: Int?, onStart: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val workSets = exercises.sumOf { it.workSets.size }
    GainsCard(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp), contentPadding = Dp16.None) {
        Row(Modifier.fillMaxWidth().padding(BarPadding), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                // "Ready · 21 sets · about 45 min" over "7 exercises": the headline stays one short line in every language.
                Text(
                    listOfNotNull(stringResource(Res.string.ready), setsText(workSets).takeIf { exercises.isNotEmpty() }, minutes?.let { stringResource(Res.string.about_minutes, it) }).joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall, color = muted, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Text(
                    if (exercises.isEmpty()) stringResource(Res.string.nothing_planned_yet) else exercisesText(exercises.size),
                    style = MaterialTheme.typography.headlineSmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            val startDescription = stringResource(Res.string.start_workout)
            PrimaryButton(stringResource(Res.string.start), onStart, Modifier.semantics { contentDescription = startDescription }, compact = true)
        }
    }
}

/** The Ready card's and the clock's padding: one row, as low as the compact button in it allows. */
private val BarPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)

/**
 * Pinned under the workout, in reach of the thumb: total time since the session started and the rest left on the current
 * countdown, both against the wall clock so backgrounding and relaunches change nothing.
 */
@Composable
private fun SessionClock(startedAtMs: Long, rest: RestTimer?, onSkipRest: () -> Unit, onEnd: () -> Unit) {
    val palette = GainsColors.palette
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    var now by remember { mutableStateOf(nowMs()) }
    LaunchedEffect(Unit) { while (true) { delay(500); now = nowMs() } }
    val remaining = rest?.remainingSeconds(now)
    val reduce = LocalReduceMotion.current
    // The rest's colour eases in and out with it; its end gives one beat, for a lifter looking away between sets.
    val restColor by animateColorAsState(
        when { remaining == null -> muted; remaining > 0 -> palette.cyan; else -> palette.volt },
        Motion.standard(), label = "rest",
    )
    val over = remaining != null && remaining <= 0
    val beat = remember { Animatable(1f) }
    val popSpec = Motion.pop<Float>()
    LaunchedEffect(over) {
        if (over && !reduce) { beat.snapTo(1.18f); beat.animateTo(1f, popSpec) }
    }
    // How much of the rest is left, running down between the clock's ticks. The only thing here
    // that moves on its own, because it is the thing being waited for.
    val running = rest != null && remaining != null && remaining > 0
    val left = if (rest != null && running) rest.fractionLeft(now) else 0f
    val bar = remember(rest) { Animatable(left) }
    LaunchedEffect(rest, now) {
        if (rest == null || !running) { bar.snapTo(0f); return@LaunchedEffect }
        // Glide to where it will be at the next tick, so the bar moves smoothly rather than in steps.
        val next = rest.fractionLeft(now + 500)
        if (reduce) bar.snapTo(left) else { bar.snapTo(left); bar.animateTo(next, tween(500, easing = LinearEasing)) }
    }
    GainsCard(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp), contentPadding = Dp16.None) {
        Box(Modifier.fillMaxWidth()) {
            // One row, as low as a label over a figure allows, so the workout keeps the screen.
            Row(Modifier.fillMaxWidth().padding(BarPadding), verticalAlignment = Alignment.CenterVertically) {
                ClockFigure(stringResource(Res.string.total), Format.clock((now - startedAtMs) / 1000), MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                ClockFigure(
                    stringResource(Res.string.rest),
                    when {
                        remaining == null -> "–"
                        remaining > 0 -> Format.clock(remaining.toLong())
                        else -> stringResource(Res.string.done)
                    },
                    restColor, Modifier.weight(1f), Modifier.scale(beat.value),
                )
                AnimatedVisibility(
                    remaining != null,
                    enter = if (reduce) EnterTransition.None else fadeIn(tween(Motion.STANDARD)),
                    exit = if (reduce) ExitTransition.None else fadeOut(tween(Motion.EXIT)),
                ) {
                    val description = if (remaining == null || remaining > 0) stringResource(Res.string.skip_rest) else stringResource(Res.string.ok)
                    Box(
                        Modifier.size(44.dp).clip(MaterialTheme.shapes.small).clickable(onClick = onSkipRest)
                            .semantics { role = Role.Button; contentDescription = description },
                        contentAlignment = Alignment.Center,
                    ) { Icon(if (remaining == null || remaining > 0) Icons.Default.Close else Icons.Default.Check, null, tint = muted, modifier = Modifier.size(20.dp)) }
                }
                Spacer(Modifier.width(8.dp))
                PrimaryButton(stringResource(Res.string.end), onEnd, compact = true)
            }
            // Along the card's foot and only while a rest runs, so it costs the card no height.
            if (running) {
                Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(3.dp).background(MaterialTheme.colorScheme.surfaceContainerHighest)) {
                    Box(Modifier.fillMaxWidth(bar.value).height(3.dp).background(palette.cyan))
                }
            }
        }
    }
}

/**
 * A small label over its figure, the pair no taller than the button beside it. The figure steps its size down rather
 * than cut off when a long time or a long word meets a narrow phone.
 */
@Composable
private fun ClockFigure(label: String, value: String, color: Color, modifier: Modifier = Modifier, figureModifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.displaySmall.copy(color = color)
    Column(modifier.padding(end = 8.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        // The digits drawn centred in a box the height of their own cap, not of the font's whole line: the line's room
        // above and below them is what made the clock tall. The box keeps its height when the figure steps down.
        Box(Modifier.height(FigureHeight), contentAlignment = Alignment.CenterStart) {
            BasicText(
                value, Modifier.wrapContentHeight(unbounded = true).then(figureModifier), style = style, maxLines = 1, softWrap = false,
                overflow = TextOverflow.Clip,
                autoSize = TextAutoSize.StepBased(minFontSize = style.fontSize * 0.55f, maxFontSize = style.fontSize, stepSize = 1.sp),
            )
        }
    }
}

/** A 32 sp figure's digits, with a little air. */
private val FigureHeight = 28.dp

/** The share of the rest still to go at [atMs], 1 at its start and 0 once it is over. */
private fun RestTimer.fractionLeft(atMs: Long): Float =
    ((endsAtMs - atMs).coerceAtLeast(0L).toFloat() / (totalSeconds * 1000f).coerceAtLeast(1f)).coerceIn(0f, 1f)

/**
 * Which program day the workout counts towards. Tagging a free workout with a day makes it part of
 * that day's progression; "None" turns a program workout into a free one.
 */
@Composable
private fun ProgramDayDialog(options: List<ProgramDayOption>, selected: ProgramDayRef?, onSelect: (ProgramDayRef?) -> Unit, onDismiss: () -> Unit) {
    val palette = GainsColors.palette
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        title = { Text(stringResource(Res.string.program_day)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    stringResource(Res.string.program_day_note),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                DayChoice(stringResource(Res.string.none_free_workout), selected == null, palette.volt) { onSelect(null) }
                for ((programName, days) in options.groupBy { it.programName }) {
                    Spacer(Modifier.height(8.dp))
                    Text(programName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    for (day in days) DayChoice(day.dayName, day.ref == selected, palette.volt) { onSelect(day.ref) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.close)) } },
    )
}

@Composable
private fun DayChoice(label: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = if (selected) accent else MaterialTheme.colorScheme.onSurface)
        if (selected) Icon(Icons.Default.Check, null, tint = accent, modifier = Modifier.size(18.dp))
    }
}

/**
 * The offer after a break of [gap]'s days: ease back in, or carry on as before. Answered once; the
 * plan below changes in place when the lifts ease. The two answers wrap onto two lines where they
 * do not fit side by side (Russian at 390 dp).
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun ComebackCard(gap: Comeback.Gap, onEase: () -> Unit, onCarryOn: () -> Unit) {
    GainsCard(Modifier.fillMaxWidth()) {
        Text(stringResource(Res.string.comeback_title, daysText(gap.days)), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(stringResource(Res.string.comeback_body), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            SecondaryButton(stringResource(Res.string.ease_back_in), onEase, compact = true)
            TextButton(onClick = onCarryOn) { Text(stringResource(Res.string.pick_up_where_left_off), color = GainsColors.palette.volt, maxLines = 1) }
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun ExerciseCard(
    exerciseIndex: Int, draft: ExerciseDraft, unit: WeightUnit, model: SessionEditorModel,
    target: PlanTarget? = null, hint: Progression.Hint? = null, programNote: String? = null, seeded: Boolean = false,
    /** Why the program day has this exercise as it does: a focus added it, a caution swapped it in or asks for care. */
    reason: SlotReason? = null,
    source: Progression.Source? = null, tier: Gzclp.Tier? = null, warmupsCollapsed: Boolean = false,
    /** The exercise's last session, whose sets fill the PREV column row by row. */
    previous: ExerciseEntry? = null,
    /** The sessions a program card's PREV column can choose between; null when there is no choice to show. */
    previousSources: PreviousSources? = null,
    /** The PREV column reads [PreviousSources.latest] rather than the slot's own last session. */
    previousLatest: Boolean = false,
    /** The exercise's standing records, for the star on a ticked set that beats one. Null when it has none. */
    standing: Map<RecordKind, RecordHolder>? = null,
    /** False while a timed workout has not started: every control of the plan waits for Start, shown disabled. */
    editable: Boolean = true,
    /** How many exercises the workout has, so the menu knows whether the card can move up or down. */
    count: Int = exerciseIndex + 1,
    onPickWeight: (setIndex: Int) -> Unit,
    /** Opens the wheels for an isometric set's hold or a cardio set's time. */
    onPickHold: (setIndex: Int) -> Unit = {},
    onChangeExercise: () -> Unit = {},
    onShowDemo: () -> Unit = {},
    /** Opens the form for the card's exercise; only the lifter's own exercises offer it. */
    onEditExercise: () -> Unit = {},
    /** Opens "How it's logged" for the card's exercise, built-in or not. */
    onLoggedAs: () -> Unit = {},
    /** The exercise's default note, shown in the note line while this workout's note is empty. */
    defaultNote: String? = null,
    /** Opens the exercise's notes: its default note and what was written in past workouts. */
    onShowNotes: () -> Unit = {},
    /** The workout's number pad, which types the reps and distance in place of the system keyboard. */
    pad: NumberPadState = remember { NumberPadState() },
    modifier: Modifier = Modifier,
) {
    val palette = GainsColors.palette
    val modality = draft.exercise.modality
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val reduce = LocalReduceMotion.current
    val warmups = draft.warmups
    val labels = draft.labels
    val previousSets = draft.previousSets(previous)
    val unitLabels = unitLabels()
    // A cardio set's distance and time go on two lines: "1.3 km · 5:00" doesn't fit the column on one.
    val previousLabels = previousSets.map { set -> set?.let { PreviousSets.label(it, modality, unit, unitLabels, separator = "\n") } }
    val name = draft.exercise.displayName()
    // A ticked work set that beats one of the lift's standing records takes a trophy in place of its
    // number the moment it is ticked, as Hevy stamps a medal on the set; the card's head says so too.
    val records = draft.sets.mapIndexed { i, set ->
        set.done && !set.isWarmup && standing != null && set.toSet(i, unit)?.let { Records.beats(it, modality, standing) } == true
    }
    val workSets = draft.workSets
    val workDone = workSets.count { it.done }
    val allDone = workSets.isNotEmpty() && workDone == workSets.size
    /** Folded to its head, for a lift that is finished or not reached yet; kept per lift while the screen lives. */
    var expanded by rememberSaveable(draft.exercise.id) { mutableStateOf(true) }
    GainsCard(modifier.fillMaxWidth().padding(bottom = 12.dp), contentPadding = Dp16.Tight) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ExerciseTile(draft.exercise, name, onClick = onShowDemo)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                // A FlowRow: "3 sets of 8–12" and "For your glutes" wrap whole rather than squeeze.
                androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Every work set ticked: the lift is done, said at its head so a folded card still shows it.
                    AnimatedVisibility(allDone, enter = popIn(reduce, from = 0.6f), exit = if (reduce) ExitTransition.None else fadeOut(tween(Motion.EXIT))) {
                        Pill(stringResource(Res.string.done), palette.progress, filled = true, icon = { Icon(Icons.Default.Check, null, tint = it, modifier = Modifier.size(14.dp)) })
                    }
                    AnimatedVisibility(records.any { it }, enter = popIn(reduce, from = 0.6f), exit = if (reduce) ExitTransition.None else fadeOut(tween(Motion.EXIT))) {
                        Pill(stringResource(Res.string.exercise_record), palette.progress, icon = { TrophyIcon(size = 14.dp, color = it) })
                    }
                    if (target != null) Pill(setsText(target.target, target.lastSetAmrap, modality == Modality.ISOMETRIC), palette.volt)
                    if (reason is SlotReason.Focus) Tag(reason.area.forYour())
                    // How a lift is logged is said only when it is not the usual weight and reps, as in the picker.
                    if (modality != Modality.WEIGHTED) Tag(modality.label())
                    if (draft.exercise.isDumbbell) Tag(stringResource(Res.string.per_dumbbell))
                }
            }
            ExerciseMenu(
                name = name, enabled = editable,
                canMoveUp = exerciseIndex > 0, canMoveDown = exerciseIndex < count - 1,
                onDemo = onShowDemo,
                onEdit = if (draft.exercise.isBuiltIn) null else onEditExercise,
                onLoggedAs = onLoggedAs,
                onChange = onChangeExercise,
                onAddWarmup = { model.addWarmup(exerciseIndex) },
                onMoveUp = { model.moveExercise(exerciseIndex, -1) },
                onMoveDown = { model.moveExercise(exerciseIndex, 1) },
                onRemove = { model.removeExercise(exerciseIndex) },
            )
            CardIconButton(
                if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                stringResource(if (expanded) Res.string.hide_sets else Res.string.show_sets), muted,
            ) { expanded = !expanded }
        }
        if (!expanded && workSets.isNotEmpty() && !allDone) {
            Spacer(Modifier.height(8.dp))
            Text(stringResource(Res.string.sets_done_of, workDone, workSets.size), style = MaterialTheme.typography.bodySmall, color = muted)
        }
        AnimatedVisibility(
            expanded,
            enter = if (reduce) EnterTransition.None else fadeIn(tween(Motion.STANDARD)) + androidx.compose.animation.expandVertically(tween(Motion.STANDARD)),
            exit = if (reduce) ExitTransition.None else fadeOut(tween(Motion.EXIT)) + androidx.compose.animation.shrinkVertically(tween(Motion.EXIT)),
        ) {
          Column {
            // Why it is here and how to do it with the lifter's cautions in mind: the swap, then the cue.
            val why = when (reason) {
                is SlotReason.Focus -> reason.careful?.cue(draft.exercise.id)
                else -> slotReasonText(reason, draft.exercise.id, emptyMap(), cue = true)
            }
            if (why != null) {
                Spacer(Modifier.height(8.dp))
                Text(why, style = MaterialTheme.typography.bodySmall)
            }
            if (hint != null) {
                Spacer(Modifier.height(8.dp))
                Text(hintText(hint, unit), style = MaterialTheme.typography.bodySmall, color = palette.volt)
            }
            // A planned lift never done before: nothing to go on, so say how to choose the weight.
            if (target != null && hint == null && previous == null && modality == Modality.WEIGHTED) {
                Spacer(Modifier.height(8.dp))
                Text(stringResource(Res.string.first_time_weight), style = MaterialTheme.typography.bodySmall, color = muted)
            }
            if (seeded) {
                // The weights came from a session that never attempted this scheme: one tap declines them.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        when (source) {
                            Progression.Source.DIFFERENT_SCHEME -> stringResource(Res.string.weights_from_other_scheme)
                            else -> stringResource(Res.string.weights_from_free_sessions)
                        },
                        Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = muted,
                    )
                    TextButton(onClick = { model.startBlank(exerciseIndex) }, enabled = editable) { Text(stringResource(Res.string.start_blank), color = if (editable) palette.volt else disabledColor()) }
                }
            }
            if (programNote != null) {
                Spacer(Modifier.height(4.dp))
                Text(slotNoteText(programNote), style = MaterialTheme.typography.bodySmall, color = muted)
            }
            if (tier != null) {
                Text(
                    restLineText(restRangeText(tier.restSeconds), if (warmups.isNotEmpty()) warmupRestText() else null),
                    style = MaterialTheme.typography.bodySmall, color = muted,
                )
            }
            NoteLine(draft.note, defaultNote, editable, onShowNotes) { model.setNote(exerciseIndex, it) }
            if (previousSources != null) {
                PreviousSourceRow(previousSources, previousLatest) { model.showLatestPrevious(exerciseIndex, it) }
                Spacer(Modifier.height(8.dp))
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = ROW_PADDING), horizontalArrangement = Arrangement.spacedBy(CELL_GAP), verticalAlignment = Alignment.CenterVertically) {
                Header(stringResource(Res.string.column_set), Modifier.width(LABEL_WIDTH))
                Header(stringResource(Res.string.column_prev), Modifier.width(PREVIOUS_WIDTH))
                when (modality) {
                    Modality.WEIGHTED, Modality.BODYWEIGHT -> { Header(unit.label()); Header(stringResource(Res.string.column_reps)) }
                    Modality.ISOMETRIC -> { Header(stringResource(Res.string.column_time)); Header(unit.label()) }
                    Modality.CARDIO -> { Header(stringResource(Res.string.column_km)); Header(stringResource(Res.string.column_time)) }
                }
                // Room for the check on each row, so the column heads sit over the cells.
                Spacer(Modifier.width(CHECK_HIT))
            }
            if (warmups.isNotEmpty()) {
                // Warm-ups are numbered W1, W2… and drawn muted, so the work sets stay 1–5 and read as the workout.
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Tag(stringResource(Res.string.warm_up))
                    Spacer(Modifier.width(8.dp))
                    Text(if (warmupsCollapsed) stringResource(Res.string.n_hidden, warmups.size) else setsText(warmups.size), Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = muted)
                    // Icons rather than words, so the row stays one line: add one more, fold or unfold, remove them all.
                    CardIconButton(Icons.Default.Add, stringResource(Res.string.add_warm_up), muted, editable) { model.addWarmup(exerciseIndex) }
                    CardIconButton(
                        if (warmupsCollapsed) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                        if (warmupsCollapsed) stringResource(Res.string.show_warm_ups) else stringResource(Res.string.hide_warm_ups), muted,
                    ) { model.toggleWarmups(exerciseIndex) }
                    CardIconButton(Icons.Default.Delete, stringResource(Res.string.remove_warm_ups), muted, editable) { model.removeWarmups(exerciseIndex) }
                }
            }
            // The pad's Next walks the card's typed cells in reading order, row by row, past folded warm-ups;
            // from the last one it reads Done and puts the pad away.
            val typedOrder = draft.sets.indices.filter { !(draft.sets[it].isWarmup && warmupsCollapsed) }
                .flatMap { i -> typedFields(modality).map { i to it } }
            val requesters = remember { mutableMapOf<Pair<Int, TypedField>, FocusRequester>() }
            fun requester(setIndex: Int, field: TypedField) = requesters.getOrPut(setIndex to field) { FocusRequester() }
            fun nextAfter(setIndex: Int, field: TypedField): (() -> Unit)? {
                val next = typedOrder.getOrNull(typedOrder.indexOf(setIndex to field) + 1) ?: return null
                return { requester(next.first, next.second).requestFocus() }
            }
            for ((setIndex, set) in draft.sets.withIndex()) {
                val label = labels[setIndex]
                if (set.isWarmup && warmupsCollapsed) continue
                // A ticked row keeps its place in the table: the whole row takes the green tint and the check fills,
                // so a glance down the card shows how far the workout has got.
                val done = set.done
                val trend = if (!done) null else previousSets[setIndex]?.let { last -> set.toSet(setIndex, unit)?.let { PreviousSets.trend(it, last, modality) } }
                    // Lighter than before the break on purpose: that is not a slip.
                    ?.takeUnless { it == PreviousSets.Trend.DOWN && hint is Progression.Hint.EaseBack }
                val rowFill by animateColorAsState(rowFill(done, editable), Motion.standard(), label = "set-row")
                // Keyed by how many sets there are as well as the row, so once one is swiped away the
                // row that moves up into its place starts settled rather than inheriting the swipe.
                key(setIndex, draft.sets.size) {
                    SwipeToRemove(editable, { model.removeSet(exerciseIndex, setIndex) }, Modifier.padding(top = 8.dp)) {
                        Row(
                            Modifier.fillMaxWidth().clip(RowShape).background(rowFill).padding(horizontal = ROW_PADDING, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(CELL_GAP), verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SetBadge(label, set.isWarmup, done, records[setIndex], editable) { model.removeSet(exerciseIndex, setIndex) }
                            // A tap on last time's set fills the row's empty cells from it; offered only while that changes something.
                            val filled = previousSets[setIndex]?.let { set.filledFrom(it, unit, modality) }?.takeIf { it != set }
                            PreviousCell(previousLabels[setIndex], label, trend, onFill = filled?.takeIf { editable }?.let { { model.updateSet(exerciseIndex, setIndex, it) } })
                            // Typed on the app's pad: Next moves on to the next typed cell of the card, then puts the pad away.
                            when (modality) {
                                Modality.WEIGHTED, Modality.BODYWEIGHT -> {
                                    WeightCell(set.weight, set.isWarmup, editable, Modifier.weight(1f), label) { onPickWeight(setIndex) }
                                    SetCell(
                                        set.reps, { model.updateSet(exerciseIndex, setIndex, set.copy(reps = it)) }, Modifier.weight(1f), set.isWarmup, editable,
                                        pad, repsForSetText(label, set.reps.ifEmpty { null }), TypedField.REPS.maxLength,
                                        requester(setIndex, TypedField.REPS), nextAfter(setIndex, TypedField.REPS),
                                    )
                                }
                                Modality.ISOMETRIC -> {
                                    HoldCell(set.seconds, set.isWarmup, editable, Modifier.weight(1f), label) { onPickHold(setIndex) }
                                    WeightCell(set.weight, set.isWarmup, editable, Modifier.weight(1f), label) { onPickWeight(setIndex) }
                                }
                                Modality.CARDIO -> {
                                    SetCell(
                                        set.distanceKm, { model.updateSet(exerciseIndex, setIndex, set.copy(distanceKm = it)) }, Modifier.weight(1f), set.isWarmup, editable,
                                        pad, distanceForSetText(label, set.distanceKm.ifEmpty { null }), TypedField.DISTANCE.maxLength,
                                        requester(setIndex, TypedField.DISTANCE), nextAfter(setIndex, TypedField.DISTANCE), decimal = true,
                                    )
                                    TimeCell(set.seconds, set.isWarmup, editable, Modifier.weight(1f), label) { onPickHold(setIndex) }
                                }
                            }
                            DoneCheck(
                                done = done, enabled = editable && (done || set.hasValues), label = label,
                                onClick = { model.toggleDone(exerciseIndex, setIndex) },
                            )
                        }
                    }
                }
            }
            HorizontalDivider(Modifier.padding(top = 16.dp, bottom = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
            SecondaryButton("+ " + stringResource(Res.string.add_set), { model.addSet(exerciseIndex) }, Modifier.fillMaxWidth(), compact = true, enabled = editable)
          }
        }
    }
}

/**
 * The card's picture: the exercise's start position where Everkinetic draws it, in the colour of
 * the muscles it trains, as the picker's rows show it; its initials otherwise. A tap opens "How to do it".
 */
@Composable
private fun ExerciseTile(exercise: Exercise, name: String, onClick: () -> Unit) {
    val primary = exercise.muscleGroups.maxByOrNull { it.weight }?.group
    val color = muscleColor(primary)
    val description = stringResource(Res.string.how_to_do_it)
    Box(
        Modifier.size(TILE_SIZE).clip(MaterialTheme.shapes.medium).background(color.copy(alpha = 0.14f))
            .clickable(onClick = onClick).semantics { role = Role.Button; contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        if (hasThumbnail(exercise.id)) ExerciseThumbnail(exercise.id, color)
        else Text(muscleInitials(primary, name), style = MaterialTheme.typography.titleMedium, color = color)
    }
}

/**
 * The card's note: a pencil and a borderless line, "Add a note…" until something is written, or the
 * exercise's default note in its place, muted, while this workout has none of its own. The clock at
 * the end opens the exercise's notes: the default note to change and every note written before.
 */
@Composable
private fun NoteLine(note: String, defaultNote: String?, enabled: Boolean, onShowNotes: () -> Unit, onChange: (String) -> Unit) {
    val palette = GainsColors.palette
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val placeholder = stringResource(Res.string.add_a_note)
    val shown = defaultNote?.takeIf { it.isNotBlank() } ?: placeholder
    Row(Modifier.fillMaxWidth().heightIn(min = CELL_HEIGHT), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Edit, null, tint = if (enabled) muted else disabledColor(), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(12.dp))
        BasicTextField(
            note, onChange, Modifier.weight(1f).padding(vertical = 8.dp).semantics { contentDescription = placeholder }, enabled = enabled, singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = cellText(muted = false, enabled = enabled)),
            cursorBrush = SolidColor(palette.volt),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (note.isEmpty()) Text(shown, style = MaterialTheme.typography.bodyMedium, color = if (enabled) muted else disabledColor(), maxLines = 3, overflow = TextOverflow.Ellipsis)
                    inner()
                }
            },
        )
        // Reading old notes and setting the default change nothing in this workout, so they stay open before Start.
        CardIconButton(NotesHistoryIcon, stringResource(Res.string.exercise_notes), muted, onClick = onShowNotes)
    }
}

/**
 * The ⋯ at the top right of an exercise card, Hevy-style: everything that changes the card rather than
 * a set. "Change exercise" swaps the lift and keeps every set typed so far, "Add warm-up" adds one
 * (the way to a card's first, before it has a warm-up row with its own +), the arrows move the card
 * through the workout, and Remove drops it. "How to do it" opens the exercise's demo, and "Edit
 * exercise", for one the lifter made, its form: the name, how it is logged and what it trains. "How
 * it's logged", for any exercise, switches its sets between weight and reps, reps, a timed hold and
 * distance and time. While the plan waits for Start the menu still opens, for the demo and the form,
 * but everything that edits the card is inert.
 */
@Composable
private fun ExerciseMenu(
    name: String, enabled: Boolean, canMoveUp: Boolean, canMoveDown: Boolean,
    onDemo: () -> Unit, onEdit: (() -> Unit)?, onLoggedAs: () -> Unit, onChange: () -> Unit, onAddWarmup: () -> Unit, onMoveUp: () -> Unit, onMoveDown: () -> Unit, onRemove: () -> Unit,
) {
    val palette = GainsColors.palette
    var open by remember { mutableStateOf(false) }
    val tint = MaterialTheme.colorScheme.onSurfaceVariant
    val optionsDescription = stringResource(Res.string.options_for, name)
    Box {
        Box(
            Modifier.size(CHECK_HIT, CELL_HEIGHT).clip(CellShape).clickable { open = true }
                .semantics { role = Role.Button; contentDescription = optionsDescription },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Default.MoreVert, null, tint = tint, modifier = Modifier.size(20.dp)) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, shape = MaterialTheme.shapes.medium) {
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.how_to_do_it)) },
                leadingIcon = { Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(18.dp)) },
                onClick = { open = false; onDemo() },
            )
            if (onEdit != null) DropdownMenuItem(
                text = { Text(stringResource(Res.string.edit_exercise)) },
                leadingIcon = { Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp)) },
                onClick = { open = false; onEdit() },
            )
            // A built-in has no form, so how it is logged is changed here; one the lifter made also has it in the form.
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.how_its_logged)) }, enabled = enabled,
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.List, null, modifier = Modifier.size(18.dp)) },
                onClick = { open = false; onLoggedAs() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.change_exercise)) }, enabled = enabled,
                leadingIcon = { Icon(Icons.Default.Refresh, null, modifier = Modifier.size(18.dp)) },
                onClick = { open = false; onChange() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.add_warm_up)) }, enabled = enabled,
                leadingIcon = { Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp)) },
                onClick = { open = false; onAddWarmup() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.move_up)) }, enabled = enabled && canMoveUp,
                leadingIcon = { Icon(Icons.Default.KeyboardArrowUp, null, modifier = Modifier.size(18.dp)) },
                onClick = { open = false; onMoveUp() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.move_down)) }, enabled = enabled && canMoveDown,
                leadingIcon = { Icon(Icons.Default.KeyboardArrowDown, null, modifier = Modifier.size(18.dp)) },
                onClick = { open = false; onMoveDown() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.remove), color = if (enabled) palette.coral else disabledColor()) }, enabled = enabled,
                leadingIcon = { Icon(Icons.Default.Delete, null, tint = if (enabled) palette.coral else disabledColor(), modifier = Modifier.size(18.dp)) },
                onClick = { open = false; onRemove() },
            )
        }
    }
}

/*
 * The set table: each row a rounded strip with a 32 dp number badge, a 76 dp "last time" column,
 * two equal cells and the check, inset 8 from the strip's ends.
 */
private val LABEL_WIDTH = 32.dp
private val PREVIOUS_WIDTH = 76.dp
private val CELL_GAP = 8.dp
private val CELL_HEIGHT = 44.dp
private val ROW_PADDING = 8.dp
private val CellShape = RoundedCornerShape(10.dp)
private val RowShape = RoundedCornerShape(14.dp)
/** The exercise's picture at the head of its card. */
private val TILE_SIZE = 56.dp
/** Tap target of the check at the end of a row; the circle drawn inside is smaller. */
private val CHECK_HIT = 44.dp
private val CHECK_SIZE = 32.dp
/** The ring around a ticked check, in the accent's tint. */
private val CHECK_RING = 4.dp
private val TREND_DOT = 8.dp

/** How far a control fades while the plan waits for Start: Material's disabled content alpha. */
private const val DISABLED_ALPHA = 0.38f

/** The colour of a disabled control's label or icon, in place of its accent. */
@Composable
private fun disabledColor(): Color = MaterialTheme.colorScheme.onSurface.copy(alpha = DISABLED_ALPHA)

/** A set row's strip: a step up from the card, the accent's tint once the set is ticked, faded while disabled. */
@Composable
private fun rowFill(done: Boolean, enabled: Boolean): Color {
    val fill = if (done) GainsColors.palette.volt.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerHigh
    return if (enabled) fill else fill.copy(alpha = fill.alpha * DISABLED_ALPHA)
}

/** The fill of a set cell: the card's own colour, so the cells read as boxes set into the row's strip. */
@Composable
private fun cellFill(enabled: Boolean = true): Color {
    val fill = MaterialTheme.colorScheme.surfaceContainer
    return if (enabled) fill else fill.copy(alpha = DISABLED_ALPHA)
}

/** The text colour of a set cell: muted for a warm-up, and faded while disabled. */
@Composable
private fun cellText(muted: Boolean, enabled: Boolean): Color {
    val color = if (muted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
    return if (enabled) color else color.copy(alpha = DISABLED_ALPHA)
}

/** The cells of a set row typed on the pad, with how many characters each takes. */
private enum class TypedField(val maxLength: Int) { REPS(3), DISTANCE(6) }

/**
 * The set with only what a row of [modality] has a cell for: reps and weight, a hold and weight, or
 * distance and seconds. Unticked if nothing is left, since an empty row cannot be ticked.
 */
internal fun SetDraft.shownAs(modality: Modality): SetDraft {
    val kept = when (modality) {
        Modality.WEIGHTED, Modality.BODYWEIGHT -> copy(seconds = "", distanceKm = "")
        Modality.ISOMETRIC -> copy(reps = "", distanceKm = "")
        Modality.CARDIO -> copy(weight = "", reps = "")
    }
    return if (kept.hasValues) kept else kept.copy(done = false)
}

/** The typed cells of a row of [modality], left to right; weight, hold and a cardio set's time are chosen on wheels instead. */
private fun typedFields(modality: Modality): List<TypedField> = when (modality) {
    Modality.WEIGHTED, Modality.BODYWEIGHT -> listOf(TypedField.REPS)
    Modality.ISOMETRIC -> emptyList()
    Modality.CARDIO -> listOf(TypedField.DISTANCE)
}

/**
 * One typed cell of a set row: reps or distance. A compact filled box rather than an
 * outlined text field, so five rows fit a screen and the columns line up with their headings. It is
 * typed on the workout's [NumberPad], not the system keyboard: focused, it takes the accent's edge,
 * and its value sits on the accent's tint until the first key replaces it, as a selection would.
 * Disabled, it shows its value faded and takes no focus.
 */
@Composable
private fun SetCell(
    value: String, onChange: (String) -> Unit, modifier: Modifier, muted: Boolean, enabled: Boolean,
    pad: NumberPadState, description: String, maxLength: Int, focusRequester: FocusRequester, onNext: (() -> Unit)?,
    decimal: Boolean = false,
) {
    val palette = GainsColors.palette
    val fill by animateColorAsState(cellFill(enabled), Motion.standard(), label = "cell")
    val text by animateColorAsState(cellText(muted, enabled), Motion.standard(), label = "cell-text")
    NumberPadField(
        value, onChange, pad, description, modifier, enabled = enabled, decimal = decimal, maxLength = maxLength,
        focusRequester = focusRequester, onNext = onNext,
    ) { focused, selected ->
        val border by animateColorAsState(if (focused) palette.volt else Color.Transparent, Motion.press(), label = "cell-focus")
        val selection by animateColorAsState(if (focused && selected && value.isNotEmpty()) palette.volt.copy(alpha = 0.24f) else Color.Transparent, Motion.press(), label = "cell-selection")
        Box(
            Modifier.fillMaxWidth().height(CELL_HEIGHT).clip(CellShape).background(fill)
                .border(1.5.dp, border, CellShape)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            when {
                // The dash stands in for an empty cell until it is opened.
                value.isEmpty() && !focused -> CellPlaceholder(enabled)
                else -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        value, Modifier.clip(SelectionShape).background(selection).padding(horizontal = 2.dp),
                        style = MaterialTheme.typography.titleMedium, color = text, maxLines = 1,
                    )
                    // A still caret where the next digit goes, once typing has begun; nothing here blinks.
                    if (focused && (!selected || value.isEmpty())) Box(Modifier.size(CARET_WIDTH, CARET_HEIGHT).background(palette.volt))
                }
            }
        }
    }
}

private val SelectionShape = RoundedCornerShape(4.dp)
private val CARET_WIDTH = 2.dp
private val CARET_HEIGHT = 20.dp

/** The weight cell: the same box as a typed cell, but tapping it opens the weight chooser. Disabled, it is faded and inert. */
@Composable
private fun WeightCell(value: String, muted: Boolean, enabled: Boolean, modifier: Modifier, setLabel: String, onClick: () -> Unit) =
    ChosenCell(value, weightForSetText(setLabel, value.ifEmpty { null }), muted, enabled, modifier, onClick)

/** An isometric set's hold, "45 s" or "1:30": tapping it opens the minutes and seconds wheels rather than a keypad. */
@Composable
private fun HoldCell(seconds: String, muted: Boolean, enabled: Boolean, modifier: Modifier, setLabel: String, onClick: () -> Unit) {
    val shown = seconds.toIntOrNull()?.takeIf { it > 0 }?.let { Format.seconds(it, unitLabels()) } ?: ""
    ChosenCell(shown, holdForSetText(setLabel, shown.ifEmpty { null }), muted, enabled, modifier, onClick)
}

/** A cardio set's time, "5:00" or "1:05:00": tapping it opens the hours, minutes and seconds wheels. */
@Composable
private fun TimeCell(seconds: String, muted: Boolean, enabled: Boolean, modifier: Modifier, setLabel: String, onClick: () -> Unit) {
    val shown = seconds.toIntOrNull()?.takeIf { it > 0 }?.let { Format.seconds(it, unitLabels()) } ?: ""
    ChosenCell(shown, timeForSetText(setLabel, shown.ifEmpty { null }), muted, enabled, modifier, onClick)
}

/** A set cell whose value is chosen on wheels in a sheet: the same box as a typed cell, showing [value] or the dash. */
@Composable
private fun ChosenCell(value: String, description: String, muted: Boolean, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val fill by animateColorAsState(cellFill(enabled), Motion.standard(), label = "cell")
    val text by animateColorAsState(cellText(muted, enabled), Motion.standard(), label = "cell-text")
    Box(
        modifier.height(CELL_HEIGHT).clip(CellShape).background(fill).clickable(enabled = enabled, onClick = onClick)
            .semantics { role = Role.Button; contentDescription = description }
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (value.isEmpty()) CellPlaceholder(enabled)
        else Text(value, style = MaterialTheme.typography.titleMedium, maxLines = 1, color = text)
    }
}

/**
 * The set's number at the start of its row, in a small box like a cell's; a trophy in a ring in its
 * place once the ticked set beats a record. A tap opens what can be done to the set, which today is
 * removing it.
 */
/**
 * A set row that a swipe to the left takes away, the quick way to the Remove on the set number's
 * menu. Red shows behind the row only while it is dragged (a ticked row's green is see-through).
 * Like the swipe back, it goes when let go past [REMOVE_FRACTION] of the row or flicked left, and
 * springs back otherwise: a slow brush while scrolling must not cost a set, so Material's
 * SwipeToDismissBox, which takes any release over 125 dp/s for a flick, is not used.
 */
@Composable
private fun SwipeToRemove(enabled: Boolean, onRemove: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val reduce = LocalReduceMotion.current
    val currentOnRemove by rememberUpdatedState(onRemove)
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var width by remember { mutableIntStateOf(0) }
    val dragging by remember { derivedStateOf { offset.value < 0f } }
    val drag = rememberDraggableState { delta -> scope.launch { offset.snapTo((offset.value + delta).coerceIn(-width.toFloat(), 0f)) } }
    val fling = with(LocalDensity.current) { REMOVE_FLING.toPx() }
    Box(
        modifier.onSizeChanged { width = it.width }.draggable(
            drag, Orientation.Horizontal, enabled = enabled,
            onDragStopped = { velocity ->
                val gone = velocity < -fling || (offset.value < -width * REMOVE_FRACTION && velocity < fling)
                if (gone) {
                    if (!reduce) offset.animateTo(-width.toFloat(), spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMedium), velocity)
                    currentOnRemove()
                } else {
                    if (reduce) offset.snapTo(0f) else offset.animateTo(0f, spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow), velocity)
                }
            },
        ),
    ) {
        if (dragging) {
            val ink = MaterialTheme.colorScheme.background
            Row(
                Modifier.matchParentSize().clip(RowShape).background(GainsColors.palette.coral).padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Delete, null, tint = ink, modifier = Modifier.size(18.dp))
                Text(stringResource(Res.string.remove), style = MaterialTheme.typography.labelLarge, color = ink)
            }
        }
        // The card's colour under the row, so the red behind it doesn't show through a ticked row's see-through green.
        Box(Modifier.graphicsLayer { translationX = offset.value }.clip(RowShape).background(MaterialTheme.colorScheme.surfaceContainer)) { content() }
    }
}

/** How far across its own width a set row is dragged before letting go removes it. */
private const val REMOVE_FRACTION = 0.4f
/** A flick left this fast removes a set however short the drag; the same as the swipe back's. */
private val REMOVE_FLING = 500.dp

@Composable
private fun SetBadge(label: String, warmup: Boolean, done: Boolean, record: Boolean, enabled: Boolean, onRemove: () -> Unit) {
    val palette = GainsColors.palette
    val reduce = LocalReduceMotion.current
    var open by remember { mutableStateOf(false) }
    val options = stringResource(Res.string.set_options, label)
    val description = if (record) "${setRecordText(label)}. $options" else options
    val labelColor by animateColorAsState(
        when { done -> palette.volt; warmup -> MaterialTheme.colorScheme.onSurfaceVariant; else -> MaterialTheme.colorScheme.onSurface },
        Motion.standard(), label = "set-label",
    )
    Box {
        Box(
            Modifier.size(LABEL_WIDTH, CELL_HEIGHT).clip(CellShape).clickable(enabled = enabled) { open = true }
                .semantics { role = Role.Button; contentDescription = description },
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(record, transitionSpec = { popIn(reduce, from = 0.4f) togetherWith fadeOut(tween(Motion.PRESS)) }, label = "set-badge") { isRecord ->
                if (isRecord) {
                    Box(
                        Modifier.size(LABEL_WIDTH).clip(CircleShape).background(palette.volt.copy(alpha = 0.14f)).border(1.5.dp, palette.volt, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { TrophyIcon(size = 18.dp) }
                } else {
                    Box(Modifier.size(LABEL_WIDTH).clip(CellShape).background(cellFill(enabled)), contentAlignment = Alignment.Center) {
                        Text(
                            label, style = if (warmup) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleSmall,
                            color = if (enabled) labelColor else disabledColor(), maxLines = 1, softWrap = false,
                        )
                    }
                }
            }
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, shape = MaterialTheme.shapes.medium) {
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.remove_set, label), color = palette.coral) },
                leadingIcon = { Icon(Icons.Default.Delete, null, tint = palette.coral, modifier = Modifier.size(18.dp)) },
                onClick = { open = false; onRemove() },
            )
        }
    }
}

/**
 * Which session the PREV column reads, named so a GZCLP lift that alternates tiers never compares a
 * T1 day with last week's T2: "PREV  [T1 · 9 Oct] [T2 · 11 Oct]", the slot's own session first and
 * chosen by default. Before the slot's first session there is only the other one to show, named
 * the same way but not a choice.
 */
@Composable
private fun PreviousSourceRow(sources: PreviousSources, latest: Boolean, onSelect: (latest: Boolean) -> Unit) {
    val palette = GainsColors.palette
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(Res.string.prev_from), style = MaterialTheme.typography.labelSmall, color = muted)
        val slot = sources.slot
        if (slot == null) {
            Tag(pastSessionText(sources.latest))
        } else {
            val slotText = pastSessionText(slot)
            val latestText = pastSessionText(sources.latest)
            val slotDescription = prevSourceText(slotText, !latest)
            val latestDescription = prevSourceText(latestText, latest)
            Pill(slotText, palette.volt, Modifier.semantics { contentDescription = slotDescription }, filled = !latest) { onSelect(false) }
            Pill(latestText, palette.volt, Modifier.semantics { contentDescription = latestDescription }, filled = latest) { onSelect(true) }
        }
    }
}

/** "T1 · 9 Oct", "3 × 10 · 9 Oct", or "Free · 9 Oct" for a workout outside the program. */
@Composable
private fun pastSessionText(past: PastSession): String {
    val kind = past.scheme ?: if (past.free) stringResource(Res.string.free_workout_short) else null
    return listOfNotNull(kind, dateShort(past.date)).joinToString(" · ")
}

/**
 * What the same set was last session, muted so the typed cells stay the focus: "60×5", a cardio
 * set's distance over its time, or the dash when last time had no such set or the exercise is new.
 * A tap fills the row's empty cells with it ([onFill], null when there is nothing to fill). Once the
 * set is ticked a dot beside it says how it went against that: green for more, yellow for the same,
 * red for less.
 */
@Composable
private fun PreviousCell(label: String?, setLabel: String, trend: PreviousSets.Trend?, onFill: (() -> Unit)? = null) {
    val palette = GainsColors.palette
    val reduce = LocalReduceMotion.current
    val trendText = when (trend) {
        PreviousSets.Trend.UP -> stringResource(Res.string.vs_last_up)
        PreviousSets.Trend.SAME -> stringResource(Res.string.vs_last_same)
        PreviousSets.Trend.DOWN -> stringResource(Res.string.vs_last_down)
        null -> null
    }
    val description = listOfNotNull(previousSetText(setLabel, label?.replace("\n", " · ")), trendText).joinToString(", ")
    val fillLabel = stringResource(Res.string.fill_from_last_time)
    Row(
        Modifier.width(PREVIOUS_WIDTH).height(CELL_HEIGHT).clip(CellShape)
            .then(if (onFill != null) Modifier.clickable(onClickLabel = fillLabel, role = Role.Button, onClick = onFill) else Modifier)
            .semantics { contentDescription = description },
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        if (label == null) CellPlaceholder()
        else Text(
            label, Modifier.weight(1f, fill = false), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            // Soft wrap on, or Compose holds an ellipsized text to one line and the cardio time's line is lost.
            maxLines = 2, softWrap = true, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
        )
        AnimatedVisibility(trend != null, enter = popIn(reduce, from = 0.2f), exit = if (reduce) ExitTransition.None else fadeOut(tween(Motion.PRESS))) {
            val color = when (trend) {
                PreviousSets.Trend.UP -> palette.progress
                PreviousSets.Trend.SAME -> palette.stall
                else -> palette.regression
            }
            Box(Modifier.padding(start = 4.dp).size(TREND_DOT).clip(CircleShape).background(color))
        }
    }
}

@Composable
private fun CellPlaceholder(enabled: Boolean = true) {
    Text("–", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 0.5f else 0.5f * DISABLED_ALPHA))
}

/**
 * The tick at the end of a set row: a filled circle with a faint check that says "tap me" until the
 * set is done, then the accent with a ring of its tint around it. Tapping toggles it either way; it
 * is dimmed while the row is empty or the workout has not started.
 */
@Composable
private fun DoneCheck(done: Boolean, enabled: Boolean, label: String, onClick: () -> Unit) {
    val palette = GainsColors.palette
    val description = setDoneText(label, done)
    val reduce = LocalReduceMotion.current
    // The most repeated tap of a workout, so it answers at once: the circle fills and gives a small
    // pop, the ring grows in. Unticking just eases back.
    val idle = cellFill(enabled)
    val fill by animateColorAsState(if (done) palette.volt else idle, Motion.press(), label = "check")
    val ring by animateColorAsState(if (done) palette.volt.copy(alpha = 0.3f) else Color.Transparent, Motion.press(), label = "check-ring")
    val tick by animateColorAsState(
        if (done) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 0.6f else 0.6f * DISABLED_ALPHA),
        Motion.press(), label = "check-tick",
    )
    val scale = remember { Animatable(1f) }
    val popSpec = Motion.pop<Float>()
    var wasDone by remember { mutableStateOf(done) }
    LaunchedEffect(done) {
        if (done && !wasDone && !reduce) { scale.snapTo(0.8f); scale.animateTo(1f, popSpec) }
        wasDone = done
    }
    Box(
        Modifier.size(CHECK_HIT, CELL_HEIGHT).clip(CellShape).clickable(enabled = enabled, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(CHECK_SIZE + CHECK_RING * 2).scale(scale.value).clip(CircleShape).background(ring).padding(CHECK_RING)
                .clip(CircleShape).background(fill),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.Check, null, tint = tick, modifier = Modifier.size(20.dp))
        }
    }
}

/**
 * A bare icon in place of a word, the height of the check: what it does is its content description,
 * and a long press (or a hover on the desktop) shows the same words as a tooltip.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardIconButton(icon: ImageVector, description: String, tint: Color, enabled: Boolean = true, onClick: () -> Unit) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = { PlainTooltip { Text(description) } },
        state = rememberTooltipState(),
    ) {
        Box(
            Modifier.size(CHECK_HIT).clip(CellShape).clickable(enabled = enabled, onClick = onClick)
                .semantics { role = Role.Button; contentDescription = description },
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = if (enabled) tint else disabledColor(), modifier = Modifier.size(22.dp)) }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.Header(text: String, modifier: Modifier = Modifier.weight(1f)) {
    Text(text, modifier, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
}
