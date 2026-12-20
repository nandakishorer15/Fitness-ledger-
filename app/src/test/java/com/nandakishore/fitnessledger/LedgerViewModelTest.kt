package com.nandakishore.fitnessledger

import com.nandakishore.fitnessledger.data.LedgerRepository
import com.nandakishore.fitnessledger.data.WeightEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LedgerViewModelTest {

    private val today = LocalDate.of(2026, 12, 20)
    private val repository = LedgerRepository(InMemoryLedgerStorage())
    private val viewModel = LedgerViewModel(repository) { today }

    @Test
    fun intakeIsSavedAndAppearsInHistory() {
        viewModel.setCalories("2100")
        viewModel.setProtein("140")
        viewModel.setWater("2500")
        viewModel.saveIntake()

        val state = viewModel.today.value
        assertEquals(2100, state.saved.calories)
        assertEquals(140, state.saved.protein)
        assertEquals(2500, state.saved.waterMl)
        assertEquals(2100, viewModel.history.value.days.first().calories)
        assertEquals(1, viewModel.history.value.summary.daysLogged)
    }

    @Test
    fun invalidIntakeIsRejectedWithoutSaving() {
        viewModel.setCalories("abc")
        viewModel.saveIntake()

        assertEquals(0, viewModel.today.value.saved.calories)
        assertTrue(viewModel.today.value.message.contains("Check"))
    }

    @Test
    fun quickWaterAddsToSavedTotal() {
        viewModel.setWater("1000")
        viewModel.saveIntake()
        viewModel.addWater(250)

        assertEquals(1250, viewModel.today.value.saved.waterMl)
    }

    @Test
    fun weightOutsideRangeShowsError() {
        viewModel.setWeight("15")
        viewModel.saveWeight()
        assertTrue(viewModel.today.value.message.contains("20 and 400"))

        viewModel.setWeight("74.5")
        viewModel.saveWeight()
        assertEquals(WeightEntry("2026-12-20", 74.5f), repository.latestWeight())
    }

    @Test
    fun stepsAreStoredWithTimestamp() {
        viewModel.setSteps(9240)
        val saved = repository.day("2026-12-20")
        assertEquals(9240L, saved.steps)
        assertNotNull(saved.stepsSyncedAt)
    }

    @Test
    fun selectingAnotherDayLoadsItsEntryAndCanClearIt() {
        repository.save(
            com.nandakishore.fitnessledger.data.DailyEntry(
                date = "2026-12-19",
                calories = 1700,
                waterMl = 1800,
            )
        )
        viewModel.selectDate("2026-12-19")
        assertEquals(1700, viewModel.today.value.saved.calories)
        assertEquals("1800", viewModel.today.value.water)

        viewModel.clearDay()
        assertNull(viewModel.today.value.saved.steps)
        assertEquals(0, viewModel.today.value.saved.calories)
    }

    @Test
    fun goToTodayRestoresCurrentDate() {
        viewModel.selectDate("2026-12-01")
        assertEquals("2026-12-01", viewModel.today.value.date)
        viewModel.goToToday()
        assertEquals("2026-12-20", viewModel.today.value.date)
        assertTrue(viewModel.today.value.isToday)
    }
}
