package app.gains.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.gains.analysis.ExerciseNotes
import app.gains.catalogue.ExerciseCatalogue
import app.gains.catalogue.NameNormalizer
import app.gains.db.GainsDatabase
import app.gains.domain.BodyweightEntry
import app.gains.domain.Exercise
import app.gains.domain.ExerciseEntry
import app.gains.domain.Modality
import app.gains.domain.MuscleContribution
import app.gains.domain.MuscleGroup
import app.gains.domain.ProgramDayRef
import app.gains.domain.ProgramLink
import app.gains.domain.Session
import app.gains.domain.SetEntry
import app.gains.domain.SetType
import app.gains.domain.WeightUnit
import app.gains.importer.StoredSessionSummary
import app.gains.program.Gzclp
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/*
 * Threading: every observe*() flow ends in flowOn(io). SQLDelight's asFlow() registers and
 * removes query listeners in the collector's context, and the native driver guards its
 * listener map with the same lock it takes on every write. Collecting from the main thread
 * would make the UI thread wait on that lock while an IO thread (default QoS) holds it, a
 * priority inversion Xcode's Thread Performance Checker reports as a hang risk. Keeping
 * registration, query execution and row mapping on the IO threads avoids it entirely.
 */

class SessionRepository(
    private val db: GainsDatabase,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    private val q get() = db.sessionQueries

    /** All sessions, chronologically, without the warm-up rule applied. */
    fun observeRawSessions(): Flow<List<Session>> = combine(
        q.selectSessions().asFlow().mapToList(io),
        q.selectEntries().asFlow().mapToList(io),
        q.selectSets().asFlow().mapToList(io),
        // Only which sessions have a photo; the bytes are read one at a time by [photo].
        q.selectPhotoIds().asFlow().mapToList(io),
    ) { sessions, entries, sets, photoIds ->
        val setsByEntry = sets.groupBy { it.entry_id }
        val entriesBySession = entries.groupBy { it.session_id }
        val withPhoto = photoIds.toSet()
        sessions.map { s ->
            Session(
                id = s.id,
                timestamp = LocalDateTime.parse(s.timestamp),
                durationMinutes = s.duration_minutes?.toInt(),
                source = s.source,
                program = programRef(s.program_id, s.program_day_id),
                caption = s.caption?.takeIf { it.isNotBlank() },
                hasPhoto = s.id in withPhoto,
                exercises = (entriesBySession[s.id] ?: emptyList()).sortedBy { it.position }.map { e ->
                    ExerciseEntry(
                        exerciseId = e.exercise_id,
                        note = e.note,
                        sets = (setsByEntry[e.id] ?: emptyList()).sortedBy { it.set_order }.map { st ->
                            SetEntry(
                                order = st.set_order.toInt(),
                                type = SetType.valueOf(st.type),
                                weightKg = st.weight_kg,
                                reps = st.reps?.toInt(),
                                seconds = st.seconds?.toInt(),
                                distanceKm = st.distance_km,
                                rpe = st.rpe,
                                isWarmup = st.is_warmup != 0L,
                            )
                        },
                    )
                },
            )
        }
    }.flowOn(io)

    /** When each session happened, and nothing else: what the streak and its reminder run on. */
    fun observeSessionTimes(): Flow<List<LocalDateTime>> = q.selectSessions().asFlow().mapToList(io).map { rows ->
        rows.map { LocalDateTime.parse(it.timestamp) }
    }.flowOn(io)

    /** Sessions started from a program day, oldest first. Cheap: no sets are loaded. */
    fun observeProgramLinks(): Flow<List<ProgramLink>> = q.selectProgramSessions().asFlow().mapToList(io).map { rows ->
        rows.mapNotNull { r -> programRef(r.program_id, r.program_day_id)?.let { ProgramLink(r.id, LocalDateTime.parse(r.timestamp), it) } }
    }.flowOn(io)

    suspend fun ids(): Set<String> = withContext(io) { q.selectSessionIds().executeAsList().toSet() }

    suspend fun summaries(): List<StoredSessionSummary> = withContext(io) {
        q.selectSummaries().executeAsList().map {
            StoredSessionSummary(it.id, LocalDate.parse(it.date), it.fingerprint, it.content_hash)
        }
    }

    suspend fun isometricHistory(): Map<String, List<Int>> = withContext(io) {
        q.selectIsometricSeconds().executeAsList()
            .groupBy({ it.exercise_id }, { it.seconds.toInt() })
    }

    /** Inserts or replaces whole sessions in one transaction. */
    suspend fun upsertAll(sessions: List<Session>) = withContext(io) {
        db.transaction {
            for (session in sessions) writeSessionRows(q, session)
        }
    }

    suspend fun upsert(session: Session) = upsertAll(listOf(session))

    /** What the summary screen changes after a workout was stored, leaving its sets alone. */
    suspend fun updateSummary(id: String, durationMinutes: Int?, caption: String?) = withContext(io) {
        q.updateSessionSummary(durationMinutes?.takeIf { it > 0 }?.toLong(), caption?.takeIf { it.isNotBlank() }, id)
    }

    /** The session's photo, or null when it has none. Read on demand: the history never carries these. */
    suspend fun photo(id: String): ByteArray? = withContext(io) { q.selectPhoto(id).executeAsOneOrNull() }

    /** Attaches [photo] to the session, or removes the one it had when null. */
    suspend fun setPhoto(id: String, photo: ByteArray?) = withContext(io) {
        if (photo == null) q.deletePhoto(id) else q.upsertPhoto(id, photo)
    }

    suspend fun deleteSession(id: String) = withContext(io) {
        db.transaction {
            q.deleteSetsForSession(id)
            q.deleteEntriesForSession(id)
            q.deletePhoto(id)
            q.deleteSession(id)
        }
    }

    suspend fun deleteAll() = withContext(io) {
        db.transaction {
            q.deleteAllSets()
            q.deleteAllEntries()
            q.deleteAllPhotos()
            q.deleteAllSessions()
        }
    }

    private fun programRef(programId: String?, dayId: String?): ProgramDayRef? =
        if (programId.isNullOrBlank() || dayId.isNullOrBlank()) null else ProgramDayRef(programId, dayId)
}

