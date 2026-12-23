package com.eyther.lumbridge.games.duststorm.domain.model

/**
 * A night as it can be carried on later. What was walking about is not kept, and comes back anew.
 *
 * @param crumbs towards the next level.
 * @param again how many more times the hero gets up.
 * @param owed levels still to choose something for.
 * @param endless the curtains are closed, and there is no dawn.
 */
data class StormNightDomain(
    val hero: StormHeroDomain,
    val life: Float,
    val seconds: Float = 0f,
    val level: Int = 1,
    val crumbs: Float = 0f,
    val weapons: Map<StormWeaponDomain, StormArmDomain> = mapOf(hero.weapon to StormArmDomain()),
    val items: Map<StormItemDomain, Int> = emptyMap(),
    val cleared: Int = 0,
    val buttons: Int = 0,
    val swaps: Int = 0,
    val again: Int = 0,
    val polish: Int = 0,
    val owed: Int = 0,
    val chests: Int = 0,
    val bosses: Int = 0,
    val beaten: Set<StormBossDomain> = emptySet(),
    val evolved: Set<StormWeaponDomain> = emptySet(),
    val endless: Boolean = false,
) {
    fun item(item: StormItemDomain): Int = items[item] ?: 0
}
