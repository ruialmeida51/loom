package com.eyther.lumbridge.games.quietcolours.domain.pattern

/** Random numbers that always come out the same for the same [seed], on every phone. */
internal class Dice(val seed: Int) {
    private var state = seed

    /** From 0 up to, but never quite, 1. */
    fun roll(): Double {
        state += 0x6D2B79F5
        var mixed = (state xor (state ushr 15)) * (state or 1)
        mixed = mixed xor (mixed + (mixed xor (mixed ushr 7)) * (mixed or 61))
        val bits = mixed xor (mixed ushr 14)

        return (bits.toLong() and 0xFFFFFFFFL) / 4_294_967_296.0
    }

    fun between(from: Double, to: Double): Double = from + roll() * (to - from)

    /** A whole number from [from] to [to], both included. */
    fun whole(from: Int, to: Int): Int = from + (roll() * (to - from + 1)).toInt()

    fun chance(share: Double): Boolean = roll() < share

    fun <T> pick(options: List<T>): T = options[(roll() * options.size).toInt()]
}
