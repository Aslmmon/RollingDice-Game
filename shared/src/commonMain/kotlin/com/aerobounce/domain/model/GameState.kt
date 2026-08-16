package com.aerobounce.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class SuperBounceParticle(
    val id: String,
    val x: Float,
    val y: Float,
    val radius: Float = 10f,
    val maxRadius: Float = 60f,
    val alpha: Float = 1.0f,
    val colorHex: String = "#00F0FF"
)

@Serializable
data class FloatingText(
    val id: String,
    val text: String,
    val x: Float,
    val y: Float,
    val alpha: Float = 1.0f
)

@Serializable
data class GameState(
    val altitudeScore: Float = 0f,
    val highestAltitude: Float = 0f,
    val energyShards: Int = 0,
    val player: Player = Player(),
    val platforms: List<Platform> = emptyList(),
    val cameraY: Float = 0f,
    val biome: AtmosphericBiome = AtmosphericBiome.CYBER_VOID,
    val superBounceParticles: List<SuperBounceParticle> = emptyList(),
    val floatingTexts: List<FloatingText> = emptyList(),
    val screenShakeOffset: Float = 0f,
    val isGameOver: Boolean = false,
    val isPaused: Boolean = false,
    val isCeilingReachedInFreeMode: Boolean = false
)
