package com.example.ui.screens

import android.text.format.Formatter
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.DownloadEntity
import com.example.model.DownloadStatus
import com.example.ui.CineVerseUiState
import com.example.ui.components.CategoryFilterChip
import com.example.ui.components.CineVerseTopBar
import com.example.ui.components.DrawableAsyncImage
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.NavySurfaceHighest
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletPrimary

@Composable
fun DownloadsScreen(
    uiState: CineVerseUiState,
    onSelectFilter: (String) -> Unit,
    onPlayOffline: (DownloadEntity) -> Unit,
    onDeleteDownload: (DownloadEntity) -> Unit,
    onBrowseCatalog: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val allDownloads = uiState.downloads
    val movieCount = remember(allDownloads) {
        allDownloads.count { it.categoryName.equals("Movies", ignoreCase = true) }
    }
    val seriesCount = remember(allDownloads) {
        allDownloads.count { !it.categoryName.equals("Movies", ignoreCase = true) }
    }

    val visibleDownloads = remember(allDownloads, uiState.downloadFilter) {
        when (uiState.downloadFilter) {
            "Movies" -> allDownloads.filter { it.categoryName.equals("Movies", ignoreCase = true) }
            "Series" -> allDownloads.filter { !it.categoryName.equals("Movies", ignoreCase = true) }
            else -> allDownloads
        }
    }

    val usedSizeFormatted = remember(uiState.usedStorageBytes) {
        Formatter.formatShortFileSize(context, uiState.usedStorageBytes)
    }
    val quotaBytes = 10L * 1024L * 1024L * 1024L // 10 GB virtual vault indicator
    val storageFraction = (uiState.usedStorageBytes.toFloat() / quotaBytes.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        CineVerseTopBar(
            onSearchClick = onOpenSearch,
            onNotificationsClick = onOpenNotifications,
            unreadCount = uiState.notifications.size
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Downloads",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Your downloaded movies, dramas & anime • Ad-Free",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = NavySurfaceElevated,
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Storage,
                                    contentDescription = null,
                                    tint = CyanAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Storage Used",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "$usedSizeFormatted / 10 GB Limit",
                                style = MaterialTheme.typography.labelLarge,
                                color = SkyAccent
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { if (uiState.usedStorageBytes == 0L) 0.02f else storageFraction.coerceAtLeast(0.04f) },
                            color = VioletPrimary,
                            trackColor = NavySurfaceHighest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val filters = listOf(
                        "All" to "All (${allDownloads.size})",
                        "Movies" to "Movies ($movieCount)",
                        "Series" to "Series ($seriesCount)"
                    )
                    items(filters) { (key, label) ->
                        CategoryFilterChip(
                            label = label,
                            selected = uiState.downloadFilter == key,
                            onClick = { onSelectFilter(key) },
                            modifier = Modifier.testTag("downloads_filter_${key.lowercase()}")
                        )
                    }
                }
            }

            if (visibleDownloads.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = NavySurfaceElevated,
                        border = BorderStroke(1.dp, NavyBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(VioletPrimary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.OfflinePin,
                                    contentDescription = null,
                                    tint = VioletPrimary,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "No Downloads Yet",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Open any Movie, Web Series, K-Drama, or Anime and tap Download to watch offline anytime without ads.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onBrowseCatalog,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                                modifier = Modifier.testTag("vault_browse_button")
                            ) {
                                Text("Browse Free Catalog")
                            }
                        }
                    }
                }
            } else {
                items(visibleDownloads, key = { it.episodeId }) { item ->
                    val posterUrl = uiState.catalog.firstOrNull { it.id == item.mediaId }?.posterUrl
                    DownloadItemCard(
                        item = item,
                        posterUrl = posterUrl,
                        onPlay = { onPlayOffline(item) },
                        onDelete = { onDeleteDownload(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadItemCard(
    item: DownloadEntity,
    posterUrl: String?,
    onPlay: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val isCompleted = item.status == DownloadStatus.COMPLETED.name
    val isDownloading = item.status == DownloadStatus.DOWNLOADING.name || item.status == DownloadStatus.QUEUED.name
    val sizeText = if (item.totalBytes > 0L) {
        Formatter.formatShortFileSize(context, item.totalBytes)
    } else {
        item.quality
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NavySurfaceElevated,
        border = BorderStroke(1.dp, NavyBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onPlay)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NavySurfaceHighest)
                ) {
                    DrawableAsyncImage(
                        resId = item.posterResId,
                        imageUrl = posterUrl,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.episodeTitle} • ${item.quality}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Offline Ready • $sizeText",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSuccess
                            )
                        } else if (isDownloading) {
                            Icon(
                                imageVector = Icons.Filled.DownloadDone,
                                contentDescription = null,
                                tint = CyanAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Downloading ${item.progress}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanAccent
                            )
                        } else {
                            Text(
                                text = item.status,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(VioletPrimary)
                        .clickable(onClick = onPlay),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Play ${item.title}",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_download_${item.episodeId}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete download",
                        tint = TextSecondary
                    )
                }
            }
            if (isDownloading) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (item.progress / 100f).coerceIn(0f, 1f) },
                    color = CyanAccent,
                    trackColor = NavySurfaceHighest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                )
            }
        }
    }
}
