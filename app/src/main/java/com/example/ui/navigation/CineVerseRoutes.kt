package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object ExploreRoute

@Serializable
object DownloadsRoute

@Serializable
object MyListRoute

@Serializable
object SettingsRoute

@Serializable
data class PlayerRoute(
    val mediaId: String,
    val episodeId: String? = null
)
