package com.dungeondice.data.purchases

import com.dungeondice.domain.model.ProductId
import com.dungeondice.domain.model.UserEntitlements
import com.dungeondice.domain.repository.PurchasesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MockPurchasesRepositoryImpl : PurchasesRepository {

    private val _entitlementsFlow = MutableStateFlow(UserEntitlements())
    override val entitlementsFlow: StateFlow<UserEntitlements> = _entitlementsFlow.asStateFlow()

    override suspend fun initialize(apiKeyAndroid: String?, apiKeyIos: String?) {
        // Mock init
    }

    override suspend fun purchaseProduct(productId: ProductId): Result<UserEntitlements> {
        _entitlementsFlow.update { current ->
            when (productId) {
                ProductId.SUB_ADVENTURER_PASS_MONTHLY, ProductId.SUB_ADVENTURER_PASS_YEARLY -> {
                    current.copy(hasAdventurerPass = true)
                }
                ProductId.IAP_FULL_GAME_LIFETIME -> {
                    current.copy(hasLifetimeUnlock = true)
                }
                ProductId.CONSUMABLE_REROLL_PACK_10 -> {
                    current.copy(rerollTokens = current.rerollTokens + 10)
                }
            }
        }
        return Result.success(_entitlementsFlow.value)
    }

    override suspend fun restorePurchases(): Result<UserEntitlements> {
        _entitlementsFlow.update { current ->
            current.copy(hasAdventurerPass = true)
        }
        return Result.success(_entitlementsFlow.value)
    }
}
