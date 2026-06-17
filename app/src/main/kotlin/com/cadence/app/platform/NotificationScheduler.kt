package com.cadence.app.platform

import com.cadence.core.model.PredictionResult
import java.time.LocalDate

private const val NOTIFY_WINDOW_DAYS = 2L
private const val MIN_CONFIDENCE = 0.4

/**
 * Pure decision logic for whether to fire a notification. No Android deps — fully unit-testable.
 */
object NotificationScheduler {

    fun shouldNotifyPeriod(prediction: PredictionResult, enabled: Boolean): Boolean {
        if (!enabled || prediction.confidence < MIN_CONFIDENCE) return false
        val today = LocalDate.now()
        // Notify if today falls within the earliest-to-center window, or within 2 days before earliest
        val notifyFrom = prediction.earliestDate.minusDays(NOTIFY_WINDOW_DAYS)
        return !today.isBefore(notifyFrom) && !today.isAfter(prediction.centerDate)
    }

    fun shouldNotifyFertileWindow(windowStart: LocalDate, enabled: Boolean): Boolean {
        if (!enabled) return false
        val today = LocalDate.now()
        val notifyFrom = windowStart.minusDays(NOTIFY_WINDOW_DAYS)
        return !today.isBefore(notifyFrom) && !today.isAfter(windowStart)
    }
}
