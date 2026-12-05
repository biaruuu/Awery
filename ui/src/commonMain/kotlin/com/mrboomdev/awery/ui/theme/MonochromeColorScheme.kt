package com.mrboomdev.awery.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Pure grayscale palette. Only error colors keep their hue so that failures stay noticeable.
 */
fun monochromeColorScheme(dark: Boolean): ColorScheme {
    return if(dark) darkColorScheme(
        primary = gray(0xEE),
        onPrimary = gray(0x12),
        primaryContainer = gray(0x3A),
        onPrimaryContainer = gray(0xF2),
        inversePrimary = gray(0x44),
        secondary = gray(0xC6),
        onSecondary = gray(0x1C),
        secondaryContainer = gray(0x33),
        onSecondaryContainer = gray(0xE6),
        tertiary = gray(0xAD),
        onTertiary = gray(0x16),
        tertiaryContainer = gray(0x42),
        onTertiaryContainer = gray(0xEB),
        background = gray(0x0E),
        onBackground = gray(0xE8),
        surface = gray(0x0E),
        onSurface = gray(0xE8),
        surfaceVariant = gray(0x2C),
        onSurfaceVariant = gray(0xBD),
        surfaceTint = gray(0xEE),
        inverseSurface = gray(0xE8),
        inverseOnSurface = gray(0x1A),
        outline = gray(0x7A),
        outlineVariant = gray(0x36),
        scrim = Color.Black,
        surfaceBright = gray(0x33),
        surfaceDim = gray(0x0E),
        surfaceContainerLowest = gray(0x08),
        surfaceContainerLow = gray(0x15),
        surfaceContainer = gray(0x19),
        surfaceContainerHigh = gray(0x22),
        surfaceContainerHighest = gray(0x2C)
    ) else lightColorScheme(
        primary = gray(0x16),
        onPrimary = gray(0xFF),
        primaryContainer = gray(0xDA),
        onPrimaryContainer = gray(0x10),
        inversePrimary = gray(0xD0),
        secondary = gray(0x45),
        onSecondary = gray(0xFF),
        secondaryContainer = gray(0xE2),
        onSecondaryContainer = gray(0x16),
        tertiary = gray(0x5C),
        onTertiary = gray(0xFF),
        tertiaryContainer = gray(0xD4),
        onTertiaryContainer = gray(0x14),
        background = gray(0xFB),
        onBackground = gray(0x14),
        surface = gray(0xFB),
        onSurface = gray(0x14),
        surfaceVariant = gray(0xE6),
        onSurfaceVariant = gray(0x45),
        surfaceTint = gray(0x16),
        inverseSurface = gray(0x2C),
        inverseOnSurface = gray(0xF2),
        outline = gray(0x74),
        outlineVariant = gray(0xCA),
        scrim = Color.Black,
        surfaceBright = gray(0xFB),
        surfaceDim = gray(0xDA),
        surfaceContainerLowest = gray(0xFF),
        surfaceContainerLow = gray(0xF5),
        surfaceContainer = gray(0xEF),
        surfaceContainerHigh = gray(0xE9),
        surfaceContainerHighest = gray(0xE3)
    )
}

private fun gray(value: Int) = Color(value, value, value)
