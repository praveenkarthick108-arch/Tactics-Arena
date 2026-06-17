package com.prodapt.tacticsarena.game

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.AndroidViewModel
import com.prodapt.tacticsarena.audio.SoundManager
import com.prodapt.tacticsarena.data.SaveStore
import com.prodapt.tacticsarena.model.BOARD_COLS
import com.prodapt.tacticsarena.model.BOARD_ROWS
import com.prodapt.tacticsarena.model.BENCH_SIZE
import com.prodapt.tacticsarena.model.ChampionTemplate
import com.prodapt.tacticsarena.model.Items
import com.prodapt.tacticsarena.model.OwnedUnit
import com.prodapt.tacticsarena.model.TraitStatus
import com.prodapt.tacticsarena.model.Traits
import com.prodapt.tacticsarena.model.Zone
import java.time.LocalDate
import kotlin.random.Random
import org.json.JSONArray
import org.json.JSONObject

enum class Phase { MENU, GEM_SHOP, ACHIEVEMENTS, PROFILE, SEASON, PLANNING, AUGMENT_SELECT, CAROUSEL, COMBAT, RESULT, GAME_OVER, VICTORY }

class GameViewModel(app: Application) : AndroidViewModel(app) {

    companion object {
        const val LAST_ROUND = 20
        val CAROUSEL_ROUNDS = setOf(3, 8, 13, 18)
    }

    private val save = SaveStore(app)
    private val sound = SoundManager()
    private var rng = Random(System.nanoTime())
    private var pool = ShopPool(rng)
    private var nextUid = 1L

    var phase by mutableStateOf(Phase.MENU)
        private set

    // ---- Run state ----
    var gold by mutableIntStateOf(0); private set
    var level by mutableIntStateOf(GameConfig.STARTING_LEVEL); private set
    var xp by mutableIntStateOf(0); private set
    var health by mutableIntStateOf(GameConfig.STARTING_HEALTH); private set
    var round by mutableIntStateOf(0); private set
    var streak by mutableIntStateOf(0); private set
    private var wonLast = false
    private var freeRerolls by mutableIntStateOf(0)

    val shop: SnapshotStateList<ChampionTemplate?> = mutableStateListOf()
    val roster: SnapshotStateList<OwnedUnit> = mutableStateListOf()

    // ---- Run modifiers (event + augments) ----
    private var runMods = RunModifiers()
    private var appliedStartGold = 0
    val chosenAugments: SnapshotStateList<Augment> = mutableStateListOf()
    var augmentOffers by mutableStateOf<List<Augment>>(emptyList()); private set
    var carouselOffers by mutableStateOf<List<ChampionTemplate>>(emptyList()); private set

    // ---- Items ----
    /** Loose items in the bag, not yet equipped. */
    val inventory: SnapshotStateList<String> = mutableStateListOf()
    private var activeBoosts: List<Boost> = emptyList()

    // ---- Per-run quest counters ----
    private var roundsWonRun = 0
    private var unitsBoughtRun = 0
    private var bossDefeatedRun = 0

    // ---- Combat presentation ----
    var combatField by mutableStateOf<List<CombatantSnapshot>>(emptyList()); private set
    var combatTexts by mutableStateOf<List<FloatText>>(emptyList()); private set
    var resultMessage by mutableStateOf(""); private set
    var resultWon by mutableStateOf(false); private set
    var isBossFight by mutableStateOf(false); private set
    var resultAllies by mutableIntStateOf(0); private set
    var resultEnemies by mutableIntStateOf(0); private set
    private var simulator: CombatSimulator? = null

    // ---- Lock shop / difficulty / tutorial / achievements ----
    var shopLocked by mutableStateOf(false); private set
    var difficulty by mutableStateOf(Difficulty.NORMAL); private set
    var showTutorial by mutableStateOf(false); private set
    var unlockedAchievements by mutableStateOf<Set<String>>(emptySet()); private set
    var lastUnlockedName by mutableStateOf<String?>(null); private set

