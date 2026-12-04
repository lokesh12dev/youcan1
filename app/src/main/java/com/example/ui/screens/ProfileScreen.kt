package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppThemeMode
import com.example.data.model.ExperienceLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.UnitSystem
import com.example.data.model.UserProfile
import com.example.domain.FitnessCalculators
import com.example.ui.ForgeUiSnapshot
import com.example.ui.components.ForgeCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.LocalForgeColors

@Composable
fun ProfileScreen(
    uiState: ForgeUiSnapshot,
    userEmail: String,
    onUpdateTheme: (AppThemeMode) -> Unit,
    onUpdateUnits: (UnitSystem) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onSaveMetricsAndGoals: (
        displayName: String,
        goal: FitnessGoal,
        level: ExperienceLevel,
        heightCm: Double,
        currentWeightKg: Double,
        targetWeightKg: Double,
        calGoal: Long,
        proteinG: Long,
        carbsG: Long,
        fatG: Long
    ) -> Unit,
    onReopenOnboarding: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val profile = uiState.profile
    val unitSystem = UnitSystem.fromRaw(profile.unitSystem)
    val themeMode = AppThemeMode.fromRaw(profile.themeMode)
    val forgeColors = LocalForgeColors.current

    var showEditGoalsDialog by remember { mutableStateOf(false) }

    val totalWorkouts = uiState.workouts.size
    val totalMinutes = remember(uiState.workouts) {
        uiState.workouts.sumOf { it.durationSec } / 60L
    }
    val dayStreak = remember(uiState.workouts, uiState.foodLogs) {
        FitnessCalculators.calculateDayStreak(uiState.workouts, uiState.foodLogs)
    }
    val achievements = remember(totalWorkouts, dayStreak, uiState.foodLogs.size) {
        listOf(
            Triple("First Sweat", "Log 1 workout", totalWorkouts >= 1),
            Triple("Iron Habit", "5 workouts logged", totalWorkouts >= 5),
            Triple("3-Day Streak", "Active 3 days straight", dayStreak >= 3),
            Triple("Macro Tracker", "Log 5 meals", uiState.foodLogs.size >= 5)
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Header
        item {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val initials = profile.displayName
                        .split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .joinToString("") { it.first().uppercase() }
                        .ifBlank { "FF" }
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(ElectricLime),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = CharcoalInk
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.displayName.ifBlank { "Athlete" }, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = userEmail.ifBlank { "Google Account" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${FitnessGoal.fromRaw(profile.goal).label} · ${ExperienceLevel.fromRaw(profile.experienceLevel).label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3-Column Stats Pill
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = forgeColors.elevatedSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStatColumn("$totalWorkouts", "Workouts")
                        ProfileStatColumn("$dayStreak", "Day streak")
                        ProfileStatColumn("$totalMinutes", "Total min")
                    }
                }
            }
        }

        // Dynamic Achievements
        item {
            SectionHeader(title = "Achievements")
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(achievements) { (title, subtitle, unlocked) ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (unlocked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (unlocked) MaterialTheme.colorScheme.primary else forgeColors.cardBorder
                        ),
                        modifier = Modifier.width(156.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = title,
                                tint = if (unlocked) ElectricLime else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (unlocked) "Unlocked · $subtitle" else subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Body Metrics & Targets
        item {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Targets & Body Metrics", style = MaterialTheme.typography.titleMedium)
                    TextButton(
                        onClick = { showEditGoalsDialog = true },
                        modifier = Modifier.testTag("profile_edit_goals_button")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit")
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Height: ${profile.heightCm.toInt()} cm · Current: ${FitnessCalculators.formatWeight(profile.currentWeightKg, unitSystem)} · Target: ${FitnessCalculators.formatWeight(profile.targetWeightKg, unitSystem)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Daily Fuel: ${profile.dailyCalorieGoal} kcal · P ${profile.proteinGoalG}g · C ${profile.carbsGoalG}g · F ${profile.fatGoalG}g",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Preferences (Theme, Units, Notifications)
        item {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                Text("Appearance & Units", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))
                Text("Theme Mode", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = themeMode == mode,
                            onClick = { onUpdateTheme(mode) },
                            label = { Text(mode.label) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_mode_${mode.name.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Measurement Units", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UnitSystem.entries.forEach { unit ->
                        FilterChip(
                            selected = unitSystem == unit,
                            onClick = { onUpdateUnits(unit) },
                            label = { Text("${unit.name.lowercase().replaceFirstChar { it.uppercase() }} (${unit.weightUnit})") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null)
                        Column {
                            Text("Workout & Fuel Reminders", style = MaterialTheme.typography.titleSmall)
                            Text("Preference synced to your profile", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = profile.notificationsEnabled,
                        onCheckedChange = onToggleNotifications,
                        modifier = Modifier.testTag("profile_notifications_switch")
                    )
                }
            }
        }

        // Actions: Onboarding, Data Export, Sign Out
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onReopenOnboarding,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                ) {
                    Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Run Guided Setup Again")
                }

                OutlinedButton(
                    onClick = {
                        val exportSummary = buildString {
                            appendLine("{")
                            appendLine("  \"app\": \"Forge Fitness\",")
                            appendLine("  \"athlete\": \"${profile.displayName}\",")
                            appendLine("  \"goal\": \"${profile.goal}\",")
                            appendLine("  \"dailyCalorieGoal\": ${profile.dailyCalorieGoal},")
                            appendLine("  \"workoutsLogged\": ${uiState.workouts.size},")
                            appendLine("  \"foodLogsCount\": ${uiState.foodLogs.size},")
                            appendLine("  \"weightLogsCount\": ${uiState.weightLogs.size}")
                            appendLine("}")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Forge Fitness Data Export")
                            putExtra(Intent.EXTRA_TEXT, exportSummary)
                        }
                        context.startActivity(Intent.createChooser(intent, "Export Forge Fitness JSON"))
                    },
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .testTag("profile_export_data_button")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export My Fitness Data (JSON)")
                }

                Button(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .testTag("profile_sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showEditGoalsDialog) {
        EditProfileGoalsDialog(
            profile = profile,
            onDismiss = { showEditGoalsDialog = false },
            onSave = { name, goal, level, h, w, tw, cal, p, c, f ->
                showEditGoalsDialog = false
                onSaveMetricsAndGoals(name, goal, level, h, w, tw, cal, p, c, f)
            }
        )
    }
}

@Composable
private fun ProfileStatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun EditProfileGoalsDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (String, FitnessGoal, ExperienceLevel, Double, Double, Double, Long, Long, Long, Long) -> Unit
) {
    var name by remember { mutableStateOf(profile.displayName) }
    var goal by remember { mutableStateOf(FitnessGoal.fromRaw(profile.goal)) }
    var level by remember { mutableStateOf(ExperienceLevel.fromRaw(profile.experienceLevel)) }
    var heightText by remember { mutableStateOf(profile.heightCm.toInt().toString()) }
    var currentWText by remember { mutableStateOf(profile.currentWeightKg.toInt().toString()) }
    var targetWText by remember { mutableStateOf(profile.targetWeightKg.toInt().toString()) }
    var calText by remember { mutableStateOf(profile.dailyCalorieGoal.toString()) }
    var pText by remember { mutableStateOf(profile.proteinGoalG.toString()) }
    var cText by remember { mutableStateOf(profile.carbsGoalG.toString()) }
    var fText by remember { mutableStateOf(profile.fatGoalG.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile & Targets") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display Name") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Height cm") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = currentWText,
                        onValueChange = { currentWText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Weight kg") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = targetWText,
                        onValueChange = { targetWText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Target kg") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = calText,
                        onValueChange = { calText = it.filter(Char::isDigit) },
                        label = { Text("Daily kcal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = pText,
                        onValueChange = { pText = it.filter(Char::isDigit) },
                        label = { Text("Protein g") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = cText,
                        onValueChange = { cText = it.filter(Char::isDigit) },
                        label = { Text("Carbs g") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fText,
                        onValueChange = { fText = it.filter(Char::isDigit) },
                        label = { Text("Fat g") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    name.ifBlank { "Athlete" },
                    goal,
                    level,
                    heightText.toDoubleOrNull() ?: profile.heightCm,
                    currentWText.toDoubleOrNull() ?: profile.currentWeightKg,
                    targetWText.toDoubleOrNull() ?: profile.targetWeightKg,
                    calText.toLongOrNull() ?: profile.dailyCalorieGoal,
                    pText.toLongOrNull() ?: profile.proteinGoalG,
                    cText.toLongOrNull() ?: profile.carbsGoalG,
                    fText.toLongOrNull() ?: profile.fatGoalG
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
