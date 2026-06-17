package com.cadence.app.ui.log

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cadence.core.model.FlowLevel
import com.cadence.core.model.MoodLevel
import com.cadence.core.model.Symptom

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogEntrySheet(
    targetDate: String?,
    viewModel: LogViewModel,
    onDismiss: () -> Unit
) {
    val state by viewModel.formState.collectAsState()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            onDismiss()
            viewModel.reset()
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("Log today", style = MaterialTheme.typography.headlineSmall)

            // Flow level
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Period flow", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowChip(null, "None", state.flowLevel) { viewModel.setFlowLevel(null) }
                    FlowLevel.values().forEach { level ->
                        FlowChip(level, level.name.lowercase().replaceFirstChar { it.uppercase() },
                            state.flowLevel) { viewModel.setFlowLevel(level) }
                    }
                }
            }

            // Mood
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Mood", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoodLevel.values().forEach { mood ->
                        val emoji = when (mood) {
                            MoodLevel.GREAT -> "😊"
                            MoodLevel.GOOD -> "🙂"
                            MoodLevel.NEUTRAL -> "😐"
                            MoodLevel.LOW -> "😔"
                            MoodLevel.BAD -> "😣"
                        }
                        FilterChip(
                            selected = state.mood == mood,
                            onClick = { viewModel.setMood(if (state.mood == mood) null else mood) },
                            label = { Text(emoji) }
                        )
                    }
                }
            }

            // Symptoms
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Symptoms", style = MaterialTheme.typography.titleSmall)
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Symptom.values().forEach { symptom ->
                        FilterChip(
                            selected = symptom in state.symptoms,
                            onClick = { viewModel.toggleSymptom(symptom) },
                            label = {
                                Text(symptom.name.lowercase().replace('_', ' ')
                                    .replaceFirstChar { it.uppercase() })
                            }
                        )
                    }
                }
            }

            // Notes
            OutlinedTextField(
                value = state.notes,
                onValueChange = viewModel::setNotes,
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            Button(
                onClick = viewModel::save,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                enabled = !state.isLoading
            ) {
                Text(if (state.isLoading) "Saving…" else "Save")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlowChip(
    level: FlowLevel?,
    label: String,
    selected: FlowLevel?,
    onClick: () -> Unit
) {
    FilterChip(selected = selected == level, onClick = onClick, label = { Text(label) })
}
