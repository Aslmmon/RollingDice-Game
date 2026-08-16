package com.aerobounce.data.purchases

import com.aerobounce.domain.model.ProductId
import com.aerobounce.domain.model.UserEntitlements
import com.aerobounce.domain.repository.PurchasesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MockPurchasesRepositoryImpl : PurchasesRepository {

    private val _entitlementsFlow = MutableStateFlow(UserEntitlements())
    override val entitlementsFlow: StateFlow<UserEntitlements> = _entitlementsFlow.asStateFlow()

    override suspend fun initialize(apiKeyAndroid: String?, apiKeyIos: String?) {}

    override suspend fun purchaseProduct(productId: ProductId): Result<UserEntitlements> {
        _entitlementsFlow.update { current ->
            when (productId) {
                ProductId.SUB_AERO_PASS_MONTHLY, ProductId.SUB_AERO_PASS_YEARLY -> {
                    current.copy(hasAeroVipPass = true)
                }
                ProductId.IAP_LIFETIME_ARCADE_PASS -> {
                    current.copy(hasLifetimeArcadePass = true)
                }
                ProductId.CONSUMABLE_REVIVE_PACK_5 -> {
                    current.copy(reviveBoostTokens = current.reviveBoostTokens + 5)
                }
            }
        }
        return Result.success(_entitlementsFlow.value)
    }

    override suspend fun restorePurchases(): Result<UserEntitlements> {
        _entitlementsFlow.update { current ->
            current.copy(hasAeroVipPass = true)
        }
        return Result.success(_entitlementsFlow.value)
    }
}
