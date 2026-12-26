package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CineVerseRepository
import com.example.data.catalog.CatalogData
import com.example.data.local.DownloadEntity
import com.example.data.local.UserSettings
import com.example.data.local.WatchHistoryEntity
import com.example.model.AppNotification
import com.example.model.AudioLanguage
import com.example.model.ContentCategory
import com.example.model.DownloadStatus
import com.example.model.Episode
import com.example.model.MediaTitle
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CineVerseUiState(
    val catalog: List<MediaTitle> = emptyList(),
    val featuredTitles: List<MediaTitle> = emptyList(),
    val trendingTitles: List<MediaTitle> = emptyList(),
    val myListIds: Set<String> = emptySet(),
    val myListTitles: List<MediaTitle> = emptyList(),
    val watchHistory: List<WatchHistoryEntity> = emptyList(),
    val downloads: List<DownloadEntity> = emptyList(),
    val settings: UserSettings = UserSettings(),
    val selectedHomeCategory: ContentCategory = ContentCategory.ALL,
    val selectedHomeAudio: AudioLanguage = AudioLanguage.ALL,
    val exploreQuery: String = "",
    val exploreCategory: ContentCategory = ContentCategory.ALL,
    val exploreAudio: AudioLanguage = AudioLanguage.ALL,
    val downloadFilter: String = "All",
    val isMatureUnlocked: Boolean = false,
    val usedStorageBytes: Long = 0L,
    val notifications: List<AppNotification> = CatalogData.notifications,
    val showNotificationsSheet: Boolean = false,
    val showAddLinkDialog: Boolean = false,
    val showPinDialog: Boolean = false,
    val pinDialogMode: PinDialogMode = PinDialogMode.UNLOCK_MATURE,
    val remoteSyncedCount: Int = 0,
    val isSyncingCatalog: Boolean = false,
    val syncFeedback: String? = null,
    val showFeedDialog: Boolean = false,
    val showCmsDialog: Boolean = false
)

enum class PinDialogMode {
    SET_NEW_PIN,
    UNLOCK_MATURE
}

