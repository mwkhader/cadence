package com.cadence.core.engine

import com.cadence.core.Fixtures
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class FertileWindowEstimatorTest {

    private val estimator = FertileWindowEstimator()

    // --- Cold start ---

    @Test
    fun `empty history returns null`() {
        assertNull(estimator.estimate(Fixtures.emptyCycles))
    }

    @Test
    fun `single cycle returns an estimate`() {
        assertNotNull(estimator.estimate(Fixtures.singleCycle))
    }

    // --- Luteal phase model ---

    @Test
    fun `ovulation is estimated 14 days before predicted next period for regular cycles`() {
        val cycles = Fixtures.regularCycles(count = 6, cycleLength = 28,
            startDate = LocalDate.of(2024, 1, 1))
        val result = estimator.estimate(cycles)!!
        // Last start = Jan 1 + 140 days = May 20, next period = June 17, ovulation = June 3
        val lastStart = LocalDate.of(2024, 1, 1).plusDays(28L * 5)
        val expectedNextPeriod = lastStart.plusDays(28)
        val expectedOvulation = expectedNextPeriod.minusDays(14)
        assertEquals(expectedOvulation, result.estimatedOvulationDate)
    }

    @Test
    fun `fertile window starts 5 days before ovulation`() {
        val result = estimator.estimate(Fixtures.regularCycles(count = 6))!!
        val windowStart = result.fertileWindowStart
        val daysBefore = result.estimatedOvulationDate.toEpochDay() - windowStart.toEpochDay()
        assertEquals(5L, daysBefore)
    }

    @Test
    fun `fertile window ends 1 day after ovulation`() {
        val result = estimator.estimate(Fixtures.regularCycles(count = 6))!!
        val windowEnd = result.fertileWindowEnd
        val daysAfter = windowEnd.toEpochDay() - result.estimatedOvulationDate.toEpochDay()
        assertEquals(1L, daysAfter)
    }

    @Test
    fun `fertile window is 7 days total`() {
        val result = estimator.estimate(Fixtures.regularCycles(count = 6))!!
        val windowDays = result.fertileWindowEnd.toEpochDay() - result.fertileWindowStart.toEpochDay() + 1
        assertEquals(7L, windowDays)
    }

    @Test
    fun `fertile window start is before fertile window end`() {
        val result = estimator.estimate(Fixtures.regularCycles(count = 6))!!
        assertTrue(result.fertileWindowStart.isBefore(result.fertileWindowEnd))
    }

    @Test
    fun `ovulation is within fertile window`() {
        val result = estimator.estimate(Fixtures.regularCycles(count = 6))!!
        assertFalse(result.estimatedOvulationDate.isBefore(result.fertileWindowStart))
        assertFalse(result.estimatedOvulationDate.isAfter(result.fertileWindowEnd))
    }

    // --- Confidence ---

    @Test
    fun `irregular cycles produce lower confidence than regular`() {
        val regular = estimator.estimate(Fixtures.regularCycles(count = 6))!!
        val irregular = estimator.estimate(Fixtures.irregularCycles())!!
        assertTrue(irregular.confidence < regular.confidence)
    }

    @Test
    fun `confidence is clamped between 0 and 1`() {
        val result = estimator.estimate(Fixtures.regularCycles(count = 6))!!
        assertTrue(result.confidence in 0.0..1.0)
    }

    @Test
    fun `estimate carries disclaimer flag indicating it is informational only`() {
        val result = estimator.estimate(Fixtures.regularCycles(count = 6))!!
        assertTrue(result.isInformationalOnly)
    }
}
