package com.nandakishore.fitnessledger

import androidx.lifecycle.ViewModel
import com.nandakishore.fitnessledger.data.DailyEntry
import com.nandakishore.fitnessledger.data.LedgerRepository
import com.nandakishore.fitnessledger.data.WeekSummary
import com.nandakishore.fitnessledger.data.WeightEntry
import com.nandakishore.fitnessledger.domain.LedgerMath
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

data class TodayUiState(
    val date: String,
    val isToday: Boolean,
    val calories: String,
    val protein: String,
    val water: String,
    val weight: String,
    val saved: DailyEntry,
    val weightOnDate: WeightEntry?,
    val latestWeight: WeightEntry?,
    val previousWeight: WeightEntry?,
    val message: String,
)

data class HistoryUiState(
    val days: List<DailyEntry>,
    val summary: WeekSummary,
    val weights: List<WeightEntry>,
)

class LedgerViewModel(
    private val repository: LedgerRepository,
    private val clock: () -> LocalDate = { LocalDate.now() },
) : ViewModel() {

    private var selectedDate: String = clock().toString()
    private var draftCalories: String? = null
    private var draftProtein: String? = null
    private var draftWater: String? = null
    private var draftWeight: String? = null
    private var message: String = "Everything is stored on this device."

    private val _today = MutableStateFlow(snapshot())
    val today: StateFlow<TodayUiState> = _today.asStateFlow()

    private val _history = MutableStateFlow(historySnapshot())
    val history: StateFlow<HistoryUiState> = _history.asStateFlow()

    private fun snapshot(): TodayUiState {
        val saved = repository.day(selectedDate)
        val weights = repository.weights()
        val onDate = weights.firstOrNull { it.date == selectedDate }
        return TodayUiState(
            date = selectedDate,
            isToday = selectedDate == clock().toString(),
            calories = draftCalories ?: saved.calories.takeIf { it > 0 }?.toString().orEmpty(),
            protein = draftProtein ?: saved.protein.takeIf { it > 0 }?.toString().orEmpty(),
            water = draftWater ?: saved.waterMl.takeIf { it > 0 }?.toString().orEmpty(),
            weight = draftWeight ?: onDate?.kg?.let { formatKg(it) }.orEmpty(),
            saved = saved,
            weightOnDate = onDate,
            latestWeight = weights.firstOrNull(),
            previousWeight = weights.getOrNull(1),
            message = message,
        )
    }

    private fun historySnapshot(): HistoryUiState {
        val days = repository.daysEndingToday(clock(), 7)
        return HistoryUiState(
            days = days,
            summary = LedgerMath.summary(days, clock()),
            weights = repository.weights(),
        )
    }

    private fun refresh() {
        _today.value = snapshot()
        _history.value = historySnapshot()
    }

    private fun draft(field: String, value: String) {
        when (field) {
            "calories" -> draftCalories = value
            "protein" -> draftProtein = value
            "water" -> draftWater = value
            "weight" -> draftWeight = value
        }
        message = ""
        _today.value = snapshot()
    }

    fun setCalories(value: String) = draft("calories", value)
    fun setProtein(value: String) = draft("protein", value)
    fun setWater(value: String) = draft("water", value)
    fun setWeight(value: String) = draft("weight", value)

    fun addWater(ml: Int) {
        val current = _today.value.water.toIntOrNull() ?: 0
        draftWater = (current + ml).toString()
        _today.value = snapshot()
        saveIntake()
    }

    fun saveIntake() {
        val state = _today.value
        val calories = LedgerMath.wholeNumber(state.calories, 10_000)
        val protein = LedgerMath.wholeNumber(state.protein, 2_000)
        val water = LedgerMath.wholeNumber(state.water, 20_000)
        if (state.calories.isNotEmpty() && calories == null ||
            state.protein.isNotEmpty() && protein == null ||
            state.water.isNotEmpty() && water == null
        ) {
            message = "Check the numbers before saving."
            _today.value = snapshot()
            return
        }
        repository.save(
            state.saved.copy(
                calories = calories ?: 0,
                protein = protein ?: 0,
                waterMl = water ?: 0,
            )
        )
        draftCalories = null
        draftProtein = null
        draftWater = null
        message = "Saved for ${LedgerMath.formattedDate(selectedDate)}."
        refresh()
    }

    fun saveWeight() {
        val input = _today.value.weight
        val parsed = LedgerMath.weight(input)
        if (parsed == null) {
            message = "Enter a weight between 20 and 400 kg."
            _today.value = snapshot()
            return
        }
        repository.saveWeight(WeightEntry(selectedDate, parsed))
        draftWeight = null
        message = "Weight recorded for ${LedgerMath.formattedDate(selectedDate)}."
        refresh()
    }

    fun setSteps(steps: Long) {
        val state = _today.value
        repository.save(
            state.saved.copy(
                steps = steps,
                stepsSyncedAt = System.currentTimeMillis(),
            )
        )
        message = "Steps imported at ${LedgerMath.stepsTime(System.currentTimeMillis())}."
        refresh()
    }

    fun setMessage(value: String) {
        message = value
        _today.value = snapshot()
    }

    fun clearDay() {
        repository.clear(selectedDate)
        draftCalories = null
        draftProtein = null
        draftWater = null
        draftWeight = null
        message = "Cleared ${LedgerMath.formattedDate(selectedDate)}."
        refresh()
    }

    fun selectDate(date: String) {
        selectedDate = date
        draftCalories = null
        draftProtein = null
        draftWater = null
        draftWeight = null
        message = ""
        refresh()
    }

    fun goToToday() = selectDate(clock().toString())

    private fun formatKg(kg: Float): String =
        if (kg % 1f == 0f) kg.toInt().toString() else kg.toString()
}
