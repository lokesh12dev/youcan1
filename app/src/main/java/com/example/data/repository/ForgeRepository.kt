package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.AppThemeMode
import com.example.data.model.ExperienceLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.FoodLog
import com.example.data.model.MealType
import com.example.data.model.UnitSystem
import com.example.data.model.UserProfile
import com.example.data.model.WaterLog
import com.example.data.model.WeightLog
import com.example.data.model.WorkoutPlan
import com.example.data.model.WorkoutSession
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ForgeRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            userDoc(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeWorkouts(userId: String): Flow<List<WorkoutSession>> = flow {
        val path = "users/$userId/workouts"
        emitAll(
            userDoc(userId).collection("workouts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WorkoutSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePlans(userId: String): Flow<List<WorkoutPlan>> = flow {
        val path = "users/$userId/plans"
        emitAll(
            userDoc(userId).collection("plans")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WorkoutPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeFoodLogs(userId: String): Flow<List<FoodLog>> = flow {
        val path = "users/$userId/foodLogs"
        emitAll(
            userDoc(userId).collection("foodLogs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(200)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FoodLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeWaterLogs(userId: String): Flow<List<WaterLog>> = flow {
        val path = "users/$userId/waterLogs"
        emitAll(
            userDoc(userId).collection("waterLogs")
                .limit(60)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WaterLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeWeightLogs(userId: String): Flow<List<WeightLog>> = flow {
        val path = "users/$userId/weightLogs"
        emitAll(
            userDoc(userId).collection("weightLogs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WeightLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileInitialized(displayName: String): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val docRef = userDoc(uid)
            val existingSnap = docRef.get().await()
            if (!existingSnap.exists()) {
                val safeName = displayName.trim().ifBlank { "Athlete" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "goal" to FitnessGoal.BUILD_MUSCLE.name,
                    "experienceLevel" to ExperienceLevel.INTERMEDIATE.name,
                    "unitSystem" to UnitSystem.METRIC.name,
                    "themeMode" to AppThemeMode.DARK.name,
                    "heightCm" to 174.0,
                    "currentWeightKg" to 72.0,
                    "targetWeightKg" to 70.0,
                    "dailyCalorieGoal" to 2250L,
                    "proteinGoalG" to 150L,
                    "carbsGoalG" to 240L,
                    "fatGoalG" to 70L,
                    "onboardingCompleted" to false,
                    "notificationsEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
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
        onboardingCompleted: Boolean,
        notificationsEnabled: Boolean
    ): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val docRef = userDoc(uid)
            val safeName = displayName.trim().ifBlank { "Athlete" }.take(80)
            val safeHeight = heightCm.coerceIn(90.0, 260.0)
            val safeWeight = currentWeightKg.coerceIn(25.0, 350.0)
            val safeTarget = targetWeightKg.coerceIn(25.0, 350.0)
            val safeCal = dailyCalorieGoal.coerceIn(1000L, 8000L)
            val safeP = proteinGoalG.coerceIn(20L, 500L)
            val safeC = carbsGoalG.coerceIn(20L, 900L)
            val safeF = fatGoalG.coerceIn(15L, 300L)

            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "goal" to goal.name,
                        "experienceLevel" to experienceLevel.name,
                        "unitSystem" to unitSystem.name,
                        "themeMode" to themeMode.name,
                        "heightCm" to safeHeight,
                        "currentWeightKg" to safeWeight,
                        "targetWeightKg" to safeTarget,
                        "dailyCalorieGoal" to safeCal,
                        "proteinGoalG" to safeP,
                        "carbsGoalG" to safeC,
                        "fatGoalG" to safeF,
                        "onboardingCompleted" to onboardingCompleted,
                        "notificationsEnabled" to notificationsEnabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "goal" to goal.name,
                        "experienceLevel" to experienceLevel.name,
                        "unitSystem" to unitSystem.name,
                        "themeMode" to themeMode.name,
                        "heightCm" to safeHeight,
                        "currentWeightKg" to safeWeight,
                        "targetWeightKg" to safeTarget,
                        "dailyCalorieGoal" to safeCal,
                        "proteinGoalG" to safeP,
                        "carbsGoalG" to safeC,
                        "fatGoalG" to safeF,
                        "onboardingCompleted" to onboardingCompleted,
                        "notificationsEnabled" to notificationsEnabled,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun logWorkout(
        title: String,
        dateKey: String,
        durationSec: Long,
        workingSets: Long,
        totalReps: Long,
        totalVolumeKg: Double,
        estimatedCalories: Long,
        exercises: List<Map<String, Any>>,
        notes: String
    ): Result<String> {
        var path = "users/unauthenticated/workouts"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("workouts").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to title.trim().ifBlank { "Workout Session" }.take(120),
                "dateKey" to dateKey,
                "durationSec" to durationSec.coerceIn(0L, 43200L),
                "workingSets" to workingSets.coerceIn(0L, 300L),
                "totalReps" to totalReps.coerceIn(0L, 10000L),
                "totalVolumeKg" to totalVolumeKg.coerceIn(0.0, 500000.0),
                "estimatedCalories" to estimatedCalories.coerceIn(0L, 6000L),
                "exercises" to exercises.take(30),
                "notes" to notes.trim().take(1000),
                "completed" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteWorkout(workoutId: String): Result<Unit> {
        var path = "users/unauthenticated/workouts/$workoutId"
        return try {
            val uid = requireUserId()
            require(workoutId.isNotBlank())
            val docRef = userDoc(uid).collection("workouts").document(workoutId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveCustomPlan(
        name: String,
        category: String,
        difficulty: ExperienceLevel,
        estimatedMinutes: Long,
        exercises: List<Map<String, Any>>
    ): Result<Unit> {
        var path = "users/unauthenticated/plans"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("plans").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "name" to name.trim().ifBlank { "Custom Routine" }.take(100),
                "category" to category.trim().ifBlank { "Strength" }.take(40),
                "difficulty" to difficulty.name,
                "estimatedMinutes" to estimatedMinutes.coerceIn(5L, 240L),
                "exercises" to exercises.take(30),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePlan(planId: String): Result<Unit> {
        var path = "users/unauthenticated/plans/$planId"
        return try {
            val uid = requireUserId()
            require(planId.isNotBlank())
            val docRef = userDoc(uid).collection("plans").document(planId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addFoodLog(
        dateKey: String,
        mealType: MealType,
        name: String,
        servingDescription: String,
        calories: Long,
        proteinG: Double,
        carbsG: Double,
        fatG: Double,
        fiberG: Double,
        sourceLabel: String
    ): Result<Unit> {
        var path = "users/unauthenticated/foodLogs"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("foodLogs").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "dateKey" to dateKey,
                "mealType" to mealType.name,
                "name" to name.trim().ifBlank { "Logged Meal" }.take(140),
                "servingDescription" to servingDescription.trim().ifBlank { "1 serving" }.take(80),
                "calories" to calories.coerceIn(0L, 10000L),
                "proteinG" to proteinG.coerceIn(0.0, 500.0),
                "carbsG" to carbsG.coerceIn(0.0, 1000.0),
                "fatG" to fatG.coerceIn(0.0, 500.0),
                "fiberG" to fiberG.coerceIn(0.0, 200.0),
                "sourceLabel" to sourceLabel.trim().ifBlank { "Manual" }.take(60),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteFoodLog(logId: String): Result<Unit> {
        var path = "users/unauthenticated/foodLogs/$logId"
        return try {
            val uid = requireUserId()
            require(logId.isNotBlank())
            val docRef = userDoc(uid).collection("foodLogs").document(logId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateWaterIntake(dateKey: String, deltaMl: Long, goalMl: Long = 2800L): Result<Unit> {
        var path = "users/unauthenticated/waterLogs/$dateKey"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("waterLogs").document(dateKey)
            path = docRef.path
            val snap = docRef.get().await()
            val safeGoal = goalMl.coerceIn(500L, 10000L)
            if (snap.exists()) {
                val current = snap.getLong("amountMl") ?: 0L
                val next = (current + deltaMl).coerceIn(0L, 20000L)
                docRef.update(
                    mapOf(
                        "amountMl" to next,
                        "goalMl" to safeGoal,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val initial = deltaMl.coerceIn(0L, 20000L)
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "dateKey" to dateKey,
                        "amountMl" to initial,
                        "goalMl" to safeGoal,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun logWeight(dateKey: String, weightKg: Double, note: String = ""): Result<Unit> {
        var path = "users/unauthenticated/weightLogs"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("weightLogs").document()
            path = docRef.path
            val safeWeight = weightKg.coerceIn(25.0, 350.0)
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "dateKey" to dateKey,
                    "weightKg" to safeWeight,
                    "note" to note.trim().take(300),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val profileRef = userDoc(uid)
            if (profileRef.get().await().exists()) {
                profileRef.update(
                    mapOf(
                        "currentWeightKg" to safeWeight,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
