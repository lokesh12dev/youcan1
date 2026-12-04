package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.authStateFlow
import com.example.core.configureAppCheck
import com.example.core.signOutUser
import com.example.data.ai.ForgeAiService
import com.example.data.model.AppThemeMode
import com.example.data.model.UnitSystem
import com.example.data.repository.ForgeRepository
import com.example.ui.ForgeViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnAndGymsScreen
import com.example.ui.screens.LiveWorkoutRunnerScreen
import com.example.ui.screens.NutritionHubScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TrainAndLibraryScreen
import com.example.ui.screens.WorkoutCompleteCelebrationDialog
import com.example.ui.theme.ForgeFitnessTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

private enum class ForgeNavTab(
    val label: String,
    val icon: ImageVector,
    val tag: String
) {
    HOME("Home", Icons.Default.Home, "nav_home"),
    TRAIN("Train", Icons.Default.FitnessCenter, "nav_train"),
    NUTRITION("Nutrition", Icons.Default.Restaurant, "nav_nutrition"),
    LEARN("Learn", Icons.AutoMirrored.Filled.MenuBook, "nav_learn"),
    PROFILE("Profile", Icons.Default.Person, "nav_profile")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must execute BEFORE any Firebase.ai / Firestore / ViewModel calls
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            ForgeAppRoot()
        }
    }
}

@Composable
private fun ForgeAppRoot() {
    val authFlow = remember { Firebase.auth.authStateFlow() }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val user = currentUser
    if (user == null) {
        ForgeFitnessTheme(themeMode = AppThemeMode.DARK) {
            AuthScreen()
        }
    } else {
        key(user.uid) {
            AuthenticatedForgeShell(
                userId = user.uid,
                userDisplayName = user.displayName.orEmpty().ifBlank { "Athlete" },
                userEmail = user.email.orEmpty()
            )
        }
    }
}