    // ---- Meta (mirrored from SaveStore for Compose) ----
    var metaGems by mutableIntStateOf(0); private set
    var accountLevel by mutableIntStateOf(1); private set
    var accountXpInto by mutableIntStateOf(0); private set
    var accountXpFor by mutableIntStateOf(120); private set
    var bestRound by mutableIntStateOf(0); private set
    var totalRuns by mutableIntStateOf(0); private set
    var totalWins by mutableIntStateOf(0); private set
    var dailyStreak by mutableIntStateOf(0); private set
    var dailyClaimable by mutableStateOf(false); private set
    var lastDailyReward by mutableIntStateOf(0); private set
    var lastRunReward by mutableIntStateOf(0); private set
    var completedQuestIds by mutableStateOf<Set<String>>(emptySet()); private set
    var todayEvent by mutableStateOf(DailyContent.eventForDay(0)); private set
    var weeklyMutator by mutableStateOf(DailyContent.weeklyMutator(0)); private set
    var todayQuests by mutableStateOf<List<Quest>>(emptyList()); private set
    var boostCounts by mutableStateOf<Map<String, Int>>(emptyMap()); private set

    // ---- Batch 2: resume / history / season ----
    var canResume by mutableStateOf(false); private set
    var runHistory by mutableStateOf<List<RunRecord>>(emptyList()); private set
    var seasonXp by mutableIntStateOf(0); private set
    var seasonName by mutableStateOf(""); private set
    var claimedTiers by mutableStateOf<Set<String>>(emptySet()); private set

    // ---- Settings ----
    var soundEnabled by mutableStateOf(true); private set
    var hapticsEnabled by mutableStateOf(true); private set

    init {
        soundEnabled = save.soundEnabled
        hapticsEnabled = save.hapticsEnabled
        sound.enabled = soundEnabled
        difficulty = Difficulty.fromOrdinal(save.difficulty)
        showTutorial = !save.tutorialSeen
        refreshMeta()
    }

    override fun onCleared() {
        sound.release()
        super.onCleared()
    }

    fun toggleSound() {
        soundEnabled = !soundEnabled
        save.soundEnabled = soundEnabled
        sound.enabled = soundEnabled
        if (soundEnabled) sound.click()
    }

    fun toggleHaptics() {
        hapticsEnabled = !hapticsEnabled
        save.hapticsEnabled = hapticsEnabled
    }

    private val today: Long get() = LocalDate.now().toEpochDay()

    // ---------------------------------------------------------------- meta / daily

    private fun refreshMeta() {
        val t = today
        if (save.questDay != t) save.resetQuestsForDay(t)
        metaGems = save.gems
        accountLevel = save.accountLevel
        accountXpInto = save.accountXpIntoLevel
        accountXpFor = save.accountXpForLevel
        bestRound = save.bestRound
        totalRuns = save.totalRuns
        totalWins = save.totalWins
        dailyStreak = save.dailyStreak
        dailyClaimable = save.lastClaimDay != t
        completedQuestIds = save.completedQuests
        todayEvent = DailyContent.eventForDay(t)
        todayQuests = DailyContent.questsForDay(t)
        weeklyMutator = DailyContent.weeklyMutator(t)
        boostCounts = GemShop.all.associate { it.id to save.boostCount(it.id) }
        unlockedAchievements = save.unlockedAchievements
        canResume = save.hasSavedRun()
        runHistory = parseHistory(save.runHistory)

        // Season pass resets each calendar month.
        val date = LocalDate.now()
        val sid = SeasonPass.currentSeasonId(date)
        if (save.seasonId != sid) save.resetSeason(sid)
        seasonXp = save.seasonXp
        claimedTiers = save.claimedTiers
        seasonName = SeasonPass.seasonName(date)
    }

    // ---------------------------------------------------------------- settings / nav

    fun setDifficulty(d: Difficulty) {
        difficulty = d
        save.difficulty = d.ordinal
        sound.click()
    }

    fun openAchievements() { sound.click(); phase = Phase.ACHIEVEMENTS }
    fun closeAchievements() { sound.click(); phase = Phase.MENU }

