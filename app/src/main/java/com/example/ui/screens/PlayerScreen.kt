package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.net.Uri
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.local.DownloadEntity
import com.example.model.AudioLanguage
import com.example.model.DownloadStatus
import com.example.model.Episode
import com.example.model.MediaTitle
import com.example.ui.CineVerseUiState
import com.example.ui.components.DrawableAsyncImage
import com.example.ui.components.MediaPosterCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.NavySurfaceHighest
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletDeep
import com.example.ui.theme.VioletGlow
import com.example.ui.theme.VioletPrimary
import java.io.File
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class SmartSettingsTab(val label: String) {
    CONTROLS("Controls"),
    QUALITY("Quality"),
    CC("CC"),
    SPEED("Speed")
}

@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlayerScreen(
    media: MediaTitle,
    initialEpisodeId: String?,
    uiState: CineVerseUiState,
    getSavedPositionMs: suspend (String, String) -> Long,
    getOfflinePath: suspend (String) -> String?,
    onRecordProgress: (MediaTitle, Episode, Long, Long) -> Unit,
    onToggleMyList: (String) -> Unit,
    onDownloadEpisode: (MediaTitle, Episode) -> Unit,
    onUpdateSubtitleSize: (String) -> Unit,
    onSelectRelatedMedia: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    var currentEpisode by remember(media.id, initialEpisodeId) {
        mutableStateOf(
            media.episodes.firstOrNull { it.id == initialEpisodeId } ?: media.episodes.first()
        )
    }

    var isFullscreen by remember { mutableStateOf(false) }
    var isControlsLocked by remember { mutableStateOf(false) }
    var theaterMode by remember { mutableStateOf(false) }
    var autoRotate by remember { mutableStateOf(true) }

    var showSmartSettings by remember { mutableStateOf(false) }
    var smartTab by remember { mutableStateOf(SmartSettingsTab.CONTROLS) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }

    var selectedQuality by remember {
        mutableStateOf(if (uiState.settings.liteMode) "480p" else uiState.settings.defaultQuality)
    }
    var selectedSpeed by remember { mutableFloatStateOf(1.0f) }
    var selectedAudio by remember {
        mutableStateOf(
            media.audioLanguages.firstOrNull { it.label == uiState.settings.preferredLanguage }
                ?: media.audioLanguages.firstOrNull()
                ?: AudioLanguage.HINDI_DUB
        )
    }
    var selectedSubtitleLabel by remember { mutableStateOf("বাংলা") }
    var externalSubtitleUri by remember { mutableStateOf<Uri?>(null) }
    var activeServerIndex by remember { mutableIntStateOf(0) }
    val servers = remember { listOf("Server 1 • Direct MP4", "Server 2 • Adaptive HLS") }

    // Brightness & Sound states (0f..1f)
    var brightnessLevel by remember { mutableFloatStateOf(0.55f) }
    var volumeLevel by remember {
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        mutableFloatStateOf((curVol.toFloat() / maxVol.toFloat()).coerceIn(0f, 1f))
    }
    var showBrightnessHud by remember { mutableStateOf(false) }
    var showVolumeHud by remember { mutableStateOf(false) }
    var gestureBoxSize by remember { mutableStateOf(IntSize.Zero) }

    // Dropdown menu states for Resources section
    var audioMenuExpanded by remember { mutableStateOf(false) }
    var qualityMenuExpanded by remember { mutableStateOf(false) }
    var subtitleMenuExpanded by remember { mutableStateOf(false) }

    val sortedEpisodes = remember(media.episodes) {
        media.episodes.sortedBy { it.episodeNumber }
    }

    var showControls by remember { mutableStateOf(true) }
    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var playerError by remember { mutableStateOf<String?>(null) }
    var currentPosMs by remember { mutableLongStateOf(0L) }
    var totalDurationMs by remember { mutableLongStateOf(0L) }
    var isPlayingOffline by remember { mutableStateOf(false) }

    val exoPlayer = remember(context) {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(15_000)
            .setUserAgent("Mozilla/5.0 (Linux; Android 14) ANIBOX/1.0")
        val dataSourceFactory = DefaultDataSource.Factory(context, httpFactory)
        val renderersFactory = DefaultRenderersFactory(context)
            .setEnableDecoderFallback(true)
        ExoPlayer.Builder(context, renderersFactory)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build()
    }

    val subtitlePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            externalSubtitleUri = uri
            selectedSubtitleLabel = "External CC"
        }
    }

    fun applyBrightness(level: Float) {
        val clamped = level.coerceIn(0.05f, 1f)
        brightnessLevel = clamped
        activity?.window?.let { window ->
            val lp = window.attributes
            lp.screenBrightness = clamped
            window.attributes = lp
        }
    }

    fun applyVolume(level: Float) {
        val clamped = level.coerceIn(0f, 1f)
        volumeLevel = clamped
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (clamped * maxVol).roundToInt().coerceIn(0, maxVol)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
    }

    // Back handler exits fullscreen first, then navigates back
    BackHandler {
        if (isFullscreen) {
            isFullscreen = false
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            onRecordProgress(media, currentEpisode, exoPlayer.currentPosition, exoPlayer.duration)
            onBack()
        }
    }

    // Apply orientation when autoRotate or isFullscreen changes
    LaunchedEffect(isFullscreen, autoRotate) {
        activity?.requestedOrientation = when {
            isFullscreen -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            autoRotate -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            else -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    // Apply quality, audio, and subtitle parameters
    LaunchedEffect(selectedQuality, selectedAudio, selectedSubtitleLabel) {
        val builder = exoPlayer.trackSelectionParameters.buildUpon()
        when (selectedQuality) {
            "480p" -> builder.setMaxVideoSize(854, 480)
            "720p" -> builder.setMaxVideoSize(1280, 720)
            "1080p" -> builder.setMaxVideoSize(1920, 1080)
            else -> builder.clearVideoSizeConstraints()
        }
        builder.setPreferredAudioLanguage(selectedAudio.isoCode.substringBefore(","))
        if (selectedSubtitleLabel == "Off") {
            builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
        } else {
            builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
        }
        exoPlayer.trackSelectionParameters = builder.build()
    }

    LaunchedEffect(selectedSpeed) {
        exoPlayer.setPlaybackSpeed(selectedSpeed)
    }

    // Load media item whenever episode, server, or external subtitle changes
    LaunchedEffect(currentEpisode.id, activeServerIndex, externalSubtitleUri) {
        playerError = null
        isBuffering = true
        val offlinePath = getOfflinePath(currentEpisode.id)
        val uriToPlay = if (offlinePath != null) {
            isPlayingOffline = true
            Uri.fromFile(File(offlinePath))
        } else {
            isPlayingOffline = false
            val url = if (activeServerIndex == 1 && currentEpisode.downloadUrl.isNotBlank()) {
                currentEpisode.downloadUrl
            } else {
                currentEpisode.streamUrl
            }
            Uri.parse(url)
        }

        val itemBuilder = MediaItem.Builder().setUri(uriToPlay)
        if (externalSubtitleUri != null) {
            val mime = if (externalSubtitleUri.toString().endsWith(".vtt", true)) {
                MimeTypes.TEXT_VTT
            } else {
                MimeTypes.APPLICATION_SUBRIP
            }
            val subConfig = MediaItem.SubtitleConfiguration.Builder(externalSubtitleUri!!)
                .setMimeType(mime)
                .setLanguage("bn")
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build()
            itemBuilder.setSubtitleConfigurations(listOf(subConfig))
        }

        val resumePos = getSavedPositionMs(media.id, currentEpisode.id)
        exoPlayer.setMediaItem(itemBuilder.build())
        exoPlayer.prepare()
        if (resumePos > 3_000L) {
            exoPlayer.seekTo(resumePos)
        }
        exoPlayer.playWhenReady = true
    }

    DisposableEffect(exoPlayer, currentEpisode.id, uiState.settings.autoPlayNext) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_ENDED && uiState.settings.autoPlayNext) {
                    val idx = sortedEpisodes.indexOfFirst { it.id == currentEpisode.id }
                    if (idx >= 0 && idx + 1 < sortedEpisodes.size) {
                        currentEpisode = sortedEpisodes[idx + 1]
                    }
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                playerError = error.localizedMessage ?: "Unable to stream video right now."
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    LaunchedEffect(exoPlayer, currentEpisode.id) {
        var tick = 0
        while (true) {
            currentPosMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            totalDurationMs = exoPlayer.duration.coerceAtLeast(0L)
            tick++
            if (tick % 10 == 0 && totalDurationMs > 0L) {
                onRecordProgress(media, currentEpisode, currentPosMs, totalDurationMs)
            }
            delay(500L)
        }
    }

    LaunchedEffect(showControls, isPlaying) {
        if (showControls && isPlaying) {
            delay(4000L)
            showControls = false
        }
    }

    LaunchedEffect(showBrightnessHud) {
        if (showBrightnessHud) {
            delay(1500L)
            showBrightnessHud = false
        }
    }

    LaunchedEffect(showVolumeHud) {
        if (showVolumeHud) {
            delay(1500L)
            showVolumeHud = false
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            activity?.window?.let { window ->
                val lp = window.attributes
                lp.screenBrightness = -1f
                window.attributes = lp
            }
            scope.launch {
                onRecordProgress(media, currentEpisode, exoPlayer.currentPosition, exoPlayer.duration)
            }
            exoPlayer.release()
        }
    }

    val currentDownload: DownloadEntity? = remember(uiState.downloads, currentEpisode.id) {
        uiState.downloads.firstOrNull { it.episodeId == currentEpisode.id }
    }
    val isSavedInVault = currentDownload?.status == DownloadStatus.COMPLETED.name
    val isInMyList = media.id in uiState.myListIds
    val relatedTitles = remember(uiState.catalog, media.id) {
        uiState.catalog.filter { it.id != media.id }.sortedByDescending { it.category == media.category }
    }

    val currentEpisodeIdx = sortedEpisodes.indexOfFirst { it.id == currentEpisode.id }
    val nextEpisode = if (currentEpisodeIdx >= 0 && currentEpisodeIdx + 1 < sortedEpisodes.size) {
        sortedEpisodes[currentEpisodeIdx + 1]
    } else null

    val currentSec = (currentPosMs / 1000L).toInt()
    val showSkipIntro = currentEpisode.introEndSec > currentEpisode.introStartSec &&
        currentSec in currentEpisode.introStartSec..currentEpisode.introEndSec
    val showSkipOutro = currentEpisode.outroStartSec > 0 &&
        currentSec >= currentEpisode.outroStartSec &&
        nextEpisode != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .let { if (!isFullscreen) it.navigationBarsPadding() else it }
    ) {
        // Portrait Top Header Bar (matches screenshot: ANIBOX logo + Cast, Lock, Smart Settings)
        if (!isFullscreen) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        onRecordProgress(media, currentEpisode, exoPlayer.currentPosition, exoPlayer.duration)
                        onBack()
                    },
                    modifier = Modifier.testTag("player_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color(0xFF0F1523))
                ) {
                    DrawableAsyncImage(
                        resId = R.drawable.img_anibox_mark,
                        contentDescription = "ANIBOX logo",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ANI",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary
                    )
                    Text(
                        text = "BOX",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = VioletGlow
                    )
                }
                IconButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(Uri.parse(currentEpisode.streamUrl), "video/*")
                        }
                        context.startActivity(Intent.createChooser(intent, "Cast / Open Video With"))
                    },
                    modifier = Modifier.testTag("player_cast_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Cast,
                        contentDescription = "Cast or open in external player",
                        tint = TextPrimary
                    )
                }
                IconButton(
                    onClick = {
                        isControlsLocked = !isControlsLocked
                        if (isControlsLocked) showControls = false
                    },
                    modifier = Modifier.testTag("player_lock_button")
                ) {
                    Icon(
                        imageVector = if (isControlsLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                        contentDescription = if (isControlsLocked) "Unlock controls" else "Lock controls",
                        tint = if (isControlsLocked) VioletGlow else TextPrimary
                    )
                }
                IconButton(
                    onClick = { showSmartSettings = true },
                    modifier = Modifier.testTag("player_smart_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = "Smart Player Settings",
                        tint = TextPrimary
                    )
                }
            }
        }

        // Video Viewport with Gesture Control (No Arrows, No Text) + Left/Right Vertical Sliders
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .let {
                    if (isFullscreen) it.fillMaxSize()
                    else it.aspectRatio(if (theaterMode) 16f / 10.5f else 16f / 9.2f)
                }
                .background(Color.Black)
                .onSizeChanged { gestureBoxSize = it }
                .pointerInput(isControlsLocked) {
                    detectTapGestures(
                        onTap = {
                            if (!isControlsLocked) {
                                showControls = !showControls
                            } else {
                                showControls = !showControls
                            }
                        },
                        onDoubleTap = { offset ->
                            if (!isControlsLocked && gestureBoxSize.width > 0) {
                                if (offset.x < gestureBoxSize.width / 2f) {
                                    exoPlayer.seekTo((exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L))
                                } else {
                                    val maxDur = exoPlayer.duration.takeIf { it > 0 } ?: Long.MAX_VALUE
                                    exoPlayer.seekTo((exoPlayer.currentPosition + 10_000L).coerceAtMost(maxDur))
                                }
                            }
                        }
                    )
                }
                .pointerInput(isControlsLocked) {
                    detectVerticalDragGestures { change, dragAmount ->
                        if (isControlsLocked || gestureBoxSize.width <= 0 || gestureBoxSize.height <= 0) {
                            return@detectVerticalDragGestures
                        }
                        change.consume()
                        val delta = -dragAmount / gestureBoxSize.height.toFloat() * 1.4f
                        if (change.position.x < gestureBoxSize.width / 2f) {
                            applyBrightness(brightnessLevel + delta)
                            showBrightnessHud = true
                        } else {
                            applyVolume(volumeLevel + delta)
                            showVolumeHud = true
                        }
                    }
                }
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        resizeMode = if (theaterMode) {
                            AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        } else {
                            AspectRatioFrameLayout.RESIZE_MODE_FIT
                        }
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        player = exoPlayer
                    }
                },
                update = { view ->
                    if (view.player !== exoPlayer) {
                        view.player = exoPlayer
                    }
                    view.resizeMode = if (theaterMode) {
                        AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    } else {
                        AspectRatioFrameLayout.RESIZE_MODE_FIT
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            if (isBuffering && playerError == null) {
                CircularProgressIndicator(
                    color = VioletGlow,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            if (playerError != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianBg.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Stream Unavailable",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = playerError ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                playerError = null
                                exoPlayer.prepare()
                                exoPlayer.play()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
                        ) {
                            Text("Retry")
                        }
                    }
                }
            }

            // Locked State floating unlock pill
            if (isControlsLocked && showControls) {
                Button(
                    onClick = { isControlsLocked = false },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianBg.copy(alpha = 0.85f)),
                    border = BorderStroke(1.dp, VioletGlow),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .testTag("unlock_controls_button")
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = VioletGlow)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tap to Unlock", color = TextPrimary)
                }
            }

            // Skip Intro / Next Episode floating pill
            if (!isControlsLocked && (showSkipIntro || showSkipOutro)) {
                Button(
                    onClick = {
                        if (showSkipIntro) {
                            exoPlayer.seekTo(currentEpisode.introEndSec * 1000L)
                        } else if (nextEpisode != null) {
                            currentEpisode = nextEpisode
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ObsidianBg.copy(alpha = 0.85f),
                        contentColor = TextPrimary
                    ),
                    border = BorderStroke(1.dp, VioletGlow),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 56.dp, bottom = 52.dp)
                        .testTag("skip_intro_outro_button")
                ) {
                    Icon(Icons.Filled.SkipNext, contentDescription = null, tint = VioletGlow)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (showSkipIntro) "Skip Intro" else "Next Episode")
                }
            }

            // Left Vertical Brightness Slider Pill (shown on controls or brightness gesture)
            androidx.compose.animation.AnimatedVisibility(
                visible = !isControlsLocked && (showControls || showBrightnessHud),
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 12.dp)
            ) {
                VerticalHudPill(
                    icon = Icons.Filled.WbSunny,
                    iconTint = AmberGold,
                    value = brightnessLevel,
                    onValueChange = { applyBrightness(it) }
                )
            }

            // Right Vertical Volume Slider Pill (shown on controls or volume gesture)
            androidx.compose.animation.AnimatedVisibility(
                visible = !isControlsLocked && (showControls || showVolumeHud),
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp)
            ) {
                VerticalHudPill(
                    icon = Icons.Filled.VolumeUp,
                    iconTint = TextPrimary,
                    value = volumeLevel,
                    onValueChange = { applyVolume(it) }
                )
            }

            // Full Player Controls Overlay
            androidx.compose.animation.AnimatedVisibility(
                visible = !isControlsLocked && showControls,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBg.copy(alpha = if (isFullscreen) 0.65f else 0.2f),
                                    Color.Transparent,
                                    ObsidianBg.copy(alpha = 0.85f)
                                )
                            )
                        )
                ) {
                    // Landscape Mode top bar inside overlay
                    if (isFullscreen) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(ObsidianBg.copy(alpha = 0.65f))
                                    .clickable {
                                        isFullscreen = false
                                        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Exit landscape",
                                    tint = TextPrimary
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(Uri.parse(currentEpisode.streamUrl), "video/*")
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Cast / Open Video With"))
                                    }
                                ) {
                                    Icon(Icons.Filled.Cast, contentDescription = "Cast", tint = TextPrimary)
                                }
                                IconButton(onClick = {
                                    isControlsLocked = true
                                    showControls = false
                                }) {
                                    Icon(Icons.Filled.LockOpen, contentDescription = "Lock controls", tint = TextPrimary)
                                }
                                IconButton(onClick = { showSmartSettings = true }) {
                                    Icon(Icons.Filled.Tune, contentDescription = "Smart Player Settings", tint = TextPrimary)
                                }
                            }
                        }
                    }

                    // Center -10s / Play-Pause / +10s
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(26.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ObsidianBg.copy(alpha = 0.55f))
                                .clickable {
                                    exoPlayer.seekTo((exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L))
                                }
                                .testTag("player_rewind_10"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Replay10,
                                contentDescription = "Rewind 10 seconds",
                                tint = TextPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(ObsidianBg.copy(alpha = 0.72f))
                                .clickable {
                                    if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                }
                                .testTag("player_play_pause_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = TextPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ObsidianBg.copy(alpha = 0.55f))
                                .clickable {
                                    val maxDur = exoPlayer.duration.takeIf { it > 0 } ?: Long.MAX_VALUE
                                    exoPlayer.seekTo((exoPlayer.currentPosition + 10_000L).coerceAtMost(maxDur))
                                }
                                .testTag("player_forward_10"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Forward10,
                                contentDescription = "Forward 10 seconds",
                                tint = TextPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    // Bottom Scrubber + Timestamp + CC / Theater / Fullscreen
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        val sliderMax = totalDurationMs.coerceAtLeast(1L).toFloat()
                        Slider(
                            value = currentPosMs.coerceIn(0L, totalDurationMs.coerceAtLeast(1L)).toFloat(),
                            onValueChange = { currentPosMs = it.toLong() },
                            onValueChangeFinished = { exoPlayer.seekTo(currentPosMs) },
                            valueRange = 0f..sliderMax,
                            colors = SliderDefaults.colors(
                                thumbColor = TextPrimary,
                                activeTrackColor = VioletPrimary,
                                inactiveTrackColor = TextPrimary.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(22.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${formatDuration(currentPosMs)} / ${formatDuration(totalDurationMs)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        smartTab = SmartSettingsTab.CC
                                        showSmartSettings = true
                                    },
                                    modifier = Modifier.testTag("player_cc_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ClosedCaption,
                                        contentDescription = "Subtitles",
                                        tint = if (selectedSubtitleLabel != "Off") VioletGlow else TextPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { theaterMode = !theaterMode },
                                    modifier = Modifier.testTag("player_theater_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Theaters,
                                        contentDescription = "Theater mode",
                                        tint = if (theaterMode) CyanAccent else TextPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { isFullscreen = !isFullscreen },
                                    modifier = Modifier.testTag("player_fullscreen_button")
                                ) {
                                    Icon(
                                        imageVector = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                        contentDescription = if (isFullscreen) "Exit fullscreen" else "Fullscreen",
                                        tint = TextPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Portrait Mode Details, Action Pills, Resources & More Like This
        if (!isFullscreen) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Title + Purple Left Accent + Info >
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(38.dp)
                                .clip(RoundedCornerShape(50))
                                .background(VioletPrimary)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = media.title,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${media.category.label} • ${media.genres.take(2).joinToString(" • ")} • ${media.episodeCountLabel}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showInfoSheet = true }
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                                .testTag("player_info_button")
                        ) {
                            Text(
                                text = "Info",
                                style = MaterialTheme.typography.labelLarge,
                                color = VioletGlow
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "View info",
                                tint = VioletGlow,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // 4 Pill Action Buttons: Wishlist, Share, Download, Server
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ActionPillChip(
                            icon = if (isInMyList) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            label = if (isInMyList) "Saved" else "Wishlist",
                            filled = false,
                            activeBorder = isInMyList,
                            onClick = { onToggleMyList(media.id) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("player_wishlist_button")
                        )
                        ActionPillChip(
                            icon = Icons.Filled.Share,
                            label = "Share",
                            filled = false,
                            activeBorder = false,
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Watch ${media.title} (${media.audioBadge}) ad-free on ANIBOX!"
                                    )
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share ${media.title}"))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("player_share_button")
                        )
                        val downloadLabel = when (currentDownload?.status) {
                            DownloadStatus.COMPLETED.name -> "Downloaded"
                            DownloadStatus.DOWNLOADING.name, DownloadStatus.QUEUED.name -> "${currentDownload.progress}%"
                            else -> "Download"
                        }
                        ActionPillChip(
                            icon = if (isSavedInVault) Icons.Filled.Check else Icons.Filled.Download,
                            label = downloadLabel,
                            filled = isSavedInVault,
                            activeBorder = isSavedInVault,
                            onClick = { onDownloadEpisode(media, currentEpisode) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("player_download_button")
                        )
                        ActionPillChip(
                            icon = Icons.Filled.Refresh,
                            label = "Server",
                            filled = false,
                            activeBorder = false,
                            onClick = {
                                activeServerIndex = (activeServerIndex + 1) % servers.size
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("player_server_button")
                        )
                    }
                }

                // Resources Section (Audio dropdown, Quality dropdown, CC dropdown)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Resources",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = servers[activeServerIndex],
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SkyAccent
                                )
                            }
                            IconButton(
                                onClick = { showHelpDialog = true },
                                modifier = Modifier.testTag("resources_help_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.HelpOutline,
                                    contentDescription = "Playback help",
                                    tint = VioletGlow,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Audio Track Dropdown
                            Box(modifier = Modifier.weight(1f)) {
                                ResourceDropdownButton(
                                    icon = Icons.Filled.VolumeUp,
                                    label = selectedAudio.label,
                                    onClick = { audioMenuExpanded = true },
                                    modifier = Modifier.testTag("resource_audio_dropdown")
                                )
                                DropdownMenu(
                                    expanded = audioMenuExpanded,
                                    onDismissRequest = { audioMenuExpanded = false },
                                    containerColor = NavySurfaceHighest
                                ) {
                                    media.audioLanguages.forEach { lang ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = lang.label,
                                                    color = if (lang == selectedAudio) VioletGlow else TextPrimary
                                                )
                                            },
                                            onClick = {
                                                selectedAudio = lang
                                                audioMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Quality & Format Dropdown
                            Box(modifier = Modifier.weight(1f)) {
                                ResourceDropdownButton(
                                    icon = Icons.Filled.Hd,
                                    label = "$selectedQuality • MP4",
                                    onClick = { qualityMenuExpanded = true },
                                    modifier = Modifier.testTag("resource_quality_dropdown")
                                )
                                DropdownMenu(
                                    expanded = qualityMenuExpanded,
                                    onDismissRequest = { qualityMenuExpanded = false },
                                    containerColor = NavySurfaceHighest
                                ) {
                                    listOf("Auto", "1080p", "720p", "480p").forEach { q ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = "$q • MP4",
                                                    color = if (q == selectedQuality) VioletGlow else TextPrimary
                                                )
                                            },
                                            onClick = {
                                                selectedQuality = q
                                                qualityMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Subtitle Selector Dropdown
                        Box(modifier = Modifier.fillMaxWidth()) {
                            ResourceDropdownButton(
                                icon = Icons.Filled.ClosedCaption,
                                label = "CC: $selectedSubtitleLabel",
                                onClick = { subtitleMenuExpanded = true },
                                modifier = Modifier.testTag("resource_subtitle_dropdown")
                            )
                            DropdownMenu(
                                expanded = subtitleMenuExpanded,
                                onDismissRequest = { subtitleMenuExpanded = false },
                                containerColor = NavySurfaceHighest
                            ) {
                                listOf("বাংলা", "English", "Hindi", "Off").forEach { sub ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "CC: $sub",
                                                color = if (sub == selectedSubtitleLabel) VioletGlow else TextPrimary
                                            )
                                        },
                                        onClick = {
                                            selectedSubtitleLabel = sub
                                            subtitleMenuExpanded = false
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("Import External .SRT / .VTT…", color = CyanAccent) },
                                    onClick = {
                                        subtitleMenuExpanded = false
                                        subtitlePicker.launch(arrayOf("text/vtt", "application/x-subrip", "text/plain", "*/*"))
                                    }
                                )
                            }
                        }
                    }
                }

                // Serial Episodes List (Ep 1, Ep 2, Ep 3...)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Episodes (${sortedEpisodes.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = VioletDeep.copy(alpha = 0.45f)
                            ) {
                                Text(
                                    text = "Ep ${currentEpisode.episodeNumber} of ${sortedEpisodes.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SkyAccent,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (nextEpisode != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = VioletPrimary.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, VioletPrimary),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { currentEpisode = nextEpisode }
                                    .testTag("next_episode_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Next: Ep ${nextEpisode.episodeNumber}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = VioletGlow
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.SkipNext,
                                        contentDescription = "Play next episode",
                                        tint = VioletGlow,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                items(sortedEpisodes, key = { it.id }) { ep ->
                    val isPlayingEp = ep.id == currentEpisode.id
                    val isUpNext = nextEpisode?.id == ep.id
                    val epDownload = uiState.downloads.firstOrNull { it.episodeId == ep.id }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isPlayingEp) VioletDeep.copy(alpha = 0.30f) else NavySurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            when {
                                isPlayingEp -> VioletPrimary
                                isUpNext -> CyanAccent.copy(alpha = 0.6f)
                                else -> NavyBorder
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { currentEpisode = ep }
                            .testTag("episode_item_${ep.episodeNumber}")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(30.dp)
                                    .height(30.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isPlayingEp -> VioletPrimary
                                            isUpNext -> CyanAccent.copy(alpha = 0.22f)
                                            else -> NavySurfaceHighest
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ep.episodeNumber.toString().padStart(2, '0'),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isPlayingEp) TextPrimary else if (isUpNext) CyanAccent else TextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .width(88.dp)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(NavySurfaceHighest)
                            ) {
                                DrawableAsyncImage(
                                    resId = ep.thumbnailResId,
                                    imageUrl = ep.thumbnailUrl ?: media.backdropUrl ?: media.posterUrl,
                                    contentDescription = ep.title,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Episode ${ep.episodeNumber}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (isPlayingEp) VioletGlow else SkyAccent
                                    )
                                    if (isPlayingEp || isUpNext) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = if (isPlayingEp) VioletPrimary.copy(alpha = 0.35f) else CyanAccent.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = if (isPlayingEp) "Playing" else "Up Next",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isPlayingEp) TextPrimary else CyanAccent,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = ep.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${ep.durationLabel} • ${media.audioBadge}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                            IconButton(onClick = { onDownloadEpisode(media, ep) }) {
                                Icon(
                                    imageVector = if (epDownload?.status == DownloadStatus.COMPLETED.name)
                                        Icons.Filled.Check else Icons.Filled.Download,
                                    contentDescription = "Download episode ${ep.episodeNumber}",
                                    tint = if (epDownload?.status == DownloadStatus.COMPLETED.name)
                                        EmeraldSuccess else TextSecondary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isPlayingEp) CyanAccent else VioletPrimary)
                                    .clickable { currentEpisode = ep },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Play episode ${ep.episodeNumber}",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // More Like This section below serial episodes
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "More Like This",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(relatedTitles, key = { it.id }) { related ->
                            MediaPosterCard(
                                media = related,
                                onClick = { onSelectRelatedMedia(related.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Smart Player Settings Bottom Sheet (matching screenshot panel!)
    if (showSmartSettings) {
        ModalBottomSheet(
            onDismissRequest = { showSmartSettings = false },
            containerColor = NavySurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Tune, contentDescription = null, tint = TextPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Smart Player Settings",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                    IconButton(onClick = { showSmartSettings = false }) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                // 4 Pill Tabs: Controls, Quality, CC, Speed
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SmartSettingsTab.entries.forEach { tab ->
                        val active = smartTab == tab
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) VioletPrimary else NavySurfaceElevated,
                            border = BorderStroke(1.dp, if (active) VioletGlow else NavyBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { smartTab = tab }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) TextPrimary else TextSecondary
                                )
                            }
                        }
                    }
                }

                when (smartTab) {
                    SmartSettingsTab.CONTROLS -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Left Column: Brightness & Sound Sliders
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.WbSunny,
                                            contentDescription = null,
                                            tint = AmberGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Brightness", style = MaterialTheme.typography.labelLarge)
                                    }
                                    Text(
                                        text = "${(brightnessLevel * 100).roundToInt()}%",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AmberGold
                                    )
                                }
                                Slider(
                                    value = brightnessLevel,
                                    onValueChange = { applyBrightness(it) },
                                    colors = SliderDefaults.colors(
                                        thumbColor = TextPrimary,
                                        activeTrackColor = VioletPrimary,
                                        inactiveTrackColor = NavySurfaceHighest
                                    )
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.VolumeUp,
                                            contentDescription = null,
                                            tint = TextPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Sound", style = MaterialTheme.typography.labelLarge)
                                    }
                                    Text(
                                        text = "${(volumeLevel * 100).roundToInt()}%",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AmberGold
                                    )
                                }
                                Slider(
                                    value = volumeLevel,
                                    onValueChange = { applyVolume(it) },
                                    colors = SliderDefaults.colors(
                                        thumbColor = TextPrimary,
                                        activeTrackColor = VioletPrimary,
                                        inactiveTrackColor = NavySurfaceHighest
                                    )
                                )
                            }

                            // Right Column: Subtitles, Subtitle Style, Auto Rotate, Theater Mode
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SmartQuickButton(
                                    icon = Icons.Filled.Settings,
                                    label = "Subtitles",
                                    onClick = { smartTab = SmartSettingsTab.CC }
                                )
                                SmartQuickButton(
                                    icon = Icons.Filled.ClosedCaption,
                                    label = "Style: ${uiState.settings.subtitleSize}",
                                    onClick = {
                                        val next = when (uiState.settings.subtitleSize) {
                                            "Small" -> "Medium"
                                            "Medium" -> "Large"
                                            else -> "Small"
                                        }
                                        onUpdateSubtitleSize(next)
                                    }
                                )
                                SmartToggleRow(
                                    icon = Icons.Filled.ScreenRotation,
                                    label = "Auto Rotate",
                                    checked = autoRotate,
                                    onCheckedChange = { autoRotate = it }
                                )
                                SmartToggleRow(
                                    icon = Icons.Filled.Theaters,
                                    label = "Theater Mode",
                                    checked = theaterMode,
                                    onCheckedChange = { theaterMode = it }
                                )
                            }
                        }
                    }

                    SmartSettingsTab.QUALITY -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Auto", "1080p", "720p", "480p").forEach { q ->
                                SheetOptionRow(
                                    label = "$q • MP4 / HLS",
                                    selected = selectedQuality == q,
                                    onClick = {
                                        selectedQuality = q
                                        showSmartSettings = false
                                    }
                                )
                            }
                        }
                    }

                    SmartSettingsTab.CC -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("বাংলা", "English", "Hindi", "Off").forEach { sub ->
                                SheetOptionRow(
                                    label = "CC: $sub",
                                    selected = selectedSubtitleLabel == sub,
                                    onClick = {
                                        selectedSubtitleLabel = sub
                                        showSmartSettings = false
                                    }
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    subtitlePicker.launch(arrayOf("text/vtt", "application/x-subrip", "text/plain", "*/*"))
                                },
                                border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.UploadFile, contentDescription = null, tint = CyanAccent)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Import External .SRT / .VTT", color = CyanAccent)
                            }
                        }
                    }

                    SmartSettingsTab.SPEED -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
                                SheetOptionRow(
                                    label = "${speed}x",
                                    selected = selectedSpeed == speed,
                                    onClick = {
                                        selectedSpeed = speed
                                        showSmartSettings = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Info > Bottom Sheet (Synopsis, Genres & Audio Languages)
    if (showInfoSheet) {
        ModalBottomSheet(
            onDismissRequest = { showInfoSheet = false },
            containerColor = NavySurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(media.title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(
                    "${media.year} • ${media.category.label} • ${media.rating}/10 (${media.ageRating})",
                    style = MaterialTheme.typography.labelLarge,
                    color = SkyAccent
                )
                Text(media.description, style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    media.audioLanguages.forEach { lang ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VioletDeep.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = lang.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = SkyAccent,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = NavySurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Smart Player Tips") },
            text = {
                Text(
                    "• Swipe up/down on the left side of the video for Brightness.\n" +
                        "• Swipe up/down on the right side for Volume.\n" +
                        "• Double-tap left or right to seek -10s / +10s.\n" +
                        "• Tap Download to save the episode for offline ad-free playback."
                )
            },
            confirmButton = {
                Button(
                    onClick = { showHelpDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
                ) {
                    Text("Got it")
                }
            }
        )
    }
}

@Composable
private fun VerticalHudPill(
    icon: ImageVector,
    iconTint: Color,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = ObsidianBg.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, NavyBorder),
        modifier = Modifier.width(34.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height(86.dp)
                    .clip(RoundedCornerShape(50))
                    .background(NavySurfaceHighest)
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { change, dragAmount ->
                            change.consume()
                            val delta = -dragAmount / 86.dp.toPx()
                            onValueChange((value + delta).coerceIn(0f, 1f))
                        }
                    }
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .fillMaxHeight(value.coerceIn(0.05f, 1f))
                        .clip(RoundedCornerShape(50))
                        .background(VioletPrimary)
                )
            }
        }
    }
}

