package com.cadence.core.engine

import com.cadence.core.Fixtures
import com.cadence.core.model.SignalStrength
import org.junit.Assert.*
import org.junit.Test

class StressSignalDetectorTest {

    private val detector = StressSignalDetector()

    // --- Cold start ---

    @Test
    fun `empty history returns null`() {
        assertNull(detector.detect(Fixtures.emptyCycles))
    }

    @Test
    fun `fewer than 3 cycles returns null (no baseline)`() {
        assertNull(detector.detect(Fixtures.regularCycles(count = 2)))
    }

    // --- Stable cycles: no signal ---

    @Test
    fun `stable regular cycles produce no stress signal`() {
        val result = detector.detect(Fixtures.regularCycles(count = 6))
        assertNotNull(result)
        assertEquals(SignalStrength.NONE, result!!.strength)
    }

    @Test
    fun `small natural variation does not trigger stress signal`() {
        val cycles = listOf(27, 29, 28, 30, 28, 27).mapIndexed { i, len ->
            com.cadence.core.model.CycleEntry(
                id = i.toLong(),
                periodStart = java.time.LocalDate.of(2024, 1, 1).plusDays((i * 28).toLong()),
                periodEnd = java.time.LocalDate.of(2024, 1, 1).plusDays((i * 28 + 4).toLong()),
                cycleLength = len
            )
        }
        val result = detector.detect(cycles)!!
        assertEquals(SignalStrength.NONE, result.strength)
    }

    // --- Stress-pattern cycles ---

    @Test
    fun `sudden major deviation from baseline triggers stress signal`() {
        val result = detector.detect(Fixtures.stressCycles())
        assertNotNull(result)
        assertNotEquals(SignalStrength.NONE, result!!.strength)
    }

    @Test
    fun `stress signal is informational only, not diagnostic`() {
        val result = detector.detect(Fixtures.stressCycles())!!
        assertTrue(result.isInformationalOnly)
    }

    @Test
    fun `stress signal identifies the deviant cycle`() {
        val result = detector.detect(Fixtures.stressCycles())!!
        assertNotNull(result.deviatingCycleId)
    }

    @Test
    fun `deviation magnitude is reported`() {
        val result = detector.detect(Fixtures.stressCycles())!!
        // Last cycle (50 days) is ~22 days off the 28-day baseline
        assertTrue("Deviation should be > 15 days", result.deviationDays > 15)
    }

    @Test
    fun `deviation in either direction triggers signal`() {
        // Early cycle: 5 regular then one very short
        val earlyEnd = listOf(28, 29, 28, 27, 28, 10).mapIndexed { i, len ->
            com.cadence.core.model.CycleEntry(
                id = i.toLong(),
                periodStart = java.time.LocalDate.of(2024, 1, 1).plusDays((i * 28).toLong()),
                periodEnd = java.time.LocalDate.of(2024, 1, 1).plusDays((i * 28 + 4).toLong()),
                cycleLength = len
            )
        }
        val result = detector.detect(earlyEnd)!!
        assertNotEquals(SignalStrength.NONE, result.strength)
    }

    // --- Confidence ---

    @Test
    fun `confidence is clamped between 0 and 1`() {
        val result = detector.detect(Fixtures.stressCycles())!!
        assertTrue(result.confidence in 0.0..1.0)
    }

    @Test
    fun `stronger baseline (more cycles) raises confidence in deviation detection`() {
        // Create 8 regular cycles then 1 deviating
        val lengths = List(8) { 28 } + listOf(55)
        val cycles = lengths.mapIndexed { i, len ->
            com.cadence.core.model.CycleEntry(
                id = i.toLong(),
                periodStart = java.time.LocalDate.of(2024, 1, 1).plusDays((i * 28).toLong()),
                periodEnd = java.time.LocalDate.of(2024, 1, 1).plusDays((i * 28 + 4).toLong()),
                cycleLength = len
            )
        }
        val weakBaseline = detector.detect(Fixtures.stressCycles())!! // 5 reg + 1 deviant
        val strongBaseline = detector.detect(cycles)!!                  // 8 reg + 1 deviant
        assertTrue(strongBaseline.confidence >= weakBaseline.confidence)
    }
}
