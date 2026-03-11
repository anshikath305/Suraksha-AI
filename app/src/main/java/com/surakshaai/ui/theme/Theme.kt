package com.surakshaai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.surakshaai.ui.theme.*

private val DarkColorScheme = darkColorScheme(
    primary = EmergencyRed,
    onPrimary = TextPrimary,
    secondary = SecondaryIndigo,
    onSecondary = TextPrimary,
    tertiary = AlertYellow,
    onTertiary = DeepBlack,
    background = DeepBlack,
    onBackground = TextPrimary,
    surface = SoftDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    error = DangerRedSoft,
    onError = TextPrimary,
)

@Composable
fun SurakshaAITheme(
    // App is intentionally dark & high-contrast for safety use-cases
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}