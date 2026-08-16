package com.aerobounce.presentation.game

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.aerobounce.core.audio.rememberAudioPlayer
import com.aerobounce.core.util.HapticFeedbackType
import com.aerobounce.core.util.rememberHapticManager
import com.aerobounce.core.util.rememberTiltSensor
import com.aerobounce.domain.model.AvatarSkin
import com.aerobounce.presentation.canvas.GameCanvas
import com.aerobounce.presentation.game.components.GameHud
import com.aerobounce.presentation.game.components.GameOverOverlay
import com.aerobounce.presentation.paywall.PaywallBottomSheet
import org.koin.compose.viewmodel.koinViewModel

/**
 * Game screen entry point.
 *
 * Stateful Container composable — state provided by [GameViewModel] injected via [koinViewModel].
 */
@Composable
fun GameScreen(
    selectedSkin: AvatarSkin,
    onNavigateLocker: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GameViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val audioPlayer = rememberAudioPlayer()
    val hapticManager = rememberHapticManager()

    // --- Tilt sensor lifecycle ---
    val tiltSensor = rememberTiltSensor()
    DisposableEffect(Unit) {
        tiltSensor.startListening()
        onDispose { tiltSensor.stopListening() }
    }
    val rawTiltX by tiltSensor.tiltXFlow.collectAsState()
    // Forward tilt readings to ViewModel
    LaunchedEffect(rawTiltX) {
        if (rawTiltX != 0f) viewModel.onTilt(rawTiltX)
    }

    // --- One-shot effects ---
    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                GameUiEffect.NavigateToLocker -> onNavigateLocker()
                GameUiEffect.OpenPaywall -> { /* showPaywall state already updated */ }
                is GameUiEffect.TriggerHaptic -> {
                    val type = if (effect.isHeavy) HapticFeedbackType.HEAVY_IMPACT else HapticFeedbackType.LIGHT_IMPACT
                    hapticManager.trigger(type)
                }
                is GameUiEffect.PlaySound -> {
                    // AudioPlayer system ready
                }
            }
        }
    }

    // --- Screen dimensions — initialized in ViewModel ---
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val screenWidthDp = maxWidth.value
        val screenHeightDp = maxHeight.value

        LaunchedEffect(screenWidthDp, screenHeightDp) {
            viewModel.initScreen(screenWidthDp, screenHeightDp, selectedSkin.id)
        }

        GameContent(
            uiState = uiState,
            onTap = viewModel::onTap,
            onDrag = viewModel::onDrag,
            onDismissPaywall = viewModel::onDismissPaywall,
            onRestart = viewModel::onRestart,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/**
 * Pure rendering layout composable — accepts UiState and explicit action callbacks.
 */
@Composable
private fun GameContent(
    uiState: GameUiState,
    onTap: () -> Unit,
    onDrag: (Float) -> Unit,
    onDismissPaywall: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gameState = uiState.gameState

    Box(modifier = modifier) {
        // 1. Game Canvas
        GameCanvas(
            state = gameState,
            onTapPhaseShift = onTap,
            onDragMove = onDrag,
        )

        // 2. HUD
        GameHud(
            gameState = gameState,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        // 3. Game Over Overlay
        if (gameState.isGameOver) {
            GameOverOverlay(
                isCeilingReached = gameState.isCeilingReachedInFreeMode,
                altitudeScore = gameState.altitudeScore,
                onUnlockVip = onDismissPaywall,
                onRestart = onRestart,
            )
        }

        // 4. Paywall Sheet
        if (uiState.showPaywall) {
            PaywallBottomSheet(
                onPurchaseProduct = { onDismissPaywall() },
                onRestorePurchases = { onDismissPaywall() },
                onDismiss = { onDismissPaywall() },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
