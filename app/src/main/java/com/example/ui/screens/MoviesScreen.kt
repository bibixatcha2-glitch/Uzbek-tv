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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.FeaturedGlobalCatalog
import com.example.data.catalog.OscarMovieEntry
import com.example.data.model.StreamItem
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.MovieBackdropCard
import com.example.ui.components.OscarMoviePosterCard
import com.example.ui.components.QualityBadge
import com.example.ui.components.StreamPosterArtwork
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MoviesScreen(
    movies: List<StreamItem>,
    liveMovieChannels: List<StreamItem>,
    selectedGenre: String,
    favoriteIds: Set<String>,
    onSelectGenre: (String) -> Unit,
    onPlayItem: (StreamItem) -> Unit,
    onOpenDetail: (StreamItem) -> Unit,
    onSelectOscarMovie: (OscarMovieEntry) -> Unit,
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val genres = remember(movies) {
        listOf("Barchasi") + movies.map { it.category }.distinct()
    }
    val filteredMovies = remember(movies, selectedGenre) {
        if (selectedGenre == "Barchasi") movies
        else movies.filter { it.category.equals(selectedGenre, ignoreCase = true) }
    }
    val spotlight = filteredMovies.firstOrNull() ?: movies.first()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(top = statusBarTop)
            .testTag("movies_screen"),
        contentPadding = PaddingValues(bottom = 124.dp),
    ) {
        item(key = "movies_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.nav_movies),
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Oskar g‘oliblari (O‘zbekcha) va darhol ochiq HD filmlar",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                }
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier.testTag("movies_search_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = stringResource(R.string.cd_search),
                        tint = TextPrimary,
                    )
                }
            }
        }

        item(key = "movie_genres") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(genres, key = { "genre_$it" }) { genre ->
                    val selected = genre == selectedGenre
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectGenre(genre) },
                        label = { Text(genre) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ObsidianCard,
                            labelColor = TextSecondary,
                            selectedContainerColor = CinemaCrimson,
                            selectedLabelColor = Color.White,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = ObsidianOutline,
                            selectedBorderColor = CinemaCrimson,
                        ),
                        shape = RoundedCornerShape(12.dp),
                    )
                }
            }
        }

        item(key = "spotlight_movie") {
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onOpenDetail(spotlight) }
                    .testTag("spotlight_movie_card"),
                color = ObsidianCard,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.7f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f),
                ) {
                    StreamPosterArtwork(item = spotlight, modifier = Modifier.fillMaxSize())
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Transparent,
                                    0.4f to Color.Black.copy(alpha = 0.3f),
                                    1f to Color.Black.copy(alpha = 0.92f),
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (spotlight.isLive) LivePulseBadge() else QualityBadge(spotlight.qualityBadge)
                        if (spotlight.rating.isNotBlank()) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.68f),
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = CinemaGold,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = spotlight.rating,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                    ) {
                        Text(
                            text = spotlight.title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = spotlight.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onPlayItem(spotlight) },
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.action_watch_now))
                        }
                    }
                }
            }
        }

        item(key = "oscar_section_header") {
            Spacer(Modifier.height(22.dp))
            Text(
                text = "Oskar g‘oliblari va TOP kinolar (O‘zbekcha)",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Text(
                text = "Bosib ITV.uz / TVCOM.uz da o‘zbek tilida qidiring yoki M3U8/MP4 havola ulang",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(
                    items = FeaturedGlobalCatalog.oscarTopMovies,
                    key = { "oscar_tab_${it.id}" },
                ) { oscarMovie ->
                    OscarMoviePosterCard(
                        movie = oscarMovie,
                        onClick = { onSelectOscarMovie(oscarMovie) },
                        modifier = Modifier.width(248.dp),
                    )
                }
            }
        }

        item(key = "catalog_header") {
            Spacer(Modifier.height(22.dp))
            Text(
                text = "Darhol ko‘rish (Ochiq HD filmlar)",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(Modifier.height(10.dp))
        }

        items(filteredMovies, key = { "movie_list_${it.id}" }) { movie ->
            MovieBackdropCard(
                item = movie,
                isFavorite = favoriteIds.contains(movie.id),
                onClick = { onOpenDetail(movie) },
                onPlayClick = { onPlayItem(movie) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }

        if (liveMovieChannels.isNotEmpty()) {
            item(key = "live_movie_channels_header") {
                Spacer(Modifier.height(20.dp))
                Text(
                    text = "24/7 Kino telekanallari",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(Modifier.height(10.dp))
            }

            item(key = "live_movie_channels_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(liveMovieChannels.take(15), key = { "mov_live_${it.id}" }) { channel ->
                        MovieBackdropCard(
                            item = channel,
                            isFavorite = favoriteIds.contains(channel.id),
                            onClick = { onPlayItem(channel) },
                            onPlayClick = { onPlayItem(channel) },
                            modifier = Modifier.width(230.dp),
                        )
                    }
                }
            }
        }
    }
}
