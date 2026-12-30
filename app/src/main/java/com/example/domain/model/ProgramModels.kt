package com.example.domain.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

enum class SessionType(
    val code: String,
    val displayName: String,
    val dayOfWeek: String,
    val focusTitle: String,
    val muscleGroups: String,
    val estimatedMinutes: String,
    val isUpperBody: Boolean,
) {
    UPPER_A(
        code = "UPPER_A",
        displayName = "Upper A",
        dayOfWeek = "Monday",
        focusTitle = "Upper-Body Strength",
        muscleGroups = "Chest, Back, Shoulders, Arms",
        estimatedMinutes = "45–70 min",
        isUpperBody = true,
    ),
    LOWER_A(
        code = "LOWER_A",
        displayName = "Lower A",
        dayOfWeek = "Tuesday",
        focusTitle = "Quads & Glutes",
        muscleGroups = "Quads, Glutes, Hamstrings, Calves, Core",
        estimatedMinutes = "45–70 min",
        isUpperBody = false,
    ),
    UPPER_B(
        code = "UPPER_B",
        displayName = "Upper B",
        dayOfWeek = "Thursday",
        focusTitle = "Upper-Body Hypertrophy",
        muscleGroups = "Chest, Back, Lateral/Rear Delts, Arms",
        estimatedMinutes = "45–70 min",
        isUpperBody = true,
    ),
    LOWER_B(
        code = "LOWER_B",
        displayName = "Lower B",
        dayOfWeek = "Friday",
        focusTitle = "Posterior Chain & Core",
        muscleGroups = "Hamstrings, Glutes, Legs, Core",
        estimatedMinutes = "45–70 min",
        isUpperBody = false,
    );

    companion object {
        fun fromCode(code: String): SessionType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: UPPER_A
    }
}

data class WarmUpVideoSpec(
    val title: String,
    val videoId: String,
    val youtubeUrl: String,
    val embedUrl: String,
    val durationSeconds: Int = 180,
) {
    companion object {
        fun forSession(sessionType: SessionType): WarmUpVideoSpec =
            if (sessionType.isUpperBody) {
                WarmUpVideoSpec(
                    title = "3 MIN Upper Body Warm Up",
                    videoId = "UkBW7QgqzaU",
                    youtubeUrl = "https://youtu.be/UkBW7QgqzaU?si=h8WqzNf9v1sEIKQ-",
                    embedUrl = "https://www.youtube-nocookie.com/embed/UkBW7QgqzaU?playsinline=1&rel=0",
                )
            } else {
                WarmUpVideoSpec(
                    title = "3 MIN Lower Body Warm-Up",
                    videoId = "Kx9G58FGeNI",
                    youtubeUrl = "https://youtu.be/Kx9G58FGeNI?si=U5LplfFxH-ntOCEP",
                    embedUrl = "https://www.youtube-nocookie.com/embed/Kx9G58FGeNI?playsinline=1&rel=0",
                )
            }
    }
}

enum class ProgressionStatus(val label: String, val guidance: String) {
    PENDING(
        label = "Pending",
        guidance = "Complete all prescribed sets to evaluate progression.",
    ),
    ACTIVE_DELOAD(
        label = "Active Deload",
        guidance = "Focus on clean technique, reduced volume, and RIR 3–4.",
    ),
    INCREASE_LOAD(
        label = "Increase Load!",
        guidance = "Upper rep ceiling hit on every set! Add light backpack load next week and return toward lower rep target.",
    ),
    PROGRESS_REPS(
        label = "Progress Reps",
        guidance = "Keep current backpack load and add repetitions toward the top of your target range next session.",
    ),
}

object ProgramPeriodization {
    data class PhaseRule(
        val weeksLabel: String,
        val phaseName: String,
        val objective: String,
        val targetRirLabel: String,
        val volumeRule: String,
        val isDeload: Boolean,
    )

    val allPhases: List<PhaseRule> = listOf(
        PhaseRule(
            weeksLabel = "Weeks 1–3",
            phaseName = "Block 1: Base",
            objective = "Establish technique and baseline marks",
            targetRirLabel = "2–3 RIR",
            volumeRule = "Controlled 2s eccentric, calibrate backpack weights (1–3 RIR general).",
            isDeload = false,
        ),
        PhaseRule(
            weeksLabel = "Week 4",
            phaseName = "Deload 1",
            objective = "Reduce accumulated CNS fatigue",
            targetRirLabel = "3–4 RIR",
            volumeRule = "Reduce working sets by ~40–50%, 0 kg / light loads, avoid failure.",
            isDeload = true,
        ),
        PhaseRule(
            weeksLabel = "Weeks 5–7",
            phaseName = "Block 2: Progression",
            objective = "Increase reps and overload",
            targetRirLabel = "1–2 RIR",
            volumeRule = "Reach upper rep ceiling across all sets before adding load.",
            isDeload = false,
        ),
        PhaseRule(
            weeksLabel = "Week 8",
            phaseName = "Deload 2",
            objective = "Consolidate adaptations & dissipate fatigue",
            targetRirLabel = "3–4 RIR",
            volumeRule = "Reduce working sets by ~40–50%, strict form, no PRs.",
            isDeload = true,
        ),
        PhaseRule(
            weeksLabel = "Weeks 9–11",
            phaseName = "Block 3: Intensification",
            objective = "Maximum mechanical difficulty and load",
            targetRirLabel = "1–2 RIR",
            volumeRule = "Higher demand on weighted push-ups, pull-ups, squats, and RDLs.",
            isDeload = false,
        ),
        PhaseRule(
            weeksLabel = "Week 12",
            phaseName = "Final Evaluation",
            objective = "Measure 12-week cycle progress",
            targetRirLabel = "1 RIR",
            volumeRule = "Technical rep evaluation and cycle comparison vs. Week 1.",
            isDeload = false,
        ),
    )

