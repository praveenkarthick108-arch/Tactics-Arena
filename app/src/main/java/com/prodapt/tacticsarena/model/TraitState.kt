package com.prodapt.tacticsarena.model

/** Live status of one trait given the current board. */
data class TraitStatus(
    val trait: Trait,
    val count: Int,
    val tier: Int
) {
    val active: Boolean get() = tier > 0

    /** The next breakpoint the player is working toward, or null if maxed. */
    val nextThreshold: Int?
        get() = trait.thresholds.firstOrNull { it > count }
}

object Traits {
    /**
     * Counts UNIQUE champions (by template id) on the board for each trait,
     * matching standard auto-battler rules: duplicates/upgrades don't double-count.
     */
    fun compute(boardUnits: List<OwnedUnit>): List<TraitStatus> {
        val uniqueTemplates = boardUnits.map { it.template }.distinctBy { it.id }
        val counts = HashMap<Trait, Int>()
        for (tpl in uniqueTemplates) {
            for (t in tpl.traits) counts[t] = (counts[t] ?: 0) + 1
        }
        return counts.entries
            .map { (trait, count) -> TraitStatus(trait, count, trait.activeTier(count)) }
            .sortedWith(compareByDescending<TraitStatus> { it.active }
                .thenByDescending { it.tier }
                .thenByDescending { it.count }
                .thenBy { it.trait.displayName })
    }

    /** Like [compute] but folds in bonus synergy counts (emblems / daily events). */
    fun computeWithBonus(boardUnits: List<OwnedUnit>, bonus: Map<Trait, Int>): List<TraitStatus> {
        val uniqueTemplates = boardUnits.map { it.template }.distinctBy { it.id }
        val counts = HashMap<Trait, Int>()
        for (tpl in uniqueTemplates) for (t in tpl.traits) counts[t] = (counts[t] ?: 0) + 1
        for ((t, n) in bonus) if (n != 0 && (counts.containsKey(t) || n > 0)) counts[t] = (counts[t] ?: 0) + n
        return counts.entries
            .map { (trait, count) -> TraitStatus(trait, count, trait.activeTier(count)) }
            .sortedWith(compareByDescending<TraitStatus> { it.active }
                .thenByDescending { it.tier }
                .thenByDescending { it.count }
                .thenBy { it.trait.displayName })
    }

    /** Convenience: map of trait -> active tier (0 if inactive). */
    fun activeTiers(boardUnits: List<OwnedUnit>): Map<Trait, Int> =
        compute(boardUnits).associate { it.trait to it.tier }

    /** Active tiers from board units plus bonus synergy counts (emblems/events). */
    fun activeTiersWithBonus(boardUnits: List<OwnedUnit>, bonus: Map<Trait, Int>): Map<Trait, Int> {
        val uniqueTemplates = boardUnits.map { it.template }.distinctBy { it.id }
        val counts = HashMap<Trait, Int>()
        for (tpl in uniqueTemplates) for (t in tpl.traits) counts[t] = (counts[t] ?: 0) + 1
        for ((t, n) in bonus) if (counts.containsKey(t) || n > 0) counts[t] = (counts[t] ?: 0) + n
        return counts.mapValues { (trait, count) -> trait.activeTier(count) }
    }

    /** Active tiers computed straight from a list of templates (e.g. AI armies). */
    fun activeTiersFromTemplates(templates: List<ChampionTemplate>): Map<Trait, Int> {
        val unique = templates.distinctBy { it.id }
        val counts = HashMap<Trait, Int>()
        for (tpl in unique) for (t in tpl.traits) counts[t] = (counts[t] ?: 0) + 1
        return counts.mapValues { (trait, count) -> trait.activeTier(count) }
    }
}
