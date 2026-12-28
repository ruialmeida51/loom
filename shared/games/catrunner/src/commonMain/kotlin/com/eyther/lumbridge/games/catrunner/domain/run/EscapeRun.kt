package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.FeelTuning
import com.eyther.lumbridge.games.catrunner.domain.model.level.EscapeNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.HomeTaleDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.LevelDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.LevelThingDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.RunPhaseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.SeenRunDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.StandDomain

private const val NEXT_FROM = 4f
private const val GRABS_AT = 44f
private const val GRAB_SECONDS = 0.3f
private const val GRAB_ARC = 90f
private const val GRAB_THROWS = 120f
private const val GRAB_PAUSE = 0.14f
private const val CAUGHT_BEHIND = 16f
private const val LIFTED = 40f
private const val LIFTS = 9f
private const val REACHES = 10f
private const val TUMBLES = 420f
private const val LOST_SECONDS = 0.55f
private const val FIRST_TRY_FROM = 140f
private const val HOME_LANDING = 26f
private const val HOME_ARC = 528f
private const val HOME_RISES = 200f
private const val HOME_LANDS_WITH = 300f
private const val SLOWS_DOWN = 5f
private const val SLOWEST = 14f
private const val CLOSE_ENOUGH = 0.5f

/**
 * One way home from the fishmonger, without a screen and in fixed steps. The player only presses,
 * lets go and swipes down. Whoever is caught goes on from the last lantern, as often as it takes.
 */
class EscapeRun private constructor(private val state: EscapeState) {
    constructor(level: LevelDomain, gear: EscapeGear = EscapeGear()) :
        this(EscapeState(level = level, gear = gear))

    private val hits = CatHits(state)
    private val moves = CatMoves(state = state, hits = hits)
    private var kept = Kept(fish = 0, gone = emptySet(), secrets = emptySet())
    private var jumpedFrom = 0f
    private var before = now()

    // Time that is not yet enough for a step.
    private var unspent = 0f

    val level: LevelDomain get() = state.level
    val cat: EscapingCat get() = state.cat
    val chaser: Chaser get() = state.chaser
    val phase: RunPhaseDomain get() = state.phase
    val phaseSeconds: Float get() = state.phaseSeconds
    val wasCaught: Boolean get() = state.caught
    val fish: Int get() = state.fish
    val secrets: Set<Int> get() = state.secrets
    val lantern: Int get() = state.lantern
    val isClean: Boolean get() = state.clean

    // Where everybody is between two steps, so that nothing stutters on a fast screen.
    val seen: SeenRunDomain get() = before.towards(now(), unspent / FeelTuning.STEP)
    val tale: HomeTaleDomain get() = HomeTaleDomain(fish = fish, secrets = level.secrets)

    // Home, counted, and the thing is in pieces.
    val isOver: Boolean get() = phase == RunPhaseDomain.HOME && phaseSeconds > tale.endsAt

    init {
        cat.bubble = state.gear.bubble
    }

    fun isGone(thing: LevelThingDomain): Boolean = thing.index in state.gone

    fun isBroken(ledge: StandDomain): Boolean = ledge in state.broken

    /** The next thing that hurts. */
    fun nextDanger(): LevelThingDomain? = level.things.firstOrNull { thing ->
        thing.kind.hurts && thing.x > cat.x + NEXT_FROM && !isGone(thing)
    }

    /** How far a crate has flown, from 0 to 1. Null before it is thrown. */
    fun crateFlown(crate: LevelThingDomain): Float? = state.crateFlown(crate)

    /** What happened since the last call. */
    fun takeNews(): List<EscapeNewsDomain> = state.news.toList().also { state.news.clear() }

    /** A second run that goes its own way from here. The tests try every way with it. */
    fun copy(): EscapeRun = EscapeRun(state.copy()).also { copy ->
        copy.kept = kept
        copy.jumpedFrom = jumpedFrom
    }

    fun onPress() {
        when (phase) {
            RunPhaseDomain.READY -> {
                state.goTo(RunPhaseDomain.GRABBING)
                state.news += EscapeNewsDomain.Leapt
            }
            RunPhaseDomain.RUNNING -> with(cat) {
                held = true
                swiped = false
                jumpWanted = FeelTuning.EARLY
                sincePress = 0f
                couldDash = if (onFeet) 1 else dashes
            }
            else -> Unit
        }
    }

    fun onRelease() {
        cat.held = false
    }

    fun onSwipeDown() {
        if (phase != RunPhaseDomain.RUNNING) return
        with(cat) {
            if (sincePress < FeelTuning.TAKEN_BACK) {
                jumpWanted = 0f
                jumped = false
                if (!onFeet) dashes = couldDash
            }
            dashing = 0f
            slideWanted = FeelTuning.SLIDE_WAITS
            held = true
            swiped = true
            if (onFeet || slams || climbs != null) return
            slams = true
            rising = -FeelTuning.SLAM
        }
        state.news += EscapeNewsDomain.SlamBegan
    }

