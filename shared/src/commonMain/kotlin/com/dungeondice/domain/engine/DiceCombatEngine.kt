package com.dungeondice.domain.engine

import com.dungeondice.domain.model.Die
import com.dungeondice.domain.model.Enemy
import com.dungeondice.domain.model.EquipmentEffectType
import com.dungeondice.domain.model.Hero
import com.dungeondice.domain.model.IntentType
import com.dungeondice.domain.model.RunState
import com.dungeondice.domain.model.StatusEffect
import com.dungeondice.domain.model.StatusEffectType
import kotlin.random.Random

object DiceCombatEngine {

    fun startNewTurn(state: RunState, random: Random = Random): RunState {
        val hero = state.hero.copy(
            shield = 0,
            isDodgingNextAttack = false
        )
        val enemy = state.enemy?.copy(shield = 0)

        // Generate initial dice pool for hero
        val newDice = List(hero.diceCount) { index ->
            Die(
                id = "die_$index",
                value = random.nextInt(1, 7),
                isLocked = false,
                isAssigned = false
            )
        }

        // Reset equipment slots for new turn
        val resetEquipment = hero.equipment.map { eq ->
            eq.copy(assignedDie = null, isUsedThisTurn = false)
        }

        val log = "Turn started. Rolled ${newDice.size} dice."

        return state.copy(
            hero = hero.copy(equipment = resetEquipment),
            enemy = enemy,
            dicePool = newDice,
            rerollsRemaining = hero.heroClass.baseRerolls,
            isTurnInProgress = true,
            logs = state.logs + log
        )
    }

    fun toggleDieLock(state: RunState, dieId: String): RunState {
        val updatedDice = state.dicePool.map { die ->
            if (die.id == dieId && !die.isAssigned) {
                die.copy(isLocked = !die.isLocked)
            } else {
                die
            }
        }
        return state.copy(dicePool = updatedDice)
    }

    fun rerollDice(state: RunState, random: Random = Random): RunState {
        if (state.rerollsRemaining <= 0 && state.cloverTokens <= 0) return state

        val consumesClover = state.rerollsRemaining <= 0
        val updatedRerolls = if (consumesClover) state.rerollsRemaining else state.rerollsRemaining - 1
        val updatedClover = if (consumesClover) (state.cloverTokens - 1).coerceAtLeast(0) else state.cloverTokens

        val updatedDice = state.dicePool.map { die ->
            if (!die.isLocked && !die.isAssigned) {
                die.copy(value = random.nextInt(1, 7))
            } else {
                die
            }
        }

        val log = if (consumesClover) "Used Lucky Clover token to reroll!" else "Rerolled unlocked dice."

        return state.copy(
            dicePool = updatedDice,
            rerollsRemaining = updatedRerolls,
            cloverTokens = updatedClover,
            logs = state.logs + log
        )
    }

    fun assignDieToSlot(state: RunState, dieId: String, equipmentId: String): RunState {
        val die = state.dicePool.find { it.id == dieId } ?: return state
        val card = state.hero.equipment.find { it.id == equipmentId } ?: return state

        if (!card.canAcceptDie(die)) return state

        // If card already had a die assigned, unassign it first
        val previousDieId = card.assignedDie?.id

        val updatedDicePool = state.dicePool.map { d ->
            when (d.id) {
                dieId -> d.copy(isAssigned = true, isLocked = true)
                previousDieId -> d.copy(isAssigned = false, isLocked = false)
                else -> d
            }
        }

        val updatedEquipment = state.hero.equipment.map { eq ->
            if (eq.id == equipmentId) {
                eq.copy(assignedDie = die)
            } else {
                eq
            }
        }

        return state.copy(
            hero = state.hero.copy(equipment = updatedEquipment),
            dicePool = updatedDicePool
        )
    }

    fun unassignDieFromSlot(state: RunState, equipmentId: String): RunState {
        val card = state.hero.equipment.find { it.id == equipmentId } ?: return state
        val die = card.assignedDie ?: return state

        val updatedDicePool = state.dicePool.map { d ->
            if (d.id == die.id) d.copy(isAssigned = false, isLocked = false) else d
        }

        val updatedEquipment = state.hero.equipment.map { eq ->
            if (eq.id == equipmentId) eq.copy(assignedDie = null) else eq
        }

        return state.copy(
            hero = state.hero.copy(equipment = updatedEquipment),
            dicePool = updatedDicePool
        )
    }