    fun phaseForWeek(week: Int): String = when (week) {
        in 1..3 -> "Block 1: Base"
        4 -> "Deload 1"
        in 5..7 -> "Block 2: Progression"
        8 -> "Deload 2"
        in 9..11 -> "Block 3: Intensification"
        else -> "Final Evaluation"
    }

    fun isDeloadWeek(week: Int): Boolean = week == 4 || week == 8

    fun targetRirForWeek(week: Int): String = when (week) {
        in 1..3 -> "2–3 RIR"
        4, 8 -> "3–4 RIR"
        in 5..7, in 9..11 -> "1–2 RIR"
        else -> "1 RIR"
    }

    fun computeProgressionStatus(
        weekNumber: Int,
        prescribedSets: Int,
        maxReps: Int,
        setValues: List<Int?>,
    ): ProgressionStatus {
        val activeSets = setValues.take(prescribedSets)
        val totalVolume = activeSets.sumOf { it ?: 0 }
        if (totalVolume == 0) return ProgressionStatus.PENDING
        val phase = phaseForWeek(weekNumber)
        if (phase.contains("Deload", ignoreCase = true)) return ProgressionStatus.ACTIVE_DELOAD
        val allHitCeiling = activeSets.size == prescribedSets && activeSets.all { (it ?: 0) >= maxReps }
        return if (allHitCeiling) ProgressionStatus.INCREASE_LOAD else ProgressionStatus.PROGRESS_REPS
    }
}

data class NutritionTargets(
    val bodyWeightKg: Double,
    val minProteinGrams: Double,
    val optimalProteinGrams: Double,
    val maxProteinGrams: Double,
    val hydrationLiters: Double,
    val caloricSurplusRange: String = "+150 to +300 kcal/day",
    val sleepRecommendation: String = "7–9 hours/night",
    val mealDistribution: String = "3–5 meals/day (25–40 g protein/meal)",
) {
    companion object {
        fun calculate(bodyWeightKg: Double): NutritionTargets {
            val w = bodyWeightKg.coerceAtLeast(30.0)
            val hydration = ((w * 0.038) * 10.0).roundToInt() / 10.0
            return NutritionTargets(
                bodyWeightKg = w,
                minProteinGrams = ((w * 1.6) * 10.0).roundToInt() / 10.0,
                optimalProteinGrams = ((w * 1.8) * 10.0).roundToInt() / 10.0,
                maxProteinGrams = ((w * 2.2) * 10.0).roundToInt() / 10.0,
                hydrationLiters = hydration,
            )
        }
    }
}

data class WeeklyScheduleDay(
    val dayShort: String,
    val dayFull: String,
    val label: String,
    val subtitle: String,
    val sessionType: SessionType?,
)

val WEEKLY_SPLIT_SCHEDULE: List<WeeklyScheduleDay> = listOf(
    WeeklyScheduleDay("Mon", "Monday", "Upper A", "Upper-Body Strength", SessionType.UPPER_A),
    WeeklyScheduleDay("Tue", "Tuesday", "Lower A", "Quads & Glutes", SessionType.LOWER_A),
    WeeklyScheduleDay("Wed", "Wednesday", "Rest", "Active Recovery (30m)", null),
    WeeklyScheduleDay("Thu", "Thursday", "Upper B", "Upper Hypertrophy", SessionType.UPPER_B),
    WeeklyScheduleDay("Fri", "Friday", "Lower B", "Posterior Chain & Core", SessionType.LOWER_B),
    WeeklyScheduleDay("Sat", "Saturday", "Recovery", "Mobility & Nutrition", null),
    WeeklyScheduleDay("Sun", "Sunday", "Plan", "Review Logs & Loads", null),
)

enum class BodyMetricType(val label: String, val unit: String) {
    WEIGHT("Body Weight", "kg"),
    WAIST("Waist", "cm"),
    CHEST("Chest", "cm"),
    UPPER_ARM("Upper Arm", "cm"),
    THIGH("Thigh", "cm"),
}

object DateUtils {
    private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayIso(): String = isoFormat.format(Date())

    fun formatDurationSeconds(totalSeconds: Int): String {
        val clamped = totalSeconds.coerceAtLeast(0)
        val mins = clamped / 60
        val secs = clamped % 60
        return String.format(Locale.US, "%02d:%02d", mins, secs)
    }

    fun formatWeight(kg: Double): String {
        return if (kg % 1.0 == 0.0) {
            "${kg.toInt()} kg"
        } else {
            String.format(Locale.US, "%.1f kg", kg)
        }
    }

    fun formatDecimal(value: Double): String {
        return if (value % 1.0 == 0.0) {
            String.format(Locale.US, "%.1f", value)
        } else {
            String.format(Locale.US, "%.1f", value)
        }
    }
}