class ExerciseRepository(
    private val db: GainsDatabase,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    private val q get() = db.exerciseQueries

    /** Every exercise, with how the lifter chose to log it in place of the catalogue's way (see [setModality]). */
    fun observeExercises(): Flow<List<Exercise>> = combine(
        q.selectExercises().asFlow().mapToList(io),
        q.selectOverrides().asFlow().mapToList(io),
    ) { rows, overrides ->
        val logged = modalityOverrides(overrides.map { it.exercise_id to it.modality })
        rows.map { r ->
            Exercise(
                id = r.id,
                name = r.name,
                canonicalName = r.canonical_name,
                modality = logged[r.id] ?: Modality.valueOf(r.modality),
                isDumbbell = r.is_dumbbell != 0L,
                isBuiltIn = r.is_builtin != 0L,
                muscleGroups = decodeMuscles(r.muscles),
                equipment = ProgramCodec.decodeEquipment(r.equipment),
            )
        }
    }.flowOn(io)

    /** normalized raw name -> exercise id */
    fun observeAliases(): Flow<Map<String, String>> = q.selectAliases().asFlow().mapToList(io).map { rows ->
        rows.associate { it.raw_name to it.exercise_id }
    }.flowOn(io)

    /** exercise id -> working-set ratio */
    fun observeWorkingSetRatios(): Flow<Map<String, Double>> = q.selectOverrides().asFlow().mapToList(io).map { rows ->
        rows.mapNotNull { r -> r.working_set_ratio?.let { r.exercise_id to it } }.toMap()
    }.flowOn(io)

    suspend fun exercises(): List<Exercise> = withContext(io) {
        val logged = modalityOverrides(q.selectOverrides().executeAsList().map { it.exercise_id to it.modality })
        q.selectExercises().executeAsList().map { r ->
            Exercise(r.id, r.name, r.canonical_name, decodeMuscles(r.muscles), logged[r.id] ?: Modality.valueOf(r.modality), r.is_dumbbell != 0L, r.is_builtin != 0L, ProgramCodec.decodeEquipment(r.equipment))
        }
    }

    suspend fun aliases(): Map<String, String> = withContext(io) {
        q.selectAliases().executeAsList().associate { it.raw_name to it.exercise_id }
    }

    suspend fun workingSetRatios(): Map<String, Double> = withContext(io) {
        q.selectOverrides().executeAsList().mapNotNull { r -> r.working_set_ratio?.let { r.exercise_id to it } }.toMap()
    }

    /** Writes the built-in catalogue. Built-ins are refreshed; nothing user-created is touched. */
    suspend fun seedCatalogue() = withContext(io) {
        db.transaction {
            for (e in ExerciseCatalogue.builtIn) {
                q.upsertExercise(e.id, e.name, e.canonicalName, e.modality.name, if (e.isDumbbell) 1L else 0L, 1L, encodeMuscles(e.muscleGroups), ProgramCodec.encodeEquipment(e.equipment))
            }
        }
    }

    suspend fun upsertAll(exercises: List<Exercise>) = withContext(io) {
        db.transaction {
            for (e in exercises) {
                q.upsertExercise(e.id, e.name, e.canonicalName, e.modality.name, if (e.isDumbbell) 1L else 0L, if (e.isBuiltIn) 1L else 0L, encodeMuscles(e.muscleGroups), ProgramCodec.encodeEquipment(e.equipment))
            }
        }
    }

    suspend fun insertIfMissing(exercises: List<Exercise>) = withContext(io) {
        db.transaction {
            for (e in exercises) {
                q.insertExerciseIfMissing(e.id, e.name, e.canonicalName, e.modality.name, if (e.isDumbbell) 1L else 0L, if (e.isBuiltIn) 1L else 0L, encodeMuscles(e.muscleGroups), ProgramCodec.encodeEquipment(e.equipment))
            }
        }
    }

    /**
     * Rewrites a custom exercise in place: its name, how it is logged and what it trains. The id and
     * every logged set stay. A rename records the old name as an alias, so an import or a new
     * exercise of that name still finds this one rather than making another under the same id.
     */
    suspend fun updateCustom(exercise: Exercise, previousName: String) = withContext(io) {
        db.transaction {
            q.updateCustomExercise(exercise.name, exercise.canonicalName, exercise.modality.name, if (exercise.isDumbbell) 1L else 0L, encodeMuscles(exercise.muscleGroups), ProgramCodec.encodeEquipment(exercise.equipment), exercise.id)
            val old = NameNormalizer.normalize(previousName)
            if (old.isNotEmpty() && old != NameNormalizer.normalize(exercise.name)) q.upsertAlias(old, exercise.id)
        }
    }

    suspend fun setAlias(rawName: String, exerciseId: String) = withContext(io) {
        q.upsertAlias(NameNormalizer.normalize(rawName), exerciseId)
    }

    suspend fun removeAlias(rawName: String) = withContext(io) { q.deleteAlias(NameNormalizer.normalize(rawName)) }

    suspend fun setWorkingSetRatio(exerciseId: String, ratio: Double?) = withContext(io) {
        db.transaction {
            val modality = q.selectOverride(exerciseId).executeAsOneOrNull()?.modality
            writeOverride(exerciseId, ratio, modality)
        }
    }

    /**
     * Changes how [exercise]'s sets are logged (reps, a timed hold, distance and time), sets already
     * logged untouched. A custom exercise is rewritten; a built-in keeps the change as an override,
     * since the catalogue is re-seeded on every launch, and drops it again when [modality] is the
     * catalogue's own. Returns the exercise as it now reads.
     */
    suspend fun setModality(exercise: Exercise, modality: Modality): Exercise = withContext(io) {
        val builtIn = ExerciseCatalogue.byId(exercise.id)
        db.transaction {
            if (exercise.isBuiltIn && builtIn != null) {
                val ratio = q.selectOverride(exercise.id).executeAsOneOrNull()?.working_set_ratio
                writeOverride(exercise.id, ratio, modality.takeIf { it != builtIn.modality }?.name)
            } else {
                q.updateCustomExercise(exercise.name, exercise.canonicalName, modality.name, if (exercise.isDumbbell) 1L else 0L, encodeMuscles(exercise.muscleGroups), ProgramCodec.encodeEquipment(exercise.equipment), exercise.id)
            }
        }
        exercise.copy(modality = modality)
    }

    /** One override row; none at all once nothing is overridden, so a cleared ratio or modality syncs as a delete. */
    private fun writeOverride(exerciseId: String, ratio: Double?, modality: String?) {
        if (ratio == null && modality == null) q.deleteOverride(exerciseId) else q.upsertOverride(exerciseId, ratio, modality)
    }

    /**
     * Merges one exercise into another: history is re-pointed, an alias is recorded so
     * future imports resolve the same way, and a custom source exercise is deleted.
     */
    suspend fun merge(fromId: String, intoId: String, fromName: String) = withContext(io) {
        db.transaction {
            q.updateEntriesExercise(intoId, fromId)
            q.upsertAlias(NameNormalizer.normalize(fromName), intoId)
            q.deleteOverride(fromId)
            q.deleteExercise(fromId)
        }
    }

    companion object {
        /** exercise id -> how the lifter logs it, skipping names this build does not know. */
        private fun modalityOverrides(rows: List<Pair<String, String?>>): Map<String, Modality> =
            rows.mapNotNull { (id, name) -> Modality.entries.firstOrNull { it.name == name }?.let { id to it } }.toMap()

        fun encodeMuscles(groups: List<MuscleContribution>): String =
            groups.joinToString(",") { "${it.group.name}:${it.weight}" }

        fun decodeMuscles(raw: String): List<MuscleContribution> =
            raw.split(',').filter { it.isNotBlank() }.mapNotNull { token ->
                val (name, weight) = token.split(':').let { it[0] to (it.getOrNull(1)?.toDoubleOrNull() ?: 1.0) }
                MuscleGroup.entries.firstOrNull { it.name == name }?.let { MuscleContribution(it, weight) }
            }
    }
}

