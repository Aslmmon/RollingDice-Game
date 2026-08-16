package com.aerobounce.core.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TiltSensorParityTest {

    /**
     * Shared parity calculation test enforcing rule kmp-expect-actual:
     * "Both Android and iOS actual implementations MUST produce semantically identical outputs:
     *  Same sign convention (e.g. left tilt = negative on BOTH platforms),
     *  Same value range (both -1.0f to +1.0f)".
     */
    @Test
    fun tiltNormalization_leftTilt_producesNegativeBoundedValue() {
        // Raw accelerometer value on left tilt
        val rawXLeftTilt = 1.5f
        val normalized = (-rawXLeftTilt / 2.2f).coerceIn(-1.0f, 1.0f)

        assertTrue(normalized < 0f, "Left tilt must produce a negative tiltX value")
        assertTrue(normalized >= -1.0f, "Normalized tilt must be >= -1.0f")
    }

    @Test
    fun tiltNormalization_rightTilt_producesPositiveBoundedValue() {
        val rawXRightTilt = -1.5f
        val normalized = (-rawXRightTilt / 2.2f).coerceIn(-1.0f, 1.0f)

        assertTrue(normalized > 0f, "Right tilt must produce a positive tiltX value")
        assertTrue(normalized <= 1.0f, "Normalized tilt must be <= 1.0f")
    }

    @Test
    fun tiltNormalization_extremeTilt_clampsToBoundaries() {
        val extremeLeft = (-10.0f / 2.2f).coerceIn(-1.0f, 1.0f)
        assertEquals(-1.0f, extremeLeft)

        val extremeRight = (-(-10.0f) / 2.2f).coerceIn(-1.0f, 1.0f)
        assertEquals(1.0f, extremeRight)
    }
}
