package com.prodapt.tacticsarena.model

/** Flat stat package an item grants to the unit holding it. */
data class ItemStat(
    val addAd: Float = 0f,
    val addAp: Float = 0f,
    val addHp: Float = 0f,
    val asMult: Float = 1f,
    val dmgReduction: Float = 0f,
    val omnivamp: Float = 0f,
    val startMana: Float = 0f
)

/** An equippable item. Units can hold up to [Items.MAX_PER_UNIT]. */
data class Item(
    val id: String,
    val name: String,
    val icon: String,
    val desc: String,
    val stat: ItemStat,
    val isComponent: Boolean = false
)

object Items {
    const val MAX_PER_UNIT = 3

    val all: List<Item> = listOf(
        Item("blade", "Warblade", "⚔️", "+25 Attack Damage", ItemStat(addAd = 25f)),
        Item("grimoire", "Grimoire", "📖", "+40 Ability Power", ItemStat(addAp = 40f)),
        Item("vest", "Plate Vest", "🦺", "+200 HP, +12% damage reduction", ItemStat(addHp = 200f, dmgReduction = 0.12f)),
        Item("bow", "Swiftbow", "🏹", "+25% Attack Speed", ItemStat(asMult = 1.25f)),
        Item("chalice", "Bloodchalice", "🍷", "+120 HP, +18% omnivamp", ItemStat(addHp = 120f, omnivamp = 0.18f)),
        Item("scepter", "Mana Scepter", "🔱", "+25 AP, +30 starting mana", ItemStat(addAp = 25f, startMana = 30f)),
        Item("gauntlet", "Titan Gauntlet", "🥊", "+18 AD, +150 HP, +10% AS", ItemStat(addAd = 18f, addHp = 150f, asMult = 1.10f)),
        Item("crown", "Sun Crown", "👑", "+220 HP, +20 AD, +20 AP", ItemStat(addHp = 220f, addAd = 20f, addAp = 20f)),

        // ---------- Components (drop in combat, combine into full items) ----------
        Item("comp_sword", "Sword", "🗡️", "+12 AD", ItemStat(addAd = 12f), isComponent = true),
        Item("comp_rod", "Rod", "📕", "+20 AP", ItemStat(addAp = 20f), isComponent = true),
        Item("comp_belt", "Belt", "🧶", "+120 HP", ItemStat(addHp = 120f), isComponent = true),

        // ---------- Combined items (made from two components) ----------
        Item("deathblade", "Deathblade", "⚔️", "+30 Attack Damage", ItemStat(addAd = 30f)),
        Item("archstaff", "Archmage Staff", "📗", "+55 Ability Power", ItemStat(addAp = 55f)),
        Item("warmog", "Warmog Plate", "🛡️", "+420 HP", ItemStat(addHp = 420f)),
        Item("gunblade", "Hextech Gunblade", "🔫", "+16 AD, +26 AP, +12% omnivamp", ItemStat(addAd = 16f, addAp = 26f, omnivamp = 0.12f)),
        Item("titans", "Titan's Resolve", "🪓", "+20 AD, +220 HP", ItemStat(addAd = 20f, addHp = 220f)),
        Item("visage", "Spirit Visage", "💠", "+28 AP, +200 HP, +10% omnivamp", ItemStat(addAp = 28f, addHp = 200f, omnivamp = 0.10f))
    )

    val byId: Map<String, Item> = all.associateBy { it.id }

    /** The droppable components. */
    val components: List<Item> = all.filter { it.isComponent }

    /** Recipes: an unordered pair of component ids → the full item they create. */
    private val recipes: Map<Set<String>, String> = mapOf(
        setOf("comp_sword") to "deathblade",        // two swords (single-element set = same component)
        setOf("comp_rod") to "archstaff",
        setOf("comp_belt") to "warmog",
        setOf("comp_sword", "comp_rod") to "gunblade",
        setOf("comp_sword", "comp_belt") to "titans",
        setOf("comp_rod", "comp_belt") to "visage"
    )

    /** Returns the full item id created by combining two components, or null. */
    fun combine(a: String, b: String): String? {
        if (byId[a]?.isComponent != true || byId[b]?.isComponent != true) return null
        return recipes[setOf(a, b)]
    }

    /** Sums every item's stats (attack-speed is multiplicative). */
    fun aggregate(ids: List<String>): ItemStat {
        var ad = 0f; var ap = 0f; var hp = 0f; var asM = 1f
        var dr = 0f; var omni = 0f; var mana = 0f
        for (id in ids) {
            val s = byId[id]?.stat ?: continue
            ad += s.addAd; ap += s.addAp; hp += s.addHp
            asM *= s.asMult; dr += s.dmgReduction; omni += s.omnivamp; mana += s.startMana
        }
        return ItemStat(ad, ap, hp, asM, dr, omni, mana)
    }
}
