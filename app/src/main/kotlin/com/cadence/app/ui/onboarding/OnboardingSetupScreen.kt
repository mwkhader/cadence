package com.cadence.app.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun OnboardingSetupScreen(
    onComplete: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.formState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically)
    ) {
        Text("Quick setup", style = MaterialTheme.typography.headlineMedium)
        Text(
            "This helps Cadence make useful predictions right away.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Last period start
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("When did your last period start?", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = state.lastPeriodStart?.toString() ?: "Tap to select",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (state.lastPeriodStart == null)
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface
                )
                // Inline date controls — simple increment/decrement to avoid needing a dialog
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { viewModel.decrementLastPeriodDay() }) { Text("−") }
                    OutlinedButton(onClick = { viewModel.incrementLastPeriodDay() }) { Text("+") }
                    TextButton(onClick = { viewModel.setLastPeriodToToday() }) { Text("Today") }
                }
            }
        }

        // Typical cycle length
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Typical cycle length (optional)", style = MaterialTheme.typography.titleSmall)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(onClick = { viewModel.decrementCycleLength() }) { Text("−") }
                    Text(
                        "${state.typicalCycleLength} days",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    OutlinedButton(onClick = { viewModel.incrementCycleLength() }) { Text("+") }
                }
                Text(
                    "Default is 28 days. Don't know? Leave it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = { viewModel.save(onComplete) },
            modifier = Modifier.fillMaxWidth(),
            enabled = state.lastPeriodStart != null
        ) {
            Text("Start tracking")
        }
    }
}
