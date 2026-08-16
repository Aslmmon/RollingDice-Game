package com.aerobounce.core.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember

actual class AudioPlayer {
    actual fun playSound(sound: SoundEffect) {
        // Platform AudioServicesPlaySystemSound / AVAudioPlayer logic
    }

    actual fun release() {
        // Release audio resources
    }
}

@Composable
actual fun rememberAudioPlayer(): AudioPlayer {
    val audioPlayer = remember { AudioPlayer() }
    DisposableEffect(audioPlayer) {
        onDispose { audioPlayer.release() }
    }
    return audioPlayer
}
