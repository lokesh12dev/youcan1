package com.example.data.catalog

import com.example.R
import com.example.data.model.ArticleItem
import com.example.data.model.ExerciseCatalogItem
import com.example.data.model.ExperienceLevel
import com.example.data.model.FoodCatalogItem
import com.example.data.model.GymDirectoryItem
import com.example.data.model.RecipeItem

object ForgeCatalogData {

    val exercises: List<ExerciseCatalogItem> = listOf(
        ExerciseCatalogItem(
            id = "ex_barbell_squat",
            name = "Barbell Back Squat",
            category = "Strength",
            primaryMuscle = "Quads",
            secondaryMuscles = listOf("Glutes", "Core", "Adductors"),
            equipment = "Barbell",
            difficulty = ExperienceLevel.INTERMEDIATE,
            defaultSets = 4,
            defaultReps = 8,
            defaultWeightKg = 80.0,
            estimatedMinutes = 14,
            estimatedKcal = 135,
            setup = "Set rack hooks at mid-chest height. Rest the bar across your upper traps, brace your ribs down, and step back with feet shoulder-width apart.",
            steps = listOf(
                "Inhale deeply into your midsection and brace your core before unlocking knees and hips together.",
                "Descend under control until hip crease reaches at least parallel while knees track over toes.",
                "Drive evenly through midfoot and heel to stand tall without losing torso angle."
            ),
            breathingTempo = "3-1-1-0 tempo · Inhale & brace at top, exhale through sticking point.",
            commonMistakes = listOf(
                "Allowing knees to cave inward on ascent",
                "Rising hips faster than chest out of the bottom",
                "Losing heel contact by shifting onto toes"
            ),
            substitutions = listOf("Goblet Squat", "Bulgarian Split Squat", "Leg Press"),
            imageRes = R.drawable.img_hero_legs_power_1796403217734
        ),
        ExerciseCatalogItem(
            id = "ex_deadlift",
            name = "Conventional Deadlift",
            category = "Strength",
            primaryMuscle = "Back",
            secondaryMuscles = listOf("Hamstrings", "Glutes", "Forearms", "Core"),
            equipment = "Barbell",
            difficulty = ExperienceLevel.ADVANCED,
            defaultSets = 4,
            defaultReps = 6,
            defaultWeightKg = 100.0,
            estimatedMinutes = 15,
            estimatedKcal = 160,
            setup = "Stand with bar over midfoot, shins 2 cm from bar. Hinge hips back, grip just outside knees, pull slack out of the bar.",
            steps = listOf(
                "Engage lats as if squeezing oranges under your armpits and set a neutral spine.",
                "Push the floor away with your legs while keeping the bar close to shins and thighs.",
                "Lock out hips and knees together without hyperextending the lower back, then hinge down cleanly."
            ),
            breathingTempo = "Controlled reset each rep · Full Valsalva brace before pulling slack.",
            commonMistakes = listOf(
                "Jerking the bar off the floor without pulling slack",
                "Bar drifting away from the shins",
                "Rounding the lumbar spine under heavy load"
            ),
            substitutions = listOf("Romanian Deadlift", "Trap Bar Deadlift", "Kettlebell Swing"),
            imageRes = R.drawable.img_hero_strength_back_1796403223409
        ),
        ExerciseCatalogItem(
            id = "ex_bench_press",
            name = "Barbell Bench Press",
            category = "Strength",
            primaryMuscle = "Chest",
            secondaryMuscles = listOf("Front Delts", "Triceps"),
            equipment = "Barbell",
            difficulty = ExperienceLevel.INTERMEDIATE,
            defaultSets = 4,
            defaultReps = 8,
            defaultWeightKg = 65.0,
            estimatedMinutes = 12,
            estimatedKcal = 105,
            setup = "Lie with eyes under the bar, plant feet firmly, retract shoulder blades into the bench with a gentle natural arch.",
            steps = listOf(
                "Unrack with locked elbows and bring bar directly over shoulder joints.",
                "Lower slowly to mid-to-lower sternum with elbows tucked around 45 degrees.",
                "Press smoothly up and slightly back toward the rack until elbows lock."
            ),
            breathingTempo = "2-1-1-0 tempo · Inhale on descent, exhale past midpoint.",
            commonMistakes = listOf(
                "Flaring elbows straight out to 90 degrees",
                "Bouncing the barbell off the chest",
                "Lifting glutes off the bench during press"
            ),
            substitutions = listOf("Dumbbell Bench Press", "Push-ups", "Incline Dumbbell Press"),
            imageRes = R.drawable.img_hero_strength_back_1796403223409
        ),
        ExerciseCatalogItem(
            id = "ex_overhead_press",
            name = "Barbell Military Press",
            category = "Strength",
            primaryMuscle = "Shoulders",
            secondaryMuscles = listOf("Triceps", "Upper Chest", "Core"),
            equipment = "Barbell",
            difficulty = ExperienceLevel.INTERMEDIATE,
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 40.0,
            estimatedMinutes = 10,
            estimatedKcal = 90,
            setup = "Grip slightly outside shoulder width, stack wrists over elbows, squeeze glutes and brace abs tight.",
            steps = listOf(
                "Press the bar vertically past your face, tucking your chin slightly back.",
                "Push head gently through once the bar clears forehead and finish stacked over midfoot.",
                "Lower under control back to the front-rack collarbone position."
            ),
            breathingTempo = "2-0-1-0 tempo · Brace tight on every press.",
            commonMistakes = listOf(
                "Excessive lower-back arch to lean back",
                "Pressing the bar forward instead of straight overhead"
            ),
            substitutions = listOf("Seated Dumbbell Shoulder Press", "Pike Push-up", "Landmine Press"),
            imageRes = R.drawable.img_hero_legs_power_1796403217734
        ),
        ExerciseCatalogItem(
            id = "ex_barbell_row",
            name = "Bent-Over Barbell Row",
            category = "Strength",
            primaryMuscle = "Back",
            secondaryMuscles = listOf("Lats", "Rhomboids", "Biceps", "Rear Delts"),
            equipment = "Barbell",
            difficulty = ExperienceLevel.INTERMEDIATE,
            defaultSets = 4,
            defaultReps = 10,
            defaultWeightKg = 60.0,
            estimatedMinutes = 12,
            estimatedKcal = 110,
            setup = "Hinge hips to a 45-degree torso angle with soft knees and flat back, gripping the bar shoulder-width.",
            steps = listOf(
                "Drive elbows back toward your hips to pull the bar into your lower ribcage.",
                "Pause briefly while squeezing shoulder blades together.",
                "Lower the bar steadily to full arm extension without bobbing the torso."
            ),
            breathingTempo = "2-1-1-1 tempo · Exhale as you pull.",
            commonMistakes = listOf(
                "Using momentum to heave the torso upright",
                "Pulling high into the chest with shrugged shoulders"
            ),
            substitutions = listOf("Chest-Supported Dumbbell Row", "Single-Arm Dumbbell Row", "Seated Cable Row"),
            imageRes = R.drawable.img_hero_strength_back_1796403223409
        ),
        ExerciseCatalogItem(
            id = "ex_bicep_curl",
            name = "Biceps Dumbbell Curl",
            category = "Strength",
            primaryMuscle = "Arms",
            secondaryMuscles = listOf("Brachialis", "Forearms"),
            equipment = "Dumbbells",
            difficulty = ExperienceLevel.BEGINNER,
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 14.0,
            estimatedMinutes = 8,
            estimatedKcal = 65,
            setup = "Stand tall with dumbbells at your sides, palms forward, elbows pinned lightly near your ribs.",
            steps = listOf(
                "Curl both dumbbells smoothly toward shoulder height without swinging your torso.",
                "Squeeze biceps for one beat at the top.",
                "Lower slowly over 3 seconds to full extension."
            ),
            breathingTempo = "3-0-1-1 tempo · Exhale on curl.",
            commonMistakes = listOf(
                "Swinging hips to initiate the rep",
                "Cutting the bottom range of motion short"
            ),
            substitutions = listOf("Hammer Curl", "Incline Dumbbell Curl", "Resistance Band Curl"),
            imageRes = R.drawable.img_hero_strength_back_1796403223409
        ),
        ExerciseCatalogItem(
            id = "ex_pushups",
            name = "Tempo Push-Ups",
            category = "Strength",
            primaryMuscle = "Chest",
            secondaryMuscles = listOf("Triceps", "Anterior Delts", "Core"),
            equipment = "Bodyweight",
            difficulty = ExperienceLevel.BEGINNER,
            defaultSets = 3,
            defaultReps = 15,
            defaultWeightKg = 0.0,
            estimatedMinutes = 8,
            estimatedKcal = 70,
            setup = "Hands slightly wider than shoulders, fingers spread, body in a straight plank from heels to crown.",
            steps = listOf(
                "Lower chest toward the floor with elbows at ~45 degrees.",
                "Keep glutes and abs engaged so hips never sag.",
                "Press powerfully back to full protraction at the top."
            ),
            breathingTempo = "2-1-1-0 tempo · Inhale down, exhale up.",
            commonMistakes = listOf(
                "Sagging lower back",
                "Partial half-reps without chest approaching floor"
            ),
            substitutions = listOf("Incline Push-Ups", "Knee Push-Ups", "Dumbbell Floor Press"),
            imageRes = R.drawable.img_hero_legs_power_1796403217734
        ),
        ExerciseCatalogItem(
            id = "ex_walking_lunges",
            name = "Dumbbell Walking Lunges",
            category = "Strength",
            primaryMuscle = "Quads",
            secondaryMuscles = listOf("Glutes", "Hamstrings", "Core"),
            equipment = "Dumbbells",
            difficulty = ExperienceLevel.BEGINNER,
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 16.0,
            estimatedMinutes = 10,
            estimatedKcal = 95,
            setup = "Hold dumbbells at sides with proud chest and tall posture.",
            steps = listOf(
                "Step forward into a balanced stride and lower back knee gently toward the floor.",
                "Keep front shin mostly vertical and drive through front heel to step through.",
                "Alternate legs cleanly without wobbling side to side."
            ),
            breathingTempo = "Controlled 2-second descent per step.",
            commonMistakes = listOf(
                "Stepping too narrow like a tightrope",
                "Slamming the back knee into the ground"
            ),
            substitutions = listOf("Reverse Lunges", "Split Squat", "Step-Ups"),
            imageRes = R.drawable.img_hero_legs_power_1796403217734
        ),
        ExerciseCatalogItem(
            id = "ex_rdl",
            name = "Romanian Deadlift (RDL)",
            category = "Strength",
            primaryMuscle = "Hamstrings",
            secondaryMuscles = listOf("Glutes", "Spinal Erectors"),
            equipment = "Dumbbells",
            difficulty = ExperienceLevel.INTERMEDIATE,
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 24.0,
            estimatedMinutes = 10,
            estimatedKcal = 95,
            setup = "Hold dumbbells close to thighs, unlock knees slightly, pack lats down.",
            steps = listOf(
                "Push hips straight back while sliding weights close along thighs and shins.",
                "Stop when hips stop moving backward and hamstrings feel a crisp stretch.",
                "Drive hips forward to stand tall without leaning backward."
            ),
            breathingTempo = "3-1-1-0 tempo · Slow eccentric stretch.",
            commonMistakes = listOf(
                "Turning the hinge into a squat by bending knees too much",
                "Rounding the upper and lower back to reach lower"
            ),
            substitutions = listOf("Glute Bridge", "Single-Leg RDL", "Seated Leg Curl"),
            imageRes = R.drawable.img_hero_strength_back_1796403223409
        ),
        ExerciseCatalogItem(
            id = "ex_ab_rollout",
            name = "Ab Wheel Rollout",
            category = "Core",
            primaryMuscle = "Core",
            secondaryMuscles = listOf("Lats", "Shoulders", "Hip Flexors"),
            equipment = "Ab Wheel",
            difficulty = ExperienceLevel.INTERMEDIATE,
            defaultSets = 3,
            defaultReps = 10,
            defaultWeightKg = 0.0,
            estimatedMinutes = 8,
            estimatedKcal = 60,
            setup = "Kneel on a padded mat, grip wheel handles directly beneath shoulders, tuck pelvis gently (posterior pelvic tilt).",
            steps = listOf(
                "Roll forward slowly while maintaining a hollow rib-down brace.",
                "Extend only as far as you can keep your lower back from arching.",
                "Pull back by engaging abs and lats together."
            ),
            breathingTempo = "3-1-2-0 tempo · Exhale steadily on pull-back.",
            commonMistakes = listOf(
                "Letting hips drop and arching lumbar spine",
                "Pulling with hips first instead of bracing abs"
            ),
            substitutions = listOf("Dead Bug", "Forearm Plank", "Hollow Body Hold"),
            imageRes = R.drawable.img_hero_strength_back_1796403223409
        ),
        ExerciseCatalogItem(
            id = "ex_hiit_kettlebell",
            name = "Kettlebell Conditioning Swings",
            category = "Cardio",
            primaryMuscle = "Glutes",
            secondaryMuscles = listOf("Hamstrings", "Core", "Shoulders"),
            equipment = "Kettlebell",
            difficulty = ExperienceLevel.INTERMEDIATE,
            defaultSets = 4,
            defaultReps = 15,
            defaultWeightKg = 16.0,
            estimatedMinutes = 12,
            estimatedKcal = 150,
            setup = "Place kettlebell 30 cm in front of feet, hinge hips back, hike bell between thighs.",
            steps = listOf(
                "Snap hips forcefully forward to float kettlebell to chest height with relaxed arms.",
                "Brace abs hard at the top like a standing plank.",
                "Wait until forearms contact ribs before hinging hips cleanly into the next rep."
            ),
            breathingTempo = "Sharp exhale at lockout, inhale on backswing.",
            commonMistakes = listOf(
                "Squatting the weight instead of hinging",
                "Lifting with shoulders rather than hip drive"
            ),
            substitutions = listOf("Zone 2 Brisk Incline Walk", "Jump Rope Intervals", "Bodyweight Squat Thrusts"),
            imageRes = R.drawable.img_hero_legs_power_1796403217734
        ),
        ExerciseCatalogItem(
            id = "ex_mobility_flow",
            name = "World's Greatest Mobility Flow",
            category = "Mobility",
            primaryMuscle = "Core",
            secondaryMuscles = listOf("Hips", "Thoracic Spine", "Hamstrings"),
            equipment = "Bodyweight",
            difficulty = ExperienceLevel.BEGINNER,
            defaultSets = 2,
            defaultReps = 8,
            defaultWeightKg = 0.0,
            estimatedMinutes = 10,
            estimatedKcal = 40,
            setup = "Start in a high plank position with hands stacked under shoulders.",
            steps = listOf(
                "Step right foot outside right hand into a deep lunge while keeping back knee lifted.",
                "Rotate right arm toward the ceiling, following your thumb with your eyes.",
                "Place hand down, shift hips back gently for a hamstring stretch, and switch sides."
            ),
            breathingTempo = "Slow 4-second nasal inhale and exhale in each open rotation.",
            commonMistakes = listOf(
                "Rushing transitions without breathing into tight positions"
            ),
            substitutions = listOf("Cat-Cow + Thoracic Openers", "90/90 Hip Switches"),
            imageRes = R.drawable.img_hero_legs_power_1796403217734
        )
    )

