package com.dungeondice.presentation.combat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.dungeondice.domain.model.RunState
import com.dungeondice.presentation.components.AnimatedHealthBar
import com.dungeondice.presentation.components.DiceView
import com.dungeondice.presentation.components.EquipmentCardView
import com.dungeondice.presentation.components.IntentBadge

@Composable
fun CombatScreen(
    runState: RunState,
    onToggleDieLock: (String) -> Unit,
    onReroll: () -> Unit,
    onAssignDieToSlot: (dieId: String, equipmentId: String) -> Unit,
    onUnassignDieFromSlot: (equipmentId: String) -> Unit,
    onEndTurn: () -> Unit,
    onNavigateHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hero = runState.hero
    val enemy = runState.enemy
    var selectedDieId by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalBackground)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // --- TOP ENEMY SECTION ---
            if (enemy != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceDark)
                        .border(1.dp, Color(0xFF3F3F46), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = enemy.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        IntentBadge(intent = enemy.currentIntent)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    AnimatedHealthBar(
                        currentHp = enemy.hp,
                        maxHp = enemy.maxHp,
                        shield = enemy.shield,
                        label = "ENEMY HP"
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // --- MIDDLE EQUIPMENT CARDS TRAY ---
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(hero.equipment) { card ->
                    EquipmentCardView(
                        card = card,
                        onCardClick = { cardId ->
                            if (card.assignedDie != null) {
                                onUnassignDieFromSlot(cardId)
                            } else if (selectedDieId != null) {
                                onAssignDieToSlot(selectedDieId!!, cardId)
                                selectedDieId = null
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // --- HERO HEALTH BAR ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceDark)
                    .padding(12.dp)
            ) {
                AnimatedHealthBar(
                    currentHp = hero.hp,
                    maxHp = hero.maxHp,
                    shield = hero.shield,
                    label = "HERO HP (${hero.heroClass.displayName})"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // --- BOTTOM DICE TRAY & CONTROLS ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceDark)
                    .border(1.dp, GoldAccent.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "DICE TRAY (Tap die to select, tap equipment slot to assign)",
                    fontSize = 11.sp,
                    color = TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    runState.dicePool.forEach { die ->
                        val isSelected = selectedDieId == die.id
                        DiceView(
                            die = die,
                            onToggleLock = { dieId ->
                                if (die.isAssigned) return@DiceView
                                if (selectedDieId == dieId) {
                                    selectedDieId = null
                                } else {
                                    selectedDieId = dieId
                                    onToggleDieLock(dieId)
                                }
                            },
                            modifier = Modifier.border(
                                width = if (isSelected) 2.dp else 0.dp,
                                color = if (isSelected) GoldAccent else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onReroll,
                        enabled = runState.rerollsRemaining > 0 || runState.cloverTokens > 0,
                        colors = ButtonDefaults.buttonColors(containerColor = ArcaneViolet),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "REROLL (${runState.rerollsRemaining})",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Button(
                        onClick = onEndTurn,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "END TURN",
                            fontWeight = FontWeight.Black,
                            color = Color.Black
                        )
                    }
                }
            }
        }

        // --- GAME OVER / VICTORY MODAL OVERLAY ---
        if (runState.isGameOver || (enemy != null && !enemy.isAlive)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(SurfaceDark)
                        .padding(24.dp)
                ) {
                    Text(
                        text = if (runState.isGameOver) "DEFEAT!" else "VICTORY!",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = if (runState.isGameOver) Color(0xFFEF4444) else GoldAccent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (runState.isGameOver) "The dungeon claimed your soul." else "Enemy slain! Floor cleared.",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = onNavigateHome,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                    ) {
                        Text(text = "RETURN TO HERO SELECT", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }
    }
}