    fun advance(seconds: Float) {
        unspent += seconds
        while (unspent >= FeelTuning.STEP) {
            unspent -= FeelTuning.STEP
            before = now()
            step()
        }
    }

    fun step() {
        if (state.pause > 0) {
            state.pause -= FeelTuning.STEP
            return
        }
        state.phaseSeconds += FeelTuning.STEP
        when (phase) {
            RunPhaseDomain.READY, RunPhaseDomain.HOME -> Unit
            RunPhaseDomain.GRABBING -> grab()
            RunPhaseDomain.RUNNING -> run()
            RunPhaseDomain.LOST -> lose()
            RunPhaseDomain.ESCAPING -> jumpHome()
            RunPhaseDomain.COMING_HOME -> comeHome()
        }
    }

    private fun now() = SeenRunDomain(x = cat.x, height = cat.height, chaserX = chaser.x)

    private fun grab() {
        val part = (phaseSeconds / GRAB_SECONDS).coerceAtMost(1f)
        cat.onFeet = false
        cat.x = part * GRABS_AT
        cat.height = FeelTuning.STALL_TOP * part + GRAB_ARC * part * (1 - part)
        cat.rising = GRAB_ARC * (1 - 2 * part)
        if (part < 1) return
        state.goTo(RunPhaseDomain.RUNNING)
        state.pause = GRAB_PAUSE
        cat.rising = GRAB_THROWS
        cat.forgetEdge()
        chaser.wake()
        state.news += EscapeNewsDomain.Grabbed
    }

    private fun run() {
        moves.step()
        if (phase == RunPhaseDomain.ESCAPING) jumpedFrom = cat.x
        if (phase != RunPhaseDomain.RUNNING) return
        if (cat.climbs == null) hits.step()
        chaser.follow(cat = cat, level = level)
        lightLantern()
    }

    private fun lightLantern() {
        val next = level.lanterns.getOrNull(lantern + 1) ?: return
        if (cat.x < next || phase != RunPhaseDomain.RUNNING) return
        state.lantern++
        kept = Kept(
            fish = fish,
            gone = state.gone.toSet(),
            secrets = state.secrets.toSet(),
        )
        state.news += EscapeNewsDomain.LanternLit(next)
    }

    private fun lose() {
        if (state.caught) {
            // By the scruff of its neck.
            chaser.behind += (CAUGHT_BEHIND - chaser.behind) * REACHES * FeelTuning.STEP
            chaser.x = cat.x - chaser.behind
            val lifted = level.wayAt(cat.x) + LIFTED
            cat.height += (lifted - cat.height) * LIFTS * FeelTuning.STEP
        } else {
            cat.height -= TUMBLES * FeelTuning.STEP
        }
        if (phaseSeconds >= LOST_SECONDS) startAgain()
    }

    private fun startAgain() {
        state.fish = kept.fish
        state.gone.clear()
        state.gone += kept.gone
        state.secrets.clear()
        state.secrets += kept.secrets
        state.broken.clear()
        val x = level.lanterns.getOrNull(lantern) ?: FIRST_TRY_FROM
        state.cat = EscapingCat(x = x + 1, height = level.heightAt(x + 1))
        state.chaser = Chaser.behind(x)
        before = now()
        state.goTo(RunPhaseDomain.RUNNING)
        state.news += EscapeNewsDomain.StartedAgain
    }

    private fun jumpHome() {
        val to = level.home + HOME_LANDING
        val part = (phaseSeconds * level.speed / (to - jumpedFrom)).coerceAtMost(1f)
        cat.x = jumpedFrom + (to - jumpedFrom) * part
        cat.height = level.lastAwning.height * (1 - part) + HOME_ARC * part * (1 - part)
        cat.rising = HOME_RISES * (1 - 2 * part)
        if (part < 1) return
        cat.rising = 0f
        cat.onFeet = true
        cat.sinceLanding = 0f
        state.goTo(RunPhaseDomain.COMING_HOME)
        state.news += EscapeNewsDomain.Landed(speed = HOME_LANDS_WITH, slammed = false)
    }

    private fun comeHome() {
        cat.sinceLanding += FeelTuning.STEP
        val toGo = level.spot - cat.x
        if (toGo > CLOSE_ENOUGH) {
            val pace = (toGo * SLOWS_DOWN + SLOWEST).coerceAtMost(level.speed)
            cat.x += pace * FeelTuning.STEP
            return
        }
        cat.x = level.spot
        state.goTo(RunPhaseDomain.HOME)
        state.news += EscapeNewsDomain.CameHome
    }

    /** What a lantern remembers. */
    private data class Kept(val fish: Int, val gone: Set<Int>, val secrets: Set<Int>)
}
