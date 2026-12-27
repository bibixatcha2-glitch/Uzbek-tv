package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.StreamItem
import com.example.ui.components.LiveChannelCard
import com.example.ui.components.PopularGlobalBrandsRow
import com.example.ui.components.SetantaSportsSpotlight
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UzTurquoise

@Composable
fun LiveTvScreen(
    channels: List<StreamItem>,
    setantaChannels: List<StreamItem>,
    brandChannelMatches: Map<String, StreamItem>,
    categories: List<String>,
    selectedCategory: String,
    favoriteIds: Set<String>,
    isRefreshing: Boolean,
    onSelectCategory: (String) -> Unit,
    onPlayItem: (StreamItem) -> Unit,
    onToggleFavorite: (StreamItem) -> Unit,
    onAddSetantaUrl: (String) -> Unit,
    onOpenOfficialUrl: (String, String) -> Unit,
    onRefresh: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAddPlaylist: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val filtered = remember(channels, selectedCategory) {
        if (selectedCategory == "Barchasi") channels
        else channels.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(top = statusBarTop)
            .testTag("live_tv_screen"),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = stringResource(R.string.nav_live_tv),
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                )
                Text(
                    text = if (isRefreshing) {
                        "2000+ kanallar yuklanmoqda…"
                    } else {
                        "${filtered.size} ta jonli kanal tayyor"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenAddPlaylist,
                    modifier = Modifier.testTag("live_add_playlist_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.action_add_playlist),
                        tint = UzTurquoise,
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("live_refresh_button"),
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
                            tint = TextPrimary,
                        )
                    }
                }
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier.testTag("live_search_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = stringResource(R.string.cd_search),
                        tint = TextPrimary,
                    )
                }
            }
        }

        // Uzbek Category Pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(categories, key = { "cat_$it" }) { category ->
                val selected = category == selectedCategory
                val isUz = category == "O‘zbekiston" || category == "O‘zbekcha"
                val isSport = category == "Sport"
                FilterChip(
                    selected = selected,
                    onClick = { onSelectCategory(category) },
                    label = {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = ObsidianCard,
                        labelColor = TextSecondary,
                        selectedContainerColor = when {
                            isUz -> UzTurquoise.copy(alpha = 0.22f)
                            isSport -> CinemaGold.copy(alpha = 0.22f)
                            else -> CinemaCrimson
                        },
                        selectedLabelColor = when {
                            isUz -> UzTurquoise
                            isSport -> CinemaGold
                            else -> Color.White
                        },
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = ObsidianOutline,
                        selectedBorderColor = when {
                            isUz -> UzTurquoise
                            isSport -> CinemaGold
                            else -> CinemaCrimson
                        },
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("live_chip_${category.lowercase()}"),
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    color = ObsidianCard,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, ObsidianOutline),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LiveTv,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(44.dp),
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "$selectedCategory bo‘limida kanal topilmadi",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Pleylistlarni yangilang yoki o‘zingizning M3U havolangizni qo‘shing.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onRefresh,
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.action_refresh))
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 124.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                if (selectedCategory == "Barchasi" || selectedCategory == "Sport") {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "live_setanta_header") {
                        SetantaSportsSpotlight(
                            matchedSetantaChannels = setantaChannels,
                            onPlayStream = onPlayItem,
                            onAddSetantaUrl = onAddSetantaUrl,
                            onOpenOfficialUrl = onOpenOfficialUrl,
                            modifier = Modifier.padding(horizontal = 0.dp),
                        )
                    }
                }

                if (selectedCategory in setOf("Barchasi", "Sport", "Rossiya", "Yangiliklar", "Hujjatli")) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "live_brands_header") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Mashhur jahon kanallari va platformalar",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                            PopularGlobalBrandsRow(
                                matchedStreams = brandChannelMatches,
                                onPlayStream = onPlayItem,
                                onAddChannelUrl = onAddSetantaUrl,
                                onOpenOfficialUrl = onOpenOfficialUrl,
                                modifier = Modifier.padding(horizontal = 0.dp),
                            )
                        }
                    }
                }

                items(
                    items = filtered,
                    key = { it.id },
                    contentType = { "live_channel_card" },
                ) { channel ->
                    LiveChannelCard(
                        item = channel,
                        isFavorite = favoriteIds.contains(channel.id),
                        onClick = { onPlayItem(channel) },
                        onToggleFavorite = { onToggleFavorite(channel) },
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(
                        color = ObsidianCard.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.5.dp, ObsidianOutline),
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Text(
                            text = "Eslatma: Ochiq telekanallar (jumladan Rossiya, UK, AQSh, yangiliklar va hujjatli) iptv-org katalogidan olinadi. Setanta Sports 1/2, Discovery, Formula 1, WEC, HBO Max va Netflix pullik rasmiy xizmatlar bo‘lib, ularni rasmiy sayt/ilova yoki shaxsiy qonuniy M3U8 havola orqali ochishingiz mumkin.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
            }
        }
    }
}
