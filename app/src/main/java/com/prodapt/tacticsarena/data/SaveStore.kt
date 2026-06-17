package com.prodapt.tacticsarena.data

import android.content.Context

/**
 * Lightweight persistent store backed by SharedPreferences. Holds all
 * cross-session meta-progression: currency, daily streaks, lifetime stats and
 * which daily quests have been completed today. No backend required.
 */
class SaveStore(context: Context) {

    private val p = context.getSharedPreferences("tactics_arena", Context.MODE_PRIVATE)

    var gems: Int
        get() = p.getInt(K_GEMS, 0)
        set(v) = p.edit().putInt(K_GEMS, v).apply()

    var accountXp: Int
        get() = p.getInt(K_ACC_XP, 0)
        set(v) = p.edit().putInt(K_ACC_XP, v).apply()

    var bestRound: Int
        get() = p.getInt(K_BEST_ROUND, 0)
        set(v) = p.edit().putInt(K_BEST_ROUND, v).apply()

    var totalRuns: Int
        get() = p.getInt(K_RUNS, 0)
        set(v) = p.edit().putInt(K_RUNS, v).apply()

    var totalWins: Int
        get() = p.getInt(K_WINS, 0)
        set(v) = p.edit().putInt(K_WINS, v).apply()

    var bossesDefeated: Int
        get() = p.getInt(K_BOSSES, 0)
        set(v) = p.edit().putInt(K_BOSSES, v).apply()

    // --- Daily login reward ---
    var dailyStreak: Int
        get() = p.getInt(K_STREAK, 0)
        set(v) = p.edit().putInt(K_STREAK, v).apply()

    /** Epoch-day of the last claimed daily reward (-1 if never). */
    var lastClaimDay: Long
        get() = p.getLong(K_LAST_CLAIM, -1L)
        set(v) = p.edit().putLong(K_LAST_CLAIM, v).apply()

    // --- Daily quests ---
    /** Epoch-day the currently stored quest set belongs to. */
    var questDay: Long
        get() = p.getLong(K_QUEST_DAY, -1L)
        set(v) = p.edit().putLong(K_QUEST_DAY, v).apply()

    var completedQuests: Set<String>
        get() = p.getStringSet(K_QUEST_DONE, emptySet())?.toSet() ?: emptySet()
        set(v) = p.edit().putStringSet(K_QUEST_DONE, v).apply()

    /** Account level derived from lifetime XP (gentle curve). */
    val accountLevel: Int
        get() = 1 + (accountXp / 120)

    val accountXpIntoLevel: Int get() = accountXp % 120
    val accountXpForLevel: Int get() = 120

    var totalThreeStars: Int
        get() = p.getInt(K_THREE_STARS, 0)
        set(v) = p.edit().putInt(K_THREE_STARS, v).apply()

    // --- Settings ---
    var difficulty: Int
        get() = p.getInt(K_DIFFICULTY, 1) // 0 Easy, 1 Normal, 2 Hard
        set(v) = p.edit().putInt(K_DIFFICULTY, v).apply()

    var tutorialSeen: Boolean
        get() = p.getBoolean(K_TUTORIAL, false)
        set(v) = p.edit().putBoolean(K_TUTORIAL, v).apply()

    var unlockedAchievements: Set<String>
        get() = p.getStringSet(K_ACHIEVEMENTS, emptySet())?.toSet() ?: emptySet()
        set(v) = p.edit().putStringSet(K_ACHIEVEMENTS, v).apply()

    fun unlockAchievement(id: String) { unlockedAchievements = unlockedAchievements + id }

    // --- In-progress run snapshot (JSON) ---
    var savedRun: String?
        get() = p.getString(K_RUN, null)
        set(v) = p.edit().apply { if (v == null) remove(K_RUN) else putString(K_RUN, v) }.apply()

    fun hasSavedRun(): Boolean = !p.getString(K_RUN, null).isNullOrEmpty()
    fun clearSavedRun() { p.edit().remove(K_RUN).apply() }

    // --- Run history (JSON array string, newest first, capped) ---
    var runHistory: String
        get() = p.getString(K_HISTORY, "[]") ?: "[]"
        set(v) = p.edit().putString(K_HISTORY, v).apply()

    // --- Champion mastery (battles fielded, per champion id) ---
    fun masteryCount(id: String): Int = p.getInt("mast_$id", 0)
    fun addMastery(id: String, n: Int = 1) {
        p.edit().putInt("mast_$id", masteryCount(id) + n).apply()
    }

    // --- Season pass ---
    var seasonId: Int
        get() = p.getInt(K_SEASON_ID, -1)
        set(v) = p.edit().putInt(K_SEASON_ID, v).apply()

    var seasonXp: Int
        get() = p.getInt(K_SEASON_XP, 0)
        set(v) = p.edit().putInt(K_SEASON_XP, v).apply()

    var claimedTiers: Set<String>
        get() = p.getStringSet(K_SEASON_TIERS, emptySet())?.toSet() ?: emptySet()
        set(v) = p.edit().putStringSet(K_SEASON_TIERS, v).apply()

    fun resetSeason(id: Int) {
        seasonId = id
        seasonXp = 0
        claimedTiers = emptySet()
    }

    fun claimTier(tier: Int) { claimedTiers = claimedTiers + tier.toString() }

    var soundEnabled: Boolean
        get() = p.getBoolean(K_SOUND, true)
        set(v) = p.edit().putBoolean(K_SOUND, v).apply()

    var hapticsEnabled: Boolean
        get() = p.getBoolean(K_HAPTICS, true)
        set(v) = p.edit().putBoolean(K_HAPTICS, v).apply()

    // --- Gem-shop boosts (consumable counts, keyed per boost id) ---
    fun boostCount(id: String): Int = p.getInt("boost_$id", 0)

    fun addBoost(id: String, n: Int = 1) {
        p.edit().putInt("boost_$id", (boostCount(id) + n).coerceAtLeast(0)).apply()
    }

    fun consumeBoost(id: String, n: Int = 1) {
        p.edit().putInt("boost_$id", (boostCount(id) - n).coerceAtLeast(0)).apply()
    }

    fun markQuestComplete(id: String) {
        completedQuests = completedQuests + id
    }

    fun resetQuestsForDay(day: Long) {
        questDay = day
        completedQuests = emptySet()
    }

    private companion object {
        const val K_GEMS = "gems"
        const val K_ACC_XP = "acc_xp"
        const val K_BEST_ROUND = "best_round"
        const val K_RUNS = "runs"
        const val K_WINS = "wins"
        const val K_BOSSES = "bosses"
        const val K_STREAK = "daily_streak"
        const val K_LAST_CLAIM = "last_claim_day"
        const val K_QUEST_DAY = "quest_day"
        const val K_QUEST_DONE = "quest_done"
        const val K_SOUND = "sound_enabled"
        const val K_HAPTICS = "haptics_enabled"
        const val K_THREE_STARS = "three_stars"
        const val K_DIFFICULTY = "difficulty"
        const val K_TUTORIAL = "tutorial_seen"
        const val K_ACHIEVEMENTS = "achievements"
        const val K_RUN = "saved_run"
        const val K_HISTORY = "run_history"
        const val K_SEASON_ID = "season_id"
        const val K_SEASON_XP = "season_xp"
        const val K_SEASON_TIERS = "season_tiers"
    }
}
