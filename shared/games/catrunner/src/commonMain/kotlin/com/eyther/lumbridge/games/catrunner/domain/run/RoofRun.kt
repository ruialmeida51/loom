package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.PlaceTuning
import com.eyther.lumbridge.games.catrunner.domain.PowerTuning
import com.eyther.lumbridge.games.catrunner.domain.RunTuning
import com.eyther.lumbridge.games.catrunner.domain.model.CatDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ChaseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LooseThingDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerLeftDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunCountsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunGearDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import kotlin.math.abs
import kotlin.math.hypot

private const val SEEN_AHEAD = 2_400f
private const val KEPT_BEHIND = 1_000f
private const val NEAR = 60f
private const val TOO_LOW = 170f
private const val PIGEON_NEEDS_FALL = 60f
private const val LOOT_WIDTH = 22f
private const val LOOT_HEIGHT = 28f
private const val FISH_REACH = 28f
private const val POWER_REACH = 40f
private const val WORTH_TELLING = 3

/**
 * One run over the roofs, in fixed steps, so the same presses always end the same way.
 *
 * @param place where it stays the whole time.
 * @param gear what it is set off with.
 */
class RoofRun(
    seed: Int,
    val place: PlaceDomain = PlaceDomain.ROOFTOPS,
    private val gear: RunGearDomain = RunGearDomain(),
) {
    private val builder = RoofBuilder(seed = seed, place = place)
    private val powersLeft = PowersLeft(gear)
    private val ahead = mutableListOf<RoofDomain>()
    private val scattered = mutableListOf<LooseThingDomain>()
    private val news = mutableListOf<RunNewsDomain>()
    private val headStartEnds = gear.headStart * RunTuning.METRE
    private var owed = 0f
    private var hurt = 0f
    private var before = CatDomain()

    val roofs: List<RoofDomain> get() = ahead
    val loose: List<LooseThingDomain> get() = scattered
    val powers: List<PowerLeftDomain> get() = powersLeft.all

    // How long it has lasted.
    var seconds: Float = 0f
        private set

    var cat: CatDomain = CatDomain()
        private set

    // Where to draw it: between two steps when a frame falls there, so that it never stutters.
    val seen: CatDomain
        get() {
            val part = (owed / RunTuning.STEP).coerceIn(0f, 1f)
            return cat.copy(
                x = before.x + (cat.x - before.x) * part,
                y = before.y + (cat.y - before.y) * part,
            )
        }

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

    // Seconds until it ends, of comboHolds.
    var comboLeft: Float = 0f
        private set

    val comboHolds: Float get() = RunTuning.COMBO_HOLDS + gear.perks.combo

    // Null unless somebody is after it.
    var chase: ChaseDomain? = null
        private set

    val over: Boolean get() = lives <= 0

    init {
        add(builder.first())
        buildAhead()
        if (gear.perks.shielded) powersLeft.start(PowerDomain.SHIELD)
    }

    /** Whether [power] is at work right now. */
    fun has(power: PowerDomain): Boolean = when (power) {
        PowerDomain.DASH -> cat.dashes
        else -> powersLeft.has(power)
    }

    fun takeNews(): List<RunNewsDomain> = news.toList().also { news.clear() }

    fun onPress() {
        cat = cat.copy(held = true, wants = RunTuning.EARLY_JUMP)
    }

    fun onRelease() {
        cat = cat.copy(held = false)
    }

    fun advance(seconds: Float) {
        owed += seconds
        while (owed >= RunTuning.STEP && !over) {
            owed -= RunTuning.STEP
            step()
        }
    }

    private fun step() {
        seconds += RunTuning.STEP
        wearOff()
        before = cat
        speed = speedNow()
        cat = before.stepped(speed = speed, roofs = ahead, seconds = seconds)
        points += speed * RunTuning.STEP / RunTuning.METRE
        counts = counts.copy(metres = (cat.x / RunTuning.METRE).toInt())
        tellAboutJumps()
        catchFall()
        for (roof in ahead) {
            val near = roof.x < cat.x + NEAR && roof.end > cat.x - NEAR
            if (near) for (obstacle in roof.obstacles) meet(obstacle, roof)
        }
        scattered.removeAll(::isTaken)
        followChase()
        buildAhead()
    }

    private fun speedNow(): Float {
        val faster = when {
            cat.x < headStartEnds -> PowerTuning.HEAD_START_SPEED
            cat.dashes -> PowerTuning.DASH_SPEED
            else -> 1f
        }
        return speedAt(cat.x) * (1 - hurt * (1 - RunTuning.HURT_SPEED)) * faster
    }

    private fun wearOff() {
        hurt = (hurt - RunTuning.STEP / RunTuning.HURT_WEARS_OFF).coerceAtLeast(0f)
        safeFor = (safeFor - RunTuning.STEP).coerceAtLeast(0f)
        powersLeft.wearOff(RunTuning.STEP)
        usePowers()
        if (combo == 0) return
        comboLeft -= RunTuning.STEP
        if (comboLeft > 0) return
        if (combo > WORTH_TELLING) news += RunNewsDomain.ComboEnded(combo)
        combo = 0
    }

    private fun usePowers() {
        val mostAirJumps = if (has(PowerDomain.SPRINGS)) PowerTuning.SPRING_JUMPS else 1
        if (mostAirJumps != cat.mostAirJumps) {
            cat = cat.copy(mostAirJumps = mostAirJumps, airJumps = mostAirJumps)
        }
        val dashes = powersLeft.has(PowerDomain.DASH) || cat.x < headStartEnds
        if (dashes == cat.dashes) return
        if (!dashes && !canStopDashing()) return
        if (!dashes) safeFor = maxOf(safeFor, PowerTuning.SAFE_AFTER_DASH)
        cat = cat.copy(dashes = dashes)
    }

    // Not in the middle of a jump, on a step or right before an edge.
    private fun canStopDashing(): Boolean {
        val roof = ahead.under(cat.x) ?: return false
        val solid = roof.kind == RoofKindDomain.ROOF || roof.kind == RoofKindDomain.ICE
        return cat.onRoof && solid && roof.end - cat.x > speedAt(cat.x) * PowerTuning.DASH_NEEDS
    }

    private fun tellAboutJumps() {
        if (cat.airJumps < before.airJumps) news += RunNewsDomain.JumpedAgain
        if (cat.onRoof && !before.onRoof) news += RunNewsDomain.Landed
        if (cat.bounces > before.bounces) news += RunNewsDomain.Bounced
    }

    private fun catchFall() {
        if (cat.carried) return
        val floor = ahead.under(cat.x)?.y ?: ahead.bridgeAt(x = cat.x, seconds = seconds) ?: 0f
        if (cat.y <= floor + TOO_LOW) return
        hurt(fell = true)
        cat = cat.copy(carried = true, dashes = false)
    }

    private fun meet(obstacle: ObstacleDomain, roof: RoofDomain) {
        if (obstacle.gone || cat.carried || !obstacle.isReachedBy(cat)) return
        val top = roof.y - obstacle.kind.height
        when {
            obstacle.isBehind(cat) -> leaveBehind(obstacle = obstacle, top = top)
            obstacle.isHitBy(cat = cat, floor = roof.y) -> hit(obstacle = obstacle, roof = roof)
            obstacle.kind.under == 0f -> {
                val room = top - cat.y
                obstacle.clearance = minOf(obstacle.clearance ?: room, room)
            }
        }
    }

    private fun leaveBehind(obstacle: ObstacleDomain, top: Float) {
        val clearance = obstacle.clearance ?: return
        if (obstacle.passed || !obstacle.kind.hurts) return
        obstacle.passed = true
        if (clearance >= RunTuning.CLOSE) return
        counts = counts.copy(closeShaves = counts.closeShaves + 1)
        score(RunTuning.CLOSE_POINTS)
        news += RunNewsDomain.CloseShave(x = obstacle.x, y = top)
    }

    private fun hit(obstacle: ObstacleDomain, roof: RoofDomain) {
        val landsOn = obstacle.kind == ObstacleKindDomain.PIGEON && cat.fall > PIGEON_NEEDS_FALL
        when {
            cat.dashes -> {
                obstacle.gone = true
                smash(x = obstacle.x, y = roof.y, loot = null)
            }
            landsOn -> {
                obstacle.gone = true
                cat = cat.copy(
                    fall = -RunTuning.PIGEON_BOUNCE,
                    jumps = false,
                    onRoof = false,
                    airFor = 1f,
                    airJumps = cat.mostAirJumps,
                )
                counts = counts.copy(pigeons = counts.pigeons + 1)
                score(RunTuning.PIGEON_POINTS)
                news += RunNewsDomain.PigeonLandedOn(x = obstacle.x, y = roof.y)
            }
            !obstacle.kind.hurts -> {
                obstacle.gone = true
                news += RunNewsDomain.PigeonLeft(x = obstacle.x, y = roof.y)
            }
            safeFor <= 0 -> {
                obstacle.gone = true
                hurt(fell = false)
            }
        }
    }

    private fun isTaken(thing: LooseThingDomain): Boolean {
        val taken = when (val what = thing.what) {
            is LooseDomain.Breakable -> {
                // A dash leaves nothing standing, whatever height it is at.
                val height = if (cat.dashes) PowerTuning.DASH_REACH else LOOT_HEIGHT
                val smashed = abs(thing.x - cat.x) < LOOT_WIDTH &&
                    cat.y > thing.y - height && cat.y < thing.y + 4
                if (smashed) smash(x = thing.x, y = thing.y, loot = what.loot)
                smashed
            }
            is LooseDomain.Fish -> isCaught(fish = thing, worth = 1)
            is LooseDomain.GoldenFish ->
                isCaught(fish = thing, worth = RunTuning.GOLDEN_WORTH + gear.perks.golden)
            is LooseDomain.Power -> {
                val reached = distance(thing) < POWER_REACH
                if (reached) take(what.power)
                reached
            }
        }
        return taken || thing.x < cat.x - KEPT_BEHIND
    }

    private fun isCaught(fish: LooseThingDomain, worth: Int): Boolean {
        val distance = distance(fish)
        if (distance >= FISH_REACH) {
            if (distance < reach()) pull(fish = fish, distance = distance)
            return false
        }
        counts = counts.copy(fish = counts.fish + worth)
        points += RunTuning.FISH_POINTS * worth
        news += RunNewsDomain.FishCaught(x = fish.x, y = fish.y, worth = worth)
        return true
    }

    private fun reach(): Float = when {
        has(PowerDomain.MAGNET) -> PowerTuning.MAGNET_REACH * (1 + gear.perks.reach)
        cat.dashes -> PowerTuning.DASH_REACH
        else -> 0f
    }

    // To the middle of the cat, not its feet.
    private fun distance(thing: LooseThingDomain): Float =
        hypot(cat.x + 6 - thing.x, cat.y - 18 - thing.y)

    private fun pull(fish: LooseThingDomain, distance: Float) {
        // Never slower than the cat, or it would leave them behind.
        val part = (PowerTuning.MAGNET_PULL + speed) * RunTuning.STEP / distance
        fish.x += (cat.x + 6 - fish.x) * part.coerceAtMost(1f)
        fish.y += (cat.y - 18 - fish.y) * part.coerceAtMost(1f)
    }

    private fun take(power: PowerDomain) {
        powersLeft.start(power)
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
        comboLeft = comboHolds
        counts = counts.copy(bestCombo = maxOf(counts.bestCombo, combo))
        points += worth * combo.coerceAtMost(RunTuning.MOST_COMBO)
    }

    private fun hurt(fell: Boolean) {
        safeFor = RunTuning.SAFE_AFTER
        if (has(PowerDomain.SHIELD)) {
            powersLeft.stop(PowerDomain.SHIELD)
            news += RunNewsDomain.ShieldBurst
            return
        }
        lives--
        hurt = 1f
        chase = chase?.let { it.copy(mistakes = it.mistakes + 1) }
        news += RunNewsDomain.Hurt(fell)
    }

    private fun followChase() {
        val roof = ahead.under(cat.x) ?: return
        val current = chase
        when {
            roof.chased && current == null -> {
                chase = ChaseDomain(roof.section)
                news += RunNewsDomain.ChaseBegan(roof.section)
            }
            !roof.chased && current != null && !over -> {
                chase = null
                getAway(current)
            }
        }
    }

    private fun getAway(chase: ChaseDomain) {
        val clean = chase.mistakes == 0
        val pays = PlaceTuning.ESCAPE_PAYS + chase.index * PlaceTuning.ESCAPE_PAYS_MORE
        val pay = pays.coerceAtMost(PlaceTuning.ESCAPE_PAYS_MOST) * (if (clean) 2 else 1) *
            (1 + gear.perks.escape)
        counts = counts.copy(
            fish = counts.fish + pay.toInt(),
            escapes = counts.escapes + 1,
        )
        news += RunNewsDomain.GotAway(index = chase.index, pay = pay.toInt(), clean = clean)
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
