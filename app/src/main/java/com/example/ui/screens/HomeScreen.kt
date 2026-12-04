package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.ForgeCatalogData
import com.example.data.model.FoodLog
import com.example.data.model.UnitSystem
import com.example.data.model.WorkoutSession
import com.example.domain.FitnessCalculators
import com.example.ui.ForgeUiSnapshot
import com.example.ui.components.CalorieArcRing
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeTagChip
import com.example.ui.components.MacroMiniRing
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.LocalForgeColors

@Composable
fun HomeScreen(
    uiState: ForgeUiSnapshot,
    onSelectDate: (String) -> Unit,
    onShiftWeek: (Int) -> Unit,
    onStartFeaturedPlan: (ForgeCatalogData.StarterPlanSpec) -> Unit,
    onAddWater: (Long) -> Unit,
    onNavigateToScan: () -> Unit,
    onNavigateToCoach: () -> Unit,
    onNavigateToTools: () -> Unit,
    onNavigateToGyms: () -> Unit,
    onNavigateToTrain: () -> Unit,
    onNavigateToNutrition: () -> Unit,
    modifier: Modifier = Modifier
) {
    val forgeColors = LocalForgeColors.current
    val profile = uiState.profile
    val unitSystem = UnitSystem.fromRaw(profile.unitSystem)
    val selectedDate = uiState.selectedDateKey
    val (weekNumber, weekDays) = remember(uiState.weekOffset) {
        FitnessCalculators.buildWeekDays(uiState.weekOffset)
    }

    val dayFoodLogs = remember(uiState.foodLogs, selectedDate) {
        uiState.foodLogs.filter { it.dateKey == selectedDate }
    }
    val dayWorkouts = remember(uiState.workouts, selectedDate) {
        uiState.workouts.filter { it.dateKey == selectedDate }
    }
    val dayWater = remember(uiState.waterLogs, selectedDate) {
        uiState.waterLogs.firstOrNull { it.dateKey == selectedDate }
    }
    val nutritionTotals = remember(dayFoodLogs) {
        FitnessCalculators.summarizeFoodLogs(dayFoodLogs)
    }
    val burnedKcal = remember(dayWorkouts) {
        dayWorkouts.sumOf { it.estimatedCalories }
    }
    val dayStreak = remember(uiState.workouts, uiState.foodLogs) {
        FitnessCalculators.calculateDayStreak(uiState.workouts, uiState.foodLogs)
    }
    val featuredPlan = remember(uiState.workouts) {
        val index = uiState.workouts.size % ForgeCatalogData.starterPlans.size
        ForgeCatalogData.starterPlans[index]
    }
    val weeklyMinutes = remember(weekDays, uiState.workouts) {
        weekDays.map { day ->
            val mins = uiState.workouts
                .filter { it.dateKey == day.dateKey }
                .sumOf { it.durationSec } / 60f
            day.dayOfWeekShort to mins
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Greeting Header + Streak Pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Welcome back,",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = profile.displayName.ifBlank { "Athlete" },
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = forgeColors.coral.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, forgeColors.coral.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "Active streak",
                            tint = forgeColors.coral,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "$dayStreak d",
                            style = MaterialTheme.typography.labelLarge,
                            color = forgeColors.coral
                        )
                    }
                }
            }
        }

        // 7-Day Calendar Strip
        item {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onShiftWeek(-1) },
                        modifier = Modifier.testTag("calendar_prev_week")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous week"
                        )
                    }
                    Text(
                        text = "Week $weekNumber · ${FitnessCalculators.formatDisplayDate(selectedDate)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = { onShiftWeek(1) },
                        modifier = Modifier.testTag("calendar_next_week")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next week"
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    weekDays.forEach { day ->
                        val isSelected = day.dateKey == selectedDate
                        val hasActivity = uiState.workouts.any { it.dateKey == day.dateKey } ||
                            uiState.foodLogs.any { it.dateKey == day.dateKey }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else Color.Transparent
                                )
                                .clickable { onSelectDate(day.dateKey) }
                                .padding(vertical = 8.dp)
                                .testTag("calendar_day_${day.dateKey}")
                        ) {
                            Text(
                                text = day.dayOfWeekShort.take(2),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = day.dayNumber,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            hasActivity && isSelected -> MaterialTheme.colorScheme.onPrimary
                                            hasActivity -> forgeColors.lime
                                            else -> Color.Transparent
                                        }
                                    )
                            )
                        }
                    }
                }
            }
        }

        // Daily Calorie Ring + Burned/Eaten + 3 Macro Rings
        item {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Daily Fuel & Macros", style = MaterialTheme.typography.titleMedium)
                    ForgeTagChip(
                        text = if (selectedDate == FitnessCalculators.todayDateKey()) "Today"
                        else FitnessCalculators.formatDisplayDate(selectedDate)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${nutritionTotals.calories}",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Eaten",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    CalorieArcRing(
                        consumed = nutritionTotals.calories,
                        goal = profile.dailyCalorieGoal,
                        ringSize = 148.dp
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$burnedKcal",
                            style = MaterialTheme.typography.titleLarge,
                            color = forgeColors.coral
                        )
                        Text(
                            text = "Burned",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MacroMiniRing(
                        label = "Protein",
                        currentG = nutritionTotals.proteinG,
                        goalG = profile.proteinGoalG,
                        accentColor = forgeColors.protein
                    )
                    MacroMiniRing(
                        label = "Carbs",
                        currentG = nutritionTotals.carbsG,
                        goalG = profile.carbsGoalG,
                        accentColor = forgeColors.carbs
                    )
                    MacroMiniRing(
                        label = "Fat",
                        currentG = nutritionTotals.fatG,
                        goalG = profile.fatGoalG,
                        accentColor = forgeColors.fat
                    )
                }
            }
        }

        // Today's Workout Hero Card
        item {
            SectionHeader(
                title = "Today's Workout",
                actionLabel = "All plans",
                onActionClick = onNavigateToTrain
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                onClick = { onStartFeaturedPlan(featuredPlan) },
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .testTag("home_start_workout_hero")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_strength_back_1796403223409),
                        contentDescription = featuredPlan.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.20f),
                                        Color.Black.copy(alpha = 0.85f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ForgeTagChip(
                                text = "${featuredPlan.category} · ${featuredPlan.estimatedMinutes} min",
                                containerColor = Color.Black.copy(alpha = 0.55f),
                                contentColor = ElectricLime
                            )
                            ForgeTagChip(
                                text = featuredPlan.difficulty.label,
                                containerColor = Color.Black.copy(alpha = 0.55f),
                                contentColor = Color.White
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = featuredPlan.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = featuredPlan.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD0D6D2)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = { onStartFeaturedPlan(featuredPlan) },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricLime,
                                    contentColor = CharcoalInk
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Start", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Quick Action Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    icon = Icons.Default.CameraAlt,
                    label = "Scan Food",
                    accent = forgeColors.lime,
                    onClick = onNavigateToScan,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_quick_scan")
                )
                QuickActionTile(
                    icon = Icons.Default.AutoAwesome,
                    label = "AI Coach",
                    accent = forgeColors.coral,
                    onClick = onNavigateToCoach,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_quick_coach")
                )
                QuickActionTile(
                    icon = Icons.Default.Calculate,
                    label = "1RM Tools",
                    accent = forgeColors.protein,
                    onClick = onNavigateToTools,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_quick_tools")
                )
                QuickActionTile(
                    icon = Icons.Default.LocationOn,
                    label = "Find Gym",
                    accent = forgeColors.fat,
                    onClick = onNavigateToGyms,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_quick_gyms")
                )
            }
        }

        // Hydration Card
        item {
            val amountMl = dayWater?.amountMl ?: 0L
            val goalMl = dayWater?.goalMl ?: 2800L
            val progress = (amountMl.toFloat() / goalMl.toFloat()).coerceIn(0f, 1f)
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(forgeColors.protein.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WaterDrop,
                                contentDescription = "Hydration",
                                tint = forgeColors.protein
                            )
                        }
                        Column {
                            Text("Hydration", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "$amountMl / $goalMl ml",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = { onAddWater(250L) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("home_add_water_250")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add 250 ml water",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "250 ml",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = forgeColors.protein,
                    trackColor = forgeColors.cardBorder
                )
            }
        }

        // Weekly Activity Insight Bar Chart
        item {
            val totalWeekMins = weeklyMinutes.sumOf { it.second.toInt() }
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Weekly Training Activity", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (totalWeekMins > 0) "$totalWeekMins active min logged this week"
                            else "Log your first session to build this week's chart",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                val maxMin = (weeklyMinutes.maxOfOrNull { it.second } ?: 0f).coerceAtLeast(30f)
                val barAccent = forgeColors.lime
                val barTrack = forgeColors.cardBorder
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                ) {
                    val count = weeklyMinutes.size.coerceAtLeast(1)
                    val slotWidth = size.width / count
                    val barWidth = (slotWidth * 0.44f).coerceAtMost(28.dp.toPx())
                    weeklyMinutes.forEachIndexed { idx, (_, mins) ->
                        val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                        drawRoundRect(
                            color = barTrack,
                            topLeft = Offset(left, 0f),
                            size = Size(barWidth, size.height),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                        val ratio = (mins / maxMin).coerceIn(0f, 1f)
                        if (ratio > 0f) {
                            val h = (size.height * ratio).coerceAtLeast(10.dp.toPx())
                            drawRoundRect(
                                color = barAccent,
                                topLeft = Offset(left, size.height - h),
                                size = Size(barWidth, h),
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    weeklyMinutes.forEach { (dayLabel, _) ->
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Text(
                                text = dayLabel.take(2),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Today's Logged Workouts & Meals
        item {
            SectionHeader(
                title = "Logged on ${FitnessCalculators.formatDisplayDate(selectedDate)}",
                actionLabel = "Open Diary",
                onActionClick = onNavigateToNutrition
            )
        }

        if (dayWorkouts.isEmpty() && dayFoodLogs.isEmpty()) {
            item {
                ForgeCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No workouts or meals logged for this date yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Start today's workout above or scan a meal to see your daily timeline here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(dayWorkouts, key = { "w_${it.id}" }) { session ->
                LoggedWorkoutRow(session = session, unitSystem = unitSystem)
            }
            items(dayFoodLogs.take(5), key = { "f_${it.id}" }) { food ->
                LoggedFoodRow(food = food)
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ForgeCard(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 84.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LoggedWorkoutRow(session: WorkoutSession, unitSystem: UnitSystem) {
    val forgeColors = LocalForgeColors.current
    ForgeCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(forgeColors.lime.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = forgeColors.lime
                    )
                }
                Column {
                    Text(session.title, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${FitnessCalculators.formatDurationReadable(session.durationSec)} · ${session.workingSets} sets · ${FitnessCalculators.formatWeight(session.totalVolumeKg, unitSystem)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            ForgeTagChip(
                text = "${session.estimatedCalories} kcal",
                containerColor = forgeColors.coral.copy(alpha = 0.16f),
                contentColor = forgeColors.coral
            )
        }
    }
}

@Composable
private fun LoggedFoodRow(food: FoodLog) {
    val forgeColors = LocalForgeColors.current
    ForgeCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(forgeColors.protein.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = null,
                        tint = forgeColors.protein
                    )
                }
                Column {
                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "P ${food.proteinG.toInt()}g · C ${food.carbsG.toInt()}g · F ${food.fatG.toInt()}g",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = "${food.calories} kcal",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
