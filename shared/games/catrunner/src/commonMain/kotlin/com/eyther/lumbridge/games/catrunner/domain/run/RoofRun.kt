package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.RunTuning
import com.eyther.lumbridge.games.catrunner.domain.model.CatDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseThingDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunCountsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunNewsDomain
import kotlin.math.abs
import kotlin.math.hypot
import kotlinx.coroutines.flow.toList

private const val SEEN_AHEAD = 1_800f
private const val KEPT_BEHIND = 500f
private const val HALF_CAT = 15f
private const val NEAR = 60f
private const val TOO_LOW = 330f
private const val SET_DOWN_ABOVE = 90f
private const val STILL_ON_TOP = 5f
private const val PIGEON_NEEDS_FALL = 60f
private const val LOOT_WIDTH = 22f
private const val LOOT_HEIGHT = 28f
private const val FISH_REACH = 28f
private const val POWER_REACH = 38f
private const val TUNA_REACH = 150f
private const val TUNA_PULL = 620f
private const val WORTH_TELLING = 3

/** One run over the roofs, in fixed steps, so the same presses always end the same way. */
class RoofRun(seed: Int) {
    private val builder = RoofBuilder(seed)
    private val ahead = mutableListOf<RoofDomain>()
    private val scattered = mutableListOf<LooseThingDomain>()
    private val news = mutableListOf<RunNewsDomain>()
    private var owed = 0f
    private var hurt = 0f

    val roofs: List<RoofDomain> get() = ahead
    val loose: List<LooseThingDomain> get() = scattered

    var cat: CatDomain = CatDomain()
        private set

    var speed: Float = RunTuning.FIRST_SPEED
        private set

    var counts: RunCountsDomain = RunCountsDomain()
        private set

    var points: Double = 0.0
        private set

    var lives: Int = RunTuning.LIVES
        private set

    // Seconds in which nothing hurts, after something did.
    var safeFor: Float = 0f
        private set

    var combo: Int = 0
        private set

    var comboLeft: Float = 0f
        private set

    var tunaLeft: Float = 0f
        private set

    var catnipLeft: Float = 0f
        private set

    var hasUmbrella: Boolean = false
        private set

    val over: Boolean get() = lives <= 0

    init {
        add(builder.first())
        buildAhead()
    }

    fun takeNews(): List<RunNewsDomain> = news.toList().also { news.clear() }

    fun onPress() {
        cat = cat.copy(held = true, wants = RunTuning.EARLY_JUMP)
    }

    fun onRelease() {
        cat = cat.copy(held = false, holdLeft = 0f)
    }

    fun advance(seconds: Float) {
        owed += seconds
        while (owed >= RunTuning.STEP && !over) {
            owed -= RunTuning.STEP
            step()
        }
    }

    private fun step() {
        wearOff()
        val slowed = 1 - hurt * (1 - RunTuning.HURT_SPEED)
        val faster = if (catnipLeft > 0) RunTuning.CATNIP_SPEED else 1f
        speed = speedAt(cat.x) * slowed * faster
        val before = cat
        cat = before.stepped(speed = speed, roofs = ahead)
        points += speed * RunTuning.STEP / RunTuning.METRE
        counts = counts.copy(metres = (cat.x / RunTuning.METRE).toInt())
        if (before.secondJump && !cat.secondJump) news += RunNewsDomain.JumpedAgain
        if (cat.onRoof && !before.onRoof) news += RunNewsDomain.Landed
        catchFall()
        for (roof in ahead) {
            val near = roof.x < cat.x + NEAR && roof.end > cat.x - NEAR
            if (near) for (obstacle in roof.obstacles) meet(obstacle, roof)
        }
        scattered.removeAll(::isTaken)
        buildAhead()
    }

    private fun wearOff() {
        hurt = (hurt - RunTuning.STEP / RunTuning.HURT_WEARS_OFF).coerceAtLeast(0f)
        safeFor = (safeFor - RunTuning.STEP).coerceAtLeast(0f)
        tunaLeft = (tunaLeft - RunTuning.STEP).coerceAtLeast(0f)
        // Never in the middle of a jump, which would then fall short.
        if (cat.onRoof || catnipLeft > RunTuning.STEP) {
            catnipLeft = (catnipLeft - RunTuning.STEP).coerceAtLeast(0f)
        }
        if (combo == 0) return
        comboLeft -= RunTuning.STEP
        if (comboLeft > 0) return
        if (combo > WORTH_TELLING) news += RunNewsDomain.ComboEnded(combo)
        combo = 0
    }

    private fun catchFall() {
        val under = ahead.under(cat.x)
        if (cat.y <= (under?.y ?: 0f) + TOO_LOW) return
        if (hasUmbrella) {
            hasUmbrella = false
            safeFor = RunTuning.SAFE_AFTER
            news += RunNewsDomain.UmbrellaOpened
        } else {
            hurt(fell = true)
        }
        val next = ahead.first { it.end > cat.x + NEAR }
        cat = cat.copy(
            x = maxOf(cat.x, next.x + 20),
            y = next.y - SET_DOWN_ABOVE,
            fall = 0f,
            airFor = 1f,
            secondJump = true,
        )
    }

