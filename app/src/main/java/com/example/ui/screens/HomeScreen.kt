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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.catalog.OscarMovieEntry
import com.example.data.model.StreamItem
import com.example.data.model.WatchProgressInfo
import com.example.ui.components.LiveChannelCard
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.MovieBackdropCard
import com.example.ui.components.OscarTopMoviesRow
import com.example.ui.components.PopularGlobalBrandsRow
import com.example.ui.components.QualityBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SetantaSportsSpotlight
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UzTurquoise

@Composable
fun HomeScreen(
    featuredMovies: List<StreamItem>,
    setantaChannels: List<StreamItem>,
    brandChannelMatches: Map<String, StreamItem>,
    uzbekChannels: List<StreamItem>,
    globalChannels: List<StreamItem>,
    totalLiveCount: Int,
    watchHistory: List<WatchProgressInfo>,
    favorites: List<StreamItem>,
    favoriteIds: Set<String>,
    isRefreshing: Boolean,
    onPlayItem: (StreamItem) -> Unit,
    onOpenDetail: (StreamItem) -> Unit,
    onSelectOscarMovie: (OscarMovieEntry) -> Unit,
    onToggleFavorite: (StreamItem) -> Unit,
    onAddSetantaUrl: (String) -> Unit,
    onOpenOfficialUrl: (String, String) -> Unit,
    onOpenSearch: () -> Unit,
    onRefresh: () -> Unit,
    onSeeAllLive: () -> Unit,
    onSeeAllMovies: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val heroItems = remember(featuredMovies) { featuredMovies.take(3) }
    var activeHeroIdx by remember { mutableIntStateOf(0) }
    val heroItem = heroItems.getOrNull(activeHeroIdx) ?: featuredMovies.first()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 124.dp),
    ) {
        // Full-bleed Hero Showcase
        item(key = "hero_banner") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(445.dp),
            ) {
                val heroRes = when (activeHeroIdx) {
                    0 -> R.drawable.img_hero_uzstream
                    1 -> R.drawable.img_movie_sintel
                    else -> R.drawable.img_movie_tos
                }
                val previewPainter = if (LocalInspectionMode.current) painterResource(heroRes) else null
                AsyncImage(
                    model = heroRes,
                    contentDescription = heroItem.title,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to ObsidianBg.copy(alpha = 0.72f),
                                0.25f to Color.Transparent,
                                0.6f to ObsidianBg.copy(alpha = 0.45f),
                                1f to ObsidianBg,
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0f to ObsidianBg.copy(alpha = 0.85f),
                                0.55f to Color.Transparent,
                                1f to Color.Transparent,
                            )
                        )
                )

                // Top floating brand bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = statusBarTop + 8.dp, start = 16.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(CinemaCrimson),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("home_refresh_button"),
                        ) {
                            if (isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = UzTurquoise,
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.action_refresh),
                                    tint = Color.White,
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier.testTag("home_search_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.cd_search),
                                tint = Color.White,
                            )
                        }
                    }
                }

                // Bottom hero copy + actions
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (activeHeroIdx == 0) {
                            LivePulseBadge(text = if (totalLiveCount >= 100) "$totalLiveCount+ KANAL" else "O‘ZBEK & JAHON")
                        }
                        QualityBadge(text = heroItem.qualityBadge)
                        Text(
                            text = "${heroItem.category} • ${heroItem.year}",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary,
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = if (activeHeroIdx == 0) "O‘zbekiston va Dunyo TV" else heroItem.title,
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = if (activeHeroIdx == 0) {
                            "Barcha O‘zbekiston kanallari, Setanta Sports 1 va 2, 2000+ jahon telekanallari hamda HD filmlar."
                        } else {
                            heroItem.description
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = { onPlayItem(heroItem) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("hero_watch_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CinemaCrimson,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.action_watch_now))
                        }

                        val isFav = favoriteIds.contains(heroItem.id)
                        OutlinedButton(
                            onClick = { onToggleFavorite(heroItem) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("hero_list_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (isFav) CinemaGold else Color.White.copy(alpha = 0.35f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = ObsidianBg.copy(alpha = 0.45f),
                            ),
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = null,
                                tint = if (isFav) CinemaGold else Color.White,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isFav) stringResource(R.string.action_in_list) else stringResource(R.string.action_add_list),
                                color = if (isFav) CinemaGold else Color.White,
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        heroItems.forEachIndexed { idx, _ ->
                            val selected = idx == activeHeroIdx
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { activeHeroIdx = idx }
                                    .padding(horizontal = 6.dp, vertical = 14.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .height(4.dp)
                                        .width(if (selected) 24.dp else 8.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) CinemaCrimson else Color.White.copy(alpha = 0.38f))
                                )
                            }
                        }
                    }
                }
            }
        }

        // Priority Spotlight: Setanta Sports 1 & 2
        item(key = "section_setanta") {
            Spacer(Modifier.height(8.dp))
            SectionHeader(
                title = stringResource(R.string.section_setanta_sports),
                actionLabel = "Sport",
                onActionClick = onSeeAllLive,
            )
            Spacer(Modifier.height(10.dp))
            SetantaSportsSpotlight(
                matchedSetantaChannels = setantaChannels,
                onPlayStream = onPlayItem,
                onAddSetantaUrl = onAddSetantaUrl,
                onOpenOfficialUrl = onOpenOfficialUrl,
            )
        }

        // Mashhur jahon kanallari va platformalar (Russia 1/24, Perviy, Discovery, CNN, BBC, F1, WEC, HBO Max, Netflix)
        item(key = "section_global_brands") {
            Spacer(Modifier.height(22.dp))
            SectionHeader(
                title = "Mashhur kanallar va platformalar",
                actionLabel = "Barchasi",
                onActionClick = onSeeAllLive,
            )
            Spacer(Modifier.height(10.dp))
            PopularGlobalBrandsRow(
                matchedStreams = brandChannelMatches,
                onPlayStream = onPlayItem,
                onAddChannelUrl = onAddSetantaUrl,
                onOpenOfficialUrl = onOpenOfficialUrl,
            )
        }

        // Continue Watching Carousel
        if (watchHistory.isNotEmpty()) {
            item(key = "section_continue") {
                Spacer(Modifier.height(22.dp))
                SectionHeader(title = stringResource(R.string.section_continue_watching))
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(watchHistory.take(8), key = { "hist_${it.item.id}" }) { progress ->
                        MovieBackdropCard(
                            item = progress.item,
                            isFavorite = favoriteIds.contains(progress.item.id),
                            onClick = { onPlayItem(progress.item) },
                            onPlayClick = { onPlayItem(progress.item) },
                            progressFraction = if (progress.item.isLive) null else progress.progressFraction,
                            modifier = Modifier.width(230.dp),
                        )
                    }
                }
            }
        }

        // Uzbekistan Live TV Section
        item(key = "section_uzbek") {
            Spacer(Modifier.height(24.dp))
            SectionHeader(
                title = stringResource(R.string.section_uzbek_tv),
                actionLabel = if (uzbekChannels.isNotEmpty()) "${uzbekChannels.size} ta" else "Barchasi",
                onActionClick = onSeeAllLive,
            )
            Spacer(Modifier.height(10.dp))
            if (uzbekChannels.isEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("uzbek_empty_banner"),
                    color = ObsidianCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, UzTurquoise.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(UzTurquoise.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tv,
                                contentDescription = null,
                                tint = UzTurquoise,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isRefreshing) "O‘zbekiston kanallari yuklanmoqda…" else "O‘zbekiston jonli kanallari",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                            Text(
                                text = "O‘zbekiston va o‘zbek tilidagi barcha ochiq kanallar iptv-org manbasidan yuklanadi.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                        }
                        IconButton(onClick = onRefresh) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.action_refresh),
                                tint = UzTurquoise,
                            )
                        }
                    }
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(uzbekChannels.take(20), key = { "uz_${it.id}" }) { channel ->
                        LiveChannelCard(
                            item = channel,
                            isFavorite = favoriteIds.contains(channel.id),
                            onClick = { onPlayItem(channel) },
                            onToggleFavorite = { onToggleFavorite(channel) },
                            modifier = Modifier.width(172.dp),
                        )
                    }
                }
            }
        }

        // Oskar g‘oliblari va TOP kinolar (O‘zbekcha qidiruv + M3U8)
        item(key = "section_oscar_movies") {
            Spacer(Modifier.height(26.dp))
            SectionHeader(
                title = "Oskar g‘oliblari (O‘zbekcha)",
                actionLabel = "Kinolar",
                onActionClick = onSeeAllMovies,
            )
            Spacer(Modifier.height(10.dp))
            OscarTopMoviesRow(
                onSelectMovie = onSelectOscarMovie,
            )
        }

        // Featured Cinema (Open Movies)
        item(key = "section_movies") {
            Spacer(Modifier.height(26.dp))
            SectionHeader(
                title = stringResource(R.string.section_featured_movies),
                actionLabel = "Barchasi",
                onActionClick = onSeeAllMovies,
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(featuredMovies, key = { "feat_${it.id}" }) { movie ->
                    MovieBackdropCard(
                        item = movie,
                        isFavorite = favoriteIds.contains(movie.id),
                        onClick = { onOpenDetail(movie) },
                        onPlayClick = { onPlayItem(movie) },
                        modifier = Modifier.width(268.dp),
                    )
                }
            }
        }

        // Global 2000+ Live Channels
        item(key = "section_world") {
            Spacer(Modifier.height(26.dp))
            SectionHeader(
                title = if (globalChannels.size >= 100) {
                    "Dunyo kanallari (${globalChannels.size})"
                } else {
                    stringResource(R.string.section_world_live)
                },
                actionLabel = "Ko‘rish",
                onActionClick = onSeeAllLive,
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(globalChannels.take(18), key = { "glob_${it.id}" }) { channel ->
                    LiveChannelCard(
                        item = channel,
                        isFavorite = favoriteIds.contains(channel.id),
                        onClick = { onPlayItem(channel) },
                        onToggleFavorite = { onToggleFavorite(channel) },
                        modifier = Modifier.width(172.dp),
                    )
                }
            }
        }

        // Watchlist Preview
        if (favorites.isNotEmpty()) {
            item(key = "section_saved") {
                Spacer(Modifier.height(26.dp))
                SectionHeader(title = stringResource(R.string.section_my_list))
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(favorites.take(12), key = { "fav_row_${it.id}" }) { item ->
                        LiveChannelCard(
                            item = item,
                            isFavorite = true,
                            onClick = { onPlayItem(item) },
                            onToggleFavorite = { onToggleFavorite(item) },
                            modifier = Modifier.width(172.dp),
                        )
                    }
                }
            }
        }
    }
}
