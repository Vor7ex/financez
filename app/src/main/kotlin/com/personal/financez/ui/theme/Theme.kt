package com.personal.financez.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FinanceZColorScheme = darkColorScheme(
    primary = VibrantGreen,
    onPrimary = DeepForestInk,
    secondary = SurfaceElevated,
    onSecondary = CrispMintInk,
    secondaryContainer = ForestAccent,
    onSecondaryContainer = CrispMintInk,
    tertiary = ExpenseAmber,
    onTertiary = OnExpenseDark,
    background = CanvasDark,
    onBackground = CrispMintInk,
    surface = SurfaceDark,
    onSurface = CrispMintInk,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = MutedGreenInk,
    surfaceContainer = SurfaceDark,
    surfaceContainerLow = CanvasDark,
    surfaceContainerHigh = SurfaceElevated,
    outline = SurfaceElevated,
    outlineVariant = SurfaceElevated,
    error = ErrorCoral,
    onError = OnErrorDark
)

@Composable
fun FinanceZTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FinanceZColorScheme,
        typography = FinanceZTypography,
        shapes = FinanceZShapes,
        content = content
    )
}