    fun dismissTutorial() {
        showTutorial = false
        save.tutorialSeen = true
    }

    fun toggleShopLock() { shopLocked = !shopLocked; sound.click() }

    fun openProfile() { sound.click(); phase = Phase.PROFILE }
    fun closeProfile() { sound.click(); phase = Phase.MENU }
    fun openSeason() { sound.click(); phase = Phase.SEASON }
    fun closeSeason() { sound.click(); phase = Phase.MENU }

    fun masteryOf(id: String): Int = save.masteryCount(id)

    fun tierClaimed(tier: Int): Boolean = tier.toString() in claimedTiers

    fun claimTier(t: SeasonTier) {
        if (seasonXp < t.xpRequired || tierClaimed(t.tier)) return
        save.claimTier(t.tier)
        save.gems += t.reward
        sound.reward()
        refreshMeta()
    }

    fun achievementUnlocked(id: String): Boolean = id in unlockedAchievements

    private fun checkAchievements() {
        val stats = AchStats(
            totalRuns = save.totalRuns,
            totalWins = save.totalWins,
            bestRound = save.bestRound,
            bossesDefeated = save.bossesDefeated,
            totalThreeStars = save.totalThreeStars,
            accountLevel = save.accountLevel
        )
        var changed = false
        for (a in Achievements.all) {
            if (a.id !in save.unlockedAchievements && a.isUnlocked(stats)) {
                save.unlockAchievement(a.id)
                save.gems += a.reward
                lastUnlockedName = a.name
                changed = true
            }
        }
        if (changed) {
            metaGems = save.gems
            unlockedAchievements = save.unlockedAchievements
        }
    }

    // ---------------------------------------------------------------- gem shop

    fun openGemShop() { sound.click(); phase = Phase.GEM_SHOP }
    fun closeGemShop() { sound.click(); phase = Phase.MENU }

    fun boostCount(id: String): Int = boostCounts[id] ?: 0

    fun buyBoost(boost: Boost) {
        if (save.gems < boost.cost) return
        save.gems -= boost.cost
        save.addBoost(boost.id, 1)
        sound.reward()
        refreshMeta()
    }

    fun claimDailyReward() {
        val t = today
        if (save.lastClaimDay == t) return
        save.dailyStreak = if (save.lastClaimDay == t - 1) save.dailyStreak + 1 else 1
        save.lastClaimDay = t
        val reward = 20 + save.dailyStreak.coerceAtMost(7) * 10
        save.gems += reward
        lastDailyReward = reward
        sound.reward()
        refreshMeta()
    }

    fun questCompleted(id: String): Boolean = id in completedQuestIds

    // ---------------------------------------------------------------- lifecycle

    fun newGame() {
        rng = Random(System.nanoTime())
        pool = ShopPool(rng)
        nextUid = 1L
        roster.clear()
        inventory.clear()
        chosenAugments.clear()
        round = 0
        streak = 0
        wonLast = false
        roundsWonRun = 0
        unitsBoughtRun = 0
        bossDefeatedRun = 0
        lastRunReward = 0
        shopLocked = false

        // Consume one of each owned gem-shop boost for this run.
        activeBoosts = GemShop.all.filter { save.boostCount(it.id) > 0 }
        activeBoosts.forEach { save.consumeBoost(it.id, 1) }

        rebuildRunMods()
        appliedStartGold = runMods.startGoldBonus

        gold = GameConfig.STARTING_GOLD + runMods.startGoldBonus + difficulty.startGoldBonus
        level = (GameConfig.STARTING_LEVEL + runMods.startLevelBonus).coerceAtMost(GameConfig.MAX_LEVEL)
        xp = 0
        health = difficulty.startHealth
        refreshMeta()
        beginPlanning(firstRound = true)
    }

    /** Rebuilds the run modifiers from event + weekly mutator + active boosts + augments. */
    private fun rebuildRunMods() {
        val m = RunModifiers()
        todayEvent.apply(m)
        weeklyMutator.apply(m)
        activeBoosts.forEach { it.apply(m) }
        chosenAugments.forEach { it.apply(m) }
        runMods = m
    }

