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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LibraryAdd
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.CineVerseUiState
import com.example.ui.PinDialogMode
import com.example.ui.components.CineVerseTopBar
import com.example.ui.components.DrawableAsyncImage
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

@Composable
fun SettingsScreen(
    uiState: CineVerseUiState,
    onUpdateViewerName: (String) -> Unit,
    onUpdateLanguage: (String) -> Unit,
    onUpdateQuality: (String) -> Unit,
    onUpdateSubtitleSize: (String) -> Unit,
    onToggleAutoPlay: (Boolean) -> Unit,
    onToggleWifiOnly: (Boolean) -> Unit,
    onToggleLiteMode: (Boolean) -> Unit,
    onToggleMatureLock: (Boolean) -> Unit,
    onOpenPinSetup: (PinDialogMode) -> Unit,
    onNavigateToMyList: () -> Unit,
    onOpenAddLink: () -> Unit,
    onOpenFeedSettings: () -> Unit,
    onOpenCmsStudio: () -> Unit,
    onSyncCatalogNow: () -> Unit,
    onToggleAutoSyncCatalog: (Boolean) -> Unit,
    onClearAllDownloads: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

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
            // Viewer Profile Banner
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = NavySurfaceElevated,
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(NavySurfaceHighest)
                        ) {
                            DrawableAsyncImage(
                                resId = R.drawable.img_avatar_profile_1798263810009,
                                contentDescription = "Viewer avatar",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.settings.viewerName,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = EmeraldSuccess.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "100% Free • Zero Ads Enabled",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = EmeraldSuccess,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        IconButton(onClick = { showEditNameDialog = true }) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit viewer name",
                                tint = TextSecondary
                            )
                        }
                    }
                }
            }

            // Quick Actions Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = NavySurfaceElevated,
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        SettingsActionRow(
                            icon = Icons.Filled.History,
                            title = "Watch History",
                            subtitle = "${uiState.watchHistory.size} watched items",
                            onClick = onNavigateToMyList
                        )
                        SettingsActionRow(
                            icon = Icons.Filled.Bookmark,
                            title = "My List",
                            subtitle = "${uiState.myListTitles.size} saved titles",
                            onClick = onNavigateToMyList
                        )
                        SettingsActionRow(
                            icon = Icons.Filled.AddLink,
                            title = "Add Video Link or Local File",
                            subtitle = "Stream MP4, HLS (.m3u8) or device video",
                            onClick = onOpenAddLink
                        )
                        SettingsActionRow(
                            icon = Icons.Filled.Info,
                            title = "About ANIBOX",
                            subtitle = "Ad-free cinema & open media player",
                            onClick = { showAboutDialog = true }
                        )
                        SettingsActionRow(
                            icon = Icons.Filled.Policy,
                            title = "Privacy Policy & Content Rights",
                            subtitle = "Zero trackers • Local-first storage • Play compliance",
                            onClick = { showPrivacyDialog = true }
                        )
                    }
                }
            }

            // Auto-Sync Remote Catalog Feed
            item {
                Text(
                    text = "Auto-Sync Catalog Feed",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = NavySurfaceElevated,
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(bottom = 14.dp)) {
                        SettingsActionRow(
                            icon = Icons.Filled.CloudSync,
                            title = "Catalog JSON Feed URL",
                            subtitle = if (uiState.settings.remoteFeedUrl.isNotBlank()) {
                                "${uiState.settings.lastSyncStatus} • ${uiState.remoteSyncedCount} synced"
                            } else {
                                "Connect a JSON feed to auto-add Anime, Movies & K-Drama"
                            },
                            onClick = onOpenFeedSettings
                        )
                        SettingsActionRow(
                            icon = Icons.Filled.LibraryAdd,
                            title = "Catalog CMS & JSON Studio",
                            subtitle = "Build multi-episode series, import or export JSON feed",
                            onClick = onOpenCmsStudio
                        )
                        SwitchSettingRow(
                            icon = Icons.Filled.Sync,
                            title = "Auto-Sync on Launch & Background",
                            subtitle = "Automatically checks feed for new episodes every 12h",
                            checked = uiState.settings.autoSyncCatalog,
                            onCheckedChange = onToggleAutoSyncCatalog
                        )
                        if (uiState.syncFeedback != null) {
                            Text(
                                text = uiState.syncFeedback,
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanAccent,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = {
                                if (uiState.settings.remoteFeedUrl.isBlank()) {
                                    onOpenFeedSettings()
                                } else {
                                    onSyncCatalogNow()
                                }
                            },
                            enabled = !uiState.isSyncingCatalog,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .testTag("sync_catalog_now_button")
                        ) {
                            if (uiState.isSyncingCatalog) {
                                CircularProgressIndicator(
                                    color = TextPrimary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Syncing Catalog...")
                            } else {
                                Text(
                                    if (uiState.settings.remoteFeedUrl.isBlank()) "Configure Feed URL"
                                    else "Sync Catalog Now"
                                )
                            }
                        }
                    }
                }
            }

            // Playback & Audio Preferences
            item {
                Text(
                    text = "Playback & Offline Settings",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = NavySurfaceElevated,
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        DropdownSettingRow(
                            icon = Icons.Filled.Language,
                            title = "Preferred Audio Language",
                            currentValue = uiState.settings.preferredLanguage,
                            options = listOf("Hindi Dub", "English", "Korean", "Japanese"),
                            onSelect = onUpdateLanguage
                        )
                        DropdownSettingRow(
                            icon = Icons.Filled.Hd,
                            title = "Default Video Quality",
                            currentValue = uiState.settings.defaultQuality,
                            options = listOf("Auto", "1080p", "720p", "480p"),
                            onSelect = onUpdateQuality
                        )
                        DropdownSettingRow(
                            icon = Icons.Filled.ClosedCaption,
                            title = "Subtitle Size",
                            currentValue = uiState.settings.subtitleSize,
                            options = listOf("Small", "Medium", "Large"),
                            onSelect = onUpdateSubtitleSize
                        )
                        SwitchSettingRow(
                            icon = Icons.Filled.PlayCircleOutline,
                            title = "Auto-Play Next Episode",
                            subtitle = "Automatically play the next episode in series",
                            checked = uiState.settings.autoPlayNext,
                            onCheckedChange = onToggleAutoPlay
                        )
                        SwitchSettingRow(
                            icon = Icons.Filled.Wifi,
                            title = "Wi-Fi Only Downloads",
                            subtitle = "Save mobile data while downloading episodes",
                            checked = uiState.settings.wifiOnlyDownloads,
                            onCheckedChange = onToggleWifiOnly
                        )
                        SwitchSettingRow(
                            icon = Icons.Filled.Speed,
                            title = "Lite / Data Saver Mode",
                            subtitle = "Caps streaming resolution at 480p for fast loading",
                            checked = uiState.settings.liteMode,
                            onCheckedChange = onToggleLiteMode
                        )
                    }
                }
            }

            // Parental PIN & Storage Maintenance
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = NavySurfaceElevated,
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(bottom = 12.dp)) {
                        SwitchSettingRow(
                            icon = Icons.Filled.Lock,
                            title = "16+/18+ Mature Content Lock",
                            subtitle = if (uiState.settings.matureLockEnabled)
                                "Locked — PIN required to view mature titles"
                            else
                                "Use a 4-digit PIN to filter mature content",
                            checked = uiState.settings.matureLockEnabled,
                            onCheckedChange = onToggleMatureLock
                        )
                        Button(
                            onClick = { onOpenPinSetup(PinDialogMode.SET_NEW_PIN) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .testTag("set_pin_button")
                        ) {
                            Text("Set / Change 4-Digit PIN")
                        }
                    }
                }
            }

            if (uiState.downloads.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = NavySurfaceElevated,
                        border = BorderStroke(1.dp, NavyBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onClearAllDownloads)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteSweep,
                                contentDescription = null,
                                tint = CyanAccent
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Clear All Offline Downloads (${uiState.downloads.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showEditNameDialog) {
        var nameInput by remember { mutableStateOf(uiState.settings.viewerName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = NavySurface,
            titleContentColor = TextPrimary,
            title = { Text("Edit Profile Name") },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VioletPrimary,
                        unfocusedBorderColor = NavyBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateViewerName(nameInput)
                        showEditNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = NavySurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("About ANIBOX") },
            text = { Text(stringResource(R.string.about_cineverse_description)) },
            confirmButton = {
                Button(
                    onClick = { showAboutDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
                ) {
                    Text("Got it")
                }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = NavySurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Privacy Policy & Rights") },
            text = {
                Text(
                    "• Zero Ads & Zero Trackers: ANIBOX collects no analytics or personal telemetry.\n\n" +
                        "• Local Storage Only: Watchlist, history, preferences, and offline downloads stay privately on your device.\n\n" +
                        "• Zero-Permission Media Picker: Local video and subtitle selection uses Android's system picker.\n\n" +
                        "• Content Rights: Only add or publish streams you own or hold valid distribution rights for."
                )
            },
            confirmButton = {
                Button(
                    onClick = { showPrivacyDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
                ) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = SkyAccent, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextSecondary
        )
    }
}

@Composable
private fun DropdownSettingRow(
    icon: ImageVector,
    title: String,
    currentValue: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = VioletGlow, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = NavySurfaceHighest,
                border = BorderStroke(1.dp, NavyBorder)
            ) {
                Text(
                    text = currentValue,
                    style = MaterialTheme.typography.labelLarge,
                    color = SkyAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = NavySurfaceHighest
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            color = if (option == currentValue) VioletGlow else TextPrimary
                        )
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SwitchSettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextPrimary,
                checkedTrackColor = CyanAccent,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = NavySurfaceHighest
            )
        )
    }
}
