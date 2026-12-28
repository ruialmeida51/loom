package com.eyther.lumbridge.games.sockmatch.domain.model

/**
 * One sock.
 *
 * @param x where it lies in the pile, with [y], in board units.
 * @param layer a higher one lies on top.
 * @param turn in degrees.
 * @param insideOut hides the pattern until it is taken.
 * @param tiedTo the sock that comes along with it.
 * @param ice how many sets have to be folded before it comes loose.
 * @param shy shows its pattern only every other time.
 * @param rare it has no pair, and goes to the drawer instead of the line.
 */
data class SockDomain(
    val id: Int,
    val kind: SockKindDomain,
    val gold: Boolean,
    val x: Float,
    val y: Float,
    val layer: Int,
    val turn: Float,
    val insideOut: Boolean = false,
    val tiedTo: Int? = null,
    val ice: Int = 0,
    val shy: Boolean = false,
    val rare: RareSockDomain? = null,
)
