package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.StormWeaponTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormArmDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormLootDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private const val TURN = 2 * PI.toFloat()
private const val DUCK_RADIUS = 13f
private const val DUCK_WAIT = 0.42f
private const val BEAM_WAIT = 0.12f
private const val BEAM_LENGTH = 300f
private const val BEAM_HARM = 19f
private const val POOL_WAIT = 0.4f
private const val POOL_FOLLOWS = 34f
private const val ROBOT_SPEED = 175f
private const val ROBOT_WAIT = 0.5f
private const val ROBOT_SUCKS = 46f
private const val ROBOT_PULLS = 0.3f
private const val ROBOT_LOST = 330f
private const val ROBOT_TIP = 0.02f

/** What keeps the hero company all the time: ducks, robots, beams of light and spilt coffee. */
internal class StormHelpers(
    private val field: StormField,
    private val dice: Dice,
    private val onHurt: StormHit,
) {
    private var beamWait = 0f
    private var orbit = 0f

    fun walk(seconds: Float) {
        val weapons = field.night.weapons
        val ducks = weapons[StormWeaponDomain.DUCKS]
        if (ducks != null) circle(ducks, seconds)
        val robot = weapons[StormWeaponDomain.ROBOT]
        if (robot != null) clean(robot, seconds)
        if (weapons[StormWeaponDomain.LIGHT]?.evolved == true) sweepBeams(seconds)
        burn(seconds)
    }

    /** Coffee, somewhere near. Espresso finds its own way back to whoever spilt it. */
    fun spill(arm: StormArmDomain, reach: Float, harm: Float) {
        if (field.pools.size >= StormTuning.MOST_POOLS) field.pools.removeFirst()
        val angle = dice.roll() * TURN
        val away = dice.between(from = 30f, to = 135f)
        field.pools += StormPool(
            x = field.x + cos(angle) * away,
            y = field.y + sin(angle) * away,
            reach = reach,
            evolved = arm.evolved,
            life = StormWeaponTuning.stays(StormWeaponDomain.PUDDLE, arm) * field.rules.stays,
            harm = harm,
        )
    }

    private fun burn(seconds: Float) {
        for (pool in field.pools) {
            pool.age += seconds
            pool.burnsIn -= seconds
            if (pool.evolved) {
                val away = field.distance(pool.x, pool.y) + 0.01f
                pool.x += (field.x - pool.x) / away * POOL_FOLLOWS * seconds
                pool.y += (field.y - pool.y) / away * POOL_FOLLOWS * seconds
            }
            if (pool.burnsIn > 0) continue
            pool.burnsIn = POOL_WAIT
            field.grid.near(x = pool.x, y = pool.y, reach = pool.reach) { foe, _ ->
                foe.slowLeft = POOL_WAIT
                onHurt(foe, pool.harm, 0f, 0f)
            }
        }
        field.pools.removeAll { it.age >= it.life }
    }

    private fun circle(arm: StormArmDomain, seconds: Float) {
        val rules = field.rules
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
                if (foe.duckedUntil > field.night.seconds) return@near
                foe.duckedUntil = field.night.seconds + DUCK_WAIT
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

    // It runs into whoever it has in mind, and takes the crumbs on the way.
    private fun clean(arm: StormArmDomain, seconds: Float) {
        val count = StormWeaponTuning.count(StormWeaponDomain.ROBOT, arm) + field.rules.extra
        while (field.robots.size < count) field.robots += StormRobot(x = field.x, y = field.y)
        val harm = StormWeaponTuning.harm(StormWeaponDomain.ROBOT, arm)
        for (robot in field.robots) {
            drive(robot, seconds)
            for (crumb in field.crumbs) {
                val near = hypot(crumb.x - robot.x, crumb.y - robot.y) < ROBOT_SUCKS
                if (near && crumb.pulled == 0f) crumb.pulled = ROBOT_PULLS
            }
            val reach = StormWeaponTuning.reach(StormWeaponDomain.ROBOT, arm)
            field.grid.near(x = robot.x, y = robot.y, reach = reach) { foe, _ ->
                if (foe == robot.target) robot.target = null
                if (foe.bumpedUntil > field.night.seconds) return@near
                foe.bumpedUntil = field.night.seconds + ROBOT_WAIT
                if (arm.evolved && dice.chance(ROBOT_TIP)) {
                    field.loot += StormLoot(StormLootDomain.BUTTON, x = foe.x, y = foe.y)
                }
                onHurt(foe, harm, (foe.x - robot.x) * 8, (foe.y - robot.y) * 8)
            }
        }
    }

    private fun drive(robot: StormRobot, seconds: Float) {
        val lost = field.distance(robot.x, robot.y) > ROBOT_LOST
        val gone = robot.target?.let { !it.alive || field.distance(it.x, it.y) > ROBOT_LOST }
        if (gone != false && field.foes.isNotEmpty()) robot.target = dice.pick(field.foes)
        val target = robot.target
        val toX = if (lost || target == null) field.x else target.x
        val toY = if (lost || target == null) field.y else target.y
        val across = toX - robot.x
        val down = toY - robot.y
        val away = hypot(across, down)
        if (away < 4) return
        robot.turnsLeft = across < 0
        robot.x += across / away * ROBOT_SPEED * field.rules.flight * seconds
        robot.y += down / away * ROBOT_SPEED * field.rules.flight * seconds
    }

    private fun sweepBeams(seconds: Float) {
        val rules = field.rules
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
}
