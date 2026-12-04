package com.hisabkhata.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.hisabkhata.data.settings.AppColorPalette

private val EmeraldLight = lightColorScheme(
    primary = Color(0xFF0F766E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1),
    onPrimaryContainer = Color(0xFF134E4A),
    secondary = Color(0xFFD97706),
    onSecondary = Color.White,
    background = Color(0xFFF8FAFC),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE2E8F0)
)

private val EmeraldDark = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF115E59),
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF451A03),
    background = Color(0xFF0F172A),
    surface = Color(0xFF1E293B),
    surfaceVariant = Color(0xFF334155)
)

private val IndigoLight = lightColorScheme(
    primary = Color(0xFF3730A3),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = Color(0xFF059669),
    onSecondary = Color.White,
    background = Color(0xFFF9FAFB),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE5E7EB)
)

private val IndigoDark = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFF34D399),
    onSecondary = Color(0xFF064E3B),
    background = Color(0xFF111827),
    surface = Color(0xFF1F2937),
    surfaceVariant = Color(0xFF374151)
)

private val ForestLight = lightColorScheme(
    primary = Color(0xFF1B5E20),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF0D3B10),
    secondary = Color(0xFFB45309),
    onSecondary = Color.White,
    background = Color(0xFFFAFDF9),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE8F5E9)
)

private val ForestDark = darkColorScheme(
    primary = Color(0xFF66BB6A),
    onPrimary = Color(0xFF0D3B10),
    primaryContainer = Color(0xFF1B5E20),
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = Color(0xFFF59E0B),
    onSecondary = Color(0xFF451A03),
    background = Color(0xFF0D140E),
    surface = Color(0xFF162118),
    surfaceVariant = Color(0xFF233326)
)

@Composable
fun HisabKhataTheme(
    darkTheme: Boolean,
    palette: AppColorPalette = AppColorPalette.EMERALD_LEDGER,
    content: @Composable () -> Unit
) {
    val colors = when (palette) {
        AppColorPalette.EMERALD_LEDGER -> if (darkTheme) EmeraldDark else EmeraldLight
        AppColorPalette.MIDNIGHT_INDIGO -> if (darkTheme) IndigoDark else IndigoLight
        AppColorPalette.FOREST_GOLD -> if (darkTheme) ForestDark else ForestLight
    }
    MaterialTheme(
        colorScheme = colors,
        typography = HisabKhataTypography,
        content = content
    )
}
