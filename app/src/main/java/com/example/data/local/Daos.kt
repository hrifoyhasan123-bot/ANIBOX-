package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MyListDao {
    @Query("SELECT * FROM my_list ORDER BY addedAt DESC")
    fun observeMyList(): Flow<List<MyListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add(entity: MyListEntity)

    @Query("DELETE FROM my_list WHERE mediaId = :mediaId")
    suspend fun remove(mediaId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM my_list WHERE mediaId = :mediaId)")
    fun observeIsSaved(mediaId: String): Flow<Boolean>
}

@Dao
interface WatchHistoryDao {
    @Query("SELECT * FROM watch_history ORDER BY lastWatchedAt DESC")
    fun observeHistory(): Flow<List<WatchHistoryEntity>>

    @Query("SELECT * FROM watch_history WHERE mediaId = :mediaId LIMIT 1")
    suspend fun getForMedia(mediaId: String): WatchHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: WatchHistoryEntity)

    @Query("DELETE FROM watch_history WHERE mediaId = :mediaId")
    suspend fun deleteForMedia(mediaId: String)

    @Query("DELETE FROM watch_history")
    suspend fun clearAll()
}

@Dao
interface DownloadDao {
    @Query("SELECT * FROM downloads ORDER BY updatedAt DESC")
    fun observeDownloads(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE episodeId = :episodeId LIMIT 1")
    suspend fun getDownload(episodeId: String): DownloadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DownloadEntity)

    @Query("UPDATE downloads SET downloadedBytes = :downloadedBytes, totalBytes = :totalBytes, progress = :progress, status = :status, updatedAt = :updatedAt WHERE episodeId = :episodeId")
    suspend fun updateProgress(
        episodeId: String,
        downloadedBytes: Long,
        totalBytes: Long,
        progress: Int,
        status: String,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM downloads WHERE episodeId = :episodeId")
    suspend fun delete(episodeId: String)

    @Query("DELETE FROM downloads")
    suspend fun clearAll()
}

@Dao
interface CustomMediaDao {
    @Query("SELECT * FROM custom_media ORDER BY createdAt DESC")
    fun observeCustomMedia(): Flow<List<CustomMediaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CustomMediaEntity)

    @Query("DELETE FROM custom_media WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface RemoteCatalogDao {
    @Query("SELECT * FROM remote_catalog_cache WHERE id = 'active_feed' LIMIT 1")
    fun observeCache(): Flow<RemoteCatalogCacheEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: RemoteCatalogCacheEntity)

    @Query("DELETE FROM remote_catalog_cache")
    suspend fun clear()
}
