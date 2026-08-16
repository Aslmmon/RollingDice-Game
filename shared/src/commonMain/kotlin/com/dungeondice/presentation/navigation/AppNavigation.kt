package com.dungeondice.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.dungeondice.data.purchases.MockPurchasesRepositoryImpl
import com.dungeondice.domain.engine.DiceCombatEngine
import com.dungeondice.domain.engine.EnemyAIEngine
import com.dungeondice.domain.model.EncounterType
import com.dungeondice.domain.model.HeroClass
import com.dungeondice.domain.model.HeroPresets
import com.dungeondice.domain.model.RunState
import com.dungeondice.domain.repository.PurchasesRepository
import com.dungeondice.presentation.combat.CombatScreen
import com.dungeondice.presentation.hero_select.HeroSelectScreen
import kotlinx.coroutines.launch

sealed interface Screen {
    data object HeroSelect : Screen
    data class Combat(val runState: RunState) : Screen
}

@Composable
fun AppNavigation(
    purchasesRepository: PurchasesRepository = remember { MockPurchasesRepositoryImpl() }
) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.HeroSelect) }
    val entitlements by purchasesRepository.entitlementsFlow.collectAsState()
    val scope = rememberCoroutineScope()

    when (val screen = currentScreen) {
        is Screen.HeroSelect -> {
            HeroSelectScreen(
                entitlements = entitlements,
                onSelectHero = { heroClass ->
                    val hero = HeroPresets.createHero(heroClass)
                    val enemy = EnemyAIEngine.generateEnemyForEncounter(1, EncounterType.COMMON_MONSTER)
                    val initialRun = DiceCombatEngine.startNewTurn(RunState(hero = hero, enemy = enemy))
                    currentScreen = Screen.Combat(initialRun)
                },
                onPurchaseProduct = { product ->
                    scope.launch {
                        purchasesRepository.purchaseProduct(product)
                    }
                },
                onRestorePurchases = {
                    scope.launch {
                        purchasesRepository.restorePurchases()
                    }
                }
            )
        }

        is Screen.Combat -> {
            CombatScreen(
                runState = screen.runState,
                onToggleDieLock = { dieId ->
                    val updated = DiceCombatEngine.toggleDieLock(screen.runState, dieId)
                    currentScreen = Screen.Combat(updated)
                },
                onReroll = {
                    val updated = DiceCombatEngine.rerollDice(screen.runState)
                    currentScreen = Screen.Combat(updated)
                },
                onAssignDieToSlot = { dieId, equipmentId ->
                    val updated = DiceCombatEngine.assignDieToSlot(screen.runState, dieId, equipmentId)
                    currentScreen = Screen.Combat(updated)
                },
                onUnassignDieFromSlot = { equipmentId ->
                    val updated = DiceCombatEngine.unassignDieFromSlot(screen.runState, equipmentId)
                    currentScreen = Screen.Combat(updated)
                },
                onEndTurn = {
                    val resolved = DiceCombatEngine.endTurnAndResolveCombat(screen.runState)
                    val nextTurn = if (resolved.enemy?.isAlive == true && !resolved.isGameOver) {
                        DiceCombatEngine.startNewTurn(resolved)
                    } else {
                        resolved
                    }
                    currentScreen = Screen.Combat(nextTurn)
                },
                onNavigateHome = {
                    currentScreen = Screen.HeroSelect
                }
            )
        }
    }
}
