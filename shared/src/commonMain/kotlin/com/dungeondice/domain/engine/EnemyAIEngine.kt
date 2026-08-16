package com.dungeondice.domain.engine

import com.dungeondice.domain.model.EncounterType
import com.dungeondice.domain.model.Enemy
import com.dungeondice.domain.model.EnemyIntent
import com.dungeondice.domain.model.IntentType
import kotlin.random.Random

object EnemyAIEngine {

    fun generateEnemyForEncounter(act: Int, encounterType: EncounterType, random: Random = Random): Enemy {
        return when (encounterType) {
            EncounterType.COMMON_MONSTER, EncounterType.COMMON_MONSTER_WITH_ITEM -> {
                val names = listOf("Goblin Scout", "Slime Crawler", "Skeleton Sentry", "Cave Bat")
                val baseHp = 14 + (act - 1) * 8
                val hp = baseHp + random.nextInt(-2, 3)
                Enemy(
                    id = "common_${random.nextInt(1000, 9999)}",
                    name = names.random(random),
                    hp = hp,
                    maxHp = hp,
                    currentIntent = generateIntent(1, random),
                    iconName = "goblin"
                )
            }
            EncounterType.ELITE_MONSTER -> {
                val names = listOf("Orc Berserker", "Dark Cultist", "Stone Gargoyle")
                val hp = 28 + (act - 1) * 12
                Enemy(
                    id = "elite_${random.nextInt(1000, 9999)}",
                    name = names.random(random),
                    hp = hp,
                    maxHp = hp,
                    currentIntent = generateIntent(2, random),
                    iconName = "orc"
                )
            }
            EncounterType.ACT_BOSS -> {
                val name = if (act == 1) "Dungeon Golem" else "Dragonling Tyrant"
                val hp = 45 + (act - 1) * 25
                Enemy(
                    id = "boss_act_$act",
                    name = name,
                    hp = hp,
                    maxHp = hp,
                    currentIntent = generateIntent(3, random),
                    iconName = "dragon"
                )
            }
            EncounterType.MERCHANT -> {
                // No combat enemy during merchant encounter
                Enemy(
                    id = "merchant",
                    name = "Tavern Merchant",
                    hp = 999,
                    maxHp = 999,
                    currentIntent = EnemyIntent(IntentType.DEFEND, 0, description = "Trading goods"),
                    iconName = "merchant"
                )
            }
        }
    }

    fun generateIntent(tier: Int, random: Random = Random): EnemyIntent {
        val roll = random.nextInt(1, 101)
        val attackDmg = 4 + tier * 2 + random.nextInt(0, 3)
        val shieldVal = 3 + tier * 2

        return when {
            roll <= 50 -> EnemyIntent(
                type = IntentType.ATTACK,
                primaryValue = attackDmg,
                description = "Attacks for $attackDmg DMG"
            )
            roll <= 80 -> EnemyIntent(
                type = IntentType.ATTACK_AND_DEFEND,
                primaryValue = (attackDmg * 0.75).toInt().coerceAtLeast(3),
                secondaryValue = shieldVal,
                description = "Attacks for ${(attackDmg * 0.75).toInt()} DMG & gains $shieldVal Armor"
            )
            else -> EnemyIntent(
                type = IntentType.DEFEND,
                primaryValue = shieldVal + 4,
                description = "Gains ${shieldVal + 4} Armor"
            )
        }
    }
}
