package com.dungeondice.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CharcoalBackground = Color(0xFF121214)
val SurfaceDark = Color(0xFF1E1E24)
val SurfaceVariantDark = Color(0xFF2A2A36)

val GoldAccent = Color(0xFFF59E0B)
val ArcaneViolet = Color(0xFF8B5CF6)
val BloodRed = Color(0xFFEF4444)
val ManaCyan = Color(0xFF06B6D4)
val ShieldBlue = Color(0xFF3B82F6)

val TextPrimary = Color(0xFFF9FAFB)
val TextSecondary = Color(0xFF9CA3AF)

private val DarkColorScheme = darkColorScheme(
    primary = GoldAccent,
    secondary = ArcaneViolet,
    tertiary = ManaCyan,
    background = CharcoalBackground,
    surface = SurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    error = BloodRed,
    onPrimary = Color.Black,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun DungeonTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
