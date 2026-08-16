package com.aerobounce.core.audio

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

actual class AudioPlayer(private val context: Context) {
    actual fun playSound(sound: SoundEffect) {
        // Platform audio playback logic (SoundPool / MediaPlayer)
        // Stood up as clean platform bridge stub ready for sound assets
    }

    actual fun release() {
        // Release audio resources
    }
}

@Composable
actual fun rememberAudioPlayer(): AudioPlayer {
    val context = LocalContext.current
    val audioPlayer = remember(context) { AudioPlayer(context) }
    DisposableEffect(audioPlayer) {
        onDispose { audioPlayer.release() }
    }
    return audioPlayer
}
