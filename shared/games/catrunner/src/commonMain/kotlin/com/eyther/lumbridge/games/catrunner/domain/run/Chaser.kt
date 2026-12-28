package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.FeelTuning
import com.eyther.lumbridge.games.catrunner.domain.model.level.LevelDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.StandKindDomain

private const val STARTS_AT = 104f
private const val WAKES_IN = 0.55f
private const val CATCHES_UP = 3.2f
private const val FALLS_BACK = 0.8f
private const val STEADY = 16f
private const val HOP = 130f

/**
 * Fátima the fishmonger. She never hurts anybody: a second mistake while she is close ends the try.
 *
 * @param behind how far behind the cat she is.
 * @param close how many more seconds she is right behind it.
 * @param wakes how much longer she sleeps. Null while nobody has touched her things.
 */
internal data class Chaser(
    var x: Float,
    var height: Float = 0f,
    var behind: Float = FeelTuning.FAR_BEHIND,
    var close: Float = 0f,
    var wakes: Float? = null,
    var runs: Boolean = false,
) {
    fun wake() {
        wakes = WAKES_IN
    }

    fun follow(cat: EscapingCat, level: LevelDomain) {
        close = (close - FeelTuning.STEP).coerceAtLeast(0f)
        val sleeps = wakes
        if (!runs) {
            if (sleeps == null) return
            wakes = sleeps - FeelTuning.STEP
            if (sleeps > FeelTuning.STEP) return
            runs = true
            behind = cat.x - x
        }
        val wanted = when {
            close > 0 -> FeelTuning.CLOSE_BEHIND
            cat.x in level.chase -> FeelTuning.BEHIND_IN_CHASE
            else -> FeelTuning.FAR_BEHIND
        }
        val pace = if (wanted < behind) CATCHES_UP else FALLS_BACK
        behind += (wanted - behind) * pace * FeelTuning.STEP
        x = cat.x - behind
        height += (level.wayAt(x) - height) * (STEADY * FeelTuning.STEP)
    }

    companion object {
        fun asleep() = Chaser(x = STARTS_AT)

        fun behind(x: Float) = Chaser(x = x - FeelTuning.FAR_BEHIND, runs = true)
    }
}

/** Along the roofs, with a hop over every gap. */
internal fun LevelDomain.wayAt(x: Float): Float {
    val roofs = houses.filter { it.kind == StandKindDomain.HOUSE }
    val next = roofs.indexOfFirst { it.end >= x }
    if (next < 0) return 0f
    val to = roofs[next]
    if (to.x <= x || next == 0) return to.height
    val from = roofs[next - 1]
    val part = (x - from.end) / (to.x - from.end)
    return from.height + (to.height - from.height) * part + HOP * part * (1 - part)
}
