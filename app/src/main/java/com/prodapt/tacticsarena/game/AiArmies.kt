package com.prodapt.tacticsarena.game

import com.prodapt.tacticsarena.model.BOARD_COLS
import com.prodapt.tacticsarena.model.ChampionTemplate
import com.prodapt.tacticsarena.model.Champions
import kotlin.random.Random

/** A single enemy unit with a fixed slot in the enemy half of the combat grid. */
data class EnemyUnit(
    val template: ChampionTemplate,
    val star: Int,
    val combatRow: Int,  // 4..7  (4 = front line, facing the player)
    val col: Int,        // 0..BOARD_COLS-1
    val isBoss: Boolean = false
)

/**
 * Procedurally generates an opponent army that grows in size, star level and
 * champion rarity as the rounds advance, giving a steady single-player ramp.
 */
object AiArmies {

    /** Boss appears on these rounds; round 20 is the final boss. */
    val BOSS_ROUNDS = setOf(5, 10, 15, 20)

    fun isBossRound(round: Int): Boolean = round in BOSS_ROUNDS

    /** A single towering boss flanked by a few minions that scale with the round. */
    fun generateBoss(round: Int, rng: Random): List<EnemyUnit> {
        val bossTemplate = Champions.all.filter { it.cost == 5 }.random(rng)
        val units = ArrayList<EnemyUnit>()
        units.add(EnemyUnit(bossTemplate, star = 3, combatRow = 5, col = 3, isBoss = true))

        val minionCount = (round / 5 + 1).coerceAtMost(5)
        val maxCost = (round / 4).coerceIn(2, 4)
        var col = 0
        repeat(minionCount) {
            val tpl = Champions.all.filter { it.cost <= maxCost }.random(rng)
            val melee = tpl.range <= 1
            val c = if (col == 3) 0 else col   // keep boss column clear up front
            units.add(EnemyUnit(tpl, star = if (round >= 10) 2 else 1, combatRow = if (melee) 4 else 6, col = c % BOARD_COLS))
            col += if (col == 2) 2 else 1
        }
        return units
    }

    fun generate(round: Int, rng: Random): List<EnemyUnit> =
        if (isBossRound(round)) generateBoss(round, rng) else generateNormal(round, rng)

    /** Non-boss army of the given strength level (used directly for difficulty offsets). */
    fun generateNormal(round: Int, rng: Random): List<EnemyUnit> {
        val count = (1 + round).coerceIn(2, 9)
        val maxCost = when {
            round <= 2 -> 1
            round <= 4 -> 2
            round <= 6 -> 3
            round <= 8 -> 4
            else -> 5
        }
        val p2Star = ((round - 3) * 0.09).coerceIn(0.0, 0.75)
        val p3Star = ((round - 9) * 0.06).coerceIn(0.0, 0.4)

        val units = ArrayList<EnemyUnit>(count)
        val usedCols = HashSet<Int>()
        var meleeCol = 0
        var rangedCol = 0

        repeat(count) {
            val cost = pickCost(maxCost, rng)
            val template = Champions.all.filter { it.cost == cost }.random(rng)
            val star = when {
                rng.nextDouble() < p3Star -> 3
                rng.nextDouble() < p2Star -> 2
                else -> 1
            }
            // Front line for melee (row 4/5), back line for ranged (row 6/7).
            val melee = template.range <= 1
            val (row, col) = if (melee) {
                val c = meleeCol % BOARD_COLS
                val r = 4 + (meleeCol / BOARD_COLS).coerceAtMost(1)
                meleeCol++
                r to c
            } else {
                val c = rangedCol % BOARD_COLS
                val r = 6 + (rangedCol / BOARD_COLS).coerceAtMost(1)
                rangedCol++
                r to c
            }
            usedCols.add(col)
            units.add(EnemyUnit(template, star, row, col))
        }
        return units
    }

    private fun pickCost(maxCost: Int, rng: Random): Int {
        // Bias slightly toward the higher costs available this round.
        val weights = (1..maxCost).map { it }       // weight == cost value
        val total = weights.sum()
        var roll = rng.nextInt(total)
        for (c in 1..maxCost) {
            if (roll < c) return c
            roll -= c
        }
        return maxCost
    }
}
