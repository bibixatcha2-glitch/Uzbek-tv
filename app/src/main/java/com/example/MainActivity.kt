package com.example

import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Bundle
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.catalog.OscarMovieEntry
import com.example.data.local.UzStreamDatabase
import com.example.data.model.MainTab
import com.example.data.repository.AccountRepository
import com.example.data.repository.UzStreamRepository
import com.example.ui.components.AddPlaylistDialog
import com.example.ui.components.DirectStreamDialog
import com.example.ui.components.LinkCardDialog
import com.example.ui.components.LiquidGlassBottomDock
import com.example.ui.components.OfficialWebBrowserOverlay
import com.example.ui.components.OscarMovieSheet
import com.example.ui.components.StreamDetailSheet
import com.example.ui.components.TopUpBalanceDialog
import com.example.ui.player.VideoPlayerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LiveTvScreen
import com.example.ui.screens.MoviesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.UzStreamTheme
import com.example.ui.viewmodel.ProfileViewModel
import com.example.ui.viewmodel.UzStreamViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        enableHighRefreshRate()

        val db = UzStreamDatabase.getInstance(applicationContext)
        val repository = UzStreamRepository(db.dao())
        val accountRepository = AccountRepository(db.accountDao())

        setContent {
            UzStreamTheme {
                val vm: UzStreamViewModel = viewModel(
                    factory = UzStreamViewModel.Factory(repository)
                )
                val profileVm: ProfileViewModel = viewModel(
                    factory = ProfileViewModel.Factory(accountRepository)
                )
                UzStreamAppRoot(vm, profileVm)
            }
        }
    }

    private fun enableHighRefreshRate() {
        val displayManager = getSystemService(DisplayManager::class.java)
        val defaultDisplay = displayManager?.getDisplay(Display.DEFAULT_DISPLAY) ?: return
        val preferredMode = defaultDisplay.supportedModes
            .filter { it.physicalWidth == defaultDisplay.mode.physicalWidth && it.physicalHeight == defaultDisplay.mode.physicalHeight }
            .maxByOrNull { it.refreshRate }
            ?: return
        if (preferredMode.refreshRate >= 90f) {
            val params = window.attributes
            params.preferredDisplayModeId = preferredMode.modeId
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                params.preferredRefreshRate = preferredMode.refreshRate
            }
            window.attributes = params
        }
    }
}

private fun MainTab.icon(selected: Boolean): ImageVector = when (this) {
    MainTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    MainTab.LIVE_TV -> if (selected) Icons.Rounded.LiveTv else Icons.Outlined.LiveTv
    MainTab.MOVIES -> if (selected) Icons.Rounded.Movie else Icons.Outlined.Movie
    MainTab.LIBRARY -> if (selected) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder
    MainTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.PersonOutline
}

