package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class FitnessGoal(val label: String, val subtitle: String) {
    BUILD_MUSCLE("Build Muscle", "Progressive hypertrophy & surplus fuel"),
    LOSE_WEIGHT("Lose Weight", "Sustainable deficit & lean preservation"),
    STAY_FIT("Stay Fit", "Balanced strength, cardio & energy"),
    IMPROVE_STRENGTH("Improve Strength", "Compound PRs & power progression");

    companion object {
        fun fromRaw(raw: String?): FitnessGoal =
            entries.firstOrNull { it.name == raw } ?: BUILD_MUSCLE
    }
}

enum class ExperienceLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced");

    companion object {
        fun fromRaw(raw: String?): ExperienceLevel =
            entries.firstOrNull { it.name == raw } ?: INTERMEDIATE
    }
}

enum class UnitSystem(val weightUnit: String, val heightUnit: String) {
    METRIC("kg", "cm"),
    IMPERIAL("lb", "in");

    companion object {
        fun fromRaw(raw: String?): UnitSystem =
            entries.firstOrNull { it.name == raw } ?: METRIC
    }
}

enum class AppThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System");

    companion object {
        fun fromRaw(raw: String?): AppThemeMode =
            entries.firstOrNull { it.name == raw } ?: DARK
    }
}

enum class MealType(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACK("Snacks");

    companion object {
        fun fromRaw(raw: String?): MealType =
            entries.firstOrNull { it.name == raw } ?: LUNCH
    }
}

enum class SetKind(val shortTag: String, val label: String) {
    WARMUP("WU", "Warm-up"),
    WORKING("WRK", "Working"),
    DROP("DS", "Drop Set");

    companion object {
        fun fromRaw(raw: String?): SetKind =
            entries.firstOrNull { it.name == raw } ?: WORKING
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Athlete",
    val goal: String = FitnessGoal.BUILD_MUSCLE.name,
    val experienceLevel: String = ExperienceLevel.INTERMEDIATE.name,
    val unitSystem: String = UnitSystem.METRIC.name,
    val themeMode: String = AppThemeMode.DARK.name,
    val heightCm: Double = 174.0,
    val currentWeightKg: Double = 72.0,
    val targetWeightKg: Double = 70.0,
    val dailyCalorieGoal: Long = 2250L,
    val proteinGoalG: Long = 150L,
    val carbsGoalG: Long = 240L,
    val fatGoalG: Long = 70L,
    val onboardingCompleted: Boolean = false,
    val notificationsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorkoutSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val dateKey: String = "",
    val durationSec: Long = 0L,
    val workingSets: Long = 0L,
    val totalReps: Long = 0L,
    val totalVolumeKg: Double = 0.0,
    val estimatedCalories: Long = 0L,
    val exercises: List<Map<String, Any>> = emptyList(),
    val notes: String = "",
    val completed: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorkoutPlan(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val category: String = "Strength",
    val difficulty: String = ExperienceLevel.INTERMEDIATE.name,
    val estimatedMinutes: Long = 45L,
    val exercises: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FoodLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val mealType: String = MealType.LUNCH.name,
    val name: String = "",
    val servingDescription: String = "1 serving",
    val calories: Long = 0L,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val fiberG: Double = 0.0,
    val sourceLabel: String = "Curated",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WaterLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val amountMl: Long = 0L,
    val goalMl: Long = 2800L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WeightLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val weightKg: Double = 72.0,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// Domain / Catalog models

data class ExerciseCatalogItem(
    val id: String,
    val name: String,
    val category: String,
    val primaryMuscle: String,
    val secondaryMuscles: List<String>,
    val equipment: String,
    val difficulty: ExperienceLevel,
    val defaultSets: Int,
    val defaultReps: Int,
    val defaultWeightKg: Double,
    val estimatedMinutes: Int,
    val estimatedKcal: Int,
    val setup: String,
    val steps: List<String>,
    val breathingTempo: String,
    val commonMistakes: List<String>,
    val substitutions: List<String>,
    @DrawableRes val imageRes: Int
)

data class FoodCatalogItem(
    val id: String,
    val name: String,
    val aliases: List<String>,
    val category: String,
    val servingDescription: String,
    val calories: Long,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double,
    val barcode: String? = null,
    val sourceLabel: String,
    val ingredients: List<String>,
    @DrawableRes val imageRes: Int
)

data class RecipeItem(
    val id: String,
    val title: String,
    val regionTag: String,
    val dietTag: String,
    val prepMinutes: Int,
    val servings: Int,
    val caloriesPerServing: Long,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double,
    val allergens: List<String>,
    val ingredients: List<String>,
    val steps: List<String>,
    @DrawableRes val imageRes: Int
)

data class ArticleItem(
    val id: String,
    val title: String,
    val category: String,
    val readMinutes: Int,
    val author: String,
    val reviewer: String,
    val summary: String,
    val sections: List<Pair<String, String>>,
    val citation: String
)

data class GymDirectoryItem(
    val id: String,
    val name: String,
    val locality: String,
    val pinCode: String,
    val address: String,
    val hours: String,
    val amenities: List<String>,
    val sourceProvenance: String,
    val monthlyFeeStatus: String = "Unavailable (unverified)",
    val liveOccupancyStatus: String = "Unavailable"
)

data class ActiveWorkoutSet(
    val setNumber: Int,
    val kind: SetKind = SetKind.WORKING,
    val weightKg: Double = 40.0,
    val reps: Int = 10,
    val rpe: Int = 7,
    val completed: Boolean = false
)

data class ActiveWorkoutExercise(
    val exerciseId: String,
    val name: String,
    val muscles: String,
    val note: String = "",
    val sets: List<ActiveWorkoutSet>
)

data class ScannedMealEstimate(
    val dishName: String,
    val servingDescription: String,
    val calories: Long,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double,
    val ingredients: List<String>,
    val confidenceNote: String
)

data class CoachChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val timestampLabel: String
)
