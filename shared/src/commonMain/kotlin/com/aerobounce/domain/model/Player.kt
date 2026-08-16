package com.aerobounce.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class AvatarSkin(
    val id: String,
    val displayName: String,
    val isVipRequired: Boolean,
    val description: String
) {
    NEON_RUNNER("neon_runner", "Neon Runner", false, "Standard cyber climber avatar."),
    CYBER_PHOENIX("cyber_phoenix", "Cyber Phoenix", true, "Exclusive trailing jetpack glow skin."),
    PLASMA_DRAKE("plasma_drake", "Plasma Drake", true, "High-frequency aura skin with custom trail particles.")
}

@Serializable
data class Player(
    val x: Float = 180f,
    val y: Float = 500f,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val width: Float = 32f,
    val height: Float = 44f,
    val polarity: Polarity = Polarity.CYAN,
    val skin: AvatarSkin = AvatarSkin.NEON_RUNNER,
    val comboMultiplier: Int = 1,
    val isShielded: Boolean = false,
    val isAlive: Boolean = true
)
