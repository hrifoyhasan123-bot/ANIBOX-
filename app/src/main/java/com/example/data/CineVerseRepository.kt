package com.example.data

import android.content.Context
import com.example.R
import com.example.data.catalog.CatalogData
import com.example.data.local.CineVerseDatabase
import com.example.data.local.CustomMediaEntity
import com.example.data.local.DownloadEntity
import com.example.data.local.MyListEntity
import com.example.data.local.RemoteCatalogCacheEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserSettings
import com.example.data.local.WatchHistoryEntity
import com.example.data.remote.RemoteCatalogService
import com.example.download.CatalogSyncWorker
import com.example.download.DownloadWorker
import com.example.model.AudioLanguage
import com.example.model.ContentCategory
import com.example.model.DownloadStatus
import com.example.model.Episode
import com.example.model.MediaTitle
import java.io.File
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class CineVerseRepository(
    private val context: Context,
    private val database: CineVerseDatabase,
    private val preferences: UserPreferencesRepository,
    private val remoteCatalogService: RemoteCatalogService = RemoteCatalogService()
) {
    private val myListDao = database.myListDao()
    private val historyDao = database.watchHistoryDao()
    private val downloadDao = database.downloadDao()
    private val customMediaDao = database.customMediaDao()
    private val remoteCatalogDao = database.remoteCatalogDao()

    val settings: Flow<UserSettings> = preferences.settings

    val allCatalogTitles: Flow<List<MediaTitle>> = combine(
        customMediaDao.observeCustomMedia(),
        remoteCatalogDao.observeCache()
    ) { customList, remoteCache ->
        val customTitles = customList.map { entity ->
            val category = ContentCategory.entries.firstOrNull { it.name == entity.categoryName }
                ?: ContentCategory.MOVIES
            val audio = AudioLanguage.entries.firstOrNull { it.label == entity.audioLabel }
                ?: AudioLanguage.ENGLISH
            MediaTitle(
                id = entity.id,
                title = entity.title,
                tagline = "User Added Stream",
                description = entity.description.ifBlank { "Added by user for ad-free streaming and playback." },
                category = category,
                genres = listOf(category.label, "Custom Link"),
                year = 2025,
                rating = "HD",
                ageRating = "PG",
                posterResId = R.drawable.img_hero_movie_1798263809703,
                backdropResId = R.drawable.img_hero_movie_1798263809703,
                audioLanguages = listOf(audio),
                isUserAdded = true,
                studioOrCountry = "Personal Library",
                episodes = listOf(
                    Episode(
                        id = "${entity.id}_ep1",
                        episodeNumber = 1,
                        title = entity.title,
                        description = entity.description.ifBlank { "Direct stream playback" },
                        durationLabel = "Stream",
                        durationSeconds = 0,
                        streamUrl = entity.streamUrl,
                        downloadUrl = entity.streamUrl,
                        introStartSec = 0,
                        introEndSec = 0,
                        thumbnailResId = R.drawable.img_hero_movie_1798263809703,
                        availableAudio = listOf(audio)
                    )
                )
            )
        }
        val remoteTitles = remoteCache?.rawJson?.let { json ->
            runCatching { remoteCatalogService.parseTitles(json) }.getOrDefault(emptyList())
        }.orEmpty()
        (customTitles + remoteTitles + CatalogData.titles).distinctBy { it.id }
    }

    val myListIds: Flow<Set<String>> = myListDao.observeMyList().map { list ->
        list.map { it.mediaId }.toSet()
    }

    val myListTitles: Flow<List<MediaTitle>> = combine(allCatalogTitles, myListIds) { titles, ids ->
        titles.filter { it.id in ids }
    }

    val watchHistory: Flow<List<WatchHistoryEntity>> = historyDao.observeHistory()

    val downloads: Flow<List<DownloadEntity>> = downloadDao.observeDownloads()

    suspend fun toggleMyList(mediaId: String, currentlyInList: Boolean) {
        if (currentlyInList) {
            myListDao.remove(mediaId)
        } else {
            myListDao.add(MyListEntity(mediaId = mediaId))
        }
    }

    suspend fun recordWatchProgress(
        media: MediaTitle,
        episode: Episode,
        positionMs: Long,
        durationMs: Long
    ) {
        historyDao.upsert(
            WatchHistoryEntity(
                mediaId = media.id,
                episodeId = episode.id,
                episodeNumber = episode.episodeNumber,
                title = media.title,
                episodeTitle = episode.title,
                positionMs = positionMs,
                durationMs = durationMs.coerceAtLeast(1L),
                lastWatchedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun getWatchProgress(mediaId: String): WatchHistoryEntity? {
        return historyDao.getForMedia(mediaId)
    }

    suspend fun clearWatchHistory() {
        historyDao.clearAll()
    }

    suspend fun removeHistoryItem(mediaId: String) {
        historyDao.deleteForMedia(mediaId)
    }

    suspend fun enqueueDownload(
        media: MediaTitle,
        episode: Episode,
        quality: String,
        wifiOnly: Boolean
    ) {
        val downloadsDir = File(context.filesDir, "downloads").apply { mkdirs() }
        val localFile = File(downloadsDir, "${episode.id}.mp4")

        val source = if (episode.downloadUrl.startsWith("http", ignoreCase = true)) {
            episode.downloadUrl
        } else {
            episode.streamUrl
        }

        val entity = DownloadEntity(
            episodeId = episode.id,
            mediaId = media.id,
            title = media.title,
            episodeTitle = episode.title,
            categoryName = media.category.label,
            quality = quality,
            audioLabel = media.audioBadge,
            sourceUrl = source,
            localFilePath = localFile.absolutePath,
            totalBytes = 0L,
            downloadedBytes = 0L,
            progress = 0,
            status = DownloadStatus.QUEUED.name,
            posterResId = media.posterResId
        )
        downloadDao.upsert(entity)
        DownloadWorker.enqueue(context, entity, wifiOnly)
    }

    suspend fun deleteDownload(entity: DownloadEntity) {
        DownloadWorker.cancel(context, entity.episodeId)
        File(entity.localFilePath).delete()
        downloadDao.delete(entity.episodeId)
    }

    suspend fun clearAllDownloads() {
        val downloadsDir = File(context.filesDir, "downloads")
        downloadsDir.listFiles()?.forEach { it.delete() }
        downloadDao.clearAll()
    }

    suspend fun getLocalCompletedFile(episodeId: String): File? {
        val existing = downloadDao.getDownload(episodeId) ?: return null
        if (existing.status == DownloadStatus.COMPLETED.name) {
            val file = File(existing.localFilePath)
            if (file.exists() && file.length() > 0L) {
                return file
            }
        }
        return null
    }

    suspend fun addCustomMedia(
        title: String,
        streamUrl: String,
        category: ContentCategory,
        audioLanguage: AudioLanguage,
        description: String
    ): String {
        val id = "custom_${UUID.randomUUID().toString().take(8)}"
        customMediaDao.upsert(
            CustomMediaEntity(
                id = id,
                title = title.trim(),
                streamUrl = streamUrl.trim(),
                categoryName = category.name,
                audioLabel = audioLanguage.label,
                description = description.trim()
            )
        )
        return id
    }

    suspend fun deleteCustomMedia(id: String) {
        customMediaDao.delete(id)
    }

    val remoteSyncedCount: Flow<Int> = remoteCatalogDao.observeCache().map { it?.itemCount ?: 0 }

    suspend fun syncRemoteCatalog(feedUrlOverride: String? = null): Result<Int> {
        val currentSettings = preferences.settings.first()
        val targetUrl = (feedUrlOverride ?: currentSettings.remoteFeedUrl).trim()
        if (targetUrl.isBlank()) {
            preferences.updateSyncResult("Not configured", currentSettings.lastSyncedAt)
            return Result.failure(IllegalArgumentException("Feed URL is empty"))
        }

        val fetchResult = remoteCatalogService.fetchRawFeed(targetUrl)
        return fetchResult.fold(
            onSuccess = { rawJson ->
                val parsed = remoteCatalogService.parseTitles(rawJson)
                val now = System.currentTimeMillis()
                remoteCatalogDao.upsert(
                    RemoteCatalogCacheEntity(
                        id = "active_feed",
                        feedUrl = targetUrl,
                        rawJson = rawJson,
                        itemCount = parsed.size,
                        syncedAt = now
                    )
                )
                preferences.updateRemoteFeedUrl(targetUrl)
                preferences.updateSyncResult("Synced ${parsed.size} titles", now)
                if (currentSettings.autoSyncCatalog) {
                    CatalogSyncWorker.schedulePeriodic(context)
                }
                Result.success(parsed.size)
            },
            onFailure = { err ->
                val message = err.localizedMessage?.take(60) ?: "Sync failed"
                preferences.updateSyncResult("Error: $message", currentSettings.lastSyncedAt)
                Result.failure(err)
            }
        )
    }

    suspend fun clearRemoteCatalog() {
        remoteCatalogDao.clear()
        preferences.updateRemoteFeedUrl("")
        preferences.updateSyncResult("Not configured", 0L)
        CatalogSyncWorker.cancelPeriodic(context)
    }

    suspend fun importRawCatalogJson(rawJson: String): Result<Int> {
        return runCatching {
            val parsed = remoteCatalogService.parseTitles(rawJson)
            if (parsed.isEmpty()) error("No valid titles with episodes found in JSON.")
            val currentSettings = preferences.settings.first()
            val now = System.currentTimeMillis()
            remoteCatalogDao.upsert(
                RemoteCatalogCacheEntity(
                    id = "active_feed",
                    feedUrl = currentSettings.remoteFeedUrl.ifBlank { "local_cms" },
                    rawJson = rawJson.trim(),
                    itemCount = parsed.size,
                    syncedAt = now
                )
            )
            preferences.updateSyncResult("Loaded ${parsed.size} titles via CMS", now)
            parsed.size
        }
    }

    suspend fun saveCmsItem(item: com.example.data.remote.RemoteMediaItem): Result<Int> {
        return runCatching {
            val existingCache = remoteCatalogDao.observeCache().first()
            val currentItems = existingCache?.rawJson?.let {
                runCatching { remoteCatalogService.parseRemoteItems(it) }.getOrDefault(emptyList())
            }.orEmpty().toMutableList()

            val existingIdx = currentItems.indexOfFirst { it.id == item.id }
            if (existingIdx >= 0) {
                currentItems[existingIdx] = item
            } else {
                currentItems.add(0, item)
            }

            val updatedJson = remoteCatalogService.encodeItems(currentItems)
            val currentSettings = preferences.settings.first()
            val now = System.currentTimeMillis()
            remoteCatalogDao.upsert(
                RemoteCatalogCacheEntity(
                    id = "active_feed",
                    feedUrl = currentSettings.remoteFeedUrl.ifBlank { "local_cms" },
                    rawJson = updatedJson,
                    itemCount = currentItems.size,
                    syncedAt = now
                )
            )
            preferences.updateSyncResult("CMS updated (${currentItems.size} titles)", now)
            currentItems.size
        }
    }

    fun exportTitlesAsJson(titles: List<MediaTitle>): String {
        return remoteCatalogService.encodeFeed(titles)
    }

    suspend fun updateRemoteFeedSettings(url: String, autoSync: Boolean) {
        preferences.updateRemoteFeedUrl(url)
        preferences.updateAutoSyncCatalog(autoSync)
        if (autoSync && url.isNotBlank()) {
            CatalogSyncWorker.schedulePeriodic(context)
        } else {
            CatalogSyncWorker.cancelPeriodic(context)
        }
    }

    suspend fun updateAutoSyncCatalog(enabled: Boolean) {
        preferences.updateAutoSyncCatalog(enabled)
        val url = preferences.settings.first().remoteFeedUrl
        if (enabled && url.isNotBlank()) {
            CatalogSyncWorker.schedulePeriodic(context)
        } else {
            CatalogSyncWorker.cancelPeriodic(context)
        }
    }

    fun ensureBackgroundSyncScheduled(autoSync: Boolean, feedUrl: String) {
        if (autoSync && feedUrl.isNotBlank()) {
            CatalogSyncWorker.schedulePeriodic(context)
        } else {
            CatalogSyncWorker.cancelPeriodic(context)
        }
    }

    suspend fun updateViewerName(name: String) = preferences.updateViewerName(name)
    suspend fun updatePreferredLanguage(language: String) = preferences.updatePreferredLanguage(language)
    suspend fun updateDefaultQuality(quality: String) = preferences.updateDefaultQuality(quality)
    suspend fun updateSubtitleSize(size: String) = preferences.updateSubtitleSize(size)
    suspend fun updateAutoPlayNext(enabled: Boolean) = preferences.updateAutoPlayNext(enabled)
    suspend fun updateWifiOnlyDownloads(enabled: Boolean) = preferences.updateWifiOnlyDownloads(enabled)
    suspend fun updateLiteMode(enabled: Boolean) = preferences.updateLiteMode(enabled)
    suspend fun updateMatureLockEnabled(enabled: Boolean) = preferences.updateMatureLockEnabled(enabled)
    suspend fun updateMaturePin(pin: String) = preferences.updateMaturePin(pin)

    fun getDownloadedStorageBytes(): Long {
        val dir = File(context.filesDir, "downloads")
        if (!dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }
}
