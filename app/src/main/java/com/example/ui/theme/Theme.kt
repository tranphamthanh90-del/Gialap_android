package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MultiRomDarkColorScheme = darkColorScheme(
    primary = CopperPrimary,
    secondary = SkySecondary,
    tertiary = AmberTertiary,
    background = ObsidianBackground,
    surface = SlateSurface,
    surfaceVariant = SlateSurfaceVariant,
    surfaceContainer = SlateCardSurface,
    surfaceContainerHigh = SlateSurfaceElevated,
    outline = SlateOutline,
    outlineVariant = SlateDivider,
    onPrimary = Color.White,
    onSecondary = Color(0xFF082F49),
    onBackground = TextPrimary,
    onSurface = TextBody,
    onSurfaceVariant = TextMuted,
)

@Composable
fun MultiRomTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = MultiRomDarkColorScheme,
        typography = Typography,
        content = content,
    )
}
