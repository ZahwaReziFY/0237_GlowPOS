package com.example.a0237_glowpos.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Skema warna Material 3 dari palet Figma. Hanya mode terang dan tanpa
// dynamic color, supaya tampilan selalu sama di semua halaman (SRS 4.1)
private val GlowColorScheme = lightColorScheme(
    primary = Charcoal,
    onPrimary = White,
    primaryContainer = Charcoal,
    onPrimaryContainer = White,
    secondary = RoseGold,
    onSecondary = White,
    secondaryContainer = Blush,
    onSecondaryContainer = Charcoal,
    tertiary = Champagne,
    onTertiary = Charcoal,
    tertiaryContainer = Champagne,
    onTertiaryContainer = Charcoal,
    background = Pearl,
    onBackground = Charcoal,
    surface = White,
    onSurface = Charcoal,
    surfaceVariant = InputFill,
    onSurfaceVariant = TextMuted,
    outline = Blush,
    error = DangerRed,
    onError = White,
    errorContainer = DangerContainer,
    onErrorContainer = DangerRed,
    // Warna tombol aksi snackbar, misalnya "Coba Lagi"
    inversePrimary = RoseGold
)

// Sudut membulat kartu dan tombol sesuai prototype Figma
private val GlowShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun _0237_GlowPOSTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GlowColorScheme,
        typography = Typography,
        shapes = GlowShapes,
        content = content
    )
}