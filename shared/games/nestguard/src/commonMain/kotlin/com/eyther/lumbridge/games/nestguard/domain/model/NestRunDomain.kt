package com.eyther.lumbridge.games.nestguard.domain.model

/**
 * A round that was left. It carries on from the last moment without dust on the path.
 *
 * @param wavesCome have been and gone.
 */
data class NestRunDomain(
    val place: PlaceDomain,
    val wavesCome: Int,
    val lives: Int,
    val buttons: Int,
    val built: List<BuiltDomain>,
)
