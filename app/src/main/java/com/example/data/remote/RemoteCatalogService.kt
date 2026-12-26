package com.example.data.remote

import com.example.R
import com.example.model.AudioLanguage
import com.example.model.ContentCategory
import com.example.model.Episode
import com.example.model.MediaTitle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request

@Serializable
data class RemoteCatalogFeed(
    val version: Int = 1,
    val titles: List<RemoteMediaItem> = emptyList()
)

@Serializable
data class RemoteMediaItem(
    val id: String,
    val title: String,
    val tagline: String = "",
    val description: String = "",
    val category: String = "ANIME",
    val genres: List<String> = emptyList(),
    val year: Int = 2025,
    val rating: String = "8.8",
    val ageRating: String = "PG-13",
    val isMature: Boolean = false,
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val audioLanguages: List<String> = listOf("HINDI_DUB", "ENGLISH"),
    val isTrending: Boolean = false,
    val isFeatured: Boolean = false,
    val studioOrCountry: String = "ANIBOX Feed",
    val episodes: List<RemoteEpisodeItem> = emptyList()
)

@Serializable
data class RemoteEpisodeItem(
    val id: String,
    val episodeNumber: Int = 1,
    val title: String,
    val description: String = "",
    val durationLabel: String = "24:00",
    val durationSeconds: Int = 1440,
    val streamUrl: String,
    val downloadUrl: String? = null,
    val introStartSec: Int = 0,
    val introEndSec: Int = 0,
    val outroStartSec: Int = 0,
    val thumbnailUrl: String? = null
)