    data class StarterPlanSpec(
        val id: String,
        val name: String,
        val subtitle: String,
        val category: String,
        val difficulty: ExperienceLevel,
        val estimatedMinutes: Int,
        val exerciseIds: List<String>,
        val imageRes: Int
    )

    val starterPlans: List<StarterPlanSpec> = listOf(
        StarterPlanSpec(
            id = "plan_legs_power",
            name = "Legs & Power",
            subtitle = "6-week program · 3 sessions a week",
            category = "Strength",
            difficulty = ExperienceLevel.ADVANCED,
            estimatedMinutes = 45,
            exerciseIds = listOf("ex_barbell_squat", "ex_rdl", "ex_walking_lunges", "ex_ab_rollout"),
            imageRes = R.drawable.img_hero_legs_power_1796403217734
        ),
        StarterPlanSpec(
            id = "plan_back_day",
            name = "Back & Pull Day",
            subtitle = "Posterior chain, lats & biceps",
            category = "Strength",
            difficulty = ExperienceLevel.INTERMEDIATE,
            estimatedMinutes = 48,
            exerciseIds = listOf("ex_deadlift", "ex_barbell_row", "ex_bicep_curl", "ex_ab_rollout"),
            imageRes = R.drawable.img_hero_strength_back_1796403223409
        ),
        StarterPlanSpec(
            id = "plan_push_power",
            name = "Push Strength",
            subtitle = "Chest, shoulders & triceps",
            category = "Strength",
            difficulty = ExperienceLevel.INTERMEDIATE,
            estimatedMinutes = 42,
            exerciseIds = listOf("ex_bench_press", "ex_overhead_press", "ex_pushups", "ex_ab_rollout"),
            imageRes = R.drawable.img_hero_strength_back_1796403223409
        ),
        StarterPlanSpec(
            id = "plan_full_body_home",
            name = "Full Body Home Starter",
            subtitle = "Beginner-friendly · Minimal gear",
            category = "Mobility",
            difficulty = ExperienceLevel.BEGINNER,
            estimatedMinutes = 30,
            exerciseIds = listOf("ex_mobility_flow", "ex_pushups", "ex_walking_lunges", "ex_ab_rollout"),
            imageRes = R.drawable.img_hero_legs_power_1796403217734
        ),
        StarterPlanSpec(
            id = "plan_conditioning",
            name = "Metabolic Conditioning",
            subtitle = "Power intervals & core endurance",
            category = "Cardio",
            difficulty = ExperienceLevel.INTERMEDIATE,
            estimatedMinutes = 28,
            exerciseIds = listOf("ex_mobility_flow", "ex_hiit_kettlebell", "ex_pushups", "ex_ab_rollout"),
            imageRes = R.drawable.img_hero_strength_back_1796403223409
        )
    )

