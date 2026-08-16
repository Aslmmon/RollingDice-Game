package com.dungeondice.presentation.paywall

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.dungeondice.domain.model.ProductId

@Composable
fun PaywallBottomSheet(
    onPurchaseProduct: (ProductId) -> Unit,
    onRestorePurchases: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(CharcoalBackground)
            .border(1.dp, GoldAccent.copy(alpha = 0.5f), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .padding(24.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "DUNGEON PASS",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = GoldAccent
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Unlock Mage & Rogue Classes + Endless Abyss Mode",
                fontSize = 13.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Monthly Offer Card
            PaywallOptionCard(
                title = "Adventurer Pass (Monthly)",
                price = "$2.99 / month",
                subtitle = "7-Day Free Trial included",
                isHighlighted = true,
                onClick = { onPurchaseProduct(ProductId.SUB_ADVENTURER_PASS_MONTHLY) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Yearly Offer Card
            PaywallOptionCard(
                title = "Adventurer Pass (Yearly)",
                price = "$19.99 / year",
                subtitle = "Save 45% annually!",
                isHighlighted = false,
                onClick = { onPurchaseProduct(ProductId.SUB_ADVENTURER_PASS_YEARLY) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Lifetime Unlock Card
            PaywallOptionCard(
                title = "Full Game Lifetime Unlock",
                price = "$9.99 (One-Time)",
                subtitle = "Unlock all current & future heroes forever",
                isHighlighted = false,
                onClick = { onPurchaseProduct(ProductId.IAP_FULL_GAME_LIFETIME) }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Restore Purchases",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ArcaneViolet,
                    modifier = Modifier.clickable { onRestorePurchases() }
                )
                Text(
                    text = "Close",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.clickable { onDismiss() }
                )
            }
        }
    }
}

@Composable
fun PaywallOptionCard(
    title: String,
    price: String,
    subtitle: String,
    isHighlighted: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isHighlighted) GoldAccent else Color.Gray.copy(alpha = 0.4f)
    val background = if (isHighlighted) SurfaceDark else Color(0xFF1E1E24)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(text = subtitle, fontSize = 11.sp, color = TextSecondary)
            }
            Text(text = price, fontSize = 16.sp, fontWeight = FontWeight.Black, color = GoldAccent)
        }
    }
}
