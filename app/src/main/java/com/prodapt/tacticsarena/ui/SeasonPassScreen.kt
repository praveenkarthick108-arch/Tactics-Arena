package com.prodapt.tacticsarena.ui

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prodapt.tacticsarena.game.GameViewModel
import com.prodapt.tacticsarena.game.SeasonPass
import com.prodapt.tacticsarena.game.SeasonTier
import com.prodapt.tacticsarena.ui.theme.Palette

@Composable
fun SeasonPassScreen(vm: GameViewModel) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF1E1533), Palette.Background)))) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.clip(RoundedCornerShape(10.dp)).background(Palette.Surface)
                        .clickable { vm.closeSeason() }.padding(horizontal = 14.dp, vertical = 8.dp)
                ) { Text("‹ Back", color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                Spacer(Modifier.weight(1f))
                Text("💎 ${vm.metaGems}", color = Palette.Mana, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Text(vm.seasonName, color = Palette.Xp, fontWeight = FontWeight.Black, fontSize = 26.sp)
            Text("Earn season XP from runs. Claim tier rewards before the month ends.", color = Palette.TextMuted, fontSize = 13.sp)
            Text("Season XP: ${vm.seasonXp}", color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 15.sp)

            SeasonPass.tiers.forEach { tier ->
                TierRow(
                    tier = tier,
                    seasonXp = vm.seasonXp,
                    claimed = vm.tierClaimed(tier.tier),
                    onClaim = { vm.claimTier(tier) }
                )
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun TierRow(tier: SeasonTier, seasonXp: Int, claimed: Boolean, onClaim: () -> Unit) {
    val reached = seasonXp >= tier.xpRequired
    val accent = when {
        claimed -> Palette.Win
        reached -> Palette.Gold
        else -> Palette.Outline
    }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Palette.Surface)
            .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(12.dp)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(accent.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
        ) { Text("${tier.tier}", color = accent, fontWeight = FontWeight.Black, fontSize = 15.sp) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Reward: 💎${tier.reward}", color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("${tier.xpRequired} season XP", color = Palette.TextMuted, fontSize = 11.sp)
        }
        Spacer(Modifier.width(8.dp))
        when {
            claimed -> Text("✓ Claimed", color = Palette.Win, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            reached -> Box(
                Modifier.clip(RoundedCornerShape(8.dp)).background(Palette.Gold)
                    .clickable { onClaim() }.padding(horizontal = 14.dp, vertical = 8.dp)
            ) { Text("CLAIM", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            else -> Text("🔒", fontSize = 16.sp)
        }
    }
}
