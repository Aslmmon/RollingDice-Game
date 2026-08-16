package com.dungeondice.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class HeroClass(
    val displayName: String,
    val isVipRequired: Boolean,
    val baseHp: Int,
    val baseRerolls: Int,
    val description: String
) {
    WARRIOR("Warrior", false, 30, 1, "High brute physical defense and reliable high-roll scaling."),
    MAGE("Mage", true, 22, 1, "Elemental combos (Burn, Freeze reduces enemy damage)."),
    ROGUE("Rogue", true, 24, 2, "High dice reroll count, critical strike on exact 6s.")
}

@Serializable
data class Hero(
    val heroClass: HeroClass,
    val hp: Int = heroClass.baseHp,
    val maxHp: Int = heroClass.baseHp,
    val shield: Int = 0,
    val diceCount: Int = 3,
    val equipment: List<EquipmentCard> = emptyList(),
    val statusEffects: List<StatusEffect> = emptyList(),
    val isDodgingNextAttack: Boolean = false
) {
    val isAlive: Boolean get() = hp > 0
}
