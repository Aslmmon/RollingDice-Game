package com.dungeondice.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class EntitlementId(val identifier: String) {
    ADVENTURER_PASS("adventurer_pass"),
    FULL_GAME_LIFETIME("full_game_lifetime")
}

@Serializable
enum class ProductId(val identifier: String) {
    SUB_ADVENTURER_PASS_MONTHLY("sub_adventurer_pass_monthly"),
    SUB_ADVENTURER_PASS_YEARLY("sub_adventurer_pass_yearly"),
    IAP_FULL_GAME_LIFETIME("iap_full_game_lifetime"),
    CONSUMABLE_REROLL_PACK_10("consumable_reroll_pack_10")
}

@Serializable
data class UserEntitlements(
    val hasAdventurerPass: Boolean = false,
    val hasLifetimeUnlock: Boolean = false,
    val rerollTokens: Int = 0
) {
    val canAccessMage: Boolean get() = hasAdventurerPass || hasLifetimeUnlock
    val canAccessRogue: Boolean get() = hasAdventurerPass || hasLifetimeUnlock
    val canAccessEndlessAbyss: Boolean get() = hasAdventurerPass || hasLifetimeUnlock
}
