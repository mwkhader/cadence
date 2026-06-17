package com.cadence.app.ui.insights

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.cadence.core.model.RegularityLevel
import com.cadence.core.model.SignalStrength
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val dateFmt = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    onOpenSettings: () -> Unit,
    viewModel: InsightsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Insights") },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, "Settings")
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
            Spacer(Modifier.height(4.dp))

            when (val s = state) {
                is InsightsUiState.ColdStart -> {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Still learning", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Log ${maxOf(0, 2 - s.cyclesLogged)} more cycle${if (s.cyclesLogged != 1) "s" else ""} to unlock predictions. More cycles = better accuracy.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                is InsightsUiState.Loaded -> LoadedInsights(s)
            }

            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun LoadedInsights(state: InsightsUiState.Loaded) {

    // 1. Regularity
    state.regularityResult?.let { reg ->
        InsightCard(title = "Cycle regularity") {
            val label = when (reg.level) {
                RegularityLevel.REGULAR -> "Regular"
                RegularityLevel.SOMEWHAT_IRREGULAR -> "Somewhat irregular"
                RegularityLevel.IRREGULAR -> "Irregular"
            }
            Text(label, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                "Average: ${reg.meanCycleDays.toInt()} days  •  Range: ${reg.minCycleDays}–${reg.maxCycleDays}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LinearProgressIndicator(
                progress = { reg.confidence.toFloat() },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
            Text(
                "${(reg.confidence * 100).toInt()}% confidence · based on ${state.cyclesLogged} cycles",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    // 2. Next period prediction
    state.nextPeriodPrediction?.let { pred ->
        InsightCard(title = "Next period") {
            Text(pred.centerDate.format(dateFmt), style = MaterialTheme.typography.headlineSmall)
            Text(
                "Range: ${pred.earliestDate.format(dateFmt)} – ${pred.latestDate.format(dateFmt)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "Pregnancy test most accurate from: ${pred.pregnancyTestDate.format(dateFmt)}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }

    // 3. Fertile window
    state.fertileWindow?.let { fw ->
        InsightCard(title = "Fertile window estimate") {
            Text(
                "${fw.fertileWindowStart.format(dateFmt)} – ${fw.fertileWindowEnd.format(dateFmt)}",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                "Ovulation estimate: ${fw.estimatedOvulationDate.format(dateFmt)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "This is an estimate based on the calendar method. " +
                        "Actual ovulation can vary. Not a contraceptive tool.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    // 4. Stress / disruption signal
    state.stressSignal?.let { sig ->
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Cycle disruption noticed", style = MaterialTheme.typography.titleMedium)
                Text(
                    "A recent cycle was about ${sig.deviationDays} days ${if (sig.deviationDays > 0) "longer" else "shorter"} than your usual pattern. " +
                            "Stress, illness, travel, or other factors can shift cycles.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Informational — not a medical finding.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    // 5. PCOS signal (only shown after 6 cycles with a real signal)
    state.pcosSignal?.let { sig ->
        if (sig.strength != SignalStrength.NONE) {
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Irregular cycle pattern", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Your cycles show a pattern sometimes associated with hormonal irregularities. " +
                                "This is informational, not a diagnosis.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "Consider discussing this with a clinician if you have concerns.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun InsightCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(4.dp))
            content()
        }
    }
}
