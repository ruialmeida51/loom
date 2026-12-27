package com.eyther.lumbridge.games.catrunner.domain.model

/**
 * The cat, in the middle of whatever it is doing.
 *
 * @param fall how fast it is going down. Negative is up.
 * @param airFor how long since it left the roof. A jump counts as long ago.
 * @param airJumps how often it can still jump in the air, of [mostAirJumps].
 * @param jumps it goes up by itself, for as long as it is [held].
 * @param carried something takes it over to the next roof after a fall.
 * @param wants how much longer a press still counts.
 * @param slide how much ice is still under its feet, from 0 to 1.
 * @param dashes it runs on over the end of a roof as if there were more of it.
 * @param bounces how many awnings have thrown it.
 */
data class CatDomain(
    val x: Float = 0f,
    val y: Float = 0f,
    val fall: Float = 0f,
    val onRoof: Boolean = true,
    val airFor: Float = 0f,
    val airJumps: Int = 1,
    val mostAirJumps: Int = 1,
    val held: Boolean = false,
    val jumps: Boolean = false,
    val carried: Boolean = false,
    val wants: Float = 0f,
    val slide: Float = 0f,
    val dashes: Boolean = false,
    val bounces: Int = 0,
)
