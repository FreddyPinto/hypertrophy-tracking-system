package com.example.data.seed

import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.EquipmentItemEntity
import com.example.data.local.ExerciseLogEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WeeklyAdherenceEntity
import com.example.domain.model.ProgramPeriodization
import com.example.domain.model.SessionType

object SeedData {

    data class ExerciseTemplate(
        val orderIndex: Int,
        val name: String,
        val type: String,
        val isPerLeg: Boolean = false,
        val isTimedSeconds: Boolean = false,
        val stdSets: Int,
        val stdMin: Int,
        val stdMax: Int,
        val deloadSets: Int,
        val deloadMin: Int,
        val deloadMax: Int,
        val defaultRestSec: Int,
        val defaultCue: String,
    )

    private data class HistoricalRow(
        val week: Int,
        val session: SessionType,
        val orderIndex: Int,
        val date: String,
        val loadKg: Double,
        val s1: Int?,
        val s2: Int?,
        val s3: Int?,
        val s4: Int?,
        val restSec: Int,
        val rir: Int,
        val notes: String,
    )

    val initialProfile = UserProfileEntity(
        id = 1,
        fullName = "Freddy Pinto",
        email = "freddy.j.pinto.a@gmail.com",
        programName = "12-Week Calisthenics & Weighted Backpack Hypertrophy",
        dynamicColorEnabled = false,
        darkThemeEnabled = true,
    )

    val initialBodyMeasurements = listOf(
        BodyMeasurementEntity(
            date = "2026-12-07",
            weightKg = 62.0,
            waistCm = null,
            chestCm = null,
            upperArmCm = null,
            thighCm = null,
            notes = "Initial baseline body weight (Week 1 start)",
        )
    )

    val initialEquipment = listOf(
        EquipmentItemEntity(
            id = 1,
            name = "Pull-up bar",
            description = "Doorway or wall-mounted bar for pull-ups and chin-ups",
            isChecked = true,
        ),
        EquipmentItemEntity(
            id = 2,
            name = "Resistance bands",
            description = "Light to medium bands for lateral raises and triceps extensions",
            isChecked = true,
        ),
        EquipmentItemEntity(
            id = 3,
            name = "Sturdy backpack with books/weights",
            description = "Progressive overload resistance (4–53+ kg across movements)",
            isChecked = true,
        ),
        EquipmentItemEntity(
            id = 4,
            name = "Floor sliders",
            description = "Towels, socks, or sliders on smooth floor for hamstring curls",
            isChecked = true,
        ),
        EquipmentItemEntity(
            id = 5,
            name = "Low bar or suspension trainer",
            description = "For inverted rows and inverted face pulls",
            isChecked = true,
        ),
        EquipmentItemEntity(
            id = 6,
            name = "Stopwatch / mobile app",
            description = "Built into Hypertrophy 12W for rest countdowns and plank holds",
            isChecked = true,
        ),
    )

