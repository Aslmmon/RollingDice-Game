package com.dungeondice.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dungeondice.core.theme.ArcaneViolet
import com.dungeondice.core.theme.GoldAccent
import com.dungeondice.domain.model.Die

@Composable
fun DiceView(
    die: Die,
    onToggleLock: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (die.isLocked) 1.08f else 1.0f,
        animationSpec = spring(dampingRatio = 0.55f)
    )

    val backgroundGradient = if (die.isLocked) {
        Brush.verticalGradient(listOf(GoldAccent, Color(0xFFD97706)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF2A2A36), Color(0xFF1E1E24)))
    }

    val borderColor = if (die.isLocked) GoldAccent else ArcaneViolet.copy(alpha = 0.6f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .scale(scale)
                .size(64.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(backgroundGradient)
                .border(2.dp, borderColor, RoundedCornerShape(12.dp))
                .clickable { onToggleLock(die.id) }
                .padding(4.dp)
        ) {
            Text(
                text = die.value.toString(),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = if (die.isLocked) Color.Black else Color.White
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (die.isLocked) {
            Text(
                text = "LOCKED",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = GoldAccent
            )
        }
    }
}
