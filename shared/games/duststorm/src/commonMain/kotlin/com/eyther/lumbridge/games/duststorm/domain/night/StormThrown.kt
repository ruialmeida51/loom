package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.StormWeaponTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormArmDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private const val SHOVES = 0.3f
private const val TURN = 2 * PI.toFloat()
private const val THROUGH_EVERYONE = 999
private const val REMEMBERED = 14
private const val FORK_ASIDE = 9f
private const val FIRE_WAIT = 0.06f
private const val FIRE_HARM = 12f

/** Everything that flies through the room. */
internal class StormThrown(
    private val field: StormField,
    private val dice: Dice,
    private val onHurt: StormHit,
) {
    private var spin = 0f
    private var fireIn = 0f

    fun fly(seconds: Float) {
        val splits = mutableListOf<StormShot>()
        for (shot in field.shots) {
            shot.fly(seconds)
            if (shot.weapon == StormWeaponDomain.MARBLES) bounce(shot)
            field.grid.near(x = shot.x, y = shot.y, reach = shot.radius) { foe, _ ->
                if (shot.left <= 0 || foe in shot.met) return@near
                shot.met += foe
                if (shot.met.size > REMEMBERED) shot.met.removeFirst()
                shot.left--
                onHurt(foe, shot.harm, shot.speedX * SHOVES, shot.speedY * SHOVES)
                if (shot.splits && field.shots.size + splits.size < 90) splits += splinter(shot)
            }
        }
        field.shots += splits
        field.shots.removeAll { it.life <= 0 || it.left <= 0 }
    }

    fun spines(arm: StormArmDomain, count: Int, targets: List<StormFoe>) {
        val all = if (field.night.hero == StormHeroDomain.MOSS) count + 1 else count
        when {
            arm.evolved -> {
                spin += 0.37f
                repeat(all) { index -> spine(arm, angle = spin + index * TURN / all) }
            }
            targets.isNotEmpty() -> repeat(all) { index ->
                val foe = targets[index % targets.size]
                val beside = (index - targets.size + 1).coerceAtLeast(0) * 0.16f
                spine(arm, angle = atan2(foe.y - field.y, foe.x - field.x) + beside)
            }
        }
    }

    /** Straight ahead, next to each other. Fatima throws behind her too. */
    fun forks(arm: StormArmDomain, count: Int) {
        forks(arm = arm, count = count, facing = field.facing)
        if (field.night.hero == StormHeroDomain.FATIMA) {
            forks(arm = arm, count = count, facing = field.facing + PI.toFloat())
        }
    }

    private fun forks(arm: StormArmDomain, count: Int, facing: Float) {
        val turn = if (arm.evolved) (dice.roll() - 0.5f) * 0.3f else 0f
        repeat(count) { index ->
            val aside = (index - (count - 1) / 2f) * FORK_ASIDE
            straight(
                weapon = StormWeaponDomain.FORKS,
                arm = arm,
                angle = facing + turn,
                speed = 400f,
                x = field.x - sin(facing) * aside,
                y = field.y + cos(facing) * aside,
            )
        }
    }

    /** Out to somebody and back again, through everybody on the way. */
    fun hangers(arm: StormArmDomain, count: Int, reach: Float, targets: List<StormFoe>) {
        val flight = field.rules.flight
        repeat(count) { index ->
            val foe = targets.getOrNull(index)
            val angle = foe?.let { atan2(it.y - field.y, it.x - field.x) } ?: (dice.roll() * TURN)
            shoot(
                StormShot(
                    weapon = StormWeaponDomain.HANGER,
                    radius = reach,
                    x = field.x,
                    y = field.y,
                    speedX = cos(angle) * 280 * flight,
                    speedY = sin(angle) * 280 * flight,
                    harm = StormWeaponTuning.harm(StormWeaponDomain.HANGER, arm),
                    left = THROUGH_EVERYONE,
                    life = 2.6f,
                    comesBack = 330f * flight,
                    spin = 12f,
                ),
            )
        }
    }

    fun marble(arm: StormArmDomain, reach: Float, harm: Float) {
        val angle = dice.roll() * TURN
        val speed = 260 * field.rules.flight
        shoot(
            StormShot(
                weapon = StormWeaponDomain.MARBLES,
                radius = reach,
                x = field.x,
                y = field.y,
                speedX = cos(angle) * speed,
                speedY = sin(angle) * speed,
                harm = harm,
                left = THROUGH_EVERYONE,
                life = StormWeaponTuning.stays(StormWeaponDomain.MARBLES, arm) * field.rules.stays,
                splits = arm.evolved,
            ),
        )
    }

    fun toast(arm: StormArmDomain, reach: Float, harm: Float, angle: Float) = shoot(
        StormShot(
            weapon = StormWeaponDomain.TOAST,
            radius = reach,
            x = field.x,
            y = field.y,
            speedX = field.rules.flight *
                if (arm.evolved) cos(angle) * 230 else (dice.roll() - 0.5f) * 190,
            speedY = field.rules.flight *
                if (arm.evolved) sin(angle) * 230 else -400 - dice.roll() * 70,
            harm = harm,
            left = THROUGH_EVERYONE,
            life = if (arm.evolved) 1.7f else 2.1f,
            falls = if (arm.evolved) 0f else 640f,
            spin = 8f,
        ),
    )

    fun breatheFire(seconds: Float) {
        fireIn -= seconds
        if (fireIn > 0) return
        fireIn = FIRE_WAIT
        val angle = field.facing + (dice.roll() - 0.5f) * 0.6f
        shoot(
            StormShot(
                weapon = null,
                radius = 13f,
                x = field.x,
                y = field.y,
                speedX = cos(angle) * 260,
                speedY = sin(angle) * 260,
                harm = FIRE_HARM * StormTuning.toughness(field.night.seconds),
                left = 3,
                life = 0.65f,
            ),
        )
    }

    private fun spine(arm: StormArmDomain, angle: Float) = straight(
        weapon = StormWeaponDomain.SPINES,
        arm = arm,
        angle = angle,
        speed = 325f,
        x = field.x,
        y = field.y,
    )

    private fun straight(
        weapon: StormWeaponDomain,
        arm: StormArmDomain,
        angle: Float,
        speed: Float,
        x: Float,
        y: Float,
    ) {
        val quick = speed * field.rules.flight
        shoot(
            StormShot(
                weapon = weapon,
                radius = StormWeaponTuning.reach(weapon, arm) * field.rules.reach,
                x = x,
                y = y,
                speedX = cos(angle) * quick,
                speedY = sin(angle) * quick,
                harm = StormWeaponTuning.harm(weapon, arm),
                left = StormWeaponTuning.pierces(arm),
                life = 1.2f,
                turn = angle,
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
}
