package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ForgeCatalogData
import com.example.data.model.ExerciseCatalogItem
import com.example.data.model.ExperienceLevel
import com.example.data.model.UnitSystem
import com.example.data.model.WorkoutPlan
import com.example.domain.FitnessCalculators
import com.example.ui.ForgeUiSnapshot
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeTagChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedPillRow
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.LocalForgeColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainAndLibraryScreen(
    uiState: ForgeUiSnapshot,
    onStartStarterPlan: (ForgeCatalogData.StarterPlanSpec) -> Unit,
    onStartCustomPlan: (WorkoutPlan) -> Unit,
    onStartSingleExercise: (ExerciseCatalogItem) -> Unit,
    onCreateCustomPlan: (String, String, ExperienceLevel, Long, List<ExerciseCatalogItem>) -> Unit,
    onDeletePlan: (String) -> Unit,
    onDeleteWorkout: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var inspectedExercise by remember { mutableStateOf<ExerciseCatalogItem?>(null) }
    var showCreatePlanDialog by remember { mutableStateOf(false) }

    val unitSystem = UnitSystem.fromRaw(uiState.profile.unitSystem)
    val categories = remember { listOf("All", "Strength", "Cardio", "Core", "Mobility") }
    val filteredExercises = remember(searchQuery, selectedCategory) {
        ForgeCatalogData.exercises.filter { ex ->
            val matchesCat = selectedCategory == "All" || ex.category.equals(selectedCategory, ignoreCase = true)
            val q = searchQuery.trim().lowercase()
            val matchesQ = q.isEmpty() ||
                ex.name.lowercase().contains(q) ||
                ex.primaryMuscle.lowercase().contains(q) ||
                ex.equipment.lowercase().contains(q)
            matchesCat && matchesQ
        }
    }
    val personalRecords = remember(uiState.workouts) {
        FitnessCalculators.extractPersonalRecords(uiState.workouts)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Train & Library", style = MaterialTheme.typography.headlineMedium)
            Button(
                onClick = { showCreatePlanDialog = true },
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .testTag("train_new_plan_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("New Plan", style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        SegmentedPillRow(
            tabs = listOf("Library", "Plans", "History & PRs"),
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it },
            testTagPrefix = "train_tab"
        )
        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    // Featured Program Hero ("Legs & Power")
                    item {
                        val heroPlan = ForgeCatalogData.starterPlans.first()
                        Surface(
                            onClick = { onStartStarterPlan(heroPlan) },
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(196.dp)
                                .testTag("featured_legs_power_card")
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Image(
                                    painter = painterResource(id = heroPlan.imageRes),
                                    contentDescription = heroPlan.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.88f))
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    ForgeTagChip(
                                        text = "FEATURED PROGRAM",
                                        containerColor = ElectricLime,
                                        contentColor = CharcoalInk
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = heroPlan.name,
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = Color.White
                                            )
                                            Text(
                                                text = heroPlan.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFFD5DBD7)
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(ElectricLime),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = "Start ${heroPlan.name}",
                                                tint = CharcoalInk
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Search & Category Chips
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            placeholder = { Text("Search exercises, muscles, equipment...") },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("exercise_search_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(categories) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat) }
                                )
                            }
                        }
                    }

                    // Curated Exercise Cards
                    items(filteredExercises, key = { it.id }) { exercise ->
                        ExerciseCatalogCard(
                            exercise = exercise,
                            onInspect = { inspectedExercise = exercise },
                            onQuickStart = { onStartSingleExercise(exercise) }
                        )
                    }
                }
            }

            1 -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    if (uiState.plans.isNotEmpty()) {
                        item { SectionHeader(title = "My Saved Routines") }
                        items(uiState.plans, key = { it.id }) { plan ->
                            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(plan.name, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = "${plan.category} · ${plan.exercises.size} exercises · ${plan.estimatedMinutes} min",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { onDeletePlan(plan.id) }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete plan",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Button(
                                            onClick = { onStartCustomPlan(plan) },
                                            shape = CircleShape,
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                            modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                                        ) {
                                            Text("Start")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { SectionHeader(title = "Starter Programs") }
                    items(ForgeCatalogData.starterPlans, key = { it.id }) { plan ->
                        ForgeCard(
                            onClick = { onStartStarterPlan(plan) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = plan.imageRes),
                                        contentDescription = plan.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                    Column {
                                        Text(plan.name, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = plan.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        ForgeTagChip("${plan.estimatedMinutes} min · ${plan.difficulty.label}")
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(ElectricLime),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Start ${plan.name}",
                                        tint = CharcoalInk
                                    )
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item { SectionHeader(title = "Personal Records (Est. 1RM)") }
                    if (personalRecords.isEmpty()) {
                        item {
                            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Complete your first weighted workout to track Epley 1RM personal records automatically.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(personalRecords.take(8), key = { it.exerciseName }) { pr ->
                            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.EmojiEvents,
                                            contentDescription = null,
                                            tint = ElectricLime
                                        )
                                        Column {
                                            Text(pr.exerciseName, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                text = "Best: ${FitnessCalculators.formatWeight(pr.bestWeightKg, unitSystem)} × ${pr.bestReps} reps (${pr.dateKey})",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    ForgeTagChip(
                                        text = "1RM ${FitnessCalculators.formatWeight(pr.estimated1RmKg, unitSystem)}",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        SectionHeader(title = "Workout History")
                    }
                    if (uiState.workouts.isEmpty()) {
                        item {
                            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "No completed sessions yet. Launch any plan to start logging sets and rest timers.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(uiState.workouts, key = { it.id }) { session ->
                            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(session.title, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = "${session.dateKey} · ${FitnessCalculators.formatDurationReadable(session.durationSec)} · ${session.workingSets} sets · ${FitnessCalculators.formatWeight(session.totalVolumeKg, unitSystem)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onDeleteWorkout(session.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete workout",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    inspectedExercise?.let { exercise ->
        ModalBottomSheet(onDismissRequest = { inspectedExercise = null }) {
            ExerciseDetailSheetContent(
                exercise = exercise,
                onStartExercise = {
                    inspectedExercise = null
                    onStartSingleExercise(exercise)
                }
            )
        }
    }

    if (showCreatePlanDialog) {
        CreateCustomPlanDialog(
            onDismiss = { showCreatePlanDialog = false },
            onSave = { name, cat, level, selected ->
                showCreatePlanDialog = false
                onCreateCustomPlan(name, cat, level, (selected.size * 10L).coerceAtLeast(20L), selected)
            }
        )
    }
}

@Composable
private fun ExerciseCatalogCard(
    exercise: ExerciseCatalogItem,
    onInspect: () -> Unit,
    onQuickStart: () -> Unit
) {
    ForgeCard(
        onClick = onInspect,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exercise_card_${exercise.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = exercise.imageRes),
                contentDescription = exercise.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${exercise.primaryMuscle} · ${exercise.equipment} · ${exercise.defaultSets}×${exercise.defaultReps}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ForgeTagChip(exercise.category)
                    ForgeTagChip("~${exercise.estimatedKcal} kcal")
                }
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(ElectricLime)
                    .clickable(onClick = onQuickStart),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Quick start ${exercise.name}",
                    tint = CharcoalInk
                )
            }
        }
    }
}

@Composable
private fun ExerciseDetailSheetContent(
    exercise: ExerciseCatalogItem,
    onStartExercise: () -> Unit
) {
    var painFeedback by remember { mutableStateOf<String?>(null) }
    val forgeColors = LocalForgeColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(exercise.name, style = MaterialTheme.typography.headlineMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ForgeTagChip(exercise.primaryMuscle)
            ForgeTagChip(exercise.equipment)
            ForgeTagChip(exercise.difficulty.label)
        }
        Text("Setup", style = MaterialTheme.typography.titleSmall)
        Text(exercise.setup, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Text("Execution Cues", style = MaterialTheme.typography.titleSmall)
        exercise.steps.forEachIndexed { idx, step ->
            Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium)
        }

        Text("Breathing & Tempo", style = MaterialTheme.typography.titleSmall)
        Text(exercise.breathingTempo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Text("Common Mistakes", style = MaterialTheme.typography.titleSmall)
        exercise.commonMistakes.forEach { mistake ->
            Text("• $mistake", style = MaterialTheme.typography.bodyMedium, color = forgeColors.coral)
        }

        Text("Safe Substitutions", style = MaterialTheme.typography.titleSmall)
        Text(exercise.substitutions.joinToString(" · "), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        // Safe Pain-Aware Feedback Check
        ForgeCard(modifier = Modifier.fillMaxWidth()) {
            Text("How does this movement feel today?", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { painFeedback = "good" },
                    modifier = Modifier.weight(1f)
                ) { Text("Feels Strong") }
                OutlinedButton(
                    onClick = { painFeedback = "pain" },
                    modifier = Modifier.weight(1f)
                ) { Text("Sharp Pain") }
            }
            if (painFeedback == "pain") {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Safety warning",
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "Stop this exercise immediately. Never lift through sharp, radiating, or worsening joint pain. Swap to a pain-free regression (${exercise.substitutions.firstOrNull() ?: "bodyweight mobility"}) or consult a qualified physiotherapist.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            } else if (painFeedback == "good") {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Great! Focus on controlled tempo and stop 1–2 reps before form breakdown.",
                    style = MaterialTheme.typography.bodySmall,
                    color = forgeColors.fat
                )
            }
        }

        Button(
            onClick = onStartExercise,
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = CharcoalInk),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
        ) {
            Icon(Icons.Default.FitnessCenter, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Start Live Session", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun CreateCustomPlanDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, ExperienceLevel, List<ExerciseCatalogItem>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Strength") }
    var level by remember { mutableStateOf(ExperienceLevel.INTERMEDIATE) }
    val picked = remember { mutableStateListOf<ExerciseCatalogItem>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Custom Plan") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Plan Name") },
                    placeholder = { Text("e.g., Upper Body Hypertrophy") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Strength", "Cardio", "Core", "Mobility").forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Text("Select Exercises (${picked.size} chosen)", style = MaterialTheme.typography.labelLarge)
                ForgeCatalogData.exercises.forEach { ex ->
                    val checked = picked.any { it.id == ex.id }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (checked) picked.removeAll { it.id == ex.id } else picked.add(ex)
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = {
                                if (checked) picked.removeAll { it.id == ex.id } else picked.add(ex)
                            }
                        )
                        Column {
                            Text(ex.name, style = MaterialTheme.typography.bodyMedium)
                            Text(ex.primaryMuscle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && picked.isNotEmpty()) {
                        onSave(name.trim(), category, level, picked.toList())
                    }
                },
                enabled = name.isNotBlank() && picked.isNotEmpty()
            ) {
                Text("Save Plan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
