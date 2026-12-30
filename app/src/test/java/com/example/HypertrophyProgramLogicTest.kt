package com.example

import com.example.data.seed.SeedData
import com.example.domain.model.NutritionTargets
import com.example.domain.model.ProgramPeriodization
import com.example.domain.model.ProgressionStatus
import com.example.domain.model.SessionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HypertrophyProgramLogicTest {

    @Test
    fun `seed data matches exact historical totals and adherence`() {
        val weeks = SeedData.initialWeeklyAdherence
        assertEquals(12, weeks.size)
        val completedSessions = weeks.sumOf { it.completedCount }
        assertEquals(11, completedSessions)
        assertEquals(2, weeks.count { it.completedCount == 4 })
        assertEquals(37, 48 - completedSessions)

        val logs = SeedData.buildAllExerciseLogs()
        val upperATotal = logs.filter { it.sessionType == SessionType.UPPER_A.code }.sumOf { it.totalVolume }
        val lowerATotal = logs.filter { it.sessionType == SessionType.LOWER_A.code }.sumOf { it.totalVolume }
        val upperBTotal = logs.filter { it.sessionType == SessionType.UPPER_B.code }.sumOf { it.totalVolume }
        val lowerBTotal = logs.filter { it.sessionType == SessionType.LOWER_B.code }.sumOf { it.totalVolume }

        assertEquals(590, upperATotal)
        assertEquals(825, lowerATotal)
        assertEquals(693, upperBTotal)
        assertEquals(786, lowerBTotal)

        // Week 3 Lower B should be pending with preloaded cues & carried loads
        val w3LowerB = logs.filter { it.weekNumber == 3 && it.sessionType == SessionType.LOWER_B.code }
        assertEquals(6, w3LowerB.size)
        assertTrue(w3LowerB.all { !it.isCompleted })
        val rdlW3 = w3LowerB.first { it.exerciseName == "Backpack Romanian deadlifts" }
        assertEquals(53.0, rdlW3.loadKg, 0.01)
        assertEquals("Approach 15-rep ceiling with impeccable form", rdlW3.notes)

        // Deload weeks 4 and 8 must default to 0.0 kg and reduced sets
        val w4Logs = logs.filter { it.weekNumber == 4 }
        assertTrue(w4Logs.all { it.loadKg == 0.0 })
        val w4Pushups = w4Logs.first { it.exerciseName == "Weighted or decline push-ups" }
        assertEquals(2, w4Pushups.prescribedSets)
        assertEquals(12, w4Pushups.maxReps)
    }

    @Test
    fun `double progression rules match exact spreadsheet formula`() {
        assertEquals(
            ProgressionStatus.PENDING,
            ProgramPeriodization.computeProgressionStatus(3, 4, 15, listOf(null, null, null, null))
        )
        assertEquals(
            ProgressionStatus.ACTIVE_DELOAD,
            ProgramPeriodization.computeProgressionStatus(4, 2, 12, listOf(12, 12, null, null))
        )
        assertEquals(
            ProgressionStatus.INCREASE_LOAD,
            ProgramPeriodization.computeProgressionStatus(3, 3, 12, listOf(12, 12, 12, null))
        )
        assertEquals(
            ProgressionStatus.PROGRESS_REPS,
            ProgramPeriodization.computeProgressionStatus(3, 4, 15, listOf(15, 12, 9, 8))
        )
    }

    @Test
    fun `nutrition calculator matches 62kg baseline targets`() {
        val targets = NutritionTargets.calculate(62.0)
        assertEquals(99.2, targets.minProteinGrams, 0.01)
        assertEquals(111.6, targets.optimalProteinGrams, 0.01)
        assertEquals(136.4, targets.maxProteinGrams, 0.01)
        assertEquals(2.4, targets.hydrationLiters, 0.01)
    }

    @Test
    fun `equipment checklist starts with all 6 essentials checked`() {
        assertEquals(6, SeedData.initialEquipment.size)
        assertTrue(SeedData.initialEquipment.all { it.isChecked })
        assertFalse(SeedData.initialProfile.dynamicColorEnabled)
        assertTrue(SeedData.initialProfile.darkThemeEnabled)
    }
}
