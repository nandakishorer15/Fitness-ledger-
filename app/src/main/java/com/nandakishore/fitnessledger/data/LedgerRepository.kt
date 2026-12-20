package com.nandakishore.fitnessledger.data

import java.time.LocalDate

private const val DAY_INDEX = "day-index"
private const val WEIGHT_INDEX = "weight-index"

private fun dayKey(date: String, field: String) = "day.$date.$field"

/** Entries are keyed by ISO date, so a saved day can be revisited and edited. */
class LedgerRepository(private val storage: LedgerStorage) {

    fun day(date: String): DailyEntry {
        if (date !in storage.stringSet(DAY_INDEX)) return DailyEntry(date)
        return DailyEntry(
            date = date,
            calories = storage.int(dayKey(date, "calories")),
            protein = storage.int(dayKey(date, "protein")),
            waterMl = storage.int(dayKey(date, "water")),
            steps = storage.long(dayKey(date, "steps"), -1L).takeIf { it >= 0 },
            stepsSyncedAt = storage.long(dayKey(date, "steps-at"), -1L).takeIf { it >= 0 },
        )
    }

    fun save(entry: DailyEntry) {
        storage.write {
            putStringSet(DAY_INDEX, storage.stringSet(DAY_INDEX) + entry.date)
            putInt(dayKey(entry.date, "calories"), entry.calories)
            putInt(dayKey(entry.date, "protein"), entry.protein)
            putInt(dayKey(entry.date, "water"), entry.waterMl)
            putLong(dayKey(entry.date, "steps"), entry.steps ?: -1L)
            putLong(dayKey(entry.date, "steps-at"), entry.stepsSyncedAt ?: -1L)
        }
    }

    fun clear(date: String) {
        storage.write {
            putStringSet(DAY_INDEX, storage.stringSet(DAY_INDEX) - date)
            listOf("calories", "protein", "water", "steps", "steps-at").forEach {
                remove(dayKey(date, it))
            }
        }
    }

    fun days(): List<DailyEntry> =
        storage.stringSet(DAY_INDEX).sortedDescending().map(::day)

    fun saveWeight(entry: WeightEntry) {
        storage.write {
            putStringSet(WEIGHT_INDEX, storage.stringSet(WEIGHT_INDEX) + entry.date)
            putString("weight.${entry.date}", entry.kg.toString())
        }
    }

    fun weights(): List<WeightEntry> =
        storage.stringSet(WEIGHT_INDEX).sortedDescending().mapNotNull { date ->
            storage.string("weight.$date")?.toFloatOrNull()?.let { WeightEntry(date, it) }
        }

    fun latestWeight(): WeightEntry? = weights().firstOrNull()

    fun daysEndingToday(today: LocalDate, count: Int): List<DailyEntry> {
        val byDate = days().associateBy { it.date }
        return (0 until count).map { offset ->
            val date = today.minusDays(offset.toLong()).toString()
            byDate[date] ?: DailyEntry(date)
        }
    }
}
