package com.aerobounce.presentation.skin_locker.components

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
import com.aerobounce.core.designsystem.NeonCyan
import com.aerobounce.core.designsystem.TextPrimary

/**
 * Single-responsibility Header component for Avatar Skin Locker.
 */
@Composable
fun LockerHeader(
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
    ) {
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
    }
}
