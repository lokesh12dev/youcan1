package com.example.domain

import com.example.data.model.FitnessGoal
import com.example.data.model.FoodLog
import com.example.data.model.UnitSystem
import com.example.data.model.WorkoutSession
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.roundToLong

data class CalendarDayChip(
    val dateKey: String,
    val dayOfWeekShort: String,
    val dayNumber: String,
    val isToday: Boolean
)

data class BmiResult(
    val bmi: Double,
    val category: String,
    val healthyRangeKg: Pair<Double, Double>
)

enum class BiologicalSex(val label: String) {
    MALE("Male"),
    FEMALE("Female")
}

enum class ActivityMultiplier(val label: String, val factor: Double) {
    SEDENTARY("Sedentary (desk job)", 1.2),
    LIGHT("Light (1–3 days/wk)", 1.375),
    MODERATE("Moderate (3–5 days/wk)", 1.55),
    ACTIVE("Active (6–7 days/wk)", 1.725),
    ATHLETE("Very Active (2x/day)", 1.9)
}

data class TdeeMacroResult(
    val bmr: Int,
    val tdee: Int,
    val targetCalories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val formulaCitation: String = "Mifflin-St Jeor (1990) · Exact inputs required"
)

data class OneRmResult(
    val estimated1Rm: Double,
    val warningMessage: String?,
    val percentages: List<Pair<Int, Double>>
)

data class PlateLoadSide(
    val plateWeightKg: Double,
    val count: Int
)

data class PlateLoadResult(
    val targetWeightKg: Double,
    val achievableWeightKg: Double,
    val barWeightKg: Double,
    val perSidePlates: List<PlateLoadSide>,
    val remainderKg: Double
)

data class PersonalRecordEntry(
    val exerciseName: String,
    val bestWeightKg: Double,
    val bestReps: Int,
    val estimated1RmKg: Double,
    val dateKey: String
)

data class DailyNutritionTotals(
    val calories: Long,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double
)

object FitnessCalculators {

    private fun dateKeyFormatter(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun dayNameFormatter(): SimpleDateFormat =
        SimpleDateFormat("EEE", Locale.US)

    private fun dayNumberFormatter(): SimpleDateFormat =
        SimpleDateFormat("d", Locale.US)

    private fun monthDayFormatter(): SimpleDateFormat =
        SimpleDateFormat("MMM d", Locale.US)

    fun todayDateKey(): String = dateKeyFormatter().format(Date())

    fun dateKeyOffsetDays(daysFromToday: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysFromToday)
        return dateKeyFormatter().format(cal.time)
    }

    fun formatDisplayDate(dateKey: String): String {
        return try {
            val parsed = dateKeyFormatter().parse(dateKey) ?: return dateKey
            monthDayFormatter().format(parsed)
        } catch (_: Exception) {
            dateKey
        }
    }

