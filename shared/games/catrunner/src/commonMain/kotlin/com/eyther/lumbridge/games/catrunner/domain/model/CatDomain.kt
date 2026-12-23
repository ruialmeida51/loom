package com.eyther.lumbridge.games.catrunner.domain.model

/**
 * The cat, in the middle of whatever it is doing.
 *
 * @param fall how fast it is going down. Negative is up.
 * @param airFor how long since it left the roof. A jump counts as long ago.
 * @param secondJump it can still jump once more in the air.
 * @param holdLeft how much longer holding makes this jump higher.
 * @param wants how much longer a press still counts.
 */
data class CatDomain(
    val x: Float = 0f,
    val y: Float = 0f,
    val fall: Float = 0f,
    val onRoof: Boolean = true,
    val airFor: Float = 0f,
    val secondJump: Boolean = true,
    val held: Boolean = false,
    val holdLeft: Float = 0f,
    val wants: Float = 0f,
)
