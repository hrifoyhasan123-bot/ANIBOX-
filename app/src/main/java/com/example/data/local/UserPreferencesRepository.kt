package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cineVerseDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cineverse_settings"
)

data class UserSettings(
    val viewerName: String = "Cinema Explorer",
    val preferredLanguage: String = "Hindi Dub",
    val defaultQuality: String = "1080p",
    val subtitleSize: String = "Medium",
    val autoPlayNext: Boolean = true,
    val wifiOnlyDownloads: Boolean = true,
    val liteMode: Boolean = false,
    val matureLockEnabled: Boolean = false,
    val maturePin: String = "1234",
    val remoteFeedUrl: String = "",
    val autoSyncCatalog: Boolean = true,
    val lastSyncStatus: String = "Not configured",
    val lastSyncedAt: Long = 0L
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val VIEWER_NAME = stringPreferencesKey("viewer_name")
        val PREFERRED_LANGUAGE = stringPreferencesKey("preferred_language")
        val DEFAULT_QUALITY = stringPreferencesKey("default_quality")
        val SUBTITLE_SIZE = stringPreferencesKey("subtitle_size")
        val AUTO_PLAY_NEXT = booleanPreferencesKey("auto_play_next")
        val WIFI_ONLY_DOWNLOADS = booleanPreferencesKey("wifi_only_downloads")
        val LITE_MODE = booleanPreferencesKey("lite_mode")
        val MATURE_LOCK_ENABLED = booleanPreferencesKey("mature_lock_enabled")
        val MATURE_PIN = stringPreferencesKey("mature_pin")
        val REMOTE_FEED_URL = stringPreferencesKey("remote_feed_url")
        val AUTO_SYNC_CATALOG = booleanPreferencesKey("auto_sync_catalog")
        val LAST_SYNC_STATUS = stringPreferencesKey("last_sync_status")
        val LAST_SYNCED_AT = longPreferencesKey("last_synced_at")
    }

    val settings: Flow<UserSettings> = context.cineVerseDataStore.data.map { prefs ->
        UserSettings(
            viewerName = prefs[Keys.VIEWER_NAME] ?: "Cinema Explorer",
            preferredLanguage = prefs[Keys.PREFERRED_LANGUAGE] ?: "Hindi Dub",
            defaultQuality = prefs[Keys.DEFAULT_QUALITY] ?: "1080p",
            subtitleSize = prefs[Keys.SUBTITLE_SIZE] ?: "Medium",
            autoPlayNext = prefs[Keys.AUTO_PLAY_NEXT] ?: true,
            wifiOnlyDownloads = prefs[Keys.WIFI_ONLY_DOWNLOADS] ?: true,
            liteMode = prefs[Keys.LITE_MODE] ?: false,
            matureLockEnabled = prefs[Keys.MATURE_LOCK_ENABLED] ?: false,
            maturePin = prefs[Keys.MATURE_PIN] ?: "1234",
            remoteFeedUrl = prefs[Keys.REMOTE_FEED_URL] ?: "",
            autoSyncCatalog = prefs[Keys.AUTO_SYNC_CATALOG] ?: true,
            lastSyncStatus = prefs[Keys.LAST_SYNC_STATUS] ?: "Not configured",
            lastSyncedAt = prefs[Keys.LAST_SYNCED_AT] ?: 0L
        )
    }

    suspend fun updateViewerName(name: String) {
        context.cineVerseDataStore.edit { it[Keys.VIEWER_NAME] = name.ifBlank { "Cinema Explorer" } }
    }

    suspend fun updatePreferredLanguage(language: String) {
        context.cineVerseDataStore.edit { it[Keys.PREFERRED_LANGUAGE] = language }
    }

    suspend fun updateDefaultQuality(quality: String) {
        context.cineVerseDataStore.edit { it[Keys.DEFAULT_QUALITY] = quality }
    }

    suspend fun updateSubtitleSize(size: String) {
        context.cineVerseDataStore.edit { it[Keys.SUBTITLE_SIZE] = size }
    }

    suspend fun updateAutoPlayNext(enabled: Boolean) {
        context.cineVerseDataStore.edit { it[Keys.AUTO_PLAY_NEXT] = enabled }
    }

    suspend fun updateWifiOnlyDownloads(enabled: Boolean) {
        context.cineVerseDataStore.edit { it[Keys.WIFI_ONLY_DOWNLOADS] = enabled }
    }

    suspend fun updateLiteMode(enabled: Boolean) {
        context.cineVerseDataStore.edit { it[Keys.LITE_MODE] = enabled }
    }

    suspend fun updateMatureLockEnabled(enabled: Boolean) {
        context.cineVerseDataStore.edit { it[Keys.MATURE_LOCK_ENABLED] = enabled }
    }

    suspend fun updateMaturePin(pin: String) {
        context.cineVerseDataStore.edit { it[Keys.MATURE_PIN] = pin }
    }

    suspend fun updateRemoteFeedUrl(url: String) {
        context.cineVerseDataStore.edit { it[Keys.REMOTE_FEED_URL] = url.trim() }
    }

    suspend fun updateAutoSyncCatalog(enabled: Boolean) {
        context.cineVerseDataStore.edit { it[Keys.AUTO_SYNC_CATALOG] = enabled }
    }

    suspend fun updateSyncResult(status: String, syncedAt: Long) {
        context.cineVerseDataStore.edit {
            it[Keys.LAST_SYNC_STATUS] = status
            it[Keys.LAST_SYNCED_AT] = syncedAt
        }
    }
}
