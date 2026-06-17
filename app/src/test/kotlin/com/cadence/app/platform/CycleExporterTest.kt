package com.cadence.app.platform

import com.cadence.core.model.CycleEntry
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class CycleExporterTest {

    private val sampleCycles = listOf(
        CycleEntry(
            id = 1L,
            periodStart = LocalDate.of(2024, 1, 1),
            periodEnd = LocalDate.of(2024, 1, 5),
            cycleLength = 28,
            notes = "first cycle"
        ),
        CycleEntry(
            id = 2L,
            periodStart = LocalDate.of(2024, 1, 29),
            periodEnd = LocalDate.of(2024, 2, 2),
            cycleLength = 28,
            notes = ""
        )
    )

    @Test
    fun `export produces valid JSON string`() {
        val json = CycleExporter.toJson(sampleCycles)
        assertTrue("Should start with [", json.trimStart().startsWith("["))
        assertTrue("Should end with ]", json.trimEnd().endsWith("]"))
    }

    @Test
    fun `exported JSON contains all cycle ids`() {
        val json = CycleExporter.toJson(sampleCycles)
        assertTrue(json.contains("\"id\""))
        assertTrue(json.contains("1"))
        assertTrue(json.contains("2"))
    }

    @Test
    fun `exported JSON contains period start dates`() {
        val json = CycleExporter.toJson(sampleCycles)
        assertTrue(json.contains("2024-01-01"))
        assertTrue(json.contains("2024-01-29"))
    }

    @Test
    fun `exported JSON contains period end dates`() {
        val json = CycleExporter.toJson(sampleCycles)
        assertTrue(json.contains("2024-01-05"))
        assertTrue(json.contains("2024-02-02"))
    }

    @Test
    fun `exported JSON contains cycle lengths`() {
        val json = CycleExporter.toJson(sampleCycles)
        assertTrue(json.contains("\"cycleLength\""))
        assertTrue(json.contains("28"))
    }

    @Test
    fun `exported JSON contains notes`() {
        val json = CycleExporter.toJson(sampleCycles)
        assertTrue(json.contains("first cycle"))
    }

    @Test
    fun `empty notes exported as empty string not null`() {
        val json = CycleExporter.toJson(sampleCycles)
        assertTrue(json.contains("\"notes\":\"\"") || json.contains("\"notes\": \"\""))
    }

    @Test
    fun `empty list exports as empty JSON array`() {
        val json = CycleExporter.toJson(emptyList())
        assertEquals("[]", json.trim())
    }

    @Test
    fun `single cycle exports as single-element array`() {
        val json = CycleExporter.toJson(listOf(sampleCycles.first()))
        assertTrue(json.trim().startsWith("["))
        // Count opening braces — should be exactly 1 object
        assertEquals(1, json.count { it == '{' })
    }

    @Test
    fun `export is deterministic for same input`() {
        val json1 = CycleExporter.toJson(sampleCycles)
        val json2 = CycleExporter.toJson(sampleCycles)
        assertEquals(json1, json2)
    }
}
