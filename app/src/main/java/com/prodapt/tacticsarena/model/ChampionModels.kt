package com.prodapt.tacticsarena.model

/**
 * Maps a champion to its 3D model file. Every champion shares the model of its
 * CLASS trait, so only 5 files are ever needed (warrior/mage/ranger/assassin/guardian).
 * Files live in `assets/models/<class>.glb` — see that folder's README.
 */
object ChampionModels {

    /** e.g. "warrior" for a champion whose class trait is WARRIOR. */
    fun classKey(template: ChampionTemplate): String? =
        template.traits.firstOrNull { !it.isOrigin }?.name?.lowercase()

    /** Asset-relative path, e.g. "models/warrior.glb", or null if no class trait. */
    fun modelAsset(template: ChampionTemplate): String? =
        classKey(template)?.let { "models/$it.glb" }

    /** The 5 class model filenames the game looks for. */
    val expectedFiles: List<String> = listOf(
        "warrior.glb", "mage.glb", "ranger.glb", "assassin.glb", "guardian.glb"
    )
}
