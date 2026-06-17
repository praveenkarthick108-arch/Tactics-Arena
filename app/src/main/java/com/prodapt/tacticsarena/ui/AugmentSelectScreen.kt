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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prodapt.tacticsarena.game.Augment
import com.prodapt.tacticsarena.game.GameViewModel
import com.prodapt.tacticsarena.ui.theme.Palette

@Composable
fun AugmentSelectScreen(vm: GameViewModel) {
    val offers = vm.augmentOffers
    val tierColor = offers.firstOrNull()?.rarity?.color?.let { Color(it) } ?: Palette.Gold
    val haptic = LocalHapticFeedback.current

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF1A1438), Palette.Background))
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("CHOOSE AN AUGMENT", color = tierColor, fontWeight = FontWeight.Black, fontSize = 26.sp)
            Text(
                offers.firstOrNull()?.rarity?.displayName?.uppercase()?.let { "$it TIER" } ?: "",
                color = Palette.TextMuted, fontWeight = FontWeight.Bold, fontSize = 13.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "A permanent power for the rest of this run. Pick wisely.",
                color = Palette.TextMuted, fontSize = 13.sp, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))

            offers.forEach { aug ->
                AugmentCard(aug) {
                    if (vm.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    vm.chooseAugment(aug)
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun AugmentCard(aug: Augment, onPick: () -> Unit) {
    val color = Color(aug.rarity.color)
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(color.copy(alpha = 0.18f), Palette.Surface)))
            .border(2.dp, color.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
            .clickable { onPick() }
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("✦", color = color, fontSize = 20.sp)
            Spacer(Modifier.height(0.dp))
            Text(
                "  ${aug.name}",
                color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 19.sp
            )
        }
        Text(aug.desc, color = Palette.TextMuted, fontSize = 14.sp)
    }
}
