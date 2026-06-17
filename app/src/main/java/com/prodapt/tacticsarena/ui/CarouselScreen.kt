package com.prodapt.tacticsarena.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prodapt.tacticsarena.game.GameViewModel
import com.prodapt.tacticsarena.ui.theme.Palette

@Composable
fun CarouselScreen(vm: GameViewModel) {
    val haptic = LocalHapticFeedback.current
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF152A1E), Palette.Background))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🎡 CAROUSEL", color = Palette.Win, fontWeight = FontWeight.Black, fontSize = 28.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                "Pick one champion for FREE. (Bench full? You'll take its gold value instead.)",
                color = Palette.TextMuted, fontSize = 13.sp, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(vm.carouselOffers) { tpl ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Palette.Surface)
                            .clickable {
                                if (vm.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                vm.pickCarousel(tpl)
                            }
                            .padding(10.dp)
                    ) {
                        ChampionToken(
                            tpl, 1,
                            modifier = Modifier.width(74.dp).height(94.dp)
                        )
                        Text("🟡${tpl.cost}", color = Palette.Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
