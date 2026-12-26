package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.WatchHistoryEntity
import com.example.model.AudioLanguage
import com.example.model.ContentCategory
import com.example.model.MediaTitle
import com.example.ui.CineVerseUiState
import com.example.ui.components.CategoryFilterChip
import com.example.ui.components.CineVerseTopBar
import com.example.ui.components.DrawableAsyncImage
import com.example.ui.components.MediaPosterCard
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.NavySurfaceHighest
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletDeep
import com.example.ui.theme.VioletGlow
import com.example.ui.theme.VioletPrimary

@Composable
fun HomeScreen(
    uiState: CineVerseUiState,
    onPlayMedia: (String, String?) -> Unit,
    onToggleMyList: (String) -> Unit,
    onSelectCategory: (ContentCategory) -> Unit,
    onSelectAudio: (AudioLanguage) -> Unit,
    onNavigateToExplore: (ContentCategory) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredCatalog = remember(
        uiState.catalog,
        uiState.selectedHomeCategory,
        uiState.selectedHomeAudio
    ) {
        uiState.catalog.filter { media ->
            val catMatch = uiState.selectedHomeCategory == ContentCategory.ALL ||
                media.category == uiState.selectedHomeCategory
            val audioMatch = uiState.selectedHomeAudio == AudioLanguage.ALL ||
                media.audioLanguages.contains(uiState.selectedHomeAudio) ||
                (uiState.selectedHomeAudio == AudioLanguage.HINDI_DUB &&
                    media.audioLanguages.contains(AudioLanguage.DUAL_AUDIO))
            catMatch && audioMatch
        }
    }

    val hindiDubTitles = remember(uiState.catalog) {
        uiState.catalog.filter {
            it.audioLanguages.contains(AudioLanguage.HINDI_DUB) ||
                it.audioLanguages.contains(AudioLanguage.DUAL_AUDIO)
        }
    }

    val animeTitles = remember(uiState.catalog) {
        uiState.catalog.filter { it.category == ContentCategory.ANIME }
    }

    val kDramaTitles = remember(uiState.catalog) {
        uiState.catalog.filter { it.category == ContentCategory.K_DRAMA }
    }

    val moviesAndSeries = remember(uiState.catalog) {
        uiState.catalog.filter {
            it.category == ContentCategory.MOVIES || it.category == ContentCategory.WEB_SERIES
        }
    }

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
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Featured Hero Carousel
            if (uiState.featuredTitles.isNotEmpty()) {
                item {
                    HeroCarouselSection(
                        featured = uiState.featuredTitles,
                        myListIds = uiState.myListIds,
                        onPlay = { onPlayMedia(it.id, null) },
                        onToggleMyList = { onToggleMyList(it.id) }
                    )
                }
            }

            // Category + Audio Language quick filters
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(ContentCategory.entries) { category ->
                            CategoryFilterChip(
                                label = category.label,
                                selected = uiState.selectedHomeCategory == category,
                                onClick = { onSelectCategory(category) },
                                modifier = Modifier.testTag("home_cat_${category.name.lowercase()}")
                            )
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(end = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Translate,
                                    contentDescription = null,
                                    tint = CyanAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Audio:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                        val audioChoices = listOf(
                            AudioLanguage.ALL,
                            AudioLanguage.HINDI_DUB,
                            AudioLanguage.ENGLISH,
                            AudioLanguage.KOREAN,
                            AudioLanguage.JAPANESE
                        )
                        items(audioChoices) { audio ->
                            CategoryFilterChip(
                                label = audio.label,
                                selected = uiState.selectedHomeAudio == audio,
                                onClick = { onSelectAudio(audio) },
                                modifier = Modifier.testTag("home_audio_${audio.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Filtered Quick Picks when user selects a specific category or audio filter
            if (uiState.selectedHomeCategory != ContentCategory.ALL ||
                uiState.selectedHomeAudio != AudioLanguage.ALL
            ) {
                item {
                    SectionHeader(
                        title = "${uiState.selectedHomeCategory.label} • ${uiState.selectedHomeAudio.label}",
                        onSeeAll = { onNavigateToExplore(uiState.selectedHomeCategory) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (filteredCatalog.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = NavySurfaceElevated,
                            border = BorderStroke(1.dp, NavyBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = "No titles match this filter yet. Try switching audio to All Audio or add your own stream link.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredCatalog, key = { it.id }) { media ->
                                MediaPosterCard(
                                    media = media,
                                    onClick = { onPlayMedia(media.id, null) }
                                )
                            }
                        }
                    }
                }
            }

            // Continue Watching rail from Room
            if (uiState.watchHistory.isNotEmpty()) {
                item {
                    ContinueWatchingSection(
                        history = uiState.watchHistory,
                        catalog = uiState.catalog,
                        onResume = { item -> onPlayMedia(item.mediaId, item.episodeId) }
                    )
                }
            }

            // Trending Now
            item {
                SectionHeader(
                    title = "Trending Now",
                    onSeeAll = { onNavigateToExplore(ContentCategory.ALL) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.trendingTitles, key = { "trend_${it.id}" }) { media ->
                        MediaPosterCard(
                            media = media,
                            onClick = { onPlayMedia(media.id, null) }
                        )
                    }
                }
            }

            // Hindi Dubbed Spotlight
            if (hindiDubTitles.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Hindi Dubbed & Dual Audio",
                        onSeeAll = { onNavigateToExplore(ContentCategory.ALL) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(hindiDubTitles, key = { "hindi_${it.id}" }) { media ->
                            MediaPosterCard(
                                media = media,
                                onClick = { onPlayMedia(media.id, null) }
                            )
                        }
                    }
                }
            }

            // Anime & K-Drama Worlds cards
            item {
                SectionHeader(
                    title = "Cinema Worlds",
                    onSeeAll = { onNavigateToExplore(ContentCategory.ALL) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        WorldHighlightCard(
                            title = "Anime Worlds",
                            subtitle = "${animeTitles.size} Series • Hindi & Eng",
                            gradient = listOf(VioletDeep, CyanAccent.copy(alpha = 0.7f)),
                            onClick = { onNavigateToExplore(ContentCategory.ANIME) }
                        )
                    }
                    item {
                        WorldHighlightCard(
                            title = "Korean Drama",
                            subtitle = "${kDramaTitles.size} Dramas • Sub & Dub",
                            gradient = listOf(RoseAccent.copy(alpha = 0.85f), VioletDeep),
                            onClick = { onNavigateToExplore(ContentCategory.K_DRAMA) }
                        )
                    }
                    item {
                        WorldHighlightCard(
                            title = "Movies & Series",
                            subtitle = "${moviesAndSeries.size} Titles • 1080p Free",
                            gradient = listOf(CyanAccent.copy(alpha = 0.8f), NavySurfaceHighest),
                            onClick = { onNavigateToExplore(ContentCategory.MOVIES) }
                        )
                    }
                }
            }

            // K-Drama & Anime dedicated rails
            if (kDramaTitles.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Korean Drama Hits",
                        onSeeAll = { onNavigateToExplore(ContentCategory.K_DRAMA) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(kDramaTitles, key = { "kd_${it.id}" }) { media ->
                            MediaPosterCard(
                                media = media,
                                onClick = { onPlayMedia(media.id, null) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroCarouselSection(
    featured: List<MediaTitle>,
    myListIds: Set<String>,
    onPlay: (MediaTitle) -> Unit,
    onToggleMyList: (MediaTitle) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { featured.size })

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp
        ) { page ->
            val media = featured[page]
            val isSaved = media.id in myListIds
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onPlay(media) }
            ) {
                DrawableAsyncImage(
                    resId = media.backdropResId,
                    imageUrl = media.backdropUrl ?: media.posterUrl,
                    contentDescription = media.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBg.copy(alpha = 0.15f),
                                    ObsidianBg.copy(alpha = 0.55f),
                                    ObsidianBg.copy(alpha = 0.96f)
                                )
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = VioletPrimary.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = "${media.category.label.uppercase()} • ${media.audioBadge}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = media.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${media.year} • ${media.genres.take(2).joinToString(" • ")} • ${media.episodeCountLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onPlay(media) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                            modifier = Modifier.testTag("hero_play_${media.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Play", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onToggleMyList(media) },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, TextPrimary.copy(alpha = 0.4f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = ObsidianBg.copy(alpha = 0.55f),
                                contentColor = TextPrimary
                            ),
                            modifier = Modifier.testTag("hero_mylist_${media.id}")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Check else Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isSaved) "In List" else "My List")
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(featured.size) { index ->
                val active = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (active) 20.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (active) VioletGlow else NavyBorder)
                )
            }
        }
    }
}

@Composable
private fun ContinueWatchingSection(
    history: List<WatchHistoryEntity>,
    catalog: List<MediaTitle>,
    onResume: (WatchHistoryEntity) -> Unit
) {
    Column {
        Text(
            text = "Continue Watching",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(history.take(8), key = { it.mediaId }) { entry ->
                val media = catalog.firstOrNull { it.id == entry.mediaId }
                val progress = if (entry.durationMs > 0) {
                    (entry.positionMs.toFloat() / entry.durationMs.toFloat()).coerceIn(0.05f, 1f)
                } else 0.25f

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NavySurfaceElevated,
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier
                        .width(210.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onResume(entry) }
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .background(NavySurfaceHighest)
                        ) {
                            if (media != null) {
                                DrawableAsyncImage(
                                    resId = media.backdropResId,
                                    imageUrl = media.backdropUrl ?: media.posterUrl,
                                    contentDescription = entry.title,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(ObsidianBg.copy(alpha = 0.78f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Resume ${entry.title}",
                                    tint = VioletGlow
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            color = VioletPrimary,
                            trackColor = NavyBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                        )
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Ep ${entry.episodeNumber}: ${entry.episodeTitle}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorldHighlightCard(
    title: String,
    subtitle: String,
    gradient: List<Color>,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, TextPrimary.copy(alpha = 0.14f)),
        modifier = Modifier
            .width(176.dp)
            .height(92.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(gradient))
                .padding(14.dp)
        ) {
            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    onSeeAll: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        TextButton(onClick = onSeeAll) {
            Text("Explore", color = SkyAccent)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = SkyAccent,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
