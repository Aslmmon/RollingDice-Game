package com.aerobounce.presentation.game

/**
 * One-shot UI events for the Game screen (navigation, audio, haptics).
 */
sealed interface GameUiEffect {
    /** Request native audio playback. */
    data class PlaySound(val soundId: String) : GameUiEffect

    /** Request platform haptic feedback. */
    data class TriggerHaptic(val isHeavy: Boolean) : GameUiEffect

    /** Navigate back to the avatar skin locker. */
    data object NavigateToLocker : GameUiEffect

    /** Open the RevenueCat paywall. */
    data object OpenPaywall : GameUiEffect
}