    val foodCatalog: List<FoodCatalogItem> = listOf(
        FoodCatalogItem(
            id = "food_protein_breakfast_salad",
            name = "Protein Breakfast Salad",
            aliases = listOf("eggs", "avocado", "sourdough", "salad", "breakfast bowl"),
            category = "Breakfast",
            servingDescription = "1 bowl (380 g)",
            calories = 460,
            proteinG = 32.0,
            carbsG = 42.0,
            fatG = 18.5,
            fiberG = 10.0,
            sourceLabel = "Measured Recipe",
            ingredients = listOf("Wholegrain Sourdough Toast (1 slice)", "Soft-Boiled Eggs (2 large)", "Avocado (60 g)", "Roasted Chickpeas (70 g)", "Kiwi & Cherry Tomatoes (90 g)", "Baby Spinach (50 g)"),
            imageRes = R.drawable.img_hero_protein_salad_1796403221467
        ),
        FoodCatalogItem(
            id = "food_idli_sambar_paneer",
            name = "Idli, Sambar & Grilled Paneer Plate",
            aliases = listOf("idly", "sambhar", "south indian", "tamil", "chennai", "paneer"),
            category = "South Indian",
            servingDescription = "3 idlis + 150 ml sambar + 80 g paneer",
            calories = 495,
            proteinG = 26.5,
            carbsG = 64.0,
            fatG = 14.0,
            fiberG = 8.2,
            sourceLabel = "Regional Measured",
            ingredients = listOf("Steamed Rice-Urad Idli (3 pcs / 150 g)", "Toor Dal Vegetable Sambar (150 ml)", "Spiced Grilled Paneer (80 g)", "Mint Coriander Chutney (25 g)"),
            imageRes = R.drawable.img_hero_indian_meal_1796403221404
        ),
        FoodCatalogItem(
            id = "food_chicken_breast",
            name = "Grilled Chicken Breast (Cooked)",
            aliases = listOf("kozhi", "chicken", "lean protein"),
            category = "High Protein",
            servingDescription = "150 g cooked",
            calories = 248,
            proteinG = 46.5,
            carbsG = 0.0,
            fatG = 5.4,
            fiberG = 0.0,
            barcode = "8901234560011",
            sourceLabel = "Curated USDA",
            ingredients = listOf("Skinless Chicken Breast (150 g cooked)", "Black Pepper & Lemon Marinade"),
            imageRes = R.drawable.img_hero_protein_salad_1796403221467
        ),
        FoodCatalogItem(
            id = "food_boiled_eggs",
            name = "Boiled Whole Eggs",
            aliases = listOf("muttai", "egg", "anda"),
            category = "High Protein",
            servingDescription = "2 large eggs (100 g)",
            calories = 155,
            proteinG = 12.6,
            carbsG = 1.1,
            fatG = 10.6,
            fiberG = 0.0,
            sourceLabel = "Curated USDA",
            ingredients = listOf("2 Large Boiled Eggs (100 g)"),
            imageRes = R.drawable.img_hero_protein_salad_1796403221467
        ),
        FoodCatalogItem(
            id = "food_cooked_basmati_rice",
            name = "Steamed White Rice (Cooked)",
            aliases = listOf("saadam", "soru", "chawal", "rice"),
            category = "Staples",
            servingDescription = "1 cup cooked (160 g)",
            calories = 208,
            proteinG = 4.3,
            carbsG = 45.0,
            fatG = 0.4,
            fiberG = 0.6,
            sourceLabel = "Curated USDA",
            ingredients = listOf("Steamed Rice (160 g cooked weight)"),
            imageRes = R.drawable.img_hero_indian_meal_1796403221404
        ),
        FoodCatalogItem(
            id = "food_toor_dal",
            name = "Cooked Toor Dal (Paruppu)",
            aliases = listOf("paruppu", "lentils", "dal", "sambar"),
            category = "South Indian",
            servingDescription = "1 katori cooked (180 g)",
            calories = 198,
            proteinG = 11.4,
            carbsG = 31.2,
            fatG = 2.8,
            fiberG = 7.4,
            sourceLabel = "Regional Measured",
            ingredients = listOf("Cooked Split Pigeon Peas (180 g)", "Turmeric & Mustard Tempering"),
            imageRes = R.drawable.img_hero_indian_meal_1796403221404
        ),
        FoodCatalogItem(
            id = "food_millet_pongal",
            name = "Foxtail Millet Ven Pongal",
            aliases = listOf("thinai pongal", "pongal", "millet", "tamil"),
            category = "South Indian",
            servingDescription = "1 bowl cooked (240 g)",
            calories = 340,
            proteinG = 12.2,
            carbsG = 52.0,
            fatG = 9.0,
            fiberG = 6.5,
            sourceLabel = "Regional Measured",
            ingredients = listOf("Foxtail Millet (50 g dry)", "Split Moong Dal (30 g dry)", "Ghee (1 tsp)", "Black Pepper, Cumin & Curry Leaves"),
            imageRes = R.drawable.img_hero_indian_meal_1796403221404
        ),
        FoodCatalogItem(
            id = "food_paneer_tikka",
            name = "Spiced Paneer Tikka Cubes",
            aliases = listOf("cottage cheese", "paneer", "vegetarian protein"),
            category = "High Protein",
            servingDescription = "120 g grilled",
            calories = 324,
            proteinG = 22.8,
            carbsG = 5.4,
            fatG = 23.4,
            fiberG = 0.8,
            barcode = "8901234560028",
            sourceLabel = "Regional Measured",
            ingredients = listOf("Fresh Paneer (120 g)", "Curd & Tikka Spices (20 g)"),
            imageRes = R.drawable.img_hero_indian_meal_1796403221404
        ),
        FoodCatalogItem(
            id = "food_roasted_chana",
            name = "Roasted Chana (Pottukadalai)",
            aliases = listOf("kadalai", "chickpeas", "snack", "chana"),
            category = "Snacks",
            servingDescription = "50 g handful",
            calories = 185,
            proteinG = 10.5,
            carbsG = 29.0,
            fatG = 2.8,
            fiberG = 8.4,
            barcode = "8901234560035",
            sourceLabel = "Regional Measured",
            ingredients = listOf("Dry Roasted Bengal Gram (50 g)"),
            imageRes = R.drawable.img_hero_indian_meal_1796403221404
        ),
        FoodCatalogItem(
            id = "food_whey_oats",
            name = "Protein Overnight Oats",
            aliases = listOf("oats", "whey", "shake", "post workout"),
            category = "Breakfast",
            servingDescription = "1 jar (320 g)",
            calories = 410,
            proteinG = 35.0,
            carbsG = 48.0,
            fatG = 8.5,
            fiberG = 7.2,
            barcode = "8901234560042",
            sourceLabel = "Curated USDA",
            ingredients = listOf("Rolled Oats (50 g)", "Whey Isolate (1 scoop / 30 g)", "Low-Fat Milk (180 ml)", "Chia Seeds (10 g)", "Sliced Banana (60 g)"),
            imageRes = R.drawable.img_hero_protein_salad_1796403221467
        ),
        FoodCatalogItem(
            id = "food_greek_yogurt",
            name = "Thick Greek Yogurt & Nuts",
            aliases = listOf("curd", "thayir", "yogurt", "dahi"),
            category = "Snacks",
            servingDescription = "180 g bowl",
            calories = 220,
            proteinG = 18.0,
            carbsG = 11.5,
            fatG = 11.0,
            fiberG = 2.0,
            barcode = "8901234560059",
            sourceLabel = "Curated USDA",
            ingredients = listOf("Plain Greek Yogurt (160 g)", "Mixed Almonds & Walnuts (20 g)"),
            imageRes = R.drawable.img_hero_protein_salad_1796403221467
        ),
        FoodCatalogItem(
            id = "food_dosa_egg",
            name = "Egg Dosai with Mint Chutney",
            aliases = listOf("muttai dosai", "dosa", "south indian", "tamil"),
            category = "South Indian",
            servingDescription = "2 medium dosais",
            calories = 395,
            proteinG = 19.4,
            carbsG = 46.0,
            fatG = 14.5,
            fiberG = 3.2,
            sourceLabel = "Regional Measured",
            ingredients = listOf("Fermented Rice-Lentil Batter (140 g)", "2 Whole Eggs", "Oil (1 tsp)", "Mint Chutney (30 g)"),
            imageRes = R.drawable.img_hero_indian_meal_1796403221404
        )
    )

