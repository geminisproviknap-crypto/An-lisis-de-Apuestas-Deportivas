package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Esquema oscuro principal de la aplicación
private val TacticalDarkColorScheme = darkColorScheme(
    primary = EmeraldAccent,
    onPrimary = OnEmeraldAccent,
    primaryContainer = DarkPitchGreenContainer,
    onPrimaryContainer = OnDarkPitchGreenContainer,
    secondary = TacticalBlue,
    onSecondary = OnTacticalBlue,
    secondaryContainer = DeepNavyContainer,
    onSecondaryContainer = OnDeepNavyContainer,
    tertiary = AmberAccent,
    onTertiary = OnAmberAccent,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberAccent,
    error = CrimsonError,
    onError = OnCrimsonError,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonError,
    background = ObsidianBackground,
    onBackground = TextPrimary,
    surface = DeepSlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = DeepSlateSurface,
    surfaceContainer = CardSurface,
    surfaceContainerHigh = CardSurfaceElevated,
    surfaceContainerHighest = ColorTokens.ElevatedHighest,
    outline = TextMuted,
    outlineVariant = HairlineBorder
)

private object ColorTokens {
    val ElevatedHighest = androidx.compose.ui.graphics.Color(0xFF2D3344)
}

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

/**
 * Tema principal en modo oscuro y minimalista para Análisis de Apuestas Deportivas.
 */
@Composable
fun AnalisisDeportivoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TacticalDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