    fun endTurnAndResolveCombat(state: RunState, random: Random = Random): RunState {
        var currentHero = state.hero
        var currentEnemy = state.enemy ?: return state
        val logs = mutableListOf<String>()

        // 1. Resolve Hero Equipment Cards
        currentHero.equipment.forEach { card ->
            val die = card.assignedDie
            if (die != null && !card.isUsedThisTurn) {
                val dieVal = die.value
                when (card.effectType) {
                    EquipmentEffectType.DAMAGE_EQUAL_VALUE -> {
                        val dmg = applyDamageToEnemy(currentEnemy, dieVal)
                        currentEnemy = dmg.first
                        logs.add("Dealt ${dmg.second} DMG with ${card.name}.")
                    }
                    EquipmentEffectType.SHIELD_EQUAL_VALUE_X1_5 -> {
                        val shieldAmount = (dieVal * 1.5).toInt()
                        currentHero = currentHero.copy(shield = currentHero.shield + shieldAmount)
                        logs.add("Gained $shieldAmount Shield with ${card.name}.")
                    }
                    EquipmentEffectType.HEAVY_STUN_DAMAGE -> {
                        val dmgAmount = dieVal + 4
                        val dmg = applyDamageToEnemy(currentEnemy, dmgAmount)
                        currentEnemy = dmg.first.copy(isStunned = true)
                        logs.add("Dealt ${dmg.second} DMG & Stunned enemy with ${card.name}!")
                    }
                    EquipmentEffectType.EVEN_SPARK_DAMAGE -> {
                        val dmg = applyDamageToEnemy(currentEnemy, 4)
                        currentEnemy = dmg.first
                        logs.add("Cast Arcane Spark dealing 4 DMG!")
                    }
                    EquipmentEffectType.FROST_SHIELD_FREEZE -> {
                        val shieldAmount = dieVal
                        currentHero = currentHero.copy(shield = currentHero.shield + shieldAmount)
                        currentEnemy = addStatusEffectToEnemy(currentEnemy, StatusEffectType.FREEZE, 1)
                        logs.add("Gained $shieldAmount Shield & applied Freeze to enemy.")
                    }
                    EquipmentEffectType.FIREBALL_BURN -> {
                        // Ignores armor!
                        val newHp = (currentEnemy.hp - 6).coerceAtLeast(0)
                        currentEnemy = addStatusEffectToEnemy(currentEnemy.copy(hp = newHp), StatusEffectType.BURN, 2)
                        logs.add("Fireball hit for 6 direct Burn DMG!")
                    }
                    EquipmentEffectType.POISON_DAGGER -> {
                        val dmg = applyDamageToEnemy(currentEnemy, 3)
                        currentEnemy = addStatusEffectToEnemy(dmg.first, StatusEffectType.POISON, 2)
                        logs.add("Dealt ${dmg.second} DMG & applied 2 Poison stacks!")
                    }
                    EquipmentEffectType.SMOKE_BOMB_DODGE -> {
                        currentHero = currentHero.copy(isDodgingNextAttack = true)
                        logs.add("Smoke Bomb activated! 100% Dodge next attack.")
                    }
                    EquipmentEffectType.LUCKY_COIN_REROLL -> {
                        logs.add("Lucky Coin activated! +1 Reroll granted.")
                    }
                    EquipmentEffectType.HEALING_SALVE -> {
                        val newHp = (currentHero.hp + 8).coerceAtMost(currentHero.maxHp)
                        currentHero = currentHero.copy(hp = newHp)
                        logs.add("Restored 8 HP with Healing Salve.")
                    }
                }
            }
        }

        // Check if enemy died from hero attacks
        if (!currentEnemy.isAlive) {
            logs.add("Enemy ${currentEnemy.name} defeated!")
            return state.copy(
                hero = currentHero,
                enemy = currentEnemy,
                isTurnInProgress = false,
                logs = state.logs + logs
            )
        }

        // 2. Tick Status Effects on Enemy (Poison / Burn)
        val enemyStatus = tickStatusEffectsOnEnemy(currentEnemy)
        currentEnemy = enemyStatus.first
        logs.addAll(enemyStatus.second)

        if (!currentEnemy.isAlive) {
            logs.add("Enemy ${currentEnemy.name} succumbed to status effects!")
            return state.copy(
                hero = currentHero,
                enemy = currentEnemy,
                isTurnInProgress = false,
                logs = state.logs + logs
            )
        }

        // 3. Enemy Action Phase (if not stunned)
        if (currentEnemy.isStunned) {
            logs.add("${currentEnemy.name} is Stunned and loses their turn!")
            currentEnemy = currentEnemy.copy(isStunned = false)
        } else {
            val intent = currentEnemy.currentIntent
            if (currentHero.isDodgingNextAttack && intent.type in listOf(IntentType.ATTACK, IntentType.ATTACK_AND_DEFEND)) {
                logs.add("Hero Dodged ${currentEnemy.name}'s attack completely!")
                currentHero = currentHero.copy(isDodgingNextAttack = false)
            } else {
                when (intent.type) {
                    IntentType.ATTACK -> {
                        val heroDmg = applyDamageToHero(currentHero, intent.primaryValue)
                        currentHero = heroDmg.first
                        logs.add("${currentEnemy.name} attacked for ${heroDmg.second} DMG.")
                    }
                    IntentType.DEFEND -> {
                        currentEnemy = currentEnemy.copy(shield = currentEnemy.shield + intent.primaryValue)
                        logs.add("${currentEnemy.name} gained ${intent.primaryValue} Shield.")
                    }
                    IntentType.ATTACK_AND_DEFEND -> {
                        val heroDmg = applyDamageToHero(currentHero, intent.primaryValue)
                        currentHero = heroDmg.first
                        currentEnemy = currentEnemy.copy(shield = currentEnemy.shield + intent.secondaryValue)
                        logs.add("${currentEnemy.name} attacked for ${heroDmg.second} DMG & gained ${intent.secondaryValue} Shield.")
                    }
                    IntentType.CURSE_DIE -> {
                        logs.add("${currentEnemy.name} cursed a die!")
                    }
                    IntentType.HEAL -> {
                        val healedHp = (currentEnemy.hp + intent.primaryValue).coerceAtMost(currentEnemy.maxHp)
                        currentEnemy = currentEnemy.copy(hp = healedHp)
                        logs.add("${currentEnemy.name} healed for ${intent.primaryValue} HP.")
                    }
                }
            }
        }

        // Generate next intent for enemy
        currentEnemy = currentEnemy.copy(currentIntent = EnemyAIEngine.generateIntent(1, random))

        // Check if Hero is defeated
        val isGameOver = !currentHero.isAlive

        return state.copy(
            hero = currentHero,
            enemy = currentEnemy,
            isTurnInProgress = false,
            isGameOver = isGameOver,
            logs = state.logs + logs
        )
    }

