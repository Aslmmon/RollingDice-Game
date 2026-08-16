package com.aerobounce.core.util

import kotlinx.coroutines.flow.StateFlow

expect class TiltSensor {
    val tiltXFlow: StateFlow<Float> // Values between -1.0 (left tilt) and +1.0 (right tilt)

    fun startListening()
    fun stopListening()
}