    fun returnToMenu() { refreshMeta(); phase = Phase.MENU }

    private fun beginPlanning(firstRound: Boolean) {
        round += 1
        if (!firstRound) {
            val income = GameConfig.roundIncome(gold, kotlin.math.abs(streak), wonLast) + runMods.incomePerRound
            gold += income
            addXp(GameConfig.XP_PER_ROUND)
        }
        freeRerolls = runMods.freeRerollsPerRound
        if (shopLocked) shopLocked = false else rollShop(free = true)
        evaluateQuests()

        // Offer an augment at the designated rounds before the planning phase.
        val tier = Augments.tierForRound(round)
        if (tier != null && chosenAugments.size < Augments.OFFER_ROUNDS.size) {
            augmentOffers = Augments.offer(tier, rng, chosenAugments.map { it.id }.toSet())
            if (augmentOffers.isNotEmpty()) { phase = Phase.AUGMENT_SELECT; return }
        }
        if (round in CAROUSEL_ROUNDS) {
            carouselOffers = pool.roll(level)
            if (carouselOffers.isNotEmpty()) { phase = Phase.CAROUSEL; return }
        }
        phase = Phase.PLANNING
        saveRunSnapshot()
    }

    /** Take a free champion from the carousel (or gold if the bench is full). */
    fun pickCarousel(template: ChampionTemplate) {
        if (phase != Phase.CAROUSEL) return
        val slot = freeBenchSlot()
        if (slot != null) {
            pool.take(template.id, 1)
            roster.add(OwnedUnit(uid = nextUid++, template = template, star = 1, zone = Zone.BENCH, slot = slot))
            resolveCombines()
        } else {
            gold += template.cost // bench full — take the gold instead
        }
        carouselOffers = emptyList()
        sound.buy()
        evaluateQuests()
        phase = Phase.PLANNING
        saveRunSnapshot()
    }

    fun chooseAugment(augment: Augment) {
        if (phase != Phase.AUGMENT_SELECT) return
        chosenAugments.add(augment)
        rebuildRunMods()
        // Grant any newly added one-time starting gold (e.g. Windfall).
        val delta = runMods.startGoldBonus - appliedStartGold
        if (delta > 0) gold += delta
        appliedStartGold = runMods.startGoldBonus
        augmentOffers = emptyList()
        sound.augment()
        phase = Phase.PLANNING
        saveRunSnapshot()
    }

    // ---------------------------------------------------------------- shop / econ

    val rerollCost: Int get() = (GameConfig.REROLL_COST + runMods.rerollCostDelta).coerceAtLeast(0)
    val freeRerollsRemaining: Int get() = freeRerolls

    fun rollShop(free: Boolean) {
        if (!free) {
            if (freeRerolls > 0) {
                freeRerolls -= 1
            } else {
                val cost = rerollCost
                if (gold < cost) return
                gold -= cost
            }
        }
        val offers = pool.roll(level)
        shop.clear()
        shop.addAll(offers)
        while (shop.size < GameConfig.SHOP_SLOTS) shop.add(null)
    }

    fun buyXp() {
        if (level >= GameConfig.MAX_LEVEL) return
        if (gold < GameConfig.XP_BUY_COST) return
        gold -= GameConfig.XP_BUY_COST
        addXp(GameConfig.XP_BUY_AMOUNT)
    }

    private fun addXp(amount: Int) {
        if (level >= GameConfig.MAX_LEVEL) return
        xp += amount
        var need = GameConfig.xpForNextLevel(level)
        while (level < GameConfig.MAX_LEVEL && need > 0 && xp >= need) {
            xp -= need
            level += 1
            need = GameConfig.xpForNextLevel(level)
        }
        if (level >= GameConfig.MAX_LEVEL) xp = 0
        evaluateQuests()
    }

    val xpNeeded: Int get() = GameConfig.xpForNextLevel(level)

    // ---------------------------------------------------------------- buy / sell

