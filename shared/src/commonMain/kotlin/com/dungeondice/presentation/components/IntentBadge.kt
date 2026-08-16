package com.dungeondice.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import com.dungeondice.core.theme.BloodRed
import com.dungeondice.core.theme.GoldAccent
import com.dungeondice.core.theme.ShieldBlue
import com.dungeondice.domain.model.EnemyIntent
import com.dungeondice.domain.model.IntentType

@Composable
fun IntentBadge(
    intent: EnemyIntent,
    modifier: Modifier = Modifier
) {
    val (badgeColor, textLabel) = when (intent.type) {
        IntentType.ATTACK -> BloodRed to "ATTACK ${intent.primaryValue}"
        IntentType.DEFEND -> ShieldBlue to "DEFEND ${intent.primaryValue}"
        IntentType.ATTACK_AND_DEFEND -> GoldAccent to "ATTACK ${intent.primaryValue} | DEF ${intent.secondaryValue}"
        IntentType.CURSE_DIE -> Color(0xFF8B5CF6) to "CURSE DIE"
        IntentType.HEAL -> Color(0xFF10B981) to "HEAL ${intent.primaryValue}"
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(badgeColor.copy(alpha = 0.2f))
            .border(1.dp, badgeColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "INTENT:",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = textLabel,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = badgeColor
            )
        }
    }
}
