package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.common.domain.chance.Dice

/** Things that are decided by the seed of a climb alone, whatever was done before. */
internal enum class Chance { CARDS, RULES, SUIT, SHOP, SHORTCUT, PARCELS, INSIDE, ALTERATIONS }

/**
 * Luck of its own for one thing on one stair, so that everybody with the same [seed] finds the
 * same guards and the same shops, however they played.
 */
internal fun dice(seed: Int, chance: Chance, stair: Int, turn: Int = 0): Dice {
    var mixed = seed
    for (part in listOf(chance.ordinal, stair, turn)) mixed = (mixed xor part + 1) * SPREAD
    return Dice(mixed xor (mixed ushr HALF))
}

private const val SPREAD = 0x01000193
private const val HALF = 15
