package com.rasijyothi.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Brand palette: temple maroon, royal purple, gold, cream.
// Text-on-colour pairs were chosen for at least 4.5:1 contrast (checked by tools/check_contrast.py).

internal val LightColors = lightColorScheme(
    primary = Color(0xFF7A1F2E), // maroon
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDADB),
    onPrimaryContainer = Color(0xFF3F0010),
    secondary = Color(0xFF5E3A87), // purple
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEEDCFF),
    onSecondaryContainer = Color(0xFF250A40),
    tertiary = Color(0xFF7A5C00), // deep gold (readable on cream)
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFE08A), // gold
    onTertiaryContainer = Color(0xFF261A00),
    background = Color(0xFFFFF8EC), // cream
    onBackground = Color(0xFF221A15),
    surface = Color(0xFFFFF8EC),
    onSurface = Color(0xFF221A15),
    surfaceVariant = Color(0xFFF3E2CF),
    onSurfaceVariant = Color(0xFF51443A),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCF2E4),
    surfaceContainer = Color(0xFFF7ECDD),
    surfaceContainerHigh = Color(0xFFF1E6D7),
    surfaceContainerHighest = Color(0xFFEBE0D1),
    surfaceDim = Color(0xFFE3D8C9),
    surfaceBright = Color(0xFFFFF8EC),
    outline = Color(0xFF84746A),
    outlineVariant = Color(0xFFD6C3B5),
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB2B6),
    onPrimary = Color(0xFF5F1020),
    primaryContainer = Color(0xFF7A1F2E),
    onPrimaryContainer = Color(0xFFFFDADB),
    secondary = Color(0xFFD8BAFF),
    onSecondary = Color(0xFF3C1D63),
    secondaryContainer = Color(0xFF5E3A87),
    onSecondaryContainer = Color(0xFFEEDCFF),
    tertiary = Color(0xFFE9C349), // gold
    onTertiary = Color(0xFF3D2F00),
    tertiaryContainer = Color(0xFF584400),
    onTertiaryContainer = Color(0xFFFFE08A),
    background = Color(0xFF1A1210),
    onBackground = Color(0xFFF0DFD7),
    surface = Color(0xFF1A1210),
    onSurface = Color(0xFFF0DFD7),
    surfaceVariant = Color(0xFF51443A),
    onSurfaceVariant = Color(0xFFD6C3B5),
    surfaceContainerLowest = Color(0xFF140D0B),
    surfaceContainerLow = Color(0xFF221A17),
    surfaceContainer = Color(0xFF271E1B),
    surfaceContainerHigh = Color(0xFF322825),
    surfaceContainerHighest = Color(0xFF3D332F),
    surfaceDim = Color(0xFF1A1210),
    surfaceBright = Color(0xFF423734),
    outline = Color(0xFF9F8E82),
    outlineVariant = Color(0xFF51443A),
)
