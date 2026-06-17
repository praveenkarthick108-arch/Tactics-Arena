package com.prodapt.tacticsarena.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prodapt.tacticsarena.game.GameViewModel
import com.prodapt.tacticsarena.ui.theme.Palette

@Composable
fun ResultScreen(vm: GameViewModel) {
    OutcomeScaffold {
        Text(if (vm.resultWon) "🏆" else "💀", fontSize = 56.sp)
        Text(
            if (vm.resultWon) "ROUND WON" else "ROUND LOST",
            color = if (vm.resultWon) Palette.Win else Palette.Loss,
            fontWeight = FontWeight.Black, fontSize = 30.sp, textAlign = TextAlign.Center
        )
        Text(vm.resultMessage, color = Palette.Text, fontSize = 15.sp, textAlign = TextAlign.Center)
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            Text("🟦 You: ${vm.resultAllies}", color = Palette.Blue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("🟥 Enemy: ${vm.resultEnemies}", color = Palette.Loss, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Text("Health: ${vm.health}", color = Palette.Health, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        PrimaryButton("CONTINUE", Palette.Blue) { vm.continueAfterResult() }
    }
}

@Composable
fun GameOverScreen(vm: GameViewModel) {
    OutcomeScaffold {
        Text("💀", fontSize = 64.sp)
        Text("GAME OVER", color = Palette.Loss, fontWeight = FontWeight.Black, fontSize = 34.sp)
        Text("You fell on round ${vm.round}.", color = Palette.Text, fontSize = 15.sp, textAlign = TextAlign.Center)
        RewardLine(vm.lastRunReward)
        PrimaryButton("PLAY AGAIN", Palette.Win) { vm.newGame() }
        PrimaryButton("MAIN MENU", Palette.Outline) { vm.returnToMenu() }
    }
}

@Composable
fun VictoryScreen(vm: GameViewModel) {
    OutcomeScaffold {
        Text("👑", fontSize = 64.sp)
        Text("VICTORY!", color = Palette.Gold, fontWeight = FontWeight.Black, fontSize = 36.sp)
        Text(
            "You conquered all ${GameViewModel.LAST_ROUND} rounds with ${vm.health} health to spare.",
            color = Palette.Text, fontSize = 15.sp, textAlign = TextAlign.Center
        )
        RewardLine(vm.lastRunReward)
        PrimaryButton("PLAY AGAIN", Palette.Win) { vm.newGame() }
        PrimaryButton("MAIN MENU", Palette.Outline) { vm.returnToMenu() }
    }
}

@Composable
private fun RewardLine(gems: Int) {
    Row(
        Modifier.clip(RoundedCornerShape(10.dp)).background(Palette.Mana.copy(alpha = 0.18f))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Earned  💎 $gems", color = Palette.Mana, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
private fun OutcomeScaffold(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(Palette.Background), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(28.dp)
        ) { content() }
    }
}

@Composable
private fun PrimaryButton(label: String, color: Color, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(12.dp)).background(color)
            .clickable { onClick() }.padding(horizontal = 40.dp, vertical = 14.dp)
    ) { Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
}
