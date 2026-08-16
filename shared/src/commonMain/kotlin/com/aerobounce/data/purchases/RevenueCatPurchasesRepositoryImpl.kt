package com.aerobounce.data.purchases

import com.aerobounce.domain.model.EntitlementId
import com.aerobounce.domain.model.ProductId
import com.aerobounce.domain.model.UserEntitlements
import com.aerobounce.domain.repository.PurchasesRepository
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

            Purchases.sharedInstance.getCustomerInfo(
                onSuccess = { info -> updateEntitlements(info) },
                onError = { }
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
        val hasVip = customerInfo.entitlements[EntitlementId.AERO_VIP_CLUB.identifier]?.isActive == true
        val hasLifetime = customerInfo.entitlements[EntitlementId.LIFETIME_ARCADE_PASS.identifier]?.isActive == true

        _entitlementsFlow.value = UserEntitlements(
            hasAeroVipPass = hasVip,
            hasLifetimeArcadePass = hasLifetime
        )
    }
}
