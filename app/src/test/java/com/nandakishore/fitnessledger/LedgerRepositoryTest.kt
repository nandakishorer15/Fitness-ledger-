package com.nandakishore.fitnessledger

import com.nandakishore.fitnessledger.data.DailyEntry
import com.nandakishore.fitnessledger.data.LedgerRepository
import com.nandakishore.fitnessledger.data.WeightEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LedgerRepositoryTest {

    private val storage = InMemoryLedgerStorage()
    private val repository = LedgerRepository(storage)

    @Test
    fun savedDayRoundTripsIncludingSteps() {
        val entry = DailyEntry(
            date = "2026-12-20",
            calories = 2100,
            protein = 140,
            waterMl = 2500,
            steps = 8432,
            stepsSyncedAt = 1_765_000_000_000L,
        )
        repository.save(entry)
        assertEquals(entry, repository.day("2026-12-20"))
    }

    @Test
    fun missingDayIsEmpty() {
        assertTrue(repository.day("2026-12-01").isEmpty)
        assertNull(repository.day("2026-12-01").steps)
    }

    @Test
    fun clearRemovesDayFromIndexes() {
        repository.save(DailyEntry("2026-12-20", calories = 1900))
        repository.clear("2026-12-20")
        assertTrue(repository.days().isEmpty())
        assertTrue(repository.day("2026-12-20").isEmpty)
    }

    @Test
    fun daysAreSortedNewestFirst() {
        repository.save(DailyEntry("2026-12-18", calories = 1))
        repository.save(DailyEntry("2026-12-20", calories = 3))
        repository.save(DailyEntry("2026-12-19", calories = 2))
        assertEquals(listOf("2026-12-20", "2026-12-19", "2026-12-18"), repository.days().map { it.date })
    }

    @Test
    fun daysEndingTodayFillsMissingDates() {
        repository.save(DailyEntry("2026-12-19", calories = 1500))
        val days = repository.daysEndingToday(LocalDate.of(2026, 12, 20), 3)
        assertEquals(listOf("2026-12-20", "2026-12-19", "2026-12-18"), days.map { it.date })
        assertEquals(1500, days[1].calories)
        assertTrue(days[0].isEmpty)
    }

    @Test
    fun weightsKeepLatestFirst() {
        repository.saveWeight(WeightEntry("2026-12-10", 75.4f))
        repository.saveWeight(WeightEntry("2026-12-20", 74.8f))
        assertEquals(WeightEntry("2026-12-20", 74.8f), repository.latestWeight())
        assertEquals(WeightEntry("2026-12-10", 75.4f), repository.weights()[1])
    }
}
