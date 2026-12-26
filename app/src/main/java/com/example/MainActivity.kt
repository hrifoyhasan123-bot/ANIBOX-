package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ui.CineVerseViewModel
import com.example.ui.components.AddVideoLinkDialog
import com.example.ui.components.CatalogCmsBottomSheet
import com.example.ui.components.NotificationsBottomSheet
import com.example.ui.components.PinLockDialog
import com.example.ui.components.RemoteCatalogFeedDialog
import com.example.ui.navigation.DownloadsRoute
import com.example.ui.navigation.ExploreRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.MyListRoute
import com.example.ui.navigation.PlayerRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyListScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CineVerseTheme
import com.example.ui.theme.NavySurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletDeep
import com.example.ui.theme.VioletGlow
import com.example.ui.theme.VioletPrimary

private data class NavTab(
    val route: Any,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        val repository = (application as CineVerseApp).container.repository
        setContent {
            CineVerseTheme {
                val viewModel: CineVerseViewModel = viewModel(
                    factory = CineVerseViewModel.Factory(repository)
                )
                CineVerseRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun CineVerseRoot(viewModel: CineVerseViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val isPlayerRoute = currentDestination?.hasRoute<PlayerRoute>() == true

    val tabs = listOf(
        NavTab(HomeRoute, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
        NavTab(ExploreRoute, "Explore", Icons.Filled.Explore, Icons.Outlined.Explore, "nav_explore"),
        NavTab(DownloadsRoute, "Downloads", Icons.Filled.Download, Icons.Outlined.Download, "nav_downloads"),
        NavTab(MyListRoute, "My List", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, "nav_my_list"),
        NavTab(SettingsRoute, "Settings", Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
    )

    fun navigateToTab(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useRail = maxWidth >= 600.dp && !isPlayerRoute

        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!isPlayerRoute && !useRail) {
                    NavigationBar(
                        containerColor = NavySurface,
                        contentColor = TextPrimary
                    ) {
                        tabs.forEach { tab ->
                            val selected = when (tab.route) {
                                HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                                ExploreRoute -> currentDestination?.hasRoute<ExploreRoute>() == true
                                DownloadsRoute -> currentDestination?.hasRoute<DownloadsRoute>() == true
                                MyListRoute -> currentDestination?.hasRoute<MyListRoute>() == true
                                SettingsRoute -> currentDestination?.hasRoute<SettingsRoute>() == true
                                else -> false
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = VioletGlow,
                                    selectedTextColor = VioletGlow,
                                    indicatorColor = VioletDeep.copy(alpha = 0.45f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = NavySurface,
                        contentColor = TextPrimary
                    ) {
                        tabs.forEach { tab ->
                            val selected = when (tab.route) {
                                HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                                ExploreRoute -> currentDestination?.hasRoute<ExploreRoute>() == true
                                DownloadsRoute -> currentDestination?.hasRoute<DownloadsRoute>() == true
                                MyListRoute -> currentDestination?.hasRoute<MyListRoute>() == true
                                SettingsRoute -> currentDestination?.hasRoute<SettingsRoute>() == true
                                else -> false
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = VioletGlow,
                                    selectedTextColor = VioletGlow,
                                    indicatorColor = VioletDeep.copy(alpha = 0.45f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = HomeRoute,
                    modifier = Modifier.weight(1f)
                ) {
                    composable<HomeRoute> {
                        HomeScreen(
                            uiState = uiState,
                            onPlayMedia = { mediaId, episodeId ->
                                navController.navigate(PlayerRoute(mediaId, episodeId))
                            },
                            onToggleMyList = viewModel::toggleMyList,
                            onSelectCategory = viewModel::selectHomeCategory,
                            onSelectAudio = viewModel::selectHomeAudio,
                            onNavigateToExplore = { category ->
                                viewModel.selectExploreCategory(category)
                                navigateToTab(ExploreRoute)
                            },
                            onOpenSearch = { navigateToTab(ExploreRoute) },
                            onOpenNotifications = { viewModel.setNotificationsSheetVisible(true) }
                        )
                    }

                    composable<ExploreRoute> {
                        ExploreScreen(
                            uiState = uiState,
                            onQueryChange = viewModel::updateExploreQuery,
                            onSelectCategory = viewModel::selectExploreCategory,
                            onSelectAudio = viewModel::selectExploreAudio,
                            onPlayMedia = { mediaId, episodeId ->
                                navController.navigate(PlayerRoute(mediaId, episodeId))
                            },
                            onToggleMyList = viewModel::toggleMyList,
                            onOpenNotifications = { viewModel.setNotificationsSheetVisible(true) }
                        )
                    }

                    composable<DownloadsRoute> {
                        DownloadsScreen(
                            uiState = uiState,
                            onSelectFilter = viewModel::selectDownloadFilter,
                            onPlayOffline = { entity ->
                                navController.navigate(PlayerRoute(entity.mediaId, entity.episodeId))
                            },
                            onDeleteDownload = viewModel::deleteDownload,
                            onBrowseCatalog = { navigateToTab(ExploreRoute) },
                            onOpenSearch = { navigateToTab(ExploreRoute) },
                            onOpenNotifications = { viewModel.setNotificationsSheetVisible(true) }
                        )
                    }

                    composable<MyListRoute> {
                        MyListScreen(
                            uiState = uiState,
                            onPlayMedia = { mediaId, episodeId ->
                                navController.navigate(PlayerRoute(mediaId, episodeId))
                            },
                            onToggleMyList = viewModel::toggleMyList,
                            onOpenAddLink = { viewModel.setAddLinkDialogVisible(true) },
                            onClearHistory = viewModel::clearWatchHistory,
                            onBrowseCatalog = { navigateToTab(ExploreRoute) },
                            onOpenSearch = { navigateToTab(ExploreRoute) },
                            onOpenNotifications = { viewModel.setNotificationsSheetVisible(true) }
                        )
                    }

                    composable<SettingsRoute> {
                        SettingsScreen(
                            uiState = uiState,
                            onUpdateViewerName = viewModel::updateViewerName,
                            onUpdateLanguage = viewModel::updatePreferredLanguage,
                            onUpdateQuality = viewModel::updateDefaultQuality,
                            onUpdateSubtitleSize = viewModel::updateSubtitleSize,
                            onToggleAutoPlay = viewModel::updateAutoPlayNext,
                            onToggleWifiOnly = viewModel::updateWifiOnlyDownloads,
                            onToggleLiteMode = viewModel::updateLiteMode,
                            onToggleMatureLock = viewModel::toggleMatureLock,
                            onOpenPinSetup = viewModel::openPinDialog,
                            onNavigateToMyList = { navigateToTab(MyListRoute) },
                            onOpenAddLink = { viewModel.setAddLinkDialogVisible(true) },
                            onOpenFeedSettings = { viewModel.setFeedDialogVisible(true) },
                            onOpenCmsStudio = { viewModel.setCmsDialogVisible(true) },
                            onSyncCatalogNow = { viewModel.syncCatalogNow(silent = false) },
                            onToggleAutoSyncCatalog = viewModel::toggleAutoSyncCatalog,
                            onClearAllDownloads = viewModel::clearAllDownloads,
                            onOpenSearch = { navigateToTab(ExploreRoute) },
                            onOpenNotifications = { viewModel.setNotificationsSheetVisible(true) }
                        )
                    }

                    composable<PlayerRoute> { backStackEntry ->
                        val route: PlayerRoute = backStackEntry.toRoute()
                        val media = uiState.catalog.firstOrNull { it.id == route.mediaId }
                            ?: uiState.catalog.firstOrNull()
                        if (media != null) {
                            PlayerScreen(
                                media = media,
                                initialEpisodeId = route.episodeId,
                                uiState = uiState,
                                getSavedPositionMs = viewModel::getSavedPositionMs,
                                getOfflinePath = viewModel::getOfflinePlaybackPath,
                                onRecordProgress = viewModel::recordWatchProgress,
                                onToggleMyList = viewModel::toggleMyList,
                                onDownloadEpisode = viewModel::startDownload,
                                onUpdateSubtitleSize = viewModel::updateSubtitleSize,
                                onSelectRelatedMedia = { nextId ->
                                    navController.navigate(PlayerRoute(nextId, null)) {
                                        launchSingleTop = true
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.showNotificationsSheet) {
        NotificationsBottomSheet(
            notifications = uiState.notifications,
            onDismiss = { viewModel.setNotificationsSheetVisible(false) },
            onNotificationClick = { mediaId ->
                navController.navigate(PlayerRoute(mediaId, null))
            }
        )
    }

    if (uiState.showAddLinkDialog) {
        AddVideoLinkDialog(
            onDismiss = { viewModel.setAddLinkDialogVisible(false) },
            onAddStream = { title, url, cat, audio, desc ->
                viewModel.addCustomMedia(title, url, cat, audio, desc) { newId ->
                    navController.navigate(PlayerRoute(newId, null))
                }
            }
        )
    }

    if (uiState.showPinDialog) {
        PinLockDialog(
            mode = uiState.pinDialogMode,
            onDismiss = viewModel::dismissPinDialog,
            onSubmitPin = viewModel::verifyOrSetPin
        )
    }

    if (uiState.showFeedDialog) {
        RemoteCatalogFeedDialog(
            currentFeedUrl = uiState.settings.remoteFeedUrl,
            autoSyncEnabled = uiState.settings.autoSyncCatalog,
            lastSyncStatus = uiState.settings.lastSyncStatus,
            syncedCount = uiState.remoteSyncedCount,
            isSyncing = uiState.isSyncingCatalog,
            errorFeedback = uiState.syncFeedback,
            onDismiss = {
                viewModel.dismissSyncFeedback()
                viewModel.setFeedDialogVisible(false)
            },
            onSaveAndSync = viewModel::saveAndSyncFeed,
            onClearFeed = viewModel::clearRemoteCatalog
        )
    }

    if (uiState.showCmsDialog) {
        CatalogCmsBottomSheet(
            onDismiss = { viewModel.setCmsDialogVisible(false) },
            onSaveCmsTitle = viewModel::saveCmsTitle,
            onImportRawJson = viewModel::importRawCatalogJson,
            onExportJson = viewModel::exportCatalogJson
        )
    }
}
