package com.example.ui

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.ForgeAiService
import com.example.data.catalog.ForgeCatalogData
import com.example.data.model.ActiveWorkoutExercise
import com.example.data.model.ActiveWorkoutSet
import com.example.data.model.AppThemeMode
import com.example.data.model.CoachChatMessage
import com.example.data.model.ExerciseCatalogItem
import com.example.data.model.ExperienceLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.FoodCatalogItem
import com.example.data.model.FoodLog
import com.example.data.model.MealType
import com.example.data.model.RecipeItem
import com.example.data.model.ScannedMealEstimate
import com.example.data.model.SetKind
import com.example.data.model.UiState
import com.example.data.model.UnitSystem
import com.example.data.model.UserProfile
import com.example.data.model.WaterLog
import com.example.data.model.WeightLog
import com.example.data.model.WorkoutPlan
import com.example.data.model.WorkoutSession
import com.example.data.repository.ForgeRepository
import com.example.domain.FitnessCalculators
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToLong

data class ActiveWorkoutState(
    val title: String,
    val elapsedSeconds: Long = 0L,
    val exercises: List<ActiveWorkoutExercise>,
    val restSecondsRemaining: Int = 0,
    val restTotalSeconds: Int = 90,
    val restPaused: Boolean = false,
    val sessionNotes: String = ""
) {
    val completedSetsCount: Int
        get() = exercises.sumOf { ex -> ex.sets.count { it.completed } }

    val totalSetsCount: Int
        get() = exercises.sumOf { it.sets.size }

    val totalVolumeKg: Double
        get() = exercises.sumOf { ex ->
            ex.sets.filter { it.completed }.sumOf { it.weightKg * it.reps }
        }

    val totalReps: Int
        get() = exercises.sumOf { ex ->
            ex.sets.filter { it.completed }.sumOf { it.reps }
        }
}

data class CompletedWorkoutSummary(
    val title: String,
    val durationSec: Long,
    val completedSets: Int,
    val totalReps: Int,
    val totalVolumeKg: Double,
    val estimatedCalories: Long,
    val isNewGoalClosed: Boolean
)

data class ForgeUiSnapshot(
    val profileState: UiState<UserProfile> = UiState.Loading,
    val workoutsState: UiState<List<WorkoutSession>> = UiState.Loading,
    val plansState: UiState<List<WorkoutPlan>> = UiState.Loading,
    val foodLogsState: UiState<List<FoodLog>> = UiState.Loading,
    val waterLogsState: UiState<List<WaterLog>> = UiState.Loading,
    val weightLogsState: UiState<List<WeightLog>> = UiState.Loading,
    val selectedDateKey: String = FitnessCalculators.todayDateKey(),
    val weekOffset: Int = 0,
    val showOnboardingOverlay: Boolean = false,
    val onboardingDismissedThisSession: Boolean = false,
    val activeWorkout: ActiveWorkoutState? = null,
    val completedWorkoutSummary: CompletedWorkoutSummary? = null,
    val aiScanState: UiState<ScannedMealEstimate>? = null,
    val coachMessages: List<CoachChatMessage> = listOf(
        CoachChatMessage(
            id = "welcome",
            fromUser = false,
            text = "Hello! I'm your Forge Nutrition & Training Assistant. Ask me about balancing your macros, hitting protein on Indian meals, or structuring today's workout.",
            timestampLabel = "Now"
        )
    ),
    val coachIsStreaming: Boolean = false,
    val coachError: String? = null,
    val statusBannerMessage: String? = null
) {
    val profile: UserProfile
        get() = (profileState as? UiState.Success)?.data ?: UserProfile()

    val workouts: List<WorkoutSession>
        get() = (workoutsState as? UiState.Success)?.data.orEmpty()

    val plans: List<WorkoutPlan>
        get() = (plansState as? UiState.Success)?.data.orEmpty()

    val foodLogs: List<FoodLog>
        get() = (foodLogsState as? UiState.Success)?.data.orEmpty()

    val waterLogs: List<WaterLog>
        get() = (waterLogsState as? UiState.Success)?.data.orEmpty()

    val weightLogs: List<WeightLog>
        get() = (weightLogsState as? UiState.Success)?.data.orEmpty()
}