class BodyweightRepository(
    private val db: GainsDatabase,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    fun observe(): Flow<List<BodyweightEntry>> = db.bodyweightQueries.selectAll().asFlow().mapToList(io).map { rows ->
        rows.map { BodyweightEntry(LocalDate.parse(it.date), it.weight_kg) }
    }.flowOn(io)

    suspend fun upsert(entry: BodyweightEntry) = withContext(io) {
        db.bodyweightQueries.upsert(entry.date.toString(), entry.weightKg)
    }

    suspend fun delete(date: LocalDate) = withContext(io) { db.bodyweightQueries.delete(date.toString()) }
}

class SettingsRepository(
    private val db: GainsDatabase,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    private val q get() = db.settingsQueries

    fun observeUnit(): Flow<WeightUnit> = q.selectValue(KEY_UNIT).asFlow().map { query ->
        query.executeAsOneOrNull()?.let { runCatching { WeightUnit.valueOf(it) }.getOrNull() } ?: WeightUnit.KG
    }.flowOn(io)

    suspend fun setUnit(unit: WeightUnit) = withContext(io) { q.upsert(KEY_UNIT, unit.name) }

    fun observe(key: String): Flow<String?> = q.selectValue(key).asFlow().map { query -> query.executeAsOneOrNull() }.flowOn(io)

    suspend fun set(key: String, value: String) = withContext(io) { q.upsert(key, value) }

    fun observeThemeMode(): Flow<ThemeMode> = q.selectValue(KEY_THEME).asFlow().map { query ->
        query.executeAsOneOrNull()?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.DARK
    }.flowOn(io)

    suspend fun setThemeMode(mode: ThemeMode) = withContext(io) { q.upsert(KEY_THEME, mode.name) }

    /** The language the app is shown in. Unset follows the device. */
    fun observeLanguage(): Flow<AppLanguage> = q.selectValue(KEY_LANGUAGE).asFlow().map { query ->
        query.executeAsOneOrNull()?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.SYSTEM
    }.flowOn(io)

    suspend fun setLanguage(language: AppLanguage) = withContext(io) { q.upsert(KEY_LANGUAGE, language.name) }

    /** The empty bar, for the first warm-up set. Stored in kg like every weight. */
    fun observeBarWeightKg(): Flow<Double> = q.selectValue(KEY_BAR_WEIGHT).asFlow().map { query ->
        query.executeAsOneOrNull()?.toDoubleOrNull()?.takeIf { it > 0.0 } ?: Gzclp.DEFAULT_BAR_KG
    }.flowOn(io)

    suspend fun setBarWeightKg(kg: Double) = withContext(io) { q.upsert(KEY_BAR_WEIGHT, kg.toString()) }

    /** Whether program days pre-fill warm-up sets. On unless switched off. */
    fun observeAutoWarmups(): Flow<Boolean> = q.selectValue(KEY_AUTO_WARMUPS).asFlow().map { query ->
        query.executeAsOneOrNull() != "0"
    }.flowOn(io)

    suspend fun setAutoWarmups(on: Boolean) = withContext(io) { q.upsert(KEY_AUTO_WARMUPS, if (on) "1" else "0") }

    /**
     * Whether the streak reminder may be sent. Null until the lifter has answered either way, which
     * keeps the app quiet — and, on iOS, keeps the system's permission prompt away — until they ask
     * for it. Off is the answer until then.
     */
    fun observeStreakReminder(): Flow<Boolean?> = q.selectValue(KEY_STREAK_REMINDER).asFlow().map { query ->
        query.executeAsOneOrNull()?.let { it == "1" }
    }.flowOn(io)

    suspend fun setStreakReminder(on: Boolean) = withContext(io) { q.upsert(KEY_STREAK_REMINDER, if (on) "1" else "0") }

    /**
     * Whether the score, the level and the achievements are shown. On unless switched off; the
     * records are part of the log and stay whatever this says.
     */
    fun observeTrophies(): Flow<Boolean> = q.selectValue(KEY_TROPHIES).asFlow().map { query ->
        query.executeAsOneOrNull() != "0"
    }.flowOn(io)

    suspend fun setTrophies(on: Boolean) = withContext(io) { q.upsert(KEY_TROPHIES, if (on) "1" else "0") }

    /** Each exercise's standing note, by exercise id ([ExerciseNotes]); synced, as the lifter's own words. */
    fun observeExerciseNotes(): Flow<Map<String, String>> = observe(KEY_EXERCISE_NOTES).map { ExerciseNotes.decode(it) }

    /** Sets the standing note of [exerciseId]; a blank one removes it. */
    suspend fun setExerciseNote(exerciseId: String, note: String) = withContext(io) {
        db.transaction {
            val notes = ExerciseNotes.decode(q.selectValue(KEY_EXERCISE_NOTES).executeAsOneOrNull())
            q.upsert(KEY_EXERCISE_NOTES, ExerciseNotes.encode(ExerciseNotes.withNote(notes, exerciseId, note)))
        }
    }

    companion object {
        const val KEY_UNIT = "weight_unit"
        const val KEY_THEME = "theme_mode"
        const val KEY_LANGUAGE = "app_language"
        const val KEY_BAR_WEIGHT = "bar_weight_kg"
        const val KEY_AUTO_WARMUPS = "auto_warmups"
        const val KEY_STREAK_REMINDER = "streak_reminder"
        const val KEY_TROPHIES = "trophies"
        const val KEY_EXERCISE_NOTES = "exercise_notes"
    }
}

/** Appearance preference. Dark is the default look. */
enum class ThemeMode(val label: String) { DARK("Dark"), LIGHT("Light"), SYSTEM("System") }

/**
 * The language the app is shown in: [tag] is the IETF language tag of the strings to use, null the
 * device's own language. Every language the app is translated into belongs here; the UI shows each
 * one's name in that language, so the list reads the same whichever one is in force.
 */
enum class AppLanguage(val tag: String?) { SYSTEM(null), ENGLISH("en"), RUSSIAN("ru") }
