package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormKindDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private const val SPAWN_WAIT = 0.16f
private const val MOST_AT_ONCE = 8
private const val ACROSS = 352f
private const val DOWN = 479f
private const val LOST = 620f
private const val TURN = 2 * PI.toFloat()
private const val WIND_UP = -0.8f
private const val CHARGE_ENDS = -1.45f
private const val CHARGE = 330f
private const val ELBOW_ROOM = 24f
private const val ELBOWS = 7

/** Brings them in and walks them towards the hero. */
internal class StormCrowd(private val field: StormField, private val dice: Dice) {
    private var spawnIn = 0f

    fun fillUp(night: StormNightDomain, seconds: Float) {
        spawnIn -= seconds
        if (spawnIn > 0) return
        spawnIn = SPAWN_WAIT
        val missing = ceil((StormTuning.crowd(night) - field.foes.size) / 12f).toInt()
        repeat(missing.coerceIn(0, MOST_AT_ONCE)) { add(night) }
    }

    fun add(night: StormNightDomain, crowned: Boolean = false) {
        if (crowned) sendOneHome(night)
        val angle = dice.roll() * TURN
        val kind = if (crowned) {
            dice.pick(StormKindDomain.entries - StormKindDomain.ZIGZAG)
        } else {
            StormTuning.kind(minutes = night.seconds / 60, roll = dice.roll())
        }
        add(
            night = night,
            kind = kind,
            crowned = crowned,
            x = field.x + cos(angle) * ACROSS,
            y = field.y + sin(angle) * DOWN,
        )
    }

    fun addBoss(night: StormNightDomain, boss: StormBossDomain) {
        sendOneHome(night)
        field.foes += StormFoe(
            kind = StormKindDomain.HEAVY,
            company = StormCompanyDomain.DUST,
            boss = boss,
            crowned = false,
            mostLife = StormTuning.bossLife(boss) * StormTuning.toughness(night.seconds),
            radius = 34f,
            speed = 46f,
            harm = 16 + night.seconds / 60,
            x = field.x,
            y = field.y - 420,
        )
    }

    fun walk(night: StormNightDomain, rules: StormRules, way: StormWay, seconds: Float) {
        for (index in field.foes.indices) {
            val foe = field.foes[index]
            foe.hurtLeft -= seconds
            foe.slowLeft -= seconds
            foe.age += seconds
            val across = field.x - foe.x
            val down = field.y - foe.y
            val distance = hypot(across, down) + 0.01f
            if (distance > LOST && foe.boss == null) {
                comeBack(foe, way)
                continue
            }
            val towards = StormWay(x = across / distance, y = down / distance)
            val slow = when {
                foe.slowLeft <= 0 -> 1f
                foe.boss != null -> 0.85f
                else -> 0.6f
            }
            val pace = foe.speed * rules.foePace * slow
            when {
                foe.boss != null -> stepBoss(night, foe, towards, pace, seconds)
                foe.kind == StormKindDomain.ZIGZAG -> {
                    val sway = sin(foe.age * 5) * 1.1f
                    val zigzag = StormWay(
                        x = towards.x * cos(sway) - towards.y * sin(sway),
                        y = towards.x * sin(sway) + towards.y * cos(sway),
                    )
                    step(foe = foe, way = zigzag, pace = pace, seconds = seconds)
                }
                else -> step(foe = foe, way = towards, pace = pace, seconds = seconds)
            }
            if (foe.boss == null) makeRoom(foe, seconds)
        }
    }

    // It stands still to aim, runs in a straight line, and calls some friends.
    private fun stepBoss(
        night: StormNightDomain,
        boss: StormFoe,
        towards: StormWay,
        pace: Float,
        seconds: Float,
    ) {
        boss.chargeIn -= seconds
        when {
            boss.chargeIn > 0 -> step(foe = boss, way = towards, pace = pace, seconds = seconds)
            boss.chargeIn > WIND_UP -> {
                if (boss.aim == null) boss.aim = towards
                step(foe = boss, way = towards, pace = 0f, seconds = seconds)
            }
            boss.chargeIn > CHARGE_ENDS ->
                step(foe = boss, way = boss.aim ?: towards, pace = CHARGE, seconds = seconds)
            else -> {
                boss.chargeIn = if (boss.boss == StormBossDomain.BIG_BUN) 3f else 4f
                boss.aim = null
                callFriends(night, boss)
            }
        }
    }

    private fun callFriends(night: StormNightDomain, boss: StormFoe) {
        val friends = if (boss.boss == StormBossDomain.DUKE) 12 else 6
        val kind = if (boss.boss == StormBossDomain.LEFT_SOCK) {
            StormKindDomain.QUICK
        } else {
            StormKindDomain.SLOW
        }
        repeat(friends) { index ->
            val angle = index * TURN / friends
            add(
                night = night,
                kind = kind,
                crowned = false,
                x = boss.x + cos(angle) * 60,
                y = boss.y + sin(angle) * 60,
            )
        }
    }

    private fun add(
        night: StormNightDomain,
        kind: StormKindDomain,
        crowned: Boolean,
        x: Float,
        y: Float,
    ) {
        if (field.foes.size >= StormTuning.mostFoes(night)) return
        val size = if (crowned) StormTuning.CROWNED_SIZE else 1f
        field.foes += StormFoe(
            kind = kind,
            company = StormTuning.company(seconds = night.seconds, roll = dice.roll()),
            boss = null,
            crowned = crowned,
            mostLife = StormTuning.life(kind) * StormTuning.toughness(night.seconds) *
                if (crowned) StormTuning.CROWNED_LIFE else 1,
            radius = StormTuning.radius(kind) * size,
            speed = StormTuning.speed(kind) * dice.between(from = 0.85f, to = 1.15f) *
                StormTuning.quickness(night.seconds),
            harm = StormTuning.harm(kind) + StormTuning.harmAdded(night.seconds),
            x = x,
            y = y,
        )
    }

    // A full room still has a place for a crown or a boss: whoever is furthest off gives up theirs.
    private fun sendOneHome(night: StormNightDomain) {
        if (field.foes.size < StormTuning.mostFoes(night)) return
        field.foes.filter { it.boss == null && !it.crowned }
            .maxByOrNull { hypot(it.x - field.x, it.y - field.y) }
            ?.let(field.foes::remove)
    }

    // Whoever is left far behind turns up again ahead.
    private fun comeBack(foe: StormFoe, way: StormWay) {
        val angle = atan2(way.y, way.x) + (dice.roll() - 0.5f) * 2.4f
        foe.x = field.x + cos(angle) * 380
        foe.y = field.y + sin(angle) * 470
    }

    private fun step(foe: StormFoe, way: StormWay, pace: Float, seconds: Float) {
        foe.x += (way.x * pace + foe.pushX) * seconds
        foe.y += (way.y * pace + foe.pushY) * seconds
        val calm = 1 - (seconds * 6).coerceAtMost(1f)
        foe.pushX *= calm
        foe.pushY *= calm
    }

    private fun makeRoom(foe: StormFoe, seconds: Float) {
        val beside = field.grid.beside(foe)
        for (index in 0 until minOf(beside.size, ELBOWS)) {
            val across = foe.x - beside[index].x
            val down = foe.y - beside[index].y
            val apart = abs(across) + abs(down)
            if (apart <= 0 || apart >= ELBOW_ROOM) continue
            foe.x += across / apart * seconds * 34
            foe.y += down / apart * seconds * 34
        }
    }
}
