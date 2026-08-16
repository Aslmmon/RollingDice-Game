package com.aerobounce.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.aerobounce.domain.model.AvatarSkin
import com.aerobounce.domain.repository.GameStateRepository
import com.aerobounce.domain.repository.PurchasesRepository
import com.aerobounce.presentation.game.GameScreen
import com.aerobounce.presentation.skin_locker.AvatarSkinLockerScreen
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

sealed interface Screen {
    data object SkinLocker : Screen
    data object Gameplay : Screen
}

/**
 * Root navigation composable.
 *
 * Dependencies injected via Koin ([koinInject]).
 */
@Composable
fun AppNavigation(
    purchasesRepository: PurchasesRepository = koinInject(),
    gameStateRepository: GameStateRepository = koinInject(),
) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.SkinLocker) }
    var selectedSkin by remember { mutableStateOf(AvatarSkin.NEON_RUNNER) }
    val entitlements by purchasesRepository.entitlementsFlow.collectAsState()
    val scope = rememberCoroutineScope()

    when (currentScreen) {
        Screen.SkinLocker -> {
            AvatarSkinLockerScreen(
                entitlements = entitlements,
                selectedSkin = selectedSkin,
                onSelectSkin = { skin -> selectedSkin = skin },
                onStartGame = {
                    currentScreen = Screen.Gameplay
                },
                onPurchaseProduct = { product ->
                    scope.launch { purchasesRepository.purchaseProduct(product) }
                },
                onRestorePurchases = {
                    scope.launch { purchasesRepository.restorePurchases() }
                }
            )
        }

        Screen.Gameplay -> {
            GameScreen(
                selectedSkin = selectedSkin,
                onNavigateLocker = {
                    currentScreen = Screen.SkinLocker
                },
            )
        }
    }
}