    val initialWeeklyAdherence: List<WeeklyAdherenceEntity> = listOf(
        WeeklyAdherenceEntity(
            weekNumber = 1,
            phase = "Block 1: Base",
            startDate = "2026-12-07",
            upperADone = true,
            lowerADone = true,
            upperBDone = true,
            lowerBDone = true,
            observation = "Initial calibration of backpack weights and strict technique",
        ),
        WeeklyAdherenceEntity(
            weekNumber = 2,
            phase = "Block 1: Base",
            startDate = "2026-12-16",
            upperADone = true,
            lowerADone = true,
            upperBDone = true,
            lowerBDone = true,
            observation = "Consolidation of baseline repetitions with good execution",
        ),
        WeeklyAdherenceEntity(
            weekNumber = 3,
            phase = "Block 1: Base",
            startDate = "2026-12-24",
            upperADone = true,
            lowerADone = true,
            upperBDone = true,
            lowerBDone = false,
            observation = "Aiming for upper rep limit before deload",
        ),
        WeeklyAdherenceEntity(
            weekNumber = 4,
            phase = "Deload 1",
            startDate = null,
            upperADone = false,
            lowerADone = false,
            upperBDone = false,
            lowerBDone = false,
            observation = "Sets reduced by 50%, light loads, RIR 3-4",
        ),
        WeeklyAdherenceEntity(
            weekNumber = 5,
            phase = "Block 2: Progression",
            startDate = null,
            upperADone = false,
            lowerADone = false,
            upperBDone = false,
            lowerBDone = false,
            observation = "Restart with renewed energy; rep increase",
        ),
        WeeklyAdherenceEntity(
            weekNumber = 6,
            phase = "Block 2: Progression",
            startDate = null,
            upperADone = false,
            lowerADone = false,
            upperBDone = false,
            lowerBDone = false,
            observation = "Maintain RIR 1-2 on key exercises without going to failure",
        ),
        WeeklyAdherenceEntity(
            weekNumber = 7,
            phase = "Block 2: Progression",
            startDate = null,
            upperADone = false,
            lowerADone = false,
            upperBDone = false,
            lowerBDone = false,
            observation = "Consolidate backpack load increase if reps were completed",
        ),
        WeeklyAdherenceEntity(
            weekNumber = 8,
            phase = "Deload 2",
            startDate = null,
            upperADone = false,
            lowerADone = false,
            upperBDone = false,
            lowerBDone = false,
            observation = "Second strategic deload; dissipate joint fatigue",
        ),
        WeeklyAdherenceEntity(
            weekNumber = 9,
            phase = "Block 3: Intensification",
            startDate = null,
            upperADone = false,
            lowerADone = false,
            upperBDone = false,
            lowerBDone = false,
            observation = "Increase mechanical difficulty and weight on pull-ups and push-ups",
        ),
        WeeklyAdherenceEntity(
            weekNumber = 10,
            phase = "Block 3: Intensification",
            startDate = null,
            upperADone = false,
            lowerADone = false,
            upperBDone = false,
            lowerBDone = false,
            observation = "Maximum focus on intensity and movement quality for legs",
        ),
        WeeklyAdherenceEntity(
            weekNumber = 11,
            phase = "Block 3: Intensification",
            startDate = null,
            upperADone = false,
            lowerADone = false,
            upperBDone = false,
            lowerBDone = false,
            observation = "Volume and load peak of the hypertrophy cycle",
        ),
        WeeklyAdherenceEntity(
            weekNumber = 12,
            phase = "Final Evaluation",
            startDate = null,
            upperADone = false,
            lowerADone = false,
            upperBDone = false,
            lowerBDone = false,
            observation = "Technical rep test and overall program review",
        ),
    )

