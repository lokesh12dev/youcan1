package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ForgeCatalogData
import com.example.data.model.FoodCatalogItem
import com.example.data.model.MealType
import com.example.domain.FitnessCalculators
import com.example.ui.ForgeUiSnapshot
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeTagChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedPillRow
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.LocalForgeColors
import java.util.Locale
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionHubScreen(
    uiState: ForgeUiSnapshot,
    initialSubTab: Int,
    onConsumeInitialSubTab: () -> Unit,
    onLogCatalogFood: (FoodCatalogItem, MealType, Double) -> Unit,
    onLogCustomFood: (MealType, String, String, Long, Double, Double, Double, Double, String) -> Unit,
    onDeleteFoodLog: (String) -> Unit,
    onAnalyzeFoodBitmap: (Bitmap, String) -> Unit,
    onClearAiScan: () -> Unit,
    onSendCoachPrompt: (String) -> Unit,
    onLogWeight: (Double, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(initialSubTab.coerceIn(0, 3)) }
    LaunchedEffect(initialSubTab) {
        if (initialSubTab in 0..3) {
            selectedTab = initialSubTab
            onConsumeInitialSubTab()
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var activeMealType by remember { mutableStateOf(MealType.LUNCH) }
    var inspectedFood by remember { mutableStateOf<FoodCatalogItem?>(null) }
    var showCustomFoodDialog by remember { mutableStateOf(false) }

    val dayLogs = remember(uiState.foodLogs, uiState.selectedDateKey) {
        uiState.foodLogs.filter { it.dateKey == uiState.selectedDateKey }
    }
    val dayTotals = remember(dayLogs) { FitnessCalculators.summarizeFoodLogs(dayLogs) }
    val filteredCatalog = remember(searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) ForgeCatalogData.foodCatalog
        else ForgeCatalogData.foodCatalog.filter { food ->
            food.name.lowercase().contains(q) ||
                food.category.lowercase().contains(q) ||
                food.aliases.any { it.lowercase().contains(q) } ||
                (food.barcode != null && food.barcode.contains(q))
        }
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
            Text("Nutrition", style = MaterialTheme.typography.headlineMedium)
            if (selectedTab == 0) {
                Button(
                    onClick = { showCustomFoodDialog = true },
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("nutrition_custom_food_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Custom", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        SegmentedPillRow(
            tabs = listOf("Diary", "AI Scan", "Coach", "Analysis"),
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it },
            testTagPrefix = "nutrition_tab"
        )
        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTab) {
            0 -> {
                val forgeColors = LocalForgeColors.current
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    // Compact Daily Macro Strip
                    item {
                        ForgeCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${dayTotals.calories} / ${uiState.profile.dailyCalorieGoal} kcal",
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Text(
                                        text = "Date: ${FitnessCalculators.formatDisplayDate(uiState.selectedDateKey)} · Fiber ${dayTotals.fiberG.toInt()}g",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                CompactMacroBadge("Protein", "${dayTotals.proteinG.toInt()}/${uiState.profile.proteinGoalG}g", forgeColors.protein)
                                CompactMacroBadge("Carbs", "${dayTotals.carbsG.toInt()}/${uiState.profile.carbsGoalG}g", forgeColors.carbs)
                                CompactMacroBadge("Fat", "${dayTotals.fatG.toInt()}/${uiState.profile.fatGoalG}g", forgeColors.fat)
                            }
                        }
                    }

                    // Meal Slot Picker + Search
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MealType.entries.forEach { slot ->
                                FilterChip(
                                    selected = activeMealType == slot,
                                    onClick = { activeMealType = slot },
                                    label = { Text(slot.label, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            placeholder = { Text("Search Indian & global foods (idli, paneer, eggs...)") },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("food_search_input")
                        )
                    }

                    // Logged Entries for Active Day
                    if (dayLogs.isNotEmpty()) {
                        item { SectionHeader(title = "Logged Meals (${dayLogs.size})") }
                        items(dayLogs, key = { it.id }) { entry ->
                            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            ForgeTagChip(MealType.fromRaw(entry.mealType).label)
                                            Text(
                                                text = entry.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${entry.servingDescription} · P ${entry.proteinG.toInt()}g · C ${entry.carbsG.toInt()}g · F ${entry.fatG.toInt()}g",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${entry.calories} kcal",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        IconButton(onClick = { onDeleteFoodLog(entry.id) }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete ${entry.name}",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Curated Food Database
                    item { SectionHeader(title = "Curated Indian & Global Foods") }
                    items(filteredCatalog, key = { it.id }) { item ->
                        ForgeCard(
                            onClick = { inspectedFood = item },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("food_catalog_${item.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = item.imageRes),
                                    contentDescription = item.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${item.servingDescription} · ${item.sourceLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${item.calories} kcal · P ${item.proteinG.toInt()}g · C ${item.carbsG.toInt()}g · F ${item.fatG.toInt()}g",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = { onLogCatalogFood(item, activeMealType, 1.0) },
                                    modifier = Modifier.testTag("quick_add_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Quick log ${item.name}",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                AiFoodScannerTab(
                    uiState = uiState,
                    onAnalyzeBitmap = onAnalyzeFoodBitmap,
                    onClearScan = onClearAiScan,
                    onLogFood = onLogCustomFood
                )
            }

            2 -> {
                AiNutritionCoachTab(
                    uiState = uiState,
                    onSendPrompt = onSendCoachPrompt
                )
            }

            else -> {
                NutritionAnalysisTab(
                    uiState = uiState,
                    onLogWeight = onLogWeight
                )
            }
        }
    }

    // Meal Detail Bottom Sheet (Hero photo + 2x2 Macro cards + Ingredients + Confirm & Log)
    inspectedFood?.let { food ->
        ModalBottomSheet(onDismissRequest = { inspectedFood = null }) {
            MealDetailSheetContent(
                food = food,
                defaultMealType = activeMealType,
                onConfirmLog = { mealType, servings ->
                    onLogCatalogFood(food, mealType, servings)
                    inspectedFood = null
                }
            )
        }
    }

    if (showCustomFoodDialog) {
        CustomFoodEntryDialog(
            defaultMealType = activeMealType,
            onDismiss = { showCustomFoodDialog = false },
            onSave = { mealType, name, serving, cal, p, c, f, fib ->
                showCustomFoodDialog = false
                onLogCustomFood(mealType, name, serving, cal, p, c, f, fib, "Custom Entry")
            }
        )
    }
}

@Composable
private fun CompactMacroBadge(label: String, value: String, color: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun MealDetailSheetContent(
    food: FoodCatalogItem,
    defaultMealType: MealType,
    onConfirmLog: (MealType, Double) -> Unit
) {
    var servings by remember { mutableDoubleStateOf(1.0) }
    var mealType by remember { mutableStateOf(defaultMealType) }
    val forgeColors = LocalForgeColors.current

    val scaledCal = (food.calories * servings).roundToLong()
    val scaledP = food.proteinG * servings
    val scaledC = food.carbsG * servings
    val scaledF = food.fatG * servings
    val scaledFib = food.fiberG * servings

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Image(
            painter = painterResource(id = food.imageRes),
            contentDescription = food.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(22.dp))
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(food.name, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "${food.servingDescription} · ${food.sourceLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            ForgeTagChip(
                text = "$scaledCal kcal",
                containerColor = ElectricLime,
                contentColor = CharcoalInk
            )
        }

        // Serving multiplier controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Servings", style = MaterialTheme.typography.titleSmall)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = { servings = (servings - 0.5).coerceAtLeast(0.5) },
                    shape = CircleShape,
                    color = forgeColors.elevatedSurface,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease serving", modifier = Modifier.size(18.dp))
                    }
                }
                Text(
                    text = String.format(Locale.US, "%.1fx", servings),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    onClick = { servings = (servings + 0.5).coerceAtMost(5.0) },
                    shape = CircleShape,
                    color = forgeColors.elevatedSurface,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Add, contentDescription = "Increase serving", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // 2x2 Macro Grid Cards (Protein / Carbs / Fat / Fiber)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MacroDetailCard("Protein", "${String.format(Locale.US, "%.1f", scaledP)} g", forgeColors.protein, Modifier.weight(1f))
            MacroDetailCard("Carbs", "${String.format(Locale.US, "%.1f", scaledC)} g", forgeColors.carbs, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MacroDetailCard("Fat", "${String.format(Locale.US, "%.1f", scaledF)} g", forgeColors.fat, Modifier.weight(1f))
            MacroDetailCard("Fiber", "${String.format(Locale.US, "%.1f", scaledFib)} g", forgeColors.fiber, Modifier.weight(1f))
        }

        Text("Meal Slot", style = MaterialTheme.typography.titleSmall)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MealType.entries.forEach { slot ->
                FilterChip(
                    selected = mealType == slot,
                    onClick = { mealType = slot },
                    label = { Text(slot.label, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Text("Ingredients", style = MaterialTheme.typography.titleSmall)
        food.ingredients.forEach { ing ->
            Text("• $ing", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Button(
            onClick = { onConfirmLog(mealType, servings) },
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = CharcoalInk),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .testTag("meal_detail_confirm_log")
        ) {
            Text("Confirm & Log (+$scaledCal kcal)", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun MacroDetailCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = accent, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun CustomFoodEntryDialog(
    defaultMealType: MealType,
    onDismiss: () -> Unit,
    onSave: (MealType, String, String, Long, Double, Double, Double, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var serving by remember { mutableStateOf("1 bowl") }
    var calText by remember { mutableStateOf("") }
    var proteinText by remember { mutableStateOf("") }
    var carbsText by remember { mutableStateOf("") }
    var fatText by remember { mutableStateOf("") }
    var fiberText by remember { mutableStateOf("0") }
    var mealType by remember { mutableStateOf(defaultMealType) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Custom Meal") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Food / Dish Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = serving,
                    onValueChange = { serving = it },
                    label = { Text("Serving Size") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = calText,
                    onValueChange = { calText = it.filter(Char::isDigit) },
                    label = { Text("Calories (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = proteinText,
                        onValueChange = { proteinText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Protein g") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbsText,
                        onValueChange = { carbsText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Carbs g") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fatText,
                        onValueChange = { fatText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Fat g") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fiberText,
                        onValueChange = { fiberText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Fiber g") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cal = calText.toLongOrNull() ?: 0L
                    if (name.isNotBlank() && cal > 0L) {
                        onSave(
                            mealType,
                            name.trim(),
                            serving.ifBlank { "1 serving" },
                            cal,
                            proteinText.toDoubleOrNull() ?: 0.0,
                            carbsText.toDoubleOrNull() ?: 0.0,
                            fatText.toDoubleOrNull() ?: 0.0,
                            fiberText.toDoubleOrNull() ?: 0.0
                        )
                    }
                },
                enabled = name.isNotBlank() && (calText.toLongOrNull() ?: 0L) > 0L
            ) {
                Text("Log Meal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