    val recipes: List<RecipeItem> = listOf(
        RecipeItem(
            id = "rec_protein_salad",
            title = "Protein Breakfast Salad",
            regionTag = "Global",
            dietTag = "Eggitarian",
            prepMinutes = 12,
            servings = 1,
            caloriesPerServing = 460,
            proteinG = 32.0,
            carbsG = 42.0,
            fatG = 18.5,
            fiberG = 10.0,
            allergens = listOf("Eggs", "Gluten"),
            ingredients = listOf(
                "2 large eggs, soft-boiled (6.5 min)",
                "1 slice toasted wholegrain sourdough (45 g)",
                "70 g crispy roasted chickpeas",
                "60 g sliced avocado",
                "50 g baby spinach & arugula",
                "90 g cherry tomatoes & sliced kiwi"
            ),
            steps = listOf(
                "Simmer eggs for 6.5 minutes, then cool in ice water and halve.",
                "Toss greens, cherry tomatoes, kiwi, and roasted chickpeas in a bowl with lemon juice and cracked pepper.",
                "Top with avocado, jammy eggs, and serve beside warm sourdough toast."
            ),
            imageRes = R.drawable.img_hero_protein_salad_1796403221467
        ),
        RecipeItem(
            id = "rec_chennai_idli_paneer",
            title = "Chennai High-Protein Idli & Paneer Plate",
            regionTag = "South Indian",
            dietTag = "Vegetarian",
            prepMinutes = 20,
            servings = 1,
            caloriesPerServing = 495,
            proteinG = 26.5,
            carbsG = 64.0,
            fatG = 14.0,
            fiberG = 8.2,
            allergens = listOf("Dairy"),
            ingredients = listOf(
                "3 steamed rice-urad idlis (150 g)",
                "150 ml drumstick & carrot toor dal sambar",
                "80 g low-fat paneer cubed with turmeric & pepper",
                "25 g fresh mint-coriander chutney",
                "20 g roasted chana on the side"
            ),
            steps = listOf(
                "Steam idlis for 10 minutes until fluffy.",
                "Pan-sear spiced paneer cubes on a non-stick tawa with 1/2 tsp oil for 3 minutes per side.",
                "Serve hot with vegetable sambar, fresh mint chutney, and crunchy roasted chana."
            ),
            imageRes = R.drawable.img_hero_indian_meal_1796403221404
        ),
        RecipeItem(
            id = "rec_millet_pongal_bowl",
            title = "Foxtail Millet Pongal & Moong Protein Bowl",
            regionTag = "South Indian",
            dietTag = "Vegetarian · GF",
            prepMinutes = 25,
            servings = 2,
            caloriesPerServing = 340,
            proteinG = 12.2,
            carbsG = 52.0,
            fatG = 9.0,
            fiberG = 6.5,
            allergens = listOf("Dairy (Ghee)"),
            ingredients = listOf(
                "100 g dry foxtail millet (thinai), rinsed",
                "60 g dry split yellow moong dal",
                "2 tsp ghee, 1 tsp cracked black pepper & cumin",
                "1 sprig curry leaves, 1 inch grated ginger"
            ),
            steps = listOf(
                "Dry-roast moong dal lightly until aromatic, then pressure cook with rinsed millet and 4.5 cups water for 3 whistles.",
                "Temper cumin, black pepper, ginger, and curry leaves in ghee and fold gently into hot pongal.",
                "Divide into 2 weighed servings and pair with sambar or boiled eggs for extra protein."
            ),
            imageRes = R.drawable.img_hero_indian_meal_1796403221404
        ),
        RecipeItem(
            id = "rec_chicken_rice_bowl",
            title = "Lemon Pepper Chicken & Herbed Rice",
            regionTag = "Global",
            dietTag = "High Protein · GF",
            prepMinutes = 18,
            servings = 1,
            caloriesPerServing = 520,
            proteinG = 51.0,
            carbsG = 50.0,
            fatG = 11.5,
            fiberG = 4.5,
            allergens = listOf("None"),
            ingredients = listOf(
                "160 g cooked chicken breast",
                "160 g cooked basmati rice",
                "80 g steamed broccoli & bell pepper",
                "1 tsp olive oil, garlic, lemon zest & oregano"
            ),
            steps = listOf(
                "Season chicken with crushed black pepper, garlic, salt, and lemon juice; grill 5 minutes per side until 74°C internal.",
                "Steam broccoli lightly for 3 minutes to keep crunch.",
                "Assemble over warm rice and drizzle with lemon-herb olive oil."
            ),
            imageRes = R.drawable.img_hero_protein_salad_1796403221467
        )
    )

