package com.dungeondice.domain.model

object HeroPresets {

    val WARRIOR_STARTING_EQUIPMENT = listOf(
        EquipmentCard(
            id = "w_sword",
            name = "Iron Broadsword",
            description = "Accepts [Any Die]\nDeals damage equal to die value.",
            requirement = SlotRequirement.ANY,
            effectType = EquipmentEffectType.DAMAGE_EQUAL_VALUE,
            iconName = "sword"
        ),
        EquipmentCard(
            id = "w_shield",
            name = "Wooden Shield",
            description = "Accepts [Max 4]\nGrants Shield = Die x 1.5.",
            requirement = SlotRequirement.MAX_4,
            effectType = EquipmentEffectType.SHIELD_EQUAL_VALUE_X1_5,
            iconName = "shield"
        ),
        EquipmentCard(
            id = "w_hammer",
            name = "Heavy Hammer",
            description = "Accepts [Min 5]\nDeals Die + 4 damage & Stuns enemy.",
            requirement = SlotRequirement.MIN_5,
            effectType = EquipmentEffectType.HEAVY_STUN_DAMAGE,
            iconName = "hammer"
        )
    )

    val MAGE_STARTING_EQUIPMENT = listOf(
        EquipmentCard(
            id = "m_spark",
            name = "Arcane Spark",
            description = "Accepts [Even Only (2, 4, 6)]\nDeals 4 Arcane Damage.",
            requirement = SlotRequirement.EVEN_ONLY,
            effectType = EquipmentEffectType.EVEN_SPARK_DAMAGE,
            iconName = "spark"
        ),
        EquipmentCard(
            id = "m_frost",
            name = "Frost Barrier",
            description = "Accepts [Any Die]\nGrants Shield = Die & 1 Freeze stack.",
            requirement = SlotRequirement.ANY,
            effectType = EquipmentEffectType.FROST_SHIELD_FREEZE,
            iconName = "frost"
        ),
        EquipmentCard(
            id = "m_fireball",
            name = "Fireball",
            description = "Accepts [Odd Only (1, 3, 5)]\nDeals 6 Burn damage (Ignores armor).",
            requirement = SlotRequirement.ODD_ONLY,
            effectType = EquipmentEffectType.FIREBALL_BURN,
            iconName = "fireball"
        )
    )

    val ROGUE_STARTING_EQUIPMENT = listOf(
        EquipmentCard(
            id = "r_daggers",
            name = "Twin Daggers",
            description = "Accepts [Max 3]\nDeals 3 Damage + 2 Poison stacks.",
            requirement = SlotRequirement.MAX_3,
            effectType = EquipmentEffectType.POISON_DAGGER,
            iconName = "dagger"
        ),
        EquipmentCard(
            id = "r_smoke",
            name = "Smoke Bomb",
            description = "Accepts [Exact 6]\nGrants 100% Dodge on next enemy attack.",
            requirement = SlotRequirement.EXACT_6,
            effectType = EquipmentEffectType.SMOKE_BOMB_DODGE,
            iconName = "smoke"
        ),
        EquipmentCard(
            id = "r_coin",
            name = "Lucky Coin",
            description = "Accepts [Any Die]\nGrants 1 additional Reroll.",
            requirement = SlotRequirement.ANY,
            effectType = EquipmentEffectType.LUCKY_COIN_REROLL,
            iconName = "coin"
        )
    )

    fun createHero(heroClass: HeroClass): Hero {
        val equipment = when (heroClass) {
            HeroClass.WARRIOR -> WARRIOR_STARTING_EQUIPMENT
            HeroClass.MAGE -> MAGE_STARTING_EQUIPMENT
            HeroClass.ROGUE -> ROGUE_STARTING_EQUIPMENT
        }
        return Hero(
            heroClass = heroClass,
            equipment = equipment
        )
    }
}
