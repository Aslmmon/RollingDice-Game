package com.aerobounce.presentation.skin_locker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aerobounce.core.designsystem.DeepVoid
import com.aerobounce.core.designsystem.MagmaAmber
import com.aerobounce.core.designsystem.NeonCyan
import com.aerobounce.core.designsystem.PlasmaPurple
import com.aerobounce.core.designsystem.SurfaceCyber
import com.aerobounce.core.designsystem.TextPrimary
import com.aerobounce.core.designsystem.TextSecondary
import com.aerobounce.domain.model.AvatarSkin
import com.aerobounce.domain.model.ProductId
import com.aerobounce.domain.model.UserEntitlements
import com.aerobounce.presentation.paywall.PaywallBottomSheet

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
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "AERO BOUNCE",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = NeonCyan
            )
            Text(
                text = "Neon Ascent",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MagmaAmber
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "AVATAR LOCKER",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(AvatarSkin.entries) { skin ->
                    val isUnlocked = !skin.isVipRequired || entitlements.canAccessPremiumSkins
                    val isSelected = selectedSkin == skin

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(SurfaceCyber)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MagmaAmber else PlasmaPurple.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                if (isUnlocked) {
                                    onSelectSkin(skin)
                                } else {
                                    showPaywall = true
                                }
                            }
                            .padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = skin.displayName,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    if (!isUnlocked) {
                                        Box(
                                            modifier = Modifier
                                                .padding(start = 8.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(PlasmaPurple)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "VIP LOCK",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = skin.description,
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MagmaAmber)
                    .clickable { onStartGame() }
            ) {
                Text(
                    text = "START ASCENT 🚀",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.Black
                )
            }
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
