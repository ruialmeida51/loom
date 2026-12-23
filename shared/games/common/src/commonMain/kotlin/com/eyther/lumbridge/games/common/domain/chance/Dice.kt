package com.eyther.lumbridge.games.common.domain.chance

import kotlin.math.nextDown

private const val STEP = 0x6d2b79f5
private const val FIRST_SHIFT = 15
private const val SECOND_SHIFT = 7
private const val LAST_SHIFT = 14
private const val FIRST_MIX = 61
private const val WHOLE = 4_294_967_296.0

/**
 * Chance that plays out the same way for the same [seed], so a saved game carries on as it would
 * have and a test sees what a player sees.
 */
class Dice(seed: Int) {
    var seed: Int = seed
        private set

    /** From 0 up to, but never, 1. */
    fun roll(): Float {
        seed += STEP
        var mixed = seed
        mixed = (mixed xor (mixed ushr FIRST_SHIFT)) * (mixed or 1)
        mixed = mixed xor (mixed + (mixed xor (mixed ushr SECOND_SHIFT)) * (mixed or FIRST_MIX))
        val bits = (mixed xor (mixed ushr LAST_SHIFT)).toUInt().toDouble()
        return (bits / WHOLE).toFloat().coerceAtMost(1f.nextDown())
    }

    fun between(from: Float, to: Float): Float = from + roll() * (to - from)

    fun below(end: Int): Int = (roll() * end).toInt().coerceIn(0, end - 1)

    fun chance(part: Float): Boolean = roll() < part

    fun <T> pick(options: List<T>): T = options[below(options.size)]

    fun <T> shuffle(items: List<T>): List<T> {
        val mixed = items.toMutableList()
        for (last in mixed.lastIndex downTo 1) {
            val other = below(last + 1)
            val kept = mixed[last]
            mixed[last] = mixed[other]
            mixed[other] = kept
        }
        return mixed
    }
}
