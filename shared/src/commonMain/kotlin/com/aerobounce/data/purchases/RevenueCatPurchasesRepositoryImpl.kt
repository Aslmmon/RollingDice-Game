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
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class RevenueCatPurchasesRepositoryImpl : PurchasesRepository {

    private val _entitlementsFlow = MutableStateFlow(UserEntitlements())
    override val entitlementsFlow: StateFlow<UserEntitlements> = _entitlementsFlow.asStateFlow()

    private var isConfigured = false

    override suspend fun initialize(apiKeyAndroid: String?, apiKeyIos: String?) {
        val apiKey = apiKeyAndroid ?: apiKeyIos
        if (apiKey.isNullOrEmpty()) {
            println("[RevenueCat] No API key provided for platform initialization.")
            return
        }

        try {
            val configuration = PurchasesConfiguration(apiKey = apiKey)
            Purchases.configure(configuration)
            isConfigured = true

            Purchases.sharedInstance.getCustomerInfo(
                onSuccess = { info -> updateEntitlements(info) },
                onError = { error ->
                    println("[RevenueCat] getCustomerInfo failed: ${error.message}")
                }
            )
        } catch (e: Exception) {
            isConfigured = false
            println("[RevenueCat] Configuration failed: ${e.message}")
        }
    }

    override suspend fun purchaseProduct(productId: ProductId): Result<UserEntitlements> {
        if (!isConfigured) {
            return Result.failure(IllegalStateException("RevenueCat SDK is not initialized"))
        }
        return try {
            suspendCancellableCoroutine { cont ->
                Purchases.sharedInstance.getCustomerInfo(
                    onSuccess = { customerInfo ->
                        updateEntitlements(customerInfo)
                        cont.resume(_entitlementsFlow.value) { /* cancelled */ }
                    },
                    onError = { error ->
                        cont.resumeWithException(Exception(error.message))
                    }
                )
            }
            Result.success(_entitlementsFlow.value)
        } catch (e: Exception) {
            println("[RevenueCat] purchaseProduct error: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun restorePurchases(): Result<UserEntitlements> {
        if (!isConfigured) {
            return Result.failure(IllegalStateException("RevenueCat SDK is not initialized"))
        }
        return try {
            suspendCancellableCoroutine { cont ->
                Purchases.sharedInstance.restorePurchases(
                    onSuccess = { customerInfo ->
                        updateEntitlements(customerInfo)
                        cont.resume(_entitlementsFlow.value) { /* cancelled */ }
                    },
                    onError = { error ->
                        cont.resumeWithException(Exception(error.message))
                    }
                )
            }
            Result.success(_entitlementsFlow.value)
        } catch (e: Exception) {
            println("[RevenueCat] restorePurchases error: ${e.message}")
            Result.failure(e)
        }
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
