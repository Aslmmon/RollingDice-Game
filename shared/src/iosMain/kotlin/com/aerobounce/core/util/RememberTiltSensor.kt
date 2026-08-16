package com.aerobounce.core.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberTiltSensor(): TiltSensor {
    return remember { TiltSensor() }
}
