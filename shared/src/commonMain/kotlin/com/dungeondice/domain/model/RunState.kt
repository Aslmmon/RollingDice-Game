package com.dungeondice.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class EncounterType {
    COMMON_MONSTER,
    COMMON_MONSTER_WITH_ITEM,
    ELITE_MONSTER,
    MERCHANT,
    ACT_BOSS
}

@Serializable
data class RunState(
    val act: Int = 1,
    val encounterIndex: Int = 1, // 1 to 5 per act
    val encounterType: EncounterType = EncounterType.COMMON_MONSTER,
    val hero: Hero,
    val enemy: Enemy?,
    val dicePool: List<Die> = emptyList(),
    val rerollsRemaining: Int = 1,
    val cloverTokens: Int = 0,
    val gold: Int = 0,
    val isTurnInProgress: Boolean = false,
    val isRunCompleted: Boolean = false,
    val isGameOver: Boolean = false,
    val logs: List<String> = emptyList()
)
