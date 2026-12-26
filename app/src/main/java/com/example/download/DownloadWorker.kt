package com.example.download

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.CineVerseApp
import com.example.data.local.DownloadEntity
import com.example.model.DownloadStatus
import java.io.File
import java.io.FileOutputStream
import okhttp3.OkHttpClient
import okhttp3.Request

class DownloadWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val episodeId = inputData.getString(KEY_EPISODE_ID) ?: return Result.failure()
        val sourceUrl = inputData.getString(KEY_SOURCE_URL) ?: return Result.failure()
        val localPath = inputData.getString(KEY_LOCAL_PATH) ?: return Result.failure()

        val db = (applicationContext as CineVerseApp).container.database
        val dao = db.downloadDao()

        return try {
            dao.updateProgress(
                episodeId = episodeId,
                downloadedBytes = 0L,
                totalBytes = 0L,
                progress = 0,
                status = DownloadStatus.DOWNLOADING.name
            )

            val targetFile = File(localPath)
            targetFile.parentFile?.mkdirs()

            val client = OkHttpClient.Builder().build()
            val request = Request.Builder().url(sourceUrl).build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    dao.updateProgress(
                        episodeId = episodeId,
                        downloadedBytes = 0L,
                        totalBytes = 0L,
                        progress = 0,
                        status = DownloadStatus.FAILED.name
                    )
                    return Result.failure()
                }

                val body = response.body ?: return Result.failure()
                val totalBytes = body.contentLength().coerceAtLeast(1L)
                var downloadedBytes = 0L
                var lastReportedProgress = -1

                body.byteStream().use { input ->
                    FileOutputStream(targetFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            if (isStopped) {
                                targetFile.delete()
                                dao.updateProgress(
                                    episodeId = episodeId,
                                    downloadedBytes = downloadedBytes,
                                    totalBytes = totalBytes,
                                    progress = lastReportedProgress.coerceAtLeast(0),
                                    status = DownloadStatus.PAUSED.name
                                )
                                return Result.failure()
                            }
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloadedBytes += read
                            val progress = ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            if (progress != lastReportedProgress && (progress % 4 == 0 || progress == 100)) {
                                lastReportedProgress = progress
                                dao.updateProgress(
                                    episodeId = episodeId,
                                    downloadedBytes = downloadedBytes,
                                    totalBytes = totalBytes,
                                    progress = progress,
                                    status = DownloadStatus.DOWNLOADING.name
                                )
                            }
                        }
                        output.flush()
                    }
                }

                dao.updateProgress(
                    episodeId = episodeId,
                    downloadedBytes = downloadedBytes,
                    totalBytes = downloadedBytes,
                    progress = 100,
                    status = DownloadStatus.COMPLETED.name
                )
            }
            Result.success()
        } catch (_: Exception) {
            File(localPath).delete()
            dao.updateProgress(
                episodeId = episodeId,
                downloadedBytes = 0L,
                totalBytes = 0L,
                progress = 0,
                status = DownloadStatus.FAILED.name
            )
            Result.failure()
        }
    }

    companion object {
        const val KEY_EPISODE_ID = "episode_id"
        const val KEY_SOURCE_URL = "source_url"
        const val KEY_LOCAL_PATH = "local_path"

        fun enqueue(
            context: Context,
            entity: DownloadEntity,
            wifiOnly: Boolean
        ) {
            val networkType = if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(networkType)
                .build()

            val data = Data.Builder()
                .putString(KEY_EPISODE_ID, entity.episodeId)
                .putString(KEY_SOURCE_URL, entity.sourceUrl)
                .putString(KEY_LOCAL_PATH, entity.localFilePath)
                .build()

            val request = OneTimeWorkRequestBuilder<DownloadWorker>()
                .setConstraints(constraints)
                .setInputData(data)
                .addTag("download_${entity.episodeId}")
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "cineverse_dl_${entity.episodeId}",
                ExistingWorkPolicy.REPLACE,
                request
            )
        }

        fun cancel(context: Context, episodeId: String) {
            WorkManager.getInstance(context).cancelUniqueWork("cineverse_dl_$episodeId")
        }
    }
}