@Composable
private fun UzStreamAppRoot(
    vm: UzStreamViewModel,
    profileVm: ProfileViewModel,
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val liveChannels by vm.liveChannels.collectAsStateWithLifecycle()
    val setantaChannels by vm.setantaChannels.collectAsStateWithLifecycle()
    val brandChannelMatches by vm.brandChannelMatches.collectAsStateWithLifecycle()
    val uzbekChannels by vm.uzbekChannels.collectAsStateWithLifecycle()
    val globalChannels by vm.globalLiveChannels.collectAsStateWithLifecycle()
    val liveCategories by vm.liveCategories.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val favoriteIds by vm.favoriteIds.collectAsStateWithLifecycle()
    val watchHistory by vm.watchHistory.collectAsStateWithLifecycle()
    val playlists by vm.playlists.collectAsStateWithLifecycle()
    val allCatalogItems by vm.allCatalogItems.collectAsStateWithLifecycle()

    var selectedOscarMovie by remember { mutableStateOf<OscarMovieEntry?>(null) }
    var officialWebTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    val profileUiState by profileVm.uiState.collectAsStateWithLifecycle()
    val activeUser by profileVm.activeUser.collectAsStateWithLifecycle()
    val transactions by profileVm.transactions.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(vm) {
        vm.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(profileVm) {
        profileVm.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val liveMovieChannels = remember(liveChannels) {
        liveChannels.filter {
            it.category.equals("Kinolar", ignoreCase = true) ||
                it.category.equals("Movies", ignoreCase = true)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(bottom = if (!useRail) 90.dp else 12.dp),
                )
            },
        ) { _ ->
            Box(modifier = Modifier.fillMaxSize()) {
                Row(modifier = Modifier.fillMaxSize()) {
                if (useRail && uiState.activePlayerItem == null && !uiState.isSearchOpen) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        contentColor = TextPrimary,
                        modifier = Modifier.testTag("nav_rail"),
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = uiState.selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = { Icon(tab.icon(selected), contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = CinemaCrimson,
                                    indicatorColor = CinemaCrimson,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted,
                                ),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Crossfade(
                        targetState = uiState.selectedTab,
                        animationSpec = tween(durationMillis = 120),
                        label = "tab_crossfade",
                    ) { tab ->
                        when (tab) {
                            MainTab.HOME -> HomeScreen(
                                featuredMovies = vm.featuredMovies,
                                setantaChannels = setantaChannels,
                                brandChannelMatches = brandChannelMatches,
                                uzbekChannels = uzbekChannels,
                                globalChannels = globalChannels,
                                totalLiveCount = liveChannels.size,
                                watchHistory = watchHistory,
                                favorites = favorites,
                                favoriteIds = favoriteIds,
                                isRefreshing = uiState.isRefreshingChannels,
                                onPlayItem = vm::playItem,
                                onOpenDetail = vm::openDetail,
                                onSelectOscarMovie = { selectedOscarMovie = it },
                                onToggleFavorite = vm::toggleFavorite,
                                onAddSetantaUrl = { title -> vm.setDirectStreamDialogVisible(true, title) },
                                onOpenOfficialUrl = { title, url -> officialWebTarget = title to url },
                                onOpenSearch = vm::openSearch,
                                onRefresh = vm::refreshChannels,
                                onSeeAllLive = { vm.selectTab(MainTab.LIVE_TV) },
                                onSeeAllMovies = { vm.selectTab(MainTab.MOVIES) },
                            )

                            MainTab.LIVE_TV -> LiveTvScreen(
                                channels = liveChannels,
                                setantaChannels = setantaChannels,
                                brandChannelMatches = brandChannelMatches,
                                categories = liveCategories,
                                selectedCategory = uiState.selectedLiveCategory,
                                favoriteIds = favoriteIds,
                                isRefreshing = uiState.isRefreshingChannels,
                                onSelectCategory = vm::selectLiveCategory,
                                onPlayItem = vm::playItem,
                                onToggleFavorite = vm::toggleFavorite,
                                onAddSetantaUrl = { title -> vm.setDirectStreamDialogVisible(true, title) },
                                onOpenOfficialUrl = { title, url -> officialWebTarget = title to url },
                                onRefresh = vm::refreshChannels,
                                onOpenSearch = vm::openSearch,
                                onOpenAddPlaylist = { vm.setAddPlaylistDialogVisible(true) },
                            )

                            MainTab.MOVIES -> MoviesScreen(
                                movies = vm.featuredMovies,
                                liveMovieChannels = liveMovieChannels,
                                selectedGenre = uiState.selectedMovieGenre,
                                favoriteIds = favoriteIds,
                                onSelectGenre = vm::selectMovieGenre,
                                onPlayItem = vm::playItem,
                                onOpenDetail = vm::openDetail,
                                onSelectOscarMovie = { selectedOscarMovie = it },
                                onOpenSearch = vm::openSearch,
                            )

                            MainTab.LIBRARY -> LibraryScreen(
                                favorites = favorites,
                                watchHistory = watchHistory,
                                playlists = playlists,
                                onPlayItem = vm::playItem,
                                onToggleFavorite = vm::toggleFavorite,
                                onTogglePlaylist = vm::togglePlaylist,
                                onDeletePlaylist = vm::deleteCustomPlaylist,
                                onOpenAddPlaylist = { vm.setAddPlaylistDialogVisible(true) },
                                onOpenDirectStream = { vm.setDirectStreamDialogVisible(true) },
                                onClearHistory = vm::clearWatchHistory,
                            )

                            MainTab.PROFILE -> ProfileScreen(
                                user = activeUser,
                                transactions = transactions,
                                uiState = profileUiState,
                                onSetAuthMode = profileVm::setAuthMode,
                                onRegister = profileVm::register,
                                onLogin = profileVm::login,
                                onLogout = profileVm::logout,
                                onOpenLinkCard = { profileVm.setLinkCardDialogVisible(true) },
                                onUnlinkCard = profileVm::unlinkCard,
                                onOpenTopUp = { profileVm.setTopUpDialogVisible(true) },
                                onPurchasePlan = profileVm::purchasePlan,
                                onRedeemPromo = profileVm::redeemPromo,
                            )
                        }
                    }
                }
            }

            if (!useRail && uiState.activePlayerItem == null && !uiState.isSearchOpen) {
                LiquidGlassBottomDock(
                    selectedTab = uiState.selectedTab,
                    onSelectTab = vm::selectTab,
                    onOpenSearch = vm::openSearch,
                    onOpenAddPlaylist = { vm.setAddPlaylistDialogVisible(true) },
                    onOpenDirectStream = { vm.setDirectStreamDialogVisible(true) },
                    onRefreshChannels = vm::refreshChannels,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
            }
        }

        // Fullscreen Search Overlay
        AnimatedVisibility(
            visible = uiState.isSearchOpen,
            enter = fadeIn(tween(130)) + slideInVertically(tween(160)) { it / 10 },
            exit = fadeOut(tween(100)) + slideOutVertically(tween(120)) { it / 10 },
        ) {
            SearchScreen(
                query = uiState.searchQuery,
                filter = uiState.searchFilter,
                allItems = allCatalogItems,
                favoriteIds = favoriteIds,
                onQueryChange = vm::updateSearchQuery,
                onFilterChange = vm::updateSearchFilter,
                onClose = vm::closeSearch,
                onPlayItem = vm::playItem,
                onToggleFavorite = vm::toggleFavorite,
            )
        }

        // Fullscreen In-App Media3 Video Player Overlay
        AnimatedVisibility(
            visible = uiState.activePlayerItem != null,
            enter = fadeIn(tween(140)) + slideInVertically(tween(170)) { it / 12 },
            exit = fadeOut(tween(110)) + slideOutVertically(tween(130)) { it / 12 },
        ) {
            val activeItem = uiState.activePlayerItem
            if (activeItem != null) {
                VideoPlayerScreen(
                    item = activeItem,
                    startPositionMs = uiState.activePlayerStartPositionMs,
                    queueItems = remember(activeItem, liveChannels) { vm.queueForPlayer(activeItem) },
                    isFavorite = favoriteIds.contains(activeItem.id),
                    onClose = vm::closePlayer,
                    onSelectStream = vm::playItem,
                    onToggleFavorite = { vm.toggleFavorite(activeItem) },
                    onSaveProgress = vm::saveProgress,
                )
            }
        }

        // Movie / Channel Detail Sheet
        val detail = uiState.detailItem
        if (detail != null) {
            StreamDetailSheet(
                item = detail,
                isFavorite = favoriteIds.contains(detail.id),
                onDismiss = vm::closeDetail,
                onWatchNow = { vm.playItem(detail) },
                onToggleFavorite = { vm.toggleFavorite(detail) },
            )
        }

        if (uiState.showAddPlaylistDialog) {
            AddPlaylistDialog(
                onDismiss = { vm.setAddPlaylistDialogVisible(false) },
                onAdd = vm::addCustomPlaylist,
            )
        }

        if (uiState.showDirectStreamDialog) {
            DirectStreamDialog(
                initialTitle = uiState.directStreamPresetTitle,
                onDismiss = { vm.setDirectStreamDialogVisible(false) },
                onPlay = vm::playDirectUrl,
            )
        }

        if (profileUiState.showLinkCardDialog) {
            LinkCardDialog(
                onDismiss = { profileVm.setLinkCardDialogVisible(false) },
                onLink = profileVm::linkCard,
            )
        }

        if (profileUiState.showTopUpDialog) {
            val cardLabel = "${activeUser?.linkedCardBrand ?: "Karta"} •••• ${activeUser?.linkedCardLast4 ?: "----"}"
            TopUpBalanceDialog(
                cardLabel = cardLabel,
                onDismiss = { profileVm.setTopUpDialogVisible(false) },
                onTopUp = profileVm::topUpBalance,
            )
        }

        val oscar = selectedOscarMovie
        if (oscar != null) {
            OscarMovieSheet(
                movie = oscar,
                onDismiss = { selectedOscarMovie = null },
                onAddDirectUrl = { title -> vm.setDirectStreamDialogVisible(true, title) },
            )
        }

        val webTarget = officialWebTarget
        if (webTarget != null) {
            OfficialWebBrowserOverlay(
                title = webTarget.first,
                initialUrl = webTarget.second,
                onClose = { officialWebTarget = null },
            )
        }
    }
}
