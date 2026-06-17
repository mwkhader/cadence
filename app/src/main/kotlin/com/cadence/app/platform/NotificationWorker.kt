package com.cadence.app.platform

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.cadence.core.engine.CyclePredictor
import com.cadence.core.engine.FertileWindowEstimator
import com.cadence.core.repository.CycleRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

private const val CHANNEL_ID = "cadence_reminders"
private const val NOTIFY_ID_PERIOD = 1
private const val NOTIFY_ID_FERTILE = 2
private const val WORK_TAG = "cadence_daily_check"

@HiltWorker
class NotificationWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repository: CycleRepository,
    private val predictor: CyclePredictor,
    private val fertileWindowEstimator: FertileWindowEstimator,
    private val prefs: PreferencesRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        ensureChannel()

        val cycles = repository.getAll().sortedBy { it.periodStart }
        val userPrefs = prefs.preferences.first()

        val prediction = predictor.predictNextPeriod(cycles)

        if (prediction != null &&
            NotificationScheduler.shouldNotifyPeriod(prediction, userPrefs.periodReminderEnabled)) {
            notify(
                id = NOTIFY_ID_PERIOD,
                title = "Period expected soon",
                body = "Your period is due around ${prediction.centerDate}. Log when it starts."
            )
        }

        val fw = if (prediction != null && prediction.confidence >= 0.4)
            fertileWindowEstimator.estimate(cycles) else null

        if (fw != null &&
            NotificationScheduler.shouldNotifyFertileWindow(fw.fertileWindowStart, userPrefs.fertileReminderEnabled)) {
            notify(
                id = NOTIFY_ID_FERTILE,
                title = "Fertile window opening",
                body = "Your estimated fertile window starts around ${fw.fertileWindowStart}."
            )
        }

        return Result.success()
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = applicationContext.getSystemService(NotificationManager::class.java)
            if (mgr.getNotificationChannel(CHANNEL_ID) == null) {
                mgr.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, "Reminders", NotificationManager.IMPORTANCE_DEFAULT)
                        .apply { description = "Period and fertile window reminders" }
                )
            }
        }
    }

    private fun notify(id: Int, title: String, body: String) {
        val mgr = applicationContext.getSystemService(NotificationManager::class.java)
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .build()
        mgr.notify(id, notification)
    }

    companion object {
        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<NotificationWorker>(1, TimeUnit.DAYS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiresBatteryNotLow(true)
                        .build()
                )
                .addTag(WORK_TAG)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_TAG,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
