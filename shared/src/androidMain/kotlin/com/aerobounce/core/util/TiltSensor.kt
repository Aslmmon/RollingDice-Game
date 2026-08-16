package com.aerobounce.core.util

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

actual class TiltSensor(private val context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val _tiltXFlow = MutableStateFlow(0f)
    actual val tiltXFlow: StateFlow<Float> = _tiltXFlow.asStateFlow()

    actual fun startListening() {
        accelerometer?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    actual fun stopListening() {
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val rawX = event.values[0]
            // High sensitivity normalized tilt (-1.0 to +1.0)
            val normalizedTilt = (-rawX / 2.2f).coerceIn(-1.0f, 1.0f)
            _tiltXFlow.value = normalizedTilt
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
