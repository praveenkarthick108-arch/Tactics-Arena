package com.prodapt.tacticsarena.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prodapt.tacticsarena.game.GameConfig
import com.prodapt.tacticsarena.game.GameViewModel
import com.prodapt.tacticsarena.model.BOARD_COLS
import com.prodapt.tacticsarena.model.BOARD_ROWS
import com.prodapt.tacticsarena.model.BENCH_SIZE
import com.prodapt.tacticsarena.ui.theme.Palette

@Composable
fun PlanningScreen(vm: GameViewModel) {
    var selectedUid by remember { mutableStateOf<Long?>(null) }
    var selectedItem by remember { mutableStateOf<Int?>(null) }
    val selected = vm.roster.firstOrNull { it.uid == selectedUid }
    val haptic = LocalHapticFeedback.current

    // Tap a unit: equip the held item if one is selected, else select the unit.
    fun onUnitTap(occupantUid: Long?, moveTarget: () -> Unit) {
        val item = selectedItem
        when {
            item != null && occupantUid != null -> { vm.equipItem(item, occupantUid); selectedItem = null }
            selectedUid != null -> { moveTarget(); selectedUid = null }
            occupantUid != null -> { selectedUid = occupantUid; selectedItem = null }
            else -> {}
        }
    }

    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier.fillMaxSize().padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HudBar(vm)
        ModifiersRow(vm)
        TraitsRow(vm)

        // Board fills the remaining space above bench/shop.
        Box(Modifier.weight(1f).fillMaxWidth()) {
            BoardGrid(
                vm = vm,
                selectedUid = selectedUid,
                onCellTap = { row, col ->
                    val occupant = vm.unitAtBoard(row, col)
                    onUnitTap(occupant?.uid) { vm.moveToBoard(selectedUid!!, row, col) }
                }
            )
        }

        selected?.let {
            SelectedPanel(
                unit = it,
                onSell = { vm.sellUnit(it.uid); selectedUid = null },
                onUnequip = { idx -> vm.unequipItem(it.uid, idx) }
            )
        }

        BenchRow(
            vm = vm,
            selectedUid = selectedUid,
            onSlotTap = { slot ->
                val occupant = vm.unitAtBench(slot)
                onUnitTap(occupant?.uid) { vm.moveToBench(selectedUid!!, slot) }
            }
        )

        InventoryTray(vm, selectedItem) { idx ->
            val sel = selectedItem
            if (sel != null && sel != idx) {
                // Two items tapped: try to combine; otherwise switch selection.
                selectedItem = if (vm.combineItems(sel, idx)) null else idx
            } else {
                selectedItem = if (sel == idx) null else idx
            }
        }

        ShopBar(vm)

        FightButton(
            enabled = vm.boardUnitCount() > 0,
            boss = vm.bossRoundIncoming,
            onClick = {
                if (vm.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                vm.startCombat()
            }
        )
    }
        if (vm.showTutorial) TutorialOverlay { vm.dismissTutorial() }
    }
}

@Composable
private fun TutorialOverlay(onDismiss: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.82f)).clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.padding(28.dp).clip(RoundedCornerShape(18.dp)).background(Palette.Surface)
                .border(1.dp, Palette.Blue, RoundedCornerShape(18.dp)).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("HOW TO PLAY", color = Palette.Gold, fontWeight = FontWeight.Black, fontSize = 22.sp)
            TutorialLine("🛒", "Tap shop cards to buy champions (costs gold).")
            TutorialLine("👆", "Tap a champion, then a board cell to place it.")
            TutorialLine("⭐", "Buy 3 of the same champion to auto-merge it.")
            TutorialLine("🔗", "Match traits at the top to unlock synergies.")
            TutorialLine("⚔️", "Press FIGHT to auto-battle. Survive to round 20!")
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Palette.Blue)
                    .clickable { onDismiss() }.padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) { Text("GOT IT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        }
    }
}

@Composable
private fun TutorialLine(icon: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(icon, fontSize = 18.sp)
        Spacer(Modifier.width(10.dp))
        Text(text, color = Palette.Text, fontSize = 13.sp)
    }
}

