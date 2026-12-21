package com.example.smartstudy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SmartStudyColorScheme = darkColorScheme(
    primary = SmartPrimary,
    onPrimary = SmartBackground,

    background = SmartBackground,
    onBackground = SmartTextPrimary,

    surface = SmartSurface,
    onSurface = SmartTextPrimary,
    onSurfaceVariant = SmartTextSecondary,

    error = SmartError,
    onError = SmartBackground
)

@Composable
fun SmartStudyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SmartStudyColorScheme,
        typography = Typography,
        content = content
    )
}