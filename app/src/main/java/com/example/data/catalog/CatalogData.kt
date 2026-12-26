package com.example.data.catalog

import com.example.R
import com.example.model.AppNotification
import com.example.model.AudioLanguage
import com.example.model.ContentCategory
import com.example.model.Episode
import com.example.model.MediaTitle

object CatalogData {

    // Verified HTTP 200 public open-cinema & adaptive test streams
    private const val URL_SINTEL_720P =
        "https://download.blender.org/durian/trailer/sintel_trailer-720p.mp4"
    private const val URL_SINTEL_MP4 =
        "https://media.w3.org/2010/05/sintel/trailer.mp4"
    private const val URL_BUNNY_FULL =
        "https://storage.googleapis.com/exoplayer-test-media-1/mkv/android-screens-lavf-56.36.100-aac-avc-main-1280x720.mkv"
    private const val URL_BUNNY_TRAILER =
        "https://storage.googleapis.com/exoplayer-test-media-1/gen-3/screens/dash-vod-single-segment/video-avc-baseline-480.mp4"
    private const val URL_TEARS_HLS =
        "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"
    private const val URL_MUX_HLS =
        "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
    private const val URL_APPLE_HLS =
        "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8"
    private const val URL_EXO_BUNNY =
        "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4"
    private const val URL_EXO_720P =
        "https://storage.googleapis.com/exoplayer-test-media-1/mkv/android-screens-lavf-56.36.100-aac-avc-main-1280x720.mkv"
    private const val URL_EXO_480P =
        "https://storage.googleapis.com/exoplayer-test-media-1/gen-3/screens/dash-vod-single-segment/video-avc-baseline-480.mp4"
    private const val URL_BEE_MP4 =
        "https://flutter.github.io/assets-for-api-docs/assets/videos/bee.mp4"
    private const val URL_BUTTERFLY_MP4 =
        "https://flutter.github.io/assets-for-api-docs/assets/videos/butterfly.mp4"

    val notifications: List<AppNotification> = listOf(
        AppNotification(
            id = "notif_1",
            title = "Astral Rift • Hindi Dub Added",
            message = "Episodes 1–3 are now streaming ad-free in Dual Audio (Hindi Dub & English).",
            timestampLabel = "Just now",
            targetMediaId = "anime_astral_rift"
        ),
        AppNotification(
            id = "notif_2",
            title = "Seoul Rain Café • New K-Drama",
            message = "Complete season streaming free with Bengali, English & Hindi subtitles.",
            timestampLabel = "2h ago",
            targetMediaId = "kdrama_seoul_rain"
        ),
        AppNotification(
            id = "notif_3",
            title = "Orbital Horizon (Adaptive HLS)",
            message = "Adaptive HLS & offline MP4 download enabled in 1080p.",
            timestampLabel = "Today",
            targetMediaId = "movie_orbital_horizon"
        )
    )

