package com.prodapt.tacticsarena.game

/** Run difficulty chosen on the menu — affects health, economy, AI strength and rewards. */
enum class Difficulty(
    val label: String,
    val startHealth: Int,
    val startGoldBonus: Int,
    val aiRoundOffset: Int,   // shifts enemy army strength up/down
    val rewardMult: Float
) {
    EASY("Easy", 120, 2, -1, 0.8f),
    NORMAL("Normal", 100, 0, 0, 1.0f),
    HARD("Hard", 85, 0, 2, 1.4f);

    companion object {
        fun fromOrdinal(o: Int): Difficulty = Difficulty.entries.getOrElse(o) { NORMAL }
    }
}
