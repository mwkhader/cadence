package com.cadence.app.platform

import com.cadence.core.model.PredictionResult
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class NotificationSchedulerTest {

    // --- shouldNotifyPeriod ---

    @Test
    fun `period notification fires when period is tomorrow and reminder enabled`() {
        val tomorrow = LocalDate.now().plusDays(1)
        val prediction = makePrediction(center = tomorrow)
        assertTrue(NotificationScheduler.shouldNotifyPeriod(prediction, enabled = true))
    }

    @Test
    fun `period notification does not fire when reminder is disabled`() {
        val tomorrow = LocalDate.now().plusDays(1)
        val prediction = makePrediction(center = tomorrow)
        assertFalse(NotificationScheduler.shouldNotifyPeriod(prediction, enabled = false))
    }

    @Test
    fun `period notification does not fire when period is more than 2 days away`() {
        val farOut = LocalDate.now().plusDays(10)
        val prediction = makePrediction(center = farOut)
        assertFalse(NotificationScheduler.shouldNotifyPeriod(prediction, enabled = true))
    }

    @Test
    fun `period notification fires when period is today`() {
        val prediction = makePrediction(center = LocalDate.now())
        assertTrue(NotificationScheduler.shouldNotifyPeriod(prediction, enabled = true))
    }

    @Test
    fun `period notification does not fire when period was yesterday (already passed)`() {
        val yesterday = LocalDate.now().minusDays(1)
        val prediction = makePrediction(center = yesterday)
        assertFalse(NotificationScheduler.shouldNotifyPeriod(prediction, enabled = true))
    }

    @Test
    fun `period notification fires when prediction range includes today even if center is future`() {
        val prediction = makePrediction(
            center = LocalDate.now().plusDays(3),
            earliest = LocalDate.now()
        )
        assertTrue(NotificationScheduler.shouldNotifyPeriod(prediction, enabled = true))
    }

    // --- shouldNotifyFertileWindow ---

    @Test
    fun `fertile window notification fires when window opens tomorrow and enabled`() {
        val tomorrow = LocalDate.now().plusDays(1)
        assertTrue(NotificationScheduler.shouldNotifyFertileWindow(
            windowStart = tomorrow, enabled = true
        ))
    }

    @Test
    fun `fertile window notification does not fire when disabled`() {
        val tomorrow = LocalDate.now().plusDays(1)
        assertFalse(NotificationScheduler.shouldNotifyFertileWindow(
            windowStart = tomorrow, enabled = false
        ))
    }

    @Test
    fun `fertile window notification does not fire more than 2 days before window`() {
        val farOut = LocalDate.now().plusDays(5)
        assertFalse(NotificationScheduler.shouldNotifyFertileWindow(
            windowStart = farOut, enabled = true
        ))
    }

    @Test
    fun `fertile window notification fires when window opens today`() {
        assertTrue(NotificationScheduler.shouldNotifyFertileWindow(
            windowStart = LocalDate.now(), enabled = true
        ))
    }

    @Test
    fun `no notification when prediction confidence is too low`() {
        val tomorrow = LocalDate.now().plusDays(1)
        val lowConf = makePrediction(center = tomorrow, confidence = 0.2)
        assertFalse(NotificationScheduler.shouldNotifyPeriod(lowConf, enabled = true))
    }

    // --- helpers ---

    private fun makePrediction(
        center: LocalDate,
        earliest: LocalDate = center.minusDays(2),
        confidence: Double = 0.8
    ) = PredictionResult(
        centerDate = center,
        earliestDate = earliest,
        latestDate = center.plusDays(2),
        pregnancyTestDate = center,
        confidence = confidence
    )
}
