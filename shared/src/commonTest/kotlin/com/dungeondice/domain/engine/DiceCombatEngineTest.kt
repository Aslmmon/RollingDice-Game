package com.dungeondice.domain.engine

import com.dungeondice.domain.model.Die
import com.dungeondice.domain.model.EncounterType
import com.dungeondice.domain.model.EquipmentEffectType
import com.dungeondice.domain.model.HeroClass
import com.dungeondice.domain.model.HeroPresets
import com.dungeondice.domain.model.RunState
import com.dungeondice.domain.model.StatusEffectType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DiceCombatEngineTest {

    @Test
    fun testStartNewTurnRollsDiceAndResetsEquipment() {
        val hero = HeroPresets.createHero(HeroClass.WARRIOR)
        val enemy = EnemyAIEngine.generateEnemyForEncounter(1, EncounterType.COMMON_MONSTER)
        val state = RunState(hero = hero, enemy = enemy)

        val turnState = DiceCombatEngine.startNewTurn(state)

        assertEquals(3, turnState.dicePool.size)
        assertEquals(1, turnState.rerollsRemaining)
        assertTrue(turnState.isTurnInProgress)
        turnState.hero.equipment.forEach { eq ->
            assertEquals(null, eq.assignedDie)
            assertFalse(eq.isUsedThisTurn)
        }
    }

    @Test
    fun testToggleDieLocking() {
        val hero = HeroPresets.createHero(HeroClass.WARRIOR)
        val enemy = EnemyAIEngine.generateEnemyForEncounter(1, EncounterType.COMMON_MONSTER)
        val state = DiceCombatEngine.startNewTurn(RunState(hero = hero, enemy = enemy))

        val dieId = state.dicePool.first().id
        val lockedState = DiceCombatEngine.toggleDieLock(state, dieId)

        assertTrue(lockedState.dicePool.first { it.id == dieId }.isLocked)

        val unlockedState = DiceCombatEngine.toggleDieLock(lockedState, dieId)
        assertFalse(unlockedState.dicePool.first { it.id == dieId }.isLocked)
    }

    @Test
    fun testAssignAndUnassignDieToSlot() {
        val hero = HeroPresets.createHero(HeroClass.WARRIOR)
        val enemy = EnemyAIEngine.generateEnemyForEncounter(1, EncounterType.COMMON_MONSTER)
        val initialTurn = DiceCombatEngine.startNewTurn(RunState(hero = hero, enemy = enemy))

        val swordId = "w_sword"
        val die = Die(id = "die_0", value = 5)
        val customState = initialTurn.copy(dicePool = listOf(die))

        val assignedState = DiceCombatEngine.assignDieToSlot(customState, die.id, swordId)
        val assignedCard = assignedState.hero.equipment.first { it.id == swordId }

        assertNotNull(assignedCard.assignedDie)
        assertEquals(5, assignedCard.assignedDie?.value)
        assertTrue(assignedState.dicePool.first { it.id == die.id }.isAssigned)

        val unassignedState = DiceCombatEngine.unassignDieFromSlot(assignedState, swordId)
        assertEquals(null, unassignedState.hero.equipment.first { it.id == swordId }.assignedDie)
        assertFalse(unassignedState.dicePool.first { it.id == die.id }.isAssigned)
    }

    @Test
    fun testCombatResolutionDealsDamageAndTicksEnemy() {
        val hero = HeroPresets.createHero(HeroClass.WARRIOR)
        val enemy = EnemyAIEngine.generateEnemyForEncounter(1, EncounterType.COMMON_MONSTER).copy(hp = 10, shield = 0)
        val initialTurn = DiceCombatEngine.startNewTurn(RunState(hero = hero, enemy = enemy))

        // Assign a 6 to Iron Broadsword
        val die = Die(id = "die_0", value = 6)
        val assignedState = DiceCombatEngine.assignDieToSlot(initialTurn.copy(dicePool = listOf(die)), "die_0", "w_sword")

        val endTurnState = DiceCombatEngine.endTurnAndResolveCombat(assignedState)

        // Enemy should take 6 damage -> 10 - 6 = 4 HP remaining
        assertEquals(4, endTurnState.enemy?.hp)
    }
}
