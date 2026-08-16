package com.aerobounce.presentation.paywall.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aerobounce.core.designsystem.MagmaAmber
import com.aerobounce.core.designsystem.TextSecondary

/**
 * Single-responsibility Paywall Header component.
 */
@Composable
fun PaywallHeader(
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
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
    }
}
