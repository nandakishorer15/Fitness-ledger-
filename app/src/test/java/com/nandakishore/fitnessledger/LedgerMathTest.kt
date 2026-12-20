package com.nandakishore.fitnessledger

import com.nandakishore.fitnessledger.data.DailyEntry
import com.nandakishore.fitnessledger.domain.LedgerMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LedgerMathTest {

    private val today = LocalDate.of(2026, 12, 20)

    @Test
    fun wholeNumberAcceptsZeroAndRejectsOverflow() {
        assertEquals(0, LedgerMath.wholeNumber("0", 100))
        assertEquals(100, LedgerMath.wholeNumber("100", 100))
        assertNull(LedgerMath.wholeNumber("101", 100))
        assertNull(LedgerMath.wholeNumber("-1", 100))
        assertNull(LedgerMath.wholeNumber("abc", 100))
        assertNull(LedgerMath.wholeNumber("", 100))
    }

    @Test
    fun weightIsBounded() {
        assertEquals(72.5f, LedgerMath.weight("72.5")!!)
        assertNull(LedgerMath.weight("19.9"))
        assertNull(LedgerMath.weight("401"))
        assertNull(LedgerMath.weight("not a number"))
    }

    @Test
    fun inputFilterAllowsPartialDecimal() {
        assertTrue(LedgerMath.isAllowedInput("72.", decimal = true))
        assertTrue(LedgerMath.isAllowedInput(".5", decimal = true))
        assertFalse(LedgerMath.isAllowedInput("12.3.4", decimal = true))
        assertFalse(LedgerMath.isAllowedInput("12a", decimal = false))
        assertFalse(LedgerMath.isAllowedInput("123456789", decimal = false))
    }

    @Test
    fun streakCountsOnlyConsecutiveLoggedDays() {
        val days = listOf(
            DailyEntry("2026-12-20", calories = 1800),
            DailyEntry("2026-12-19", waterMl = 1500),
            DailyEntry("2026-12-18", steps = 6000),
            DailyEntry("2026-12-16", calories = 2000),
        )
        assertEquals(3, LedgerMath.streak(days, today))
    }

    @Test
    fun streakIsZeroWhenTodayIsEmpty() {
        val days = listOf(DailyEntry("2026-12-19", calories = 1800))
        assertEquals(0, LedgerMath.streak(days, today))
    }

    @Test
    fun summaryIgnoresEmptyDays() {
        val days = listOf(
            DailyEntry("2026-12-20", calories = 2000, protein = 120, waterMl = 2000),
            DailyEntry("2026-12-19", calories = 1000, protein = 80, waterMl = 1000),
            DailyEntry("2026-12-18"),
        )
        val summary = LedgerMath.summary(days, today)
        assertEquals(2, summary.daysLogged)
        assertEquals(3000, summary.totalCalories)
        assertEquals(1500, summary.averageCalories)
        assertEquals(3000, summary.totalWaterMl)
        assertEquals(200, summary.totalProteinG)
        assertEquals(2, summary.streak)
    }

    @Test
    fun formattedDateFallsBackToInput() {
        assertEquals("2026-12-20", LedgerMath.formattedDate("2026-12-20", "not a pattern ["))
    }
}
