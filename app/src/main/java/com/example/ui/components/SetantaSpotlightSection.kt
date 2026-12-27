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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.DefaultCatalog
import com.example.data.model.StreamItem
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SetantaSportsSpotlight(
    matchedSetantaChannels: List<StreamItem>,
    onPlayStream: (StreamItem) -> Unit,
    onAddSetantaUrl: (channelTitle: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val setanta1 = matchedSetantaChannels.firstOrNull {
        it.title.contains("1", ignoreCase = true)
    }
    val setanta2 = matchedSetantaChannels.firstOrNull {
        it.title.contains("2", ignoreCase = true)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("setanta_spotlight_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SetantaChannelTile(
                channelName = "Setanta Sports 1",
                badgeText = if (setanta1 != null) "JONLI" else "RASMIY",
                liveItem = setanta1,
                accentColor = CinemaGold,
                onPlay = { setanta1?.let(onPlayStream) },
                onAddUrl = { onAddSetantaUrl("Setanta Sports 1") },
                onOpenOfficial = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(DefaultCatalog.SETANTA_OFFICIAL_URL))
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier.weight(1f),
            )
            SetantaChannelTile(
                channelName = "Setanta Sports 2",
                badgeText = if (setanta2 != null) "JONLI" else "RASMIY",
                liveItem = setanta2,
                accentColor = CinemaCrimson,
                onPlay = { setanta2?.let(onPlayStream) },
                onAddUrl = { onAddSetantaUrl("Setanta Sports 2") },
                onOpenOfficial = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(DefaultCatalog.TVCOM_OFFICIAL_URL))
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SetantaChannelTile(
    channelName: String,
    badgeText: String,
    liveItem: StreamItem?,
    accentColor: Color,
    onPlay: () -> Unit,
    onAddUrl: () -> Unit,
    onOpenOfficial: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.testTag("setanta_tile_${channelName.lowercase().replace(" ", "_")}"),
        color = ObsidianCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.22f),
                            ObsidianCard,
                        )
                    )
                )
                .padding(12.dp),
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(accentColor.copy(alpha = 0.22f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsSoccer,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    if (liveItem != null) {
                        LivePulseBadge(text = badgeText)
                    } else {
                        QualityBadge(text = badgeText, accent = accentColor)
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = channelName,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (liveItem != null) {
                        "Ijro etishga tayyor"
                    } else {
                        "APL • Chempionlar ligasi • F1"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(Modifier.height(10.dp))

                if (liveItem != null) {
                    Button(
                        onClick = onPlay,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Black)
                        Spacer(Modifier.width(4.dp))
                        Text("Ko‘rish", color = Color.Black, maxLines = 1)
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
                                containerColor = accentColor,
                                contentColor = Color.Black,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("Rasmiy", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onAddUrl,
                            modifier = Modifier
                                .size(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)),
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddLink,
                                contentDescription = "$channelName M3U8 havola qo‘shish",
                                tint = accentColor,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
