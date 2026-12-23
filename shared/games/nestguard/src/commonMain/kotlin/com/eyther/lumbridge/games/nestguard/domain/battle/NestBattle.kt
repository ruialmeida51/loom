package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.domain.model.FoeKindDomain
import com.eyther.lumbridge.games.nestguard.domain.model.GearDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HouseFixDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestNewsDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.SpotDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TrickDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TwistDomain
import kotlin.math.pow

private const val START_PAUSE = 1.6f
private const val WAVE_PAUSE = 1.5f
private const val FLOOR_PAUSE = 1.1f
private const val LOST_PAUSE = 2.2f
private const val HIT_FLASH = 0.12f
private const val BAD_HIT = 0.4f
private const val ECHO_HITS = 10

/**
 * The game itself: dust walks to the jar and the heroes stop it. It only moves on in [onFrame], so
 * a test can play hours of it in a second.
 */
class NestBattle(progress: NestProgressDomain, private val dice: Dice) {
    var progress: NestProgressDomain = progress
        private set(value) {
            field = value
            rules = NestRules(value)
        }
    var rules: NestRules = NestRules(progress)
        private set
    var layout: NestLayout = NestLayout.of(progress)
        private set
    var road: NestRoad = NestRoad(layout)
        private set

    private val standing = mutableListOf<NestGuardian>()
    val guardians: List<NestGuardian> get() = standing
    private val walking = mutableListOf<NestFoe>()
    val foes: List<NestFoe> get() = walking
    var lives: Int = NestTuning.LIVES
        private set

    // Seconds left of the light that slows everything down.
    var glow: Float = 0f
        private set

    // Below zero while the Duke breathes in, above while he breathes out.
    var gust: Float = 0f
        private set

    private val moves = NestMoves(battle = this, dice = dice)
    private val effects = mutableListOf<NestEffect>()
    private val news = mutableListOf<NestNewsDomain>()
    private val waiting = ArrayDeque<FoeKindDomain>()
    private var fighting = false
    private var pause = START_PAUSE
    private var untilNext = 0f
    private var waveSeconds = 0f
    private var breath = NestTuning.SNORE_SECONDS
    private var hits = 0

    init {
        enter(START_PAUSE)
    }

    // Pushing and waiting both lose to how fast a floor has become.
    internal val haste: Float
        get() {
            val climb = progress.climb
            if (climb == null || !climb.climbing) return 1f
            val floors = climb.floor.coerceAtMost(NestTuning.HASTE_FLOORS)
            val late = (waveSeconds - NestTuning.PATIENCE_SECONDS).coerceAtLeast(0f)
            return (1 + NestTuning.HASTE_PER_FLOOR * floors) * (1 + NestTuning.IMPATIENCE * late)
        }

    fun onFrame(seconds: Float) {
        if (progress.held) return
        glow = (glow - seconds).coerceAtLeast(0f)
        if (fighting) waveSeconds += seconds else waitForWave(seconds)
        openDoor(seconds)
        breathe(seconds)
        walk(seconds)
        for (guardian in standing) moves.onFrame(guardian, seconds, charging = fighting)
        sweepUp()
        when {
            lives <= 0 -> lose()
            fighting && waiting.isEmpty() && walking.isEmpty() -> win()
        }
    }

    /** Hands over what happened since the last call, to be shown. */
    fun takeEffects(): List<NestEffect> = effects.toList().also { effects.clear() }

    /** Hands over what happened since the last call, to be told in words. */
    fun takeNews(): List<NestNewsDomain> = news.toList().also { news.clear() }

    fun charged(hero: HeroDomain): Float =
        (guardian(hero)?.charge ?: 0f) / rules.chargeNeeded(hero)

    fun isReady(hero: HeroDomain): Boolean = charged(hero) >= 1f

    /** Sets off a big move. False when it is not ready or there is nobody to use it on. */
    fun onBigMove(hero: HeroDomain): Boolean {
        val guardian = guardian(hero) ?: return false
        if (!isReady(hero) || walking.isEmpty()) return false
        moves.bigMove(guardian = guardian, tapped = true)
        return true
    }

    /** False when there are not enough buttons. */
    fun onLevelUp(hero: HeroDomain): Boolean {
        val cost = rules.levelCost(hero)
        if (progress.buttons < cost) return false
        progress = progress
            .copy(buttons = progress.buttons - cost)
            .withHero(hero) { it.copy(level = it.level + 1) }
        guardian(hero)?.let { guardian ->
            guardian.kick = 1f
            effects += NestEffect.LevelUp(hero = hero, at = guardian.middle)
        }
        return true
    }

