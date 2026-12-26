package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "my_list")
data class MyListEntity(
    @PrimaryKey val mediaId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey val mediaId: String,
    val episodeId: String,
    val episodeNumber: Int,
    val title: String,
    val episodeTitle: String,
    val positionMs: Long,
    val durationMs: Long,
    val lastWatchedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey val episodeId: String,
    val mediaId: String,
    val title: String,
    val episodeTitle: String,
    val categoryName: String,
    val quality: String,
    val audioLabel: String,
    val sourceUrl: String,
    val localFilePath: String,
    val totalBytes: Long,
    val downloadedBytes: Long,
    val progress: Int,
    val status: String,
    val posterResId: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_media")
data class CustomMediaEntity(
    @PrimaryKey val id: String,
    val title: String,
    val streamUrl: String,
    val categoryName: String,
    val audioLabel: String,
    val description: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "remote_catalog_cache")
data class RemoteCatalogCacheEntity(
    @PrimaryKey val id: String = "active_feed",
    val feedUrl: String,
    val rawJson: String,
    val itemCount: Int,
    val syncedAt: Long = System.currentTimeMillis()
)
