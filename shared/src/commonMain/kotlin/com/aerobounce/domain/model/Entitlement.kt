package com.aerobounce.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class EntitlementId(val identifier: String) {
    AERO_VIP_CLUB("aero_vip_club"),
    LIFETIME_ARCADE_PASS("lifetime_arcade_pass")
}

@Serializable
enum class ProductId(val identifier: String) {
    SUB_AERO_PASS_MONTHLY("sub_aero_pass_monthly"),
    SUB_AERO_PASS_YEARLY("sub_aero_pass_yearly"),
    IAP_LIFETIME_ARCADE_PASS("iap_lifetime_arcade_pass"),
    CONSUMABLE_REVIVE_PACK_5("consumable_revive_pack_5")
}

@Serializable
data class UserEntitlements(
    val hasAeroVipPass: Boolean = false,
    val hasLifetimeArcadePass: Boolean = false,
    val reviveBoostTokens: Int = 0
) {
    val canAccessEndlessSky: Boolean get() = hasAeroVipPass || hasLifetimeArcadePass
    val canAccessPremiumSkins: Boolean get() = hasAeroVipPass || hasLifetimeArcadePass
}
