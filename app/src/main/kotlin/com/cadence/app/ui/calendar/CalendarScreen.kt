package com.cadence.app.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onLogDay: (String?) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: CalendarViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var displayMonth by remember { mutableStateOf(YearMonth.now()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calendar") },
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
                .padding(horizontal = 12.dp)
        ) {
            // Month nav header
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { displayMonth = displayMonth.minusMonths(1) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Previous month")
                }
                Text(
                    "${displayMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${displayMonth.year}",
                    style = MaterialTheme.typography.titleLarge
                )
                IconButton(onClick = { displayMonth = displayMonth.plusMonths(1) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, "Next month")
                }
            }

            // Day-of-week headers
            Row(Modifier.fillMaxWidth()) {
                DayOfWeek.values().forEach { dow ->
                    Text(
                        dow.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // Calendar grid
            val days = buildMonthDays(displayMonth)
            val dayStates = state

            days.chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth()) {
                    week.forEach { date ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (date != null) {
                                DayCell(
                                    date = date,
                                    isInMonth = YearMonth.from(date) == displayMonth,
                                    isPeriod = dayStates.periodDays.contains(date),
                                    isPredicted = dayStates.predictedDays.contains(date),
                                    isFertile = dayStates.fertileDays.contains(date),
                                    isToday = date == LocalDate.now(),
                                    onClick = { onLogDay(date.toString()) }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Legend
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                LegendItem(MaterialTheme.colorScheme.primary, "Period")
                LegendItem(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), "Predicted")
                LegendItem(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f), "Fertile")
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    isInMonth: Boolean,
    isPeriod: Boolean,
    isPredicted: Boolean,
    isFertile: Boolean,
    isToday: Boolean,
    onClick: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary

    val bgColor = when {
        isPeriod -> primary
        isPredicted -> primary.copy(alpha = 0.25f)
        isFertile -> tertiary.copy(alpha = 0.2f)
        else -> Color.Transparent
    }
    val textColor = when {
        isPeriod -> MaterialTheme.colorScheme.onPrimary
        !isInMonth -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        else -> MaterialTheme.colorScheme.onSurface
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(bgColor)
            .then(
                if (isToday && !isPeriod) Modifier.border(1.dp, primary, CircleShape)
                else Modifier
            )
            .clickable(onClick = onClick)
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodySmall,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(12.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun buildMonthDays(month: YearMonth): List<LocalDate?> {
    val firstDay = month.atDay(1)
    val firstDow = firstDay.dayOfWeek.value % 7  // Mon=1→0 offset for Mon-start grid
    val daysInMonth = month.lengthOfMonth()
    val result = mutableListOf<LocalDate?>()
    repeat(firstDow) { result.add(null) }
    for (d in 1..daysInMonth) result.add(month.atDay(d))
    while (result.size % 7 != 0) result.add(null)
    return result
}
