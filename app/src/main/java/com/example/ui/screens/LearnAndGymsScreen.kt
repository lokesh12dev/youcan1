package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ForgeCatalogData
import com.example.data.model.ArticleItem
import com.example.data.model.FitnessGoal
import com.example.data.model.MealType
import com.example.data.model.RecipeItem
import com.example.domain.ActivityMultiplier
import com.example.domain.BiologicalSex
import com.example.domain.FitnessCalculators
import com.example.domain.PlateLoadSide
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeTagChip
import com.example.ui.components.SegmentedPillRow
import com.example.ui.theme.CarbsAmber
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.FatEmerald
import com.example.ui.theme.LocalForgeColors
import com.example.ui.theme.ProteinBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnAndGymsScreen(
    initialSubTab: Int,
    onConsumeInitialSubTab: () -> Unit,
    onLogRecipe: (RecipeItem, MealType) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(initialSubTab.coerceIn(0, 3)) }
    LaunchedEffect(initialSubTab) {
        if (initialSubTab in 0..3) {
            selectedTab = initialSubTab
            onConsumeInitialSubTab()
        }
    }

    var activeArticle by remember { mutableStateOf<ArticleItem?>(null) }
    var activeRecipe by remember { mutableStateOf<RecipeItem?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text("Learn, Tools & Gyms", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(12.dp))
        SegmentedPillRow(
            tabs = listOf("Articles", "Recipes", "Tools", "Find Gym"),
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it },
            testTagPrefix = "learn_tab"
        )
        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTab) {
            0 -> ArticlesListTab(onOpenArticle = { activeArticle = it })
            1 -> RecipesListTab(onOpenRecipe = { activeRecipe = it })
            2 -> ValidatedCalculatorsTab()
            else -> ChennaiGymDiscoveryTab()
        }
    }

    activeArticle?.let { article ->
        ModalBottomSheet(onDismissRequest = { activeArticle = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ForgeTagChip("${article.category} · ${article.readMinutes} min read")
                Text(article.title, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "${article.author} · ${article.reviewer}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(article.summary, style = MaterialTheme.typography.bodyLarge)
                article.sections.forEach { (heading, body) ->
                    Text(heading, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(body, style = MaterialTheme.typography.bodyMedium)
                }
                ForgeCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Source & Evidence", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = article.citation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    activeRecipe?.let { recipe ->
        ModalBottomSheet(onDismissRequest = { activeRecipe = null }) {
            var chosenMeal by remember { mutableStateOf(MealType.LUNCH) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = recipe.imageRes),
                    contentDescription = recipe.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(20.dp))
                )
                Text(recipe.title, style = MaterialTheme.typography.headlineSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ForgeTagChip(recipe.regionTag)
                    ForgeTagChip(recipe.dietTag)
                    ForgeTagChip("${recipe.prepMinutes} min")
                }
                Text(
                    text = "${recipe.caloriesPerServing} kcal · P ${recipe.proteinG.toInt()}g · C ${recipe.carbsG.toInt()}g · F ${recipe.fatG.toInt()}g · Fiber ${recipe.fiberG.toInt()}g",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Allergens: ${recipe.allergens.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text("Ingredients", style = MaterialTheme.typography.titleSmall)
                recipe.ingredients.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                Text("Preparation", style = MaterialTheme.typography.titleSmall)
                recipe.steps.forEachIndexed { idx, step -> Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium) }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MealType.entries.forEach { slot ->
                        FilterChip(
                            selected = chosenMeal == slot,
                            onClick = { chosenMeal = slot },
                            label = { Text(slot.label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Button(
                    onClick = {
                        onLogRecipe(recipe, chosenMeal)
                        activeRecipe = null
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = CharcoalInk),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("recipe_log_button")
                ) {
                    Text("Log This Recipe (+${recipe.caloriesPerServing} kcal)", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun ArticlesListTab(onOpenArticle: (ArticleItem) -> Unit) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        items(ForgeCatalogData.articles, key = { it.id }) { article ->
            ForgeCard(
                onClick = { onOpenArticle(article) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("article_card_${article.id}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    ForgeTagChip("${article.category} · ${article.readMinutes} min")
                    ForgeTagChip(article.reviewer)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(article.title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = article.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun RecipesListTab(onOpenRecipe: (RecipeItem) -> Unit) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        items(ForgeCatalogData.recipes, key = { it.id }) { recipe ->
            ForgeCard(
                onClick = { onOpenRecipe(recipe) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recipe_card_${recipe.id}")
            ) {
                Image(
                    painter = painterResource(id = recipe.imageRes),
                    contentDescription = recipe.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ForgeTagChip(recipe.regionTag)
                    ForgeTagChip(recipe.dietTag)
                    ForgeTagChip("${recipe.prepMinutes} min")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(recipe.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.RestaurantMenu, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${recipe.caloriesPerServing} kcal · P ${recipe.proteinG.toInt()}g · C ${recipe.carbsG.toInt()}g · F ${recipe.fatG.toInt()}g",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun ValidatedCalculatorsTab() {
    var activeTool by remember { mutableIntStateOf(0) }
    val forgeColors = LocalForgeColors.current

    // BMI inputs
    var bmiHeight by remember { mutableStateOf("174") }
    var bmiWeight by remember { mutableStateOf("72") }

    // Mifflin-St Jeor explicit inputs (no silent assumptions!)
    var ageText by remember { mutableStateOf("") }
    var sex by remember { mutableStateOf<BiologicalSex?>(null) }
    var tdeeHeight by remember { mutableStateOf("") }
    var tdeeWeight by remember { mutableStateOf("") }
    var activity by remember { mutableStateOf(ActivityMultiplier.MODERATE) }
    var goal by remember { mutableStateOf(FitnessGoal.BUILD_MUSCLE) }

    // Epley 1RM inputs
    var rmWeight by remember { mutableStateOf("80") }
    var rmReps by remember { mutableStateOf("8") }

    // Plate Loader inputs
    var plateTarget by remember { mutableStateOf("100") }
    var barWeight by remember { mutableStateOf(20.0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("BMI", "BMR/TDEE", "1RM", "Plates").forEachIndexed { idx, label ->
                FilterChip(
                    selected = activeTool == idx,
                    onClick = { activeTool = idx },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tool_chip_$idx")
                )
            }
        }

        when (activeTool) {
            0 -> {
                val res = FitnessCalculators.calculateBmi(
                    weightKg = bmiWeight.toDoubleOrNull() ?: 0.0,
                    heightCm = bmiHeight.toDoubleOrNull() ?: 0.0
                )
                ForgeCard(modifier = Modifier.fillMaxWidth()) {
                    Text("BMI Calculator", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = bmiHeight,
                            onValueChange = { bmiHeight = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Height (cm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bmiWeight,
                            onValueChange = { bmiWeight = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Weight (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (res != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text("${res.bmi} · ${res.category}", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Healthy reference range for your height: ${res.healthyRangeKg.first}–${res.healthyRangeKg.second} kg (CDC / WHO adult BMI reference; does not distinguish muscle vs fat mass).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            1 -> {
                ForgeCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Mifflin-St Jeor BMR & TDEE", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Enter all four biological inputs explicitly — Forge never guesses your age or sex silently.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BiologicalSex.entries.forEach { s ->
                            FilterChip(
                                selected = sex == s,
                                onClick = { sex = s },
                                label = { Text(s.label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { ageText = it.filter(Char::isDigit).take(3) },
                            label = { Text("Age (yrs)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = tdeeHeight,
                            onValueChange = { tdeeHeight = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Height (cm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = tdeeWeight,
                            onValueChange = { tdeeWeight = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Weight (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Activity Level", style = MaterialTheme.typography.labelLarge)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ActivityMultiplier.entries.forEach { act ->
                            FilterChip(
                                selected = activity == act,
                                onClick = { activity = act },
                                label = { Text(act.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val result = if (sex != null) {
                        FitnessCalculators.calculateMifflinStJeor(
                            ageYears = ageText.toIntOrNull() ?: 0,
                            sex = sex!!,
                            heightCm = tdeeHeight.toDoubleOrNull() ?: 0.0,
                            weightKg = tdeeWeight.toDoubleOrNull() ?: 0.0,
                            activity = activity,
                            goal = goal
                        )
                    } else null

                    if (result != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = forgeColors.elevatedSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("BMR: ${result.bmr} kcal · Maintenance TDEE: ${result.tdee} kcal", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Target: ${result.targetCalories} kcal · P ${result.proteinG}g · C ${result.carbsG}g · F ${result.fatG}g",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(result.formulaCitation, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        Text(
                            text = "Select Male/Female and fill Age (13–100), Height (cm), and Weight (kg) to calculate.",
                            style = MaterialTheme.typography.bodySmall,
                            color = forgeColors.coral
                        )
                    }
                }
            }

            2 -> {
                val res = FitnessCalculators.calculateEpley1Rm(
                    weight = rmWeight.toDoubleOrNull() ?: 0.0,
                    reps = rmReps.toIntOrNull() ?: 0
                )
                ForgeCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Epley 1-Rep Max Calculator", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = rmWeight,
                            onValueChange = { rmWeight = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Load (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = rmReps,
                            onValueChange = { rmReps = it.filter(Char::isDigit).take(2) },
                            label = { Text("Reps") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (res != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Estimated 1RM: ${res.estimated1Rm} kg", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                        if (res.warningMessage != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(res.warningMessage, style = MaterialTheme.typography.bodySmall, color = forgeColors.coral)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        res.percentages.forEach { (pct, load) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("$pct% of 1RM", style = MaterialTheme.typography.bodyMedium)
                                Text("$load kg", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            else -> {
                val plateRes = FitnessCalculators.calculateBarbellPlates(
                    targetWeightKg = plateTarget.toDoubleOrNull() ?: 20.0,
                    barWeightKg = barWeight
                )
                ForgeCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Barbell Plate Loader", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = plateTarget,
                        onValueChange = { plateTarget = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Target Total Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(20.0 to "20 kg Olympic Bar", 15.0 to "15 kg Women's Bar").forEach { (bw, label) ->
                            FilterChip(
                                selected = barWeight == bw,
                                onClick = { barWeight = bw },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    BarbellDiagramCanvas(perSidePlates = plateRes.perSidePlates)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Achievable Load: ${plateRes.achievableWeightKg} kg (${plateRes.barWeightKg} kg bar)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (plateRes.perSidePlates.isEmpty()) {
                        Text("Empty bar — no plates needed.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        val summary = plateRes.perSidePlates.joinToString(" + ") { "${it.count}×${it.plateWeightKg}kg" }
                        Text("Load EACH side: $summary", style = MaterialTheme.typography.bodyMedium)
                    }
                    if (plateRes.remainderKg > 0.0) {
                        Text(
                            text = "Note: ${plateRes.remainderKg} kg below target based on standard 1.25 kg minimum plate increments.",
                            style = MaterialTheme.typography.labelSmall,
                            color = forgeColors.coral
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun BarbellDiagramCanvas(perSidePlates: List<PlateLoadSide>) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
    ) {
        val midY = size.height / 2f
        val barThickness = 10.dp.toPx()
        // Steel barbell shaft
        drawRoundRect(
            color = Color(0xFF8C948F),
            topLeft = Offset(12.dp.toPx(), midY - barThickness / 2f),
            size = Size(size.width - 24.dp.toPx(), barThickness),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Draw symmetrical plates on left and right sleeves
        val expandedPlates = perSidePlates.flatMap { side -> List(side.count) { side.plateWeightKg } }
        var offsetFromCollar = 0f
        val leftCollarX = size.width * 0.28f
        val rightCollarX = size.width * 0.72f

        expandedPlates.take(6).forEach { kg ->
            val plateColor = when (kg) {
                25.0 -> DangerRed
                20.0 -> ProteinBlue
                15.0 -> CarbsAmber
                10.0 -> FatEmerald
                5.0 -> Color(0xFFE5E7EB)
                else -> CoralAccent
            }
            val heightRatio = when {
                kg >= 20.0 -> 0.88f
                kg >= 15.0 -> 0.76f
                kg >= 10.0 -> 0.64f
                kg >= 5.0 -> 0.50f
                else -> 0.36f
            }
            val plateH = size.height * heightRatio
            val plateW = if (kg >= 15.0) 11.dp.toPx() else 8.dp.toPx()
            val gap = 3.dp.toPx()

            // Right sleeve plate
            drawRoundRect(
                color = plateColor,
                topLeft = Offset(rightCollarX + offsetFromCollar, midY - plateH / 2f),
                size = Size(plateW, plateH),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Left sleeve plate
            drawRoundRect(
                color = plateColor,
                topLeft = Offset(leftCollarX - offsetFromCollar - plateW, midY - plateH / 2f),
                size = Size(plateW, plateH),
                cornerRadius = CornerRadius(6f, 6f)
            )
            offsetFromCollar += plateW + gap
        }
    }
}

@Composable
private fun ChennaiGymDiscoveryTab() {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val filteredGyms = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) ForgeCatalogData.chennaiGyms
        else ForgeCatalogData.chennaiGyms.filter { gym ->
            gym.name.lowercase().contains(q) ||
                gym.locality.lowercase().contains(q) ||
                gym.pinCode.contains(q) ||
                gym.amenities.any { it.lowercase().contains(q) }
        }
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text("Search Chennai gyms by area or PIN (Adyar, 600040...)") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gym_search_input")
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Directory works without GPS permission. Unverified membership fees and live occupancy are marked honestly.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(filteredGyms, key = { it.id }) { gym ->
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(gym.name, style = MaterialTheme.typography.titleMedium)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "${gym.locality} · PIN ${gym.pinCode}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Surface(
                        onClick = {
                            val mapsUri = Uri.parse("geo:0,0?q=${Uri.encode("${gym.name}, ${gym.address}")}")
                            val intent = Intent(Intent.ACTION_VIEW, mapsUri)
                            runCatching { context.startActivity(intent) }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = ElectricLime,
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Directions, contentDescription = "Directions to ${gym.name}", tint = CharcoalInk, modifier = Modifier.size(16.dp))
                            Text("Maps", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = CharcoalInk)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(gym.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Hours: ${gym.hours}", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    gym.amenities.take(3).forEach { ForgeTagChip(it) }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LocalForgeColors.current.elevatedSurface,
                    border = BorderStroke(1.dp, LocalForgeColors.current.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Monthly Fee: ${gym.monthlyFeeStatus} · Live Occupancy: ${gym.liveOccupancyStatus}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Source: ${gym.sourceProvenance}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
