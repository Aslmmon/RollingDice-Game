package com.aerobounce.core.audio

import androidx.compose.runtime.Composable

enum class SoundEffect {
    SUPER_BOUNCE,
    PENALTY_BOUNCE,
    GLASS_BREAK,
    GAME_OVER,
    PHASE_SHIFT
}

expect class AudioPlayer {
    fun playSound(sound: SoundEffect)
    fun release()
}

@Composable
expect fun rememberAudioPlayer(): AudioPlayer
