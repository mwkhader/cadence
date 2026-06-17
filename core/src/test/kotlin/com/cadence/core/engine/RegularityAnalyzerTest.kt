package com.cadence.core.engine

import com.cadence.core.Fixtures
import com.cadence.core.model.RegularityLevel
import org.junit.Assert.*
import org.junit.Test

class RegularityAnalyzerTest {

    private val analyzer = RegularityAnalyzer()

    // --- Confidence: needs data ---

    @Test
    fun `empty history returns insufficient data`() {
        val result = analyzer.analyze(Fixtures.emptyCycles)
        assertNull(result)
    }

    @Test
    fun `single cycle returns null (not enough data to assess regularity)`() {
        val result = analyzer.analyze(Fixtures.singleCycle)
        assertNull(result)
    }

    // --- Regular cycles ---

    @Test
    fun `perfectly regular cycles produce regular level`() {
        val result = analyzer.analyze(Fixtures.regularCycles(count = 6, cycleLength = 28))
        assertNotNull(result)
        assertEquals(RegularityLevel.REGULAR, result!!.level)
    }

    @Test
    fun `regular cycles mean is correct`() {
        val result = analyzer.analyze(Fixtures.regularCycles(count = 6, cycleLength = 28))!!
        assertEquals(28.0, result.meanCycleDays, 0.001)
    }

    @Test
    fun `regular cycles std dev is near zero`() {
        val result = analyzer.analyze(Fixtures.regularCycles(count = 6, cycleLength = 28))!!
        assertTrue("Std dev should be < 1 for perfectly regular cycles", result.stdDevDays < 1.0)
    }

    @Test
    fun `regular cycles range reflects min and max`() {
        val result = analyzer.analyze(Fixtures.regularCycles(count = 6, cycleLength = 28))!!
        assertEquals(28, result.minCycleDays)
        assertEquals(28, result.maxCycleDays)
    }

    // --- Irregular cycles ---

    @Test
    fun `highly irregular cycles produce irregular level`() {
        val result = analyzer.analyze(Fixtures.irregularCycles())
        assertNotNull(result)
        assertEquals(RegularityLevel.IRREGULAR, result!!.level)
    }

    @Test
    fun `irregular cycles mean is within cycle range`() {
        val result = analyzer.analyze(Fixtures.irregularCycles())!!
        assertTrue(result.meanCycleDays in 20.0..50.0)
    }

    @Test
    fun `irregular cycles have high std dev`() {
        val result = analyzer.analyze(Fixtures.irregularCycles())!!
        assertTrue("Std dev should be > 5 for irregular cycles", result.stdDevDays > 5.0)
    }

    // --- Mildly irregular ---

    @Test
    fun `cycles with moderate variation are somewhat irregular`() {
        // Lengths: 24, 32, 26, 33, 25 — std dev ~4.1, genuinely in the somewhat-irregular band
        val cycles = listOf(24, 32, 26, 33, 25).mapIndexed { i, len ->
            com.cadence.core.model.CycleEntry(
                id = i.toLong(),
                periodStart = java.time.LocalDate.of(2024, 1, 1).plusDays((i * 28).toLong()),
                periodEnd = java.time.LocalDate.of(2024, 1, 1).plusDays((i * 28 + 4).toLong()),
                cycleLength = len
            )
        }
        val result = analyzer.analyze(cycles)!!
        assertEquals(RegularityLevel.SOMEWHAT_IRREGULAR, result.level)
    }

    // --- Confidence grows with data ---

    @Test
    fun `more cycles yields higher confidence`() {
        val few = analyzer.analyze(Fixtures.regularCycles(count = 2))!!
        val many = analyzer.analyze(Fixtures.regularCycles(count = 12))!!
        assertTrue("More cycles should produce higher confidence", many.confidence > few.confidence)
    }

    @Test
    fun `confidence is clamped between 0 and 1`() {
        val result = analyzer.analyze(Fixtures.regularCycles(count = 12))!!
        assertTrue(result.confidence in 0.0..1.0)
    }
}
