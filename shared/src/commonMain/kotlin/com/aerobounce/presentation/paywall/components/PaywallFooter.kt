package com.aerobounce.presentation.paywall.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.aerobounce.core.designsystem.PlasmaPurple
import com.aerobounce.core.designsystem.TextSecondary

/**
 * Single-responsibility Paywall Footer action links component.
 */
@Composable
fun PaywallFooter(
    onRestorePurchases: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth()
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
