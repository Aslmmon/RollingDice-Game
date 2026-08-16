package com.aerobounce.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.aerobounce.data.purchases.MockPurchasesRepositoryImpl
import com.aerobounce.domain.engine.WorldGenerator
import com.aerobounce.domain.model.AvatarSkin
import com.aerobounce.domain.model.GameState
import com.aerobounce.domain.model.Player
import com.aerobounce.domain.repository.PurchasesRepository
import com.aerobounce.presentation.game.GameScreen
import com.aerobounce.presentation.skin_locker.AvatarSkinLockerScreen
import kotlinx.coroutines.launch

sealed interface Screen {
    data object SkinLocker : Screen
    data class Gameplay(val state: GameState) : Screen
}

@Composable
fun AppNavigation(
    purchasesRepository: PurchasesRepository = remember { MockPurchasesRepositoryImpl() }
) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.SkinLocker) }
    var selectedSkin by remember { mutableStateOf(AvatarSkin.NEON_RUNNER) }
    val entitlements by purchasesRepository.entitlementsFlow.collectAsState()
    val scope = rememberCoroutineScope()

    when (val screen = currentScreen) {
        is Screen.SkinLocker -> {
            AvatarSkinLockerScreen(
                entitlements = entitlements,
                selectedSkin = selectedSkin,
                onSelectSkin = { skin -> selectedSkin = skin },
                onStartGame = {
                    val initialPlatforms = WorldGenerator.createInitialPlatforms()
                    val initialState = GameState(
                        player = Player(skin = selectedSkin),
                        platforms = initialPlatforms
                    )
                    currentScreen = Screen.Gameplay(initialState)
                },
                onPurchaseProduct = { product ->
                    scope.launch { purchasesRepository.purchaseProduct(product) }
                },
                onRestorePurchases = {
                    scope.launch { purchasesRepository.restorePurchases() }
                }
            )
        }

        is Screen.Gameplay -> {
            GameScreen(
                initialState = screen.state,
                entitlements = entitlements,
                onNavigateLocker = {
                    currentScreen = Screen.SkinLocker
                }
            )
        }
    }
}