@Composable
private fun InventoryTray(vm: GameViewModel, selectedItem: Int?, onTapItem: (Int) -> Unit) {
    if (vm.inventory.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            if (selectedItem != null) "Tap a champion to equip, or another item to combine" else "Items — tap to select (combine 2 components)",
            color = if (selectedItem != null) Palette.Gold else Palette.TextMuted, fontSize = 11.sp
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(vm.inventory.size) { idx ->
                val item = com.prodapt.tacticsarena.model.Items.byId[vm.inventory[idx]]
                Box(
                    Modifier.size(40.dp).clip(RoundedCornerShape(8.dp))
                        .background(Palette.SurfaceHi)
                        .border(
                            if (selectedItem == idx) 2.dp else 1.dp,
                            if (selectedItem == idx) Palette.Gold else Palette.Outline,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onTapItem(idx) },
                    contentAlignment = Alignment.Center
                ) { Text(item?.icon ?: "?", fontSize = 20.sp) }
            }
        }
    }
}

@Composable
private fun ModifiersRow(vm: GameViewModel) {
    val labels = vm.activeModifierLabels()
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(labels) { label ->
            Box(
                Modifier.clip(RoundedCornerShape(8.dp)).background(Palette.Xp.copy(alpha = 0.18f))
                    .border(1.dp, Palette.Xp.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) { Text(label, color = Palette.Text, fontSize = 11.sp, fontWeight = FontWeight.Medium) }
        }
    }
}

@Composable
private fun HudBar(vm: GameViewModel) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Palette.Surface)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Stat("❤", "${vm.health}", Palette.Health)
        Stat("🎯", "R${vm.round}", Palette.Text)
        StreakBadge(vm.streak)
        Spacer(Modifier.weight(1f))
        Stat("🟡", "${vm.gold}", Palette.Gold)
        LevelBadge(vm)
    }
}