    private fun applyDamageToEnemy(enemy: Enemy, rawDamage: Int): Pair<Enemy, Int> {
        var shield = enemy.shield
        var damageRemaining = rawDamage
        if (shield > 0) {
            val absorbed = minOf(shield, damageRemaining)
            shield -= absorbed
            damageRemaining -= absorbed
        }
        val newHp = (enemy.hp - damageRemaining).coerceAtLeast(0)
        return Pair(enemy.copy(hp = newHp, shield = shield), rawDamage)
    }

    private fun applyDamageToHero(hero: Hero, rawDamage: Int): Pair<Hero, Int> {
        var shield = hero.shield
        var damageRemaining = rawDamage
        if (shield > 0) {
            val absorbed = minOf(shield, damageRemaining)
            shield -= absorbed
            damageRemaining -= absorbed
        }
        val newHp = (hero.hp - damageRemaining).coerceAtLeast(0)
        return Pair(hero.copy(hp = newHp, shield = shield), rawDamage)
    }

    private fun addStatusEffectToEnemy(enemy: Enemy, type: StatusEffectType, stacks: Int): Enemy {
        val existing = enemy.statusEffects.find { it.type == type }
        val newEffects = if (existing != null) {
            enemy.statusEffects.map { if (it.type == type) it.copy(stacks = it.stacks + stacks) else it }
        } else {
            enemy.statusEffects + StatusEffect(type, stacks)
        }
        return enemy.copy(statusEffects = newEffects)
    }

    private fun tickStatusEffectsOnEnemy(enemy: Enemy): Pair<Enemy, List<String>> {
        val logs = mutableListOf<String>()
        var hp = enemy.hp
        val updatedEffects = mutableListOf<StatusEffect>()

        enemy.statusEffects.forEach { effect ->
            when (effect.type) {
                StatusEffectType.POISON -> {
                    val dmg = effect.stacks * 2
                    hp = (hp - dmg).coerceAtLeast(0)
                    logs.add("Poison dealt $dmg DMG to ${enemy.name}.")
                    updatedEffects.add(effect) // Poison stacks persist until cured
                }
                StatusEffectType.BURN -> {
                    val dmg = effect.stacks * 3
                    hp = (hp - dmg).coerceAtLeast(0)
                    logs.add("Burn dealt $dmg DMG to ${enemy.name}.")
                    if (effect.stacks > 1) {
                        updatedEffects.add(effect.copy(stacks = effect.stacks - 1))
                    }
                }
                StatusEffectType.FREEZE -> {
                    if (effect.stacks > 1) {
                        updatedEffects.add(effect.copy(stacks = effect.stacks - 1))
                    }
                }
                StatusEffectType.STUN -> {
                    // Consumed on turn start
                }
            }
        }

        return Pair(enemy.copy(hp = hp, statusEffects = updatedEffects), logs)
    }
}