    val articles: List<ArticleItem> = listOf(
        ArticleItem(
            id = "art_progressive_overload",
            title = "Progressive Overload Without Burnout",
            category = "Training Science",
            readMinutes = 4,
            author = "Forge Editorial Team",
            reviewer = "CSCS Reviewed",
            summary = "How to add weight, reps, or technique quality steadily while protecting joints and avoiding fatigue traps.",
            sections = listOf(
                "Double Progression Rule" to "Pick a rep range such as 8–12 reps. Stay at the same load until you hit the top of the range across all working sets with clean form (RPE 7–8), then increase load by 2.5 kg for upper body or 2.5–5 kg for lower body.",
                "Respecting Pain vs Effort" to "Muscular burn and steady fatigue are normal training signals. Sharp, stabbing, or worsening joint pain is a stop signal—end the set, note the movement, and consult a qualified clinician before reloading."
            ),
            citation = "ACSM Resistance Training Guidelines · Schoenfeld et al., Sports Med."
        ),
        ArticleItem(
            id = "art_protein_india",
            title = "Hitting Daily Protein on an Indian Plate",
            category = "Nutrition",
            readMinutes = 5,
            author = "Forge Nutrition Desk",
            reviewer = "Registered Dietitian",
            summary = "Practical ways to reach 1.4–1.8 g/kg protein daily using dal, paneer, curd, eggs, soy, fish, and chicken without extreme diets.",
            sections = listOf(
                "Anchor Every Meal First" to "Traditional plates often lead with 70% rice or dosa. Anchor each meal with 25–35 g of protein first (2–3 eggs, 100 g paneer/tofu, 150 g chicken/fish, or curd + chana) and balance carbs around training.",
                "Weigh Raw vs Cooked Consistently" to "100 g dry rice yields ~280 g cooked rice. Always match your diary entry to either dry or cooked weight to avoid 2–3x calorie logging errors."
            ),
            citation = "ICMR-NIN Dietary Guidelines for Indians (2024) · ISSN Position Stand on Protein."
        ),
        ArticleItem(
            id = "art_sleep_recovery",
            title = "Sleep, Rest Timers & Strength Gains",
            category = "Recovery",
            readMinutes = 3,
            author = "Forge Editorial Team",
            reviewer = "Sports Physio Reviewed",
            summary = "Why 2–3 minute rest periods on compound lifts and 7–9 hours of sleep multiply weekly training quality.",
            sections = listOf(
                "Rest Intervals Matter" to "Short 45-second rests feel hard, but resting 2–3 minutes on squats, presses, and rows restores phosphocreatine stores so you complete higher-quality working volume.",
                "Sleep Debt Shrinks Synthesis" to "Sleeping under 6 hours consistently reduces muscle protein synthesis and raises perceived effort. Guard a steady bedtime window as carefully as your gym sessions."
            ),
            citation = "WHO Physical Activity & Sedentary Behaviour Guidelines."
        )
    )

