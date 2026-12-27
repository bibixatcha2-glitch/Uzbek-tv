package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.FeaturedBrandChannel
import com.example.data.catalog.FeaturedGlobalCatalog
import com.example.data.model.StreamItem
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PopularGlobalBrandsRow(
    matchedStreams: Map<String, StreamItem>,
    onPlayStream: (StreamItem) -> Unit,
    onAddChannelUrl: (channelTitle: String) -> Unit,
    onOpenOfficialUrl: (title: String, url: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val channels = FeaturedGlobalCatalog.requestedChannels

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .testTag("popular_global_brands_row"),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            items = channels,
            key = { it.id },
            contentType = { "brand_channel_tile" },
        ) { brand ->
            val liveStream = matchedStreams[brand.id]
            BrandChannelTile(
                brand = brand,
                liveStream = liveStream,
                onPlay = { liveStream?.let(onPlayStream) },
                onAddUrl = { onAddChannelUrl(brand.name) },
                onOpenOfficial = {
                    val launchIntent = brand.packageNames.firstNotNullOfOrNull { pkg ->
                        context.packageManager.getLaunchIntentForPackage(pkg)
                    }
                    if (launchIntent != null) {
                        val started = runCatching { context.startActivity(launchIntent) }.isSuccess
                        if (!started) onOpenOfficialUrl(brand.name, brand.officialUrl)
                    } else {
                        onOpenOfficialUrl(brand.name, brand.officialUrl)
                    }
                },
            )
        }
    }
}

@Composable
private fun BrandChannelTile(
    brand: FeaturedBrandChannel,
    liveStream: StreamItem?,
    onPlay: () -> Unit,
    onAddUrl: () -> Unit,
    onOpenOfficial: () -> Unit,
) {
    val accent = remember(brand.accentHex) { Color(brand.accentHex) }
    val bgBrush = remember(accent) {
        Brush.linearGradient(
            colors = listOf(accent.copy(alpha = 0.24f), ObsidianCard)
        )
    }
    val monogram = remember(brand.name) {
        when (brand.id) {
            "brand_setanta_1" -> "S1"
            "brand_russia_1" -> "R1"
            "brand_russia_24" -> "24"
            "brand_perviy" -> "1TV"
            "brand_discovery" -> "DSC"
            "brand_cnn" -> "CNN"
            "brand_bbc" -> "BBC"
            "brand_f1" -> "F1"
            "brand_wec" -> "WEC"
            "brand_hbo_max" -> "HBO"
            "brand_netflix" -> "NFX"
            else -> brand.name.take(2).uppercase()
        }
    }

    Surface(
        modifier = Modifier
            .width(196.dp)
            .testTag("brand_tile_${brand.id}"),
        color = ObsidianCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = if (liveStream != null) 0.72f else 0.42f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgBrush)
                .padding(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .background(accent.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = monogram,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                        maxLines = 1,
                    )
                }

                if (liveStream != null) {
                    LivePulseBadge(text = "JONLI")
                } else {
                    QualityBadge(
                        text = if (brand.isPaidPlatform) "RASMIY" else "M3U / SAYT",
                        accent = accent,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = brand.name,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (liveStream != null) "Ochiq efir topildi • ${brand.categoryLabel}" else brand.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(10.dp))

            if (liveStream != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Button(
                        onClick = onPlay,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = Color.Black,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Ko‘rish", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onAddUrl,
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddLink,
                            contentDescription = "${brand.name} havola ulash",
                            tint = accent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Button(
                        onClick = onOpenOfficial,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = Color.Black,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Rasmiy", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onAddUrl,
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddLink,
                            contentDescription = "${brand.name} M3U8 havola qo‘shish",
                            tint = accent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
