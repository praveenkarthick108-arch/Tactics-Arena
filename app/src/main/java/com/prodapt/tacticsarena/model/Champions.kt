package com.prodapt.tacticsarena.model

/**
 * Traits are the "synergies" of the auto-battler. Each champion has an Origin
 * and a Class. When you field enough unique champions sharing a trait, the
 * whole trait activates a bonus tier.
 */
enum class Trait(val displayName: String, val isOrigin: Boolean, val thresholds: List<Int>) {
    // Origins
    HUMAN("Human", true, listOf(2, 4)),
    BEAST("Beast", true, listOf(2, 4)),
    UNDEAD("Undead", true, listOf(2, 4)),
    ELEMENTAL("Elemental", true, listOf(2, 3)),
    DRAGON("Dragon", true, listOf(2)),

    // Classes
    WARRIOR("Warrior", false, listOf(2, 4)),
    MAGE("Mage", false, listOf(2, 4)),
    RANGER("Ranger", false, listOf(2, 4)),
    ASSASSIN("Assassin", false, listOf(2, 4)),
    GUARDIAN("Guardian", false, listOf(2, 3));

    /** Returns the active tier index (0 = inactive, 1 = first threshold, ...). */
    fun activeTier(count: Int): Int {
        var tier = 0
        for ((i, t) in thresholds.withIndex()) if (count >= t) tier = i + 1
        return tier
    }

    /** Short human-readable description of what each tier grants. */
    fun tierDescription(): String = when (this) {
        WARRIOR -> "Warriors gain Armor & Attack Damage (2/4)"
        MAGE -> "Mages gain Ability Power (2/4)"
        RANGER -> "Rangers gain Attack Speed (2/4)"
        ASSASSIN -> "Assassins leap to the backline and gain Attack Damage (2/4)"
        GUARDIAN -> "Guardians start with a Shield (2/3)"
        HUMAN -> "Humans gain Attack Damage & Ability Power (2/4)"
        BEAST -> "Beasts gain bonus Health (2/4)"
        UNDEAD -> "Undead heal from damage dealt (2/4)"
        ELEMENTAL -> "Elementals gain Health & Ability Power (2/3)"
        DRAGON -> "Dragons gain massive Health & Ability Power (2)"
    }
}

enum class AbilityType {
    NUKE,         // burst single highest-priority target
    AOE,          // damage all nearby enemies
    HEAL_SHIELD,  // heal self + temporary shield
    RAGE,         // self attack-speed buff
    CHAIN         // strike the lowest-health enemy
}

/**
 * Immutable definition of a champion. Runtime combat values are derived from
 * this in [Combatant], scaled by star level and active traits.
 */
data class ChampionTemplate(
    val id: String,
    val name: String,
    val cost: Int,                 // 1..5
    val traits: List<Trait>,
    val baseHp: Float,
    val baseAd: Float,             // attack damage per hit at 1-star
    val attackSpeed: Float,        // attacks per second
    val range: Int,                // 1 = melee, >1 = ranged (board cells)
    val maxMana: Float,
    val startMana: Float,
    val ability: AbilityType,
    val abilityPower: Float,       // base ability scaling at 1-star
    val abilityName: String,
    val color: Long                // 0xFFRRGGBB token color
)

object Champions {

