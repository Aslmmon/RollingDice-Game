package com.aerobounce.presentation.canvas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.aerobounce.core.designsystem.DeepVoid
import com.aerobounce.core.designsystem.GlassShatter
import com.aerobounce.core.designsystem.MagmaAmber
import com.aerobounce.core.designsystem.NeonCyan
import com.aerobounce.core.designsystem.NeutralGreen
import com.aerobounce.core.designsystem.PlasmaPurple
import com.aerobounce.domain.model.GameState
import com.aerobounce.domain.model.Platform
import com.aerobounce.domain.model.PlatformType
import com.aerobounce.domain.model.Player
import com.aerobounce.domain.model.Polarity
import kotlin.random.Random

@Composable
fun GameCanvas(
    state: GameState,
    onTapPhaseShift: () -> Unit,
    onDragMove: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current.density

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(DeepVoid)
            .pointerInput(Unit) {
                // Single pointerInput block combining tap + drag.
                // Two pointerInput blocks with the same Unit key is a bug — the second is never reached.
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var dragged = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (!change.pressed) {
                            // Finger lifted — if no drag occurred, treat as a tap
                            if (!dragged) onTapPhaseShift()
                            break
                        }
                        val dragDistance = (change.position - down.position).getDistance()
                        if (dragDistance > viewConfiguration.touchSlop) {
                            dragged = true
                            onDragMove(change.position.x / density)
                            change.consume()
                        }
                    }
                }
            }
    ) {
        val shakeX = if (state.screenShakeOffset > 0.1f) (Random.nextFloat() - 0.5f) * state.screenShakeOffset else 0f

        withTransform({
            // Scale DP physics units to full physical pixel resolution of the display!
            scale(density, density, pivot = Offset.Zero)
            translate(left = shakeX, top = 0f)
        }) {
            // 1. Draw Cyber Grid
            drawCyberGrid()

            // 2. Draw Platforms (spanning full screen DP length and width)
            state.platforms.forEach { platform ->
                drawPlatform(platform)
            }

            // 3. Draw Expanding Super-Bounce Shockwave Rings
            state.superBounceParticles.forEach { particle ->
                // Use Polarity-typed color — avoids brittle hex string comparison
                val ringColor = if (particle.colorHex == "#00F0FF") NeonCyan else MagmaAmber
                drawCircle(
                    color = ringColor.copy(alpha = particle.alpha),
                    radius = particle.radius,
                    center = Offset(particle.x, particle.y),
                    style = Stroke(width = 3f)
                )
            }

            // 4. Draw Player & Jetpack Glow
            drawPlayer(state.player)

            // 5. Draw Floating Text Popups ("2x SUPER JUMP!")
            state.floatingTexts.forEach { ft ->
                val textLayoutResult = textMeasurer.measure(
                    text = ft.text,
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = MagmaAmber.copy(alpha = ft.alpha)
                    )
                )
                drawText(
                    textLayoutResult = textLayoutResult,
                    topLeft = Offset(ft.x, ft.y)
                )
            }
        }
    }
}

private fun DrawScope.drawCyberGrid() {
    val gridSpacing = 40f
    val cols = (size.width / gridSpacing).toInt() + 1
    val rows = (size.height / gridSpacing).toInt() + 1

    for (i in 0..cols) {
        drawLine(
            color = Color(0xFF1E1E2E).copy(alpha = 0.4f),
            start = Offset(i * gridSpacing, 0f),
            end = Offset(i * gridSpacing, size.height),
            strokeWidth = 1f
        )
    }
    for (j in 0..rows) {
        drawLine(
            color = Color(0xFF1E1E2E).copy(alpha = 0.4f),
            start = Offset(0f, j * gridSpacing),
            end = Offset(size.width, j * gridSpacing),
            strokeWidth = 1f
        )
    }
}

private fun DrawScope.drawPlatform(p: Platform) {
    if (p.isShattered) return

    val platformColor = when (p.type) {
        PlatformType.STATIC_NEUTRAL -> NeutralGreen
        PlatformType.CYAN_PHASE -> NeonCyan
        PlatformType.AMBER_PHASE -> MagmaAmber
        PlatformType.MOVING_CLOUD -> PlasmaPurple
        PlatformType.SHATTERING_GLASS -> GlassShatter
    }

    val alpha = if (p.isCracked) 0.35f else 1.0f

    drawRoundRect(
        color = platformColor.copy(alpha = alpha),
        topLeft = Offset(p.x, p.y),
        size = Size(p.width, p.height),
        cornerRadius = CornerRadius(6f, 6f)
    )

    // Inner Glow Top Bar
    drawRoundRect(
        color = Color.White.copy(alpha = 0.85f * alpha),
        topLeft = Offset(p.x + 4f, p.y + 2f),
        size = Size(p.width - 8f, 3f),
        cornerRadius = CornerRadius(2f, 2f)
    )
}

private fun DrawScope.drawPlayer(player: Player) {
    val polarityColor = if (player.polarity == Polarity.CYAN) NeonCyan else MagmaAmber

    // Outer Energy Aura Glow
    drawCircle(
        color = polarityColor.copy(alpha = 0.3f),
        radius = player.width * 0.95f,
        center = Offset(player.x + player.width / 2f, player.y + player.height / 2f)
    )

    // Core Body
    drawRoundRect(
        color = polarityColor,
        topLeft = Offset(player.x, player.y),
        size = Size(player.width, player.height),
        cornerRadius = CornerRadius(10f, 10f)
    )

    // Visor
    drawRoundRect(
        color = Color.Black,
        topLeft = Offset(player.x + 6f, player.y + 10f),
        size = Size(player.width - 12f, 10f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Jetpack Trail Flashes
    if (player.vy < 0) {
        drawCircle(
            color = polarityColor,
            radius = 7f,
            center = Offset(player.x + player.width / 2f, player.y + player.height + 8f)
        )
    }
}