    val templatesBySession: Map<SessionType, List<ExerciseTemplate>> = mapOf(
        SessionType.UPPER_A to listOf(
            ExerciseTemplate(
                orderIndex = 1,
                name = "Weighted or decline push-ups",
                type = "Compound",
                stdSets = 4, stdMin = 8, stdMax = 15,
                deloadSets = 2, deloadMin = 8, deloadMax = 12,
                defaultRestSec = 120,
                defaultCue = "Controlled 2s eccentric, lower chest near floor without sagging hips",
            ),
            ExerciseTemplate(
                orderIndex = 2,
                name = "Pull-ups",
                type = "Compound",
                stdSets = 4, stdMin = 6, stdMax = 12,
                deloadSets = 2, deloadMin = 6, deloadMax = 10,
                defaultRestSec = 180,
                defaultCue = "Full dead-hang to chin above bar, strict form without kipping",
            ),
            ExerciseTemplate(
                orderIndex = 3,
                name = "Pike push-ups",
                type = "Compound",
                stdSets = 3, stdMin = 8, stdMax = 12,
                deloadSets = 2, deloadMin = 8, deloadMax = 10,
                defaultRestSec = 120,
                defaultCue = "Keep hips high, lower head forward of hands, press overhead cleanly",
            ),
            ExerciseTemplate(
                orderIndex = 4,
                name = "Inverted rows",
                type = "Compound",
                stdSets = 3, stdMin = 8, stdMax = 15,
                deloadSets = 2, deloadMin = 8, deloadMax = 12,
                defaultRestSec = 120,
                defaultCue = "Straight plank body line, pull chest to bar and squeeze scapulae",
            ),
            ExerciseTemplate(
                orderIndex = 5,
                name = "Backpack biceps curls",
                type = "Isolation",
                stdSets = 2, stdMin = 10, stdMax = 15,
                deloadSets = 1, deloadMin = 10, deloadMax = 12,
                defaultRestSec = 60,
                defaultCue = "Elbows pinned at sides, smooth eccentric lowering without swinging",
            ),
            ExerciseTemplate(
                orderIndex = 6,
                name = "Resistance-band triceps extensions",
                type = "Isolation",
                stdSets = 2, stdMin = 10, stdMax = 20,
                deloadSets = 1, deloadMin = 10, deloadMax = 15,
                defaultRestSec = 60,
                defaultCue = "Keep elbows tucked, pause briefly at full triceps lockout",
            ),
        ),
        SessionType.LOWER_A to listOf(
            ExerciseTemplate(
                orderIndex = 1,
                name = "Bulgarian split squats",
                type = "Compound",
                isPerLeg = true,
                stdSets = 4, stdMin = 8, stdMax = 12,
                deloadSets = 2, deloadMin = 8, deloadMax = 10,
                defaultRestSec = 120,
                defaultCue = "Controlled descent, slight forward torso lean, equal reps per leg",
            ),
            ExerciseTemplate(
                orderIndex = 2,
                name = "Backpack squats",
                type = "Compound",
                stdSets = 3, stdMin = 10, stdMax = 15,
                deloadSets = 2, deloadMin = 10, deloadMax = 12,
                defaultRestSec = 120,
                defaultCue = "Hold backpack snugly, knees tracking over toes to parallel depth",
            ),
            ExerciseTemplate(
                orderIndex = 3,
                name = "Sliding hamstring curls",
                type = "Accessory",
                stdSets = 3, stdMin = 8, stdMax = 15,
                deloadSets = 2, deloadMin = 8, deloadMax = 10,
                defaultRestSec = 60,
                defaultCue = "Keep hips bridged throughout extension and curl phases",
            ),
            ExerciseTemplate(
                orderIndex = 4,
                name = "Single-leg glute bridges",
                type = "Accessory",
                isPerLeg = true,
                stdSets = 3, stdMin = 10, stdMax = 15,
                deloadSets = 2, deloadMin = 10, deloadMax = 12,
                defaultRestSec = 60,
                defaultCue = "Drive through heel with 1s peak glute squeeze, level pelvis",
            ),
            ExerciseTemplate(
                orderIndex = 5,
                name = "Single-leg calf raises",
                type = "Isolation",
                isPerLeg = true,
                stdSets = 4, stdMin = 12, stdMax = 20,
                deloadSets = 2, deloadMin = 12, deloadMax = 15,
                defaultRestSec = 60,
                defaultCue = "Full stretch at bottom and 1–2s squeeze at top contraction",
            ),
            ExerciseTemplate(
                orderIndex = 6,
                name = "Reverse crunches",
                type = "Core",
                stdSets = 3, stdMin = 12, stdMax = 20,
                deloadSets = 2, deloadMin = 10, deloadMax = 15,
                defaultRestSec = 60,
                defaultCue = "Curl pelvis upward with abdominal control, no leg swing",
            ),
        ),
        SessionType.UPPER_B to listOf(
            ExerciseTemplate(
                orderIndex = 1,
                name = "Feet-elevated weighted push-ups",
                type = "Compound",
                stdSets = 3, stdMin = 8, stdMax = 12,
                deloadSets = 2, deloadMin = 8, deloadMax = 10,
                defaultRestSec = 120,
                defaultCue = "Stable elevated platform, straight core line, upper chest emphasis",
            ),
            ExerciseTemplate(
                orderIndex = 2,
                name = "Chin-ups",
                type = "Compound",
                stdSets = 3, stdMin = 6, stdMax = 12,
                deloadSets = 2, deloadMin = 6, deloadMax = 8,
                defaultRestSec = 180,
                defaultCue = "Supinated grip, pull chest toward bar without leg momentum",
            ),
            ExerciseTemplate(
                orderIndex = 3,
                name = "Inverted rows",
                type = "Compound",
                stdSets = 3, stdMin = 10, stdMax = 15,
                deloadSets = 2, deloadMin = 8, deloadMax = 10,
                defaultRestSec = 120,
                defaultCue = "Slightly wider overhand grip, pause 1s squeezing upper back",
            ),
            ExerciseTemplate(
                orderIndex = 4,
                name = "Diamond push-ups",
                type = "Compound",
                stdSets = 3, stdMin = 8, stdMax = 15,
                deloadSets = 2, deloadMin = 8, deloadMax = 10,
                defaultRestSec = 120,
                defaultCue = "Hands close under sternum, elbows tucked for triceps and inner chest",
            ),
            ExerciseTemplate(
                orderIndex = 5,
                name = "Resistance-band lateral raises",
                type = "Isolation",
                stdSets = 3, stdMin = 12, stdMax = 20,
                deloadSets = 2, deloadMin = 10, deloadMax = 12,
                defaultRestSec = 60,
                defaultCue = "Soft elbow bend, raise to shoulder height with pure delt tension",
            ),
            ExerciseTemplate(
                orderIndex = 6,
                name = "Inverted face pulls",
                type = "Isolation",
                stdSets = 3, stdMin = 12, stdMax = 20,
                deloadSets = 2, deloadMin = 10, deloadMax = 12,
                defaultRestSec = 120,
                defaultCue = "Pull toward forehead with elbows high and external shoulder rotation",
            ),
            ExerciseTemplate(
                orderIndex = 7,
                name = "Backpack biceps curls",
                type = "Isolation",
                stdSets = 2, stdMin = 10, stdMax = 15,
                deloadSets = 1, deloadMin = 10, deloadMax = 12,
                defaultRestSec = 60,
                defaultCue = "Continuous tension and strict control through full elbow flexion",
            ),
        ),
        SessionType.LOWER_B to listOf(
            ExerciseTemplate(
                orderIndex = 1,
                name = "Assisted pistol squats",
                type = "Compound",
                isPerLeg = true,
                stdSets = 3, stdMin = 6, stdMax = 10,
                deloadSets = 2, deloadMin = 6, deloadMax = 8,
                defaultRestSec = 180,
                defaultCue = "Light fingertip support for balance, full depth on each leg",
            ),
            ExerciseTemplate(
                orderIndex = 2,
                name = "Backpack Romanian deadlifts",
                type = "Compound",
                stdSets = 4, stdMin = 10, stdMax = 15,
                deloadSets = 2, deloadMin = 10, deloadMax = 12,
                defaultRestSec = 180,
                defaultCue = "Hinge hips back with neutral spine, feel deep hamstring stretch",
            ),
            ExerciseTemplate(
                orderIndex = 3,
                name = "Reverse lunges",
                type = "Compound",
                isPerLeg = true,
                stdSets = 3, stdMin = 10, stdMax = 12,
                deloadSets = 2, deloadMin = 8, deloadMax = 10,
                defaultRestSec = 120,
                defaultCue = "Controlled step back, upright torso, back knee lightly grazes floor",
            ),
            ExerciseTemplate(
                orderIndex = 4,
                name = "Sliding hamstring curls",
                type = "Accessory",
                stdSets = 3, stdMin = 8, stdMax = 15,
                deloadSets = 2, deloadMin = 8, deloadMax = 10,
                defaultRestSec = 60,
                defaultCue = "Smooth floor slide with hips elevated throughout full range",
            ),
            ExerciseTemplate(
                orderIndex = 5,
                name = "Single-leg calf raises",
                type = "Isolation",
                isPerLeg = true,
                stdSets = 4, stdMin = 12, stdMax = 20,
                deloadSets = 2, deloadMin = 12, deloadMax = 15,
                defaultRestSec = 60,
                defaultCue = "Lower heel completely for stretch, pause 1–2s at peak contraction",
            ),
            ExerciseTemplate(
                orderIndex = 6,
                name = "Plank",
                type = "Core (Timed)",
                isTimedSeconds = true,
                stdSets = 3, stdMin = 30, stdMax = 60,
                deloadSets = 2, deloadMin = 30, deloadMax = 40,
                defaultRestSec = 60,
                defaultCue = "Brace abs and glutes, flat spine and scapular alignment (seconds)",
            ),
        ),
    )

