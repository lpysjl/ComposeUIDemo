package com.example.mydemo.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.mydemo.PantryApp
import com.example.mydemo.settings.SettingsRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.util.concurrent.TimeUnit

class ExpiryCheckWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? PantryApp ?: return Result.success()
        val items = app.itemRepository.getAll()
        val threshold = app.settingsRepository.expiryThresholdDays.first()
        val today = LocalDate.now().toEpochDay()
        val expiring = items.mapNotNull { item ->
            val expiryDay = item.purchaseDate + item.shelfLifeDays
            val remaining = (expiryDay - today).toInt()
            if (remaining <= threshold) item to remaining else null
        }
        if (expiring.isNotEmpty()) {
            val title = "${expiring.size} 件物品临近保质期"
            val content = expiring.joinToString("\n") { (item, remain) ->
                when {
                    remain < 0 -> "• ${item.nickname}：已过期 ${-remain} 天"
                    remain == 0 -> "• ${item.nickname}：今天到期"
                    else -> "• ${item.nickname}：还剩 $remain 天"
                }
            }
            NotificationHelper.notifyExpiring(applicationContext, title, content)
        }
        return Result.success()
    }

    companion object {
        private const val UNIQUE_NAME = "expiry_check_periodic"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<ExpiryCheckWorker>(
                12, TimeUnit.HOURS
            ).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }
}
