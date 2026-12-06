package com.mochitap.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val scheme = darkColorScheme(
    primary = Color(0xFFFF6B4A),
    onPrimary = Color(0xFF2A120C),
    background = Color(0xFF12141A),
    onBackground = Color(0xFFF6F1EA),
    surface = Color(0xFF1C1F28),
    onSurface = Color(0xFFF6F1EA),
    secondary = Color(0xFFE7D7C3),
    onSecondary = Color(0xFF2A241F),
)

@Composable
fun MochiTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}
