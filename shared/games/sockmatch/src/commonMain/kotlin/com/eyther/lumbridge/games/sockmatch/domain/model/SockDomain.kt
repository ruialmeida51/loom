package com.eyther.lumbridge.games.sockmatch.domain.model

/**
 * One sock.
 *
 * @param x where it lies in the pile, with [y], in board units.
 * @param layer a higher one lies on top.
 * @param turn in degrees.
 * @param insideOut hides the pattern until it is taken.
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
)
