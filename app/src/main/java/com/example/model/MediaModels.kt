package com.example.model

import androidx.annotation.DrawableRes

enum class ContentCategory(val label: String) {
    ALL("All"),
    MOVIES("Movies"),
    WEB_SERIES("Web Series"),
    K_DRAMA("K-Drama"),
    ANIME("Anime")
}

enum class AudioLanguage(val label: String, val isoCode: String) {
    ALL("All Audio", "all"),
    HINDI_DUB("Hindi Dub", "hi"),
    ENGLISH("English", "en"),
    DUAL_AUDIO("Dual Audio", "hi,en"),
    KOREAN("Korean", "ko"),
    JAPANESE("Japanese", "ja")
}

data class SubtitleTrack(
    val languageCode: String,
    val label: String,
    val url: String? = null
)

data class Episode(
    val id: String,
    val episodeNumber: Int,
    val title: String,
    val description: String,
    val durationLabel: String,
    val durationSeconds: Int,
    val streamUrl: String,
    val downloadUrl: String = streamUrl,
    val introStartSec: Int = 8,
    val introEndSec: Int = 25,
    val outroStartSec: Int = 0,
    @DrawableRes val thumbnailResId: Int,
    val thumbnailUrl: String? = null,
    val availableAudio: List<AudioLanguage> = listOf(AudioLanguage.HINDI_DUB, AudioLanguage.ENGLISH),
    val subtitleTracks: List<SubtitleTrack> = listOf(
        SubtitleTrack("en", "English"),
        SubtitleTrack("hi", "Hindi"),
        SubtitleTrack("bn", "Bengali")
    )
)

data class MediaTitle(
    val id: String,
    val title: String,
    val tagline: String,
    val description: String,
    val category: ContentCategory,
    val genres: List<String>,
    val year: Int,
    val rating: String,
    val ageRating: String,
    val isMature: Boolean = false,
    @DrawableRes val posterResId: Int,
    @DrawableRes val backdropResId: Int,
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val audioLanguages: List<AudioLanguage>,
    val episodes: List<Episode>,
    val isTrending: Boolean = false,
    val isFeatured: Boolean = false,
    val isUserAdded: Boolean = false,
    val studioOrCountry: String = "Global"
) {
    val audioBadge: String
        get() = when {
            audioLanguages.contains(AudioLanguage.HINDI_DUB) && audioLanguages.contains(AudioLanguage.ENGLISH) ->
                "Hindi + Eng"
            audioLanguages.contains(AudioLanguage.DUAL_AUDIO) -> "Dual Audio"
            audioLanguages.contains(AudioLanguage.HINDI_DUB) -> "Hindi Dub"
            audioLanguages.contains(AudioLanguage.ENGLISH) -> "English"
            else -> audioLanguages.firstOrNull()?.label ?: "Original"
        }

    val episodeCountLabel: String
        get() = if (category == ContentCategory.MOVIES && episodes.size == 1) {
            episodes.first().durationLabel
        } else {
            "${episodes.size} ${if (episodes.size == 1) "Episode" else "Episodes"}"
        }
}

enum class DownloadStatus {
    QUEUED,
    DOWNLOADING,
    COMPLETED,
    FAILED,
    PAUSED
}

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timestampLabel: String,
    val targetMediaId: String? = null
)
