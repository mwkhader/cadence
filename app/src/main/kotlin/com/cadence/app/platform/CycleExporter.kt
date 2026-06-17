package com.cadence.app.platform

import com.cadence.core.model.CycleEntry

object CycleExporter {

    fun toJson(cycles: List<CycleEntry>): String {
        if (cycles.isEmpty()) return "[]"

        val entries = cycles.joinToString(",\n  ") { entry ->
            val notes = entry.notes.replace("\\", "\\\\").replace("\"", "\\\"")
            """{
    "id": ${entry.id},
    "periodStart": "${entry.periodStart}",
    "periodEnd": "${entry.periodEnd}",
    "cycleLength": ${entry.cycleLength},
    "notes": "$notes"
  }"""
        }
        return "[\n  $entries\n]"
    }
}
