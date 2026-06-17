package com.cadence.core.model

import java.time.LocalDate

data class DayLog(
    val id: Long = 0,
    val date: LocalDate,
    val flowLevel: FlowLevel? = null,
    val mood: MoodLevel? = null,
    val symptoms: Set<Symptom> = emptySet(),
    val notes: String = ""
)

enum class Symptom {
    CRAMPS, BLOATING, HEADACHE, BACKACHE, TENDER_BREASTS,
    FATIGUE, NAUSEA, ACNE, CRAVINGS, INSOMNIA
}
