package com.aerobounce.core.util

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.CoreMotion.CMMotionManager
import platform.Foundation.NSOperationQueue

actual class TiltSensor {

    private val motionManager = CMMotionManager()
    private val _tiltXFlow = MutableStateFlow(0f)
    actual val tiltXFlow: StateFlow<Float> = _tiltXFlow.asStateFlow()

    actual fun startListening() {
        if (motionManager.isAccelerometerAvailable()) {
            motionManager.accelerometerUpdateInterval = 1.0 / 60.0
            motionManager.startAccelerometerUpdatesToQueue(NSOperationQueue.mainQueue) { data, _ ->
                data?.let {
                    val rawX = it.acceleration.x.toFloat()
                    val normalizedTilt = rawX.coerceIn(-1.0f, 1.0f)
                    _tiltXFlow.value = normalizedTilt
                }
            }
        }
    }

    actual fun stopListening() {
        if (motionManager.isAccelerometerActive()) {
            motionManager.stopAccelerometerUpdates()
        }
    }
}
