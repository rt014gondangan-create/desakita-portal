package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = OnForestGreen,
    primaryContainer = ForestGreenContainer,
    onPrimaryContainer = OnForestGreenContainer,
    secondary = Terracotta,
    onSecondary = OnTerracotta,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = OnTerracottaContainer,
    tertiary = HarvestGold,
    onTertiary = OnHarvestGold,
    tertiaryContainer = HarvestGoldContainer,
    onTertiaryContainer = OnHarvestGoldContainer,
    background = ParchmentBackground,
    onBackground = OnParchment,
    surface = ParchmentBackground,
    onSurface = OnParchment,
    surfaceVariant = SandSurface,
    onSurfaceVariant = MutedSlate,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = SandSurfaceLow,
    surfaceContainer = SandSurface,
    surfaceContainerHigh = SandSurfaceHigh,
    surfaceContainerHighest = HairlineOutline,
    outline = HairlineOutline,
    outlineVariant = SubtleOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkSage,
    onPrimary = OnDarkSage,
    primaryContainer = DarkSageContainer,
    onPrimaryContainer = OnDarkSageContainer,
    secondary = DarkTerracotta,
    onSecondary = OnDarkTerracotta,
    secondaryContainer = DarkTerracottaContainer,
    onSecondaryContainer = OnDarkTerracottaContainer,
    tertiary = DarkGold,
    onTertiary = OnDarkGold,
    tertiaryContainer = DarkGoldContainer,
    onTertiaryContainer = OnDarkGoldContainer,
    background = MossBackground,
    onBackground = OnMoss,
    surface = MossBackground,
    onSurface = OnMoss,
    surfaceVariant = MossSurfaceHigh,
    onSurfaceVariant = DarkMutedText,
    surfaceContainerLowest = MossSurface,
    surfaceContainerLow = MossSurface,
    surfaceContainer = MossSurfaceHigh,
    surfaceContainerHigh = MossSurfaceHighest,
    surfaceContainerHighest = DarkOutline,
    outline = DarkOutline,
    outlineVariant = DarkSubtleOutline
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WartaDesaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
