package com.dungeondice.domain.repository

import com.dungeondice.domain.model.ProductId
import com.dungeondice.domain.model.UserEntitlements
import kotlinx.coroutines.flow.StateFlow

interface PurchasesRepository {
    val entitlementsFlow: StateFlow<UserEntitlements>

    suspend fun initialize(apiKeyAndroid: String? = null, apiKeyIos: String? = null)
    suspend fun purchaseProduct(productId: ProductId): Result<UserEntitlements>
    suspend fun restorePurchases(): Result<UserEntitlements>
}
