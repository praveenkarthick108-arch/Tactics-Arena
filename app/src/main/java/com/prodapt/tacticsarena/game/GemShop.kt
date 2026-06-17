package com.prodapt.tacticsarena.game

/**
 * Consumable boosts bought with gems. Each owned boost is auto-applied (and
 * consumed) at the start of the next run. This is the gem sink / meta payoff.
 */
data class Boost(
    val id: String,
    val name: String,
    val icon: String,
    val desc: String,
    val cost: Int,
    val apply: (RunModifiers) -> Unit
)

object GemShop {
    val all: List<Boost> = listOf(
        Boost("gold10", "Gold Pouch", "💰", "Start your next run with +10 gold.", 60) { it.startGoldBonus += 10 },
        Boost("vet", "Veteran's Start", "⭐", "Begin your next run one level higher.", 80) { it.startLevelBonus += 1 },
        Boost("luck", "Lucky Charm", "🍀", "+2 free rerolls each round next run.", 100) { it.freeRerollsPerRound += 2 },
        Boost("warchest", "War Chest", "🎁", "Start your next run with +20 gold.", 120) { it.startGoldBonus += 20 },
        Boost("standard", "Battle Standard", "🎌", "Units gain +8% HP & Attack Damage next run.", 150) { it.hpMult *= 1.08f; it.adMult *= 1.08f }
    )

    val byId: Map<String, Boost> = all.associateBy { it.id }
}
