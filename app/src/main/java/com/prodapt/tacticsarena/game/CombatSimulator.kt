package com.prodapt.tacticsarena.game

import com.prodapt.tacticsarena.model.AbilityType
import com.prodapt.tacticsarena.model.BOARD_COLS
import com.prodapt.tacticsarena.model.ChampionTemplate
import com.prodapt.tacticsarena.model.ItemStat
import com.prodapt.tacticsarena.model.Items
import com.prodapt.tacticsarena.model.OwnedUnit
import com.prodapt.tacticsarena.model.Trait
import com.prodapt.tacticsarena.model.Traits
import kotlin.math.sqrt
import kotlin.random.Random

/** Float-friendly 2D length (kotlin.math.hypot is Double-only). */
private fun len2d(dx: Float, dy: Float): Float {
    val x = dx.toDouble(); val y = dy.toDouble()
    return sqrt(x * x + y * y).toFloat()
}

/** Immutable per-frame view of a combatant, consumed by the UI renderer. */
data class CombatantSnapshot(
    val uid: Long,
    val name: String,
    val color: Long,
    val star: Int,
    val isPlayer: Boolean,
    val x: Float,           // column 0..BOARD_COLS-1
    val y: Float,           // row 0 (player back) .. 7 (enemy back)
    val hpFrac: Float,
    val manaFrac: Float,
    val shield: Boolean,
    val alive: Boolean,
    val casting: Boolean,
    val isBoss: Boolean = false
)

/** A floating combat-text event (damage / heal) for visual feedback. */
data class FloatText(
    val id: Long,
    val x: Float,
    val y: Float,
    val text: String,
    val color: Long,
    var age: Float = 0f
)

