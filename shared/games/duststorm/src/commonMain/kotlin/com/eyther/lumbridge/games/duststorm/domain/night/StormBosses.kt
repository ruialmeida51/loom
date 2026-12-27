package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormKindDomain
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private const val WIND_UP = -0.8f
private const val CHARGE_ENDS = -1.45f
private const val CHARGE = 330f
private const val TURN = 2 * PI.toFloat()
private const val SPIT_SPEED = 118f
private const val AIMED_SPEED = 165f
private const val AIMED = 3
private const val AIMED_APART = 0.24f

/** What those in charge do. Each one has a trick or two, and always shows it first. */
internal class StormBosses(
    private val field: StormField,
    private val onFriend: (kind: StormKindDomain, x: Float, y: Float) -> Unit,
    private val onStep: (foe: StormFoe, way: StormWay, pace: Float, seconds: Float) -> Unit,
) {
    fun step(boss: StormFoe, pace: Float, seconds: Float) {
        when (boss.boss) {
            StormBossDomain.FRIDGE -> {
                onStep(boss, boss.way, pace * 0.8f, seconds)
                throwing(boss = boss, seconds = seconds, wait = 2.6f) { throwAround(boss) }
            }
            StormBossDomain.WARDROBE -> {
                onStep(boss, boss.way, pace, seconds)
                throwing(boss = boss, seconds = seconds, wait = 4.2f) { callFriends(boss) }
            }
            StormBossDomain.GNOME -> {
                charge(boss = boss, pace = pace, seconds = seconds)
                throwing(boss = boss, seconds = seconds, wait = 1.5f) { throwAt(boss) }
            }
            StormBossDomain.BIG_BUN,
            StormBossDomain.LEFT_SOCK,
            StormBossDomain.DUKE,
            null -> charge(boss = boss, pace = pace, seconds = seconds)
        }
    }

    private fun throwing(boss: StormFoe, seconds: Float, wait: Float, action: () -> Unit) {
        boss.throwIn -= seconds
        if (boss.throwIn > 0) return
        boss.throwIn = wait
        action()
    }

    // It stands still to aim, runs in a straight line, and calls some friends.
    private fun charge(boss: StormFoe, pace: Float, seconds: Float) {
        boss.chargeIn -= seconds
        when {
            boss.chargeIn > 0 -> onStep(boss, boss.way, pace, seconds)
            boss.chargeIn > WIND_UP -> {
                if (boss.aim == null) boss.aim = boss.way
                onStep(boss, boss.way, 0f, seconds)
            }
            boss.chargeIn > CHARGE_ENDS ->
                onStep(boss, boss.aim ?: boss.way, CHARGE, seconds)
            else -> {
                boss.chargeIn = if (boss.boss == StormBossDomain.BIG_BUN) 3f else 4f
                boss.aim = null
                callFriends(boss)
            }
        }
    }

    private fun callFriends(boss: StormFoe) {
        val friends = when (boss.boss) {
            StormBossDomain.WARDROBE -> 14
            StormBossDomain.DUKE -> 12
            StormBossDomain.GNOME -> 4
            StormBossDomain.BIG_BUN,
            StormBossDomain.LEFT_SOCK,
            StormBossDomain.FRIDGE,
            null -> 6
        }
        val kind = if (boss.boss == StormBossDomain.LEFT_SOCK) {
            StormKindDomain.QUICK
        } else {
            StormKindDomain.SLOW
        }
        repeat(friends) { index ->
            val angle = index * TURN / friends
            onFriend(kind, boss.x + cos(angle) * 60, boss.y + sin(angle) * 60)
        }
    }

    private fun throwAround(boss: StormFoe) = repeat(StormTuning.SPITS) { index ->
        // Half a step further each time, so nobody can stay in the same gap.
        val angle = index * TURN / StormTuning.SPITS + boss.age
        spit(boss = boss, angle = angle, speed = SPIT_SPEED)
    }

    private fun throwAt(boss: StormFoe) = repeat(AIMED) { index ->
        val angle = atan2(boss.way.y, boss.way.x) + (index - AIMED / 2) * AIMED_APART
        spit(boss = boss, angle = angle, speed = AIMED_SPEED)
    }

    private fun spit(boss: StormFoe, angle: Float, speed: Float) {
        field.spits += StormSpit(
            x = boss.x,
            y = boss.y,
            speedX = cos(angle) * speed,
            speedY = sin(angle) * speed,
            harm = boss.harm * 0.7f,
        )
    }
}
