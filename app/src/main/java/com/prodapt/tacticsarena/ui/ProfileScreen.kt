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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prodapt.tacticsarena.game.Difficulty
import com.prodapt.tacticsarena.game.GameViewModel
import com.prodapt.tacticsarena.game.RunRecord
import com.prodapt.tacticsarena.model.ChampionTemplate
import com.prodapt.tacticsarena.model.Champions
import com.prodapt.tacticsarena.ui.theme.Palette

@Composable
fun ProfileScreen(vm: GameViewModel) {
    var viewing by remember { mutableStateOf<ChampionTemplate?>(null) }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF13182E), Palette.Background)))) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.clip(RoundedCornerShape(10.dp)).background(Palette.Surface)
                        .clickable { vm.closeProfile() }.padding(horizontal = 14.dp, vertical = 8.dp)
                ) { Text("‹ Back", color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                Spacer(Modifier.weight(1f))
                Text("Account Lv ${vm.accountLevel}", color = Palette.Gold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Text("PROFILE", color = Palette.Gold, fontWeight = FontWeight.Black, fontSize = 26.sp)

            // Lifetime stats
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Palette.Surface).padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly) {
                Stat("Best", "${vm.bestRound}")
                Stat("Runs", "${vm.totalRuns}")
                Stat("Wins", "${vm.totalWins}")
                Stat("💎", "${vm.metaGems}")
            }

            // Run history
            Text("RECENT RUNS", color = Palette.Blue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            if (vm.runHistory.isEmpty()) {
                Text("No runs yet — play a game!", color = Palette.TextMuted, fontSize = 13.sp)
            } else {
                vm.runHistory.forEach { HistoryRow(it) }
            }

            // Champion collection
            Text("CHAMPION COLLECTION", color = Palette.Blue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Tap a champion to view it in 3D 🔄", color = Palette.TextMuted, fontSize = 11.sp)
            Champions.all.forEach { tpl ->
                val mastery = vm.masteryOf(tpl.id)
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Palette.Surface)
                        .clickable { viewing = tpl }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChampionToken(tpl, 1, modifier = Modifier.size(44.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tpl.name, color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(tpl.traits.joinToString(" / ") { it.displayName }, color = Palette.TextMuted, fontSize = 11.sp)
                    }
                    Text(masteryLabel(mastery), color = masteryColor(mastery), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.width(4.dp))
        }

        viewing?.let { tpl -> Champion3DViewer(tpl) { viewing = null } }
    }
}

private fun masteryLabel(count: Int): String = when {
    count >= 25 -> "Gold • $count"
    count >= 10 -> "Silver • $count"
    count >= 1 -> "Bronze • $count"
    else -> "Locked"
}

@Composable
private fun masteryColor(count: Int): Color = when {
    count >= 25 -> Palette.Gold
    count >= 10 -> Color(0xFFC0C0C0)
    count >= 1 -> Color(0xFFCD7F32)
    else -> Palette.TextMuted
}

@Composable
private fun Stat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Palette.Gold, fontWeight = FontWeight.Black, fontSize = 18.sp)
        Text(label, color = Palette.TextMuted, fontSize = 11.sp)
    }
}

@Composable
private fun HistoryRow(r: RunRecord) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(if (r.victory) Palette.Win.copy(alpha = 0.14f) else Palette.SurfaceHi)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(if (r.victory) "🏆" else "💀", fontSize = 14.sp)
        Spacer(Modifier.width(8.dp))
        Text("Reached round ${r.roundReached}", color = Palette.Text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.weight(1f))
        Text(Difficulty.fromOrdinal(r.difficultyOrdinal).label, color = Palette.TextMuted, fontSize = 11.sp)
    }
}
