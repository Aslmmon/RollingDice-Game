package com.aerobounce.core.util

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.CoreMotion.CMMotionManager
import platform.Foundation.NSOperationQueue

actual class TiltSensor {

    private val motionManager = CMMotionManager()
    private val _tiltXFlow = MutableStateFlow(0f)
    actual val tiltXFlow: StateFlow<Float> = _tiltXFlow.asStateFlow()

    @OptIn(ExperimentalForeignApi::class)
    actual fun startListening() {
        if (motionManager.isAccelerometerAvailable()) {
            motionManager.accelerometerUpdateInterval = 1.0 / 60.0
            motionManager.startAccelerometerUpdatesToQueue(NSOperationQueue.mainQueue) { data, _ ->
                data?.let { accelData ->
                    val rawX = accelData.acceleration.useContents { x.toFloat() }
                    // Match Android sign convention: negate X-axis and scale by 2.2f
                    // so that left tilt = negative on BOTH platforms (parity requirement).
                    val normalizedTilt = (-rawX / 2.2f).coerceIn(-1.0f, 1.0f)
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