class CombatSimulator(
    playerUnits: List<OwnedUnit>,
    enemyUnits: List<EnemyUnit>,
    private val rng: Random,
    playerMods: CombatModifiers = CombatModifiers(),
    playerExtraTrait: Map<Trait, Int> = emptyMap()
) {
    enum class Result { ONGOING, PLAYER_WIN, ENEMY_WIN }

    var result: Result = Result.ONGOING
        private set
    var elapsed: Float = 0f
        private set

    private var nextTextId = 0L
    val floatTexts = ArrayList<FloatText>()

    private val combatants: MutableList<Combatant>

    init {
        val playerTiers = Traits.activeTiersWithBonus(playerUnits, playerExtraTrait)
        val enemyTiers = Traits.activeTiersFromTemplates(enemyUnits.map { it.template })

        val list = ArrayList<Combatant>()
        for (u in playerUnits) {
            list.add(
                Combatant(
                    uid = u.uid,
                    template = u.template,
                    star = u.star,
                    isPlayer = true,
                    x = u.col.toFloat(),
                    y = (3 - u.row).toFloat(),     // player board row 0 (front) -> y=3
                    tiers = playerTiers,
                    mods = playerMods,
                    itemBonus = Items.aggregate(u.items)
                )
            )
        }
        var enemyUid = -1L
        for (e in enemyUnits) {
            list.add(
                Combatant(
                    uid = enemyUid--,
                    template = e.template,
                    star = e.star,
                    isPlayer = false,
                    x = e.col.toFloat(),
                    y = e.combatRow.toFloat(),
                    tiers = enemyTiers,
                    isBoss = e.isBoss
                )
            )
        }
        combatants = list
        applyAssassinLeaps()
    }

    /** Assassins jump toward the enemy backline at the start of combat. */
    private fun applyAssassinLeaps() {
        for (c in combatants) {
            if (!c.isAssassin) continue
            val enemies = combatants.filter { it.isPlayer != c.isPlayer && it.alive }
            val backline = enemies.maxByOrNull { if (c.isPlayer) it.y else -it.y } ?: continue
            // Land just in front of the chosen backline target.
            c.x = (backline.x + (if (rng.nextBoolean()) 0.6f else -0.6f)).coerceIn(0f, (BOARD_COLS - 1).toFloat())
            c.y = backline.y + (if (c.isPlayer) -0.7f else 0.7f)
        }
    }

    fun snapshot(): List<CombatantSnapshot> = combatants.map {
        CombatantSnapshot(
            uid = it.uid, name = it.template.name, color = it.template.color,
            star = it.star, isPlayer = it.isPlayer, x = it.x, y = it.y,
            hpFrac = (it.hp / it.maxHp).coerceIn(0f, 1f),
            manaFrac = (it.mana / it.maxMana).coerceIn(0f, 1f),
            shield = it.shield > 0f, alive = it.alive, casting = it.castFlash > 0f,
            isBoss = it.isBoss
        )
    }

    /** Counts surviving units on the winning side (used for player damage). */
    fun survivingEnemies(): List<Combatant> = combatants.filter { !it.isPlayer && it.alive }

    fun step(dt: Float) {
        if (result != Result.ONGOING) return
        elapsed += dt

        // Sudden death: ramp true damage so no fight stalls forever.
        val suddenDeath = if (elapsed > 18f) (elapsed - 18f) * 8f else 0f

        for (c in combatants) {
            if (!c.alive) continue
            if (c.castFlash > 0f) c.castFlash -= dt
            if (c.attackCooldown > 0f) c.attackCooldown -= dt
            if (c.rageTimer > 0f) c.rageTimer -= dt
            if (suddenDeath > 0f) c.dealRaw(suddenDeath * dt)

            if (!c.alive) continue

            // Acquire / validate target.
            if (c.target == null || c.target?.alive != true) {
                c.target = nearestEnemy(c)
            }
            val target = c.target ?: continue

            val dist = distance(c, target)
            val effRange = c.range + 0.15f
            if (dist <= effRange) {
                // In range — attack on cooldown.
                if (c.attackCooldown <= 0f) {
                    performAttack(c, target)
                    c.attackCooldown = 1f / c.effectiveAttackSpeed()
                }
            } else {
                // Move toward the target.
                val speed = MOVE_SPEED * dt
                val dx = target.x - c.x
                val dy = target.y - c.y
                val len = len2d(dx, dy).coerceAtLeast(0.0001f)
                c.x += dx / len * speed
                c.y += dy / len * speed
            }

            // Cast when full.
            if (c.mana >= c.maxMana) {
                castAbility(c)
                c.mana = 0f
                c.castFlash = 0.35f
            }
        }

        // Age & cull floating texts.
        val it = floatTexts.iterator()
        while (it.hasNext()) {
            val t = it.next(); t.age += dt
            if (t.age > 0.9f) it.remove()
        }

        evaluateResult()
    }

    private fun performAttack(attacker: Combatant, target: Combatant) {
        val physical = attacker.ad
        val trueDmg = physical * attacker.trueDamageFrac
        val dealt = target.takeDamage(physical - trueDmg, trueDmg)
        spawnText(target, "-${dealt.toInt()}", 0xFFFFFFFF)
        attacker.gainMana(10f)
        target.gainMana(6f)
        if (attacker.omnivamp > 0f) attacker.heal(dealt * attacker.omnivamp)
        attacker.target = if (target.alive) target else null
    }

    private fun castAbility(c: Combatant) {
        val power = c.abilityPower
        when (c.template.ability) {
            AbilityType.NUKE -> {
                val t = c.target?.takeIf { it.alive } ?: nearestEnemy(c) ?: return
                val dealt = t.takeDamage(0f, power) // magic = true-ish (ignores armor)
                spawnText(t, "-${dealt.toInt()}", c.template.color)
                if (c.omnivamp > 0f) c.heal(dealt * c.omnivamp)
            }
            AbilityType.AOE -> {
                val center = c.target ?: c
                val enemies = combatants.filter { it.isPlayer != c.isPlayer && it.alive }
                for (e in enemies) {
                    if (distance(center, e) <= 2.4f) {
                        val dealt = e.takeDamage(0f, power * 0.7f)
                        spawnText(e, "-${dealt.toInt()}", c.template.color)
                    }
                }
            }
            AbilityType.HEAL_SHIELD -> {
                c.heal(power * 0.6f)
                c.shield += power * 0.9f
                spawnText(c, "+${(power * 0.6f).toInt()}", 0xFF6FE39B)
            }
            AbilityType.RAGE -> {
                c.rageMultiplier = 1.6f
                c.rageTimer = 4f
                c.ad *= 1.10f
                spawnText(c, "RAGE", 0xFFFFC94D)
            }
            AbilityType.CHAIN -> {
                val t = combatants.filter { it.isPlayer != c.isPlayer && it.alive }
                    .minByOrNull { it.hp } ?: return
                val dealt = t.takeDamage(0f, power)
                spawnText(t, "-${dealt.toInt()}", c.template.color)
            }
        }
    }

    private fun nearestEnemy(c: Combatant): Combatant? =
        combatants.filter { it.isPlayer != c.isPlayer && it.alive }
            .minByOrNull { distance(c, it) }

    private fun distance(a: Combatant, b: Combatant): Float = len2d(a.x - b.x, a.y - b.y)

    private fun spawnText(at: Combatant, text: String, color: Long) {
        floatTexts.add(FloatText(nextTextId++, at.x, at.y, text, color))
    }

    private fun evaluateResult() {
        val playerAlive = combatants.any { it.isPlayer && it.alive }
        val enemyAlive = combatants.any { !it.isPlayer && it.alive }
        result = when {
            playerAlive && !enemyAlive -> Result.PLAYER_WIN
            !playerAlive && enemyAlive -> Result.ENEMY_WIN
            !playerAlive && !enemyAlive -> Result.ENEMY_WIN // mutual KO favors defender
            else -> Result.ONGOING
        }
    }

    companion object {
        const val MOVE_SPEED = 2.3f // grid cells per second
    }
}

