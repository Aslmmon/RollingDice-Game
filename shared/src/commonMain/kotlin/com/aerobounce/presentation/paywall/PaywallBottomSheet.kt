package com.aerobounce.presentation.paywall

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.aerobounce.domain.model.ProductId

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
            .background(DeepVoid)
            .border(1.5.dp, NeonCyan.copy(alpha = 0.6f), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .padding(24.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "AERO VIP CLUB",
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = MagmaAmber
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Unlock Endless Sky Realm, Premium Skins & 2x Energy Shards",
                fontSize = 12.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            PaywallOptionCard(
                title = "Aero Pass (Monthly)",
                price = "$2.99 / mo",
                subtitle = "Includes 7-Day Free Trial",
                isHighlighted = true,
                onClick = { onPurchaseProduct(ProductId.SUB_AERO_PASS_MONTHLY) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            PaywallOptionCard(
                title = "Aero Pass (Yearly)",
                price = "$19.99 / yr",
                subtitle = "Save 45% annually!",
                isHighlighted = false,
                onClick = { onPurchaseProduct(ProductId.SUB_AERO_PASS_YEARLY) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            PaywallOptionCard(
                title = "Full Arcade Lifetime Unlock",
                price = "$9.99 (Lifetime)",
                subtitle = "All current & future skins + permanent auto-shield",
                isHighlighted = false,
                onClick = { onPurchaseProduct(ProductId.IAP_LIFETIME_ARCADE_PASS) }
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
                    color = PlasmaPurple,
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
    val borderColor = if (isHighlighted) MagmaAmber else Color.Gray.copy(alpha = 0.4f)
    val background = if (isHighlighted) SurfaceCyber else Color(0xFF1B1B2A)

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
            Text(text = price, fontSize = 16.sp, fontWeight = FontWeight.Black, color = MagmaAmber)
        }
    }
}
