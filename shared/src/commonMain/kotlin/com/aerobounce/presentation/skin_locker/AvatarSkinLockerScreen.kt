package com.aerobounce.presentation.skin_locker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aerobounce.core.designsystem.DeepVoid
import com.aerobounce.domain.model.AvatarSkin
import com.aerobounce.domain.model.ProductId
import com.aerobounce.domain.model.UserEntitlements
import com.aerobounce.presentation.paywall.PaywallBottomSheet
import com.aerobounce.presentation.skin_locker.components.LockerHeader
import com.aerobounce.presentation.skin_locker.components.SkinItemCard
import com.aerobounce.presentation.skin_locker.components.StartAscentButton

@Composable
fun AvatarSkinLockerScreen(
    entitlements: UserEntitlements,
    selectedSkin: AvatarSkin,
    onSelectSkin: (AvatarSkin) -> Unit,
    onStartGame: () -> Unit,
    onPurchaseProduct: (ProductId) -> Unit,
    onRestorePurchases: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showPaywall by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepVoid)
            .padding(24.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LockerHeader()

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(AvatarSkin.entries, key = { it.id }) { skin ->
                    val isUnlocked = !skin.isVipRequired || entitlements.canAccessPremiumSkins
                    val isSelected = selectedSkin == skin

                    SkinItemCard(
                        skin = skin,
                        isUnlocked = isUnlocked,
                        isSelected = isSelected,
                        onClick = {
                            if (isUnlocked) {
                                onSelectSkin(skin)
                            } else {
                                showPaywall = true
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            StartAscentButton(onStartGame = onStartGame)
        }

        if (showPaywall) {
            PaywallBottomSheet(
                onPurchaseProduct = { product ->
                    onPurchaseProduct(product)
                    showPaywall = false
                },
                onRestorePurchases = {
                    onRestorePurchases()
                    showPaywall = false
                },
                onDismiss = { showPaywall = false },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
