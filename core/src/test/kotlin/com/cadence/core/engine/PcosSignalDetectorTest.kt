package com.cadence.core.engine

import com.cadence.core.Fixtures
import com.cadence.core.model.SignalStrength
import org.junit.Assert.*
import org.junit.Test

class PcosSignalDetectorTest {

    private val detector = PcosSignalDetector()

    // --- Minimum data requirements ---

    @Test
    fun `empty history returns null (no signal without data)`() {
        assertNull(detector.detect(Fixtures.emptyCycles))
    }

    @Test
    fun `fewer than 3 cycles returns null`() {
        assertNull(detector.detect(Fixtures.regularCycles(count = 2)))
    }

    // --- Normal cycles: no signal ---

    @Test
    fun `regular 28-day cycles produce no signal`() {
        val result = detector.detect(Fixtures.regularCycles(count = 6))
        assertNotNull(result)
        assertEquals(SignalStrength.NONE, result!!.strength)
    }

    @Test
    fun `cycles in normal range (21-35 days) produce no signal`() {
        val cycles = listOf(21, 28, 35, 30, 25).mapIndexed { i, len ->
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

    // --- PCOS-pattern cycles ---

    @Test
    fun `PCOS-pattern cycles produce a signal`() {
        val result = detector.detect(Fixtures.pcosCycles())
        assertNotNull(result)
        assertNotEquals(SignalStrength.NONE, result!!.strength)
    }

    @Test
    fun `PCOS signal is never framed as a diagnosis`() {
        val result = detector.detect(Fixtures.pcosCycles())!!
        // The result must carry the informational-only flag
        assertTrue(result.isInformationalOnly)
    }

    @Test
    fun `PCOS signal recommends consulting a clinician`() {
        val result = detector.detect(Fixtures.pcosCycles())!!
        assertTrue(result.recommendClinicianConsult)
    }

    @Test
    fun `persistently long cycles over 35 days avg triggers signal`() {
        val longCycles = listOf(45, 50, 42, 55, 48).mapIndexed { i, len ->
            com.cadence.core.model.CycleEntry(
                id = i.toLong(),
                periodStart = java.time.LocalDate.of(2024, 1, 1).plusDays((i * 45).toLong()),
                periodEnd = java.time.LocalDate.of(2024, 1, 1).plusDays((i * 45 + 4).toLong()),
                cycleLength = len
            )
        }
        val result = detector.detect(longCycles)!!
        assertNotEquals(SignalStrength.NONE, result.strength)
    }

    @Test
    fun `high cycle variance alongside long cycles amplifies signal`() {
        val lowVariance = listOf(45, 46, 44, 45, 46).mapIndexed { i, len ->
            com.cadence.core.model.CycleEntry(
                id = i.toLong(),
                periodStart = java.time.LocalDate.of(2024, 1, 1).plusDays((i * 45).toLong()),
                periodEnd = java.time.LocalDate.of(2024, 1, 1).plusDays((i * 45 + 4).toLong()),
                cycleLength = len
            )
        }
        val highVariance = Fixtures.pcosCycles()
        val lowResult = detector.detect(lowVariance)!!
        val highResult = detector.detect(highVariance)!!
        // High variance + long cycles should have equal or stronger signal
        assertTrue(highResult.strength.ordinal >= lowResult.strength.ordinal)
    }

    // --- Signal confidence ---

    @Test
    fun `signal confidence is clamped between 0 and 1`() {
        val result = detector.detect(Fixtures.pcosCycles())!!
        assertTrue(result.confidence in 0.0..1.0)
    }

    @Test
    fun `more cycles increases signal confidence`() {
        val few = detector.detect(Fixtures.pcosCycles().take(3))!!
        val many = detector.detect(Fixtures.pcosCycles())!!
        assertTrue(many.confidence >= few.confidence)
    }
}
