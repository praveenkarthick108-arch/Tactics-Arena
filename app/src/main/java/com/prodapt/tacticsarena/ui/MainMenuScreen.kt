package com.prodapt.tacticsarena.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prodapt.tacticsarena.game.Difficulty
import com.prodapt.tacticsarena.game.GameViewModel
import com.prodapt.tacticsarena.game.Quest
import com.prodapt.tacticsarena.ui.theme.Palette

@Composable
fun MainMenuScreen(vm: GameViewModel) {
    var showReward by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    fun buzz() { if (vm.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress) }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF141A33), Palette.Background)))) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CurrencyBar(vm)

            // Live 3D animated centerpiece (Three.js) with the title overlaid.
            Box(
                Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(16.dp))
                    .background(Palette.Background)
            ) {
                MenuHero3D(Modifier.fillMaxSize())
                Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                    Text("⚔  TACTICS ARENA", color = Palette.Text, fontWeight = FontWeight.Black, fontSize = 28.sp)
                    Text("Auto-battler • new event every day", color = Palette.TextMuted, fontSize = 12.sp)
                }
            }

            EventCard(vm)
            WeeklyCard(vm)
            DailyRewardCard(vm) { buzz(); showReward = true }
            QuestsCard(vm)
            StatsRow(vm)
            DifficultyCard(vm)

            Spacer(Modifier.height(4.dp))
            if (vm.canResume) {
                SecondaryButton("▶ Resume Run", Modifier.fillMaxWidth()) { buzz(); vm.resumeRun() }
            }
            PlayButton { buzz(); vm.newGame() }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryButton("💎 Gem Shop", Modifier.weight(1f)) { vm.openGemShop() }
                SecondaryButton("🏆 Goals", Modifier.weight(1f)) { vm.openAchievements() }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryButton("👤 Profile", Modifier.weight(1f)) { vm.openProfile() }
                SecondaryButton("🎟️ Season", Modifier.weight(1f)) { vm.openSeason() }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToggleChip(if (vm.soundEnabled) "🔊 Sound" else "🔇 Muted") { vm.toggleSound() }
                ToggleChip(if (vm.hapticsEnabled) "📳 Haptics" else "📴 No buzz") { vm.toggleHaptics() }
            }
            Spacer(Modifier.height(12.dp))
        }

        if (showReward) {
            RewardOverlay(amount = vm.lastDailyReward, streak = vm.dailyStreak) { showReward = false }
        }
    }
}

@Composable
private fun CurrencyBar(vm: GameViewModel) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Palette.Surface)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("💎 ${vm.metaGems}", color = Palette.Mana, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.weight(1f))
        Column(horizontalAlignment = Alignment.End) {
            Text("Account Lv ${vm.accountLevel}", color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Box(Modifier.width(120.dp).height(5.dp).clip(RoundedCornerShape(3.dp)).background(Color.Black.copy(0.5f))) {
                val frac = vm.accountXpInto.toFloat() / vm.accountXpFor.coerceAtLeast(1)
                Box(Modifier.fillMaxWidth(frac.coerceIn(0f, 1f)).height(5.dp).background(Palette.Xp))
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, accent: Color, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Palette.Surface)
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, color = accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        content()
    }
}

