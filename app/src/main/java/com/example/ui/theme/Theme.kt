package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ProClarityLightColorScheme = lightColorScheme(
    primary = ObsidianNavy,
    onPrimary = PureIvory,
    primaryContainer = SoftNavyContainer,
    onPrimaryContainer = OnSoftNavyContainer,
    secondary = EmeraldAdvisory,
    onSecondary = PureIvory,
    secondaryContainer = SoftEmeraldContainer,
    onSecondaryContainer = OnSoftEmeraldContainer,
    tertiary = SovereignGold,
    onTertiary = InkCharcoal,
    tertiaryContainer = SoftGoldContainer,
    onTertiaryContainer = OnSoftGoldContainer,
    background = WarmAlabaster,
    onBackground = InkCharcoal,
    surface = PureIvory,
    onSurface = InkCharcoal,
    surfaceVariant = SoftSand,
    onSurfaceVariant = MutedSlate,
    outline = SubtleOutline,
    outlineVariant = Color(0xFFE4E0D7),
    error = AlertCrimson,
    onError = PureIvory,
    errorContainer = SoftCrimson
)

private val ProClarityDarkColorScheme = darkColorScheme(
    primary = BrightGold,
    onPrimary = ObsidianNavyDark,
    primaryContainer = HighNavy,
    onPrimaryContainer = IvoryText,
    secondary = EmeraldLight,
    onSecondary = OnSoftEmeraldContainer,
    secondaryContainer = Color(0xFF0E4938),
    onSecondaryContainer = SoftEmeraldContainer,
    tertiary = SovereignGold,
    onTertiary = ObsidianNavyDark,
    tertiaryContainer = Color(0xFF47360D),
    onTertiaryContainer = SoftGoldContainer,
    background = DeepInk,
    onBackground = IvoryText,
    surface = ElevatedNavy,
    onSurface = IvoryText,
    surfaceVariant = HighNavy,
    onSurfaceVariant = SilverSlate,
    outline = DarkOutline,
    outlineVariant = Color(0xFF1F3647)
)

val ProClarityShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ProClarityTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ProClarityDarkColorScheme else ProClarityLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ProClarityTypography,
        shapes = ProClarityShapes,
        content = content
    )
}
