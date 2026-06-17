package com.cadence.app.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onLogToday: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cadence") },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            when (val s = state) {
                is HomeUiState.ColdStart -> ColdStartContent(onLogToday)
                is HomeUiState.Loaded -> LoadedContent(s, onLogToday)
            }

            Spacer(Modifier.height(80.dp)) // FAB clearance
        }
    }
}

@Composable
private fun ColdStartContent(onLogToday: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Still learning your cycle",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                "Log a few cycles and Cadence will show predictions, your fertile window, and cycle insights.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.height(4.dp))
            Button(onClick = onLogToday) { Text("Log today") }
        }
    }
}

@Composable
private fun LoadedContent(state: HomeUiState.Loaded, onLogToday: () -> Unit) {
    // Hero card: next period prediction (UX review: prediction is the visual hero)
    state.nextPeriodPrediction?.let { pred ->
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (state.isPeriodSoonOrDue)
                    MaterialTheme.colorScheme.errorContainer
                else MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (state.isPeriodSoonOrDue) "Period due" else "Next period",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = pred.centerDate.format(dateFormatter),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "${pred.earliestDate.format(dateFormatter)} – ${pred.latestDate.format(dateFormatter)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
                Spacer(Modifier.height(4.dp))
                val pct = (pred.confidence * 100).toInt()
                Text(
                    text = "~$pct% confidence",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
        }
    }

    // Secondary: where you are in the cycle
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Day ${state.currentCycleDay}", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "of ~${state.estimatedCycleLength}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // Inline log button (UX review: reduce taps for primary action)
            if (state.isPeriodSoonOrDue) {
                FilledTonalButton(onClick = onLogToday) {
                    Text("Period started")
                }
            } else {
                OutlinedButton(onClick = onLogToday) {
                    Text("Log today")
                }
            }
        }
    }

    // Fertile window (shown only when confidence is good enough)
    state.fertileWindow?.let { fw ->
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Fertile window", style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.tertiary)
                Text(
                    "${fw.fertileWindowStart.format(dateFormatter)} – ${fw.fertileWindowEnd.format(dateFormatter)}",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    "Estimated ovulation: ${fw.estimatedOvulationDate.format(dateFormatter)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Informational estimate only.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