    val chennaiGyms: List<GymDirectoryItem> = listOf(
        GymDirectoryItem(
            id = "gym_adyar_iron",
            name = "Adyar Strength & Conditioning Club",
            locality = "Adyar",
            pinCode = "600020",
            address = "2nd Main Rd, Gandhi Nagar, Adyar, Chennai",
            hours = "05:30 AM – 10:00 PM",
            amenities = listOf("Power Racks", "Free Weights", "AC", "Showers"),
            sourceProvenance = "OpenStreetMap / Verified Local Directory"
        ),
        GymDirectoryItem(
            id = "gym_annanagar_barbell",
            name = "Anna Nagar Barbell House",
            locality = "Anna Nagar",
            pinCode = "600040",
            address = "2nd Avenue, Near Tower Park, Anna Nagar, Chennai",
            hours = "05:00 AM – 10:30 PM",
            amenities = listOf("Olympic Platforms", "Turf Zone", "Cardio", "Lockers"),
            sourceProvenance = "OpenStreetMap / Verified Local Directory"
        ),
        GymDirectoryItem(
            id = "gym_velachery_pulse",
            name = "Velachery Performance Lab",
            locality = "Velachery",
            pinCode = "600042",
            address = "100 Feet Bypass Rd, Vijayanagar, Velachery, Chennai",
            hours = "06:00 AM – 10:00 PM",
            amenities = listOf("Cable Machines", "Dumbbells up to 50 kg", "Parking", "AC"),
            sourceProvenance = "Overture Maps / Verified Local Directory"
        ),
        GymDirectoryItem(
            id = "gym_tnagar_fit",
            name = "T. Nagar Central Fitness Arena",
            locality = "T. Nagar",
            pinCode = "600017",
            address = "North Usman Rd, T. Nagar, Chennai",
            hours = "05:30 AM – 09:30 PM",
            amenities = listOf("Strength Zone", "Cardio Deck", "Mobility Mat Area"),
            sourceProvenance = "OpenStreetMap / Verified Local Directory"
        ),
        GymDirectoryItem(
            id = "gym_omr_kinetic",
            name = "OMR Kinetic Fitness Studio",
            locality = "OMR Perungudi",
            pinCode = "600096",
            address = "Rajiv Gandhi Salai (OMR), Perungudi, Chennai",
            hours = "05:30 AM – 11:00 PM",
            amenities = listOf("24/7 Keycard Trial", "Functional Rig", "Showers", "Parking"),
            sourceProvenance = "Overture Maps / Verified Local Directory"
        ),
        GymDirectoryItem(
            id = "gym_besant_coast",
            name = "Besant Nagar Coastal Athletic",
            locality = "Besant Nagar",
            pinCode = "600090",
            address = "4th Main Rd, Near Elliot's Beach, Besant Nagar, Chennai",
            hours = "05:30 AM – 09:30 PM",
            amenities = listOf("Kettlebells", "Squat Racks", "Open-Air Recovery Deck"),
            sourceProvenance = "OpenStreetMap / Verified Local Directory"
        ),
        GymDirectoryItem(
            id = "gym_nungambakkam_prime",
            name = "Nungambakkam Prime Athletics",
            locality = "Nungambakkam",
            pinCode = "600034",
            address = "Khader Nawaz Khan Rd, Nungambakkam, Chennai",
            hours = "06:00 AM – 10:00 PM",
            amenities = listOf("Personal Training", "Free Weights", "Steam Room", "Valet"),
            sourceProvenance = "Overture Maps / Verified Local Directory"
        )
    )
}
