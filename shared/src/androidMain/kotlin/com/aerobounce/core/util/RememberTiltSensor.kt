package com.aerobounce.core.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberTiltSensor(): TiltSensor {
    val context = LocalContext.current
    return remember(context) { TiltSensor(context) }
}
