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
import androidx.compose.foundation.layout.padding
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
import com.prodapt.tacticsarena.game.Boost
import com.prodapt.tacticsarena.game.GameViewModel
import com.prodapt.tacticsarena.game.GemShop
import com.prodapt.tacticsarena.ui.theme.Palette

@Composable
fun GemShopScreen(vm: GameViewModel) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF101A33), Palette.Background)))) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.clip(RoundedCornerShape(10.dp)).background(Palette.Surface)
                        .clickable { vm.closeGemShop() }.padding(horizontal = 14.dp, vertical = 8.dp)
                ) { Text("‹ Back", color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                Spacer(Modifier.weight(1f))
                Text("💎 ${vm.metaGems}", color = Palette.Mana, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }

            Text("GEM SHOP", color = Palette.Gold, fontWeight = FontWeight.Black, fontSize = 26.sp)
            Text(
                "Buy boosts with gems. Each one is consumed at the start of your next run.",
                color = Palette.TextMuted, fontSize = 13.sp
            )

            GemShop.all.forEach { boost ->
                BoostCard(
                    boost = boost,
                    owned = vm.boostCount(boost.id),
                    canAfford = vm.metaGems >= boost.cost,
                    onBuy = { vm.buyBoost(boost) }
                )
            }
        }
    }
}

@Composable
private fun BoostCard(boost: Boost, owned: Int, canAfford: Boolean, onBuy: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Palette.Surface)
            .border(1.dp, Palette.Outline, RoundedCornerShape(14.dp)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(boost.icon, fontSize = 30.sp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(boost.name, color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                if (owned > 0) {
                    Spacer(Modifier.width(6.dp))
                    Box(
                        Modifier.clip(RoundedCornerShape(6.dp)).background(Palette.Win.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) { Text("x$owned ready", color = Palette.Win, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                }
            }
            Text(boost.desc, color = Palette.TextMuted, fontSize = 12.sp)
        }
        Spacer(Modifier.width(10.dp))
        val bg = if (canAfford) Palette.Mana else Palette.Outline
        Box(
            Modifier.clip(RoundedCornerShape(10.dp)).background(bg)
                .then(if (canAfford) Modifier.clickable { onBuy() } else Modifier)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) { Text("💎${boost.cost}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
    }
}
