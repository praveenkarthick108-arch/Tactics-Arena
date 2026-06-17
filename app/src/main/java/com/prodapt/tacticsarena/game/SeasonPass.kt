package com.prodapt.tacticsarena.game

import java.time.LocalDate

/** A single season-pass tier: reach [xpRequired] season XP to claim [reward] gems. */
data class SeasonTier(val tier: Int, val xpRequired: Int, val reward: Int)

object SeasonPass {
    const val TIERS = 10
    const val XP_PER_TIER = 100

    /** Season identifier = year*100 + month, so the pass resets each calendar month. */
    fun currentSeasonId(date: LocalDate): Int = date.year * 100 + date.monthValue

    fun seasonName(date: LocalDate): String =
        date.month.name.lowercase().replaceFirstChar { it.uppercase() } + " Season"

    val tiers: List<SeasonTier> = (1..TIERS).map { t ->
        SeasonTier(tier = t, xpRequired = t * XP_PER_TIER, reward = 15 + t * 10)
    }

    /** Season XP earned from a finished run. */
    fun xpForRun(roundReached: Int, roundsWon: Int): Int = roundReached * 3 + roundsWon * 2
}

/** One row of run history (newest first). */
data class RunRecord(
    val epochDay: Long,
    val roundReached: Int,
    val victory: Boolean,
    val difficultyOrdinal: Int
)
