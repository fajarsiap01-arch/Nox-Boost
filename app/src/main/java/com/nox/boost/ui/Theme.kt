package com.nox.boost.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val RogRed   = Color(0xFFFF0033)
val RogCyan  = Color(0xFF00E5FF)
val RogBg    = Color(0xFF0A0A0C)
val RogPanel = Color(0xFF121216)
val RogText  = Color(0xFFE5E7EB)
val RogDim   = Color(0xFF6B7280)

private val scheme = darkColorScheme(
    primary = RogRed,
    secondary = RogCyan,
    background = RogBg,
    surface = RogPanel,
    onPrimary = RogBg,
    onBackground = RogText,
    onSurface = RogText
)

@Composable
fun NoxTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}