@Composable
private fun Stat(icon: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(icon, fontSize = 14.sp)
        Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
private fun StreakBadge(streak: Int) {
    if (streak == 0) return
    val win = streak > 0
    val label = (if (win) "W" else "L") + "${kotlin.math.abs(streak)}"
    Box(
        Modifier.clip(RoundedCornerShape(6.dp))
            .background((if (win) Palette.Win else Palette.Loss).copy(alpha = 0.2f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) { Text(label, color = if (win) Palette.Win else Palette.Loss, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
}

@Composable
private fun LevelBadge(vm: GameViewModel) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Lv ${vm.level}", color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        val need = vm.xpNeeded
        Box(
            Modifier.width(46.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color.Black.copy(0.5f))
        ) {
            val frac = if (need > 0) vm.xp.toFloat() / need else 1f
            Box(Modifier.fillMaxWidth(frac.coerceIn(0f, 1f)).fillMaxHeight().background(Palette.Xp))
        }
    }
}

@Composable
private fun TraitsRow(vm: GameViewModel) {
    val traits = vm.traitStatuses()
    if (traits.isEmpty()) {
        Text("Place units to activate synergies", color = Palette.TextMuted, fontSize = 12.sp)
        return
    }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(traits) { status -> TraitChip(status) }
    }
}

@Composable
private fun BoardGrid(vm: GameViewModel, selectedUid: Long?, onCellTap: (Int, Int) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val gap = 4.dp
        val cell = (maxWidth - gap * (BOARD_COLS - 1)) / BOARD_COLS
        Column(
            verticalArrangement = Arrangement.spacedBy(gap),
            modifier = Modifier.align(Alignment.Center)
        ) {
            for (row in 0 until BOARD_ROWS) {
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    for (col in 0 until BOARD_COLS) {
                        val unit = vm.unitAtBoard(row, col)
                        val droppable = selectedUid != null && unit == null
                        Box(
                            Modifier.size(cell)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (row == 0) Palette.SurfaceHi.copy(alpha = 0.6f) else Palette.Surface)
                                .border(
                                    1.dp,
                                    if (droppable) Palette.Win.copy(alpha = 0.8f) else Palette.Outline,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onCellTap(row, col) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (unit != null) {
                                ChampionToken(
                                    unit.template, unit.star,
                                    modifier = Modifier.fillMaxSize().padding(2.dp),
                                    selected = unit.uid == selectedUid,
                                    itemCount = unit.items.size
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BenchRow(vm: GameViewModel, selectedUid: Long?, onSlotTap: (Int) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val gap = 3.dp
        val cell = (maxWidth - gap * (BENCH_SIZE - 1)) / BENCH_SIZE
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            for (slot in 0 until BENCH_SIZE) {
                val unit = vm.unitAtBench(slot)
                Box(
                    Modifier.size(cell)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Palette.Surface)
                        .border(1.dp, Palette.Outline, RoundedCornerShape(8.dp))
                        .clickable { onSlotTap(slot) },
                    contentAlignment = Alignment.Center
                ) {
                    if (unit != null) {
                        ChampionToken(
                            unit.template, unit.star,
                            modifier = Modifier.fillMaxSize().padding(2.dp),
                            selected = unit.uid == selectedUid,
                            showName = false,
                            itemCount = unit.items.size
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedPanel(
    unit: com.prodapt.tacticsarena.model.OwnedUnit,
    onSell: () -> Unit,
    onUnequip: (Int) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Palette.SurfaceHi)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(unit.template.name, color = Palette.Text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(Modifier.width(8.dp))
        // Equipped items — tap to remove.
        unit.items.forEachIndexed { idx, id ->
            val item = com.prodapt.tacticsarena.model.Items.byId[id]
            Box(
                Modifier.size(26.dp).clip(RoundedCornerShape(6.dp)).background(Palette.Surface)
                    .border(1.dp, Palette.Gold.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                    .clickable { onUnequip(idx) },
                contentAlignment = Alignment.Center
            ) { Text(item?.icon ?: "?", fontSize = 14.sp) }
            Spacer(Modifier.width(4.dp))
        }
        Spacer(Modifier.weight(1f))
        Box(
            Modifier.clip(RoundedCornerShape(8.dp)).background(Palette.Loss.copy(alpha = 0.85f))
                .clickable { onSell() }.padding(horizontal = 14.dp, vertical = 6.dp)
        ) { Text("Sell  🟡${unit.sellValue}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
    }
}

@Composable
private fun ShopBar(vm: GameViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ShopActionButton("Buy XP", "🟡${GameConfig.XP_BUY_COST}", Palette.Xp) { vm.buyXp() }
            val rerollCost = if (vm.freeRerollsRemaining > 0) "FREE x${vm.freeRerollsRemaining}" else "🟡${vm.rerollCost}"
            ShopActionButton("Reroll", rerollCost, Palette.Blue) { vm.rollShop(free = false) }
            LockButton(vm.shopLocked) { vm.toggleShopLock() }
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val gap = 6.dp
            val cardW = (maxWidth - gap * (GameConfig.SHOP_SLOTS - 1)) / GameConfig.SHOP_SLOTS
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                for (i in 0 until GameConfig.SHOP_SLOTS) {
                    val tpl = vm.shop.getOrNull(i)
                    Box(
                        Modifier.width(cardW).height(86.dp).clip(RoundedCornerShape(10.dp))
                            .background(Palette.Surface)
                            .border(1.dp, Palette.Outline, RoundedCornerShape(10.dp))
                            .then(if (tpl != null) Modifier.clickable { vm.buyUnit(i) } else Modifier),
                        contentAlignment = Alignment.Center
                    ) {
                        if (tpl != null) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.fillMaxSize().padding(3.dp)
                            ) {
                                ChampionToken(tpl, 1, modifier = Modifier.fillMaxWidth().weight(1f))
                                tpl.traits.forEach {
                                    Text(it.displayName, color = Palette.TextMuted, fontSize = 8.sp, lineHeight = 9.sp)
                                }
                                Text("🟡${tpl.cost}", color = Palette.Gold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LockButton(locked: Boolean, onClick: () -> Unit) {
    val color = if (locked) Palette.Gold else Palette.TextMuted
    Row(
        Modifier.clip(RoundedCornerShape(8.dp))
            .background(if (locked) Palette.Gold.copy(alpha = 0.22f) else Palette.SurfaceHi)
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .clickable { onClick() }.padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(if (locked) "🔒" else "🔓", fontSize = 13.sp)
        Text("Lock", color = Palette.Text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
private fun ShopActionButton(label: String, cost: String, color: Color, onClick: () -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(8.dp)).background(color.copy(alpha = 0.22f))
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .clickable { onClick() }.padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(label, color = Palette.Text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Text(cost, color = Palette.Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
private fun FightButton(enabled: Boolean, boss: Boolean, onClick: () -> Unit) {
    val bg = when {
        !enabled -> Brush.horizontalGradient(listOf(Palette.Outline, Palette.Outline))
        boss -> Brush.horizontalGradient(listOf(Color(0xFF8E1B4D), Palette.Loss, Color(0xFF8E1B4D)))
        else -> Brush.horizontalGradient(listOf(Palette.Loss, Palette.Gold))
    }
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(bg)
            .then(if (enabled) Modifier.clickable { onClick() } else Modifier)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            when {
                !enabled -> "PLACE A UNIT TO FIGHT"
                boss -> "⚠ FIGHT THE BOSS ⚠"
                else -> "FIGHT"
            },
            color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp
        )
    }
}
