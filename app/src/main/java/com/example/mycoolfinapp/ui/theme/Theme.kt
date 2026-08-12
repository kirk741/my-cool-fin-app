package com.example.mycoolfinapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AppColorScheme = darkColorScheme(
    background = BackgroundDark,
    surface = ElementDark,
    onBackground = TextWhite,
    onSurface = TextWhite,
    primary = CategoryColors[0],
    onPrimary = TextWhite,
    secondary = InactiveGray,
    error = InvalidRed,
    onError = TextWhite,
)

@Composable
fun MyCoolFinAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography,
        content = content
    )
}
