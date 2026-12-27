package com.example.data.model

import androidx.compose.runtime.Immutable

enum class MediaType {
    LIVE_TV,
    MOVIE,
}

enum class MainTab(val label: String) {
    HOME("Bosh sahifa"),
    LIVE_TV("Jonli TV"),
    MOVIES("Kinolar"),
    LIBRARY("Ro‘yxatim"),
    PROFILE("Profil"),
}

@Immutable
data class StreamItem(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val streamUrl: String,
    val fallbackUrl: String? = null,
    val logoUrl: String? = null,
    val localArtworkKey: String? = null,
    val category: String = "Umumiy",
    val mediaType: MediaType = MediaType.LIVE_TV,
    val description: String = "",
    val year: String = "",
    val durationLabel: String = "",
    val rating: String = "",
    val qualityBadge: String = "HD",
    val countryCode: String = "",
    val languageCode: String = "",
    val playlistName: String = "",
    val isLive: Boolean = mediaType == MediaType.LIVE_TV,
    val isPinnedSports: Boolean = false,
    val userAgent: String? = null,
    val referrer: String? = null,
)

@Immutable
data class WatchProgressInfo(
    val item: StreamItem,
    val positionMs: Long,
    val durationMs: Long,
    val lastWatchedAt: Long,
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) {
            (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
}

@Immutable
data class PlaylistSource(
    val id: String,
    val name: String,
    val url: String,
    val channelCount: Int = 0,
    val isEnabled: Boolean = true,
    val isBuiltIn: Boolean = false,
    val categoryHint: String = "Umumiy",
    val lastUpdatedAt: Long = 0L,
)
