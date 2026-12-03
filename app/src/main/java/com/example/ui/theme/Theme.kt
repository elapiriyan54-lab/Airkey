package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

@Composable
fun AirKeyTheme(
    themeStyle: AirKeyThemeStyle = AirKeyThemes.allThemes.first(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (themeStyle.isLight) {
        lightColorScheme(
            primary = themeStyle.accentPrimary,
            secondary = themeStyle.accentSecondary,
            background = themeStyle.backgroundColors.first(),
            surface = themeStyle.glassSurface,
            onPrimary = themeStyle.textPrimary,
            onBackground = themeStyle.textPrimary,
            onSurface = themeStyle.textPrimary
        )
    } else {
        darkColorScheme(
            primary = themeStyle.accentPrimary,
            secondary = themeStyle.accentSecondary,
            background = themeStyle.backgroundColors.first(),
            surface = themeStyle.glassSurface,
            onPrimary = themeStyle.textPrimary,
            onBackground = themeStyle.textPrimary,
            onSurface = themeStyle.textPrimary
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
