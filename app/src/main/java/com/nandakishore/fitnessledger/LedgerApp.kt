package com.nandakishore.fitnessledger

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.PermissionController
import com.nandakishore.fitnessledger.health.StepsSource
import com.nandakishore.fitnessledger.ui.HistoryScreen
import com.nandakishore.fitnessledger.ui.TodayScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedgerApp(viewModel: LedgerViewModel, stepsSource: StepsSource) {
    var selectedTab by remember { mutableStateOf(0) }
    val todayState by viewModel.today.collectAsState()
    val historyState by viewModel.history.collectAsState()
    val scope = rememberCoroutineScope()
    var stepsStatus by remember {
        mutableStateOf("Steps are optional. Nothing is uploaded.")
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract(),
    ) { granted ->
        if (granted.containsAll(stepsSource.permissions)) {
            scope.launch {
                stepsStatus = try {
                    val steps = stepsSource.readTodaySteps()
                    viewModel.setSteps(steps)
                    "Steps refreshed from Health Connect."
                } catch (error: Exception) {
                    "Could not read steps. Check Health Connect access and try again."
                }
            }
        } else {
            stepsStatus = "Step access declined. Manual logging still works."
        }
    }

    fun connectSteps() {
        if (!stepsSource.isAvailable()) {
            stepsStatus = "Health Connect is unavailable. Install or update it, then retry."
            return
        }
        permissionLauncher.launch(stepsSource.permissions)
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("Today") },
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("History") },
                )
            }

            if (selectedTab == 0) {
                TodayScreen(
                    state = todayState,
                    stepsStatus = stepsStatus,
                    onConnectSteps = ::connectSteps,
                    onCalories = viewModel::setCalories,
                    onProtein = viewModel::setProtein,
                    onWater = viewModel::setWater,
                    onWeight = viewModel::setWeight,
                    onSaveIntake = viewModel::saveIntake,
                    onAddWater = viewModel::addWater,
                    onSaveWeight = viewModel::saveWeight,
                    onClearDay = viewModel::clearDay,
                    onGoToday = viewModel::goToToday,
                )
            } else {
                HistoryScreen(
                    state = historyState,
                    onOpenDay = { date ->
                        viewModel.selectDate(date)
                        selectedTab = 0
                    },
                )
            }
        }
    }
}
