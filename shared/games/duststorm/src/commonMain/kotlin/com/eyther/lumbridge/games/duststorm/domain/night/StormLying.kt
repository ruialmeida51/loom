package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val FIRST_AWAY = 950f
private const val NEXT_AWAY = 420f
private const val TURN = 2 * PI.toFloat()

/** Something of the house that always lies in the same place, a walk away. */
data class StormLying(val item: StormItemDomain, val x: Float, val y: Float)

/** What still lies about tonight. */
internal fun lyingIn(night: StormNightDomain): List<StormLying> =
    night.room.lying.mapIndexed { index, item ->
        val angle = (index + night.room.ordinal * 0.4f) * TURN / night.room.lying.size + 0.6f
        val away = FIRST_AWAY + index * NEXT_AWAY
        StormLying(item = item, x = cos(angle) * away, y = sin(angle) * away)
    }.filter { it.item !in night.taken }
