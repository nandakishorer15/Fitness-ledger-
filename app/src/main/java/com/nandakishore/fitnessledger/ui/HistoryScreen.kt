package com.nandakishore.fitnessledger.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nandakishore.fitnessledger.HistoryUiState
import com.nandakishore.fitnessledger.domain.LedgerMath

@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onOpenDay: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = "History", style = MaterialTheme.typography.headlineLarge)

        SectionCard("Last 7 days") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MetricTile("Days logged", state.summary.daysLogged.toString(), "of 7")
                MetricTile("Streak", state.summary.streak.toString(), "days")
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MetricTile("Avg kcal", state.summary.averageCalories.toString(), "per day")
                MetricTile("Water", (state.summary.totalWaterMl / 1000).toString(), "litres")
            }
            WeeklyBars(state.days)
        }

        SectionCard("Daily entries") {
            if (state.days.none(LedgerMath::isLogged)) {
                StatusText("Nothing logged yet. Your entries will appear here.")
            } else {
                state.days.filter(LedgerMath::isLogged).forEach { day ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(LedgerMath.formattedDate(day.date), style = MaterialTheme.typography.titleMedium)
                            StatusText("${day.calories} kcal · ${day.protein} g protein · ${day.waterMl} ml water")
                        }
                        TextButton(onClick = { onOpenDay(day.date) }) { Text("Open") }
                    }
                    HorizontalDivider()
                }
            }
        }

        SectionCard("Weight log") {
            if (state.weights.isEmpty()) {
                StatusText("No weight check-ins yet.")
            } else {
                state.weights.forEachIndexed { index, entry ->
                    val previous = state.weights.getOrNull(index + 1)
                    val note = if (previous == null) {
                        "First check-in"
                    } else {
                        val diff = entry.kg - previous.kg
                        when {
                            diff < 0 -> "${Math.abs(diff)} kg less"
                            diff > 0 -> "${diff} kg more"
                            else -> "No change"
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(LedgerMath.formattedDate(entry.date), style = MaterialTheme.typography.titleMedium)
                        StatusText("${entry.kg} kg · $note")
                    }
                    HorizontalDivider()
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun WeeklyBars(days: List<com.nandakishore.fitnessledger.data.DailyEntry>) {
    val max = days.maxOfOrNull { it.calories }?.coerceAtLeast(1) ?: 1
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        days.forEach { day ->
            val height = (day.calories.toFloat() / max * 92f).coerceAtLeast(3f).dp
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height(height)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        .background(MaterialTheme.colorScheme.primary),
                )
                Text(
                    text = LedgerMath.formattedDate(day.date, "EEE").take(3),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
