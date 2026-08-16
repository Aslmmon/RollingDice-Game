package com.aerobounce.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class PlatformType {
    STATIC_NEUTRAL, // Green - standard bounce
    CYAN_PHASE,     // Cyan - high bounce for Cyan, cracks if Amber
    AMBER_PHASE,    // Amber - high bounce for Amber, cracks if Cyan
    MOVING_CLOUD,   // Translates horizontally
    SHATTERING_GLASS// Breaks on 1st contact
}

@Serializable
data class Platform(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float = 90f,
    val height: Float = 16f,
    val type: PlatformType = PlatformType.STATIC_NEUTRAL,
    val initialX: Float = x,
    val moveSpeed: Float = 0f,
    val isShattered: Boolean = false,
    val isCracked: Boolean = false
) {
    val polarity: Polarity?
        get() = when (type) {
            PlatformType.CYAN_PHASE -> Polarity.CYAN
            PlatformType.AMBER_PHASE -> Polarity.AMBER
            else -> null
        }
}