    fun buyUnit(shopIndex: Int) {
        val tpl = shop.getOrNull(shopIndex) ?: return
        if (gold < tpl.cost) return
        val ownedSameOneStar = roster.count { it.template.id == tpl.id && it.star == 1 }
        val benchFree = freeBenchSlot()
        if (benchFree == null && ownedSameOneStar < 2) return

        gold -= tpl.cost
        pool.take(tpl.id, 1)
        shop[shopIndex] = null
        unitsBoughtRun += 1
        sound.buy()

        val slot = benchFree ?: 0
        roster.add(OwnedUnit(uid = nextUid++, template = tpl, star = 1, zone = Zone.BENCH, slot = slot))
        resolveCombines()
        evaluateQuests()
    }

    fun sellUnit(uid: Long) {
        val unit = roster.firstOrNull { it.uid == uid } ?: return
        gold += unit.sellValue + runMods.sellBonus
        pool.giveBack(unit.template.id, unit.copies)
        // Equipped items return to the bag.
        inventory.addAll(unit.items)
        roster.removeAll { it.uid == uid }
        sound.sell()
    }

    private fun resolveCombines() {
        var changed = true
        while (changed) {
            changed = false
            val groups = roster.groupBy { it.template.id to it.star }
            for ((key, units) in groups) {
                val (_, star) = key
                if (star >= 3 || units.size < 3) continue
                val trio = units.take(3)
                val onBoard = trio.firstOrNull { it.zone == Zone.BOARD }
                val template = trio.first().template
                // Carry over any items the components held.
                val carried = trio.flatMap { it.items }
                val kept = carried.take(Items.MAX_PER_UNIT)
                if (carried.size > kept.size) inventory.addAll(carried.drop(kept.size))
                roster.removeAll { u -> trio.any { it.uid == u.uid } }
                val upgraded = if (onBoard != null) {
                    OwnedUnit(nextUid++, template, star + 1, Zone.BOARD, row = onBoard.row, col = onBoard.col, items = kept)
                } else {
                    val slot = freeBenchSlot() ?: trio.first().slot
                    OwnedUnit(nextUid++, template, star + 1, Zone.BENCH, slot = slot, items = kept)
                }
                roster.add(upgraded)
                changed = true
                sound.combine()
                if (upgraded.star == 3) { save.totalThreeStars += 1; checkAchievements() }
                break
            }
        }
    }

    // ---------------------------------------------------------------- placement

    private fun freeBenchSlot(): Int? {
        val taken = roster.filter { it.zone == Zone.BENCH }.map { it.slot }.toSet()
        return (0 until BENCH_SIZE).firstOrNull { it !in taken }
    }

    fun boardUnitCount(): Int = roster.count { it.zone == Zone.BOARD }
    fun maxBoardUnits(): Int = level

    /** Whether the upcoming fight this round is a boss encounter. */
    val bossRoundIncoming: Boolean get() = AiArmies.isBossRound(round)

    /** Daily event + weekly mutator + chosen augments, for the planning HUD. */
    fun activeModifierLabels(): List<String> =
        listOf("${todayEvent.icon} ${todayEvent.name}", "${weeklyMutator.icon} ${weeklyMutator.name}") +
            chosenAugments.map { "✦ ${it.name}" }

    fun unitAtBoard(row: Int, col: Int): OwnedUnit? =
        roster.firstOrNull { it.zone == Zone.BOARD && it.row == row && it.col == col }

    fun unitAtBench(slot: Int): OwnedUnit? =
        roster.firstOrNull { it.zone == Zone.BENCH && it.slot == slot }

    fun moveToBoard(uid: Long, row: Int, col: Int) {
        val unit = roster.firstOrNull { it.uid == uid } ?: return
        if (row !in 0 until BOARD_ROWS || col !in 0 until BOARD_COLS) return
        val occupant = unitAtBoard(row, col)
        val wasOnBench = unit.zone == Zone.BENCH

        if (occupant != null && occupant.uid != unit.uid) {
            replace(occupant.uid) {
                if (wasOnBench) it.copy(zone = Zone.BENCH, slot = unit.slot)
                else it.copy(row = unit.row, col = unit.col)
            }
        } else if (wasOnBench && boardUnitCount() >= maxBoardUnits()) {
            return
        }
        replace(uid) { it.copy(zone = Zone.BOARD, row = row, col = col) }
        evaluateQuests()
    }

