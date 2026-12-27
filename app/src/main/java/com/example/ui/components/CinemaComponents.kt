package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.catalog.DefaultCatalog
import com.example.data.model.MediaType
import com.example.data.model.StreamItem
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.LiveTeal
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UzTurquoise
import kotlin.math.abs

fun drawableResForKey(key: String?): Int? = when (key) {
    DefaultCatalog.ART_HERO_UZSTREAM -> R.drawable.img_hero_uzstream
    DefaultCatalog.ART_MOVIE_SINTEL -> R.drawable.img_movie_sintel
    DefaultCatalog.ART_MOVIE_TOS -> R.drawable.img_movie_tos
    DefaultCatalog.ART_MOVIE_NATURE -> R.drawable.img_movie_nature
    else -> null
}

private val monogramPalettes = listOf(
    listOf(Color(0xFF281826), Color(0xFF5D1D2C)),
    listOf(Color(0xFF102833), Color(0xFF184C5C)),
    listOf(Color(0xFF1E1E36), Color(0xFF392B68)),
    listOf(Color(0xFF2A2111), Color(0xFF5E4116)),
    listOf(Color(0xFF122B24), Color(0xFF1D5242)),
)

@Composable
fun StreamPosterArtwork(
    item: StreamItem,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val context = LocalContext.current
    val localRes = drawableResForKey(item.localArtworkKey)
    val palette = remember(item.title) {
        monogramPalettes[abs(item.title.hashCode()) % monogramPalettes.size]
    }
    val monogram = remember(item.title) {
        item.title
            .split(" ", "-", "_")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "TV" }
    }
    val bgBrush = remember(palette) { Brush.linearGradient(colors = palette) }

    Box(
        modifier = modifier.background(bgBrush),
        contentAlignment = Alignment.Center,
    ) {
        if (localRes != null) {
            val previewPainter = if (LocalInspectionMode.current) painterResource(localRes) else null
            val request = remember(context, localRes) {
                ImageRequest.Builder(context)
                    .data(localRes)
                    .crossfade(false)
                    .allowHardware(true)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = item.title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(12.dp),
            ) {
                Text(
                    text = monogram,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White.copy(alpha = 0.85f),
                )
                if (item.countryCode.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.countryCode,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.55f),
                    )
                }
            }

            if (!item.logoUrl.isNullOrBlank()) {
                val logoRequest = remember(context, item.logoUrl) {
                    ImageRequest.Builder(context)
                        .data(item.logoUrl)
                        .crossfade(false)
                        .allowHardware(true)
                        .size(220, 140)
                        .build()
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0E1017).copy(alpha = 0.72f))
                        .padding(14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AsyncImage(
                        model = logoRequest,
                        contentDescription = "${item.title} logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

/**
 * Lightweight zero-allocation LIVE badge.
 * Removing per-card infinite animations unlocks silky 90-120 FPS scrolling across 2000+ channels.
 */
@Composable
fun LivePulseBadge(
    modifier: Modifier = Modifier,
    text: String = stringResource(R.string.badge_live),
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(CinemaCrimson.copy(alpha = 0.94f))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
        )
    }
}

@Composable
fun QualityBadge(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color = CinemaGold,
) {
    Surface(
        modifier = modifier,
        color = Color.Black.copy(alpha = 0.72f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(0.5.dp, accent.copy(alpha = 0.65f)),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
        )
        if (actionLabel != null && onActionClick != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 10.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = CinemaCrimson,
                )
            }
        }
    }
}

private val cardScrimBrush = Brush.verticalGradient(
    0f to Color.Black.copy(alpha = 0.1f),
    0.55f to Color.Transparent,
    1f to Color.Black.copy(alpha = 0.85f),
)

@Composable
fun MovieBackdropCard(
    item: StreamItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier,
    progressFraction: Float? = null,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("movie_card_${item.id}"),
        color = ObsidianCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.5f)),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
            ) {
                StreamPosterArtwork(item = item, modifier = Modifier.fillMaxSize())
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(cardScrimBrush)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (item.isLive) {
                        LivePulseBadge()
                    } else {
                        QualityBadge(text = item.qualityBadge)
                    }
                    if (isFavorite) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.68f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = stringResource(R.string.action_in_list),
                                tint = CinemaGold,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (item.rating.isNotBlank()) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = CinemaGold,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = item.rating,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                            )
                        }
                        if (item.durationLabel.isNotBlank()) {
                            Text(
                                text = "• ${item.durationLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(CinemaCrimson)
                            .clickable(onClick = onPlayClick),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.action_watch_now),
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                if (progressFraction != null && progressFraction > 0.01f) {
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(3.dp),
                        color = CinemaCrimson,
                        trackColor = Color.White.copy(alpha = 0.25f),
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (item.year.isNotBlank()) "${item.category} • ${item.year}" else item.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun LiveChannelCard(
    item: StreamItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("channel_card_${item.id}"),
        color = ObsidianCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (item.countryCode == "UZ") UzTurquoise.copy(alpha = 0.35f) else ObsidianOutline.copy(alpha = 0.55f),
        ),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f),
            ) {
                StreamPosterArtwork(item = item, modifier = Modifier.fillMaxSize())
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    LivePulseBadge()
                    if (item.qualityBadge != "JONLI" && item.qualityBadge != "LIVE") {
                        QualityBadge(
                            text = item.qualityBadge,
                            accent = if (item.countryCode == "UZ") UzTurquoise else LiveTeal,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = item.category,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("fav_channel_${item.id}"),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_favorite),
                        tint = if (isFavorite) CinemaGold else TextSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StreamDetailSheet(
    item: StreamItem,
    isFavorite: Boolean,
    onDismiss: () -> Unit,
    onWatchNow: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianCardElevated,
        contentColor = TextPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(ObsidianOutline)
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 28.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(18.dp)),
            ) {
                StreamPosterArtwork(item = item, modifier = Modifier.fillMaxSize())
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.35f to Color.Transparent,
                                1f to Color.Black.copy(alpha = 0.8f),
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (item.isLive) LivePulseBadge()
                    QualityBadge(text = item.qualityBadge)
                }
            }

            Spacer(Modifier.height(16.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = if (item.mediaType == MediaType.LIVE_TV) Icons.Rounded.LiveTv else Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (item.mediaType == MediaType.LIVE_TV) UzTurquoise else CinemaGold,
                        modifier = Modifier.size(16.dp),
                    )
                    val meta = buildList {
                        if (item.rating.isNotBlank()) add("${item.rating} / 10")
                        if (item.year.isNotBlank()) add(item.year)
                        if (item.durationLabel.isNotBlank()) add(item.durationLabel)
                        add(item.category)
                        if (item.countryCode.isNotBlank()) add(item.countryCode)
                    }.joinToString(" • ")
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = item.description.ifBlank { item.subtitle },
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary.copy(alpha = 0.88f),
                )

                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(
                        onClick = onWatchNow,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("detail_watch_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaCrimson,
                            contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_watch_now),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    OutlinedButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("detail_favorite_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (isFavorite) CinemaGold else ObsidianOutline),
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            tint = if (isFavorite) CinemaGold else TextPrimary,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isFavorite) stringResource(R.string.action_in_list) else stringResource(R.string.action_add_list),
                            color = if (isFavorite) CinemaGold else TextPrimary,
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Manba: ${item.playlistName.ifBlank { "Ochiq oqim" }}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    modifier = Modifier
                        .border(0.5.dp, ObsidianOutline, RoundedCornerShape(8.dp))
                        .background(ObsidianBg.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}
