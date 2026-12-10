package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

private val FlcoDarkColorScheme = darkColorScheme(
    primary = EmberOrange,
    onPrimary = TextPrimary,
    primaryContainer = EmberOrangeContainer,
    onPrimaryContainer = EmberOrangeBright,
    secondary = CyberGold,
    onSecondary = ObsidianBg,
    secondaryContainer = CyberGoldContainer,
    onSecondaryContainer = CyberGold,
    tertiary = CyanTactical,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateSurfaceElevated,
    surfaceContainerHigh = SlateSurfaceHighlight,
    outline = SlateOutline,
    outlineVariant = SlateOutline.copy(alpha = 0.5f),
    error = CrimsonAlert,
    onError = TextPrimary,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonAlert
)

private val FlcoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val FlcoSelectionColors = TextSelectionColors(
    handleColor = EmberOrangeBright,
    backgroundColor = EmberOrange.copy(alpha = 0.35f)
)

@Composable
fun FlcoTournamentTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FlcoDarkColorScheme,
        typography = Typography,
        shapes = FlcoShapes
    ) {
        CompositionLocalProvider(LocalTextSelectionColors provides FlcoSelectionColors) {
            content()
        }
    }
}
