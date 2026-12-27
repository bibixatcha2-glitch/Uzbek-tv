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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PlaylistSource
import com.example.data.model.StreamItem
import com.example.data.model.WatchProgressInfo
import com.example.ui.components.LiveChannelCard
import com.example.ui.components.MovieBackdropCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.LiveTeal
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UzTurquoise

@Composable
fun LibraryScreen(
    favorites: List<StreamItem>,
    watchHistory: List<WatchProgressInfo>,
    playlists: List<PlaylistSource>,
    onPlayItem: (StreamItem) -> Unit,
    onToggleFavorite: (StreamItem) -> Unit,
    onTogglePlaylist: (PlaylistSource, Boolean) -> Unit,
    onDeletePlaylist: (PlaylistSource) -> Unit,
    onOpenAddPlaylist: () -> Unit,
    onOpenDirectStream: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(top = statusBarTop)
            .testTag("library_screen"),
        contentPadding = PaddingValues(bottom = 124.dp),
    ) {
        item(key = "library_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    text = stringResource(R.string.nav_library),
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Saqlangan kanallar, tarix va IPTV pleylistlar",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
        }

        item(key = "iptv_tools") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = onOpenAddPlaylist,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("library_add_playlist_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("M3U qo‘shish", maxLines = 1)
                }

                OutlinedButton(
                    onClick = onOpenDirectStream,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("library_direct_stream_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, UzTurquoise.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                    Icon(
                        Icons.Rounded.Link,
                        contentDescription = null,
                        tint = UzTurquoise,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("URL ochish", color = UzTurquoise, maxLines = 1)
                }
            }
        }

        item(key = "saved_section") {
            Spacer(Modifier.height(24.dp))
            SectionHeader(title = stringResource(R.string.section_my_list))
            Spacer(Modifier.height(10.dp))
            if (favorites.isEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    color = ObsidianCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.6f)),
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = null,
                            tint = CinemaGold,
                            modifier = Modifier.size(28.dp),
                        )
                        Column {
                            Text(
                                text = "Saqlanganlar ro‘yxati bo‘sh",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                            Text(
                                text = "Sevimli kanal yoki filmni belgilab, tezda topish uchun shu yerga saqlang.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(favorites, key = { "lib_fav_${it.id}" }) { item ->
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

        if (watchHistory.isNotEmpty()) {
            item(key = "history_section") {
                Spacer(Modifier.height(24.dp))
                SectionHeader(
                    title = "Yaqinda ko‘rilganlar",
                    actionLabel = "Tozalash",
                    onActionClick = onClearHistory,
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(watchHistory.take(10), key = { "lib_hist_${it.item.id}" }) { info ->
                        MovieBackdropCard(
                            item = info.item,
                            isFavorite = favorites.any { it.id == info.item.id },
                            onClick = { onPlayItem(info.item) },
                            onPlayClick = { onPlayItem(info.item) },
                            progressFraction = if (info.item.isLive) null else info.progressFraction,
                            modifier = Modifier.width(220.dp),
                        )
                    }
                }
            }
        }

        item(key = "playlists_header") {
            Spacer(Modifier.height(26.dp))
            SectionHeader(title = "IPTV manbalari (2000+ kanal)")
            Spacer(Modifier.height(4.dp))
            Text(
                text = "O‘zbekiston, o‘zbek tili, sport va jahon kanallarini yoqing yoki shaxsiy M3U havolangizni qo‘shing.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(Modifier.height(10.dp))
        }

        items(playlists, key = { "pl_${it.id}" }) { source ->
            val isUz = source.categoryHint == "O‘zbekiston" || source.categoryHint == "O‘zbekcha"
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp),
                color = ObsidianCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    if (source.isEnabled && isUz) UzTurquoise.copy(alpha = 0.45f) else ObsidianOutline.copy(alpha = 0.6f),
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                color = when {
                                    isUz -> UzTurquoise.copy(alpha = 0.16f)
                                    source.categoryHint == "Sport" || !source.isBuiltIn -> CinemaGold.copy(alpha = 0.16f)
                                    else -> LiveTeal.copy(alpha = 0.14f)
                                },
                                shape = RoundedCornerShape(10.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (source.isBuiltIn) Icons.Rounded.PlaylistPlay else Icons.Rounded.Link,
                            contentDescription = null,
                            tint = when {
                                isUz -> UzTurquoise
                                source.categoryHint == "Sport" || !source.isBuiltIn -> CinemaGold
                                else -> LiveTeal
                            },
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = source.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (source.channelCount > 0) {
                                "${source.channelCount} ta kanal • ${source.categoryHint}"
                            } else {
                                source.url
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (!source.isBuiltIn) {
                        IconButton(
                            onClick = { onDeletePlaylist(source) },
                            modifier = Modifier.testTag("delete_playlist_${source.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "O‘chirish",
                                tint = TextMuted,
                            )
                        }
                    }
                    Switch(
                        checked = source.isEnabled,
                        onCheckedChange = { onTogglePlaylist(source, it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = if (isUz) UzTurquoise else CinemaCrimson,
                        ),
                        modifier = Modifier.testTag("toggle_playlist_${source.id}"),
                    )
                }
            }
        }

        item(key = "github_info") {
            Spacer(Modifier.height(20.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                color = ObsidianCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ObsidianOutline),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Code,
                        contentDescription = null,
                        tint = CinemaGold,
                        modifier = Modifier.size(22.dp),
                    )
                    Column {
                        Text(
                            text = "GitHub orqali to‘g‘ridan-to‘g‘ri APK",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Loyihani GitHub'ga yuklasangiz, tayyor APK fayli avtomatik yig‘ilib, Releases bo‘limida yuklab olish havolasi paydo bo‘ladi.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }
    }
}
