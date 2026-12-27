package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MainTab
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.LiveTeal
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.UzTurquoise

enum class GlassMaterialVariant(val label: String) {
    REGULAR("Oddiy"),
    CLEAR("Shaffof"),
    TINTED("Rangli"),
}

private fun MainTab.glassIcon(selected: Boolean): ImageVector = when (this) {
    MainTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    MainTab.LIVE_TV -> if (selected) Icons.Rounded.LiveTv else Icons.Outlined.LiveTv
    MainTab.MOVIES -> if (selected) Icons.Rounded.Movie else Icons.Outlined.Movie
    MainTab.LIBRARY -> if (selected) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder
    MainTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.PersonOutline
}

private fun MainTab.accentColor(): Color = when (this) {
    MainTab.HOME -> CinemaCrimson
    MainTab.LIVE_TV -> UzTurquoise
    MainTab.MOVIES -> CinemaGold
    MainTab.LIBRARY -> LiveTeal
    MainTab.PROFILE -> CinemaGold
}

@Composable
fun LiquidGlassBottomDock(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAddPlaylist: () -> Unit,
    onOpenDirectStream: () -> Unit,
    onRefreshChannels: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isDrawerExpanded by remember { mutableStateOf(false) }
    var glassVariant by remember { mutableStateOf(GlassMaterialVariant.REGULAR) }
    val activeAccent by animateColorAsState(
        targetValue = selectedTab.accentColor(),
        animationSpec = tween(durationMillis = 150),
        label = "active_accent",
    )

    val fabRotation by animateFloatAsState(
        targetValue = if (isDrawerExpanded) 45f else 0f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessHigh,
        ),
        label = "fab_rotation",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 78.dp, end = 2.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AnimatedVisibility(
                visible = isDrawerExpanded,
                enter = fadeIn(tween(120)) + scaleIn(
                    initialScale = 0.88f,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessHigh),
                ) + slideInVertically(tween(140)) { it / 3 },
                exit = fadeOut(tween(100)) + scaleOut(tween(100), targetScale = 0.9f) + slideOutVertically(tween(100)) { it / 3 },
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LiquidGlassPillButton(
                        icon = Icons.Rounded.Tune,
                        label = "Oyna: ${glassVariant.label}",
                        accent = activeAccent,
                        variant = glassVariant,
                        onClick = {
                            val next = (glassVariant.ordinal + 1) % GlassMaterialVariant.entries.size
                            glassVariant = GlassMaterialVariant.entries[next]
                        },
                        modifier = Modifier.testTag("glass_variant_button"),
                    )
                    LiquidGlassPillButton(
                        icon = Icons.Rounded.Refresh,
                        label = "Yangilash",
                        accent = LiveTeal,
                        variant = glassVariant,
                        onClick = {
                            isDrawerExpanded = false
                            onRefreshChannels()
                        },
                        modifier = Modifier.testTag("glass_quick_refresh"),
                    )
                    LiquidGlassPillButton(
                        icon = Icons.Rounded.Link,
                        label = "URL ochish",
                        accent = CinemaGold,
                        variant = glassVariant,
                        onClick = {
                            isDrawerExpanded = false
                            onOpenDirectStream()
                        },
                        modifier = Modifier.testTag("glass_quick_url"),
                    )
                    LiquidGlassPillButton(
                        icon = Icons.Rounded.PlaylistAdd,
                        label = "M3U qo‘shish",
                        accent = UzTurquoise,
                        variant = glassVariant,
                        onClick = {
                            isDrawerExpanded = false
                            onOpenAddPlaylist()
                        },
                        modifier = Modifier.testTag("glass_quick_m3u"),
                    )
                    LiquidGlassPillButton(
                        icon = Icons.Rounded.Search,
                        label = "Qidiruv",
                        accent = CinemaCrimson,
                        variant = glassVariant,
                        onClick = {
                            isDrawerExpanded = false
                            onOpenSearch()
                        },
                        modifier = Modifier.testTag("glass_quick_search"),
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 600.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LiquidGlassNavCapsule(
                selectedTab = selectedTab,
                accentColor = activeAccent,
                variant = glassVariant,
                onSelectTab = {
                    isDrawerExpanded = false
                    onSelectTab(it)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
                    .testTag("bottom_nav_bar"),
            )

            val fabBg = remember(glassVariant, activeAccent) {
                when (glassVariant) {
                    GlassMaterialVariant.CLEAR -> Brush.linearGradient(
                        listOf(activeAccent.copy(alpha = 0.56f), ObsidianBg.copy(alpha = 0.52f))
                    )
                    GlassMaterialVariant.TINTED -> Brush.linearGradient(
                        listOf(activeAccent, activeAccent.copy(alpha = 0.78f))
                    )
                    GlassMaterialVariant.REGULAR -> Brush.linearGradient(
                        listOf(activeAccent.copy(alpha = 0.94f), activeAccent.copy(alpha = 0.72f))
                    )
                }
            }

            val fabBorder = remember(activeAccent) {
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.56f),
                        Color.White.copy(alpha = 0.14f),
                        activeAccent.copy(alpha = 0.52f),
                    )
                )
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(fabBg)
                    .border(BorderStroke(1.1.dp, fabBorder), CircleShape)
                    .clickable(onClick = { isDrawerExpanded = !isDrawerExpanded })
                    .testTag("glass_fab_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = if (isDrawerExpanded) "Tezkor menyuni yopish" else "Tezkor menyuni ochish",
                    tint = Color.White,
                    modifier = Modifier
                        .size(26.dp)
                        .graphicsLayer { rotationZ = fabRotation },
                )
            }
        }
    }
}

