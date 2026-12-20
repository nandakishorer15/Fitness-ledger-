package com.nandakishore.fitnessledger.data

data class DailyEntry(
    val date: String,
    val calories: Int = 0,
    val protein: Int = 0,
    val waterMl: Int = 0,
    val steps: Long? = null,
    val stepsSyncedAt: Long? = null,
) {
    val isEmpty: Boolean
        get() = calories == 0 && protein == 0 && waterMl == 0 && steps == null
}

data class WeightEntry(
    val date: String,
    val kg: Float,
)

data class WeekSummary(
    val daysLogged: Int,
    val totalCalories: Int,
    val averageCalories: Int,
    val totalWaterMl: Int,
    val totalProteinG: Int,
    val streak: Int,
)
