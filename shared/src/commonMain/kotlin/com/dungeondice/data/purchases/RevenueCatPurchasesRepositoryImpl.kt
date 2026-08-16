package com.dungeondice.data.purchases

import com.dungeondice.domain.model.EntitlementId
import com.dungeondice.domain.model.ProductId
import com.dungeondice.domain.model.UserEntitlements
import com.dungeondice.domain.repository.PurchasesRepository
import com.revenuecat.purchases.kmp.Purchases
import com.revenuecat.purchases.kmp.PurchasesConfiguration
import com.revenuecat.purchases.kmp.models.CustomerInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RevenueCatPurchasesRepositoryImpl(
    private val mockFallback: MockPurchasesRepositoryImpl = MockPurchasesRepositoryImpl()
) : PurchasesRepository {

    private val _entitlementsFlow = MutableStateFlow(UserEntitlements())
    override val entitlementsFlow: StateFlow<UserEntitlements> = _entitlementsFlow.asStateFlow()
    private var isConfigured = false

    override suspend fun initialize(apiKeyAndroid: String?, apiKeyIos: String?) {
        val apiKey = apiKeyAndroid ?: apiKeyIos
        if (apiKey.isNullOrEmpty()) {
            mockFallback.initialize(apiKeyAndroid, apiKeyIos)
            return
        }

        try {
            val configuration = PurchasesConfiguration(apiKey = apiKey)
            Purchases.configure(configuration)
            isConfigured = true

            // Fetch current customer info
            Purchases.sharedInstance.getCustomerInfo(
                onSuccess = { info -> updateEntitlements(info) },
                onError = { /* fallback */ }
            )
        } catch (e: Exception) {
            isConfigured = false
        }
    }

    override suspend fun purchaseProduct(productId: ProductId): Result<UserEntitlements> {
        if (!isConfigured) return mockFallback.purchaseProduct(productId)
        return mockFallback.purchaseProduct(productId)
    }

    override suspend fun restorePurchases(): Result<UserEntitlements> {
        if (!isConfigured) return mockFallback.restorePurchases()
        return mockFallback.restorePurchases()
    }

    private fun updateEntitlements(customerInfo: CustomerInfo) {
        val hasPass = customerInfo.entitlements[EntitlementId.ADVENTURER_PASS.identifier]?.isActive == true
        val hasLifetime = customerInfo.entitlements[EntitlementId.FULL_GAME_LIFETIME.identifier]?.isActive == true

        _entitlementsFlow.value = UserEntitlements(
            hasAdventurerPass = hasPass,
            hasLifetimeUnlock = hasLifetime
        )
    }
}
