package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.DefaultCatalog
import com.example.data.catalog.FeaturedGlobalCatalog
import com.example.data.model.MainTab
import com.example.data.model.MediaType
import com.example.data.model.PlaylistSource
import com.example.data.model.StreamItem
import com.example.data.model.WatchProgressInfo
import com.example.data.parser.M3uParser
import com.example.data.repository.UzStreamRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SearchFilter(val label: String) {
    ALL("Barchasi"),
    LIVE_TV("Jonli TV"),
    MOVIES("Kinolar"),
}

data class UzStreamUiState(
    val selectedTab: MainTab = MainTab.HOME,
    val isRefreshingChannels: Boolean = false,
    val hasLoadedOnce: Boolean = false,
    val selectedLiveCategory: String = "Barchasi",
    val selectedMovieGenre: String = "Barchasi",
    val isSearchOpen: Boolean = false,
    val searchQuery: String = "",
    val searchFilter: SearchFilter = SearchFilter.ALL,
    val detailItem: StreamItem? = null,
    val activePlayerItem: StreamItem? = null,
    val activePlayerStartPositionMs: Long = 0L,
    val showAddPlaylistDialog: Boolean = false,
    val showDirectStreamDialog: Boolean = false,
    val directStreamPresetTitle: String = "",
    val failedPlaylists: List<String> = emptyList(),
)

