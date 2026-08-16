package com.aerobounce.data

import com.aerobounce.domain.model.ProductId
import com.aerobounce.domain.model.UserEntitlements
import com.aerobounce.domain.repository.PurchasesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakePurchasesRepository : PurchasesRepository {

    private val _entitlementsFlow = MutableStateFlow(UserEntitlements())
    override val entitlementsFlow: StateFlow<UserEntitlements> = _entitlementsFlow.asStateFlow()

    var shouldFailPurchase = false
    var shouldFailRestore = false

    override suspend fun initialize(apiKeyAndroid: String?, apiKeyIos: String?) {}

    override suspend fun purchaseProduct(productId: ProductId): Result<UserEntitlements> {
        if (shouldFailPurchase) return Result.failure(Exception("Purchase failed"))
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
        if (shouldFailRestore) return Result.failure(Exception("Restore failed"))
        _entitlementsFlow.update { current ->
            current.copy(hasAeroVipPass = true)
        }
        return Result.success(_entitlementsFlow.value)
    }
}
