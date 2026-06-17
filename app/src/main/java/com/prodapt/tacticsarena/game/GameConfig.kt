package com.prodapt.tacticsarena.game

object GameConfig {
    const val MAX_LEVEL = 9
    const val SHOP_SLOTS = 5
    const val REROLL_COST = 2
    const val XP_BUY_COST = 4
    const val XP_BUY_AMOUNT = 4
    const val XP_PER_ROUND = 2
    const val STARTING_GOLD = 4
    const val STARTING_LEVEL = 2
    const val STARTING_HEALTH = 100
    const val BASE_INCOME = 5
    const val MAX_INTEREST = 5

    /** XP required to advance FROM this level to the next. Index = level. */
    private val xpToNext = intArrayOf(
        /*0*/ 0, /*1*/ 2, /*2*/ 2, /*3*/ 6, /*4*/ 10,
        /*5*/ 20, /*6*/ 36, /*7*/ 48, /*8*/ 80, /*9*/ 0
    )

    fun xpForNextLevel(level: Int): Int =
        if (level in 1 until MAX_LEVEL) xpToNext[level] else 0

    /**
     * Shop appearance odds (percent) per cost tier 1..5 for a given level.
     */
    fun shopOdds(level: Int): IntArray = when (level) {
        2 -> intArrayOf(100, 0, 0, 0, 0)
        3 -> intArrayOf(75, 25, 0, 0, 0)
        4 -> intArrayOf(55, 30, 15, 0, 0)
        5 -> intArrayOf(45, 33, 20, 2, 0)
        6 -> intArrayOf(30, 40, 25, 5, 0)
        7 -> intArrayOf(19, 35, 30, 15, 1)
        8 -> intArrayOf(16, 25, 32, 24, 3)
        9 -> intArrayOf(9, 20, 25, 35, 11)
        else -> intArrayOf(100, 0, 0, 0, 0)
    }

    /** Streak gold bonus for an absolute streak length (win or loss). */
    fun streakBonus(absStreak: Int): Int = when {
        absStreak >= 5 -> 3
        absStreak >= 3 -> 2
        absStreak >= 2 -> 1
        else -> 0
    }

    /** Total passive gold earned at the start of a planning phase. */
    fun roundIncome(gold: Int, absStreak: Int, wonLastFight: Boolean): Int {
        val interest = (gold / 10).coerceAtMost(MAX_INTEREST)
        val win = if (wonLastFight) 1 else 0
        return BASE_INCOME + interest + streakBonus(absStreak) + win
    }
}
