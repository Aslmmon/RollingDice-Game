package com.aerobounce.presentation.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aerobounce.core.designsystem.MagmaAmber
import com.aerobounce.core.designsystem.NeonCyan
import com.aerobounce.core.designsystem.PlasmaPurple
import com.aerobounce.core.designsystem.SurfaceCyber
import com.aerobounce.core.designsystem.TextSecondary
import com.aerobounce.core.util.rememberTiltSensor
import com.aerobounce.domain.engine.PhysicsEngine
import com.aerobounce.domain.engine.WorldGenerator
import com.aerobounce.domain.model.GameState
import com.aerobounce.domain.model.Polarity
import com.aerobounce.domain.model.UserEntitlements
import com.aerobounce.presentation.canvas.GameCanvas
import com.aerobounce.presentation.paywall.PaywallBottomSheet
import kotlinx.coroutines.delay

@Composable
fun GameScreen(
    initialState: GameState,
    entitlements: UserEntitlements,
    onNavigateLocker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tiltSensor = rememberTiltSensor()
    val rawTiltX by tiltSensor.tiltXFlow.collectAsState()

    DisposableEffect(Unit) {
        tiltSensor.startListening()
        onDispose {
            tiltSensor.stopListening()
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val screenWidthDp = maxWidth.value
        val screenHeightDp = maxHeight.value

        var gameState by remember(screenWidthDp, screenHeightDp) {
            val initialPlatforms = WorldGenerator.createInitialPlatforms(screenWidthDp, screenHeightDp)
            val updatedPlayer = initialState.player.copy(
                x = (screenWidthDp - initialState.player.width) / 2f,
                y = screenHeightDp - 180f
            )
            mutableStateOf(
                initialState.copy(
                    player = updatedPlayer,
                    platforms = initialPlatforms
                )
            )
        }
        var showPaywallSheet by remember { mutableStateOf(false) }

        // Remember updated references to prevent coroutine cancellation & input lag stutter!
        val currentTiltX by rememberUpdatedState(rawTiltX)
        val currentWidth by rememberUpdatedState(screenWidthDp)
        val currentHeight by rememberUpdatedState(screenHeightDp)
        val hasVipPass by rememberUpdatedState(entitlements.canAccessEndlessSky)

        // Lock 60 FPS Game Loop keying strictly on game state lifetime (zero coroutine restarts on tilt change!)
        LaunchedEffect(gameState.isGameOver, gameState.isPaused) {
            while (!gameState.isGameOver && !gameState.isPaused) {
                delay(16L)
                gameState = PhysicsEngine.step(
                    state = gameState,
                    dt = 0.016f,
                    screenWidth = currentWidth,
                    screenHeight = currentHeight,
                    hasVipPass = hasVipPass,
                    tiltX = currentTiltX
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            // Render 2D Game Canvas
            GameCanvas(
                state = gameState,
                onTapPhaseShift = {
                    if (!gameState.isGameOver) {
                        gameState = PhysicsEngine.togglePlayerPolarity(gameState)
                    }
                },
                onDragMove = { targetX ->
                    if (!gameState.isGameOver && currentTiltX == 0f) {
                        gameState = PhysicsEngine.setPlayerHorizontalTarget(gameState, targetX)
                    }
                }
            )

            // HUD OVERLAY (Responsive Top Bar)
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp, start = 20.dp, end = 20.dp)
            ) {
                Column {
                    Text(
                        text = "${gameState.altitudeScore.toInt()}m",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = MagmaAmber
                    )
                    Text(
                        text = "BIOME: ${gameState.biome.title}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                }

                // Polarity Phase Indicator & Tilt Mode Badge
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
                            color = phaseColor
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "📱 TILT DEVICE TO STEER",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                }
            }

            // GAME OVER / CEILING REACHED OVERLAY
            if (gameState.isGameOver) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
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
                        val titleText = if (gameState.isCeilingReachedInFreeMode) "STRATOSPHERE REACHED!" else "GAME OVER"
                        val subText = if (gameState.isCeilingReachedInFreeMode) {
                            "You reached the 2,500m free ceiling! Unlock VIP for Endless Sky."
                        } else {
                            "Altitude Record: ${gameState.altitudeScore.toInt()}m"
                        }

                        Text(
                            text = titleText,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = MagmaAmber
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = subText,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        if (gameState.isCeilingReachedInFreeMode) {
                            Button(
                                onClick = { showPaywallSheet = true },
                                colors = ButtonDefaults.buttonColors(containerColor = PlasmaPurple)
                            ) {
                                Text("UNLOCK ENDLESS SKY REALM (VIP)", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        Button(
                            onClick = onNavigateLocker,
                            colors = ButtonDefaults.buttonColors(containerColor = MagmaAmber)
                        ) {
                            Text("PLAY AGAIN", fontWeight = FontWeight.Black, color = Color.Black)
                        }
                    }
                }
            }

            if (showPaywallSheet) {
                PaywallBottomSheet(
                    onPurchaseProduct = { showPaywallSheet = false },
                    onRestorePurchases = { showPaywallSheet = false },
                    onDismiss = { showPaywallSheet = false },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}
