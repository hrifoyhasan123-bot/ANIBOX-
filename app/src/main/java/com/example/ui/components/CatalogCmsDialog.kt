package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LibraryAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.remote.RemoteCatalogService
import com.example.data.remote.RemoteEpisodeItem
import com.example.data.remote.RemoteMediaItem
import com.example.model.AudioLanguage
import com.example.model.ContentCategory
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.NavySurfaceHighest
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletGlow
import com.example.ui.theme.VioletPrimary
import java.util.UUID

private data class EpisodeDraft(
    val title: String = "",
    val streamUrl: String = "",
    val durationLabel: String = "24:00"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CatalogCmsBottomSheet(
    onDismiss: () -> Unit,
    onSaveCmsTitle: (RemoteMediaItem, onResult: (Boolean, String) -> Unit) -> Unit,
    onImportRawJson: (String, onResult: (Boolean, String) -> Unit) -> Unit,
    onExportJson: (includeBuiltIn: Boolean) -> String
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Create, 1 = Import JSON, 2 = Export Feed
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NavySurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LibraryAdd, contentDescription = null, tint = CyanAccent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Catalog CMS & JSON Studio",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close CMS Studio", tint = TextSecondary)
                }
            }

            // 3 Studio Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NavySurfaceElevated)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Add Series", "Import JSON", "Export Feed").forEachIndexed { idx, label ->
                    val active = activeTab == idx
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) VioletPrimary else NavySurfaceElevated,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                activeTab = idx
                                statusMessage = null
                            }
                            .testTag("cms_tab_$idx")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (active) TextPrimary else TextSecondary
                            )
                        }
                    }
                }
            }

            statusMessage?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isErrorStatus) MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                    else EmeraldSuccess.copy(alpha = 0.16f),
                    border = BorderStroke(
                        1.dp,
                        if (isErrorStatus) MaterialTheme.colorScheme.error else EmeraldSuccess
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isErrorStatus) MaterialTheme.colorScheme.error else EmeraldSuccess,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            when (activeTab) {
                0 -> {
                    // Create Multi-Episode Title
                    var title by remember { mutableStateOf("") }
                    var description by remember { mutableStateOf("") }
                    var yearText by remember { mutableStateOf("2026") }
                    var posterUrl by remember { mutableStateOf("") }
                    var category by remember { mutableStateOf(ContentCategory.ANIME) }
                    val selectedAudios = remember {
                        mutableStateListOf(AudioLanguage.HINDI_DUB, AudioLanguage.ENGLISH)
                    }
                    val episodes = remember {
                        mutableStateListOf(EpisodeDraft(title = "Episode 1"))
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title Name (e.g. Solo Chronicles)") },
                        singleLine = true,
                        colors = cmsFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cms_title_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = yearText,
                            onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) yearText = it },
                            label = { Text("Year") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = cmsFieldColors(),
                            modifier = Modifier.width(110.dp)
                        )
                        OutlinedTextField(
                            value = posterUrl,
                            onValueChange = { posterUrl = it },
                            label = { Text("Poster Image URL (optional)") },
                            singleLine = true,
                            colors = cmsFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Synopsis / Description") },
                        colors = cmsFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Category", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            ContentCategory.ANIME,
                            ContentCategory.MOVIES,
                            ContentCategory.WEB_SERIES,
                            ContentCategory.K_DRAMA
                        ).forEach { cat ->
                            CategoryFilterChip(
                                label = cat.label,
                                selected = category == cat,
                                onClick = { category = cat }
                            )
                        }
                    }

                    Text("Audio Languages", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            AudioLanguage.HINDI_DUB,
                            AudioLanguage.ENGLISH,
                            AudioLanguage.KOREAN,
                            AudioLanguage.JAPANESE
                        ).forEach { lang ->
                            val isSelected = lang in selectedAudios
                            CategoryFilterChip(
                                label = lang.label,
                                selected = isSelected,
                                onClick = {
                                    if (isSelected && selectedAudios.size > 1) {
                                        selectedAudios.remove(lang)
                                    } else if (!isSelected) {
                                        selectedAudios.add(lang)
                                    }
                                }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Serial Episodes (${episodes.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        OutlinedButton(
                            onClick = {
                                episodes.add(EpisodeDraft(title = "Episode ${episodes.size + 1}"))
                            },
                            border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.6f))
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Episode", color = CyanAccent)
                        }
                    }

                    episodes.forEachIndexed { index, draft ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NavySurfaceElevated,
                            border = BorderStroke(1.dp, NavyBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Episode ${index + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = VioletGlow
                                    )
                                    if (episodes.size > 1) {
                                        IconButton(onClick = { episodes.removeAt(index) }) {
                                            Icon(
                                                Icons.Filled.DeleteOutline,
                                                contentDescription = "Remove episode",
                                                tint = TextSecondary
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = draft.title,
                                    onValueChange = { episodes[index] = draft.copy(title = it) },
                                    label = { Text("Episode Title") },
                                    singleLine = true,
                                    colors = cmsFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = draft.streamUrl,
                                    onValueChange = { episodes[index] = draft.copy(streamUrl = it) },
                                    label = { Text("Stream URL (.mp4 or .m3u8)") },
                                    singleLine = true,
                                    colors = cmsFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val cleanTitle = title.trim()
                            val validEpisodes = episodes.mapIndexedNotNull { idx, ep ->
                                val url = ep.streamUrl.trim()
                                if (url.startsWith("http://") || url.startsWith("https://")) {
                                    RemoteEpisodeItem(
                                        id = "ep${idx + 1}",
                                        episodeNumber = idx + 1,
                                        title = ep.title.trim().ifBlank { "Episode ${idx + 1}" },
                                        durationLabel = ep.durationLabel,
                                        streamUrl = url
                                    )
                                } else null
                            }
                            if (cleanTitle.isBlank()) {
                                isErrorStatus = true
                                statusMessage = "Please enter a title name."
                            } else if (validEpisodes.isEmpty()) {
                                isErrorStatus = true
                                statusMessage = "Add at least one episode with a valid http(s):// stream URL."
                            } else {
                                val newItem = RemoteMediaItem(
                                    id = "cms_${UUID.randomUUID().toString().take(8)}",
                                    title = cleanTitle,
                                    description = description.trim().ifBlank { "Added via ANIBOX Catalog CMS." },
                                    category = category.name,
                                    genres = listOf(category.label),
                                    year = yearText.toIntOrNull() ?: 2026,
                                    posterUrl = posterUrl.trim().takeIf { it.startsWith("http") },
                                    backdropUrl = posterUrl.trim().takeIf { it.startsWith("http") },
                                    audioLanguages = selectedAudios.map { it.name },
                                    isTrending = true,
                                    episodes = validEpisodes
                                )
                                onSaveCmsTitle(newItem) { ok, msg ->
                                    isErrorStatus = !ok
                                    statusMessage = msg
                                    if (ok) {
                                        title = ""
                                        description = ""
                                        posterUrl = ""
                                        episodes.clear()
                                        episodes.add(EpisodeDraft(title = "Episode 1"))
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cms_save_title_button")
                    ) {
                        Text("Save Title to ANIBOX Catalog")
                    }
                }

                1 -> {
                    // Import Raw JSON directly
                    var rawJson by remember { mutableStateOf("") }
                    Text(
                        text = "Paste a complete ANIBOX catalog JSON below to import and test multiple Movies, Series, K-Dramas, and Anime instantly.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    OutlinedButton(
                        onClick = { rawJson = RemoteCatalogService.SAMPLE_FEED_JSON },
                        border = BorderStroke(1.dp, NavyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Load Sample JSON Template", color = SkyAccent)
                    }
                    OutlinedTextField(
                        value = rawJson,
                        onValueChange = { rawJson = it },
                        label = { Text("Paste Catalog JSON") },
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        colors = cmsFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp, max = 260.dp)
                            .testTag("cms_import_json_input")
                    )
                    Button(
                        onClick = {
                            onImportRawJson(rawJson) { ok, msg ->
                                isErrorStatus = !ok
                                statusMessage = msg
                            }
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cms_import_apply_button")
                    ) {
                        Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Import & Apply JSON")
                    }
                }

                2 -> {
                    // Export Feed JSON
                    var includeBuiltIn by remember { mutableStateOf(false) }
                    val exportedJson = remember(includeBuiltIn) { onExportJson(includeBuiltIn) }

                    Text(
                        text = "Copy or share this generated JSON feed, host it on your CDN/GitHub Raw/Server, and paste its URL into Auto-Sync Catalog Feed.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    CategoryFilterChip(
                        label = if (includeBuiltIn) "Including Demo Titles" else "Custom & Synced Titles Only",
                        selected = includeBuiltIn,
                        onClick = { includeBuiltIn = !includeBuiltIn }
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianBg,
                        border = BorderStroke(1.dp, NavyBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                    ) {
                        Text(
                            text = exportedJson,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = SkyAccent,
                            modifier = Modifier
                                .padding(12.dp)
                                .verticalScroll(rememberScrollState())
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(exportedJson))
                                isErrorStatus = false
                                statusMessage = "Catalog JSON copied to clipboard."
                            },
                            border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cms_copy_export_button")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy JSON", color = CyanAccent)
                        }
                        Button(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/json"
                                    putExtra(Intent.EXTRA_SUBJECT, "anibox-catalog.json")
                                    putExtra(Intent.EXTRA_TEXT, exportedJson)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Export ANIBOX Catalog JSON"))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cms_share_export_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share Feed")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun cmsFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = VioletPrimary,
    unfocusedBorderColor = NavyBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedContainerColor = NavySurfaceHighest,
    unfocusedContainerColor = NavySurfaceHighest
)
