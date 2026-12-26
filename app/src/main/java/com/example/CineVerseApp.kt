package com.example

import android.app.Application
import android.content.Context
import com.example.data.CineVerseRepository
import com.example.data.local.CineVerseDatabase
import com.example.data.local.UserPreferencesRepository

class AppContainer(context: Context) {
    val database: CineVerseDatabase by lazy { CineVerseDatabase.build(context) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(context) }
    val repository: CineVerseRepository by lazy {
        CineVerseRepository(
            context = context.applicationContext,
            database = database,
            preferences = preferencesRepository
        )
    }
}

class CineVerseApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
