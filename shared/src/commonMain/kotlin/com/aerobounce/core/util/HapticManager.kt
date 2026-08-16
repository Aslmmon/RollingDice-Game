package com.aerobounce.core.util

import androidx.compose.runtime.Composable

enum class HapticFeedbackType {
    LIGHT_IMPACT,
    HEAVY_IMPACT,
    SUCCESS,
    WARNING
}

expect class HapticManager {
    fun trigger(type: HapticFeedbackType)
}

@Composable
expect fun rememberHapticManager(): HapticManager
