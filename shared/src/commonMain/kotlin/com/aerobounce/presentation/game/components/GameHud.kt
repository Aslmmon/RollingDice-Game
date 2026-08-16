package com.aerobounce.presentation.game.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aerobounce.core.designsystem.MagmaAmber
import com.aerobounce.core.designsystem.NeonCyan
import com.aerobounce.core.designsystem.TextSecondary
import com.aerobounce.domain.model.GameState
import com.aerobounce.domain.model.Polarity

/**
 * Single-responsibility HUD Overlay component.
 */
@Composable
fun GameHud(
    gameState: GameState,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp),
    ) {
        Column {
            Text(
                text = "${gameState.altitudeScore.toInt()}m",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = MagmaAmber,
            )
            Text(
                text = "BIOME: ${gameState.biome.title}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
            )
        }

        val phaseColor = if (gameState.player.polarity == Polarity.CYAN) NeonCyan else MagmaAmber
        Column(horizontalAlignment = Alignment.End) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(phaseColor.copy(alpha = 0.2f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "PHASE: ${gameState.player.polarity.name} (TAP TO SHIFT)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = phaseColor,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "📱 TILT DEVICE TO STEER",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
            )
        }
    }
}