@Composable
private fun EventCard(vm: GameViewModel) {
    val event = vm.todayEvent
    SectionCard("✨ EVENT OF THE DAY", Palette.Gold) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(event.icon, fontSize = 30.sp)
            Column {
                Text(event.name, color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(event.desc, color = Palette.TextMuted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun WeeklyCard(vm: GameViewModel) {
    val w = vm.weeklyMutator
    SectionCard("🗓️ WEEKLY MUTATOR", Palette.Xp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(w.icon, fontSize = 28.sp)
            Column {
                Text(w.name, color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(w.desc, color = Palette.TextMuted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun DailyRewardCard(vm: GameViewModel, onClaimed: () -> Unit) {
    val claimable = vm.dailyClaimable
    SectionCard("🎁 DAILY REWARD", Palette.Win) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Login streak: ${vm.dailyStreak} day(s)", color = Palette.TextMuted, fontSize = 13.sp)
            Spacer(Modifier.weight(1f))
            val bg = if (claimable) Palette.Win else Palette.Outline
            Box(
                Modifier.clip(RoundedCornerShape(10.dp)).background(bg)
                    .then(if (claimable) Modifier.clickable { vm.claimDailyReward(); onClaimed() } else Modifier)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    if (claimable) "CLAIM 💎" else "Claimed ✓",
                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun QuestsCard(vm: GameViewModel) {
    SectionCard("📜 DAILY QUESTS", Palette.Blue) {
        vm.todayQuests.forEach { q -> QuestRow(q, vm.questCompleted(q.id)) }
        Text("Complete quests during a run to earn 💎.", color = Palette.TextMuted, fontSize = 11.sp)
    }
}

@Composable
private fun QuestRow(quest: Quest, done: Boolean) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
            .background(if (done) Palette.Win.copy(alpha = 0.15f) else Palette.SurfaceHi)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(if (done) "✅" else "⬜", fontSize = 14.sp)
        Spacer(Modifier.width(8.dp))
        Text(
            quest.title,
            color = if (done) Palette.TextMuted else Palette.Text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.weight(1f))
        Text("💎${quest.reward}", color = Palette.Mana, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
private fun DifficultyCard(vm: GameViewModel) {
    SectionCard("⚙️ DIFFICULTY", Palette.Loss) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Difficulty.entries.forEach { d ->
                val selected = vm.difficulty == d
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                        .background(if (selected) Palette.Loss.copy(alpha = 0.3f) else Palette.SurfaceHi)
                        .border(
                            1.dp,
                            if (selected) Palette.Loss else Palette.Outline,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { vm.setDifficulty(d) }.padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        d.label,
                        color = if (selected) Palette.Text else Palette.TextMuted,
                        fontWeight = FontWeight.Bold, fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsRow(vm: GameViewModel) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Palette.Surface)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        StatPill("Best Round", "${vm.bestRound}")
        StatPill("Runs", "${vm.totalRuns}")
        StatPill("Rounds Won", "${vm.totalWins}")
    }
}

@Composable
private fun StatPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Palette.Gold, fontWeight = FontWeight.Black, fontSize = 20.sp)
        Text(label, color = Palette.TextMuted, fontSize = 11.sp)
    }
}

@Composable
private fun PlayButton(onClick: () -> Unit) {
    val infinite = rememberInfiniteTransition(label = "pulse")
    val pulse by infinite.animateFloat(
        1f, 1.04f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "p"
    )
    Box(
        Modifier.fillMaxWidth().scale(pulse).clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(listOf(Palette.Blue, Palette.Xp)))
            .clickable { onClick() }.padding(vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("PLAY", color = Color.White, fontWeight = FontWeight.Black, fontSize = 24.sp)
    }
}

@Composable
private fun SecondaryButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(12.dp)).background(Palette.SurfaceHi)
            .border(1.dp, Palette.Outline, RoundedCornerShape(12.dp))
            .clickable { onClick() }.padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) { Text(label, color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
}

@Composable
private fun ToggleChip(icon: String, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(12.dp)).background(Palette.SurfaceHi)
            .border(1.dp, Palette.Outline, RoundedCornerShape(12.dp))
            .clickable { onClick() }.padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) { Text(icon, fontSize = 18.sp) }
}

@Composable
private fun RewardOverlay(amount: Int, streak: Int, onDismiss: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f)).clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.clip(RoundedCornerShape(20.dp))
                .background(Brush.verticalGradient(listOf(Palette.SurfaceHi, Palette.Surface)))
                .border(2.dp, Palette.Gold, RoundedCornerShape(20.dp))
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("🎁", fontSize = 52.sp)
            Text("DAILY REWARD", color = Palette.Gold, fontWeight = FontWeight.Black, fontSize = 22.sp)
            Text("+$amount 💎", color = Palette.Mana, fontWeight = FontWeight.Black, fontSize = 30.sp)
            Text("Day $streak streak — keep it going!", color = Palette.TextMuted, fontSize = 13.sp)
            Box(
                Modifier.clip(RoundedCornerShape(10.dp)).background(Palette.Blue).clickable { onDismiss() }
                    .padding(horizontal = 28.dp, vertical = 10.dp)
            ) { Text("NICE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        }
    }
}
