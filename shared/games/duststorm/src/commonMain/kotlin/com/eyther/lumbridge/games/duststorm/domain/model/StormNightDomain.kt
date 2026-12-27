package com.eyther.lumbridge.games.duststorm.domain.model

/**
 * A night as it can be carried on later. What was walking about is not kept, and comes back anew.
 *
 * @param crumbs towards the next level.
 * @param again how many more times the hero gets up.
 * @param owed levels still to choose something for.
 * @param endless the curtains are closed, and there is no dawn.
 * @param wild everybody is quicker, and it pays more.
 * @param refusals how many things can still be sent away for the rest of the night.
 * @param refused what has been sent away.
 * @param thought how many times there was a bad idea to choose, whether one was had or not.
 * @param taken what lay about in the room and is in the bag now.
 */
data class StormNightDomain(
    val hero: StormHeroDomain,
    val life: Float,
    val room: StormRoomDomain = StormRoomDomain.LIVING_ROOM,
    val wild: Boolean = false,
    val seconds: Float = 0f,
    val level: Int = 1,
    val crumbs: Float = 0f,
    val weapons: Map<StormWeaponDomain, StormArmDomain> = mapOf(hero.weapon to StormArmDomain()),
    val items: Map<StormItemDomain, Int> = emptyMap(),
    val ideas: Set<StormIdeaDomain> = emptySet(),
    val cleared: Int = 0,
    val boxes: Int = 0,
    val buttons: Int = 0,
    val swaps: Int = 0,
    val refusals: Int = 0,
    val refused: Set<StormPickDomain> = emptySet(),
    val again: Int = 0,
    val polish: Int = 0,
    val owed: Int = 0,
    val thought: Int = 0,
    val chests: Int = 0,
    val bosses: Int = 0,
    val taken: Set<StormItemDomain> = emptySet(),
    val beaten: Set<StormBossDomain> = emptySet(),
    val evolved: Set<StormWeaponDomain> = emptySet(),
    val endless: Boolean = false,
) {
    // The last one of the room has been beaten, so the sun can come up.
    val won: Boolean get() = room.bosses.last() in beaten

    fun item(item: StormItemDomain): Int = items[item] ?: 0
}