class ForgeViewModel(
    private val repository: ForgeRepository,
    private val aiService: ForgeAiService,
    private val currentUserId: String,
    private val initialDisplayName: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgeUiSnapshot())
    val uiState: StateFlow<ForgeUiSnapshot> = _uiState.asStateFlow()

    private var elapsedTimerJob: Job? = null
    private var restTimerJob: Job? = null

    init {
        initializeProfileAndObservers()
    }

    private fun extractFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private fun initializeProfileAndObservers() {
        viewModelScope.launch {
            repository.ensureProfileInitialized(initialDisplayName)
        }

        viewModelScope.launch {
            repository.observeProfile(currentUserId)
                .catch { error ->
                    val fsErr = extractFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    _uiState.update {
                        it.copy(profileState = UiState.Error(fsErr?.localizedMessage ?: error.localizedMessage ?: "Failed to load profile"))
                    }
                }
                .collect { profile ->
                    if (profile != null) {
                        _uiState.update { current ->
                            val shouldShowOnboarding = !profile.onboardingCompleted && !current.onboardingDismissedThisSession
                            current.copy(
                                profileState = UiState.Success(profile),
                                showOnboardingOverlay = current.showOnboardingOverlay || shouldShowOnboarding
                            )
                        }
                    }
                }
        }

        viewModelScope.launch {
            repository.observeWorkouts(currentUserId)
                .catch { error ->
                    val fsErr = extractFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    _uiState.update {
                        it.copy(workoutsState = UiState.Error(fsErr?.localizedMessage ?: error.localizedMessage ?: "Failed to load workouts"))
                    }
                }
                .collect { list ->
                    _uiState.update { it.copy(workoutsState = UiState.Success(list)) }
                }
        }

        viewModelScope.launch {
            repository.observePlans(currentUserId)
                .catch { error ->
                    val fsErr = extractFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    _uiState.update {
                        it.copy(plansState = UiState.Error(fsErr?.localizedMessage ?: error.localizedMessage ?: "Failed to load plans"))
                    }
                }
                .collect { list ->
                    _uiState.update { it.copy(plansState = UiState.Success(list)) }
                }
        }

        viewModelScope.launch {
            repository.observeFoodLogs(currentUserId)
                .catch { error ->
                    val fsErr = extractFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    _uiState.update {
                        it.copy(foodLogsState = UiState.Error(fsErr?.localizedMessage ?: error.localizedMessage ?: "Failed to load food diary"))
                    }
                }
                .collect { list ->
                    _uiState.update { it.copy(foodLogsState = UiState.Success(list)) }
                }
        }

        viewModelScope.launch {
            repository.observeWaterLogs(currentUserId)
                .catch { error ->
                    val fsErr = extractFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    _uiState.update {
                        it.copy(waterLogsState = UiState.Error(fsErr?.localizedMessage ?: error.localizedMessage ?: "Failed to load hydration"))
                    }
                }
                .collect { list ->
                    _uiState.update { it.copy(waterLogsState = UiState.Success(list)) }
                }
        }

        viewModelScope.launch {
            repository.observeWeightLogs(currentUserId)
                .catch { error ->
                    val fsErr = extractFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    _uiState.update {
                        it.copy(weightLogsState = UiState.Error(fsErr?.localizedMessage ?: error.localizedMessage ?: "Failed to load weight trend"))
                    }
                }
                .collect { list ->
                    _uiState.update { it.copy(weightLogsState = UiState.Success(list)) }
                }
        }
    }

    fun selectDate(dateKey: String) {
        _uiState.update { it.copy(selectedDateKey = dateKey) }
    }

    fun shiftWeek(deltaWeeks: Int) {
        _uiState.update { current ->
            val nextOffset = current.weekOffset + deltaWeeks
            val (_, days) = FitnessCalculators.buildWeekDays(nextOffset)
            val targetDate = days.firstOrNull { it.isToday }?.dateKey ?: days.first().dateKey
            current.copy(weekOffset = nextOffset, selectedDateKey = targetDate)
        }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    fun openOnboarding() {
        _uiState.update { it.copy(showOnboardingOverlay = true) }
    }

    fun skipOnboarding() {
        val p = _uiState.value.profile
        _uiState.update {
            it.copy(showOnboardingOverlay = false, onboardingDismissedThisSession = true)
        }
        viewModelScope.launch {
            repository.updateProfile(
                displayName = p.displayName,
                goal = FitnessGoal.fromRaw(p.goal),
                experienceLevel = ExperienceLevel.fromRaw(p.experienceLevel),
                unitSystem = UnitSystem.fromRaw(p.unitSystem),
                themeMode = AppThemeMode.fromRaw(p.themeMode),
                heightCm = p.heightCm,
                currentWeightKg = p.currentWeightKg,
                targetWeightKg = p.targetWeightKg,
                dailyCalorieGoal = p.dailyCalorieGoal,
                proteinGoalG = p.proteinGoalG,
                carbsGoalG = p.carbsGoalG,
                fatGoalG = p.fatGoalG,
                onboardingCompleted = true,
                notificationsEnabled = p.notificationsEnabled
            )
        }
    }

    fun saveProfileSettings(
        displayName: String,
        goal: FitnessGoal,
        experienceLevel: ExperienceLevel,
        unitSystem: UnitSystem,
        themeMode: AppThemeMode,
        heightCm: Double,
        currentWeightKg: Double,
        targetWeightKg: Double,
        dailyCalorieGoal: Long,
        proteinGoalG: Long,
        carbsGoalG: Long,
        fatGoalG: Long,
        onboardingCompleted: Boolean = true,
        notificationsEnabled: Boolean = _uiState.value.profile.notificationsEnabled,
        successMessage: String = "Profile saved"
    ) {
        viewModelScope.launch {
            val result = repository.updateProfile(
                displayName = displayName,
                goal = goal,
                experienceLevel = experienceLevel,
                unitSystem = unitSystem,
                themeMode = themeMode,
                heightCm = heightCm,
                currentWeightKg = currentWeightKg,
                targetWeightKg = targetWeightKg,
                dailyCalorieGoal = dailyCalorieGoal,
                proteinGoalG = proteinGoalG,
                carbsGoalG = carbsGoalG,
                fatGoalG = fatGoalG,
                onboardingCompleted = onboardingCompleted,
                notificationsEnabled = notificationsEnabled
            )
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        showOnboardingOverlay = false,
                        onboardingDismissedThisSession = true,
                        statusBannerMessage = successMessage
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = err.localizedMessage ?: "Failed to save profile")
                }
            }
        }
    }

    fun updateThemeMode(mode: AppThemeMode) {
        val p = _uiState.value.profile
        saveProfileSettings(
            displayName = p.displayName,
            goal = FitnessGoal.fromRaw(p.goal),
            experienceLevel = ExperienceLevel.fromRaw(p.experienceLevel),
            unitSystem = UnitSystem.fromRaw(p.unitSystem),
            themeMode = mode,
            heightCm = p.heightCm,
            currentWeightKg = p.currentWeightKg,
            targetWeightKg = p.targetWeightKg,
            dailyCalorieGoal = p.dailyCalorieGoal,
            proteinGoalG = p.proteinGoalG,
            carbsGoalG = p.carbsGoalG,
            fatGoalG = p.fatGoalG,
            onboardingCompleted = p.onboardingCompleted,
            notificationsEnabled = p.notificationsEnabled,
            successMessage = "Theme updated to ${mode.label}"
        )
    }

    fun updateUnitSystem(unitSystem: UnitSystem) {
        val p = _uiState.value.profile
        saveProfileSettings(
            displayName = p.displayName,
            goal = FitnessGoal.fromRaw(p.goal),
            experienceLevel = ExperienceLevel.fromRaw(p.experienceLevel),
            unitSystem = unitSystem,
            themeMode = AppThemeMode.fromRaw(p.themeMode),
            heightCm = p.heightCm,
            currentWeightKg = p.currentWeightKg,
            targetWeightKg = p.targetWeightKg,
            dailyCalorieGoal = p.dailyCalorieGoal,
            proteinGoalG = p.proteinGoalG,
            carbsGoalG = p.carbsGoalG,
            fatGoalG = p.fatGoalG,
            onboardingCompleted = p.onboardingCompleted,
            notificationsEnabled = p.notificationsEnabled,
            successMessage = "Units set to ${unitSystem.weightUnit}"
        )
    }

    fun toggleNotifications(enabled: Boolean) {
        val p = _uiState.value.profile
        saveProfileSettings(
            displayName = p.displayName,
            goal = FitnessGoal.fromRaw(p.goal),
            experienceLevel = ExperienceLevel.fromRaw(p.experienceLevel),
            unitSystem = UnitSystem.fromRaw(p.unitSystem),
            themeMode = AppThemeMode.fromRaw(p.themeMode),
            heightCm = p.heightCm,
            currentWeightKg = p.currentWeightKg,
            targetWeightKg = p.targetWeightKg,
            dailyCalorieGoal = p.dailyCalorieGoal,
            proteinGoalG = p.proteinGoalG,
            carbsGoalG = p.carbsGoalG,
            fatGoalG = p.fatGoalG,
            onboardingCompleted = p.onboardingCompleted,
            notificationsEnabled = enabled,
            successMessage = if (enabled) "Reminders enabled" else "Reminders paused"
        )
    }

    // --- Live Workout Runner ---

    fun startWorkoutFromStarterPlan(plan: ForgeCatalogData.StarterPlanSpec) {
        val catalogMap = ForgeCatalogData.exercises.associateBy { it.id }
        val activeExercises = plan.exerciseIds.mapNotNull { catalogMap[it] }.map { ex ->
            exerciseItemToActive(ex)
        }
        startLiveWorkout(plan.name, activeExercises)
    }

    fun startWorkoutFromSingleExercise(item: ExerciseCatalogItem) {
        startLiveWorkout(item.name, listOf(exerciseItemToActive(item)))
    }

    @Suppress("UNCHECKED_CAST")
    fun startWorkoutFromCustomPlan(plan: WorkoutPlan) {
        val exercises = plan.exercises.mapIndexed { idx, map ->
            val name = (map["name"] as? String).orEmpty().ifBlank { "Exercise ${idx + 1}" }
            val muscles = (map["muscles"] as? String).orEmpty().ifBlank { plan.category }
            val defaultSets = ((map["sets"] as? Number)?.toInt() ?: 3).coerceIn(1, 8)
            val defaultReps = ((map["reps"] as? Number)?.toInt() ?: 10).coerceIn(1, 50)
            val defaultWeight = (map["weightKg"] as? Number)?.toDouble() ?: 20.0
            ActiveWorkoutExercise(
                exerciseId = "custom_${idx}_${name.hashCode()}",
                name = name,
                muscles = muscles,
                sets = (1..defaultSets).map { num ->
                    ActiveWorkoutSet(
                        setNumber = num,
                        kind = if (num == 1 && defaultSets >= 4) SetKind.WARMUP else SetKind.WORKING,
                        weightKg = defaultWeight,
                        reps = defaultReps,
                        rpe = 7,
                        completed = false
                    )
                }
            )
        }
        startLiveWorkout(plan.name, exercises.ifEmpty { listOf(exerciseItemToActive(ForgeCatalogData.exercises.first())) })
    }

    private fun exerciseItemToActive(item: ExerciseCatalogItem): ActiveWorkoutExercise {
        val sets = (1..item.defaultSets).map { num ->
            val isWarmup = num == 1 && item.defaultSets >= 4 && item.defaultWeightKg > 0.0
            ActiveWorkoutSet(
                setNumber = num,
                kind = if (isWarmup) SetKind.WARMUP else SetKind.WORKING,
                weightKg = if (isWarmup) (item.defaultWeightKg * 0.6) else item.defaultWeightKg,
                reps = item.defaultReps,
                rpe = if (isWarmup) 5 else 8,
                completed = false
            )
        }
        return ActiveWorkoutExercise(
            exerciseId = item.id,
            name = item.name,
            muscles = (listOf(item.primaryMuscle) + item.secondaryMuscles.take(2)).joinToString(" · "),
            sets = sets
        )
    }

    fun startLiveWorkout(title: String, exercises: List<ActiveWorkoutExercise>) {
        elapsedTimerJob?.cancel()
        restTimerJob?.cancel()
        _uiState.update {
            it.copy(
                activeWorkout = ActiveWorkoutState(
                    title = title,
                    elapsedSeconds = 0L,
                    exercises = exercises
                ),
                completedWorkoutSummary = null
            )
        }
        elapsedTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { state ->
                    val active = state.activeWorkout ?: return@update state
                    state.copy(activeWorkout = active.copy(elapsedSeconds = active.elapsedSeconds + 1L))
                }
            }
        }
    }

    fun addExerciseToActiveWorkout(item: ExerciseCatalogItem) {
        _uiState.update { state ->
            val active = state.activeWorkout ?: return@update state
            state.copy(activeWorkout = active.copy(exercises = active.exercises + exerciseItemToActive(item)))
        }
    }

    fun updateActiveExerciseNote(exerciseIndex: Int, note: String) {
        _uiState.update { state ->
            val active = state.activeWorkout ?: return@update state
            val updated = active.exercises.mapIndexed { idx, ex ->
                if (idx == exerciseIndex) ex.copy(note = note) else ex
            }
            state.copy(activeWorkout = active.copy(exercises = updated))
        }
    }

    fun addSetToActiveExercise(exerciseIndex: Int) {
        _uiState.update { state ->
            val active = state.activeWorkout ?: return@update state
            val updated = active.exercises.mapIndexed { idx, ex ->
                if (idx == exerciseIndex) {
                    val last = ex.sets.lastOrNull()
                    val nextSet = ActiveWorkoutSet(
                        setNumber = ex.sets.size + 1,
                        kind = SetKind.WORKING,
                        weightKg = last?.weightKg ?: 20.0,
                        reps = last?.reps ?: 10,
                        rpe = last?.rpe ?: 8,
                        completed = false
                    )
                    ex.copy(sets = ex.sets + nextSet)
                } else ex
            }
            state.copy(activeWorkout = active.copy(exercises = updated))
        }
    }

    fun updateActiveSet(
        exerciseIndex: Int,
        setIndex: Int,
        weightKg: Double? = null,
        reps: Int? = null,
        rpe: Int? = null,
        kind: SetKind? = null,
        toggleComplete: Boolean = false
    ) {
        var triggerRest = false
        _uiState.update { state ->
            val active = state.activeWorkout ?: return@update state
            val updated = active.exercises.mapIndexed { eIdx, ex ->
                if (eIdx != exerciseIndex) return@mapIndexed ex
                val newSets = ex.sets.mapIndexed { sIdx, set ->
                    if (sIdx != setIndex) return@mapIndexed set
                    val nextCompleted = if (toggleComplete) !set.completed else set.completed
                    if (toggleComplete && nextCompleted) triggerRest = true
                    set.copy(
                        weightKg = weightKg ?: set.weightKg,
                        reps = reps ?: set.reps,
                        rpe = rpe ?: set.rpe,
                        kind = kind ?: set.kind,
                        completed = nextCompleted
                    )
                }
                ex.copy(sets = newSets)
            }
            state.copy(activeWorkout = active.copy(exercises = updated))
        }
        if (triggerRest) {
            startRestTimer(90)
        }
    }

    fun startRestTimer(seconds: Int) {
        restTimerJob?.cancel()
        _uiState.update { state ->
            val active = state.activeWorkout ?: return@update state
            state.copy(
                activeWorkout = active.copy(
                    restSecondsRemaining = seconds,
                    restTotalSeconds = seconds,
                    restPaused = false
                )
            )
        }
        restTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                var keepRunning = true
                _uiState.update { state ->
                    val active = state.activeWorkout ?: run {
                        keepRunning = false
                        return@update state
                    }
                    if (active.restPaused) return@update state
                    val next = (active.restSecondsRemaining - 1).coerceAtLeast(0)
                    if (next == 0) keepRunning = false
                    state.copy(activeWorkout = active.copy(restSecondsRemaining = next))
                }
                if (!keepRunning) break
            }
        }
    }

    fun addRestSeconds(delta: Int) {
        _uiState.update { state ->
            val active = state.activeWorkout ?: return@update state
            val nextRemaining = (active.restSecondsRemaining + delta).coerceIn(0, 600)
            val nextTotal = maxOf(active.restTotalSeconds, nextRemaining)
            state.copy(
                activeWorkout = active.copy(
                    restSecondsRemaining = nextRemaining,
                    restTotalSeconds = nextTotal
                )
            )
        }
    }

    fun toggleRestPause() {
        _uiState.update { state ->
            val active = state.activeWorkout ?: return@update state
            state.copy(activeWorkout = active.copy(restPaused = !active.restPaused))
        }
    }

    fun skipRestTimer() {
        restTimerJob?.cancel()
        _uiState.update { state ->
            val active = state.activeWorkout ?: return@update state
            state.copy(activeWorkout = active.copy(restSecondsRemaining = 0, restPaused = false))
        }
    }

    fun discardActiveWorkout() {
        elapsedTimerJob?.cancel()
        restTimerJob?.cancel()
        _uiState.update { it.copy(activeWorkout = null) }
    }

    fun finishActiveWorkout() {
        val active = _uiState.value.activeWorkout ?: return
        elapsedTimerJob?.cancel()
        restTimerJob?.cancel()

        val durationSec = active.elapsedSeconds.coerceAtLeast(60L)
        val completedSets = active.completedSetsCount
        val totalReps = active.totalReps
        val totalVolume = active.totalVolumeKg
        val estimatedCalories = ((durationSec / 60.0) * 6.5 + completedSets * 8.0).roundToLong().coerceIn(25L, 2500L)

        val serializedExercises: List<Map<String, Any>> = active.exercises.map { ex ->
            mapOf(
                "exerciseId" to ex.exerciseId,
                "name" to ex.name,
                "muscles" to ex.muscles,
                "note" to ex.note,
                "sets" to ex.sets.map { s ->
                    mapOf(
                        "setNumber" to s.setNumber,
                        "kind" to s.kind.name,
                        "weightKg" to s.weightKg,
                        "reps" to s.reps,
                        "rpe" to s.rpe,
                        "completed" to s.completed
                    )
                }
            )
        }

        val targetDate = _uiState.value.selectedDateKey
        _uiState.update {
            it.copy(
                activeWorkout = null,
                completedWorkoutSummary = CompletedWorkoutSummary(
                    title = active.title,
                    durationSec = durationSec,
                    completedSets = completedSets,
                    totalReps = totalReps,
                    totalVolumeKg = totalVolume,
                    estimatedCalories = estimatedCalories,
                    isNewGoalClosed = completedSets > 0
                )
            )
        }

        viewModelScope.launch {
            repository.logWorkout(
                title = active.title,
                dateKey = targetDate,
                durationSec = durationSec,
                workingSets = completedSets.toLong(),
                totalReps = totalReps.toLong(),
                totalVolumeKg = totalVolume,
                estimatedCalories = estimatedCalories,
                exercises = serializedExercises,
                notes = active.sessionNotes
            ).onFailure { err ->
                _uiState.update {
                    it.copy(statusBannerMessage = err.localizedMessage ?: "Failed to sync workout")
                }
            }
        }
    }

    fun dismissCompletedSummary() {
        _uiState.update { it.copy(completedWorkoutSummary = null) }
    }

    fun deleteWorkout(workoutId: String) {
        viewModelScope.launch {
            repository.deleteWorkout(workoutId).onSuccess {
                _uiState.update { it.copy(statusBannerMessage = "Workout deleted") }
            }
        }
    }

    // --- Custom Plans ---

    fun createCustomPlan(
        name: String,
        category: String,
        difficulty: ExperienceLevel,
        estimatedMinutes: Long,
        selectedExercises: List<ExerciseCatalogItem>
    ) {
        val serialized = selectedExercises.map { ex ->
            mapOf(
                "exerciseId" to ex.id,
                "name" to ex.name,
                "muscles" to ex.primaryMuscle,
                "sets" to ex.defaultSets,
                "reps" to ex.defaultReps,
                "weightKg" to ex.defaultWeightKg
            )
        }
        viewModelScope.launch {
            repository.saveCustomPlan(
                name = name,
                category = category,
                difficulty = difficulty,
                estimatedMinutes = estimatedMinutes,
                exercises = serialized
            ).onSuccess {
                _uiState.update { it.copy(statusBannerMessage = "Saved routine: $name") }
            }.onFailure { err ->
                _uiState.update { it.copy(statusBannerMessage = err.localizedMessage ?: "Failed to save plan") }
            }
        }
    }

    fun deletePlan(planId: String) {
        viewModelScope.launch {
            repository.deletePlan(planId).onSuccess {
                _uiState.update { it.copy(statusBannerMessage = "Plan removed") }
            }
        }
    }

    // --- Nutrition, Hydration & Weight ---

    fun logFoodFromCatalog(item: FoodCatalogItem, mealType: MealType, servings: Double) {
        val factor = servings.coerceIn(0.25, 10.0)
        val servingLabel = if (factor == 1.0) item.servingDescription else "${String.format(Locale.US, "%.1f", factor)}x ${item.servingDescription}"
        logCustomFood(
            mealType = mealType,
            name = item.name,
            servingDescription = servingLabel,
            calories = (item.calories * factor).roundToLong(),
            proteinG = item.proteinG * factor,
            carbsG = item.carbsG * factor,
            fatG = item.fatG * factor,
            fiberG = item.fiberG * factor,
            sourceLabel = item.sourceLabel
        )
    }

    fun logRecipe(recipe: RecipeItem, mealType: MealType) {
        logCustomFood(
            mealType = mealType,
            name = recipe.title,
            servingDescription = "1 recipe serving",
            calories = recipe.caloriesPerServing,
            proteinG = recipe.proteinG,
            carbsG = recipe.carbsG,
            fatG = recipe.fatG,
            fiberG = recipe.fiberG,
            sourceLabel = "Forge Recipe"
        )
    }

    fun logCustomFood(
        mealType: MealType,
        name: String,
        servingDescription: String,
        calories: Long,
        proteinG: Double,
        carbsG: Double,
        fatG: Double,
        fiberG: Double,
        sourceLabel: String = "Manual"
    ) {
        val dateKey = _uiState.value.selectedDateKey
        viewModelScope.launch {
            repository.addFoodLog(
                dateKey = dateKey,
                mealType = mealType,
                name = name,
                servingDescription = servingDescription,
                calories = calories,
                proteinG = proteinG,
                carbsG = carbsG,
                fatG = fatG,
                fiberG = fiberG,
                sourceLabel = sourceLabel
            ).onSuccess {
                _uiState.update { it.copy(statusBannerMessage = "Logged $name (+$calories kcal)") }
            }.onFailure { err ->
                _uiState.update { it.copy(statusBannerMessage = err.localizedMessage ?: "Failed to log meal") }
            }
        }
    }

    fun deleteFoodLog(logId: String) {
        viewModelScope.launch {
            repository.deleteFoodLog(logId).onSuccess {
                _uiState.update { it.copy(statusBannerMessage = "Meal entry removed") }
            }
        }
    }

    fun addWater(deltaMl: Long) {
        val dateKey = _uiState.value.selectedDateKey
        viewModelScope.launch {
            repository.updateWaterIntake(dateKey, deltaMl)
                .onFailure { err ->
                    _uiState.update { it.copy(statusBannerMessage = err.localizedMessage ?: "Failed to update hydration") }
                }
        }
    }

    fun logBodyWeight(weightKg: Double, note: String = "") {
        val dateKey = _uiState.value.selectedDateKey
        viewModelScope.launch {
            repository.logWeight(dateKey, weightKg, note)
                .onSuccess {
                    _uiState.update { it.copy(statusBannerMessage = "Weight updated") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(statusBannerMessage = err.localizedMessage ?: "Failed to log weight") }
                }
        }
    }

    // --- Firebase AI Logic: Food Scanner & Coach ---

    fun analyzeFoodBitmap(bitmap: Bitmap, scanMode: String) {
        _uiState.update { it.copy(aiScanState = UiState.Loading) }
        viewModelScope.launch {
            try {
                val estimate = aiService.analyzeFoodImage(bitmap, scanMode)
                _uiState.update { it.copy(aiScanState = UiState.Success(estimate)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        aiScanState = UiState.Error(
                            e.localizedMessage ?: "Unable to analyze photo right now. Check connection and retry."
                        )
                    )
                }
            }
        }
    }

    fun clearAiScanResult() {
        _uiState.update { it.copy(aiScanState = null) }
    }

    fun sendCoachMessage(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty() || _uiState.value.coachIsStreaming) return

        val timeFmt = SimpleDateFormat("h:mm a", Locale.US)
        val nowLabel = timeFmt.format(Date())
        val userMsg = CoachChatMessage(
            id = UUID.randomUUID().toString(),
            fromUser = true,
            text = trimmed,
            timestampLabel = nowLabel
        )
        val assistantId = UUID.randomUUID().toString()
        val priorHistory = _uiState.value.coachMessages

        _uiState.update { current ->
            current.copy(
                coachMessages = current.coachMessages + userMsg + CoachChatMessage(
                    id = assistantId,
                    fromUser = false,
                    text = "",
                    timestampLabel = nowLabel
                ),
                coachIsStreaming = true,
                coachError = null
            )
        }

        val stateSnapshot = _uiState.value
        val todayLogs = stateSnapshot.foodLogs.filter { it.dateKey == stateSnapshot.selectedDateKey }
        val totals = FitnessCalculators.summarizeFoodLogs(todayLogs)
        val todayWorkouts = stateSnapshot.workouts.filter { it.dateKey == stateSnapshot.selectedDateKey }
        val profile = stateSnapshot.profile
        val contextSummary = "Goal=${FitnessGoal.fromRaw(profile.goal).label}, " +
            "Weight=${profile.currentWeightKg}kg (target ${profile.targetWeightKg}kg), " +
            "CalorieTarget=${profile.dailyCalorieGoal}kcal, LoggedToday=${totals.calories}kcal " +
            "(P:${totals.proteinG.toInt()}g/${profile.proteinGoalG}g, C:${totals.carbsG.toInt()}g/${profile.carbsGoalG}g, F:${totals.fatG.toInt()}g/${profile.fatGoalG}g), " +
            "WorkoutsToday=${todayWorkouts.size}, TotalWorkouts=${stateSnapshot.workouts.size}."

        viewModelScope.launch {
            try {
                val finalReply = aiService.streamCoachReply(
                    historyMessages = priorHistory,
                    memberContextSummary = contextSummary,
                    userPrompt = trimmed,
                    onChunk = { accumulated ->
                        _uiState.update { st ->
                            st.copy(
                                coachMessages = st.coachMessages.map { m ->
                                    if (m.id == assistantId) m.copy(text = accumulated) else m
                                }
                            )
                        }
                    }
                )
                _uiState.update { st ->
                    st.copy(
                        coachMessages = st.coachMessages.map { m ->
                            if (m.id == assistantId) m.copy(text = finalReply.ifBlank { "I couldn't generate a response. Please try asking again." }) else m
                        },
                        coachIsStreaming = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { st ->
                    st.copy(
                        coachMessages = st.coachMessages.filterNot { it.id == assistantId && it.text.isBlank() },
                        coachIsStreaming = false,
                        coachError = e.localizedMessage ?: "AI Coach couldn't respond right now. Please try again."
                    )
                }
            }
        }
    }

    override fun onCleared() {
        elapsedTimerJob?.cancel()
        restTimerJob?.cancel()
        super.onCleared()
    }
}
