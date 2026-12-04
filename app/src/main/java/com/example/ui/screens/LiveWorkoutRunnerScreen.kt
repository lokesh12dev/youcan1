package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.catalog.ForgeCatalogData
import com.example.data.model.ActiveWorkoutExercise
import com.example.data.model.ExerciseCatalogItem
import com.example.data.model.SetKind
import com.example.data.model.UnitSystem
import com.example.domain.FitnessCalculators
import com.example.ui.ActiveWorkoutState
import com.example.ui.CompletedWorkoutSummary
import com.example.ui.components.ForgeCard
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.FatEmerald
import com.example.ui.theme.LocalForgeColors
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ProteinBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveWorkoutRunnerScreen(
    activeWorkout: ActiveWorkoutState,
    unitSystem: UnitSystem,
    onUpdateSet: (Int, Int, Double?, Int?, Int?, SetKind?, Boolean) -> Unit,
    onUpdateNote: (Int, String) -> Unit,
    onAddSet: (Int) -> Unit,
    onAddExercise: (ExerciseCatalogItem) -> Unit,
    onStartRest: (Int) -> Unit,
    onAddRestSeconds: (Int) -> Unit,
    onToggleRestPause: () -> Unit,
    onSkipRest: () -> Unit,
    onFinishWorkout: () -> Unit,
    onDiscardWorkout: () -> Unit
) {
    var showDiscardConfirm by remember { mutableStateOf(false) }
    var showAddExerciseSheet by remember { mutableStateOf(false) }

    BackHandler { showDiscardConfirm = true }

    val progress = if (activeWorkout.totalSetsCount > 0) {
        activeWorkout.completedSetsCount.toFloat() / activeWorkout.totalSetsCount.toFloat()
    } else 0f

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ObsidianBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Runner Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { showDiscardConfirm = true },
                    modifier = Modifier.testTag("runner_close_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close workout", tint = Color.White)
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = activeWorkout.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = FitnessCalculators.formatDurationMmSs(activeWorkout.elapsedSeconds),
                            style = MaterialTheme.typography.labelLarge,
                            color = ElectricLime
                        )
                        Text(
                            text = "· ${activeWorkout.completedSetsCount}/${activeWorkout.totalSetsCount} sets",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF9AA39D)
                        )
                    }
                }
                Button(
                    onClick = onFinishWorkout,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricLime,
                        contentColor = CharcoalInk
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("runner_finish_button")
                ) {
                    Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Finish", fontWeight = FontWeight.Bold)
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = ElectricLime,
                trackColor = ObsidianBorder
            )

            // Exercise Cards List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(activeWorkout.exercises, key = { idx, ex -> "${ex.exerciseId}_$idx" }) { exIdx, exercise ->
                    RunnerExerciseCard(
                        exercise = exercise,
                        exerciseIndex = exIdx,
                        unitSystem = unitSystem,
                        onUpdateSet = onUpdateSet,
                        onUpdateNote = onUpdateNote,
                        onAddSet = { onAddSet(exIdx) }
                    )
                }

                item {
                    OutlinedButton(
                        onClick = { showAddExerciseSheet = true },
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("runner_add_exercise_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = ElectricLime)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Exercise", color = Color.White)
                    }
                }
            }

            // Sticky Bottom Rest Timer Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = ObsidianCard,
                border = BorderStroke(1.dp, ObsidianBorder)
            ) {
                if (activeWorkout.restSecondsRemaining > 0) {
                    val restProgress = if (activeWorkout.restTotalSeconds > 0) {
                        activeWorkout.restSecondsRemaining.toFloat() / activeWorkout.restTotalSeconds.toFloat()
                    } else 0f
                    Column(modifier = Modifier.fillMaxWidth()) {
                        LinearProgressIndicator(
                            progress = { restProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp),
                            color = ElectricLime,
                            trackColor = ObsidianBorder
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = onSkipRest,
                                modifier = Modifier.testTag("runner_skip_rest")
                            ) {
                                Text("Skip Rest", color = Color(0xFF9AA39D))
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Timer, contentDescription = null, tint = ElectricLime, modifier = Modifier.size(20.dp))
                                Text(
                                    text = FitnessCalculators.formatDurationMmSs(activeWorkout.restSecondsRemaining.toLong()),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = ElectricLime
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    onClick = { onAddRestSeconds(15) },
                                    shape = CircleShape,
                                    color = ObsidianElevated,
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 40.dp)
                                        .testTag("runner_rest_plus15")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text("+15s", color = Color.White, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                IconButton(onClick = onToggleRestPause) {
                                    Icon(
                                        imageVector = if (activeWorkout.restPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                        contentDescription = if (activeWorkout.restPaused) "Resume rest" else "Pause rest",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Quick Rest Timer",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF9AA39D)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(60, 90, 120).forEach { sec ->
                                Surface(
                                    onClick = { onStartRest(sec) },
                                    shape = CircleShape,
                                    color = ObsidianElevated,
                                    modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text("${sec}s", color = ElectricLime, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDiscardConfirm) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirm = false },
            title = { Text("End Workout Session?") },
            text = { Text("You can save your completed sets now or discard this active session.") },
            confirmButton = {
                Button(onClick = {
                    showDiscardConfirm = false
                    onFinishWorkout()
                }) { Text("Save & Finish") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { showDiscardConfirm = false }) { Text("Resume") }
                    TextButton(onClick = {
                        showDiscardConfirm = false
                        onDiscardWorkout()
                    }) { Text("Discard", color = MaterialTheme.colorScheme.error) }
                }
            }
        )
    }

    if (showAddExerciseSheet) {
        ModalBottomSheet(onDismissRequest = { showAddExerciseSheet = false }) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("Add Exercise to Session", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.height(360.dp)
                ) {
                    items(ForgeCatalogData.exercises, key = { it.id }) { ex ->
                        ForgeCard(
                            onClick = {
                                onAddExercise(ex)
                                showAddExerciseSheet = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(ex.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${ex.primaryMuscle} · ${ex.equipment}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RunnerExerciseCard(
    exercise: ActiveWorkoutExercise,
    exerciseIndex: Int,
    unitSystem: UnitSystem,
    onUpdateSet: (Int, Int, Double?, Int?, Int?, SetKind?, Boolean) -> Unit,
    onUpdateNote: (Int, String) -> Unit,
    onAddSet: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Column {
                Text(exercise.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(exercise.muscles, style = MaterialTheme.typography.labelSmall, color = ElectricLime)
            }

            OutlinedTextField(
                value = exercise.note,
                onValueChange = { onUpdateNote(exerciseIndex, it) },
                placeholder = { Text("Add form cue or grip note...", style = MaterialTheme.typography.bodySmall) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Table Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("SET", modifier = Modifier.weight(0.9f), style = MaterialTheme.typography.labelSmall, color = Color(0xFF9AA39D))
                Text(unitSystem.weightUnit.uppercase(), modifier = Modifier.weight(1.2f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = Color(0xFF9AA39D))
                Text("REPS", modifier = Modifier.weight(1.0f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = Color(0xFF9AA39D))
                Text("RPE", modifier = Modifier.weight(0.9f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = Color(0xFF9AA39D))
                Text("DONE", modifier = Modifier.width(48.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = Color(0xFF9AA39D))
            }

            exercise.sets.forEachIndexed { setIdx, set ->
                var weightInput by remember(exerciseIndex, setIdx, unitSystem) {
                    mutableStateOf(FitnessCalculators.formatWeightNumberOnly(set.weightKg, unitSystem))
                }
                var repsInput by remember(exerciseIndex, setIdx) { mutableStateOf(set.reps.toString()) }
                var rpeInput by remember(exerciseIndex, setIdx) { mutableStateOf(set.rpe.toString()) }

                val rowBg = if (set.completed) ElectricLime.copy(alpha = 0.12f) else ObsidianElevated
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(rowBg)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Tap set tag to cycle WU -> WRK -> DS
                    val kindColor = when (set.kind) {
                        SetKind.WARMUP -> ProteinBlue
                        SetKind.WORKING -> ElectricLime
                        SetKind.DROP -> CoralAccent
                    }
                    Box(
                        modifier = Modifier
                            .weight(0.9f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(kindColor.copy(alpha = 0.18f))
                            .clickable {
                                val nextKind = when (set.kind) {
                                    SetKind.WARMUP -> SetKind.WORKING
                                    SetKind.WORKING -> SetKind.DROP
                                    SetKind.DROP -> SetKind.WARMUP
                                }
                                onUpdateSet(exerciseIndex, setIdx, null, null, null, nextKind, false)
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${set.setNumber} ${set.kind.shortTag}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = kindColor
                        )
                    }

                    CompactNumericCell(
                        value = weightInput,
                        onValueChange = { raw ->
                            val clean = raw.filter { it.isDigit() || it == '.' }.take(6)
                            weightInput = clean
                            clean.toDoubleOrNull()?.let { v ->
                                val kg = FitnessCalculators.displayToKg(v, unitSystem)
                                onUpdateSet(exerciseIndex, setIdx, kg, null, null, null, false)
                            }
                        },
                        modifier = Modifier.weight(1.2f)
                    )

                    CompactNumericCell(
                        value = repsInput,
                        onValueChange = { raw ->
                            val clean = raw.filter { it.isDigit() }.take(3)
                            repsInput = clean
                            clean.toIntOrNull()?.let { r ->
                                onUpdateSet(exerciseIndex, setIdx, null, r, null, null, false)
                            }
                        },
                        modifier = Modifier.weight(1.0f)
                    )

                    CompactNumericCell(
                        value = rpeInput,
                        onValueChange = { raw ->
                            val clean = raw.filter { it.isDigit() }.take(2)
                            rpeInput = clean
                            clean.toIntOrNull()?.let { rpe ->
                                onUpdateSet(exerciseIndex, setIdx, null, null, rpe.coerceIn(1, 10), null, false)
                            }
                        },
                        modifier = Modifier.weight(0.9f)
                    )

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (set.completed) ElectricLime else ObsidianCard)
                            .clickable {
                                onUpdateSet(exerciseIndex, setIdx, null, null, null, null, true)
                            }
                            .testTag("runner_check_${exerciseIndex}_${setIdx}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Complete set ${set.setNumber}",
                            tint = if (set.completed) CharcoalInk else Color(0xFF9AA39D),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            TextButton(
                onClick = onAddSet,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .testTag("runner_add_set_$exerciseIndex")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = ElectricLime, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Set", color = ElectricLime)
            }
        }
    }
}

@Composable
private fun CompactNumericCell(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ObsidianCard)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            ),
            cursorBrush = SolidColor(ElectricLime),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )
    }
}

@Composable
fun WorkoutCompleteCelebrationDialog(
    summary: CompletedWorkoutSummary,
    unitSystem: UnitSystem,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(30.dp),
            color = ObsidianCard,
            border = BorderStroke(1.dp, ObsidianBorder)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Confetti Canvas backdrop
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                ) {
                    val confettiPoints = listOf(
                        Triple(0.12f, 0.18f, ElectricLime),
                        Triple(0.28f, 0.12f, CoralAccent),
                        Triple(0.75f, 0.16f, ProteinBlue),
                        Triple(0.88f, 0.25f, ElectricLime),
                        Triple(0.18f, 0.45f, FatEmerald),
                        Triple(0.84f, 0.52f, CoralAccent),
                        Triple(0.50f, 0.08f, ElectricLime),
                        Triple(0.64f, 0.22f, FatEmerald)
                    )
                    confettiPoints.forEach { (fx, fy, color) ->
                        drawCircle(
                            color = color.copy(alpha = 0.85f),
                            radius = 6.dp.toPx(),
                            center = Offset(size.width * fx, size.height * fy)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier.size(124.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(124.dp)) {
                            val stroke = 12.dp.toPx()
                            val inset = stroke / 2f
                            drawArc(
                                color = ObsidianBorder,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - stroke, size.height - stroke),
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = ElectricLime,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - stroke, size.height - stroke),
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Goal closed",
                            tint = ElectricLime,
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    Text(
                        text = if (summary.isNewGoalClosed) "Move goal closed!" else "Workout Logged!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = summary.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFB5BDB8)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CelebrationMetric("TIME", FitnessCalculators.formatDurationReadable(summary.durationSec))
                        CelebrationMetric("SETS", "${summary.completedSets}")
                        CelebrationMetric("VOLUME", FitnessCalculators.formatWeight(summary.totalVolumeKg, unitSystem))
                        CelebrationMetric("KCAL", "${summary.estimatedCalories}")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val shareText = "Just finished ${summary.title} on Forge Fitness — " +
                                    "${summary.completedSets} sets, ${FitnessCalculators.formatWeight(summary.totalVolumeKg, unitSystem)} volume, " +
                                    "${summary.estimatedCalories} kcal burned!"
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share Workout"))
                            },
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, ObsidianBorder),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 52.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share", color = Color.White)
                        }
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = CharcoalInk),
                            modifier = Modifier
                                .weight(1.3f)
                                .defaultMinSize(minHeight = 52.dp)
                                .testTag("celebration_done_button")
                        ) {
                            Text("Done", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CelebrationMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = ElectricLime, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF9AA39D))
    }
}
