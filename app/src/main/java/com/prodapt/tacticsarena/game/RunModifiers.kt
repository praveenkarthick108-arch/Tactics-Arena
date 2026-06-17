package com.prodapt.tacticsarena.game

import com.prodapt.tacticsarena.model.Trait
import kotlin.random.Random

/** Combat-only multipliers handed to the simulator for the player's units. */
data class CombatModifiers(
    val hpMult: Float = 1f,
    val adMult: Float = 1f,
    val apMult: Float = 1f,
    val asMult: Float = 1f,
    val omnivamp: Float = 0f,
    val startMana: Float = 0f,
    val meleeArmorBonus: Float = 0f
)

/**
 * Aggregates every active run-altering effect (chosen augments + the daily
 * event). Economy values are read directly; combat values are exported as
 * [CombatModifiers].
 */
class RunModifiers {
    // Economy
    var incomePerRound = 0
    var rerollCostDelta = 0
    var freeRerollsPerRound = 0
    var startGoldBonus = 0
    var startLevelBonus = 0
    var sellBonus = 0

    // Combat (player side)
    var hpMult = 1f
    var adMult = 1f
    var apMult = 1f
    var asMult = 1f
    var omnivamp = 0f
    var startMana = 0f
    var meleeArmorBonus = 0f

    /** Bonus synergy counts (emblem-style augments / events). */
    val extraTrait = HashMap<Trait, Int>()

    fun addTrait(t: Trait, n: Int) { extraTrait[t] = (extraTrait[t] ?: 0) + n }

    fun toCombatMods() = CombatModifiers(
        hpMult, adMult, apMult, asMult, omnivamp, startMana, meleeArmorBonus
    )
}

enum class AugRarity(val displayName: String, val color: Long) {
    SILVER("Silver", 0xFFB8C2D0),
    GOLD("Gold", 0xFFFFC94D),
    PRISMATIC("Prismatic", 0xFF7FE3FF)
}

/** A single run-altering choice. [apply] folds its effect into [RunModifiers]. */
data class Augment(
    val id: String,
    val name: String,
    val desc: String,
    val rarity: AugRarity,
    val apply: (RunModifiers) -> Unit
)

object Augments {

    /** Rounds at which the player is offered an augment choice. */
    val OFFER_ROUNDS = setOf(2, 5, 9)

    fun tierForRound(round: Int): AugRarity? = when (round) {
        2 -> AugRarity.SILVER
        5 -> AugRarity.GOLD
        9 -> AugRarity.PRISMATIC
        else -> null
    }

    private val silver = listOf(
        Augment("pumped", "Pumped Up", "Your units gain +12% Health.", AugRarity.SILVER) { it.hpMult *= 1.12f },
        Augment("sharp", "Sharpened Blades", "Your units gain +12% Attack Damage.", AugRarity.SILVER) { it.adMult *= 1.12f },
        Augment("study", "Arcane Study", "Your units gain +18% Ability Power.", AugRarity.SILVER) { it.apMult *= 1.18f },
        Augment("feather", "Featherweight", "Your units gain +12% Attack Speed.", AugRarity.SILVER) { it.asMult *= 1.12f },
        Augment("thrifty", "Thrifty", "Rerolls cost 1 less gold.", AugRarity.SILVER) { it.rerollCostDelta -= 1 },
        Augment("nestegg", "Nest Egg", "Earn +2 gold every round.", AugRarity.SILVER) { it.incomePerRound += 2 }
    )

    private val gold = listOf(
        Augment("vamp", "Vampiric Rite", "Your units heal for 15% of damage dealt.", AugRarity.GOLD) { it.omnivamp += 0.15f },
        Augment("trance", "Battle Trance", "Your units gain +25% Attack Speed.", AugRarity.GOLD) { it.asMult *= 1.25f },
        Augment("phalanx", "Iron Phalanx", "Melee units gain +25% damage reduction.", AugRarity.GOLD) { it.meleeArmorBonus += 0.25f },
        Augment("manaspring", "Mana Spring", "Your units start combat with +25 mana.", AugRarity.GOLD) { it.startMana += 25f },
        Augment("windfall", "Windfall", "Gain 12 gold right now.", AugRarity.GOLD) { it.startGoldBonus += 12 },
        Augment("freerolls", "Free Rerolls", "Get 2 free rerolls each round.", AugRarity.GOLD) { it.freeRerollsPerRound += 2 }
    )

    private val prismatic = listOf(
        Augment("titan", "Titan's Might", "Units gain +25% Health and +15% Attack Damage.", AugRarity.PRISMATIC) { it.hpMult *= 1.25f; it.adMult *= 1.15f },
        Augment("archmage", "Archmage", "Your units gain +40% Ability Power.", AugRarity.PRISMATIC) { it.apMult *= 1.40f },
        Augment("mercenary", "Mercenary", "Earn +4 gold per round and +1 gold per sell.", AugRarity.PRISMATIC) { it.incomePerRound += 4; it.sellBonus += 1 },
        Augment("emb_mage", "Mage Emblem", "+1 to your Mage synergy count.", AugRarity.PRISMATIC) { it.addTrait(Trait.MAGE, 1) },
        Augment("emb_war", "Warrior Emblem", "+1 to your Warrior synergy count.", AugRarity.PRISMATIC) { it.addTrait(Trait.WARRIOR, 1) },
        Augment("emb_assassin", "Assassin Emblem", "+1 to your Assassin synergy count.", AugRarity.PRISMATIC) { it.addTrait(Trait.ASSASSIN, 1) }
    )

    val byId: Map<String, Augment> = (silver + gold + prismatic).associateBy { it.id }

    private fun poolFor(rarity: AugRarity) = when (rarity) {
        AugRarity.SILVER -> silver
        AugRarity.GOLD -> gold
        AugRarity.PRISMATIC -> prismatic
    }

    /** Offer 3 distinct augments of the given rarity, excluding already-owned ids. */
    fun offer(rarity: AugRarity, rng: Random, excludeIds: Set<String>): List<Augment> {
        val candidates = poolFor(rarity).filter { it.id !in excludeIds }
        return candidates.shuffled(rng).take(3)
    }
}