    fun moveToBench(uid: Long, slot: Int) {
        val unit = roster.firstOrNull { it.uid == uid } ?: return
        if (slot !in 0 until BENCH_SIZE) return
        val occupant = unitAtBench(slot)
        if (occupant != null && occupant.uid != unit.uid) {
            replace(occupant.uid) {
                if (unit.zone == Zone.BOARD) it.copy(zone = Zone.BOARD, row = unit.row, col = unit.col)
                else it.copy(slot = unit.slot)
            }
        }
        replace(uid) { it.copy(zone = Zone.BENCH, slot = slot) }
        evaluateQuests()
    }

    private inline fun replace(uid: Long, transform: (OwnedUnit) -> OwnedUnit) {
        val idx = roster.indexOfFirst { it.uid == uid }
        if (idx >= 0) roster[idx] = transform(roster[idx])
    }

    // ---------------------------------------------------------------- items

    /** Equip a loose item (by inventory index) onto a unit, if it has a slot. */
    fun equipItem(inventoryIndex: Int, unitUid: Long) {
        val itemId = inventory.getOrNull(inventoryIndex) ?: return
        val unit = roster.firstOrNull { it.uid == unitUid } ?: return
        if (unit.items.size >= Items.MAX_PER_UNIT) return
        inventory.removeAt(inventoryIndex)
        replace(unitUid) { it.copy(items = it.items + itemId) }
        sound.place()
    }

    /** Remove an equipped item (by its index on the unit) back to the bag. */
    fun unequipItem(unitUid: Long, itemIndex: Int) {
        val unit = roster.firstOrNull { it.uid == unitUid } ?: return
        val itemId = unit.items.getOrNull(itemIndex) ?: return
        replace(unitUid) { it.copy(items = it.items.toMutableList().also { l -> l.removeAt(itemIndex) }) }
        inventory.add(itemId)
        sound.click()
    }

    private fun dropItem(boss: Boolean) {
        // Bosses always drop; normal wins have a chance. Drops are components.
        val shouldDrop = boss || rng.nextFloat() < 0.4f
        if (!shouldDrop) return
        val drops = if (boss) 2 else 1
        repeat(drops) { inventory.add(Items.components.random(rng).id) }
    }

    /** Combine two component items in the bag into a full item, if a recipe exists. */
    fun combineItems(indexA: Int, indexB: Int): Boolean {
        if (indexA == indexB) return false
        val a = inventory.getOrNull(indexA) ?: return false
        val b = inventory.getOrNull(indexB) ?: return false
        val result = Items.combine(a, b) ?: return false
        // Remove the higher index first so the lower index stays valid.
        val hi = maxOf(indexA, indexB); val lo = minOf(indexA, indexB)
        inventory.removeAt(hi); inventory.removeAt(lo)
        inventory.add(result)
        sound.combine()
        return true
    }

    // ---------------------------------------------------------------- traits

    fun traitStatuses(): List<TraitStatus> =
        Traits.computeWithBonus(roster.filter { it.zone == Zone.BOARD }, runMods.extraTrait)

    // ---------------------------------------------------------------- quests

    private fun currentMaxStar(): Int = roster.maxOfOrNull { it.star } ?: 0
    private fun currentMaxTraitTier(): Int = traitStatuses().maxOfOrNull { it.tier } ?: 0

    private fun evaluateQuests() {
        val progress = RunProgress(
            roundsReached = round,
            roundsWon = roundsWonRun,
            maxStar = currentMaxStar(),
            maxTraitTier = currentMaxTraitTier(),
            unitsBought = unitsBoughtRun,
            bossDefeated = bossDefeatedRun,
            levelReached = level
        )
        var awarded = false
        for (q in todayQuests) {
            if (q.id in completedQuestIds) continue
            if (progress.value(q.metric) >= q.target) {
                save.markQuestComplete(q.id)
                save.gems += q.reward
                awarded = true
            }
        }
        if (awarded) {
            metaGems = save.gems
            completedQuestIds = save.completedQuests
        }
    }

