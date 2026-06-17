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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prodapt.tacticsarena.game.Achievement
import com.prodapt.tacticsarena.game.Achievements
import com.prodapt.tacticsarena.game.GameViewModel
import com.prodapt.tacticsarena.ui.theme.Palette

@Composable
fun AchievementsScreen(vm: GameViewModel) {
    val unlockedCount = Achievements.all.count { vm.achievementUnlocked(it.id) }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF1A1630), Palette.Background)))) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.clip(RoundedCornerShape(10.dp)).background(Palette.Surface)
                        .clickable { vm.closeAchievements() }.padding(horizontal = 14.dp, vertical = 8.dp)
                ) { Text("‹ Back", color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                Spacer(Modifier.weight(1f))
                Text("$unlockedCount / ${Achievements.all.size}", color = Palette.Gold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Text("ACHIEVEMENTS", color = Palette.Gold, fontWeight = FontWeight.Black, fontSize = 26.sp)

            Achievements.all.forEach { a ->
                AchievementRow(a, vm.achievementUnlocked(a.id))
            }
        }
    }
}

@Composable
private fun AchievementRow(a: Achievement, unlocked: Boolean) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(if (unlocked) Palette.Gold.copy(alpha = 0.12f) else Palette.Surface)
            .border(1.dp, if (unlocked) Palette.Gold.copy(alpha = 0.6f) else Palette.Outline, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(a.icon, fontSize = 28.sp, modifier = Modifier.alpha(if (unlocked) 1f else 0.4f))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(a.name, color = if (unlocked) Palette.Text else Palette.TextMuted, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(a.desc, color = Palette.TextMuted, fontSize = 12.sp)
        }
        Spacer(Modifier.width(8.dp))
        if (unlocked) {
            Text("✓", color = Palette.Win, fontWeight = FontWeight.Black, fontSize = 20.sp)
        } else {
            Text("💎${a.reward}", color = Palette.Mana, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}
