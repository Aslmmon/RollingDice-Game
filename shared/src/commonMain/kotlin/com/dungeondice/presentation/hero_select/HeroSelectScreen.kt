package com.dungeondice.presentation.hero_select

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
import com.dungeondice.core.theme.ArcaneViolet
import com.dungeondice.core.theme.CharcoalBackground
import com.dungeondice.core.theme.GoldAccent
import com.dungeondice.core.theme.SurfaceDark
import com.dungeondice.core.theme.TextPrimary
import com.dungeondice.core.theme.TextSecondary
import com.dungeondice.domain.model.HeroClass
import com.dungeondice.domain.model.ProductId
import com.dungeondice.domain.model.UserEntitlements
import com.dungeondice.presentation.paywall.PaywallBottomSheet

@Composable
fun HeroSelectScreen(
    entitlements: UserEntitlements,
    onSelectHero: (HeroClass) -> Unit,
    onPurchaseProduct: (ProductId) -> Unit,
    onRestorePurchases: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showPaywall by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalBackground)
            .padding(24.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "DUNGEON DICE",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = GoldAccent
            )
            Text(
                text = "Tactical Roguelike RPG",
                fontSize = 14.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = "CHOOSE YOUR HERO",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(HeroClass.entries) { heroClass ->
                    val isUnlocked = !heroClass.isVipRequired || entitlements.canAccessMage
                    HeroClassCard(
                        heroClass = heroClass,
                        isUnlocked = isUnlocked,
                        onClick = {
                            if (isUnlocked) {
                                onSelectHero(heroClass)
                            } else {
                                showPaywall = true
                            }
                        }
                    )
                }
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

@Composable
fun HeroClassCard(
    heroClass: HeroClass,
    isUnlocked: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isUnlocked) GoldAccent else ArcaneViolet.copy(alpha = 0.5f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .border(2.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = heroClass.displayName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    if (!isUnlocked) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(ArcaneViolet)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "VIP PASS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = heroClass.description,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Base HP: ${heroClass.baseHp} | Base Rerolls: ${heroClass.baseRerolls}",
                    fontSize = 11.sp,
                    color = GoldAccent,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