@Composable
private fun LiquidGlassNavCapsule(
    selectedTab: MainTab,
    accentColor: Color,
    variant: GlassMaterialVariant,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val capsuleShape = RoundedCornerShape(32.dp)
    val tabs = MainTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    val glassSurfaceBrush = remember(variant, accentColor) {
        when (variant) {
            GlassMaterialVariant.CLEAR -> Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.15f),
                    Color(0xFF10131C).copy(alpha = 0.46f),
                    Color(0xFF0A0C12).copy(alpha = 0.60f),
                )
            )
            GlassMaterialVariant.TINTED -> Brush.verticalGradient(
                listOf(
                    accentColor.copy(alpha = 0.24f),
                    Color(0xFF141824).copy(alpha = 0.86f),
                    Color(0xFF0C0E16).copy(alpha = 0.92f),
                )
            )
            GlassMaterialVariant.REGULAR -> Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.16f),
                    Color(0xFF151926).copy(alpha = 0.82f),
                    Color(0xFF0D1019).copy(alpha = 0.92f),
                )
            )
        }
    }

    val specularRimBrush = remember(variant, accentColor) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = if (variant == GlassMaterialVariant.CLEAR) 0.54f else 0.42f),
                Color.White.copy(alpha = 0.10f),
                accentColor.copy(alpha = 0.36f),
                Color.White.copy(alpha = 0.22f),
            )
        )
    }

    val pillFillBrush = remember(accentColor) {
        Brush.verticalGradient(
            listOf(
                accentColor.copy(alpha = 0.36f),
                accentColor.copy(alpha = 0.18f),
            )
        )
    }

    val pillBorderBrush = remember(accentColor) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.36f),
                accentColor.copy(alpha = 0.46f),
            )
        )
    }

    Box(
        modifier = modifier
            .clip(capsuleShape)
            .background(glassSurfaceBrush)
            .border(BorderStroke(1.dp, specularRimBrush), capsuleShape),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp),
        ) {
            val density = LocalDensity.current
            val slotWidth = maxWidth / tabs.size
            val slotWidthPx = with(density) { slotWidth.toPx() }
            val animatedIndex by animateFloatAsState(
                targetValue = selectedIndex.toFloat(),
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessHigh,
                ),
                label = "pill_morph_index",
            )

            // GPU-only graphicsLayer translation (zero layout/measure pass -> silky 90-120 FPS)
            Box(
                modifier = Modifier
                    .graphicsLayer { translationX = slotWidthPx * animatedIndex }
                    .width(slotWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(27.dp))
                    .background(pillFillBrush)
                    .border(0.8.dp, pillBorderBrush, RoundedCornerShape(27.dp)),
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEach { tab ->
                    val selected = tab == selectedTab
                    val labelColor = if (selected) Color.White else TextPrimary.copy(alpha = 0.62f)
                    val iconTint = if (selected) accentColor else labelColor

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(27.dp))
                            .clickable(onClick = { onSelectTab(tab) })
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = tab.glassIcon(selected),
                            contentDescription = tab.label,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = when (tab) {
                                MainTab.HOME -> "Asosiy"
                                MainTab.LIVE_TV -> "TV"
                                MainTab.MOVIES -> "Kino"
                                MainTab.LIBRARY -> "Ro‘yxat"
                                MainTab.PROFILE -> "Profil"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                letterSpacing = 0.1.sp,
                            ),
                            color = labelColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiquidGlassPillButton(
    icon: ImageVector,
    label: String,
    accent: Color,
    variant: GlassMaterialVariant,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pillShape = RoundedCornerShape(26.dp)
    val bgColor = when (variant) {
        GlassMaterialVariant.CLEAR -> Color(0xFF10131C).copy(alpha = 0.56f)
        GlassMaterialVariant.TINTED -> accent.copy(alpha = 0.24f)
        GlassMaterialVariant.REGULAR -> Color(0xFF171B28).copy(alpha = 0.92f)
    }

    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(pillShape)
            .clickable(onClick = onClick),
        color = bgColor,
        shape = pillShape,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.42f),
                    accent.copy(alpha = 0.4f),
                    Color.White.copy(alpha = 0.14f),
                )
            ),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(19.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 1,
            )
        }
    }
}
