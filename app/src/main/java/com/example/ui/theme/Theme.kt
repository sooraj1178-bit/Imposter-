package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ImmersiveDarkColorScheme = darkColorScheme(
    primary = Gold500,
    onPrimary = ImmersiveBlack,
    primaryContainer = ImmersiveSurfaceVariant,
    onPrimaryContainer = Gold400,
    secondary = Crimson500,
    onSecondary = Color.White,
    secondaryContainer = Crimson800,
    onSecondaryContainer = Crimson400,
    tertiary = Emerald500,
    onTertiary = ImmersiveBlack,
    background = ImmersiveBlack,
    onBackground = TextPrimaryLight,
    surface = ImmersiveCard,
    onSurface = TextPrimaryLight,
    surfaceVariant = ImmersiveSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = CardBorderGold
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ImmersiveDarkColorScheme,
        typography = Typography,
        content = content
    )
}

