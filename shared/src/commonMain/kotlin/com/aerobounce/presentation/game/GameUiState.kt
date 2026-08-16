package com.aerobounce.presentation.game

import androidx.compose.runtime.Immutable
import com.aerobounce.domain.model.GameState
import com.aerobounce.domain.model.UserEntitlements

/**
 * Immutable snapshot of the Game screen UI state.
 */
@Immutable
data class GameUiState(
    val gameState: GameState = GameState(),
    val entitlements: UserEntitlements = UserEntitlements(),
    val isPaused: Boolean = false,
    val showPaywall: Boolean = false,
)
