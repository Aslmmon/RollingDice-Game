package com.dungeondice.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class IntentType {
    ATTACK,
    DEFEND,
    ATTACK_AND_DEFEND,
    CURSE_DIE,
    HEAL
}

@Serializable
data class EnemyIntent(
    val type: IntentType,
    val primaryValue: Int,
    val secondaryValue: Int = 0,
    val description: String
)

@Serializable
data class Enemy(
    val id: String,
    val name: String,
    val hp: Int,
    val maxHp: Int,
    val shield: Int = 0,
    val currentIntent: EnemyIntent,
    val statusEffects: List<StatusEffect> = emptyList(),
    val isStunned: Boolean = false,
    val iconName: String = "goblin"
) {
    val isAlive: Boolean get() = hp > 0
}
