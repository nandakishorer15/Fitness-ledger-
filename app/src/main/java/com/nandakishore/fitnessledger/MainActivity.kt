package com.nandakishore.fitnessledger

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FitnessLedgerTheme { FitnessLedgerApp() } }
    }
}

private val LedgerColors = darkColorScheme(
    primary = Color(0xFFB6F36B),
    secondary = Color(0xFF83D8C8),
    background = Color(0xFF101511),
    surface = Color(0xFF1B241E),
    onPrimary = Color(0xFF15200F),
    onBackground = Color(0xFFF0F4EE),
    onSurface = Color(0xFFF0F4EE)
)

@Composable
private fun FitnessLedgerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LedgerColors, content = content)
}

@Composable
private fun FitnessLedgerApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("fitness-ledger", Context.MODE_PRIVATE) }
    val today = LocalDate.now().toString()
    var calories by remember { mutableStateOf(prefs.getInt("calories-$today", 0).toString()) }
    var protein by remember { mutableStateOf(prefs.getInt("protein-$today", 0).toString()) }
    var water by remember { mutableStateOf(prefs.getInt("water-$today", 0).toString()) }
    var weight by remember { mutableStateOf(prefs.getString("weight", "") ?: "") }
    var steps by remember { mutableStateOf("—") }
    var status by remember { mutableStateOf("Connect Health Connect to import today's steps.") }
    val scope = rememberCoroutineScope()
    val permissions = remember { setOf(HealthPermission.getReadPermission(StepsRecord::class)) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (granted.containsAll(permissions)) {
            scope.launch {
                try {
                    steps = readTodaySteps(context).toString()
                    status = "Steps synced from Health Connect."
                } catch (error: Exception) {
                    status = "Could not read steps. Open Health Connect and check permission."
                }
            }
        } else {
            status = "Step access was not granted. Manual logging remains available."
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("FITNESS LEDGER", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text("Your day, measured.", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("A private, offline-first log for food, hydration, weight and movement.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f))

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("TODAY'S SNAPSHOT", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Metric("Calories", calories.toIntOrNull()?.toString() ?: "0", "kcal")
                        Metric("Protein", protein.toIntOrNull()?.toString() ?: "0", "g")
                        Metric("Water", water.toIntOrNull()?.toString() ?: "0", "ml")
                    }
                    Text("Steps: $steps", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(onClick = {
                        val sdk = HealthConnectClient.getSdkStatus(context)
                        if (sdk == HealthConnectClient.SDK_AVAILABLE) permissionLauncher.launch(permissions)
                        else status = "Health Connect is unavailable. Install or update it, then retry."
                    }) { Text("Connect / refresh steps") }
                    Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("DAILY INTAKE", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    NumberField("Calories (kcal)", calories, { calories = it })
                    NumberField("Protein (g)", protein, { protein = it })
                    NumberField("Water (ml)", water, { water = it })
                    Button(
                        onClick = {
                            prefs.edit()
                                .putInt("calories-$today", calories.toIntOrNull()?.coerceAtLeast(0) ?: 0)
                                .putInt("protein-$today", protein.toIntOrNull()?.coerceAtLeast(0) ?: 0)
                                .putInt("water-$today", water.toIntOrNull()?.coerceAtLeast(0) ?: 0)
                                .apply()
                            status = "Today's intake saved on this device."
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save today's intake") }
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("WEIGHT CHECK-IN", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    NumberField("Weight (kg)", weight, { weight = it }, decimal = true)
                    Button(
                        onClick = {
                            val parsed = weight.toFloatOrNull()
                            if (parsed != null && parsed in 20f..400f) {
                                prefs.edit().putString("weight", parsed.toString()).apply()
                                status = "Latest weight saved on this device."
                            } else status = "Enter a valid weight between 20 and 400 kg."
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save weight") }
                }
            }

            Text("Data stays on this device. Health Connect access is optional and read-only.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f))
            Text("FITNESS LEDGER • MVP 1.1.0", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun Metric(label: String, value: String, unit: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(unit, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
    }
}

@Composable
private fun NumberField(label: String, value: String, onValueChange: (String) -> Unit, decimal: Boolean = false) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            val valid = if (decimal) input.matches(Regex("^\\d*(\\.\\d*)?$")) else input.all(Char::isDigit)
            if (input.length <= 8 && valid) onValueChange(input)
        },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

private suspend fun readTodaySteps(context: Context): Long {
    val client = HealthConnectClient.getOrCreate(context)
    val zone = ZoneId.systemDefault()
    val start = LocalDate.now(zone).atStartOfDay(zone).toInstant()
    val result = client.aggregate(
        AggregateRequest(
            metrics = setOf(StepsRecord.COUNT_TOTAL),
            timeRangeFilter = TimeRangeFilter.between(start, Instant.now())
        )
    )
    return result[StepsRecord.COUNT_TOTAL] ?: 0L
}
