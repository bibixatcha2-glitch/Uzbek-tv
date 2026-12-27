package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val UzStreamColorScheme = darkColorScheme(
    primary = CinemaCrimson,
    onPrimary = Color.White,
    primaryContainer = CinemaCrimsonContainer,
    onPrimaryContainer = Color(0xFFFFD9DC),
    secondary = CinemaGold,
    onSecondary = Color(0xFF261900),
    secondaryContainer = CinemaGoldContainer,
    onSecondaryContainer = Color(0xFFFFE5B8),
    tertiary = UzTurquoise,
    onTertiary = Color(0xFF002024),
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardElevated,
    surfaceContainerHighest = Color(0xFF2A2F42),
    outline = ObsidianOutline,
    outlineVariant = Color(0xFF1F2331),
)

private val UzStreamShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun UzStreamTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = UzStreamColorScheme,
        typography = Typography,
        shapes = UzStreamShapes,
        content = content,
    )
}