    private fun meet(obstacle: ObstacleDomain, roof: RoofDomain) {
        if (obstacle.gone) return
        val top = roof.y - obstacle.kind.height
        val reached = cat.x + HALF_CAT > obstacle.x
        val left = cat.x - HALF_CAT >= obstacle.x + obstacle.kind.width
        when {
            !reached -> Unit
            left -> leaveBehind(obstacle = obstacle, top = top)
            cat.y > top + STILL_ON_TOP && cat.y <= roof.y + 1 ->
                hit(obstacle = obstacle, roof = roof)
            else -> {
                val room = top - cat.y
                obstacle.clearance = minOf(obstacle.clearance ?: room, room)
            }
        }
    }

    private fun leaveBehind(obstacle: ObstacleDomain, top: Float) {
        val clearance = obstacle.clearance ?: return
        if (obstacle.passed) return
        obstacle.passed = true
        if (clearance >= RunTuning.CLOSE) return
        counts = counts.copy(closeShaves = counts.closeShaves + 1)
        score(RunTuning.CLOSE_POINTS)
        news += RunNewsDomain.CloseShave(x = obstacle.x, y = top)
    }

    private fun hit(obstacle: ObstacleDomain, roof: RoofDomain) {
        val landsOn = obstacle.kind == ObstacleKindDomain.PIGEON && cat.fall > PIGEON_NEEDS_FALL
        when {
            catnipLeft > 0 -> {
                obstacle.gone = true
                smash(x = obstacle.x, y = roof.y, loot = null)
            }
            landsOn -> {
                obstacle.gone = true
                cat = cat.copy(
                    fall = -RunTuning.PIGEON_BOUNCE,
                    holdLeft = 0f,
                    onRoof = false,
                    airFor = 1f,
                    secondJump = true,
                )
                counts = counts.copy(pigeons = counts.pigeons + 1)
                score(RunTuning.PIGEON_POINTS)
                news += RunNewsDomain.PigeonLandedOn(x = obstacle.x, y = roof.y)
            }
            safeFor <= 0 -> {
                obstacle.gone = true
                hurt(fell = false)
            }
        }
    }

    private fun isTaken(thing: LooseThingDomain): Boolean = when (val what = thing.what) {
        is LooseDomain.Breakable -> {
            val smashed = abs(thing.x - cat.x) < LOOT_WIDTH &&
                cat.y > thing.y - LOOT_HEIGHT && cat.y < thing.y + 4
            if (smashed) smash(x = thing.x, y = thing.y, loot = what.loot)
            smashed || thing.x < cat.x - KEPT_BEHIND
        }
        is LooseDomain.Fish -> {
            val caught = distance(thing) < FISH_REACH
            when {
                caught -> catchFish(thing)
                tunaLeft > 0 -> pull(thing)
            }
            caught || thing.x < cat.x - KEPT_BEHIND
        }
        is LooseDomain.Power -> {
            val taken = distance(thing) < POWER_REACH
            if (taken) take(what.power)
            taken || thing.x < cat.x - KEPT_BEHIND
        }
    }

    private fun catchFish(fish: LooseThingDomain) {
        counts = counts.copy(fish = counts.fish + 1)
        points += RunTuning.FISH_POINTS
        news += RunNewsDomain.FishCaught(x = fish.x, y = fish.y)
    }

    // To the middle of the cat, not its feet.
    private fun distance(thing: LooseThingDomain): Float =
        hypot(cat.x + 6 - thing.x, cat.y - 18 - thing.y)

    private fun pull(thing: LooseThingDomain) {
        val distance = distance(thing)
        if (distance > TUNA_REACH) return
        val part = TUNA_PULL * RunTuning.STEP / distance
        thing.x += (cat.x + 6 - thing.x) * part
        thing.y += (cat.y - 18 - thing.y) * part
    }

    private fun take(power: PowerDomain) {
        when (power) {
            PowerDomain.TUNA -> tunaLeft = RunTuning.TUNA_LASTS
            PowerDomain.CATNIP -> catnipLeft = RunTuning.CATNIP_LASTS
            PowerDomain.UMBRELLA -> hasUmbrella = true
        }
        news += RunNewsDomain.PowerTaken(power)
    }

    private fun smash(x: Float, y: Float, loot: LootDomain?) {
        counts = counts.copy(
            smashed = counts.smashed + 1,
            loot = if (loot == null) {
                counts.loot
            } else {
                counts.loot + (loot to (counts.loot[loot] ?: 0) + 1)
            },
        )
        score(RunTuning.SMASH_POINTS)
        news += RunNewsDomain.Smashed(x = x, y = y, loot = loot)
    }

    private fun score(worth: Int) {
        combo++
        comboLeft = RunTuning.COMBO_HOLDS
        counts = counts.copy(bestCombo = maxOf(counts.bestCombo, combo))
        points += worth * combo.coerceAtMost(RunTuning.MOST_COMBO)
    }

    private fun hurt(fell: Boolean) {
        lives--
        safeFor = RunTuning.SAFE_AFTER
        hurt = 1f
        news += RunNewsDomain.Hurt(fell)
    }

    private fun buildAhead() {
        while (ahead.last().end < cat.x + SEEN_AHEAD) add(builder.next(ahead.last()))
        while (ahead[1].x < cat.x - KEPT_BEHIND) ahead.removeAt(0)
    }

    private fun add(built: BuiltRoof) {
        ahead += built.roof
        scattered += built.loose
    }
}
