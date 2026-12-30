package com.veltara.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// VELTARA FLOW palette from 16-SMART-AGENT-WORKSPACE/05-MODERN-UI.md
val Ink = Color(0xFF0B0D15)
val SurfaceColor = Color(0xFF141826)
val Raised = Color(0xFF1B2132)
val TextPrimary = Color(0xFFF1F5F9)
val TextSecondary = Color(0xFFAAB4C8)
val Violet = Color(0xFFA78BFA)
val Cyan = Color(0xFF67E8F9)
val Green = Color(0xFF65E0AA)
val Amber = Color(0xFFF8C779)
val Red = Color(0xFFFF9B9B)

private val colors = darkColorScheme(
    primary = Violet, onPrimary = Ink,
    primaryContainer = Color(0xFF2D2650), onPrimaryContainer = TextPrimary,
    secondary = Cyan, onSecondary = Ink,
    secondaryContainer = Color(0xFF15333D), onSecondaryContainer = Cyan,
    background = Ink, onBackground = TextPrimary,
    surface = Ink, onSurface = TextPrimary,
    surfaceVariant = Raised, onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = Ink, surfaceContainerLow = SurfaceColor, surfaceContainer = SurfaceColor,
    surfaceContainerHigh = Raised, surfaceContainerHighest = Raised,
    outline = Color(0xFF3A4360), outlineVariant = Color(0xFF262D45),
    error = Red, onError = Ink,
)

@Composable
fun VeltaraTheme(content: @Composable () -> Unit) = MaterialTheme(colorScheme = colors, content = content)
