package com.aerobounce.presentation.game.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aerobounce.core.designsystem.MagmaAmber
import com.aerobounce.core.designsystem.PlasmaPurple
import com.aerobounce.core.designsystem.SurfaceCyber
import com.aerobounce.core.designsystem.TextSecondary

/**
 * Single-responsibility Game Over Modal component.
 */
@Composable
fun GameOverOverlay(
    isCeilingReached: Boolean,
    altitudeScore: Float,
    onUnlockVip: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(SurfaceCyber)
                .padding(24.dp)
        ) {
            val titleText = if (isCeilingReached) "STRATOSPHERE REACHED!" else "GAME OVER"
            val subText = if (isCeilingReached) {
                "You reached the 2,500m free ceiling! Unlock VIP for Endless Sky."
            } else {
                "Altitude Record: ${altitudeScore.toInt()}m"
            }

            Text(titleText, fontSize = 26.sp, fontWeight = FontWeight.Black, color = MagmaAmber)
            Spacer(modifier = Modifier.height(6.dp))
            Text(subText, fontSize = 13.sp, color = TextSecondary)
            Spacer(modifier = Modifier.height(20.dp))

            if (isCeilingReached) {
                Button(
                    onClick = onUnlockVip,
                    colors = ButtonDefaults.buttonColors(containerColor = PlasmaPurple)
                ) {
                    Text("UNLOCK ENDLESS SKY REALM (VIP)", fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Button(
                onClick = onRestart,
                colors = ButtonDefaults.buttonColors(containerColor = MagmaAmber)
            ) {
                Text("PLAY AGAIN", fontWeight = FontWeight.Black, color = Color.Black)
            }
        }
    }
}
