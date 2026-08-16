package com.aerobounce.presentation.skin_locker.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.aerobounce.core.designsystem.MagmaAmber

/**
 * Single-responsibility Start Action Button component.
 */
@Composable
fun StartAscentButton(
    onStartGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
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
