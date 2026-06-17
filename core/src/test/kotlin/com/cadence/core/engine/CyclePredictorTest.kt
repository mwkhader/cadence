package com.cadence.core.engine

import com.cadence.core.Fixtures
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class CyclePredictorTest {

    private val predictor = CyclePredictor()

    // --- Cold start ---

    @Test
    fun `empty history returns null prediction`() {
        assertNull(predictor.predictNextPeriod(Fixtures.emptyCycles))
    }

    @Test
    fun `single cycle returns a prediction based on that cycle`() {
        val result = predictor.predictNextPeriod(Fixtures.singleCycle)
        assertNotNull(result)
    }

    @Test
    fun `single cycle has low confidence`() {
        val result = predictor.predictNextPeriod(Fixtures.singleCycle)!!
        assertTrue("Single cycle prediction should have low confidence", result.confidence < 0.5)
    }

    // --- Regular cycles ---

    @Test
    fun `regular 28-day cycles predicts 28 days after last period start`() {
        val cycles = Fixtures.regularCycles(count = 6, cycleLength = 28,
            startDate = LocalDate.of(2024, 1, 1))
        val result = predictor.predictNextPeriod(cycles)!!
        // Last period starts 2024-06-24 (day 28*5 = 140 from Jan 1), next = 28 days later = 2024-07-22
        val lastStart = LocalDate.of(2024, 1, 1).plusDays(28L * 5)
        val expectedCenter = lastStart.plusDays(28)
        assertEquals(expectedCenter, result.centerDate)
    }

    @Test
    fun `regular cycles confidence is high`() {
        val result = predictor.predictNextPeriod(Fixtures.regularCycles(count = 6))!!
        assertTrue("Regular cycles should produce high confidence", result.confidence >= 0.7)
    }

    @Test
    fun `prediction range is narrow for regular cycles`() {
        val result = predictor.predictNextPeriod(Fixtures.regularCycles(count = 6))!!
        val rangeDays = result.latestDate.toEpochDay() - result.earliestDate.toEpochDay()
        assertTrue("Regular cycles should have narrow range (<= 6 days)", rangeDays <= 6)
    }

    @Test
    fun `prediction earliest is before or equal to center`() {
        val result = predictor.predictNextPeriod(Fixtures.regularCycles(count = 6))!!
        assertFalse(result.earliestDate.isAfter(result.centerDate))
    }

    @Test
    fun `prediction latest is after or equal to center`() {
        val result = predictor.predictNextPeriod(Fixtures.regularCycles(count = 6))!!
        assertFalse(result.latestDate.isBefore(result.centerDate))
    }

    // --- Irregular cycles ---

    @Test
    fun `irregular cycles produce a wider prediction range`() {
        val regular = predictor.predictNextPeriod(Fixtures.regularCycles(count = 6))!!
        val irregular = predictor.predictNextPeriod(Fixtures.irregularCycles())!!
        val regularRange = regular.latestDate.toEpochDay() - regular.earliestDate.toEpochDay()
        val irregularRange = irregular.latestDate.toEpochDay() - irregular.earliestDate.toEpochDay()
        assertTrue("Irregular cycles should produce wider prediction range", irregularRange > regularRange)
    }

    @Test
    fun `irregular cycles produce lower confidence than regular`() {
        val regular = predictor.predictNextPeriod(Fixtures.regularCycles(count = 6))!!
        val irregular = predictor.predictNextPeriod(Fixtures.irregularCycles())!!
        assertTrue(irregular.confidence < regular.confidence)
    }

    // --- Pregnancy test timing ---

    @Test
    fun `pregnancy test date is on or after predicted period start`() {
        val result = predictor.predictNextPeriod(Fixtures.regularCycles(count = 6))!!
        assertFalse(result.pregnancyTestDate.isBefore(result.centerDate))
    }

    @Test
    fun `pregnancy test date is not unreasonably far from predicted period`() {
        val result = predictor.predictNextPeriod(Fixtures.regularCycles(count = 6))!!
        val daysDiff = result.pregnancyTestDate.toEpochDay() - result.centerDate.toEpochDay()
        assertTrue("Pregnancy test date should be within 14 days of predicted period", daysDiff <= 14)
    }

    // --- Confidence growth ---

    @Test
    fun `confidence grows with more cycle history`() {
        val few = predictor.predictNextPeriod(Fixtures.regularCycles(count = 2))!!
        val many = predictor.predictNextPeriod(Fixtures.regularCycles(count = 12))!!
        assertTrue(many.confidence > few.confidence)
    }

    @Test
    fun `confidence is clamped between 0 and 1`() {
        val result = predictor.predictNextPeriod(Fixtures.regularCycles(count = 12))!!
        assertTrue(result.confidence in 0.0..1.0)
    }
}
