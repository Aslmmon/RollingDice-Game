package com.aerobounce.presentation.paywall

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.aerobounce.core.designsystem.DeepVoid
import com.aerobounce.core.designsystem.NeonCyan
import com.aerobounce.domain.model.ProductId
import com.aerobounce.presentation.paywall.components.PaywallFooter
import com.aerobounce.presentation.paywall.components.PaywallHeader
import com.aerobounce.presentation.paywall.components.PaywallOptionCard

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
            PaywallHeader()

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

            PaywallFooter(
                onRestorePurchases = onRestorePurchases,
                onDismiss = onDismiss
            )
        }
    }
}
