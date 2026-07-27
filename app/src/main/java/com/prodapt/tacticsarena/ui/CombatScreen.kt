package com.prodapt.tacticsarena.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.withFrameNanos
import com.prodapt.tacticsarena.game.GameViewModel
import com.prodapt.tacticsarena.game.Phase
import com.prodapt.tacticsarena.model.BOARD_COLS
import com.prodapt.tacticsarena.ui.theme.Palette

private const val COMBAT_ROWS = 8 // 0..7 (player back .. enemy back)

@Composable
fun CombatScreen(vm: GameViewModel) {
    // Drive the simulation once per frame.
    LaunchedEffect(Unit) {
        var last = 0L
        while (vm.phase == Phase.COMBAT) {
            val now = withFrameNanos { it }
            if (last != 0L) vm.stepCombat((now - last) / 1_000_000_000f)
            last = now
        }
    }

    Column(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // Top banner
        val enemies = vm.combatField.count { !it.isPlayer && it.alive }
        val allies = vm.combatField.count { it.isPlayer && it.alive }
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Palette.Surface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (vm.isBossFight) {
                Text("☠ BOSS — Round ${vm.round}", color = Palette.Loss, fontWeight = FontWeight.Black, fontSize = 16.sp)
            } else {
                Text("Round ${vm.round}", color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
            Text("You $allies", color = Palette.Blue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("   vs   ", color = Palette.TextMuted, fontSize = 14.sp)
            Text("$enemies Enemy", color = Palette.Loss, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        // Battlefield
        BoxWithConstraints(
            Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF2A1530), Color(0xFF14203A), Color(0xFF10261E))
                    )
                )
                .border(1.dp, Palette.Outline, RoundedCornerShape(14.dp))
        ) {
            val token: Dp = (maxWidth / BOARD_COLS) * 0.82f
            val spanW = maxWidth - token
            val spanH = maxHeight - token

            for (c in vm.combatField) {
                if (!c.alive) continue
                val leftFrac = c.x / (BOARD_COLS - 1)
                val topFrac = (7f - c.y) / 7f
                val tSize = if (c.isBoss) token * 1.7f else token
                CombatToken(
                    snap = c,
                    sizeDp = tSize,
                    modifier = Modifier.offset(x = spanW * leftFrac.coerceIn(0f, 1f), y = spanH * topFrac.coerceIn(0f, 1f))
                )
            }

            for (t in vm.combatTexts) {
                val leftFrac = t.x / (BOARD_COLS - 1)
                val topFrac = (7f - t.y) / 7f
                val a = (1f - t.age / 0.9f).coerceIn(0f, 1f)
                Text(
                    t.text,
                    color = Color(t.color).copy(alpha = a),
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .offset(x = spanW * leftFrac.coerceIn(0f, 1f), y = spanH * topFrac.coerceIn(0f, 1f) - (t.age * 24).dp)
                        .alpha(a)
                )
            }
        }
    }
}

@Composable
private fun CombatToken(snap: com.prodapt.tacticsarena.game.CombatantSnapshot, sizeDp: Dp, modifier: Modifier) {
    val teamColor = when {
        snap.isBoss -> Palette.Gold
        snap.isPlayer -> Palette.Blue
        else -> Palette.Loss
    }
    Box(modifier.size(sizeDp).scale(if (snap.casting) 1.18f else 1f)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // HP + mana bars
            Box(
                Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color.Black.copy(0.6f))
            ) { Box(Modifier.fillMaxWidth(snap.hpFrac).fillMaxHeight().background(if (snap.isPlayer) Palette.Win else Palette.Health)) }
            androidx.compose.foundation.layout.Spacer(Modifier.height(1.dp))
            Box(
                Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)).background(Color.Black.copy(0.6f))
            ) { Box(Modifier.fillMaxWidth(snap.manaFrac).fillMaxHeight().background(Palette.Mana)) }
            androidx.compose.foundation.layout.Spacer(Modifier.height(2.dp))
            // Body (with a soft cast-glow halo behind it)
            Box(contentAlignment = Alignment.Center) {
                if (snap.casting) {
                    Box(
                        Modifier.size(sizeDp * 0.95f).clip(CircleShape)
                            .background(Palette.Gold.copy(alpha = 0.30f))
                    )
                }
                Box(
                    Modifier.size(sizeDp * 0.74f).clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(snap.color), Color(snap.color).copy(alpha = 0.6f))
                            )
                        )
                        .border(if (snap.casting) 3.dp else 2.dp, if (snap.casting) Palette.Gold else teamColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (snap.isBoss) "☠" else snap.name.take(2),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (snap.isBoss) 18.sp else 11.sp
                    )
                }
            }
            // Ground shadow for a grounded, 2.5D feel
            androidx.compose.foundation.layout.Spacer(Modifier.height(1.dp))
            Box(
                Modifier.fillMaxWidth(0.55f).height(4.dp).clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.35f))
            )
        }
    }
}
