package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormKindDomain
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

private const val SPAWN_WAIT = 0.16f
private const val MOST_AT_ONCE = 9
private const val ACROSS = 352f
private const val DOWN = 479f
private const val LOST = 620f
private const val TURN = 2 * PI.toFloat()
private const val ELBOW_ROOM = 24f
private const val ELBOWS = 7
private const val RING_ACROSS = 215f
private const val RING_DOWN = 270f
private const val HERD_WIDE = 150f

/** Brings them in and walks them towards the hero. */
internal class StormCrowd(private val field: StormField, private val dice: Dice) {
    private val bosses = StormBosses(field = field, onFriend = ::addFriend, onStep = ::step)
    private var spawnIn = 0f

    fun fillUp(seconds: Float) {
        spawnIn -= seconds
        if (spawnIn > 0) return
        spawnIn = SPAWN_WAIT
        val wanted = StormTuning.crowd(field.night) * field.rules.crowd
        val missing = ceil((wanted - field.foes.size) / 12f).toInt()
        repeat(missing.coerceIn(0, MOST_AT_ONCE)) { add() }
    }

    fun add() = addOutside(
        kind = StormTuning.kind(minutes = field.minutes, roll = dice.roll()),
        crowned = false,
    )

    fun addCrowned() {
        sendOneHome()
        val kinds = listOf(StormKindDomain.SLOW, StormKindDomain.QUICK, StormKindDomain.HEAVY)
        addOutside(kind = dice.pick(kinds), crowned = true)
    }

    /** They come in on one side, all together, and leave on the other. */
    fun addStampede() {
        val angle = dice.roll() * TURN
        val way = StormWay(x = -cos(angle), y = -sin(angle))
        val company = StormTuning.company(night = field.night, roll = dice.roll())
        repeat(StormTuning.stampede(field.night.seconds)) {
            val aside = dice.between(from = -HERD_WIDE, to = HERD_WIDE)
            val behind = dice.between(from = 0f, to = HERD_WIDE)
            add(
                kind = StormKindDomain.RUNNER,
                company = company,
                x = field.x + cos(angle) * (ACROSS + behind) - sin(angle) * aside,
                y = field.y + sin(angle) * (DOWN + behind) + cos(angle) * aside,
                way = way,
            )
        }
    }

    /** They stand around the hero and come closer, slowly enough to break through. */
    fun addRing() {
        val company = StormTuning.company(night = field.night, roll = dice.roll())
        repeat(StormTuning.RING) { index ->
            val angle = index * TURN / StormTuning.RING
            add(
                kind = StormKindDomain.WALL,
                company = company,
                x = field.x + cos(angle) * RING_ACROSS,
                y = field.y + sin(angle) * RING_DOWN,
            )
        }
    }

    fun addBoss(boss: StormBossDomain) {
        sendOneHome()
        field.foes += StormFoe(
            kind = StormKindDomain.HEAVY,
            company = StormTuning.company(night = field.night, roll = dice.roll()),
            boss = boss,
            crowned = false,
            mostLife = StormTuning.bossLife(boss) * StormTuning.toughness(field.night.seconds) *
                field.night.room.toughness,
            radius = 34f,
            speed = 46f,
            harm = 16 + field.minutes,
            x = field.x,
            y = field.y - 420,
        )
    }

    fun walk(seconds: Float) {
        field.foes.removeAll { it.hasLeft }
        for (index in field.foes.indices) {
            val foe = field.foes[index]
            foe.hurtLeft -= seconds
            foe.slowLeft -= seconds
            foe.stoppedLeft -= seconds
            foe.age += seconds
            val away = field.distance(foe.x, foe.y) + 0.01f
            if (away > LOST && foe.boss == null && foe.kind != StormKindDomain.RUNNER) {
                comeBack(foe)
                continue
            }
            if (foe.kind != StormKindDomain.RUNNER) {
                foe.way = StormWay(x = (field.x - foe.x) / away, y = (field.y - foe.y) / away)
            }
            move(foe, seconds)
            if (foe.boss == null) makeRoom(foe, seconds)
        }
    }

