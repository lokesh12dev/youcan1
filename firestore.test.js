const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require("@firebase/rules-unit-testing");

const PROJECT_ID = "demo-no-project";
const DATABASE_ID = "ai-studio-android-youcan-a80a8d13-a818-48e0-b80d-d208be6ccce1";
const ALICE = "alice_uid_01";
const BOB = "bob_uid_02";

let testEnv;

function nowDate() {
  return new Date(Date.now() - 5000);
}

function validProfile(uid) {
  const ts = nowDate();
  return {
    userId: uid,
    displayName: "Lokesh",
    goal: "BUILD_MUSCLE",
    experienceLevel: "INTERMEDIATE",
    unitSystem: "METRIC",
    themeMode: "DARK",
    heightCm: 174.0,
    currentWeightKg: 72.0,
    targetWeightKg: 70.0,
    dailyCalorieGoal: 2250,
    proteinGoalG: 150,
    carbsGoalG: 240,
    fatGoalG: 70,
    onboardingCompleted: true,
    notificationsEnabled: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validWorkout(uid) {
  const ts = nowDate();
  return {
    userId: uid,
    title: "Legs & Power",
    dateKey: "2026-12-04",
    durationSec: 2700,
    workingSets: 12,
    totalReps: 96,
    totalVolumeKg: 5420.5,
    estimatedCalories: 380,
    exercises: [
      {
        exerciseId: "ex_barbell_squat",
        name: "Barbell Back Squat",
        muscles: "Quads · Glutes",
        note: "Deep controlled tempo",
        sets: [
          { setNumber: 1, kind: "WORKING", weightKg: 80.0, reps: 8, rpe: 8, completed: true },
        ],
      },
    ],
    notes: "Strong session",
    completed: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validPlan(uid) {
  const ts = nowDate();
  return {
    userId: uid,
    name: "Upper Push Pull",
    category: "Strength",
    difficulty: "INTERMEDIATE",
    estimatedMinutes: 45,
    exercises: [
      { exerciseId: "ex_bench_press", name: "Barbell Bench Press", muscles: "Chest", sets: 4, reps: 8, weightKg: 65.0 },
    ],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validFoodLog(uid) {
  const ts = nowDate();
  return {
    userId: uid,
    dateKey: "2026-12-04",
    mealType: "LUNCH",
    name: "Idli, Sambar & Grilled Paneer Plate",
    servingDescription: "3 idlis + 150 ml sambar + 80 g paneer",
    calories: 495,
    proteinG: 26.5,
    carbsG: 64.0,
    fatG: 14.0,
    fiberG: 8.2,
    sourceLabel: "Regional Measured",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validWaterLog(uid, dateKey) {
  const ts = nowDate();
  return {
    userId: uid,
    dateKey,
    amountMl: 1250,
    goalMl: 2800,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validWeightLog(uid) {
  const ts = nowDate();
  return {
    userId: uid,
    dateKey: "2026-12-04",
    weightKg: 71.8,
    note: "Morning weigh-in",
    createdAt: ts,
    updatedAt: ts,
  };
}

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      host: "127.0.0.1",
      port: 8085,
      rules: fs.readFileSync("firestore.rules", "utf8"),
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

test("denies all unauthenticated reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
  await assertFails(unauthDb.collection("users").doc(ALICE).get());
  await assertFails(unauthDb.collection("users").doc(ALICE).set(validProfile(ALICE)));
  await assertFails(unauthDb.collection("users").doc(ALICE).collection("workouts").get());
  await assertFails(unauthDb.collection("users").doc(ALICE).collection("foodLogs").get());
});

test("owner can create, read, update profile; cross-user & list & immutable mutations are denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore(DATABASE_ID);
  const bobDb = testEnv.authenticatedContext(BOB).firestore(DATABASE_ID);

  // Valid create
  await assertSucceeds(aliceDb.collection("users").doc(ALICE).set(validProfile(ALICE)));
  // Valid get
  await assertSucceeds(aliceDb.collection("users").doc(ALICE).get());
  // Listing /users is denied
  await assertFails(aliceDb.collection("users").get());
  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE).get());
  await assertFails(bobDb.collection("users").doc(ALICE).update({ displayName: "Hacker" }));
  // Valid update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).update({
      displayName: "Lokesh M",
      themeMode: "LIGHT",
      updatedAt: nowDate(),
    })
  );
  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE).update({
      createdAt: new Date(Date.now() - 60000),
      updatedAt: nowDate(),
    })
  );
  // Reject extra 'id' field on create
  await assertFails(
    bobDb.collection("users").doc(BOB).set({ ...validProfile(BOB), id: BOB })
  );
});

test("workouts CRUD, list query, cross-user isolation, and future timestamp rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore(DATABASE_ID);
  const bobDb = testEnv.authenticatedContext(BOB).firestore(DATABASE_ID);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("workouts").doc("w1").set(validWorkout(ALICE))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("workouts").orderBy("createdAt", "desc").limit(50).get()
  );
  await assertFails(bobDb.collection("users").doc(ALICE).collection("workouts").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE).collection("workouts").doc("w_future").set({
      ...validWorkout(ALICE),
      createdAt: new Date(Date.now() + 3600000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("workouts").doc("w1").delete()
  );
});

test("plans, foodLogs, waterLogs, and weightLogs enforce owner-only schema and validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore(DATABASE_ID);
  const bobDb = testEnv.authenticatedContext(BOB).firestore(DATABASE_ID);

  // Plans
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("plans").doc("p1").set(validPlan(ALICE))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE).collection("plans").get());
  await assertFails(bobDb.collection("users").doc(ALICE).collection("plans").doc("p1").delete());

  // FoodLogs
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("foodLogs").doc("f1").set(validFoodLog(ALICE))
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE).collection("foodLogs").doc("f_bad").set({
      ...validFoodLog(ALICE),
      mealType: "MIDNIGHT_FEAST",
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE).collection("foodLogs").get());

  // WaterLogs (doc id must match YYYY-MM-DD dateKey)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("waterLogs").doc("2026-12-04").set(validWaterLog(ALICE, "2026-12-04"))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("waterLogs").doc("2026-12-04").update({
      amountMl: 1500,
      goalMl: 2800,
      updatedAt: nowDate(),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE).collection("waterLogs").doc("2026-12-05").set(validWaterLog(ALICE, "2026-12-04"))
  );

  // WeightLogs
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("weightLogs").doc("wt1").set(validWeightLog(ALICE))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE).collection("weightLogs").get());
  await assertFails(bobDb.collection("users").doc(ALICE).collection("weightLogs").get());
});
