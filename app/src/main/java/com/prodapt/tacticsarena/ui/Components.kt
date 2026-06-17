package com.prodapt.tacticsarena.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prodapt.tacticsarena.model.ChampionTemplate
import com.prodapt.tacticsarena.model.Champions
import com.prodapt.tacticsarena.model.TraitStatus
import com.prodapt.tacticsarena.ui.theme.Palette

fun Long.toColor(): Color = Color(this)

/** Star pips coloured by tier. */
@Composable
fun StarRow(star: Int, size: Int = 10) {
    val color = when (star) { 1 -> Color(0xFFCD7F32); 2 -> Color(0xFFC0C0C0); else -> Color(0xFFFFD24D) }
    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
        repeat(star) { Text("★", color = color, fontSize = size.sp, lineHeight = size.sp) }
    }
}

/**
 * The visual representation of a champion used everywhere (shop, bench, board).
 * Procedurally styled token: cost-coloured border, gradient body, name, stars.
 */
@Composable
fun ChampionToken(
    template: ChampionTemplate,
    star: Int,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    showName: Boolean = true,
    itemCount: Int = 0
) {
    val body = template.color.toColor()
    val costColor = Champions.costColor(template.cost).toColor()
    val borderColor = if (selected) Palette.Gold else costColor
    val borderW = if (selected) 3.dp else 1.5.dp

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.verticalGradient(
                    listOf(body.copy(alpha = 0.95f), body.copy(alpha = 0.55f), Color.Black.copy(alpha = 0.35f))
                )
            )
            .border(borderW, borderColor, RoundedCornerShape(10.dp))
    ) {
        if (star > 1) {
            Box(Modifier.align(Alignment.TopCenter).padding(top = 2.dp)) { StarRow(star) }
        }
        if (showName) {
            Text(
                text = template.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 2.dp)
            )
        }
        if (itemCount > 0) {
            Row(
                Modifier.align(Alignment.TopEnd).padding(2.dp),
                horizontalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                repeat(itemCount.coerceAtMost(3)) {
                    Box(Modifier.size(5.dp).clip(RoundedCornerShape(3.dp)).background(Palette.Gold))
                }
            }
        }
    }
}

/** Compact health/mana bar pair. */
@Composable
fun BarStack(hpFrac: Float, manaFrac: Float, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Bar(hpFrac, Palette.Health)
        Bar(manaFrac, Palette.Mana)
    }
}

@Composable
private fun Bar(frac: Float, color: Color) {
    Box(
        Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp))
            .background(Color.Black.copy(alpha = 0.5f))
    ) {
        Box(Modifier.fillMaxWidth(frac.coerceIn(0f, 1f)).fillMaxHeight().background(color))
    }
}

/** Trait synergy chip shown in the planning HUD. */
@Composable
fun TraitChip(status: TraitStatus) {
    val active = status.active
    val bg = if (active) Palette.Gold.copy(alpha = 0.18f) else Palette.SurfaceHi
    val fg = if (active) Palette.Gold else Palette.TextMuted
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, if (active) Palette.Gold.copy(alpha = 0.6f) else Palette.Outline, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = status.trait.displayName,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp
        )
        Text(
            text = "${status.count}",
            color = if (active) Palette.Gold else Palette.Text,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
}
