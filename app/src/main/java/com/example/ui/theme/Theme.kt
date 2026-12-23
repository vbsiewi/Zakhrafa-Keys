package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class ZakhrafaPalette(
    val accent: AccentPreset = AccentPreset.CYAN,
    val background: BackgroundPreset = BackgroundPreset.MIDNIGHT
) {
    val bg: Color get() = background.background
    val surface: Color get() = background.surface
    val surfaceElevated: Color get() = background.surfaceElevated
    val keyCap: Color get() = background.keyCap
    val keyCapSpecial: Color get() = background.keyCapSpecial
    val border: Color get() = background.borderSubtle
    val primary: Color get() = accent.primary
    val primaryContainer: Color get() = accent.container
    val onPrimary: Color get() = accent.onPrimary
    val glow: Color get() = accent.borderGlow
}

val LocalZakhrafaPalette = staticCompositionLocalOf { ZakhrafaPalette() }

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun ZakhrafaKeysTheme(
    accentPreset: AccentPreset = AccentPreset.CYAN,
    backgroundPreset: BackgroundPreset = BackgroundPreset.MIDNIGHT,
    content: @Composable () -> Unit
) {
    val palette = ZakhrafaPalette(accent = accentPreset, background = backgroundPreset)
    val colorScheme = darkColorScheme(
        primary = accentPreset.primary,
        onPrimary = accentPreset.onPrimary,
        primaryContainer = accentPreset.container,
        onPrimaryContainer = accentPreset.primary,
        secondary = DecorationEmerald,
        onSecondary = Color(0xFF042217),
        secondaryContainer = Color(0xFF0B2920),
        onSecondaryContainer = DecorationEmerald,
        tertiary = DecorationGold,
        onTertiary = Color(0xFF211402),
        tertiaryContainer = Color(0xFF2E2108),
        onTertiaryContainer = DecorationGold,
        background = backgroundPreset.background,
        onBackground = TextPrimary,
        surface = backgroundPreset.surface,
        onSurface = TextPrimary,
        surfaceVariant = backgroundPreset.surfaceElevated,
        onSurfaceVariant = TextSecondary,
        outline = backgroundPreset.borderSubtle,
        outlineVariant = backgroundPreset.keyCap,
        error = ErrorCoral,
        onError = Color(0xFF2B090C),
        errorContainer = ErrorContainerDark,
        onErrorContainer = ErrorCoral
    )

    CompositionLocalProvider(LocalZakhrafaPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