class UzStreamViewModel(
    private val repository: UzStreamRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UzStreamUiState())
    val uiState: StateFlow<UzStreamUiState> = _uiState.asStateFlow()

    private val _liveChannels = MutableStateFlow<List<StreamItem>>(DefaultCatalog.builtInLiveChannels)
    val liveChannels: StateFlow<List<StreamItem>> = _liveChannels.asStateFlow()

    val featuredMovies: List<StreamItem> = DefaultCatalog.featuredMovies

    val favorites: StateFlow<List<StreamItem>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteIds: StateFlow<Set<String>> = favorites
        .map { list -> list.mapTo(HashSet(list.size)) { it.id } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val watchHistory: StateFlow<List<WatchProgressInfo>> = repository.watchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<PlaylistSource>> = repository.playlists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DefaultCatalog.builtInPlaylists)

    val allCatalogItems: StateFlow<List<StreamItem>> = combine(
        _liveChannels,
        favorites,
    ) { channels, favs ->
        val seen = HashSet<String>(featuredMovies.size + channels.size + favs.size)
        buildList {
            featuredMovies.forEach { if (seen.add(it.id)) add(it) }
            channels.forEach { if (seen.add(it.id)) add(it) }
            favs.forEach { if (seen.add(it.id)) add(it) }
        }
    }
        .flowOn(kotlinx.coroutines.Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), featuredMovies + DefaultCatalog.builtInLiveChannels)

    val liveCategories: StateFlow<List<String>> = _liveChannels
        .map { list ->
            val discovered = list.mapTo(LinkedHashSet()) { it.category }
            val priority = listOf(
                "O‘zbekiston",
                "O‘zbekcha",
                "Sport",
                "Rossiya",
                "Turkiya",
                "Qozog‘iston",
                "Koreya",
                "Yangiliklar",
                "Kinolar",
                "Ko‘ngilochar",
                "Hujjatli",
                "Bolalar",
                "Musiqa",
                "Shaxsiy",
                "Umumiy",
            )
            val ordered = priority.filter { it in discovered } + discovered.filter { it !in priority }.sorted()
            listOf("Barchasi") + ordered
        }
        .flowOn(kotlinx.coroutines.Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            listOf("Barchasi", "O‘zbekiston", "O‘zbekcha", "Sport", "Rossiya", "Yangiliklar", "Kinolar"),
        )

    val setantaChannels: StateFlow<List<StreamItem>> = combine(_liveChannels, favorites) { channels, favs ->
        (channels + favs)
            .filter { it.title.contains("setanta", ignoreCase = true) }
            .distinctBy { it.streamUrl }
    }
        .flowOn(kotlinx.coroutines.Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val brandChannelMatches: StateFlow<Map<String, StreamItem>> = combine(_liveChannels, favorites) { channels, favs ->
        val pool = (favs + channels)
        buildMap {
            FeaturedGlobalCatalog.requestedChannels.forEach { brand ->
                val match = pool.firstOrNull { item ->
                    val lower = item.title.lowercase()
                    brand.keywords.any { kw -> lower.contains(kw) }
                }
                if (match != null) {
                    put(brand.id, match)
                }
            }
        }
    }
        .flowOn(kotlinx.coroutines.Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val uzbekChannels: StateFlow<List<StreamItem>> = _liveChannels
        .map { list ->
            list.filter {
                it.countryCode.equals("UZ", ignoreCase = true) ||
                    it.languageCode.equals("uzb", ignoreCase = true) ||
                    it.languageCode.equals("uz", ignoreCase = true) ||
                    it.category.equals("O‘zbekiston", ignoreCase = true) ||
                    it.category.equals("O‘zbekcha", ignoreCase = true)
            }
        }
        .flowOn(kotlinx.coroutines.Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val globalLiveChannels: StateFlow<List<StreamItem>> = _liveChannels
        .map { list ->
            list.filterNot {
                it.countryCode.equals("UZ", ignoreCase = true) ||
                    it.languageCode.equals("uzb", ignoreCase = true) ||
                    it.category.equals("O‘zbekiston", ignoreCase = true)
            }
        }
        .flowOn(kotlinx.coroutines.Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DefaultCatalog.builtInLiveChannels)

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultPlaylistsSeeded()
            val initialPlaylists = repository.playlists.first { it.isNotEmpty() }
            refreshChannelsInternal(initialPlaylists, showSuccessToast = false)
        }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(selectedTab = tab, isSearchOpen = false) }
    }

    fun selectLiveCategory(category: String) {
        _uiState.update { it.copy(selectedLiveCategory = category) }
    }

    fun selectMovieGenre(genre: String) {
        _uiState.update { it.copy(selectedMovieGenre = genre) }
    }

    fun openSearch() {
        _uiState.update { it.copy(isSearchOpen = true) }
    }

    fun closeSearch() {
        _uiState.update { it.copy(isSearchOpen = false, searchQuery = "") }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateSearchFilter(filter: SearchFilter) {
        _uiState.update { it.copy(searchFilter = filter) }
    }

    fun openDetail(item: StreamItem) {
        _uiState.update { it.copy(detailItem = item) }
    }

    fun closeDetail() {
        _uiState.update { it.copy(detailItem = null) }
    }

    fun playItem(item: StreamItem) {
        viewModelScope.launch {
            val savedPos = if (item.isLive) 0L else repository.getSavedPositionMs(item.id)
            _uiState.update {
                it.copy(
                    detailItem = null,
                    isSearchOpen = false,
                    activePlayerItem = item,
                    activePlayerStartPositionMs = savedPos,
                )
            }
        }
    }

    fun closePlayer() {
        _uiState.update { it.copy(activePlayerItem = null, activePlayerStartPositionMs = 0L) }
    }

    fun saveProgress(item: StreamItem, positionMs: Long, durationMs: Long) {
        viewModelScope.launch {
            repository.saveWatchProgress(item, positionMs, durationMs)
        }
    }

    fun toggleFavorite(item: StreamItem) {
        viewModelScope.launch {
            val currentlySaved = favoriteIds.value.contains(item.id)
            repository.toggleFavorite(item, currentlySaved)
            _events.emit(
                if (currentlySaved) "Ro‘yxatdan olib tashlandi" else "Saqlanganlarga qo‘shildi"
            )
        }
    }

    fun refreshChannels() {
        viewModelScope.launch {
            val currentPlaylists = playlists.value
            refreshChannelsInternal(currentPlaylists, showSuccessToast = true)
        }
    }

    private suspend fun refreshChannelsInternal(
        sources: List<PlaylistSource>,
        showSuccessToast: Boolean,
    ) {
        _uiState.update { it.copy(isRefreshingChannels = true) }
        val result = repository.fetchEnabledPlaylists(sources)
        _liveChannels.value = result.channels
        _uiState.update {
            it.copy(
                isRefreshingChannels = false,
                hasLoadedOnce = true,
                failedPlaylists = result.failedPlaylistNames,
            )
        }
        if (showSuccessToast) {
            if (result.failedPlaylistNames.isEmpty()) {
                _events.emit("${result.channels.size} ta jonli kanal yuklandi")
            } else {
                _events.emit("${result.channels.size} ta kanal yuklandi (${result.failedPlaylistNames.size} ta manba band)")
            }
        }
    }

    fun togglePlaylist(source: PlaylistSource, enabled: Boolean) {
        viewModelScope.launch {
            repository.setPlaylistEnabled(source.id, enabled)
            val updated = repository.playlists.first()
            refreshChannelsInternal(updated, showSuccessToast = false)
            _events.emit(
                if (enabled) "${source.name} yoqildi" else "${source.name} o‘chirildi"
            )
        }
    }

    fun setAddPlaylistDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showAddPlaylistDialog = visible) }
    }

    fun addCustomPlaylist(name: String, url: String) {
        val trimmedUrl = url.trim()
        if (!M3uParser.isSupportedStreamUrl(trimmedUrl)) {
            viewModelScope.launch { _events.emit("To‘g‘ri http:// yoki https:// M3U havolasini kiriting") }
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.addCustomPlaylist(name, trimmedUrl)
            }.onSuccess {
                _uiState.update { it.copy(showAddPlaylistDialog = false) }
                val updated = repository.playlists.first()
                refreshChannelsInternal(updated, showSuccessToast = true)
            }.onFailure { err ->
                _events.emit(err.message ?: "Pleylist qo‘shib bo‘lmadi")
            }
        }
    }

    fun deleteCustomPlaylist(source: PlaylistSource) {
        viewModelScope.launch {
            repository.deleteCustomPlaylist(source.id)
            val updated = repository.playlists.first()
            refreshChannelsInternal(updated, showSuccessToast = false)
            _events.emit("${source.name} o‘chirildi")
        }
    }

    fun setDirectStreamDialogVisible(visible: Boolean, presetTitle: String = "") {
        _uiState.update {
            it.copy(
                showDirectStreamDialog = visible,
                directStreamPresetTitle = if (visible) presetTitle else "",
            )
        }
    }

    fun playDirectUrl(title: String, url: String, isLive: Boolean, saveToFavorites: Boolean = false) {
        val cleanUrl = url.trim()
        if (!M3uParser.isSupportedStreamUrl(cleanUrl)) {
            viewModelScope.launch { _events.emit("To‘g‘ri http:// yoki https:// oqim havolasini kiriting") }
            return
        }
        val finalTitle = title.trim().ifBlank { "Shaxsiy efir" }
        val isSetanta = finalTitle.contains("setanta", ignoreCase = true)
        val item = StreamItem(
            id = if (isSetanta) "setanta_${finalTitle.lowercase().replace(" ", "_")}" else "direct_${cleanUrl.hashCode()}",
            title = finalTitle,
            subtitle = if (isLive) "Shaxsiy jonli efir" else "To‘g‘ridan-to‘g‘ri video",
            streamUrl = cleanUrl,
            category = if (isSetanta) "Sport" else "Shaxsiy",
            mediaType = if (isLive) MediaType.LIVE_TV else MediaType.MOVIE,
            description = "Foydalanuvchi tomonidan qo‘shilgan oqim: $cleanUrl",
            qualityBadge = if (isLive) "JONLI HD" else "HD",
            playlistName = "Shaxsiy havola",
            isLive = isLive,
            isPinnedSports = isSetanta,
        )
        viewModelScope.launch {
            if (saveToFavorites || isSetanta) {
                repository.toggleFavorite(item, isCurrentlyFavorite = false)
            }
            _uiState.update {
                it.copy(
                    showDirectStreamDialog = false,
                    directStreamPresetTitle = "",
                    activePlayerItem = item,
                    activePlayerStartPositionMs = 0L,
                )
            }
        }
    }

    fun clearWatchHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _events.emit("Ko‘rish tarixi tozalandi")
        }
    }

    fun queueForPlayer(current: StreamItem): List<StreamItem> {
        val pool = if (current.mediaType == MediaType.MOVIE) {
            featuredMovies
        } else {
            val uz = uzbekChannels.value
            val sameCategory = _liveChannels.value.filter { it.category == current.category }
            (setantaChannels.value + sameCategory + uz + DefaultCatalog.builtInLiveChannels).distinctBy { it.id }
        }
        return pool.filter { it.id != current.id }.take(24)
    }

    class Factory(private val repository: UzStreamRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return UzStreamViewModel(repository) as T
        }
    }
}
