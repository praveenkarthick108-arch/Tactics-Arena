package com.prodapt.tacticsarena.game

/** Lifetime stats an achievement is checked against. */
data class AchStats(
    val totalRuns: Int,
    val totalWins: Int,
    val bestRound: Int,
    val bossesDefeated: Int,
    val totalThreeStars: Int,
    val accountLevel: Int
)

data class Achievement(
    val id: String,
    val name: String,
    val icon: String,
    val desc: String,
    val reward: Int,
    val isUnlocked: (AchStats) -> Boolean
)

object Achievements {
    val all: List<Achievement> = listOf(
        Achievement("first_win", "First Blood", "🩸", "Win your first round.", 30) { it.totalWins >= 1 },
        Achievement("reach10", "Survivor", "🛡️", "Reach round 10 in a run.", 50) { it.bestRound >= 10 },
        Achievement("reach20", "Arena Champion", "👑", "Conquer all 20 rounds.", 150) { it.bestRound >= 20 },
        Achievement("boss5", "Boss Slayer", "☠️", "Defeat 5 bosses in total.", 80) { it.bossesDefeated >= 5 },
        Achievement("threestar", "Master Smith", "⭐", "Forge your first 3★ unit.", 60) { it.totalThreeStars >= 1 },
        Achievement("threestar5", "Perfectionist", "🌟", "Forge 5 different 3★ units.", 120) { it.totalThreeStars >= 5 },
        Achievement("runs10", "Veteran", "🎖️", "Play 10 runs.", 70) { it.totalRuns >= 10 },
        Achievement("level10", "Renowned", "📈", "Reach account level 10.", 100) { it.accountLevel >= 10 }
    )
}