    /** Learns [trick], in place of the other one of its pair. */
    fun onTrick(trick: TrickDomain) {
        if (progress.hero(trick.hero).level < rules.trickLevel(trick.pair)) return
        progress = progress.withHero(trick.hero) { hero ->
            hero.copy(tricks = hero.tricks.filter { it.pair != trick.pair }.toSet() + trick)
        }
    }

    /** Puts [gear] on [hero], or takes it off again. Nobody else keeps it. */
    fun onGear(hero: HeroDomain, gear: GearDomain) {
        if (gear !in progress.found) return
        val wearer = progress.wearer(gear)
        val bare = if (wearer == null) {
            progress
        } else {
            progress.withHero(wearer) { it.copy(gear = it.gear - gear.slot) }
        }
        progress = if (wearer == hero) {
            bare
        } else {
            bare.withHero(hero) { it.copy(gear = it.gear + (gear.slot to gear)) }
        }
    }

    /** Moves a hero. Two heroes change places. False when nobody can stand there. */
    fun onMoved(hero: HeroDomain, spot: SpotDomain): Boolean {
        val guardian = guardian(hero) ?: return false
        val other = standing.firstOrNull { it.spot == spot && it !== guardian }
        if (!road.isBeside(spot)) return false
        other?.spot = guardian.spot
        guardian.spot = spot
        val spots = standing.associate { it.hero to it.spot }
        progress = progress.copy(spots = progress.spots + (layout.key to spots))
        return true
    }

    fun onHelper(helper: HelperDomain) {
        if (helper !in progress.offer) return
        val climb = progress.climb
        progress = if (climb != null && climb.climbing) {
            progress.copy(
                climb = climb.copy(helpers = climb.helpers + helper),
                offer = emptyList(),
            )
        } else {
            progress.copy(helpers = progress.helpers + helper, offer = emptyList())
        }
    }

    fun onSceneOver() {
        progress = progress.copy(scene = null)
    }

    fun onMended(fix: HouseFixDomain) {
        if (!progress.choosingFix || fix.room != progress.room) return
        progress = NestStory.mended(progress = progress, fix = fix)
        enter(START_PAUSE)
    }

    fun onSpringClean(twist: TwistDomain) {
        if (!progress.finished) return
        progress = NestStory.springCleaned(progress = progress, twist = twist)
        enter(START_PAUSE)
    }

    fun onClimb(climbing: Boolean) {
        progress = NestStory.climbed(progress = progress, climbing = climbing)
        enter(START_PAUSE)
    }

    fun onButtonsFound(buttons: Double) {
        progress = progress.copy(buttons = progress.buttons + buttons)
    }

    internal fun show(effect: NestEffect) {
        effects += effect
    }

    internal fun lightUp(seconds: Float) {
        glow = seconds
    }

    internal fun hit(foe: NestFoe, damage: Double, hero: HeroDomain) {
        if (foe.health <= 0) return
        var dealt = damage
        if (rules.landingTuning.echo) {
            hits++
            if (hits % ECHO_HITS == 0) {
                dealt *= 4
                foe.hurtBadly = BAD_HIT
            }
        }
        if (foe.isBoss) dealt *= againstBoss(hero)
        if (foe.slowed > 0 && rules.knows(TrickDomain.NIGHT_LIGHT)) dealt *= 1.3
        if (foe.marked > 0) dealt *= 1.2
        if (rules.wears(hero, GearDomain.SOCK) && dice.chance(LUCK)) dealt *= 2
        val sharp = hero == HeroDomain.MOSS && rules.knows(TrickDomain.SHARP_EYE)
        if (sharp && dice.chance(LUCK)) {
            dealt *= 3
            foe.hurtBadly = BAD_HIT
        }
        foe.health -= dealt
        foe.flash = HIT_FLASH
    }

    private fun againstBoss(hero: HeroDomain): Double {
        var part = BOSS_PLAN.pow(rules.helpers(HelperDomain.PLAN))
        if (rules.wears(hero, GearDomain.BOW)) part *= 1.5
        if (hero == HeroDomain.MOSS && rules.knows(TrickDomain.IN_BLOOM)) part *= 2
        return part
    }

    private fun guardian(hero: HeroDomain): NestGuardian? =
        standing.firstOrNull { it.hero == hero }

    // Looks at the room afresh. Big moves keep what they had gathered.
    private fun enter(seconds: Float) {
        layout = NestLayout.of(progress)
        road = NestRoad(layout)
        val charges = standing.associate { it.hero to it.charge }
        standing.clear()
        for (hero in progress.team) stand(hero = hero, charge = charges[hero] ?: 0f)
        rest(seconds)
    }

    private fun stand(hero: HeroDomain, charge: Float) {
        val spot = NestTeam(road = road, rules = rules).place(
            hero = hero,
            standing = standing,
            kept = progress.spots[layout.key]?.get(hero),
        )
        standing += NestGuardian(hero = hero, spot = spot).also { it.charge = charge }
    }