class CineVerseViewModel(
    private val repository: CineVerseRepository
) : ViewModel() {

    private data class FilterState(
        val homeCategory: ContentCategory = ContentCategory.ALL,
        val homeAudio: AudioLanguage = AudioLanguage.ALL,
        val exploreQuery: String = "",
        val exploreCategory: ContentCategory = ContentCategory.ALL,
        val exploreAudio: AudioLanguage = AudioLanguage.ALL,
        val downloadFilter: String = "All",
        val isMatureUnlocked: Boolean = false,
        val showNotifications: Boolean = false,
        val showAddLink: Boolean = false,
        val showPinDialog: Boolean = false,
        val pinMode: PinDialogMode = PinDialogMode.UNLOCK_MATURE,
        val isSyncingCatalog: Boolean = false,
        val syncFeedback: String? = null,
        val showFeedDialog: Boolean = false,
        val showCmsDialog: Boolean = false
    )

    private val filterState = MutableStateFlow(FilterState())

    init {
        viewModelScope.launch {
            val initialSettings = repository.settings.first()
            repository.ensureBackgroundSyncScheduled(
                autoSync = initialSettings.autoSyncCatalog,
                feedUrl = initialSettings.remoteFeedUrl
            )
            if (initialSettings.autoSyncCatalog && initialSettings.remoteFeedUrl.isNotBlank()) {
                syncCatalogNow(silent = true)
            }
        }
    }

    val uiState: StateFlow<CineVerseUiState> = combine(
        repository.allCatalogTitles,
        repository.myListIds,
        repository.myListTitles,
        repository.watchHistory,
        repository.downloads,
        repository.settings,
        repository.remoteSyncedCount,
        filterState
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val allTitles = values[0] as List<MediaTitle>
        @Suppress("UNCHECKED_CAST")
        val myListIds = values[1] as Set<String>
        @Suppress("UNCHECKED_CAST")
        val myListTitles = values[2] as List<MediaTitle>
        @Suppress("UNCHECKED_CAST")
        val history = values[3] as List<WatchHistoryEntity>
        @Suppress("UNCHECKED_CAST")
        val downloads = values[4] as List<DownloadEntity>
        val settings = values[5] as UserSettings
        val remoteSyncedCount = values[6] as Int
        val filters = values[7] as FilterState

        val visibleTitles = if (settings.matureLockEnabled && !filters.isMatureUnlocked) {
            allTitles.filter { !it.isMature }
        } else {
            allTitles
        }

        val usedBytes = downloads
            .filter { it.status == DownloadStatus.COMPLETED.name }
            .sumOf { File(it.localFilePath).takeIf { f -> f.exists() }?.length() ?: it.downloadedBytes }

        CineVerseUiState(
            catalog = visibleTitles,
            featuredTitles = visibleTitles.filter { it.isFeatured }.ifEmpty { visibleTitles.take(3) },
            trendingTitles = visibleTitles.filter { it.isTrending }.ifEmpty { visibleTitles.take(5) },
            myListIds = myListIds,
            myListTitles = myListTitles,
            watchHistory = history,
            downloads = downloads,
            settings = settings,
            selectedHomeCategory = filters.homeCategory,
            selectedHomeAudio = filters.homeAudio,
            exploreQuery = filters.exploreQuery,
            exploreCategory = filters.exploreCategory,
            exploreAudio = filters.exploreAudio,
            downloadFilter = filters.downloadFilter,
            isMatureUnlocked = filters.isMatureUnlocked,
            usedStorageBytes = usedBytes,
            showNotificationsSheet = filters.showNotifications,
            showAddLinkDialog = filters.showAddLink,
            showPinDialog = filters.showPinDialog,
            pinDialogMode = filters.pinMode,
            remoteSyncedCount = remoteSyncedCount,
            isSyncingCatalog = filters.isSyncingCatalog,
            syncFeedback = filters.syncFeedback,
            showFeedDialog = filters.showFeedDialog,
            showCmsDialog = filters.showCmsDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CineVerseUiState()
    )

    fun selectHomeCategory(category: ContentCategory) {
        filterState.update { it.copy(homeCategory = category) }
    }

    fun selectHomeAudio(audio: AudioLanguage) {
        filterState.update { it.copy(homeAudio = audio) }
    }

    fun updateExploreQuery(query: String) {
        filterState.update { it.copy(exploreQuery = query) }
    }

    fun selectExploreCategory(category: ContentCategory) {
        filterState.update { it.copy(exploreCategory = category) }
    }

    fun selectExploreAudio(audio: AudioLanguage) {
        filterState.update { it.copy(exploreAudio = audio) }
    }

    fun selectDownloadFilter(filter: String) {
        filterState.update { it.copy(downloadFilter = filter) }
    }

    fun setNotificationsSheetVisible(visible: Boolean) {
        filterState.update { it.copy(showNotifications = visible) }
    }

    fun setAddLinkDialogVisible(visible: Boolean) {
        filterState.update { it.copy(showAddLink = visible) }
    }

    fun setFeedDialogVisible(visible: Boolean) {
        filterState.update { it.copy(showFeedDialog = visible) }
    }

    fun setCmsDialogVisible(visible: Boolean) {
        filterState.update { it.copy(showCmsDialog = visible) }
    }

    fun dismissSyncFeedback() {
        filterState.update { it.copy(syncFeedback = null) }
    }

    fun saveCmsTitle(
        item: com.example.data.remote.RemoteMediaItem,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val res = repository.saveCmsItem(item)
            res.fold(
                onSuccess = { count ->
                    filterState.update { it.copy(syncFeedback = "Added to catalog ($count CMS titles).") }
                    onResult(true, "Saved \"${item.title}\" to catalog.")
                },
                onFailure = { err ->
                    onResult(false, err.localizedMessage ?: "Failed to save title.")
                }
            )
        }
    }

    fun importRawCatalogJson(
        rawJson: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val res = repository.importRawCatalogJson(rawJson)
            res.fold(
                onSuccess = { count ->
                    filterState.update { it.copy(syncFeedback = "Imported $count titles from JSON.") }
                    onResult(true, "Imported $count titles successfully.")
                },
                onFailure = { err ->
                    onResult(false, err.localizedMessage ?: "Invalid catalog JSON.")
                }
            )
        }
    }

    fun exportCatalogJson(includeBuiltIn: Boolean): String {
        val titles = if (includeBuiltIn) {
            uiState.value.catalog
        } else {
            uiState.value.catalog.filter { it.id.startsWith("remote_") || it.isUserAdded }
                .ifEmpty { uiState.value.catalog.take(3) }
        }
        return repository.exportTitlesAsJson(titles)
    }

    fun syncCatalogNow(silent: Boolean = false) {
        if (filterState.value.isSyncingCatalog) return
        viewModelScope.launch {
            filterState.update { it.copy(isSyncingCatalog = true, syncFeedback = null) }
            val result = repository.syncRemoteCatalog()
            val feedback = result.fold(
                onSuccess = { count -> if (silent) null else "Synced $count titles from catalog feed." },
                onFailure = { err -> if (silent) null else (err.localizedMessage ?: "Failed to sync feed.") }
            )
            filterState.update {
                it.copy(
                    isSyncingCatalog = false,
                    syncFeedback = feedback
                )
            }
        }
    }

    fun saveAndSyncFeed(feedUrl: String, autoSync: Boolean) {
        viewModelScope.launch {
            val trimmed = feedUrl.trim()
            repository.updateRemoteFeedSettings(trimmed, autoSync)
            if (trimmed.isBlank()) {
                filterState.update {
                    it.copy(
                        showFeedDialog = false,
                        syncFeedback = "Catalog feed URL cleared."
                    )
                }
                return@launch
            }
            filterState.update { it.copy(isSyncingCatalog = true, syncFeedback = null) }
            val result = repository.syncRemoteCatalog(trimmed)
            val feedback = result.fold(
                onSuccess = { count -> "Synced $count titles automatically." },
                onFailure = { err -> err.localizedMessage ?: "Unable to sync feed URL." }
            )
            filterState.update {
                it.copy(
                    isSyncingCatalog = false,
                    showFeedDialog = result.isFailure,
                    syncFeedback = feedback
                )
            }
        }
    }

    fun toggleAutoSyncCatalog(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateAutoSyncCatalog(enabled)
        }
    }

    fun clearRemoteCatalog() {
        viewModelScope.launch {
            repository.clearRemoteCatalog()
            filterState.update {
                it.copy(
                    showFeedDialog = false,
                    syncFeedback = "Remote catalog cache cleared."
                )
            }
        }
    }

    fun openPinDialog(mode: PinDialogMode) {
        filterState.update { it.copy(showPinDialog = true, pinMode = mode) }
    }

    fun dismissPinDialog() {
        filterState.update { it.copy(showPinDialog = false) }
    }

    fun verifyOrSetPin(pinInput: String): Boolean {
        val currentSettings = uiState.value.settings
        return when (filterState.value.pinMode) {
            PinDialogMode.SET_NEW_PIN -> {
                if (pinInput.length == 4 && pinInput.all { it.isDigit() }) {
                    viewModelScope.launch {
                        repository.updateMaturePin(pinInput)
                        repository.updateMatureLockEnabled(true)
                    }
                    filterState.update { it.copy(showPinDialog = false, isMatureUnlocked = false) }
                    true
                } else {
                    false
                }
            }
            PinDialogMode.UNLOCK_MATURE -> {
                if (pinInput == currentSettings.maturePin) {
                    filterState.update { it.copy(showPinDialog = false, isMatureUnlocked = true) }
                    true
                } else {
                    false
                }
            }
        }
    }

    fun toggleMatureLock(enabled: Boolean) {
        if (enabled) {
            viewModelScope.launch { repository.updateMatureLockEnabled(true) }
            filterState.update { it.copy(isMatureUnlocked = false) }
        } else {
            if (uiState.value.isMatureUnlocked) {
                viewModelScope.launch { repository.updateMatureLockEnabled(false) }
            } else {
                openPinDialog(PinDialogMode.UNLOCK_MATURE)
            }
        }
    }

    fun toggleMyList(mediaId: String) {
        val isSaved = mediaId in uiState.value.myListIds
        viewModelScope.launch {
            repository.toggleMyList(mediaId, isSaved)
        }
    }

    fun startDownload(media: MediaTitle, episode: Episode) {
        val settings = uiState.value.settings
        viewModelScope.launch {
            repository.enqueueDownload(
                media = media,
                episode = episode,
                quality = settings.defaultQuality,
                wifiOnly = settings.wifiOnlyDownloads
            )
        }
    }

    fun deleteDownload(entity: DownloadEntity) {
        viewModelScope.launch {
            repository.deleteDownload(entity)
        }
    }

    fun clearAllDownloads() {
        viewModelScope.launch {
            repository.clearAllDownloads()
        }
    }

    fun recordWatchProgress(
        media: MediaTitle,
        episode: Episode,
        positionMs: Long,
        durationMs: Long
    ) {
        viewModelScope.launch {
            repository.recordWatchProgress(media, episode, positionMs, durationMs)
        }
    }

    suspend fun getSavedPositionMs(mediaId: String, episodeId: String): Long {
        val record = repository.getWatchProgress(mediaId)
        return if (record != null && record.episodeId == episodeId) record.positionMs else 0L
    }

    suspend fun getOfflinePlaybackPath(episodeId: String): String? {
        return repository.getLocalCompletedFile(episodeId)?.absolutePath
    }

    fun clearWatchHistory() {
        viewModelScope.launch {
            repository.clearWatchHistory()
        }
    }

    fun addCustomMedia(
        title: String,
        streamUrl: String,
        category: ContentCategory,
        audioLanguage: AudioLanguage,
        description: String,
        onCreated: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val id = repository.addCustomMedia(title, streamUrl, category, audioLanguage, description)
            filterState.update { it.copy(showAddLink = false) }
            onCreated(id)
        }
    }

    fun deleteCustomMedia(mediaId: String) {
        viewModelScope.launch {
            repository.deleteCustomMedia(mediaId)
        }
    }

    fun updateViewerName(name: String) {
        viewModelScope.launch { repository.updateViewerName(name) }
    }

    fun updatePreferredLanguage(language: String) {
        viewModelScope.launch { repository.updatePreferredLanguage(language) }
    }

    fun updateDefaultQuality(quality: String) {
        viewModelScope.launch { repository.updateDefaultQuality(quality) }
    }

    fun updateSubtitleSize(size: String) {
        viewModelScope.launch { repository.updateSubtitleSize(size) }
    }

    fun updateAutoPlayNext(enabled: Boolean) {
        viewModelScope.launch { repository.updateAutoPlayNext(enabled) }
    }

    fun updateWifiOnlyDownloads(enabled: Boolean) {
        viewModelScope.launch { repository.updateWifiOnlyDownloads(enabled) }
    }

    fun updateLiteMode(enabled: Boolean) {
        viewModelScope.launch { repository.updateLiteMode(enabled) }
    }

    class Factory(private val repository: CineVerseRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CineVerseViewModel(repository) as T
        }
    }
}