    private val week3LowerBPendingCues: Map<Int, String> = mapOf(
        1 to "Aim to complete 10 reps before deload",
        2 to "Approach 15-rep ceiling with impeccable form",
        3 to "Hold light backpack at chest if 12 reps are easy",
        4 to "Aim for 12-15 reps per set",
        5 to "Reach 20 calf reps with RIR 1-2",
        6 to "Hold full 60 seconds on first set",
    )

    private val historicalCompletedRows: List<HistoricalRow> = listOf(
        // ---------------- UPPER A (Weeks 1-3: 590 Total Reps) ----------------
        HistoricalRow(1, SessionType.UPPER_A, 1, "2026-12-07", 0.0, 15, 15, 15, 15, 60, 2, "Securely fitted backpack with books, lower chest close to floor, avoid bouncing"),
        HistoricalRow(1, SessionType.UPPER_A, 2, "2026-12-07", 0.0, 6, 6, 4, 3, 180, 1, "Full controlled range of motion. If 12 become easy, add backpack resistance"),
        HistoricalRow(1, SessionType.UPPER_A, 3, "2026-12-07", 0.0, 12, 10, 8, null, 60, 1, "Progress toward elevated-feet pike push-ups as shoulder strength improves"),
        HistoricalRow(1, SessionType.UPPER_A, 4, "2026-12-07", 0.0, 12, 10, 8, null, 60, 1, "Keep body straight, pull chest toward low bar or suspension trainer"),
        HistoricalRow(1, SessionType.UPPER_A, 5, "2026-12-07", 8.0, 15, 15, null, null, 60, 2, "Elbows fixed at sides, controlled eccentric lowering"),
        HistoricalRow(1, SessionType.UPPER_A, 6, "2026-12-07", 4.0, 20, 17, null, null, 60, 1, "Full extension, lock out elbows at end without swinging"),

        HistoricalRow(2, SessionType.UPPER_A, 1, "2026-12-16", 4.0, 15, 12, 10, 10, 120, 2, "Maintain 2-0-1 tempo without hips sagging"),
        HistoricalRow(2, SessionType.UPPER_A, 2, "2026-12-16", 0.0, 6, 6, 5, 4, 180, 1, "Chin above bar with brief pause"),
        HistoricalRow(2, SessionType.UPPER_A, 3, "2026-12-16", 0.0, 12, 12, 10, null, 120, 2, "Keep hips high and head between arms"),
        HistoricalRow(2, SessionType.UPPER_A, 4, "2026-12-16", 0.0, 12, 10, 9, null, 120, 1, "Squeeze shoulder blades 1s at top of pull"),
        HistoricalRow(2, SessionType.UPPER_A, 5, "2026-12-16", 8.0, 15, 15, null, null, 60, 1, "Pack books tightly to prevent swinging"),
        HistoricalRow(2, SessionType.UPPER_A, 6, "2026-12-16", 8.0, 15, 12, null, null, 60, 3, "Elbows tucked at sides without flaring"),

        HistoricalRow(3, SessionType.UPPER_A, 1, "2026-12-24", 4.0, 15, 12, 9, 8, 120, 2, "Aim for upper rep limit before deload"),
        HistoricalRow(3, SessionType.UPPER_A, 2, "2026-12-24", 0.0, 6, 6, 6, 6, 180, 1, "Maintain RIR 2; do not go to technical failure"),
        HistoricalRow(3, SessionType.UPPER_A, 3, "2026-12-24", 0.0, 12, 12, 12, null, 120, 2, "Try elevating feet on a low step or cushion"),
        HistoricalRow(3, SessionType.UPPER_A, 4, "2026-12-24", 0.0, 15, 12, 8, null, 120, 2, "Continuous tension in lats and mid-traps"),
        HistoricalRow(3, SessionType.UPPER_A, 5, "2026-12-24", 10.0, 10, 10, null, null, 60, 2, "Maximum muscle pump in the upper rep range"),
        HistoricalRow(3, SessionType.UPPER_A, 6, "2026-12-24", 8.0, 20, 15, null, null, 60, 2, "1-second isometric pause at full extension"),

        // ---------------- LOWER A (Weeks 1-3: 825 Total Reps) ----------------
        HistoricalRow(1, SessionType.LOWER_A, 1, "2026-12-09", 0.0, 12, 10, 8, 8, 60, 1, "Use backpack for additional resistance, control descent and maintain balance (per leg)"),
        HistoricalRow(1, SessionType.LOWER_A, 2, "2026-12-09", 8.0, 15, 15, 15, null, 60, 4, "Hold loaded backpack against chest, comfortable controlled depth"),
        HistoricalRow(1, SessionType.LOWER_A, 3, "2026-12-09", 0.0, 15, 12, 10, null, 60, 2, "Heels on towels or sliders on smooth floor, extend and curl legs slowly"),
        HistoricalRow(1, SessionType.LOWER_A, 4, "2026-12-09", 0.0, 15, 15, 15, null, 60, 2, "1s pause at top squeezing glute, level hips (per leg)"),
        HistoricalRow(1, SessionType.LOWER_A, 5, "2026-12-09", 0.0, 20, 20, 20, 20, 60, 4, "1-2s pause at maximum stretch and top contraction (per leg)"),
        HistoricalRow(1, SessionType.LOWER_A, 6, "2026-12-09", 0.0, 12, 12, 12, null, 60, 1, "Lift pelvis off floor without leg momentum, abdominal control"),

        HistoricalRow(2, SessionType.LOWER_A, 1, "2026-12-17", 0.0, 12, 12, 12, 12, 120, 2, "Torso slightly leaned forward for greater glute activation"),
        HistoricalRow(2, SessionType.LOWER_A, 2, "2026-12-17", 10.0, 12, 12, 10, null, 120, 2, "Knees aligned with toes, parallel depth"),
        HistoricalRow(2, SessionType.LOWER_A, 3, "2026-12-17", 0.0, 15, 15, 15, null, 60, 1, "Keep hips elevated throughout the curl"),
        HistoricalRow(2, SessionType.LOWER_A, 4, "2026-12-17", 4.0, 12, 12, 10, null, 60, 1, "Drive hard through heel without hyperextending lower back"),
        HistoricalRow(2, SessionType.LOWER_A, 5, "2026-12-17", 4.0, 20, 17, 16, 14, 60, 1, "Lightly touch wall for balance only"),
        HistoricalRow(2, SessionType.LOWER_A, 6, "2026-12-17", 0.0, 15, 15, 12, null, 60, 2, "Exhale while lifting pelvis, curling lumbar spine"),

        HistoricalRow(3, SessionType.LOWER_A, 1, "2026-12-26", 8.0, 12, 12, 12, 12, 120, 2, "Aim for upper limit (12 reps) on both legs"),
        HistoricalRow(3, SessionType.LOWER_A, 2, "2026-12-26", 10.0, 15, 15, 15, null, 120, 2, "Approach 15 repetitions with RIR 2"),
        HistoricalRow(3, SessionType.LOWER_A, 3, "2026-12-26", 0.0, 15, 15, 15, null, 60, 3, "3-second eccentric phase to stimulate hamstrings"),
        HistoricalRow(3, SessionType.LOWER_A, 4, "2026-12-26", 10.0, 12, 10, 10, null, 60, 2, "Add light book on pelvis if very easy"),
        HistoricalRow(3, SessionType.LOWER_A, 5, "2026-12-26", 4.0, 20, 17, 16, 15, 60, 0, "Try reaching 20 reps on the first set"),
        HistoricalRow(3, SessionType.LOWER_A, 6, "2026-12-26", 0.0, 12, 12, 12, null, 60, 1, "1-second pause with pelvis elevated"),

        // ---------------- UPPER B (Weeks 1-3: 693 Total Reps) ----------------
        HistoricalRow(1, SessionType.UPPER_B, 1, "2026-12-10", 0.0, 12, 10, 8, null, 60, 1, "Elevate feet on stable platform, add backpack resistance when appropriate"),
        HistoricalRow(1, SessionType.UPPER_B, 2, "2026-12-10", 0.0, 6, 5, 4, null, 180, 1, "Underhand grip, avoid swinging, extra stimulus for biceps and lats"),
        HistoricalRow(1, SessionType.UPPER_B, 3, "2026-12-10", 0.0, 12, 10, 8, null, 180, 1, "Vary to slightly wider overhand grip to emphasize upper back"),
        HistoricalRow(1, SessionType.UPPER_B, 4, "2026-12-10", 0.0, 12, 10, 8, null, 60, 1, "Hands together under sternum, elbows tucked to torso (triceps/chest)"),
        HistoricalRow(1, SessionType.UPPER_B, 5, "2026-12-10", 8.0, 20, 18, 15, null, 60, 1, "Elbows slightly bent, raise arms to shoulder height"),
        HistoricalRow(1, SessionType.UPPER_B, 6, "2026-12-10", 0.0, 12, 10, 8, null, 60, 1, "Pull toward face with elbows elevated (rear delts and traps)"),
        HistoricalRow(1, SessionType.UPPER_B, 7, "2026-12-10", 8.0, 15, 15, null, null, 60, 2, "Focus on continuous tension and pump at end of session"),

        HistoricalRow(2, SessionType.UPPER_B, 1, "2026-12-20", 0.0, 12, 12, 12, null, 120, 3, "Align hips with back, avoid arching lower back"),
        HistoricalRow(2, SessionType.UPPER_B, 2, "2026-12-20", 0.0, 6, 6, 6, null, 180, 0, "Pull until chest nearly touches bar, no swinging"),
        HistoricalRow(2, SessionType.UPPER_B, 3, "2026-12-20", 0.0, 10, 10, 10, null, 180, 0, "1-second pause at top to squeeze shoulder blades"),
        HistoricalRow(2, SessionType.UPPER_B, 4, "2026-12-20", 0.0, 15, 15, 12, null, 60, 3, "Control 2-second descent, powerful push"),
        HistoricalRow(2, SessionType.UPPER_B, 5, "2026-12-20", 8.0, 20, 15, 12, null, 60, 3, "No body momentum, pure deltoid isolation"),
        HistoricalRow(2, SessionType.UPPER_B, 6, "2026-12-20", 0.0, 12, 10, 10, null, 120, 0, "External rotation at the end of the pull"),
        HistoricalRow(2, SessionType.UPPER_B, 7, "2026-12-20", 10.0, 15, 12, null, null, 60, 3, "Keep backpack snug against body"),

        HistoricalRow(3, SessionType.UPPER_B, 1, "2026-12-28", 4.0, 12, 12, 12, null, 60, 1, "Aim to complete 12 reps on all 3 sets before deload"),
        HistoricalRow(3, SessionType.UPPER_B, 2, "2026-12-28", 0.0, 6, 6, 6, null, 180, 1, "Strict form with RIR 2; do not swing legs"),
        HistoricalRow(3, SessionType.UPPER_B, 3, "2026-12-28", 0.0, 15, 12, 10, null, 120, 2, "Increase reps toward the 15-rep limit"),
        HistoricalRow(3, SessionType.UPPER_B, 4, "2026-12-28", 0.0, 15, 15, 12, null, 120, 2, "Approach 15 reps per set with RIR 1-2"),
        HistoricalRow(3, SessionType.UPPER_B, 5, "2026-12-28", 8.0, 15, 15, 12, null, 60, 2, "Try reaching 20 reps on 1st set while keeping form"),
        HistoricalRow(3, SessionType.UPPER_B, 6, "2026-12-28", 0.0, 15, 15, 12, null, 120, 2, "Maintain 2-second sustained tension at peak"),
        HistoricalRow(3, SessionType.UPPER_B, 7, "2026-12-28", 10.0, 15, 11, null, null, 60, 0, "Full pump before Week 4 rest"),

        // ---------------- LOWER B (Weeks 1-2: 786 Total Volume; W3 Pending) ----------------
        HistoricalRow(1, SessionType.LOWER_B, 1, "2026-12-13", 0.0, 6, 6, 6, null, 60, 1, "Hold door frame or post for balance (per leg)"),
        HistoricalRow(1, SessionType.LOWER_B, 2, "2026-12-13", 50.0, 15, 15, 15, 15, 180, 1, "Push hips back, neutral spine, feel hamstring stretch"),
        HistoricalRow(1, SessionType.LOWER_B, 3, "2026-12-13", 0.0, 10, 12, 12, null, 60, 2, "Controlled step back, back knee lightly grazes floor (per leg)"),
        HistoricalRow(1, SessionType.LOWER_B, 4, "2026-12-13", 0.0, 8, 15, 10, null, 60, 1, "Controlled slide with towels or socks on smooth floor"),
        HistoricalRow(1, SessionType.LOWER_B, 5, "2026-12-13", 0.0, 20, 20, 20, 20, 60, 4, "Full range with 1-2s pause at top (per leg)"),
        HistoricalRow(1, SessionType.LOWER_B, 6, "2026-12-13", 0.0, 60, 60, 60, null, 60, 1, "Keep abs and glutes braced, flat back without arching (sec)"),

        HistoricalRow(2, SessionType.LOWER_B, 1, "2026-12-22", 0.0, 10, 10, 6, null, 180, 2, "Reduce grip support for greater leg effort"),
        HistoricalRow(2, SessionType.LOWER_B, 2, "2026-12-22", 53.0, 12, 12, 10, 10, 180, 3, "Knees slightly unlocked but fixed, pure hip hinge"),
        HistoricalRow(2, SessionType.LOWER_B, 3, "2026-12-22", 8.0, 12, 12, 12, null, 120, 1, "Keep torso steady, avoid lateral swaying"),
        HistoricalRow(2, SessionType.LOWER_B, 4, "2026-12-22", 0.0, 15, 15, 15, null, 60, 3, "Keep pelvis elevated throughout entire range"),
        HistoricalRow(2, SessionType.LOWER_B, 5, "2026-12-22", 4.0, 20, 16, 15, 14, 60, 0, "Lower heel completely for maximum stretch"),
        HistoricalRow(2, SessionType.LOWER_B, 6, "2026-12-22", 0.0, 60, 60, 45, null, 60, 0, "Aim for 45-50 seconds keeping scapular alignment"),
    )

