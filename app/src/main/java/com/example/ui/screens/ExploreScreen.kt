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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AudioLanguage
import com.example.model.ContentCategory
import com.example.ui.CineVerseUiState
import com.example.ui.components.CategoryFilterChip
import com.example.ui.components.CineVerseTopBar
import com.example.ui.components.MediaHorizontalRowCard
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletDeep
import com.example.ui.theme.VioletPrimary

@Composable
fun ExploreScreen(
    uiState: CineVerseUiState,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (ContentCategory) -> Unit,
    onSelectAudio: (AudioLanguage) -> Unit,
    onPlayMedia: (String, String?) -> Unit,
    onToggleMyList: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val results = remember(
        uiState.catalog,
        uiState.exploreQuery,
        uiState.exploreCategory,
        uiState.exploreAudio
    ) {
        val q = uiState.exploreQuery.trim().lowercase()
        uiState.catalog.filter { media ->
            val catMatch = uiState.exploreCategory == ContentCategory.ALL ||
                media.category == uiState.exploreCategory
            val audioMatch = uiState.exploreAudio == AudioLanguage.ALL ||
                media.audioLanguages.contains(uiState.exploreAudio) ||
                (uiState.exploreAudio == AudioLanguage.HINDI_DUB &&
                    media.audioLanguages.contains(AudioLanguage.DUAL_AUDIO))
            val queryMatch = q.isBlank() ||
                media.title.lowercase().contains(q) ||
                media.description.lowercase().contains(q) ||
                media.genres.any { it.lowercase().contains(q) } ||
                media.audioLanguages.any { it.label.lowercase().contains(q) }
            catMatch && audioMatch && queryMatch
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        CineVerseTopBar(
            onSearchClick = { },
            onNotificationsClick = onOpenNotifications,
            unreadCount = uiState.notifications.size
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                OutlinedTextField(
                    value = uiState.exploreQuery,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            "Search movies, web series, K-drama, anime…",
                            color = TextMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = VioletPrimary
                        )
                    },
                    trailingIcon = {
                        if (uiState.exploreQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Clear,
                                    contentDescription = "Clear search",
                                    tint = TextSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = NavySurfaceElevated,
                        unfocusedContainerColor = NavySurfaceElevated,
                        focusedBorderColor = VioletPrimary,
                        unfocusedBorderColor = NavyBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("explore_search_input")
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ContentCategory.entries) { category ->
                        CategoryFilterChip(
                            label = category.label,
                            selected = uiState.exploreCategory == category,
                            onClick = { onSelectCategory(category) },
                            modifier = Modifier.testTag("explore_cat_${category.name.lowercase()}")
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                            selected = uiState.exploreAudio == audio,
                            onClick = { onSelectAudio(audio) },
                            modifier = Modifier.testTag("explore_audio_${audio.name.lowercase()}")
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (uiState.exploreQuery.isBlank()) "Popular This Week" else "Results (${results.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "${results.size} titles",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
            }

            if (results.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = NavySurfaceElevated,
                        border = BorderStroke(1.dp, NavyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No matching titles found",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Try clearing your search or switching category/audio filters.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(results, key = { it.id }) { media ->
                    MediaHorizontalRowCard(
                        media = media,
                        isSaved = media.id in uiState.myListIds,
                        onPlayClick = { onPlayMedia(media.id, null) },
                        onToggleSave = { onToggleMyList(media.id) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Browse Categories",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GenreTile(
                        label = "Movies",
                        icon = Icons.Filled.Movie,
                        gradient = listOf(VioletDeep, VioletPrimary.copy(alpha = 0.65f)),
                        onClick = { onSelectCategory(ContentCategory.MOVIES) },
                        modifier = Modifier.weight(1f)
                    )
                    GenreTile(
                        label = "Web Series",
                        icon = Icons.Filled.LiveTv,
                        gradient = listOf(CyanAccent.copy(alpha = 0.85f), VioletDeep),
                        onClick = { onSelectCategory(ContentCategory.WEB_SERIES) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GenreTile(
                        label = "K-Drama",
                        icon = Icons.Filled.Star,
                        gradient = listOf(RoseAccent.copy(alpha = 0.85f), VioletDeep),
                        onClick = { onSelectCategory(ContentCategory.K_DRAMA) },
                        modifier = Modifier.weight(1f)
                    )
                    GenreTile(
                        label = "Anime",
                        icon = Icons.Filled.Whatshot,
                        gradient = listOf(Color(0xFF2563EB), CyanAccent.copy(alpha = 0.85f)),
                        onClick = { onSelectCategory(ContentCategory.ANIME) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun GenreTile(
    label: String,
    icon: ImageVector,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, TextPrimary.copy(alpha = 0.14f)),
        modifier = modifier
            .height(82.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(gradient)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
        }
    }
}
