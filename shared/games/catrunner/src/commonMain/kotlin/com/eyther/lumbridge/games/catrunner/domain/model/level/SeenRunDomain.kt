package com.eyther.lumbridge.games.catrunner.domain.model.level

/** Where the cat and the fishmonger are drawn. */
data class SeenRunDomain(val x: Float, val height: Float, val chaserX: Float) {
    fun towards(next: SeenRunDomain, part: Float) = SeenRunDomain(
        x = x + (next.x - x) * part,
        height = height + (next.height - height) * part,
        chaserX = chaserX + (next.chaserX - chaserX) * part,
    )
}
