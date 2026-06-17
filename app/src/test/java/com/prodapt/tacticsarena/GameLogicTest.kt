package com.prodapt.tacticsarena

import com.prodapt.tacticsarena.game.GameConfig
import com.prodapt.tacticsarena.model.Champions
import com.prodapt.tacticsarena.model.Items
import com.prodapt.tacticsarena.model.OwnedUnit
import com.prodapt.tacticsarena.model.Trait
import com.prodapt.tacticsarena.model.Traits
import com.prodapt.tacticsarena.model.Zone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameLogicTest {

    // ---- Economy ----

    @Test
    fun shopOdds_sumTo100_forEveryPlayableLevel() {
        for (level in 2..GameConfig.MAX_LEVEL) {
            assertEquals("level $level odds should sum to 100", 100, GameConfig.shopOdds(level).sum())
        }
    }

    @Test
    fun roundIncome_includesBaseInterestAndWin() {
        // 30 gold -> 3 interest, no streak, won -> base 5 + 3 + 1 = 9
        assertEquals(9, GameConfig.roundIncome(gold = 30, absStreak = 0, wonLastFight = true))
    }

    @Test
    fun interest_isCappedAtMax() {
        // 100 gold would be 10 interest but cap is 5 -> 5 + 5 = 10, no win/streak
        assertEquals(GameConfig.BASE_INCOME + GameConfig.MAX_INTEREST,
            GameConfig.roundIncome(gold = 100, absStreak = 0, wonLastFight = false))
    }

    @Test
    fun streakBonus_scalesWithStreakLength() {
        assertEquals(0, GameConfig.streakBonus(1))
        assertEquals(1, GameConfig.streakBonus(2))
        assertEquals(2, GameConfig.streakBonus(3))
        assertEquals(3, GameConfig.streakBonus(5))
    }

    // ---- Champions ----

    @Test
    fun everyChampion_hasValidCostAndTraits() {
        for (c in Champions.all) {
            assertTrue("${c.id} cost in 1..5", c.cost in 1..5)
            assertTrue("${c.id} has traits", c.traits.isNotEmpty())
        }
    }

    @Test
    fun championIds_areUnique() {
        assertEquals(Champions.all.size, Champions.all.map { it.id }.distinct().size)
    }

    // ---- Traits ----

    @Test
    fun traitTier_activatesAtThresholds() {
        // Mage thresholds are 2 and 4.
        assertEquals(0, Trait.MAGE.activeTier(1))
        assertEquals(1, Trait.MAGE.activeTier(2))
        assertEquals(1, Trait.MAGE.activeTier(3))
        assertEquals(2, Trait.MAGE.activeTier(4))
    }

    @Test
    fun traitCount_countsUniqueChampionsNotDuplicates() {
        val kael = Champions.byId.getValue("kael")
        val units = listOf(
            OwnedUnit(1L, kael, star = 1, zone = Zone.BOARD),
            OwnedUnit(2L, kael, star = 2, zone = Zone.BOARD) // same champ, must not double-count
        )
        val mage = Traits.compute(units).firstOrNull { it.trait == Trait.MAGE }
        assertNotNull(mage)
        assertEquals(1, mage!!.count)
    }

    // ---- Items ----

    @Test
    fun itemAggregate_sumsFlatAndMultipliesAttackSpeed() {
        val agg = Items.aggregate(listOf("blade", "bow")) // +25 AD, +25% AS
        assertEquals(25f, agg.addAd, 0.001f)
        assertEquals(1.25f, agg.asMult, 0.001f)
    }

    @Test
    fun combine_twoComponents_producesExpectedItem() {
        assertEquals("gunblade", Items.combine("comp_sword", "comp_rod"))
        assertEquals("deathblade", Items.combine("comp_sword", "comp_sword"))
        assertNull("full items don't combine", Items.combine("blade", "bow"))
    }
}
