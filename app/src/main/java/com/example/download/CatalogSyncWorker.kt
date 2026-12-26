package com.example.download

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.CineVerseApp
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

class CatalogSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as CineVerseApp).container
        val settings = container.preferencesRepository.settings.first()
        val feedUrl = inputData.getString(KEY_FEED_URL)?.takeIf { it.isNotBlank() }
            ?: settings.remoteFeedUrl

        if (feedUrl.isBlank()) {
            return Result.success()
        }

        val syncResult = container.repository.syncRemoteCatalog(feedUrl)
        return if (syncResult.isSuccess) {
            Result.success()
        } else {
            Result.retry()
        }
    }

    companion object {
        const val KEY_FEED_URL = "feed_url"
        private const val UNIQUE_WORK_NAME = "anibox_periodic_catalog_sync"

        fun schedulePeriodic(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<CatalogSyncWorker>(12, TimeUnit.HOURS)
                .setConstraints(constraints)
                .addTag("catalog_sync")
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun cancelPeriodic(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
        }
    }
}
