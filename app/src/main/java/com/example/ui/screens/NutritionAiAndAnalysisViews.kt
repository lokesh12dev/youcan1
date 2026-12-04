package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ForgeCatalogData
import com.example.data.model.MealType
import com.example.data.model.ScannedMealEstimate
import com.example.data.model.UiState
import com.example.data.model.UnitSystem
import com.example.domain.FitnessCalculators
import com.example.ui.ForgeUiSnapshot
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeTagChip
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.LocalForgeColors
import java.util.Locale

@Composable
fun AiFoodScannerTab(
    uiState: ForgeUiSnapshot,
    onAnalyzeBitmap: (Bitmap, String) -> Unit,
    onClearScan: () -> Unit,
    onLogFood: (MealType, String, String, Long, Double, Double, Double, Double, String) -> Unit
) {
    val context = LocalContext.current
    var scanMode by remember { mutableStateOf("Scan Food") }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var barcodeInput by remember { mutableStateOf("") }
    var selectedMealType by remember { mutableStateOf(MealType.LUNCH) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()?.let { bmp ->
                previewBitmap = bmp
                onAnalyzeBitmap(bmp, scanMode)
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) {
            previewBitmap = bmp
            onAnalyzeBitmap(bmp, scanMode)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Scan Food", "Barcode", "Food Label").forEach { mode ->
                FilterChip(
                    selected = scanMode == mode,
                    onClick = { scanMode = mode },
                    label = { Text(mode, style = MaterialTheme.typography.labelMedium) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (scanMode == "Barcode") {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Packaged Barcode Lookup", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Enter an EAN/UPC barcode (try 8901234560011, 8901234560028, or 8901234560042) to pull curated nutrition facts, or switch to Food Label to scan any label photo with AI.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = barcodeInput,
                    onValueChange = { barcodeInput = it.filter(Char::isDigit).take(16) },
                    label = { Text("Barcode Digits") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("barcode_lookup_input")
                )
                val match = remember(barcodeInput) {
                    if (barcodeInput.length >= 6) {
                        ForgeCatalogData.foodCatalog.firstOrNull { it.barcode == barcodeInput }
                    } else null
                }
                if (match != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Matched: ${match.name}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "${match.servingDescription} · ${match.calories} kcal · P ${match.proteinG.toInt()}g · C ${match.carbsG.toInt()}g · F ${match.fatG.toInt()}g",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onLogFood(
                                selectedMealType,
                                match.name,
                                match.servingDescription,
                                match.calories,
                                match.proteinG,
                                match.carbsG,
                                match.fatG,
                                match.fiberG,
                                "Barcode Lookup"
                            )
                        },
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Log Packaged Item")
                    }
                } else if (barcodeInput.length >= 8) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Barcode not in local catalog — tap Food Label above and photograph the nutrition facts table for instant AI extraction.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = if (scanMode == "Food Label") "AI Nutrition Label Reader" else "AI Meal Photo Scanner",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (scanMode == "Food Label") {
                        "Capture or upload a nutrition facts label to extract calories, protein, carbs, fat, fiber, and ingredients."
                    } else {
                        "Capture or pick a photo of your meal — Gemini vision estimates dish name, portion, and full macros."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))
                if (previewBitmap != null) {
                    Image(
                        bitmap = previewBitmap!!.asImageBitmap(),
                        contentDescription = "Selected meal photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { cameraLauncher.launch(null) },
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = CharcoalInk),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 50.dp)
                            .testTag("scanner_take_photo_button")
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Camera", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 50.dp)
                            .testTag("scanner_pick_photo_button")
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gallery")
                    }
                }
            }

            when (val scanState = uiState.aiScanState) {
                is UiState.Loading -> {
                    ForgeCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                            Column {
                                Text("Analyzing with Gemini Vision...", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Identifying ingredients, portion size, and macro breakdown",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                is UiState.Error -> {
                    ForgeCard(
                        borderColor = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Scan Error", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(scanState.message, style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = onClearScan) { Text("Dismiss") }
                    }
                }

                is UiState.Success -> {
                    ScannedEstimateResultCard(
                        estimate = scanState.data,
                        selectedMealType = selectedMealType,
                        onSelectMealType = { selectedMealType = it },
                        onConfirmLog = { dish, serving, cal, p, c, f, fib ->
                            onLogFood(selectedMealType, dish, serving, cal, p, c, f, fib, "AI Vision Scan")
                            onClearScan()
                            previewBitmap = null
                        },
                        onDiscard = {
                            onClearScan()
                            previewBitmap = null
                        }
                    )
                }

                null -> Unit
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun ScannedEstimateResultCard(
    estimate: ScannedMealEstimate,
    selectedMealType: MealType,
    onSelectMealType: (MealType) -> Unit,
    onConfirmLog: (String, String, Long, Double, Double, Double, Double) -> Unit,
    onDiscard: () -> Unit
) {
    var dishName by remember(estimate) { mutableStateOf(estimate.dishName) }
    var serving by remember(estimate) { mutableStateOf(estimate.servingDescription) }
    var caloriesText by remember(estimate) { mutableStateOf(estimate.calories.toString()) }
    var proteinText by remember(estimate) { mutableStateOf(String.format(Locale.US, "%.1f", estimate.proteinG)) }
    var carbsText by remember(estimate) { mutableStateOf(String.format(Locale.US, "%.1f", estimate.carbsG)) }
    var fatText by remember(estimate) { mutableStateOf(String.format(Locale.US, "%.1f", estimate.fatG)) }
    var fiberText by remember(estimate) { mutableStateOf(String.format(Locale.US, "%.1f", estimate.fiberG)) }

    ForgeCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("AI Estimate Ready", style = MaterialTheme.typography.titleMedium)
            ForgeTagChip("Review & Edit")
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = estimate.confidenceNote,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = dishName,
            onValueChange = { dishName = it },
            label = { Text("Dish Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = serving,
                onValueChange = { serving = it },
                label = { Text("Portion") },
                singleLine = true,
                modifier = Modifier.weight(1.3f)
            )
            OutlinedTextField(
                value = caloriesText,
                onValueChange = { caloriesText = it.filter(Char::isDigit) },
                label = { Text("kcal") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = proteinText,
                onValueChange = { proteinText = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("P (g)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = carbsText,
                onValueChange = { carbsText = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("C (g)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = fatText,
                onValueChange = { fatText = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("F (g)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        if (estimate.ingredients.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text("Detected Ingredients", style = MaterialTheme.typography.labelLarge)
            Text(
                text = estimate.ingredients.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MealType.entries.forEach { slot ->
                FilterChip(
                    selected = selectedMealType == slot,
                    onClick = { onSelectMealType(slot) },
                    label = { Text(slot.label, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onDiscard,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
            ) { Text("Discard") }
            Button(
                onClick = {
                    onConfirmLog(
                        dishName.ifBlank { "Scanned Meal" },
                        serving.ifBlank { "1 serving" },
                        caloriesText.toLongOrNull() ?: estimate.calories,
                        proteinText.toDoubleOrNull() ?: estimate.proteinG,
                        carbsText.toDoubleOrNull() ?: estimate.carbsG,
                        fatText.toDoubleOrNull() ?: estimate.fatG,
                        fiberText.toDoubleOrNull() ?: estimate.fiberG
                    )
                },
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricLime, contentColor = CharcoalInk),
                modifier = Modifier
                    .weight(1.6f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("scanner_confirm_log_button")
            ) {
                Text("Confirm & Log", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AiNutritionCoachTab(
    uiState: ForgeUiSnapshot,
    onSendPrompt: (String) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val clipboard = LocalClipboardManager.current
    val forgeColors = LocalForgeColors.current

    val suggestions = remember {
        listOf(
            "How much protein left today?",
            "High-protein South Indian dinner ideas",
            "Pre-workout snack under 300 kcal",
            "How should I progress my squat?"
        )
    }

    LaunchedEffect(uiState.coachMessages.size) {
        if (uiState.coachMessages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.coachMessages.lastIndex)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            items(suggestions) { chip ->
                Surface(
                    onClick = { onSendPrompt(chip) },
                    shape = CircleShape,
                    color = forgeColors.elevatedSurface,
                    border = BorderStroke(1.dp, forgeColors.cardBorder)
                ) {
                    Text(
                        text = chip,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        if (uiState.coachError != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Text(
                    text = uiState.coachError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(uiState.coachMessages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 20.dp,
                            bottomStart = if (msg.fromUser) 20.dp else 6.dp,
                            bottomEnd = if (msg.fromUser) 6.dp else 20.dp
                        ),
                        color = if (msg.fromUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = if (msg.fromUser) null else BorderStroke(1.dp, forgeColors.cardBorder),
                        modifier = Modifier.fillMaxWidth(0.86f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            if (msg.text.isBlank() && !msg.fromUser) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Text("Thinking...", style = MaterialTheme.typography.bodySmall)
                                }
                            } else {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (msg.fromUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = msg.timestampLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (msg.fromUser) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!msg.fromUser && msg.text.isNotBlank()) {
                                    IconButton(
                                        onClick = { clipboard.setText(AnnotatedString(msg.text)) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy response",
                                            modifier = Modifier.size(14.dp),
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Ask Nutrition Assistant...") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("coach_message_input")
            )
            Surface(
                onClick = {
                    val prompt = inputText.trim()
                    if (prompt.isNotEmpty() && !uiState.coachIsStreaming) {
                        inputText = ""
                        onSendPrompt(prompt)
                    }
                },
                shape = CircleShape,
                color = ElectricLime,
                modifier = Modifier
                    .size(50.dp)
                    .testTag("coach_send_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send message",
                        tint = CharcoalInk
                    )
                }
            }
        }
    }
}

@Composable
fun NutritionAnalysisTab(
    uiState: ForgeUiSnapshot,
    onLogWeight: (Double, String) -> Unit
) {
    var selectedRange by remember { mutableStateOf("7D") }
    var showWeightDialog by remember { mutableStateOf(false) }

    val ranges = remember { listOf("7D", "1M", "3M", "6M", "1Y", "All") }
    val daySpan = when (selectedRange) {
        "7D" -> 7
        "1M" -> 30
        "3M" -> 90
        "6M" -> 180
        "1Y" -> 365
        else -> 3650
    }
    val cutoffKey = remember(daySpan) {
        if (daySpan >= 3650) "0000-00-00" else FitnessCalculators.dateKeyOffsetDays(-daySpan + 1)
    }
    val logsInRange = remember(uiState.foodLogs, cutoffKey) {
        uiState.foodLogs.filter { it.dateKey >= cutoffKey }
    }
    val groupedByDate = remember(logsInRange) {
        logsInRange.groupBy { it.dateKey }.toSortedMap()
    }
    val dailyCalories = remember(groupedByDate) {
        groupedByDate.values.map { list -> list.sumOf { it.calories }.toFloat() }
    }
    val dailyProtein = remember(groupedByDate) {
        groupedByDate.values.map { list -> list.sumOf { it.proteinG }.toFloat() }
    }
    val dailyCarbs = remember(groupedByDate) {
        groupedByDate.values.map { list -> list.sumOf { it.carbsG }.toFloat() }
    }
    val dailyFat = remember(groupedByDate) {
        groupedByDate.values.map { list -> list.sumOf { it.fatG }.toFloat() }
    }

    val profile = uiState.profile
    val unitSystem = UnitSystem.fromRaw(profile.unitSystem)
    val forgeColors = LocalForgeColors.current
    val latestWeightKg = uiState.weightLogs.firstOrNull()?.weightKg ?: profile.currentWeightKg
    val weightDiffKg = latestWeightKg - profile.targetWeightKg

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(ranges) { range ->
                FilterChip(
                    selected = selectedRange == range,
                    onClick = { selectedRange = range },
                    label = { Text(range) }
                )
            }
        }

        // Goal Summary Weight Card
        ForgeCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Scale, contentDescription = null, tint = forgeColors.lime)
                    Text("Goal Summary", style = MaterialTheme.typography.titleMedium)
                }
                Button(
                    onClick = { showWeightDialog = true },
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .testTag("analysis_log_weight_button")
                ) {
                    Text("Log Weight", style = MaterialTheme.typography.labelMedium)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Current", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(FitnessCalculators.formatWeight(latestWeightKg, unitSystem), style = MaterialTheme.typography.headlineSmall)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Target", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(FitnessCalculators.formatWeight(profile.targetWeightKg, unitSystem), style = MaterialTheme.typography.headlineSmall)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Delta", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val sign = if (weightDiffKg > 0.05) "+" else ""
                    Text(
                        text = "$sign${FitnessCalculators.formatWeight(weightDiffKg, unitSystem)}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (kotlin.math.abs(weightDiffKg) <= 0.5) forgeColors.fat else forgeColors.coral
                    )
                }
            }
            if (uiState.weightLogs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                val weightPoints = uiState.weightLogs.take(14).reversed().map { it.weightKg.toFloat() }
                SparklineCanvas(points = weightPoints, lineColor = forgeColors.lime, modifier = Modifier.fillMaxWidth().height(56.dp))
            }
        }

        // Macro Trend Sparklines (2x2)
        val avgCal = if (dailyCalories.isNotEmpty()) dailyCalories.average().toInt() else 0
        val avgP = if (dailyProtein.isNotEmpty()) dailyProtein.average().toInt() else 0
        val avgC = if (dailyCarbs.isNotEmpty()) dailyCarbs.average().toInt() else 0
        val avgF = if (dailyFat.isNotEmpty()) dailyFat.average().toInt() else 0

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TrendSparkCard("Avg Calories", "$avgCal kcal", dailyCalories, forgeColors.lime, Modifier.weight(1f))
            TrendSparkCard("Avg Protein", "${avgP}g / day", dailyProtein, forgeColors.protein, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TrendSparkCard("Avg Carbs", "${avgC}g / day", dailyCarbs, forgeColors.carbs, Modifier.weight(1f))
            TrendSparkCard("Avg Fat", "${avgF}g / day", dailyFat, forgeColors.fat, Modifier.weight(1f))
        }

        // Honest Real-Data Insight Card
        ForgeCard(modifier = Modifier.fillMaxWidth()) {
            Text("Real-Data Insights ($selectedRange)", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            val daysTracked = groupedByDate.size
            val insightText = if (daysTracked == 0) {
                "Log meals across multiple days to unlock calorie adherence and protein consistency insights."
            } else {
                val proteinHitDays = groupedByDate.values.count { day ->
                    day.sumOf { it.proteinG } >= profile.proteinGoalG * 0.85
                }
                "Tracked $daysTracked day(s) in this window. Average intake is $avgCal kcal/day vs your ${profile.dailyCalorieGoal} kcal target, hitting >=85% of your protein goal on $proteinHitDays/$daysTracked logged day(s)."
            }
            Text(
                text = insightText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
    }

    if (showWeightDialog) {
        var weightInput by remember {
            mutableStateOf(FitnessCalculators.formatWeightNumberOnly(latestWeightKg, unitSystem))
        }
        var noteInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showWeightDialog = false },
            title = { Text("Log Body Weight") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Weight (${unitSystem.weightUnit})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("Note (optional)") },
                        placeholder = { Text("Morning fasted weigh-in") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val raw = weightInput.toDoubleOrNull()
                        if (raw != null && raw > 0.0) {
                            val kg = FitnessCalculators.displayToKg(raw, unitSystem)
                            onLogWeight(kg, noteInput)
                            showWeightDialog = false
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showWeightDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TrendSparkCard(
    title: String,
    headline: String,
    points: List<Float>,
    accent: Color,
    modifier: Modifier = Modifier
) {
    ForgeCard(modifier = modifier) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(2.dp))
        Text(headline, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))
        SparklineCanvas(
            points = points,
            lineColor = accent,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        )
    }
}

@Composable
private fun SparklineCanvas(
    points: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val trackColor = LocalForgeColors.current.cardBorder
    Canvas(modifier = modifier) {
        drawLine(
            color = trackColor,
            start = Offset(0f, size.height - 2f),
            end = Offset(size.width, size.height - 2f),
            strokeWidth = 1.dp.toPx()
        )
        if (points.isEmpty()) return@Canvas
        if (points.size == 1) {
            drawCircle(
                color = lineColor,
                radius = 5.dp.toPx(),
                center = Offset(size.width / 2f, size.height / 2f)
            )
            return@Canvas
        }
        val minVal = points.minOrNull() ?: 0f
        val maxVal = points.maxOrNull() ?: 1f
        val span = (maxVal - minVal).takeIf { it > 0.01f } ?: 1f
        val stepX = size.width / (points.size - 1)
        val path = Path()
        points.forEachIndexed { idx, value ->
            val x = idx * stepX
            val normalized = (value - minVal) / span
            val y = size.height - 8.dp.toPx() - normalized * (size.height - 16.dp.toPx())
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            drawCircle(color = lineColor, radius = 3.5.dp.toPx(), center = Offset(x, y))
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