    // ---------------------------------------------------------------- combat

    fun startCombat() {
        val board = roster.filter { it.zone == Zone.BOARD }
        if (board.isEmpty()) return
        board.map { it.template.id }.distinct().forEach { save.addMastery(it) }
        isBossFight = AiArmies.isBossRound(round)
        val aiRound = (round + difficulty.aiRoundOffset).coerceAtLeast(1)
        val enemy = if (isBossFight) AiArmies.generateBoss(aiRound, rng) else AiArmies.generateNormal(aiRound, rng)
        val sim = CombatSimulator(board, enemy, rng, runMods.toCombatMods(), runMods.extraTrait)
        simulator = sim
        combatField = sim.snapshot()
        combatTexts = emptyList()
        if (isBossFight) sound.boss()
        phase = Phase.COMBAT
    }

    fun stepCombat(dt: Float) {
        val sim = simulator ?: return
        if (phase != Phase.COMBAT) return
        sim.step(dt.coerceAtMost(0.05f))
        combatField = sim.snapshot()
        combatTexts = sim.floatTexts.toList()
        if (sim.result != CombatSimulator.Result.ONGOING) finishCombat(sim)
    }

    private fun finishCombat(sim: CombatSimulator) {
        val won = sim.result == CombatSimulator.Result.PLAYER_WIN
        resultWon = won
        wonLast = won
        resultAllies = sim.snapshot().count { it.isPlayer && it.alive }
        resultEnemies = sim.snapshot().count { !it.isPlayer && it.alive }
        streak = when {
            won && streak >= 0 -> streak + 1
            won -> 1
            streak <= 0 -> streak - 1
            else -> -1
        }
        if (won) {
            roundsWonRun += 1
            if (isBossFight) bossDefeatedRun += 1
            dropItem(isBossFight)
            resultMessage = if (isBossFight) "Boss defeated! Round $round cleared." else "Victory! Round $round cleared."
            sound.win()
        } else {
            val survivors = sim.survivingEnemies()
            val damage = 4 + survivors.size + survivors.sumOf { it.star } + round / 4
            health -= damage
            resultMessage = "Defeat. You took $damage damage."
            sound.lose()
        }
        evaluateQuests()
        phase = Phase.RESULT
    }

    fun continueAfterResult() {
        simulator = null
        when {
            health <= 0 -> endRun(victory = false)
            round >= LAST_ROUND -> endRun(victory = true)
            else -> beginPlanning(firstRound = false)
        }
    }

    private fun endRun(victory: Boolean) {
        val base = round * 2 + roundsWonRun + bossDefeatedRun * 15 + if (victory) 50 else 0
        val reward = (base * difficulty.rewardMult).toInt()
        save.gems += reward
        save.accountXp += round * 5 + roundsWonRun * 2
        save.seasonXp += SeasonPass.xpForRun(round, roundsWonRun)
        save.totalRuns += 1
        save.totalWins += roundsWonRun
        save.bossesDefeated += bossDefeatedRun
        if (round > save.bestRound) save.bestRound = round
        lastRunReward = reward
        logRunHistory(victory)
        save.clearSavedRun()
        checkAchievements()
        refreshMeta()
        phase = if (victory) Phase.VICTORY else Phase.GAME_OVER
    }

    // ---------------------------------------------------------------- persistence (run)

    private fun logRunHistory(victory: Boolean) {
        try {
            val arr = JSONArray(save.runHistory)
            val entry = JSONObject()
                .put("day", today)
                .put("round", round)
                .put("win", victory)
                .put("diff", difficulty.ordinal)
            val capped = JSONArray()
            capped.put(entry)
            for (i in 0 until minOf(arr.length(), 9)) capped.put(arr.get(i))
            save.runHistory = capped.toString()
        } catch (_: Throwable) { /* ignore history errors */ }
    }

