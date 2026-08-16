package com.dungeondice.presentation.components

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
import androidx.compose.foundation.layout.size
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
import com.dungeondice.core.theme.ArcaneViolet
import com.dungeondice.core.theme.GoldAccent
import com.dungeondice.core.theme.SurfaceDark
import com.dungeondice.core.theme.TextPrimary
import com.dungeondice.core.theme.TextSecondary
import com.dungeondice.domain.model.EquipmentCard

@Composable
fun EquipmentCardView(
    card: EquipmentCard,
    onCardClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isSlotFilled = card.assignedDie != null
    val borderColor = if (isSlotFilled) GoldAccent else ArcaneViolet.copy(alpha = 0.4f)
    val cardBackground = if (card.isUsedThisTurn) Color(0xFF181820) else SurfaceDark

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(cardBackground)
            .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable { onCardClick(card.id) }
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = card.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = card.description,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Slot Container
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSlotFilled) GoldAccent else Color(0xFF2A2A36))
                    .border(1.dp, if (isSlotFilled) GoldAccent else Color.Gray, RoundedCornerShape(8.dp))
            ) {
                if (isSlotFilled) {
                    Text(
                        text = card.assignedDie?.value?.toString() ?: "",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                } else {
                    Text(
                        text = "SLOT",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}