/** Mutable combat-time entity. Stats are baked from template + star + traits. */
class Combatant(
    val uid: Long,
    val template: ChampionTemplate,
    val star: Int,
    val isPlayer: Boolean,
    var x: Float,
    var y: Float,
    tiers: Map<Trait, Int>,
    mods: CombatModifiers = CombatModifiers(),
    val isBoss: Boolean = false,
    itemBonus: ItemStat = ItemStat()
) {
    val maxHp: Float
    var hp: Float
    var ad: Float
    private val baseAttackSpeed: Float
    val range: Int
    val maxMana: Float
    var mana: Float
    val abilityPower: Float
    private val damageReduction: Float
    val omnivamp: Float
    val trueDamageFrac: Float
    var shield: Float
    val isAssassin: Boolean

    var attackCooldown: Float = 0f
    var target: Combatant? = null
    var castFlash: Float = 0f
    var rageMultiplier: Float = 1f
    var rageTimer: Float = 0f

    val alive: Boolean get() = hp > 0f

    init {
        val sm = when (star) { 1 -> 1f; 2 -> 1.8f; else -> 3.24f }
        var hpV = template.baseHp * sm
        var adV = template.baseAd * sm
        var apV = template.abilityPower * sm
        var asV = template.attackSpeed
        var dr = 0f
        var omni = 0f
        var trueD = 0f
        var shieldV = 0f

        fun tier(t: Trait) = if (template.traits.contains(t)) (tiers[t] ?: 0) else 0

        // Class traits
        tier(Trait.WARRIOR).let { if (it >= 1) { adV *= if (it == 1) 1.10f else 1.25f; dr += if (it == 1) 0.12f else 0.30f } }
        tier(Trait.MAGE).let { if (it >= 1) apV += if (it == 1) 70f else 160f }
        tier(Trait.RANGER).let { if (it >= 1) asV *= if (it == 1) 1.25f else 1.60f }
        tier(Trait.ASSASSIN).let { if (it >= 1) adV *= if (it == 1) 1.20f else 1.50f }
        tier(Trait.GUARDIAN).let { if (it >= 1) shieldV += if (it == 1) 150f else 350f }
        // Origin traits
        tier(Trait.HUMAN).let { if (it >= 1) { val m = if (it == 1) 1.12f else 1.28f; adV *= m; apV *= m } }
        tier(Trait.BEAST).let { if (it >= 1) hpV += if (it == 1) 250f else 600f }
        tier(Trait.UNDEAD).let { if (it >= 1) { omni += if (it == 1) 0.15f else 0.25f; if (it >= 2) trueD += 0.15f } }
        tier(Trait.ELEMENTAL).let { if (it >= 1) { hpV += if (it == 1) 180f else 380f; apV += if (it == 1) 60f else 130f } }
        tier(Trait.DRAGON).let { if (it >= 1) { hpV += 300f; apV += 80f } }

        // Run modifiers (augments + daily event) applied to the player's side.
        hpV *= mods.hpMult
        adV *= mods.adMult
        apV *= mods.apMult
        asV *= mods.asMult
        omni += mods.omnivamp
        if (template.range <= 1) dr += mods.meleeArmorBonus

        // Equipped items (flat bonuses, attack-speed multiplicative).
        hpV += itemBonus.addHp
        adV += itemBonus.addAd
        apV += itemBonus.addAp
        asV *= itemBonus.asMult
        dr += itemBonus.dmgReduction
        omni += itemBonus.omnivamp
        val startManaV = template.startMana + mods.startMana + itemBonus.startMana

        // Boss scaling: a towering, hard-hitting single threat.
        if (isBoss) {
            hpV *= 4.2f
            adV *= 1.5f
            apV *= 1.4f
        }

        maxHp = hpV
        hp = hpV
        ad = adV
        abilityPower = apV
        baseAttackSpeed = asV
        range = template.range
        maxMana = template.maxMana
        mana = startManaV.coerceAtMost(template.maxMana)
        damageReduction = dr.coerceAtMost(0.80f)
        omnivamp = omni
        trueDamageFrac = trueD
        shield = shieldV
        isAssassin = tier(Trait.ASSASSIN) >= 1
    }

    fun effectiveAttackSpeed(): Float {
        val rage = if (rageTimer > 0f) rageMultiplier else 1f
        return (baseAttackSpeed * rage).coerceAtMost(3.0f)
    }

    /** Applies physical + true damage with armor reduction on the physical part. */
    fun takeDamage(physical: Float, trueDamage: Float): Float {
        val reduced = physical * (1f - damageReduction) + trueDamage
        return absorb(reduced)
    }

    /** Pure unmitigated damage (sudden death). */
    fun dealRaw(amount: Float) { absorb(amount) }

    private fun absorb(amount: Float): Float {
        var dmg = amount
        if (shield > 0f) {
            val used = minOf(shield, dmg)
            shield -= used
            dmg -= used
        }
        hp -= dmg
        if (hp < 0f) hp = 0f
        return amount
    }

    fun heal(amount: Float) { hp = (hp + amount).coerceAtMost(maxHp) }

    fun gainMana(amount: Float) {
        if (mana < maxMana) mana = (mana + amount).coerceAtMost(maxMana)
    }
}
