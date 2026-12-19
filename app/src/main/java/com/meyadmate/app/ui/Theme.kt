package com.meyadmate.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Scheme = lightColorScheme(
    primary = Color(0xFFB8500A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFF1E0),
    onPrimaryContainer = Color(0xFF6B2F06),
    secondaryContainer = Color(0xFFFFEBD6),
    onSecondaryContainer = Color(0xFF8A3C07),
    background = Color(0xFFFFFBF7),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF2A1F17),
    onSurfaceVariant = Color(0xFF6B5A4D),
    surfaceVariant = Color(0xFFF4ECE4),
    outline = Color(0xFFE3D2C1),
    outlineVariant = Color(0xFFF1E2D3),
    error = Color(0xFF9B1C12),
)

@Composable
fun MeyadTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