    fun buildAllExerciseLogs(): List<ExerciseLogEntity> {
        val historyLookup = historicalCompletedRows.associateBy {
            Triple(it.week, it.session, it.orderIndex)
        }
        val latestLoadByKey = mutableMapOf<Pair<SessionType, Int>, Double>()

        val result = mutableListOf<ExerciseLogEntity>()

        for (week in 1..12) {
            val isDeload = ProgramPeriodization.isDeloadWeek(week)
            for (session in SessionType.entries) {
                val templates = templatesBySession[session].orEmpty()
                for (tpl in templates) {
                    val key = Triple(week, session, tpl.orderIndex)
                    val hist = historyLookup[key]
                    val prescribedSets = if (isDeload) tpl.deloadSets else tpl.stdSets
                    val minReps = if (isDeload) tpl.deloadMin else tpl.stdMin
                    val maxReps = if (isDeload) tpl.deloadMax else tpl.stdMax

                    if (hist != null) {
                        latestLoadByKey[session to tpl.orderIndex] = hist.loadKg
                        result.add(
                            ExerciseLogEntity(
                                weekNumber = week,
                                sessionType = session.code,
                                orderIndex = tpl.orderIndex,
                                exerciseName = tpl.name,
                                exerciseType = tpl.type,
                                isPerLeg = tpl.isPerLeg,
                                isTimedSeconds = tpl.isTimedSeconds,
                                prescribedSets = prescribedSets,
                                minReps = minReps,
                                maxReps = maxReps,
                                defaultRestSeconds = tpl.defaultRestSec,
                                date = hist.date,
                                loadKg = hist.loadKg,
                                set1 = hist.s1,
                                set2 = hist.s2,
                                set3 = hist.s3,
                                set4 = hist.s4,
                                restSeconds = hist.restSec,
                                rir = hist.rir,
                                notes = hist.notes,
                                isCompleted = true,
                            )
                        )
                    } else {
                        val carriedLoad = if (isDeload) {
                            0.0
                        } else {
                            latestLoadByKey[session to tpl.orderIndex] ?: 0.0
                        }
                        val cue = when {
                            week == 3 && session == SessionType.LOWER_B ->
                                week3LowerBPendingCues[tpl.orderIndex] ?: tpl.defaultCue
                            isDeload ->
                                "Deload week: light load, crisp form, leave 3–4 RIR (${tpl.defaultCue})"
                            week == 12 ->
                                "Final evaluation week: test technical rep maximum at RIR 1"
                            else -> tpl.defaultCue
                        }
                        result.add(
                            ExerciseLogEntity(
                                weekNumber = week,
                                sessionType = session.code,
                                orderIndex = tpl.orderIndex,
                                exerciseName = tpl.name,
                                exerciseType = tpl.type,
                                isPerLeg = tpl.isPerLeg,
                                isTimedSeconds = tpl.isTimedSeconds,
                                prescribedSets = prescribedSets,
                                minReps = minReps,
                                maxReps = maxReps,
                                defaultRestSeconds = tpl.defaultRestSec,
                                date = null,
                                loadKg = carriedLoad,
                                set1 = null,
                                set2 = null,
                                set3 = null,
                                set4 = null,
                                restSeconds = tpl.defaultRestSec,
                                rir = null,
                                notes = cue,
                                isCompleted = false,
                            )
                        )
                    }
                }
            }
        }
        return result
    }
}
