package com.mesfinances.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val Clair = lightColorScheme(
    primary = Color(0xFF1C5CAB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCDE2FB),
    onPrimaryContainer = Color(0xFF0D366B),
    secondary = Color(0xFF52514E),
    secondaryContainer = Color(0xFFE9E8E3),
    onSecondaryContainer = Color(0xFF0B0B0B),
    background = Color(0xFFF6F6F4),
    onBackground = Color(0xFF0B0B0B),
    surface = Color(0xFFFCFCFB),
    onSurface = Color(0xFF0B0B0B),
    surfaceVariant = Color(0xFFEFEEEA),
    onSurfaceVariant = Color(0xFF52514E),
    surfaceContainer = Color(0xFFF1F0EC),
    outline = Color(0xFFC9C8C2),
    outlineVariant = Color(0xFFE2E1DC),
    error = Color(0xFFD03B3B),
)

private val Sombre = darkColorScheme(
    primary = Color(0xFF86B6EF),
    onPrimary = Color(0xFF0D366B),
    primaryContainer = Color(0xFF184F95),
    onPrimaryContainer = Color(0xFFCDE2FB),
    secondary = Color(0xFFC3C2B7),
    secondaryContainer = Color(0xFF383835),
    onSecondaryContainer = Color(0xFFF0EFEC),
    background = Color(0xFF121211),
    onBackground = Color(0xFFF0EFEC),
    surface = Color(0xFF1A1A19),
    onSurface = Color(0xFFF0EFEC),
    surfaceVariant = Color(0xFF2A2A28),
    onSurfaceVariant = Color(0xFFC3C2B7),
    surfaceContainer = Color(0xFF222221),
    outline = Color(0xFF55544F),
    outlineVariant = Color(0xFF383835),
    error = Color(0xFFE66767),
)

private val PaletteClaire = Palette(
    series = listOf(
        Color(0xFF2A78D6), Color(0xFFEB6834), Color(0xFF1BAF7A), Color(0xFFEDA100),
        Color(0xFFE87BA4), Color(0xFF008300), Color(0xFF6250D6), Color(0xFFE34948),
    ),
    neutre = Color(0xFF9A9893),
    revenu = Color(0xFF006300),
    alerte = Color(0xFFB87A00),
    critique = Color(0xFFD03B3B),
)

private val PaletteSombre = Palette(
    series = listOf(
        Color(0xFF3987E5), Color(0xFFD95926), Color(0xFF199E70), Color(0xFFC98500),
        Color(0xFFD55181), Color(0xFF0CA30C), Color(0xFF9085E9), Color(0xFFE66767),
    ),
    neutre = Color(0xFF7A7974),
    revenu = Color(0xFF4CC24C),
    alerte = Color(0xFFFAB219),
    critique = Color(0xFFE66767),
)

val LocalPalette = staticCompositionLocalOf { PaletteClaire }

@Composable
fun ThemeFinances(sombre: Boolean = isSystemInDarkTheme(), contenu: @Composable () -> Unit) {
    androidx.compose.runtime.CompositionLocalProvider(
        LocalPalette provides if (sombre) PaletteSombre else PaletteClaire,
    ) {
        MaterialTheme(colorScheme = if (sombre) Sombre else Clair, content = contenu)
    }
}