    fun buildWeekDays(weekOffset: Int): Pair<Int, List<CalendarDayChip>> {
        val todayKey = todayDateKey()
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.add(Calendar.WEEK_OF_YEAR, weekOffset)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val diffToMonday = if (dayOfWeek == Calendar.SUNDAY) -6 else Calendar.MONDAY - dayOfWeek
        cal.add(Calendar.DAY_OF_YEAR, diffToMonday)
        val weekNumber = cal.get(Calendar.WEEK_OF_YEAR)

        val days = buildList {
            repeat(7) {
                val key = dateKeyFormatter().format(cal.time)
                add(
                    CalendarDayChip(
                        dateKey = key,
                        dayOfWeekShort = dayNameFormatter().format(cal.time).take(3),
                        dayNumber = dayNumberFormatter().format(cal.time),
                        isToday = key == todayKey
                    )
                )
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return weekNumber to days
    }

    fun kgToDisplay(kg: Double, unitSystem: UnitSystem): Double =
        if (unitSystem == UnitSystem.IMPERIAL) kg * 2.20462 else kg

    fun displayToKg(displayWeight: Double, unitSystem: UnitSystem): Double =
        if (unitSystem == UnitSystem.IMPERIAL) displayWeight / 2.20462 else displayWeight

    fun formatWeight(kg: Double, unitSystem: UnitSystem): String {
        val value = kgToDisplay(kg, unitSystem)
        val rounded = (value * 10.0).roundToInt() / 10.0
        val text = if (rounded % 1.0 == 0.0) rounded.toInt().toString() else String.format(Locale.US, "%.1f", rounded)
        return "$text ${unitSystem.weightUnit}"
    }

    fun formatWeightNumberOnly(kg: Double, unitSystem: UnitSystem): String {
        val value = kgToDisplay(kg, unitSystem)
        val rounded = (value * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else String.format(Locale.US, "%.1f", rounded)
    }

    fun formatDurationMmSs(seconds: Long): String {
        val clamped = seconds.coerceAtLeast(0L)
        val mins = clamped / 60L
        val secs = clamped % 60L
        return String.format(Locale.US, "%d:%02d", mins, secs)
    }

    fun formatDurationReadable(seconds: Long): String {
        val totalMin = (seconds.coerceAtLeast(0L) / 60L)
        val hrs = totalMin / 60L
        val mins = totalMin % 60L
        return when {
            hrs > 0 -> "${hrs}h ${mins}m"
            totalMin > 0 -> "${totalMin}m"
            else -> "${seconds.coerceAtLeast(0L)}s"
        }
    }

    fun calculateBmi(weightKg: Double, heightCm: Double): BmiResult? {
        if (weightKg <= 0.0 || heightCm <= 0.0) return null
        val heightM = heightCm / 100.0
        val bmi = weightKg / (heightM * heightM)
        val category = when {
            bmi < 18.5 -> "Underweight"
            bmi < 25.0 -> "Normal weight"
            bmi < 30.0 -> "Overweight"
            else -> "Obese"
        }
        val minHealthy = 18.5 * heightM * heightM
        val maxHealthy = 24.9 * heightM * heightM
        return BmiResult(
            bmi = (bmi * 10.0).roundToInt() / 10.0,
            category = category,
            healthyRangeKg = ((minHealthy * 10.0).roundToInt() / 10.0) to ((maxHealthy * 10.0).roundToInt() / 10.0)
        )
    }

    fun calculateMifflinStJeor(
        ageYears: Int,
        sex: BiologicalSex,
        heightCm: Double,
        weightKg: Double,
        activity: ActivityMultiplier,
        goal: FitnessGoal
    ): TdeeMacroResult? {
        if (ageYears !in 13..100 || heightCm < 90.0 || weightKg < 25.0) return null
        val base = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * ageYears)
        val bmr = if (sex == BiologicalSex.MALE) base + 5.0 else base - 161.0
        val tdee = bmr * activity.factor
        val targetCalories = when (goal) {
            FitnessGoal.LOSE_WEIGHT -> (tdee - 400.0).coerceAtLeast(1200.0)
            FitnessGoal.BUILD_MUSCLE -> tdee + 250.0
            FitnessGoal.IMPROVE_STRENGTH -> tdee + 150.0
            FitnessGoal.STAY_FIT -> tdee
        }.roundToInt()

        val proteinFactor = when (goal) {
            FitnessGoal.BUILD_MUSCLE, FitnessGoal.IMPROVE_STRENGTH -> 1.8
            FitnessGoal.LOSE_WEIGHT -> 2.0
            FitnessGoal.STAY_FIT -> 1.5
        }
        val proteinG = (weightKg * proteinFactor).roundToInt().coerceIn(50, 320)
        val fatG = ((targetCalories * 0.25) / 9.0).roundToInt().coerceIn(30, 180)
        val remainingCal = (targetCalories - (proteinG * 4) - (fatG * 9)).coerceAtLeast(100)
        val carbsG = (remainingCal / 4.0).roundToInt()

        return TdeeMacroResult(
            bmr = bmr.roundToInt(),
            tdee = tdee.roundToInt(),
            targetCalories = targetCalories,
            proteinG = proteinG,
            carbsG = carbsG,
            fatG = fatG
        )
    }

    fun estimateOnboardingTargets(
        heightCm: Double,
        weightKg: Double,
        goal: FitnessGoal
    ): Triple<Long, Triple<Long, Long, Long>, String> {
        val maintenance = (weightKg * 30.0).coerceIn(1500.0, 3600.0)
        val calories = when (goal) {
            FitnessGoal.LOSE_WEIGHT -> (maintenance - 380.0).coerceAtLeast(1350.0)
            FitnessGoal.BUILD_MUSCLE -> maintenance + 260.0
            FitnessGoal.IMPROVE_STRENGTH -> maintenance + 150.0
            FitnessGoal.STAY_FIT -> maintenance
        }.roundToLong()
        val proteinG = (weightKg * 1.8).roundToLong().coerceIn(60L, 280L)
        val fatG = ((calories * 0.25) / 9.0).roundToLong().coerceIn(35L, 140L)
        val carbsG = ((calories - proteinG * 4L - fatG * 9L).coerceAtLeast(160L) / 4L)
        val note = "Starter estimate based on ${weightKg.roundToInt()} kg & ${heightCm.roundToInt()} cm. Refine with exact age & sex in Learn > Tools."
        return Triple(calories, Triple(proteinG, carbsG, fatG), note)
    }

    fun calculateEpley1Rm(weight: Double, reps: Int): OneRmResult? {
        if (weight <= 0.0 || reps <= 0) return null
        val oneRm = if (reps == 1) weight else weight * (1.0 + (reps / 30.0))
        val warning = if (reps > 12) {
            "Accuracy drops above 12 reps — use a heavier 3–10 rep set for tighter 1RM precision."
        } else null
        val percentages = listOf(95, 90, 85, 80, 75, 70, 60).map { pct ->
            pct to (((oneRm * pct / 100.0) * 2.0).roundToInt() / 2.0)
        }
        return OneRmResult(
            estimated1Rm = (oneRm * 10.0).roundToInt() / 10.0,
            warningMessage = warning,
            percentages = percentages
        )
    }

    fun calculateBarbellPlates(
        targetWeightKg: Double,
        barWeightKg: Double = 20.0,
        availablePlatesKg: List<Double> = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)
    ): PlateLoadResult {
        if (targetWeightKg <= barWeightKg) {
            return PlateLoadResult(
                targetWeightKg = targetWeightKg,
                achievableWeightKg = barWeightKg,
                barWeightKg = barWeightKg,
                perSidePlates = emptyList(),
                remainderKg = 0.0
            )
        }
        var remainingPerSide = (targetWeightKg - barWeightKg) / 2.0
        val plates = mutableListOf<PlateLoadSide>()
        var loadedPerSide = 0.0
        for (plate in availablePlatesKg.sortedDescending()) {
            val count = (remainingPerSide / plate).toInt()
            if (count > 0) {
                plates.add(PlateLoadSide(plateWeightKg = plate, count = count))
                loadedPerSide += plate * count
                remainingPerSide -= plate * count
            }
        }
        val achievable = barWeightKg + (loadedPerSide * 2.0)
        val remainder = (targetWeightKg - achievable).coerceAtLeast(0.0)
        return PlateLoadResult(
            targetWeightKg = targetWeightKg,
            achievableWeightKg = (achievable * 100.0).roundToInt() / 100.0,
            barWeightKg = barWeightKg,
            perSidePlates = plates,
            remainderKg = (remainder * 100.0).roundToInt() / 100.0
        )
    }

    fun summarizeFoodLogs(logs: List<FoodLog>): DailyNutritionTotals {
        var cals = 0L
        var protein = 0.0
        var carbs = 0.0
        var fat = 0.0
        var fiber = 0.0
        for (item in logs) {
            cals += item.calories
            protein += item.proteinG
            carbs += item.carbsG
            fat += item.fatG
            fiber += item.fiberG
        }
        return DailyNutritionTotals(
            calories = cals,
            proteinG = protein,
            carbsG = carbs,
            fatG = fat,
            fiberG = fiber
        )
    }

    fun calculateDayStreak(workouts: List<WorkoutSession>, foodLogs: List<FoodLog>): Int {
        val activeDates = buildSet {
            workouts.forEach { if (it.dateKey.isNotBlank()) add(it.dateKey) }
            foodLogs.forEach { if (it.dateKey.isNotBlank()) add(it.dateKey) }
        }
        if (activeDates.isEmpty()) return 0
        var streak = 0
        var offset = 0
        // If today has no log yet, still check yesterday so streak doesn't reset mid-day
        if (!activeDates.contains(dateKeyOffsetDays(0)) && activeDates.contains(dateKeyOffsetDays(-1))) {
            offset = -1
        }
        while (activeDates.contains(dateKeyOffsetDays(offset))) {
            streak++
            offset--
        }
        return streak
    }

    @Suppress("UNCHECKED_CAST")
    fun extractPersonalRecords(workouts: List<WorkoutSession>): List<PersonalRecordEntry> {
        val bestByExercise = mutableMapOf<String, PersonalRecordEntry>()
        for (session in workouts) {
            for (exMap in session.exercises) {
                val name = (exMap["name"] as? String)?.trim().orEmpty()
                if (name.isEmpty()) continue
                val setsList = exMap["sets"] as? List<*> ?: continue
                for (setObj in setsList) {
                    val setMap = setObj as? Map<*, *> ?: continue
                    val completed = setMap["completed"] as? Boolean ?: true
                    if (!completed) continue
                    val weight = (setMap["weightKg"] as? Number)?.toDouble() ?: 0.0
                    val reps = (setMap["reps"] as? Number)?.toInt() ?: 0
                    if (weight <= 0.0 || reps <= 0) continue
                    val est1Rm = if (reps == 1) weight else weight * (1.0 + reps / 30.0)
                    val current = bestByExercise[name]
                    if (current == null || est1Rm > current.estimated1RmKg) {
                        bestByExercise[name] = PersonalRecordEntry(
                            exerciseName = name,
                            bestWeightKg = weight,
                            bestReps = reps,
                            estimated1RmKg = (est1Rm * 10.0).roundToInt() / 10.0,
                            dateKey = session.dateKey
                        )
                    }
                }
            }
        }
        return bestByExercise.values.sortedByDescending { it.estimated1RmKg }
    }
}
