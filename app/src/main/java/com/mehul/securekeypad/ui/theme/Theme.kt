package com.mehul.securekeypad.ui.theme


import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable





private val AppColorsScheme = darkColorScheme(
    background = appBackground,
    primary = BGkeypadORIcon,
    onPrimary = grayColor,
    secondary =whiteColor,
    onSecondary = iconColor
        )

@Composable
fun SecurekeypadTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppColorsScheme,
        typography = Typography,
        content = content
    )
}