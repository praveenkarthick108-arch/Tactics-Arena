package com.prodapt.tacticsarena.game

import com.prodapt.tacticsarena.model.ChampionTemplate
import com.prodapt.tacticsarena.model.Champions
import kotlin.random.Random

/**
 * The shared champion pool. Copies are finite and removed when bought, returned
 * when sold — so contesting a champion with the AI makes it rarer, just like a
 * real auto-battler.
 */
class ShopPool(private val rng: Random) {

    private val remaining: MutableMap<String, Int> = HashMap()

    init {
        for (tpl in Champions.all) {
            remaining[tpl.id] = Champions.poolSizeByCost[tpl.cost] ?: 10
        }
    }

    fun remainingOf(id: String): Int = remaining[id] ?: 0

    /** Remove [count] base copies (used by AI armies and player purchases). */
    fun take(id: String, count: Int = 1) {
        val current = remaining[id] ?: 0
        remaining[id] = (current - count).coerceAtLeast(0)
    }

    /** Return [count] base copies to the pool (selling). */
    fun giveBack(id: String, count: Int = 1) {
        remaining[id] = (remaining[id] ?: 0) + count
    }

    /** Roll a fresh row of shop offerings for the given player level. */
    fun roll(level: Int): List<ChampionTemplate> {
        val odds = GameConfig.shopOdds(level)
        return (0 until GameConfig.SHOP_SLOTS).mapNotNull { pickOne(odds) }
    }

    private fun pickOne(odds: IntArray): ChampionTemplate? {
        // Choose a cost tier by the level odds, then a champion of that cost
        // weighted by how many copies remain in the pool.
        val total = odds.sum()
        if (total <= 0) return null
        var roll = rng.nextInt(total)
        var cost = 1
        for (i in odds.indices) {
            if (roll < odds[i]) { cost = i + 1; break }
            roll -= odds[i]
        }
        val candidates = Champions.all.filter { it.cost == cost && remainingOf(it.id) > 0 }
        if (candidates.isEmpty()) return Champions.all.filter { it.cost == cost }.randomOrNull(rng)
        val weights = candidates.map { remainingOf(it.id) }
        val wTotal = weights.sum()
        var pick = rng.nextInt(wTotal)
        for (i in candidates.indices) {
            if (pick < weights[i]) return candidates[i]
            pick -= weights[i]
        }
        return candidates.last()
    }
}
