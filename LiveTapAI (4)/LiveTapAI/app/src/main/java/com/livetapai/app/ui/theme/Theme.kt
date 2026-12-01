package com.livetapai.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object LT {
    val Bg = Color(0xFF0B0F17)
    val Surface = Color(0xFF121927)
    val Surface2 = Color(0xFF1B2538)
    val Outline = Color(0xFF263248)
    val OnSurface = Color(0xFFE6EBF5)
    val Muted = Color(0xFF8A96AD)
    val Primary = Color(0xFF22D3EE)
    val Violet = Color(0xFF8B5CF6)
    val Danger = Color(0xFFEF4444)
    val Success = Color(0xFF22C55E)
    val Warn = Color(0xFFF59E0B)
}

private val Scheme = darkColorScheme(
    primary = LT.Primary,
    onPrimary = Color(0xFF00232A),
    secondary = LT.Violet,
    background = LT.Bg,
    onBackground = LT.OnSurface,
    surface = LT.Surface,
    onSurface = LT.OnSurface,
    surfaceVariant = LT.Surface2,
    onSurfaceVariant = LT.Muted,
    outline = LT.Outline,
    error = LT.Danger,
)

@Composable
fun LiveTapTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