    private fun parseHistory(json: String): List<RunRecord> = try {
        val arr = JSONArray(json)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            RunRecord(o.optLong("day"), o.optInt("round"), o.optBoolean("win"), o.optInt("diff"))
        }
    } catch (_: Throwable) { emptyList() }

    private fun saveRunSnapshot() {
        try {
            val root = JSONObject()
                .put("gold", gold).put("level", level).put("xp", xp).put("health", health)
                .put("round", round).put("streak", streak).put("wonLast", wonLast)
                .put("freeRerolls", freeRerolls).put("shopLocked", shopLocked)
                .put("nextUid", nextUid).put("diff", difficulty.ordinal)
                .put("roundsWon", roundsWonRun).put("unitsBought", unitsBoughtRun)
                .put("bossDefeated", bossDefeatedRun).put("appliedGold", appliedStartGold)
                .put("augments", JSONArray(chosenAugments.map { it.id }))
                .put("boosts", JSONArray(activeBoosts.map { it.id }))
                .put("inventory", JSONArray(inventory.toList()))
            val rosterArr = JSONArray()
            for (u in roster) {
                rosterArr.put(
                    JSONObject()
                        .put("uid", u.uid).put("tpl", u.template.id).put("star", u.star)
                        .put("zone", u.zone.name).put("slot", u.slot).put("row", u.row).put("col", u.col)
                        .put("items", JSONArray(u.items))
                )
            }
            root.put("roster", rosterArr)
            save.savedRun = root.toString()
            canResume = true
        } catch (_: Throwable) { /* snapshot is best-effort */ }
    }

    fun resumeRun() {
        val json = save.savedRun ?: return
        try {
            val root = JSONObject(json)
            rng = Random(System.nanoTime())
            pool = ShopPool(rng)
            gold = root.getInt("gold"); level = root.getInt("level"); xp = root.getInt("xp")
            health = root.getInt("health"); round = root.getInt("round"); streak = root.getInt("streak")
            wonLast = root.getBoolean("wonLast"); freeRerolls = root.getInt("freeRerolls")
            shopLocked = root.getBoolean("shopLocked"); nextUid = root.getLong("nextUid")
            difficulty = Difficulty.fromOrdinal(root.getInt("diff"))
            roundsWonRun = root.getInt("roundsWon"); unitsBoughtRun = root.getInt("unitsBought")
            bossDefeatedRun = root.getInt("bossDefeated"); appliedStartGold = root.optInt("appliedGold")

            chosenAugments.clear()
            val aug = root.getJSONArray("augments")
            for (i in 0 until aug.length()) Augments.byId[aug.getString(i)]?.let { chosenAugments.add(it) }
            activeBoosts = (0 until root.getJSONArray("boosts").length())
                .mapNotNull { GemShop.byId[root.getJSONArray("boosts").getString(it)] }
            inventory.clear()
            val inv = root.getJSONArray("inventory")
            for (i in 0 until inv.length()) inventory.add(inv.getString(i))

            roster.clear()
            val rosterArr = root.getJSONArray("roster")
            for (i in 0 until rosterArr.length()) {
                val o = rosterArr.getJSONObject(i)
                val tpl = com.prodapt.tacticsarena.model.Champions.byId[o.getString("tpl")] ?: continue
                val itemsArr = o.getJSONArray("items")
                val items = (0 until itemsArr.length()).map { itemsArr.getString(it) }
                roster.add(
                    OwnedUnit(
                        uid = o.getLong("uid"), template = tpl, star = o.getInt("star"),
                        zone = Zone.valueOf(o.getString("zone")), slot = o.getInt("slot"),
                        row = o.getInt("row"), col = o.getInt("col"), items = items
                    )
                )
            }

            rebuildRunMods()
            rollShop(free = true)
            phase = Phase.PLANNING
        } catch (_: Throwable) {
            // Corrupt save — discard and stay on menu.
            save.clearSavedRun()
            canResume = false
        }
    }
}