    private fun rest(seconds: Float) {
        walking.clear()
        waiting.clear()
        fighting = false
        pause = seconds
        lives = NestTuning.LIVES
        gust = 0f
    }

    private fun waitForWave(seconds: Float) {
        pause -= seconds
        if (pause > 0) return
        waiting += NestWave.foes(progress = progress, rules = rules)
        untilNext = FIRST_FOE
        waveSeconds = 0f
        breath = NestTuning.SNORE_SECONDS * FIRST_BREATH
        fighting = true
    }

    private fun openDoor(seconds: Float) {
        untilNext -= seconds
        while (waiting.isNotEmpty() && untilNext <= 0) {
            val kind = waiting.removeFirst()
            walking += NestFoe(
                kind = kind,
                fullHealth = NestWave.health(kind = kind, progress = progress, rules = rules),
                step = dice.roll() * STEP,
            )
            untilNext += NestWave.secondsApart(progress = progress, rules = rules)
        }
    }

    // The Duke sleeps at the bottom of the stairs. In, and all the dust slides back. Out, and it
    // slides on a little.
    private fun breathe(seconds: Float) {
        gust = 0f
        if (!progress.climbing || walking.isEmpty()) return
        breath -= seconds
        gust = when {
            breath > BREATH_STARTS || breath in BREATH_OUT..BREATH_TURNS -> 0f
            breath > BREATH_TURNS -> BREATH_IN_PULL
            else -> BREATH_OUT_PUSH
        }
        if (breath <= 0) breath = NestTuning.SNORE_SECONDS
    }

    private fun walk(seconds: Float) {
        val slowness = moves.slowness()
        val pace = pace()
        for (foe in walking) {
            foe.wear(seconds)
            val held = if (foe.isBoss) BOSS_STOPPED else 0f
            foe.distance += NestTuning.foe(foe.kind).speed * seconds * pace *
                (if (foe.slowed > 0) moves.slowed(foe, slowness) else 1f) *
                (if (foe.stopped > 0) held else 1f)
            if (gust != 0f && !foe.isBoss) push(foe = foe, by = -gust * seconds)
        }
        val arrived = walking.filter { it.distance >= road.length - JAR_EDGE }
        lives -= arrived.sumOf { foe -> if (foe.isBoss) NestTuning.LIVES else 1 }
        walking -= arrived.toSet()
    }

    internal fun push(foe: NestFoe, by: Float) {
        foe.distance = (foe.distance - by).coerceAtLeast(NestRoad.DOORSTEP)
    }

    private fun pace(): Float {
        var pace = 0.88f.pow(rules.helpers(HelperDomain.MAT)) * rules.landingTuning.pace * haste
        if (rules.mended(HouseFixDomain.FLOOR)) pace *= 0.9f
        if (progress.twist == TwistDomain.WINDY) pace *= 1.25f
        return pace
    }

    private fun sweepUp() {
        val beaten = walking.filter { it.health <= 0 }
        if (beaten.isEmpty()) return
        var earned = 0.0
        for (foe in beaten) {
            val extra = if (foe.swept && rules.knows(TrickDomain.DUSTPAN)) 1.5 else 1.0
            earned += NestTuning.foe(foe.kind).buttons * rules.buttonWorth * extra
            effects += NestEffect.FoeBeaten(kind = foe.kind, at = road.at(foe.distance))
        }
        walking -= beaten.toSet()
        progress = progress.copy(buttons = progress.buttons + earned)
    }

    private fun win() {
        val step = NestStory.won(progress = progress, rules = rules, dice = dice)
        progress = step.progress
        news += step.news
        if (NestLayout.of(progress) != layout) {
            enter(START_PAUSE)
            return
        }
        for (hero in progress.team) if (guardian(hero) == null) stand(hero = hero, charge = 0f)
        rest(if (progress.climbing) FLOOR_PAUSE else WAVE_PAUSE)
    }

    private fun lose() {
        val step = NestStory.lost(progress)
        progress = step.progress
        news += step.news
        enter(LOST_PAUSE)
    }

    private companion object {
        const val LUCK = 0.2f
        const val BOSS_PLAN = 1.35
        const val FIRST_FOE = 0.2f
        const val FIRST_BREATH = 0.6f
        const val BREATH_STARTS = 3.2f
        const val BREATH_TURNS = 1.9f
        const val BREATH_OUT = 1.1f
        const val BREATH_IN_PULL = -52f
        const val BREATH_OUT_PUSH = 26f
        const val BOSS_STOPPED = 0.6f
        const val JAR_EDGE = 8f
        const val STEP = 6f
    }
}
