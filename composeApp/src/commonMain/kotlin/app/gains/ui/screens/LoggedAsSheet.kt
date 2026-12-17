package app.gains.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.gains.ErrorReporter
import app.gains.data.ExerciseRepository
import app.gains.domain.Exercise
import app.gains.domain.Modality
import app.gains.resources.Res
import app.gains.resources.*
import app.gains.ui.ScreenModel
import app.gains.ui.components.PickerSheet
import app.gains.ui.i18n.*
import app.gains.ui.inject
import app.gains.ui.launchAction
import app.gains.ui.rememberScreenModel
import org.jetbrains.compose.resources.stringResource

internal class LoggedAsModel(private val exercises: ExerciseRepository, reporter: ErrorReporter) : ScreenModel(reporter) {
    fun pick(exercise: Exercise, modality: Modality, onFailure: () -> Unit, onSaved: (Exercise) -> Unit) {
        scope.launchAction(onFailure = { onFailure() }) { onSaved(exercises.setModality(exercise, modality)) }
    }
}

/**
 * How [exercise]'s sets are logged (weight and reps, reps, a timed hold, distance and time), changed
 * from a workout: a lift the catalogue files as reps that the lifter times, such as "Abdominal set".
 * Any exercise, built-in or not; the choice holds for every later workout and syncs. A tap applies it
 * and [onSaved] gets the exercise as it now reads; sets already logged keep their numbers.
 */
@Composable
internal fun LoggedAsSheet(exercise: Exercise, onSaved: (Exercise) -> Unit, onDismiss: () -> Unit) {
    val model = rememberScreenModel(exercise.id) { LoggedAsModel(inject(), inject()) }
    var chosen by remember(exercise.id) { mutableStateOf(exercise.modality) }
    PickerSheet(stringResource(Res.string.how_its_logged), onDismiss = onDismiss, subtitle = exercise.displayName()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (m in Modality.entries) {
                SelectTile(m.label(), m.loggingHint(), selected = chosen == m, onClick = {
                    if (chosen != m) {
                        val before = chosen
                        chosen = m
                        model.pick(exercise, m, onFailure = { chosen = before }, onSaved = onSaved)
                    }
                }, modifier = Modifier.fillMaxWidth())
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(stringResource(Res.string.logged_as_from_now), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