@Composable
private fun ActionPillChip(
    icon: ImageVector,
    label: String,
    filled: Boolean,
    activeBorder: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (filled) TextPrimary else NavySurfaceElevated,
        border = BorderStroke(
            width = 1.dp,
            color = when {
                filled -> TextPrimary
                activeBorder -> VioletGlow
                else -> NavyBorder
            }
        ),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (filled) ObsidianBg else TextPrimary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (filled) ObsidianBg else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ResourceDropdownButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = NavySurfaceElevated,
        border = BorderStroke(1.dp, NavyBorder),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SkyAccent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SmartQuickButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = NavySurfaceElevated,
        border = BorderStroke(1.dp, NavyBorder),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = SkyAccent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SmartToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = NavySurfaceElevated,
        border = BorderStroke(1.dp, NavyBorder),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = VioletGlow, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = TextPrimary,
                    checkedTrackColor = VioletPrimary,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = NavySurfaceHighest
                )
            )
        }
    }
}

@Composable
private fun SheetOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) VioletDeep.copy(alpha = 0.45f) else NavySurfaceElevated,
        border = BorderStroke(1.dp, if (selected) VioletPrimary else NavyBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            if (selected) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = VioletGlow)
            }
        }
    }
}

private fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSec = ms / 1000L
    val hours = totalSec / 3600L
    val minutes = (totalSec % 3600L) / 60L
    val seconds = totalSec % 60L
    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}
