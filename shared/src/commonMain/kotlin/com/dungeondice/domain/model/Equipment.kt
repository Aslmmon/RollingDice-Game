package com.dungeondice.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class SlotRequirement {
    ANY,
    MAX_4,
    MAX_3,
    MIN_5,
    EVEN_ONLY,
    ODD_ONLY,
    EXACT_6
}

@Serializable
enum class EquipmentEffectType {
    DAMAGE_EQUAL_VALUE,
    SHIELD_EQUAL_VALUE_X1_5,
    HEAVY_STUN_DAMAGE,
    EVEN_SPARK_DAMAGE,
    FROST_SHIELD_FREEZE,
    FIREBALL_BURN,
    POISON_DAGGER,
    SMOKE_BOMB_DODGE,
    LUCKY_COIN_REROLL,
    HEALING_SALVE
}

@Serializable
data class EquipmentCard(
    val id: String,
    val name: String,
    val description: String,
    val requirement: SlotRequirement,
    val effectType: EquipmentEffectType,
    val assignedDie: Die? = null,
    val isUsedThisTurn: Boolean = false,
    val iconName: String = "sword"
) {
    fun canAcceptDie(die: Die): Boolean {
        if (assignedDie != null || isUsedThisTurn) return false
        return when (requirement) {
            SlotRequirement.ANY -> true
            SlotRequirement.MAX_4 -> die.value <= 4
            SlotRequirement.MAX_3 -> die.value <= 3
            SlotRequirement.MIN_5 -> die.value >= 5
            SlotRequirement.EVEN_ONLY -> die.value % 2 == 0
            SlotRequirement.ODD_ONLY -> die.value % 2 != 0
            SlotRequirement.EXACT_6 -> die.value == 6
        }
    }
}