    val all: List<ChampionTemplate> = listOf(
        // ---------- Cost 1 ----------
        ChampionTemplate(
            "kael", "Kael", 1, listOf(Trait.HUMAN, Trait.MAGE),
            baseHp = 550f, baseAd = 35f, attackSpeed = 0.65f, range = 3,
            maxMana = 60f, startMana = 0f, ability = AbilityType.NUKE,
            abilityPower = 180f, abilityName = "Arcane Bolt", color = 0xFF5B8DEF
        ),
        ChampionTemplate(
            "bramble", "Bramble", 1, listOf(Trait.BEAST, Trait.WARRIOR),
            baseHp = 700f, baseAd = 45f, attackSpeed = 0.6f, range = 1,
            maxMana = 80f, startMana = 10f, ability = AbilityType.RAGE,
            abilityPower = 0f, abilityName = "Frenzy", color = 0xFF6FBF73
        ),
        ChampionTemplate(
            "vex", "Vex", 1, listOf(Trait.UNDEAD, Trait.ASSASSIN),
            baseHp = 520f, baseAd = 50f, attackSpeed = 0.7f, range = 1,
            maxMana = 50f, startMana = 0f, ability = AbilityType.NUKE,
            abilityPower = 150f, abilityName = "Shadow Strike", color = 0xFF9B6FE0
        ),

        // ---------- Cost 2 ----------
        ChampionTemplate(
            "sera", "Sera", 2, listOf(Trait.ELEMENTAL, Trait.MAGE),
            baseHp = 600f, baseAd = 38f, attackSpeed = 0.65f, range = 3,
            maxMana = 70f, startMana = 10f, ability = AbilityType.AOE,
            abilityPower = 200f, abilityName = "Flame Wave", color = 0xFFE0703A
        ),
        ChampionTemplate(
            "torin", "Torin", 2, listOf(Trait.HUMAN, Trait.GUARDIAN),
            baseHp = 850f, baseAd = 42f, attackSpeed = 0.55f, range = 1,
            maxMana = 90f, startMana = 20f, ability = AbilityType.HEAL_SHIELD,
            abilityPower = 250f, abilityName = "Bulwark", color = 0xFFC9A24B
        ),
        ChampionTemplate(
            "lyra", "Lyra", 2, listOf(Trait.BEAST, Trait.RANGER),
            baseHp = 580f, baseAd = 48f, attackSpeed = 0.8f, range = 3,
            maxMana = 60f, startMana = 0f, ability = AbilityType.CHAIN,
            abilityPower = 170f, abilityName = "Piercing Shot", color = 0xFF4FBFA8
        ),

        // ---------- Cost 3 ----------
        ChampionTemplate(
            "drake", "Drake", 3, listOf(Trait.DRAGON, Trait.WARRIOR),
            baseHp = 950f, baseAd = 60f, attackSpeed = 0.6f, range = 1,
            maxMana = 80f, startMana = 15f, ability = AbilityType.AOE,
            abilityPower = 260f, abilityName = "Dragon Roar", color = 0xFFE05A5A
        ),
        ChampionTemplate(
            "morta", "Morta", 3, listOf(Trait.UNDEAD, Trait.MAGE),
            baseHp = 680f, baseAd = 40f, attackSpeed = 0.7f, range = 3,
            maxMana = 75f, startMana = 10f, ability = AbilityType.NUKE,
            abilityPower = 340f, abilityName = "Soul Drain", color = 0xFF7E57C2
        ),
        ChampionTemplate(
            "finn", "Finn", 3, listOf(Trait.HUMAN, Trait.RANGER),
            baseHp = 700f, baseAd = 58f, attackSpeed = 0.85f, range = 4,
            maxMana = 65f, startMana = 0f, ability = AbilityType.RAGE,
            abilityPower = 0f, abilityName = "Rapid Fire", color = 0xFF3FA7D6
        ),

        // ---------- Cost 4 ----------
        ChampionTemplate(
            "onyx", "Onyx", 4, listOf(Trait.DRAGON, Trait.GUARDIAN),
            baseHp = 1200f, baseAd = 65f, attackSpeed = 0.55f, range = 1,
            maxMana = 100f, startMana = 30f, ability = AbilityType.HEAL_SHIELD,
            abilityPower = 420f, abilityName = "Aegis Scales", color = 0xFF455A9E
        ),
        ChampionTemplate(
            "shade", "Shade", 4, listOf(Trait.UNDEAD, Trait.ASSASSIN),
            baseHp = 820f, baseAd = 80f, attackSpeed = 0.85f, range = 1,
            maxMana = 60f, startMana = 0f, ability = AbilityType.NUKE,
            abilityPower = 380f, abilityName = "Death Mark", color = 0xFF8E24AA
        ),
        ChampionTemplate(
            "ignis", "Ignis", 4, listOf(Trait.ELEMENTAL, Trait.WARRIOR),
            baseHp = 1050f, baseAd = 70f, attackSpeed = 0.6f, range = 1,
            maxMana = 85f, startMana = 15f, ability = AbilityType.AOE,
            abilityPower = 400f, abilityName = "Eruption", color = 0xFFEF6C2B
        ),

        // ---------- Cost 5 ----------
        ChampionTemplate(
            "aurelia", "Aurelia", 5, listOf(Trait.HUMAN, Trait.MAGE),
            baseHp = 900f, baseAd = 55f, attackSpeed = 0.7f, range = 3,
            maxMana = 90f, startMana = 20f, ability = AbilityType.AOE,
            abilityPower = 560f, abilityName = "Starfall", color = 0xFFFFC94D
        ),
        ChampionTemplate(
            "vorath", "Vorath", 5, listOf(Trait.DRAGON, Trait.ASSASSIN),
            baseHp = 1100f, baseAd = 95f, attackSpeed = 0.8f, range = 1,
            maxMana = 70f, startMana = 10f, ability = AbilityType.NUKE,
            abilityPower = 600f, abilityName = "Dragonfang", color = 0xFFD81B60
        ),

        // ---------- Expansion champions ----------
        ChampionTemplate(
            "pyra", "Pyra", 1, listOf(Trait.ELEMENTAL, Trait.MAGE),
            baseHp = 560f, baseAd = 34f, attackSpeed = 0.65f, range = 3,
            maxMana = 65f, startMana = 10f, ability = AbilityType.NUKE,
            abilityPower = 175f, abilityName = "Cinder", color = 0xFFFF7043
        ),
        ChampionTemplate(
            "grok", "Grok", 1, listOf(Trait.BEAST, Trait.GUARDIAN),
            baseHp = 760f, baseAd = 42f, attackSpeed = 0.55f, range = 1,
            maxMana = 90f, startMana = 15f, ability = AbilityType.HEAL_SHIELD,
            abilityPower = 200f, abilityName = "Stoneskin", color = 0xFF7D9B5A
        ),
        ChampionTemplate(
            "nyx", "Nyx", 2, listOf(Trait.UNDEAD, Trait.RANGER),
            baseHp = 560f, baseAd = 46f, attackSpeed = 0.8f, range = 3,
            maxMana = 60f, startMana = 0f, ability = AbilityType.CHAIN,
            abilityPower = 165f, abilityName = "Hex Bolt", color = 0xFF6A4FB0
        ),
        ChampionTemplate(
            "borin", "Borin", 2, listOf(Trait.HUMAN, Trait.WARRIOR),
            baseHp = 820f, baseAd = 50f, attackSpeed = 0.6f, range = 1,
            maxMana = 80f, startMana = 10f, ability = AbilityType.RAGE,
            abilityPower = 0f, abilityName = "War Cry", color = 0xFFB08D57
        ),
        ChampionTemplate(
            "sylph", "Sylph", 3, listOf(Trait.ELEMENTAL, Trait.RANGER),
            baseHp = 680f, baseAd = 55f, attackSpeed = 0.85f, range = 4,
            maxMana = 70f, startMana = 5f, ability = AbilityType.AOE,
            abilityPower = 250f, abilityName = "Gale Volley", color = 0xFF26C6DA
        ),
        ChampionTemplate(
            "kruul", "Kruul", 3, listOf(Trait.BEAST, Trait.ASSASSIN),
            baseHp = 720f, baseAd = 62f, attackSpeed = 0.75f, range = 1,
            maxMana = 55f, startMana = 0f, ability = AbilityType.NUKE,
            abilityPower = 240f, abilityName = "Maul", color = 0xFF558B2F
        )
    )

    val byId: Map<String, ChampionTemplate> = all.associateBy { it.id }

    /** How many copies of each champion exist in the shared shop pool, by cost. */
    val poolSizeByCost: Map<Int, Int> = mapOf(1 to 22, 2 to 18, 3 to 14, 4 to 10, 5 to 6)

    /** Color used for a champion's cost tier (border/price color). */
    fun costColor(cost: Int): Long = when (cost) {
        1 -> 0xFF9AA4B2 // grey
        2 -> 0xFF4CAF50 // green
        3 -> 0xFF2196F3 // blue
        4 -> 0xFF9C27B0 // purple
        5 -> 0xFFFFC107 // gold
        else -> 0xFFFFFFFF
    }
}
