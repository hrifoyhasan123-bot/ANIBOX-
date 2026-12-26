# ANIBOX

Ad-free, free Android streaming and offline cinema hub built with Kotlin, Jetpack Compose, Material 3, Media3 ExoPlayer, Room, DataStore, and WorkManager.

## Features
- **Categories & Audio Filters**: Movies, Web Series, Korean Drama (K-Drama), and Anime with Hindi Dub, English, Korean, Japanese, and Dual Audio filters.
- **Smart Video Player**: Portrait & Landscape modes, vertical Brightness/Volume touch gestures, double-tap `-10s / +10s`, Lock controls, Cast/External player chooser, Theater mode, Playback Speed, Quality selector (`Auto / 1080p / 720p / 480p`), Subtitles (`.srt` / `.vtt` import), and serial Episodes (`01, 02, 03...`).
- **Offline Downloads**: Save MP4 episodes locally for ad-free offline playback.
- **Remote Catalog Auto-Sync**: Connect any JSON catalog feed URL in **Settings → Auto-Sync Catalog Feed** to automatically fetch new titles on launch and every 12 hours in the background.

## Download APK via GitHub Actions
1. Push this repository to GitHub.
2. Open the **Actions** tab in your GitHub repository.
3. Click the latest **Build ANIBOX APK** workflow run.
4. Download **ANIBOX-debug-apk** from the **Artifacts** section, unzip it, and install `app-debug.apk` on your Android device.
