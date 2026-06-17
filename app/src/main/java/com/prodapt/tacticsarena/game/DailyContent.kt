package com.prodapt.tacticsarena.game

import kotlin.random.Random

/** A global modifier active for the whole day, derived deterministically from the date. */
data class DailyEvent(
    val id: String,
    val name: String,
    val desc: String,
    val icon: String,
    val apply: (RunModifiers) -> Unit
)

enum class QuestMetric {
    ROUNDS_REACHED, ROUNDS_WON, MAX_STAR, MAX_TRAIT_TIER, UNITS_BOUGHT, BOSS_DEFEATED, LEVEL_REACHED
}

/** A daily objective. Completed when the run's metric value reaches [target]. */
data class Quest(
    val id: String,
    val title: String,
    val target: Int,
    val metric: QuestMetric,
    val reward: Int
)

/** Snapshot of the current run used to evaluate quests. */
data class RunProgress(
    val roundsReached: Int = 0,
    val roundsWon: Int = 0,
    val maxStar: Int = 0,
    val maxTraitTier: Int = 0,
    val unitsBought: Int = 0,
    val bossDefeated: Int = 0,
    val levelReached: Int = 0
) {
    fun value(metric: QuestMetric): Int = when (metric) {
        QuestMetric.ROUNDS_REACHED -> roundsReached
        QuestMetric.ROUNDS_WON -> roundsWon
        QuestMetric.MAX_STAR -> maxStar
        QuestMetric.MAX_TRAIT_TIER -> maxTraitTier
        QuestMetric.UNITS_BOUGHT -> unitsBought
        QuestMetric.BOSS_DEFEATED -> bossDefeated
        QuestMetric.LEVEL_REACHED -> levelReached
    }
}

object DailyContent {

    private val events = listOf(
        DailyEvent("greed", "Golden Greed", "Earn +2 gold every round.", "🪙") { it.incomePerRound += 2 },
        DailyEvent("wall", "Iron Wall", "All your units gain +15% Health.", "🛡️") { it.hpMult *= 1.15f },
        DailyEvent("blade", "Blademaster's Call", "All your units gain +15% Attack Speed.", "⚔️") { it.asMult *= 1.15f },
        DailyEvent("tempest", "Arcane Tempest", "All your units gain +25% Ability Power.", "🔮") { it.apMult *= 1.25f },
        DailyEvent("bloodmoon", "Bloodmoon", "Your units heal for 12% of damage dealt.", "🌑") { it.omnivamp += 0.12f },
        DailyEvent("merchant", "Merchant's Day", "Rerolls cost 1 less and you get a free reroll each round.", "🛒") { it.rerollCostDelta -= 1; it.freeRerollsPerRound += 1 },
        DailyEvent("warlord", "Warlord's Boon", "Start with +5 gold; units gain +10% Attack Damage.", "👑") { it.startGoldBonus += 5; it.adMult *= 1.10f }
    )

    fun eventForDay(epochDay: Long): DailyEvent {
        val idx = ((epochDay % events.size) + events.size) % events.size
        return events[idx.toInt()]
    }

    private val questPool = listOf(
        Quest("reach8", "Reach round 8", 8, QuestMetric.ROUNDS_REACHED, 40),
        Quest("reach12", "Reach round 12", 12, QuestMetric.ROUNDS_REACHED, 60),
        Quest("win5", "Win 5 rounds", 5, QuestMetric.ROUNDS_WON, 40),
        Quest("win8", "Win 8 rounds", 8, QuestMetric.ROUNDS_WON, 55),
        Quest("star2", "Upgrade a unit to 2★", 2, QuestMetric.MAX_STAR, 30),
        Quest("star3", "Forge a 3★ unit", 3, QuestMetric.MAX_STAR, 80),
        Quest("trait", "Activate a tier-2 synergy", 2, QuestMetric.MAX_TRAIT_TIER, 35),
        Quest("buy12", "Buy 12 champions", 12, QuestMetric.UNITS_BOUGHT, 30),
        Quest("boss", "Defeat a boss", 1, QuestMetric.BOSS_DEFEATED, 50),
        Quest("level7", "Reach level 7", 7, QuestMetric.LEVEL_REACHED, 45)
    )

    /** Three quests for the day, stable for a given date. */
    fun questsForDay(epochDay: Long): List<Quest> =
        questPool.shuffled(Random(epochDay)).take(3)

    /**
     * A stronger modifier that rotates weekly (stacks on top of the daily event).
     * Keyed by the week number so it's stable for 7 days.
     */
    private val weeklyMutators = listOf(
        DailyEvent("w_rich", "Gold Rush Week", "All players earn +3 gold per round.", "💰") { it.incomePerRound += 3 },
        DailyEvent("w_glass", "Glass Cannon Week", "Units gain +20% Attack Damage.", "💥") { it.adMult *= 1.20f },
        DailyEvent("w_fort", "Fortress Week", "Units gain +20% Health.", "🏰") { it.hpMult *= 1.20f },
        DailyEvent("w_haste", "Haste Week", "Units gain +20% Attack Speed.", "💨") { it.asMult *= 1.20f },
        DailyEvent("w_arcane", "Overcharge Week", "Units gain +35% Ability Power.", "⚡") { it.apMult *= 1.35f }
    )

    fun weeklyMutator(epochDay: Long): DailyEvent {
        val week = epochDay / 7
        val idx = ((week % weeklyMutators.size) + weeklyMutators.size) % weeklyMutators.size
        return weeklyMutators[idx.toInt()]
    }
}