    val titles: List<MediaTitle> = listOf(
        MediaTitle(
            id = "anime_astral_rift",
            title = "Astral Rift: Eclipse",
            tagline = "One blade against the void",
            description = "When dimensional gates fracture over Neo-Kyoto, a lone shadow hunter awakens an ancient astral blade to protect humanity across parallel worlds. Available ad-free in Hindi Dub, English, and Japanese.",
            category = ContentCategory.ANIME,
            genres = listOf("Action", "Dark Fantasy", "Anime"),
            year = 2025,
            rating = "9.3",
            ageRating = "PG-13",
            posterResId = R.drawable.img_hero_anime_1798263806796,
            backdropResId = R.drawable.img_hero_anime_1798263806796,
            audioLanguages = listOf(AudioLanguage.HINDI_DUB, AudioLanguage.ENGLISH, AudioLanguage.JAPANESE),
            isTrending = true,
            isFeatured = true,
            studioOrCountry = "Japan • Studio Nexus",
            episodes = listOf(
                Episode(
                    id = "ep_astral_1",
                    episodeNumber = 1,
                    title = "The Awakening Gate",
                    description = "An unexpected crimson rift opens in the sky and forces Ren to wield the astral blade for the first time.",
                    durationLabel = "00:52",
                    durationSeconds = 52,
                    streamUrl = URL_SINTEL_720P,
                    downloadUrl = URL_SINTEL_720P,
                    introStartSec = 4,
                    introEndSec = 14,
                    outroStartSec = 42,
                    thumbnailResId = R.drawable.img_hero_anime_1798263806796
                ),
                Episode(
                    id = "ep_astral_2",
                    episodeNumber = 2,
                    title = "Echoes of Obsidian",
                    description = "Ren enters the sunken citadel where an exiled guardian reveals the origin of the astral seals.",
                    durationLabel = "09:56",
                    durationSeconds = 596,
                    streamUrl = URL_BUNNY_FULL,
                    downloadUrl = URL_BUNNY_FULL,
                    introStartSec = 6,
                    introEndSec = 22,
                    outroStartSec = 550,
                    thumbnailResId = R.drawable.img_hero_anime_1798263806796
                ),
                Episode(
                    id = "ep_astral_3",
                    episodeNumber = 3,
                    title = "Adaptive Vortex (HLS)",
                    description = "High-action adaptive HLS stream supporting instant 1080p/720p/480p quality switching.",
                    durationLabel = "10:34",
                    durationSeconds = 634,
                    streamUrl = URL_MUX_HLS,
                    downloadUrl = URL_EXO_BUNNY,
                    introStartSec = 6,
                    introEndSec = 20,
                    outroStartSec = 590,
                    thumbnailResId = R.drawable.img_hero_anime_1798263806796
                )
            )
        ),
        MediaTitle(
            id = "kdrama_seoul_rain",
            title = "Seoul Rain Café",
            tagline = "Every rainy midnight holds a second chance",
            description = "Two strangers—a struggling composer and a late-night café owner in Hongdae—discover letters from 1998 hidden inside a vintage cassette deck. Stream free in Hindi Dub, Korean, and English.",
            category = ContentCategory.K_DRAMA,
            genres = listOf("Romance", "Drama", "Slice of Life"),
            year = 2025,
            rating = "9.1",
            ageRating = "PG-13",
            posterResId = R.drawable.img_hero_kdrama_1798263809607,
            backdropResId = R.drawable.img_hero_kdrama_1798263809607,
            audioLanguages = listOf(AudioLanguage.HINDI_DUB, AudioLanguage.ENGLISH, AudioLanguage.KOREAN),
            isTrending = true,
            isFeatured = true,
            studioOrCountry = "South Korea • Seoul",
            episodes = listOf(
                Episode(
                    id = "ep_seoul_1",
                    episodeNumber = 1,
                    title = "Midnight Umbrella",
                    description = "A sudden monsoon brings Min-jun into Haru Café, where an old cassette starts playing an unfamiliar melody.",
                    durationLabel = "12:14",
                    durationSeconds = 734,
                    streamUrl = URL_TEARS_HLS,
                    downloadUrl = URL_SINTEL_720P,
                    introStartSec = 6,
                    introEndSec = 22,
                    outroStartSec = 690,
                    thumbnailResId = R.drawable.img_hero_kdrama_1798263809607
                ),
                Episode(
                    id = "ep_seoul_2",
                    episodeNumber = 2,
                    title = "Warm Neon Lights",
                    description = "Ji-yeon uncovers the first handwritten note tucked inside the café counter.",
                    durationLabel = "09:56",
                    durationSeconds = 596,
                    streamUrl = URL_SINTEL_MP4,
                    downloadUrl = URL_SINTEL_MP4,
                    introStartSec = 5,
                    introEndSec = 20,
                    outroStartSec = 550,
                    thumbnailResId = R.drawable.img_hero_kdrama_1798263809607
                ),
                Episode(
                    id = "ep_seoul_3",
                    episodeNumber = 3,
                    title = "Echoes in Hongdae",
                    description = "The hidden B-side track reveals who left the cassette behind in 1998.",
                    durationLabel = "00:52",
                    durationSeconds = 52,
                    streamUrl = URL_SINTEL_720P,
                    downloadUrl = URL_SINTEL_720P,
                    introStartSec = 4,
                    introEndSec = 14,
                    outroStartSec = 42,
                    thumbnailResId = R.drawable.img_hero_kdrama_1798263809607
                )
            )
        ),
        MediaTitle(
            id = "movie_orbital_horizon",
            title = "Orbital Horizon: Steel",
            tagline = "Beyond the atmosphere, survival has no rules",
            description = "In a cybernetic future above Earth, an elite salvage crew races to stabilize an abandoned orbital reactor before solar debris tears the station apart. Open-cinema 1080p stream in Hindi Dub & English.",
            category = ContentCategory.MOVIES,
            genres = listOf("Sci-Fi", "Action", "Thriller"),
            year = 2024,
            rating = "8.9",
            ageRating = "PG-13",
            posterResId = R.drawable.img_hero_movie_1798263809703,
            backdropResId = R.drawable.img_hero_movie_1798263809703,
            audioLanguages = listOf(AudioLanguage.HINDI_DUB, AudioLanguage.ENGLISH, AudioLanguage.DUAL_AUDIO),
            isTrending = true,
            isFeatured = true,
            studioOrCountry = "Open Cinema • Blender",
            episodes = listOf(
                Episode(
                    id = "ep_orbital_full",
                    episodeNumber = 1,
                    title = "Full Feature Film",
                    description = "Complete sci-fi open movie with full action score and zero advertisements.",
                    durationLabel = "12:14",
                    durationSeconds = 734,
                    streamUrl = URL_TEARS_HLS,
                    downloadUrl = URL_SINTEL_720P,
                    introStartSec = 8,
                    introEndSec = 24,
                    outroStartSec = 695,
                    thumbnailResId = R.drawable.img_hero_movie_1798263809703
                )
            )
        ),
        MediaTitle(
            id = "series_neon_syndicate",
            title = "Neon Syndicate",
            tagline = "Trust is encrypted",
            description = "An underground investigative journalist teams up with a rogue cyber-security architect to expose a city-wide blackout plot. Complete Web Series in Hindi Dub & English.",
            category = ContentCategory.WEB_SERIES,
            genres = listOf("Thriller", "Crime", "Sci-Fi"),
            year = 2025,
            rating = "9.0",
            ageRating = "16+",
            isMature = true,
            posterResId = R.drawable.img_hero_movie_1798263809703,
            backdropResId = R.drawable.img_hero_kdrama_1798263809607,
            audioLanguages = listOf(AudioLanguage.HINDI_DUB, AudioLanguage.ENGLISH),
            isTrending = true,
            isFeatured = false,
            studioOrCountry = "Web Original",
            episodes = listOf(
                Episode(
                    id = "ep_syndicate_1",
                    episodeNumber = 1,
                    title = "Zero Day Protocol",
                    description = "Power grids across three districts go dark right as the whistleblower uploads the archive.",
                    durationLabel = "01:00",
                    durationSeconds = 60,
                    streamUrl = URL_EXO_720P,
                    downloadUrl = URL_EXO_480P,
                    introStartSec = 4,
                    introEndSec = 14,
                    outroStartSec = 50,
                    thumbnailResId = R.drawable.img_hero_movie_1798263809703
                ),
                Episode(
                    id = "ep_syndicate_2",
                    episodeNumber = 2,
                    title = "Signal in the Rain",
                    description = "Tracing the encrypted relay leads the duo to an abandoned server hub downtown.",
                    durationLabel = "01:00",
                    durationSeconds = 60,
                    streamUrl = URL_EXO_480P,
                    downloadUrl = URL_EXO_480P,
                    introStartSec = 4,
                    introEndSec = 14,
                    outroStartSec = 50,
                    thumbnailResId = R.drawable.img_hero_kdrama_1798263809607
                ),
                Episode(
                    id = "ep_syndicate_3",
                    episodeNumber = 3,
                    title = "Glass Firewall",
                    description = "A live broadcast exposes the syndicate's hidden control room.",
                    durationLabel = "10:34",
                    durationSeconds = 634,
                    streamUrl = URL_MUX_HLS,
                    downloadUrl = URL_EXO_480P,
                    introStartSec = 6,
                    introEndSec = 20,
                    outroStartSec = 590,
                    thumbnailResId = R.drawable.img_hero_movie_1798263809703
                )
            )
        ),
        MediaTitle(
            id = "movie_sintel_quest",
            title = "Dragonspire: Sintel",
            tagline = "A timeless quest across frozen peaks",
            description = "A brave wanderer journeys across treacherous mountains and desert cities to rescue a young dragon companion. Classic Blender Open Fantasy Movie available in Hindi Dub & English.",
            category = ContentCategory.MOVIES,
            genres = listOf("Fantasy", "Adventure", "Animation"),
            year = 2024,
            rating = "8.8",
            ageRating = "PG",
            posterResId = R.drawable.img_hero_anime_1798263806796,
            backdropResId = R.drawable.img_hero_anime_1798263806796,
            audioLanguages = listOf(AudioLanguage.HINDI_DUB, AudioLanguage.ENGLISH),
            isTrending = true,
            studioOrCountry = "Blender Foundation",
            episodes = listOf(
                Episode(
                    id = "ep_sintel_full",
                    episodeNumber = 1,
                    title = "Feature Presentation",
                    description = "Full fantasy adventure film.",
                    durationLabel = "00:52",
                    durationSeconds = 52,
                    streamUrl = URL_SINTEL_MP4,
                    downloadUrl = URL_SINTEL_720P,
                    introStartSec = 5,
                    introEndSec = 15,
                    outroStartSec = 44,
                    thumbnailResId = R.drawable.img_hero_anime_1798263806796
                )
            )
        ),
        MediaTitle(
            id = "anime_cyber_spark",
            title = "Cyber Spark: 2099",
            tagline = "Rewrite the machine",
            description = "Two mechanics trapped inside a colossal living megastructure discover its core AI is dreaming. Stream in English, Hindi Dub, and Japanese.",
            category = ContentCategory.ANIME,
            genres = listOf("Sci-Fi", "Mecha", "Anime"),
            year = 2024,
            rating = "8.6",
            ageRating = "PG-13",
            posterResId = R.drawable.img_hero_movie_1798263809703,
            backdropResId = R.drawable.img_hero_anime_1798263806796,
            audioLanguages = listOf(AudioLanguage.ENGLISH, AudioLanguage.JAPANESE, AudioLanguage.HINDI_DUB),
            isTrending = false,
            studioOrCountry = "Studio Sparks",
            episodes = listOf(
                Episode(
                    id = "ep_cyber_1",
                    episodeNumber = 1,
                    title = "Heart of the Machine",
                    description = "Multi-track adaptive fMP4 showcase stream.",
                    durationLabel = "10:00",
                    durationSeconds = 600,
                    streamUrl = URL_APPLE_HLS,
                    downloadUrl = URL_BUNNY_TRAILER,
                    introStartSec = 5,
                    introEndSec = 20,
                    outroStartSec = 550,
                    thumbnailResId = R.drawable.img_hero_movie_1798263809703
                )
            )
        ),
        MediaTitle(
            id = "kdrama_autumn_busan",
            title = "Autumn in Busan",
            tagline = "Two cities, one unspoken promise",
            description = "An architect returning to Busan for a harbor restoration project crosses paths with a childhood friend running an independent cinema. Available in Hindi Dub & Korean.",
            category = ContentCategory.K_DRAMA,
            genres = listOf("Romance", "Drama"),
            year = 2024,
            rating = "8.7",
            ageRating = "PG",
            posterResId = R.drawable.img_hero_kdrama_1798263809607,
            backdropResId = R.drawable.img_hero_kdrama_1798263809607,
            audioLanguages = listOf(AudioLanguage.HINDI_DUB, AudioLanguage.KOREAN, AudioLanguage.ENGLISH),
            isTrending = false,
            studioOrCountry = "South Korea • Busan",
            episodes = listOf(
                Episode(
                    id = "ep_busan_1",
                    episodeNumber = 1,
                    title = "The Last Screening",
                    description = "A surprise downpour delays the harbor inspection and brings old memories back.",
                    durationLabel = "00:33",
                    durationSeconds = 33,
                    streamUrl = URL_BUNNY_TRAILER,
                    downloadUrl = URL_BUNNY_TRAILER,
                    introStartSec = 3,
                    introEndSec = 10,
                    outroStartSec = 26,
                    thumbnailResId = R.drawable.img_hero_kdrama_1798263809607
                ),
                Episode(
                    id = "ep_busan_2",
                    episodeNumber = 2,
                    title = "Lantern Pier",
                    description = "Rebuilding the waterfront theater starts with an unexpected collaboration.",
                    durationLabel = "00:15",
                    durationSeconds = 15,
                    streamUrl = URL_BUTTERFLY_MP4,
                    downloadUrl = URL_BUTTERFLY_MP4,
                    introStartSec = 2,
                    introEndSec = 6,
                    outroStartSec = 11,
                    thumbnailResId = R.drawable.img_hero_kdrama_1798263809607
                )
            )
        ),
        MediaTitle(
            id = "series_crimson_protocol",
            title = "Crimson Protocol",
            tagline = "Every clue leaves a trail of fire",
            description = "An elite cyber-forensics task force races against time to decode a series of high-stakes heists across Mumbai and London. Stream free in Hindi Dub & English.",
            category = ContentCategory.WEB_SERIES,
            genres = listOf("Action", "Mystery", "Thriller"),
            year = 2025,
            rating = "8.8",
            ageRating = "16+",
            isMature = true,
            posterResId = R.drawable.img_hero_kdrama_1798263809607,
            backdropResId = R.drawable.img_hero_movie_1798263809703,
            audioLanguages = listOf(AudioLanguage.HINDI_DUB, AudioLanguage.ENGLISH, AudioLanguage.DUAL_AUDIO),
            isTrending = false,
            studioOrCountry = "Mumbai • London",
            episodes = listOf(
                Episode(
                    id = "ep_crimson_1",
                    episodeNumber = 1,
                    title = "Firestarter",
                    description = "A midnight vault breach triggers an international pursuit.",
                    durationLabel = "00:15",
                    durationSeconds = 15,
                    streamUrl = URL_BEE_MP4,
                    downloadUrl = URL_BEE_MP4,
                    introStartSec = 2,
                    introEndSec = 6,
                    outroStartSec = 11,
                    thumbnailResId = R.drawable.img_hero_movie_1798263809703
                ),
                Episode(
                    id = "ep_crimson_2",
                    episodeNumber = 2,
                    title = "HLS Adaptive Stream",
                    description = "Multi-resolution HLS stream for smooth bitrate adaptation.",
                    durationLabel = "10:34",
                    durationSeconds = 634,
                    streamUrl = URL_MUX_HLS,
                    downloadUrl = URL_EXO_BUNNY,
                    introStartSec = 6,
                    introEndSec = 20,
                    outroStartSec = 590,
                    thumbnailResId = R.drawable.img_hero_kdrama_1798263809607
                )
            )
        ),
        MediaTitle(
            id = "movie_big_buck_bunny",
            title = "Forest Guardian: Bunny",
            tagline = "Big heart, bigger payback",
            description = "A gentle giant rabbit defends his peaceful woodland home from three mischievous forest bullies in this beloved open-source animated comedy. English & Hindi Dub.",
            category = ContentCategory.MOVIES,
            genres = listOf("Comedy", "Family", "Animation"),
            year = 2024,
            rating = "8.5",
            ageRating = "G",
            posterResId = R.drawable.img_hero_anime_1798263806796,
            backdropResId = R.drawable.img_hero_anime_1798263806796,
            audioLanguages = listOf(AudioLanguage.ENGLISH, AudioLanguage.HINDI_DUB),
            isTrending = false,
            studioOrCountry = "Blender Institute",
            episodes = listOf(
                Episode(
                    id = "ep_bunny_full",
                    episodeNumber = 1,
                    title = "Full Animated Feature",
                    description = "High-definition open cinema animation.",
                    durationLabel = "09:56",
                    durationSeconds = 596,
                    streamUrl = URL_BUNNY_FULL,
                    downloadUrl = URL_EXO_BUNNY,
                    introStartSec = 6,
                    introEndSec = 22,
                    outroStartSec = 560,
                    thumbnailResId = R.drawable.img_hero_anime_1798263806796
                )
            )
        )
    )
}
