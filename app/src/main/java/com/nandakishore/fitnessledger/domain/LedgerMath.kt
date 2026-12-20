package com.nandakishore.fitnessledger.domain

import com.nandakishore.fitnessledger.data.DailyEntry
import com.nandakishore.fitnessledger.data.WeekSummary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object LedgerMath {

    fun wholeNumber(input: String, max: Int): Int? {
        if (input.isEmpty()) return null
        val value = input.toIntOrNull() ?: return null
        return value.takeIf { it in 0..max }
    }

    fun weight(input: String): Float? {
        val value = input.toFloatOrNull() ?: return null
        return value.takeIf { it in 20f..400f }
    }

    fun isAllowedInput(input: String, decimal: Boolean): Boolean {
        if (input.length > 8 || input.isEmpty()) return input.isEmpty()
        return if (decimal) {
            input.matches(Regex("^\\d+(\\.\\d*)?$")) || input.matches(Regex("^\\.\\d+$"))
        } else {
            input.all(Char::isDigit)
        }
    }

    fun isLogged(entry: DailyEntry): Boolean =
        entry.calories > 0 || entry.protein > 0 || entry.waterMl > 0 || entry.steps != null

    fun summary(days: List<DailyEntry>, today: LocalDate): WeekSummary {
        val logged = days.filter(::isLogged)
        val totalCalories = logged.sumOf { it.calories }
        return WeekSummary(
            daysLogged = logged.size,
            totalCalories = totalCalories,
            averageCalories = if (logged.isEmpty()) 0 else totalCalories / logged.size,
            totalWaterMl = logged.sumOf { it.waterMl },
            totalProteinG = logged.sumOf { it.protein },
            streak = streak(days, today),
        )
    }

    fun streak(days: List<DailyEntry>, today: LocalDate): Int {
        val loggedDates = days.filter(::isLogged).map { it.date }.toSet()
        var count = 0
        var cursor = today
        while (cursor.toString() in loggedDates) {
            count++
            cursor = cursor.minusDays(1)
        }
        return count
    }

    fun formattedDate(isoDate: String, pattern: String = "EEE, d MMM"): String =
        runCatching {
            LocalDate.parse(isoDate).format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
        }.getOrDefault(isoDate)

    fun stepsTime(epochMillis: Long): String =
        runCatching {
            java.time.Instant.ofEpochMilli(epochMillis)
                .atZone(java.time.ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))
        }.getOrDefault("")
}
