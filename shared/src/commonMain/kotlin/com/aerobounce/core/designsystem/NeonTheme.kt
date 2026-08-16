package com.aerobounce.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DeepVoid = Color(0xFF0B0B10)
val SurfaceCyber = Color(0xFF161622)
val SurfaceCyberVariant = Color(0xFF222234)

val NeonCyan = Color(0xFF00F0FF)
val MagmaAmber = Color(0xFFFFB300)
val PlasmaPurple = Color(0xFFA855F7)
val NeutralGreen = Color(0xFF10B981)
val GlassShatter = Color(0xFFE2E8F0)
val LaserPink = Color(0xFFEC4899)

val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)

private val CyberColorScheme = darkColorScheme(
    primary = NeonCyan,
    secondary = MagmaAmber,
    tertiary = PlasmaPurple,
    background = DeepVoid,
    surface = SurfaceCyber,
    surfaceVariant = SurfaceCyberVariant,
    onPrimary = Color.Black,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun NeonTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CyberColorScheme,
        content = content
    )
}
