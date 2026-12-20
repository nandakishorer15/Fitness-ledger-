package com.nandakishore.fitnessledger.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nandakishore.fitnessledger.TodayUiState
import com.nandakishore.fitnessledger.domain.LedgerMath

@Composable
fun TodayScreen(
    state: TodayUiState,
    stepsStatus: String,
    onConnectSteps: () -> Unit,
    onCalories: (String) -> Unit,
    onProtein: (String) -> Unit,
    onWater: (String) -> Unit,
    onWeight: (String) -> Unit,
    onSaveIntake: () -> Unit,
    onAddWater: (Int) -> Unit,
    onSaveWeight: () -> Unit,
    onClearDay: () -> Unit,
    onGoToday: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = LedgerMath.formattedDate(state.date, "EEEE, d MMMM"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Text(text = "Fitness Ledger", style = MaterialTheme.typography.headlineLarge)
            }
            if (!state.isToday) {
                TextButton(onClick = onGoToday) { Text("Today") }
            }
        }

        SectionCard("Today's snapshot") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MetricTile("Calories", state.saved.calories.toString(), "kcal")
                MetricTile("Protein", state.saved.protein.toString(), "g")
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MetricTile("Water", state.saved.waterMl.toString(), "ml")
                MetricTile("Steps", state.saved.steps?.toString() ?: "—", "count")
            }
            Spacer(Modifier.height(2.dp))
            OutlinedButton(onClick = onConnectSteps, modifier = Modifier.fillMaxWidth()) {
                Text(if (state.saved.steps == null) "Import steps" else "Refresh steps")
            }
            StatusText(stepsStatus)
        }

        SectionCard("Daily intake") {
            NumberField("Calories (kcal)", state.calories, onCalories)
            NumberField("Protein (g)", state.protein, onProtein)
            NumberField("Water (ml)", state.water, onWater)
            Button(onClick = { onAddWater(250) }, modifier = Modifier.fillMaxWidth()) {
                Text("+ 250 ml water")
            }
            Button(onClick = onSaveIntake, modifier = Modifier.fillMaxWidth()) {
                Text("Save intake")
            }
            TextButton(onClick = onClearDay) { Text("Clear this day") }
        }

        SectionCard("Weight check-in") {
            NumberField("Weight (kg)", state.weight, onWeight, decimal = true)
            Button(onClick = onSaveWeight, modifier = Modifier.fillMaxWidth()) {
                Text("Save weight")
            }
            val latest = state.latestWeight
            val previous = state.previousWeight
            when {
                latest == null -> StatusText("No weight recorded yet.")
                previous == null -> StatusText("Latest: ${formatKg(latest.kg)} kg on ${LedgerMath.formattedDate(latest.date)}.")
                else -> {
                    val change = latest.kg - previous.kg
                    val direction = if (change < 0) "down" else if (change > 0) "up" else "flat"
                    StatusText(
                        "Latest: ${formatKg(latest.kg)} kg — $direction ${Math.abs(change)} kg since ${LedgerMath.formattedDate(previous.date)}."
                    )
                }
            }
        }

        StatusText(state.message)
        Text(
            text = "Private by design. No account, no sync, no ads.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.height(8.dp))
    }
}

private fun formatKg(kg: Float): String =
    if (kg % 1f == 0f) kg.toInt().toString() else kg.toString()
