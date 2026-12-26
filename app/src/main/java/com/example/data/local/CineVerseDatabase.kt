package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MyListEntity::class,
        WatchHistoryEntity::class,
        DownloadEntity::class,
        CustomMediaEntity::class,
        RemoteCatalogCacheEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CineVerseDatabase : RoomDatabase() {
    abstract fun myListDao(): MyListDao
    abstract fun watchHistoryDao(): WatchHistoryDao
    abstract fun downloadDao(): DownloadDao
    abstract fun customMediaDao(): CustomMediaDao
    abstract fun remoteCatalogDao(): RemoteCatalogDao

    companion object {
        fun build(context: Context): CineVerseDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                CineVerseDatabase::class.java,
                "cineverse_local.db"
            ).fallbackToDestructiveMigration(dropAllTables = true).build()
        }
    }
}
