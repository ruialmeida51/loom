package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.duststorm.domain.StormWeaponTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormArmDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private const val TURN = 2 * PI.toFloat()
private const val IN_SIGHT_ACROSS = 200f
private const val IN_SIGHT_DOWN = 390f

/** Fires everything the hero carries, each when it is ready. */
internal class StormArms(
    private val field: StormField,
    private val dice: Dice,
    private val onHurt: StormHit,
) {
    private val thrown = StormThrown(field = field, dice = dice, onHurt = onHurt)
    private val helpers = StormHelpers(field = field, dice = dice, onHurt = onHurt)
    private val waits = mutableMapOf<StormWeaponDomain, Float>()
    private var side = 1
    private var turned = 0f

    fun fire(seconds: Float) {
        helpers.walk(seconds)
        if (field.fireFor > 0) thrown.breatheFire(seconds)
        for ((weapon, arm) in field.night.weapons) {
            if (isReady(weapon, arm, seconds)) use(weapon = weapon, arm = arm)
        }
    }

    fun fly(seconds: Float) = thrown.fly(seconds)

    /** A cushion takes the hit, if there is one, and everybody close by feels it instead. */
    fun takesHit(): Boolean {
        val arm = field.night.weapons[StormWeaponDomain.CUSHION]
        if (arm == null || field.cushions == 0) return false
        field.cushions--
        val reach = StormWeaponTuning.reach(StormWeaponDomain.CUSHION, arm) * field.rules.reach
        puff(StormWeaponDomain.CUSHION, arm = arm, reach = reach, life = 0.4f)
        val harm = StormWeaponTuning.harm(StormWeaponDomain.CUSHION, arm)
        field.grid.near(x = field.x, y = field.y, reach = reach) { foe, distance ->
            val push = 520 / (distance + 1)
            onHurt(foe, harm, (foe.x - field.x) * push, (foe.y - field.y) * push)
        }
        return true
    }

    // What is always there, such as the ducks, has nothing to wait for.
    private fun isReady(
        weapon: StormWeaponDomain,
        arm: StormArmDomain,
        seconds: Float,
    ): Boolean {
        val wait = StormWeaponTuning.wait(weapon, arm)
        val left = (waits[weapon] ?: 0f) - seconds
        val ready = wait > 0 && left <= 0
        waits[weapon] = if (ready) wait * field.rules.wait else left
        return ready
    }

    private fun use(weapon: StormWeaponDomain, arm: StormArmDomain) {
        val rules = field.rules
        val harm = StormWeaponTuning.harm(weapon, arm)
        val count = StormWeaponTuning.count(weapon, arm) + rules.extra
        val reach = StormWeaponTuning.reach(weapon, arm) * rules.reach
        when (weapon) {
            StormWeaponDomain.SPINES -> thrown.spines(arm, count, targets = closest(count))
            StormWeaponDomain.STEAM -> repeat(count) { steam(arm, reach, harm) }
            StormWeaponDomain.LIGHT -> light(reach, harm)
            StormWeaponDomain.BROOM -> sweep(arm, reach, harm)
            StormWeaponDomain.MARBLES -> repeat(count) { thrown.marble(arm, reach, harm) }
            StormWeaponDomain.TOAST -> repeat(count) { index ->
                thrown.toast(arm, reach, harm, angle = index * TURN / count)
            }
            StormWeaponDomain.FORKS -> thrown.forks(arm, count)
            StormWeaponDomain.HANGER -> thrown.hangers(arm, count, reach, closest(count))
            StormWeaponDomain.PUDDLE -> repeat(count) { helpers.spill(arm, reach, harm) }
            StormWeaponDomain.CUSHION ->
                field.cushions = (field.cushions + 1).coerceAtMost(count)
            StormWeaponDomain.ALARM -> ring(arm, harm)
            StormWeaponDomain.TORCH -> shine(arm, count, reach, harm)
            StormWeaponDomain.DUCKS, StormWeaponDomain.ROBOT -> Unit
        }
    }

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
            life = if (arm.evolved) 1.3f else 0.55f,
        )
        field.grid.near(x = x, y = y, reach = reach) { foe, distance ->
            val push = 60 / (distance + 1)
            onHurt(foe, harm, (foe.x - x) * push, (foe.y - y) * push)
        }
    }

    private fun light(reach: Float, harm: Float) =
        field.grid.near(x = field.x, y = field.y, reach = reach) { foe, _ ->
            foe.slowLeft = 0.6f
            onHurt(foe, harm, 0f, 0f)
        }

    private fun sweep(arm: StormArmDomain, reach: Float, harm: Float) {
        side = -side
        puff(StormWeaponDomain.BROOM, arm = arm, reach = reach, life = 0.3f)
        field.grid.near(x = field.x, y = field.y, reach = reach) { foe, distance ->
            if (!arm.evolved && (foe.x - field.x) * side < -14) return@near
            val push = 420 / (distance + 1)
            onHurt(foe, harm, (foe.x - field.x) * push, (foe.y - field.y) * push)
        }
    }

    // Everybody in sight hears it.
    private fun ring(arm: StormArmDomain, harm: Float) {
        val stays = StormWeaponTuning.stays(StormWeaponDomain.ALARM, arm) * field.rules.stays
        val reach = StormWeaponTuning.reach(StormWeaponDomain.ALARM, arm)
        puff(StormWeaponDomain.ALARM, arm = arm, reach = reach, life = 0.7f)
        field.effects += StormEffect.Rang
        for (foe in inSight()) {
            foe.stoppedLeft = maxOf(foe.stoppedLeft, stays)
            onHurt(foe, harm, (foe.x - field.x) * 0.6f, (foe.y - field.y) * 0.6f)
        }
    }

    // One cone where the hero looks, and the others spread around them.
    private fun shine(arm: StormArmDomain, count: Int, reach: Float, harm: Float) {
        if (arm.evolved) turned += 0.7f
        val stays = StormWeaponTuning.stays(StormWeaponDomain.TORCH, arm) * field.rules.stays
        repeat(count) { index ->
            val facing = field.facing + turned + index * TURN / count
            puff(
                weapon = StormWeaponDomain.TORCH,
                arm = arm,
                reach = reach,
                life = 0.45f,
                facing = facing,
            )
            field.grid.near(x = field.x, y = field.y, reach = reach) { foe, distance ->
                val across = (foe.x - field.x) * cos(facing) + (foe.y - field.y) * sin(facing)
                val inside = across > distance * cos(StormWeaponTuning.TORCH_WIDE) ||
                    distance < foe.radius
                if (!inside) return@near
                foe.stoppedLeft = maxOf(foe.stoppedLeft, stays)
                onHurt(foe, harm, 0f, 0f)
            }
        }
    }

    private fun puff(
        weapon: StormWeaponDomain,
        arm: StormArmDomain,
        reach: Float,
        life: Float,
        facing: Float = field.facing,
    ) {
        field.puffs += StormPuff(
            weapon = weapon,
            evolved = arm.evolved,
            x = field.x,
            y = field.y,
            reach = reach,
            life = life,
            side = side,
            facing = facing,
        )
    }

    private fun inSight(): List<StormFoe> = field.foes.filter { foe ->
        foe.alive &&
            abs(foe.x - field.x) < IN_SIGHT_ACROSS &&
            abs(foe.y - field.y) < IN_SIGHT_DOWN
    }

    private fun closest(count: Int): List<StormFoe> =
        inSight().sortedBy { foe -> field.distance(foe.x, foe.y) }.take(count)
}
