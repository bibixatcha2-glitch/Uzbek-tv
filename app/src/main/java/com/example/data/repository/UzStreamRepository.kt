package com.example.data.repository

import com.example.data.catalog.DefaultCatalog
import com.example.data.local.FavoriteEntity
import com.example.data.local.PlaylistEntity
import com.example.data.local.UzStreamDao
import com.example.data.local.WatchHistoryEntity
import com.example.data.model.MediaType
import com.example.data.model.PlaylistSource
import com.example.data.model.StreamItem
import com.example.data.model.WatchProgressInfo
import com.example.data.parser.M3uParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.UUID
import java.util.concurrent.TimeUnit

data class PlaylistFetchResult(
    val channels: List<StreamItem>,
    val failedPlaylistNames: List<String>,
)

class UzStreamRepository(
    private val dao: UzStreamDao,
) {
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    val favorites: Flow<List<StreamItem>> = dao.observeFavorites().map { list ->
        list.map { it.toStreamItem() }
    }

    val watchHistory: Flow<List<WatchProgressInfo>> = dao.observeWatchHistory().map { list ->
        list.map {
            WatchProgressInfo(
                item = it.toStreamItem(),
                positionMs = it.positionMs,
                durationMs = it.durationMs,
                lastWatchedAt = it.lastWatchedAt,
            )
        }
    }

    val playlists: Flow<List<PlaylistSource>> = dao.observePlaylists().map { list ->
        list.map {
            PlaylistSource(
                id = it.id,
                name = it.name,
                url = it.url,
                channelCount = it.channelCount,
                isEnabled = it.isEnabled,
                isBuiltIn = it.isBuiltIn,
                categoryHint = it.categoryHint,
                lastUpdatedAt = it.lastUpdatedAt,
            )
        }
    }

    suspend fun ensureDefaultPlaylistsSeeded() {
        val entities = DefaultCatalog.builtInPlaylists.map {
            PlaylistEntity(
                id = it.id,
                name = it.name,
                url = it.url,
                channelCount = it.channelCount,
                isEnabled = it.isEnabled,
                isBuiltIn = true,
                categoryHint = it.categoryHint,
                lastUpdatedAt = 0L,
            )
        }
        dao.insertPlaylistsIfAbsent(entities)
    }

    suspend fun fetchEnabledPlaylists(sources: List<PlaylistSource>): PlaylistFetchResult =
        withContext(Dispatchers.IO) {
            val enabled = sources.filter { it.isEnabled }
            if (enabled.isEmpty()) {
                return@withContext PlaylistFetchResult(
                    channels = DefaultCatalog.builtInLiveChannels,
                    failedPlaylistNames = emptyList(),
                )
            }

            val failures = mutableListOf<String>()
            val fetchedLists = coroutineScope {
                enabled.map { source ->
                    async {
                        val maxItems = when {
                            source.url.endsWith("/index.m3u") -> 2500
                            source.categoryHint == "O‘zbekiston" || source.categoryHint == "O‘zbekcha" -> 500
                            source.categoryHint == "Rossiya" -> 600
                            source.categoryHint in setOf("Turkiya", "Qozog‘iston", "Koreya") -> 400
                            source.url.endsWith("/uk.m3u") || source.url.endsWith("/us.m3u") -> 500
                            source.categoryHint == "Sport" -> 400
                            !source.isBuiltIn -> 1500
                            else -> 350
                        }
                        val result = runCatching {
                            val req = Request.Builder()
                                .url(source.url)
                                .header("User-Agent", "UzStream/1.2 (Android IPTV Player)")
                                .build()
                            httpClient.newCall(req).execute().use { response ->
                                if (!response.isSuccessful) {
                                    error("HTTP ${response.code}")
                                }
                                val body = response.body?.string().orEmpty()
                                val defaultCountry = when {
                                    source.categoryHint == "O‘zbekiston" -> "UZ"
                                    source.categoryHint == "Rossiya" -> "RU"
                                    source.categoryHint == "Turkiya" -> "TR"
                                    source.categoryHint == "Qozog‘iston" -> "KZ"
                                    source.categoryHint == "Koreya" -> "KR"
                                    source.url.endsWith("/uk.m3u") -> "GB"
                                    source.url.endsWith("/us.m3u") -> "US"
                                    else -> ""
                                }
                                M3uParser.parse(
                                    rawContent = body,
                                    playlistName = source.name,
                                    defaultCategory = source.categoryHint,
                                    defaultCountry = defaultCountry,
                                    defaultLanguage = if (source.categoryHint == "O‘zbekcha" || source.categoryHint == "O‘zbekiston") "uzb" else "",
                                    maxItems = maxItems,
                                )
                            }
                        }
                        result.onSuccess { list ->
                            dao.updatePlaylistMeta(source.id, list.size, System.currentTimeMillis())
                        }.onFailure {
                            synchronized(failures) { failures.add(source.name) }
                        }
                        result.getOrDefault(emptyList())
                    }
                }.awaitAll()
            }

            val combined = mutableListOf<StreamItem>()
            val seenUrls = HashSet<String>()

            // Prioritize Setanta Sports, Uzbekistan / Uzbek language, requested famous channels, then Sport, then global 2000+
            val allParsed = fetchedLists.flatten()
            val sorted = allParsed.sortedWith(
                compareByDescending<StreamItem> { it.title.contains("setanta", ignoreCase = true) }
                    .thenByDescending { it.countryCode == "UZ" || it.languageCode == "uzb" || it.languageCode == "uz" }
                    .thenByDescending { it.isPinnedSports }
                    .thenByDescending { it.category == "Sport" }
            )

            sorted.forEach { item ->
                if (seenUrls.add(item.streamUrl)) {
                    combined.add(item)
                }
            }

            // Always include verified fallback public live channels
            DefaultCatalog.builtInLiveChannels.forEach { fallback ->
                if (seenUrls.add(fallback.streamUrl)) {
                    combined.add(fallback)
                }
            }

            PlaylistFetchResult(
                channels = combined,
                failedPlaylistNames = failures,
            )
        }

    suspend fun toggleFavorite(item: StreamItem, isCurrentlyFavorite: Boolean) {
        if (isCurrentlyFavorite) {
            dao.deleteFavoriteById(item.id)
        } else {
            dao.insertFavorite(
                FavoriteEntity(
                    id = item.id,
                    title = item.title,
                    subtitle = item.subtitle,
                    streamUrl = item.streamUrl,
                    fallbackUrl = item.fallbackUrl,
                    logoUrl = item.logoUrl,
                    localArtworkKey = item.localArtworkKey,
                    category = item.category,
                    mediaType = item.mediaType.name,
                    description = item.description,
                    year = item.year,
                    durationLabel = item.durationLabel,
                    rating = item.rating,
                    qualityBadge = item.qualityBadge,
                    countryCode = item.countryCode,
                    playlistName = item.playlistName,
                    isLive = item.isLive,
                    addedAt = System.currentTimeMillis(),
                )
            )
        }
    }

    suspend fun saveWatchProgress(item: StreamItem, positionMs: Long, durationMs: Long) {
        dao.upsertWatchHistory(
            WatchHistoryEntity(
                id = item.id,
                title = item.title,
                subtitle = item.subtitle,
                streamUrl = item.streamUrl,
                fallbackUrl = item.fallbackUrl,
                logoUrl = item.logoUrl,
                localArtworkKey = item.localArtworkKey,
                category = item.category,
                mediaType = item.mediaType.name,
                description = item.description,
                year = item.year,
                durationLabel = item.durationLabel,
                rating = item.rating,
                qualityBadge = item.qualityBadge,
                countryCode = item.countryCode,
                playlistName = item.playlistName,
                isLive = item.isLive,
                positionMs = positionMs.coerceAtLeast(0L),
                durationMs = durationMs.coerceAtLeast(0L),
                lastWatchedAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun getSavedPositionMs(itemId: String): Long {
        val entry = dao.getWatchHistoryById(itemId) ?: return 0L
        if (entry.durationMs > 0L && entry.positionMs > entry.durationMs - 15_000L) {
            return 0L
        }
        return entry.positionMs
    }

    suspend fun clearHistory() = dao.clearWatchHistory()

    suspend fun setPlaylistEnabled(playlistId: String, enabled: Boolean) {
        dao.setPlaylistEnabled(playlistId, enabled)
    }

    suspend fun addCustomPlaylist(name: String, url: String) {
        val cleanName = name.trim().ifBlank { "Shaxsiy IPTV" }
        val cleanUrl = url.trim()
        require(M3uParser.isSupportedStreamUrl(cleanUrl)) {
            "To‘g‘ri http:// yoki https:// havolasini kiriting"
        }
        dao.upsertPlaylist(
            PlaylistEntity(
                id = "custom_${UUID.randomUUID().toString().take(8)}",
                name = cleanName,
                url = cleanUrl,
                channelCount = 0,
                isEnabled = true,
                isBuiltIn = false,
                categoryHint = "Shaxsiy",
                lastUpdatedAt = 0L,
            )
        )
    }

    suspend fun deleteCustomPlaylist(playlistId: String) {
        dao.deleteCustomPlaylist(playlistId)
    }

    private fun FavoriteEntity.toStreamItem(): StreamItem = StreamItem(
        id = id,
        title = title,
        subtitle = subtitle,
        streamUrl = streamUrl,
        fallbackUrl = fallbackUrl,
        logoUrl = logoUrl,
        localArtworkKey = localArtworkKey,
        category = category,
        mediaType = if (mediaType == MediaType.MOVIE.name) MediaType.MOVIE else MediaType.LIVE_TV,
        description = description,
        year = year,
        durationLabel = durationLabel,
        rating = rating,
        qualityBadge = qualityBadge,
        countryCode = countryCode,
        playlistName = playlistName,
        isLive = isLive,
        isPinnedSports = title.contains("setanta", ignoreCase = true),
    )

    private fun WatchHistoryEntity.toStreamItem(): StreamItem = StreamItem(
        id = id,
        title = title,
        subtitle = subtitle,
        streamUrl = streamUrl,
        fallbackUrl = fallbackUrl,
        logoUrl = logoUrl,
        localArtworkKey = localArtworkKey,
        category = category,
        mediaType = if (mediaType == MediaType.MOVIE.name) MediaType.MOVIE else MediaType.LIVE_TV,
        description = description,
        year = year,
        durationLabel = durationLabel,
        rating = rating,
        qualityBadge = qualityBadge,
        countryCode = countryCode,
        playlistName = playlistName,
        isLive = isLive,
        isPinnedSports = title.contains("setanta", ignoreCase = true),
    )
}
