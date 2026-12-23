package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.duststorm.domain.model.StormLootDomain
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlinx.coroutines.flow.map

private const val AFRAID_OF = 135f

/** Walks for somebody who would rather watch: out of the thick of it, and towards presents. */
internal object StormWalker {
    fun way(night: StormNight): StormWay {
        var x = cos(night.progress.seconds * 0.3f) * 0.25f
        var y = sin(night.progress.seconds * 0.3f) * 0.25f
        for (foe in night.foes) {
            val across = night.x - foe.x
            val down = night.y - foe.y
            val distance = hypot(across, down)
            val near = AFRAID_OF - (distance - foe.radius)
            if (near <= 0) continue
            val fear = when {
                foe.boss != null -> 7f
                foe.crowned -> 4f
                else -> 1.5f
            }
            val push = (near / AFRAID_OF) * (near / AFRAID_OF) * fear / (distance + 1)
            x += across * push
            y += down * push
        }
        val wanted = night.loot.map { loot ->
            val worth = if (loot.loot == StormLootDomain.CHEST) 0.3f else 0.6f
            Triple(loot.x, loot.y, hypot(loot.x - night.x, loot.y - night.y) * worth)
        } + night.crumbs.map { crumb ->
            Triple(crumb.x, crumb.y, hypot(crumb.x - night.x, crumb.y - night.y) + 30)
        }
        wanted.minByOrNull { it.third }?.let { (goalX, goalY) ->
            val distance = hypot(goalX - night.x, goalY - night.y) + 1
            x += (goalX - night.x) / distance * 1.15f
            y += (goalY - night.y) / distance * 1.15f
        }
        val length = hypot(x, y)
        return if (length > 0.1f) StormWay(x = x / length, y = y / length) else StormWay.Still
    }
}
