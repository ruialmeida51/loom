package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.StormWeaponTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormArmDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private const val TURN = 2 * PI.toFloat()
private const val IN_SIGHT_ACROSS = 200f
private const val IN_SIGHT_DOWN = 390f
private const val DUCK_RADIUS = 13f
private const val DUCK_WAIT = 0.42f
private const val BEAM_WAIT = 0.12f
private const val BEAM_LENGTH = 300f
private const val BEAM_HARM = 19f
private const val THROUGH_EVERYONE = 999
private const val REMEMBERED = 14

/** Fires everything the hero carries. */
internal class StormArms(
    private val field: StormField,
    private val dice: Dice,
    private val onHurt: (foe: StormFoe, harm: Float, pushX: Float, pushY: Float) -> Unit,
) {
    private val waits = mutableMapOf<StormWeaponDomain, Float>()
    private var beamWait = 0f
    private var spin = 0f
    private var orbit = 0f
    private var side = 1

    fun fire(night: StormNightDomain, rules: StormRules, seconds: Float) {
        field.ducks = emptyList()
        for ((weapon, arm) in night.weapons) {
            when (weapon) {
                StormWeaponDomain.DUCKS -> circle(night, arm, rules, seconds)
                StormWeaponDomain.LIGHT -> if (arm.evolved) sweepBeams(rules, seconds)
                StormWeaponDomain.SPINES,
                StormWeaponDomain.STEAM,
                StormWeaponDomain.BROOM,
                StormWeaponDomain.MARBLES,
                StormWeaponDomain.TOAST -> Unit
            }
            if (weapon != StormWeaponDomain.DUCKS && isReady(weapon, arm, rules, seconds)) {
                use(weapon = weapon, arm = arm, night = night, rules = rules)
            }
        }
    }

    fun flyShots(seconds: Float) {
        val splits = mutableListOf<StormShot>()
        for (shot in field.shots) {
            shot.speedY += shot.falls * seconds
            shot.x += shot.speedX * seconds
            shot.y += shot.speedY * seconds
            shot.life -= seconds
            shot.turn += shot.spin * seconds
            if (shot.weapon == StormWeaponDomain.MARBLES) bounce(shot)
            field.grid.near(x = shot.x, y = shot.y, reach = shot.radius) { foe, _ ->
                if (shot.left <= 0 || foe in shot.met) return@near
                shot.met += foe
                if (shot.met.size > REMEMBERED) shot.met.removeFirst()
                shot.left--
                onHurt(foe, shot.harm, shot.speedX * 0.22f, shot.speedY * 0.22f)
                if (shot.splits && field.shots.size + splits.size < 90) splits += splinter(shot)
            }
        }
        field.shots += splits
        field.shots.removeAll { it.life <= 0 || it.left <= 0 }
    }

    private fun isReady(
        weapon: StormWeaponDomain,
        arm: StormArmDomain,
        rules: StormRules,
        seconds: Float,
    ): Boolean {
        val left = (waits[weapon] ?: 0f) - seconds
        val ready = left <= 0
        waits[weapon] = if (ready) StormWeaponTuning.wait(weapon, arm) * rules.wait else left
        return ready
    }

    private fun use(
        weapon: StormWeaponDomain,
        arm: StormArmDomain,
        night: StormNightDomain,
        rules: StormRules,
    ) {
        val harm = StormWeaponTuning.harm(weapon, arm)
        val count = StormWeaponTuning.count(weapon, arm) + rules.extra
        val reach = StormWeaponTuning.reach(weapon, arm) * rules.reach
        when (weapon) {
            StormWeaponDomain.SPINES -> if (arm.evolved) {
                spin += 0.37f
                repeat(count) { index -> spine(arm, angle = spin + index * TURN / count) }
            } else {
                val more = if (night.hero == StormHeroDomain.MOSS) 1 else 0
                aimSpines(arm = arm, count = count + more)
            }
            StormWeaponDomain.STEAM -> repeat(count) { steam(arm, reach, harm) }
            StormWeaponDomain.LIGHT ->
                field.grid.near(x = field.x, y = field.y, reach = reach) { foe, _ ->
                    foe.slowLeft = 0.6f
                    onHurt(foe, harm, 0f, 0f)
                }
            StormWeaponDomain.BROOM -> sweep(arm, reach, harm)
            StormWeaponDomain.MARBLES -> repeat(count) { marble(arm, reach, harm) }
            StormWeaponDomain.TOAST -> repeat(count) { index ->
                toast(arm = arm, reach = reach, harm = harm, angle = index * TURN / count)
            }
            StormWeaponDomain.DUCKS -> Unit
        }
    }

    private fun aimSpines(arm: StormArmDomain, count: Int) {
        val targets = closest(count)
        if (targets.isEmpty()) return
        repeat(count) { index ->
            val foe = targets[index % targets.size]
            val beside = (index - targets.size + 1).coerceAtLeast(0) * 0.16f
            spine(arm, angle = atan2(foe.y - field.y, foe.x - field.x) + beside)
        }
    }

    private fun spine(arm: StormArmDomain, angle: Float) = shoot(
        StormShot(
            weapon = StormWeaponDomain.SPINES,
            radius = StormWeaponTuning.reach(StormWeaponDomain.SPINES, arm),
            x = field.x,
            y = field.y,
            speedX = cos(angle) * 325,
            speedY = sin(angle) * 325,
            harm = StormWeaponTuning.harm(StormWeaponDomain.SPINES, arm),
            left = StormWeaponTuning.pierces(arm),
            life = 1.2f,
            turn = angle,
        ),
    )

    private fun steam(arm: StormArmDomain, reach: Float, harm: Float) {
        val targets = closest(26)
        val target = if (targets.isEmpty()) null else dice.pick(targets)
        val x = target?.x ?: (field.x + (dice.roll() - 0.5f) * 160)
        val y = target?.y ?: (field.y + (dice.roll() - 0.5f) * 200)
        field.puffs += StormPuff(
            weapon = StormWeaponDomain.STEAM,
            evolved = arm.evolved,
            x = x,
            y = y,
            reach = reach,
            side = 0,
            life = if (arm.evolved) 1.3f else 0.55f,
        )
        field.grid.near(x = x, y = y, reach = reach) { foe, distance ->
            val push = 60 / (distance + 1)
            onHurt(foe, harm, (foe.x - x) * push, (foe.y - y) * push)
        }
    }

    private fun sweep(arm: StormArmDomain, reach: Float, harm: Float) {
        side = -side
        field.puffs += StormPuff(
            weapon = StormWeaponDomain.BROOM,
            evolved = arm.evolved,
            x = field.x,
            y = field.y,
            reach = reach,
            side = side,
            life = 0.3f,
        )
        field.grid.near(x = field.x, y = field.y, reach = reach) { foe, distance ->
            if (!arm.evolved && (foe.x - field.x) * side < -14) return@near
            val push = 420 / (distance + 1)
            onHurt(foe, harm, (foe.x - field.x) * push, (foe.y - field.y) * push)
        }
    }

    private fun marble(arm: StormArmDomain, reach: Float, harm: Float) {
        val angle = dice.roll() * TURN
        shoot(
            StormShot(
                weapon = StormWeaponDomain.MARBLES,
                radius = reach,
                x = field.x,
                y = field.y,
                speedX = cos(angle) * 260,
                speedY = sin(angle) * 260,
                harm = harm,
                left = THROUGH_EVERYONE,
                life = if (arm.level > 4) 4.6f else 3.2f,
                splits = arm.evolved,
            ),
        )
    }

    private fun splinter(shot: StormShot): StormShot {
        val angle = dice.roll() * TURN
        return StormShot(
            weapon = StormWeaponDomain.MARBLES,
            radius = 5f,
            x = shot.x,
            y = shot.y,
            speedX = cos(angle) * 250,
            speedY = sin(angle) * 250,
            harm = shot.harm * 0.6f,
            left = 3,
            life = 1.1f,
        )
    }

    private fun toast(arm: StormArmDomain, reach: Float, harm: Float, angle: Float) = shoot(
        StormShot(
            weapon = StormWeaponDomain.TOAST,
            radius = reach,
            x = field.x,
            y = field.y,
            speedX = if (arm.evolved) cos(angle) * 230 else (dice.roll() - 0.5f) * 190,
            speedY = if (arm.evolved) sin(angle) * 230 else -400 - dice.roll() * 70,
            harm = harm,
            left = THROUGH_EVERYONE,
            life = if (arm.evolved) 1.7f else 2.1f,
            falls = if (arm.evolved) 0f else 640f,
            spin = 8f,
        ),
    )

    private fun shoot(shot: StormShot) {
        if (field.shots.size < StormTuning.MOST_SHOTS) field.shots += shot
    }

    // Marbles stay in sight by bouncing off the edges of it.
    private fun bounce(shot: StormShot) {
        val across = shot.x - field.x
        val down = shot.y - field.y
        if (abs(across) > 190 && across * shot.speedX > 0) {
            shot.speedX = -shot.speedX
            shot.met.clear()
        }
        if (abs(down) > 360 && down * shot.speedY > 0) {
            shot.speedY = -shot.speedY
            shot.met.clear()
        }
    }

    private fun circle(
        night: StormNightDomain,
        arm: StormArmDomain,
        rules: StormRules,
        seconds: Float,
    ) {
        orbit += seconds * if (arm.evolved) 2.6f else 2.9f
        val count = StormWeaponTuning.count(StormWeaponDomain.DUCKS, arm) + rules.extra
        val reach = StormWeaponTuning.reach(StormWeaponDomain.DUCKS, arm) * rules.reach
        val inner = ring(count = count, reach = reach, start = orbit, clockwise = true)
        val outer = if (arm.evolved) {
            ring(count = count + 1, reach = reach * 1.75f, start = -orbit * 0.8f, clockwise = false)
        } else {
            emptyList()
        }
        field.ducks = inner + outer
        val harm = StormWeaponTuning.harm(StormWeaponDomain.DUCKS, arm)
        for (duck in field.ducks) {
            field.grid.near(x = duck.x, y = duck.y, reach = DUCK_RADIUS) { foe, _ ->
                if (foe.duckedUntil > night.seconds) return@near
                foe.duckedUntil = night.seconds + DUCK_WAIT
                onHurt(foe, harm, (foe.x - field.x) * 1.3f, (foe.y - field.y) * 1.3f)
            }
        }
    }

    private fun ring(count: Int, reach: Float, start: Float, clockwise: Boolean) =
        List(count) { index ->
            val angle = start + index * TURN / count
            StormDuck(
                x = field.x + cos(angle) * reach,
                y = field.y + sin(angle) * reach,
                clockwise = clockwise,
            )
        }

    private fun sweepBeams(rules: StormRules, seconds: Float) {
        field.beam += seconds * 1.5f
        beamWait -= seconds
        if (beamWait > 0) return
        beamWait = BEAM_WAIT * rules.wait
        val wide = 17 * rules.reach
        field.grid.near(x = field.x, y = field.y, reach = BEAM_LENGTH) { foe, _ ->
            val across = foe.x - field.x
            val down = foe.y - field.y
            // How far the foe is from the line both beams lie on.
            val away = abs(across * sin(field.beam) - down * cos(field.beam))
            if (away < wide + foe.radius) onHurt(foe, BEAM_HARM, 0f, 0f)
        }
    }

    private fun closest(count: Int): List<StormFoe> = field.foes
        .filter { foe ->
            foe.alive &&
                abs(foe.x - field.x) < IN_SIGHT_ACROSS &&
                abs(foe.y - field.y) < IN_SIGHT_DOWN
        }
        .sortedBy { foe -> hypot(foe.x - field.x, foe.y - field.y) }
        .take(count)
}