    // A runner is gone when it is out of sight again, and a wall gives up after a while.
    private val StormFoe.hasLeft: Boolean
        get() = when (kind) {
            StormKindDomain.RUNNER -> age > StormTuning.RUNNER_SECONDS
            StormKindDomain.WALL -> age > StormTuning.WALL_SECONDS
            StormKindDomain.SLOW,
            StormKindDomain.QUICK,
            StormKindDomain.HEAVY,
            StormKindDomain.ZIGZAG -> false
        }

    private fun move(foe: StormFoe, seconds: Float) {
        val slow = when {
            field.stoppedFor > 0 || (foe.stopped && foe.boss == null) -> 0f
            foe.slowLeft <= 0 -> 1f
            foe.boss != null -> 0.85f
            else -> 0.6f
        }
        val pace = foe.speed * field.rules.foePace * slow
        when {
            foe.boss != null && slow > 0 -> bosses.step(boss = foe, pace = pace, seconds = seconds)
            foe.kind == StormKindDomain.ZIGZAG -> {
                val sway = sin(foe.age * 5) * 1.1f
                val zigzag = StormWay(
                    x = foe.way.x * cos(sway) - foe.way.y * sin(sway),
                    y = foe.way.x * sin(sway) + foe.way.y * cos(sway),
                )
                step(foe = foe, way = zigzag, pace = pace, seconds = seconds)
            }
            else -> step(foe = foe, way = foe.way, pace = pace, seconds = seconds)
        }
    }

    private fun addOutside(kind: StormKindDomain, crowned: Boolean) {
        val angle = dice.roll() * TURN
        add(
            kind = kind,
            company = StormTuning.company(night = field.night, roll = dice.roll()),
            crowned = crowned,
            x = field.x + cos(angle) * ACROSS,
            y = field.y + sin(angle) * DOWN,
        )
    }

    private fun addFriend(kind: StormKindDomain, x: Float, y: Float) = add(
        kind = kind,
        company = StormTuning.company(night = field.night, roll = dice.roll()),
        x = x,
        y = y,
    )

    private fun add(
        kind: StormKindDomain,
        company: StormCompanyDomain,
        x: Float,
        y: Float,
        crowned: Boolean = false,
        way: StormWay = StormWay.Still,
    ) {
        if (field.foes.size >= StormTuning.mostFoes(field.night)) return
        val seconds = field.night.seconds
        val size = if (crowned) StormTuning.CROWNED_SIZE else 1f
        field.foes += StormFoe(
            kind = kind,
            company = company,
            boss = null,
            crowned = crowned,
            mostLife = StormTuning.life(kind) * StormTuning.toughness(seconds) *
                field.night.room.toughness *
                if (crowned) StormTuning.CROWNED_LIFE else 1,
            radius = StormTuning.radius(kind) * size,
            speed = StormTuning.speed(kind) * dice.between(from = 0.85f, to = 1.15f) *
                StormTuning.quickness(seconds),
            harm = StormTuning.harm(kind) + StormTuning.harmAdded(seconds),
            x = x,
            y = y,
            way = way,
        )
    }

    // A full room still has a place for a crown or a boss: whoever is furthest off gives up theirs.
    private fun sendOneHome() {
        if (field.foes.size < StormTuning.mostFoes(field.night)) return
        field.foes.filter { it.boss == null && !it.crowned }
            .maxByOrNull { field.distance(it.x, it.y) }
            ?.let(field.foes::remove)
    }

    // Whoever is left far behind turns up again ahead.
    private fun comeBack(foe: StormFoe) {
        val angle = atan2(field.way.y, field.way.x) + (dice.roll() - 0.5f) * 2.4f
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
