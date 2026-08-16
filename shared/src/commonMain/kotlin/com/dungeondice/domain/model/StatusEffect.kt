package com.dungeondice.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class StatusEffectType {
    POISON,
    BURN,
    FREEZE,
    STUN
}

@Serializable
data class StatusEffect(
    val type: StatusEffectType,
    val stacks: Int
)