class RemoteCatalogService(
    private val client: OkHttpClient = OkHttpClient()
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        prettyPrint = true
    }

    fun encodeFeed(titles: List<MediaTitle>): String {
        val feed = RemoteCatalogFeed(
            version = 1,
            titles = titles.map { media ->
                val cleanId = media.id.removePrefix("remote_")
                RemoteMediaItem(
                    id = cleanId,
                    title = media.title,
                    tagline = media.tagline,
                    description = media.description,
                    category = media.category.name,
                    genres = media.genres,
                    year = media.year,
                    rating = media.rating,
                    ageRating = media.ageRating,
                    isMature = media.isMature,
                    posterUrl = media.posterUrl,
                    backdropUrl = media.backdropUrl,
                    audioLanguages = media.audioLanguages.map { it.name },
                    isTrending = media.isTrending,
                    isFeatured = media.isFeatured,
                    studioOrCountry = media.studioOrCountry,
                    episodes = media.episodes.sortedBy { it.episodeNumber }.map { ep ->
                        RemoteEpisodeItem(
                            id = ep.id.removePrefix("remote_${cleanId}_"),
                            episodeNumber = ep.episodeNumber,
                            title = ep.title,
                            description = ep.description,
                            durationLabel = ep.durationLabel,
                            durationSeconds = ep.durationSeconds,
                            streamUrl = ep.streamUrl,
                            downloadUrl = ep.downloadUrl.takeIf { it != ep.streamUrl },
                            introStartSec = ep.introStartSec,
                            introEndSec = ep.introEndSec,
                            outroStartSec = ep.outroStartSec,
                            thumbnailUrl = ep.thumbnailUrl
                        )
                    }
                )
            }
        )
        return json.encodeToString(RemoteCatalogFeed.serializer(), feed)
    }

    fun parseRemoteItems(rawJson: String): List<RemoteMediaItem> {
        val trimmed = rawJson.trim()
        if (trimmed.isBlank()) return emptyList()
        return if (trimmed.startsWith("[")) {
            json.decodeFromString<List<RemoteMediaItem>>(trimmed)
        } else {
            json.decodeFromString<RemoteCatalogFeed>(trimmed).titles
        }
    }

    fun encodeItems(items: List<RemoteMediaItem>): String {
        return json.encodeToString(
            RemoteCatalogFeed.serializer(),
            RemoteCatalogFeed(version = 1, titles = items)
        )
    }

    suspend fun fetchRawFeed(feedUrl: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(feedUrl.trim())
                .header("Accept", "application/json")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("Feed HTTP ${response.code}")
                }
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) error("Empty catalog feed response")
                // Validate parse immediately
                parseTitles(body)
                body
            }
        }
    }

    fun parseTitles(rawJson: String): List<MediaTitle> {
        val trimmed = rawJson.trim()
        val remoteItems: List<RemoteMediaItem> = if (trimmed.startsWith("[")) {
            json.decodeFromString<List<RemoteMediaItem>>(trimmed)
        } else {
            json.decodeFromString<RemoteCatalogFeed>(trimmed).titles
        }
        return remoteItems.mapNotNull { item ->
            if (item.episodes.isEmpty()) return@mapNotNull null
            val category = parseCategory(item.category)
            val defaultArt = when (category) {
                ContentCategory.ANIME -> R.drawable.img_hero_anime_1798263806796
                ContentCategory.K_DRAMA -> R.drawable.img_hero_kdrama_1798263809607
                else -> R.drawable.img_hero_movie_1798263809703
            }
            val audioList = item.audioLanguages.mapNotNull { parseAudio(it) }
                .ifEmpty { listOf(AudioLanguage.HINDI_DUB, AudioLanguage.ENGLISH) }
            MediaTitle(
                id = "remote_${item.id}",
                title = item.title,
                tagline = item.tagline,
                description = item.description.ifBlank { "Stream ad-free on ANIBOX." },
                category = category,
                genres = item.genres.ifEmpty { listOf(category.label) },
                year = item.year,
                rating = item.rating,
                ageRating = item.ageRating,
                isMature = item.isMature,
                posterResId = defaultArt,
                backdropResId = defaultArt,
                posterUrl = item.posterUrl,
                backdropUrl = item.backdropUrl ?: item.posterUrl,
                audioLanguages = audioList,
                isTrending = item.isTrending,
                isFeatured = item.isFeatured,
                studioOrCountry = item.studioOrCountry,
                episodes = item.episodes.sortedBy { it.episodeNumber }.map { ep ->
                    Episode(
                        id = "remote_${item.id}_${ep.id}",
                        episodeNumber = ep.episodeNumber,
                        title = ep.title,
                        description = ep.description,
                        durationLabel = ep.durationLabel,
                        durationSeconds = ep.durationSeconds,
                        streamUrl = ep.streamUrl,
                        downloadUrl = ep.downloadUrl ?: ep.streamUrl,
                        introStartSec = ep.introStartSec,
                        introEndSec = ep.introEndSec,
                        outroStartSec = ep.outroStartSec,
                        thumbnailResId = defaultArt,
                        thumbnailUrl = ep.thumbnailUrl ?: item.backdropUrl ?: item.posterUrl,
                        availableAudio = audioList
                    )
                }
            )
        }
    }

    private fun parseCategory(raw: String): ContentCategory {
        val norm = raw.trim().uppercase().replace("-", "_").replace(" ", "_")
        return when {
            norm.contains("ANIME") -> ContentCategory.ANIME
            norm.contains("DRAMA") || norm.contains("K_DRAMA") || norm.contains("KDRAMA") -> ContentCategory.K_DRAMA
            norm.contains("SERIES") || norm.contains("WEB") -> ContentCategory.WEB_SERIES
            else -> ContentCategory.MOVIES
        }
    }

    private fun parseAudio(raw: String): AudioLanguage? {
        val norm = raw.trim().uppercase().replace(" ", "_")
        return when {
            norm.contains("HINDI") -> AudioLanguage.HINDI_DUB
            norm.contains("ENGLISH") || norm == "EN" -> AudioLanguage.ENGLISH
            norm.contains("DUAL") -> AudioLanguage.DUAL_AUDIO
            norm.contains("KOREAN") || norm == "KO" -> AudioLanguage.KOREAN
            norm.contains("JAPAN") || norm == "JA" -> AudioLanguage.JAPANESE
            else -> null
        }
    }

    companion object {
        const val SAMPLE_FEED_JSON = """{
  "version": 1,
  "titles": [
    {
      "id": "demo_series_1",
      "title": "Shadow Horizon",
      "category": "ANIME",
      "genres": ["Action", "Fantasy"],
      "year": 2026,
      "rating": "9.2",
      "audioLanguages": ["HINDI_DUB", "ENGLISH"],
      "isTrending": true,
      "episodes": [
        {
          "id": "ep1",
          "episodeNumber": 1,
          "title": "First Gate",
          "durationLabel": "00:52",
          "streamUrl": "https://download.blender.org/durian/trailer/sintel_trailer-720p.mp4"
        }
      ]
    }
  ]
}"""
    }
}