@Composable
private fun AuthenticatedForgeShell(
    userId: String,
    userDisplayName: String,
    userEmail: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: ForgeViewModel = viewModel(
        key = userId,
        factory = viewModelFactory {
            initializer {
                ForgeViewModel(
                    repository = ForgeRepository(context.applicationContext),
                    aiService = ForgeAiService(),
                    currentUserId = userId,
                    initialDisplayName = userDisplayName
                )
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val themeMode = AppThemeMode.fromRaw(uiState.profile.themeMode)
    val unitSystem = UnitSystem.fromRaw(uiState.profile.unitSystem)
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var pendingNutritionSubTab by remember { mutableIntStateOf(-1) }
    var pendingLearnSubTab by remember { mutableIntStateOf(-1) }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    ForgeFitnessTheme(themeMode = themeMode) {
        when {
            uiState.showOnboardingOverlay -> {
                OnboardingScreen(
                    initialProfile = uiState.profile,
                    onSkip = { viewModel.skipOnboarding() },
                    onComplete = { name, goal, level, units, heightCm, currentKg, targetKg, cal, p, c, f ->
                        viewModel.saveProfileSettings(
                            displayName = name,
                            goal = goal,
                            experienceLevel = level,
                            unitSystem = units,
                            themeMode = themeMode,
                            heightCm = heightCm,
                            currentWeightKg = currentKg,
                            targetWeightKg = targetKg,
                            dailyCalorieGoal = cal,
                            proteinGoalG = p,
                            carbsGoalG = c,
                            fatGoalG = f,
                            onboardingCompleted = true,
                            successMessage = "Welcome to Forge Fitness, $name!"
                        )
                    }
                )
            }

            uiState.activeWorkout != null -> {
                LiveWorkoutRunnerScreen(
                    activeWorkout = uiState.activeWorkout!!,
                    unitSystem = unitSystem,
                    onUpdateSet = { exIdx, setIdx, w, reps, rpe, kind, toggle ->
                        viewModel.updateActiveSet(exIdx, setIdx, w, reps, rpe, kind, toggle)
                    },
                    onUpdateNote = { exIdx, note -> viewModel.updateActiveExerciseNote(exIdx, note) },
                    onAddSet = { exIdx -> viewModel.addSetToActiveExercise(exIdx) },
                    onAddExercise = { ex -> viewModel.addExerciseToActiveWorkout(ex) },
                    onStartRest = { sec -> viewModel.startRestTimer(sec) },
                    onAddRestSeconds = { delta -> viewModel.addRestSeconds(delta) },
                    onToggleRestPause = { viewModel.toggleRestPause() },
                    onSkipRest = { viewModel.skipRestTimer() },
                    onFinishWorkout = { viewModel.finishActiveWorkout() },
                    onDiscardWorkout = { viewModel.discardActiveWorkout() }
                )
            }

            else -> {
                BackHandler(enabled = selectedTab != 0) {
                    selectedTab = 0
                }
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavRail = maxWidth >= 600.dp
                    val tabs = ForgeNavTab.entries

                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        bottomBar = {
                            if (!useNavRail) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ) {
                                    tabs.forEachIndexed { idx, tab ->
                                        NavigationBarItem(
                                            selected = selectedTab == idx,
                                            onClick = { selectedTab = idx },
                                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                                            label = { Text(tab.label) },
                                            modifier = Modifier.testTag(tab.tag)
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (useNavRail) {
                                NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                                    tabs.forEachIndexed { idx, tab ->
                                        NavigationRailItem(
                                            selected = selectedTab == idx,
                                            onClick = { selectedTab = idx },
                                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                                            label = { Text(tab.label) },
                                            modifier = Modifier.testTag(tab.tag)
                                        )
                                    }
                                }
                            }

                            Surface(
                                modifier = Modifier.fillMaxSize(),
                                color = MaterialTheme.colorScheme.background
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    val contentModifier = Modifier
                                        .fillMaxSize()
                                        .widthIn(max = 720.dp)

                                    when (selectedTab) {
                                        0 -> HomeScreen(
                                            uiState = uiState,
                                            onSelectDate = { viewModel.selectDate(it) },
                                            onShiftWeek = { viewModel.shiftWeek(it) },
                                            onStartFeaturedPlan = { viewModel.startWorkoutFromStarterPlan(it) },
                                            onAddWater = { viewModel.addWater(it) },
                                            onNavigateToScan = {
                                                pendingNutritionSubTab = 1
                                                selectedTab = 2
                                            },
                                            onNavigateToCoach = {
                                                pendingNutritionSubTab = 2
                                                selectedTab = 2
                                            },
                                            onNavigateToTools = {
                                                pendingLearnSubTab = 2
                                                selectedTab = 3
                                            },
                                            onNavigateToGyms = {
                                                pendingLearnSubTab = 3
                                                selectedTab = 3
                                            },
                                            onNavigateToTrain = { selectedTab = 1 },
                                            onNavigateToNutrition = {
                                                pendingNutritionSubTab = 0
                                                selectedTab = 2
                                            },
                                            modifier = contentModifier
                                        )

                                        1 -> TrainAndLibraryScreen(
                                            uiState = uiState,
                                            onStartStarterPlan = { viewModel.startWorkoutFromStarterPlan(it) },
                                            onStartCustomPlan = { viewModel.startWorkoutFromCustomPlan(it) },
                                            onStartSingleExercise = { viewModel.startWorkoutFromSingleExercise(it) },
                                            onCreateCustomPlan = { name, cat, lvl, mins, exList ->
                                                viewModel.createCustomPlan(name, cat, lvl, mins, exList)
                                            },
                                            onDeletePlan = { viewModel.deletePlan(it) },
                                            onDeleteWorkout = { viewModel.deleteWorkout(it) },
                                            modifier = contentModifier
                                        )

                                        2 -> NutritionHubScreen(
                                            uiState = uiState,
                                            initialSubTab = if (pendingNutritionSubTab >= 0) pendingNutritionSubTab else 0,
                                            onConsumeInitialSubTab = { pendingNutritionSubTab = -1 },
                                            onLogCatalogFood = { item, meal, servings ->
                                                viewModel.logFoodFromCatalog(item, meal, servings)
                                            },
                                            onLogCustomFood = { meal, name, serving, cal, p, c, f, fib, src ->
                                                viewModel.logCustomFood(meal, name, serving, cal, p, c, f, fib, src)
                                            },
                                            onDeleteFoodLog = { viewModel.deleteFoodLog(it) },
                                            onAnalyzeFoodBitmap = { bmp, mode -> viewModel.analyzeFoodBitmap(bmp, mode) },
                                            onClearAiScan = { viewModel.clearAiScanResult() },
                                            onSendCoachPrompt = { viewModel.sendCoachMessage(it) },
                                            onLogWeight = { kg, note -> viewModel.logBodyWeight(kg, note) },
                                            modifier = contentModifier
                                        )

                                        3 -> LearnAndGymsScreen(
                                            initialSubTab = if (pendingLearnSubTab >= 0) pendingLearnSubTab else 0,
                                            onConsumeInitialSubTab = { pendingLearnSubTab = -1 },
                                            onLogRecipe = { recipe, meal -> viewModel.logRecipe(recipe, meal) },
                                            modifier = contentModifier
                                        )

                                        else -> ProfileScreen(
                                            uiState = uiState,
                                            userEmail = userEmail,
                                            onUpdateTheme = { viewModel.updateThemeMode(it) },
                                            onUpdateUnits = { viewModel.updateUnitSystem(it) },
                                            onToggleNotifications = { viewModel.toggleNotifications(it) },
                                            onSaveMetricsAndGoals = { name, goal, level, h, w, tw, cal, p, c, f ->
                                                viewModel.saveProfileSettings(
                                                    displayName = name,
                                                    goal = goal,
                                                    experienceLevel = level,
                                                    unitSystem = unitSystem,
                                                    themeMode = themeMode,
                                                    heightCm = h,
                                                    currentWeightKg = w,
                                                    targetWeightKg = tw,
                                                    dailyCalorieGoal = cal,
                                                    proteinGoalG = p,
                                                    carbsGoalG = c,
                                                    fatGoalG = f,
                                                    onboardingCompleted = true
                                                )
                                            },
                                            onReopenOnboarding = { viewModel.openOnboarding() },
                                            onSignOut = {
                                                signOutUser(
                                                    credentialManager = credentialManager,
                                                    scope = scope
                                                )
                                            },
                                            modifier = contentModifier
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        uiState.completedWorkoutSummary?.let { summary ->
            WorkoutCompleteCelebrationDialog(
                summary = summary,
                unitSystem = unitSystem,
                onDismiss = { viewModel.dismissCompletedSummary() }
            )
        }
    }
}
