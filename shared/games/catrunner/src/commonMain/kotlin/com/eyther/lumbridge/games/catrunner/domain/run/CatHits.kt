package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.FeelTuning
import com.eyther.lumbridge.games.catrunner.domain.level.LevelTuning
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.EscapeNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.LevelThingDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.RunPhaseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.ThingKindDomain
import kotlin.math.abs
import kotlin.math.hypot

private const val LOOKS_AHEAD = 90f
private const val SAME_ROOF = 20f
private const val WASHING_HANGS_AT = 22f
private const val WASHING_GRACE = 3f
private const val BOX_GRACE = 2f

// How near the middle of the cat has to come, across and up.
private const val FISH_ACROSS = 19f
private const val FISH_UP = 21f
private const val SECRET_ACROSS = 21f
private const val SECRET_UP = 24f
private const val POWER_ACROSS = 22f
private const val POWER_UP = 26f
private const val POT_ACROSS = 20f
private const val POT_ABOVE = 24f

private const val PIGEON_ACROSS = 23f
private const val PIGEON_FALLING = 40f
private const val PIGEON_SCARED = 14f
private const val PIGEON_WALKED_INTO = 16f
private const val PIGEON_BELOW = -6f
private const val PIGEON_FAR_BELOW = -30f
private const val PIGEON_ABOVE = 24f

private const val SLAM_PAUSE = 0.045f
private const val SMASH_PAUSE = 0.025f
private const val PIGEON_PAUSE = 0.03f
private const val BUBBLE_PAUSE = 0.06f
private const val BUMP_PAUSE = 0.1f

/** Everything the cat meets on its way: what it takes, breaks, lands on and runs into. */
internal class CatHits(private val state: EscapeState) {
    private val level get() = state.level
    private val cat get() = state.cat

    fun step() {
        for (thing in level.things) {
            if (thing.x > cat.x + LOOKS_AHEAD || state.phase != RunPhaseDomain.RUNNING) return
            if (thing.x > cat.x - LOOKS_AHEAD && thing.index !in state.gone) meet(thing)
        }
    }

    fun isUnderWashing(): Boolean = level.things.any { thing ->
        thing.kind == ThingKindDomain.WASHING && thing.index !in state.gone &&
            abs(thing.x - cat.x) < thing.kind.halfWidth + EscapingCat.HALF_WIDTH + WASHING_GRACE
    }

    /** A slam knocks over what can be knocked over near where it lands. */
    fun shakeTheRoof() {
        state.pause = SLAM_PAUSE
        for (thing in level.things) {
            val isNear = abs(thing.x - cat.x) < FeelTuning.SLAM_REACH &&
                abs(thing.height - cat.height) < SAME_ROOF
            if (!isNear || thing.index in state.gone) continue
            val isDown = state.crateFlown(thing) == 1f
            when (thing.kind) {
                ThingKindDomain.POT -> smash(thing)
                ThingKindDomain.CRATE -> if (isDown) {
                    take(thing)
                    state.news += EscapeNewsDomain.Smashed(thing)
                }
                else -> Unit
            }
        }
    }

    /** @param thing null for a wall. */
    fun bumpInto(thing: LevelThingDomain?) {
        when {
            cat.safe > 0 -> return
            cat.bubble -> {
                cat.bubble = false
                cat.safe = FeelTuning.SAFE_AFTER_BUBBLE
                state.pause = BUBBLE_PAUSE
                state.news += EscapeNewsDomain.BubbleBurst(thing)
            }
            state.chaser.close > 0 -> state.lose(EscapeNewsDomain.Caught)
            else -> {
                state.clean = false
                state.chaser.close = state.gear.closeSeconds
                cat.safe = FeelTuning.SAFE_SECONDS
                state.news += EscapeNewsDomain.Bumped(thing)
                // A wall costs time enough without this.
                if (thing != null) {
                    cat.bumped = FeelTuning.BUMPED_SECONDS
                    state.pause = BUMP_PAUSE
                }
            }
        }
    }

    private fun meet(thing: LevelThingDomain) {
        val across = abs(thing.x - cat.x)
        val up = abs(thing.height - cat.height - EscapingCat.MIDDLE)
        val above = cat.height - thing.height
        when (thing.kind) {
            ThingKindDomain.FISH -> {
                val pulled = cat.power == PowerDomain.MAGNET &&
                    hypot(across, up) < FeelTuning.MAGNET_REACH
                if (across < FISH_ACROSS && up < FISH_UP || pulled) {
                    take(thing)
                    state.fish++
                    state.news += EscapeNewsDomain.FishCaught(thing)
                }
            }
            ThingKindDomain.SECRET -> if (across < SECRET_ACROSS && up < SECRET_UP) {
                take(thing)
                state.secrets += thing.index
                state.news += EscapeNewsDomain.SecretFound(thing)
            }
            ThingKindDomain.POWER -> if (across < POWER_ACROSS && up < POWER_UP) takePower(thing)
            ThingKindDomain.POT -> {
                val touches = above > -SAME_ROOF && above < POT_ABOVE
                if (across < POT_ACROSS && touches) {
                    state.pause = SMASH_PAUSE
                    smash(thing)
                }
            }
            ThingKindDomain.PIGEON -> meetPigeon(thing = thing, across = across, above = above)
            ThingKindDomain.CRATE,
            ThingKindDomain.CACTUS,
            ThingKindDomain.CHIMNEY,
            ThingKindDomain.WASHING,
            -> if (cat.safe <= 0 && isHitBy(thing)) {
                take(thing)
                bumpInto(thing)
            }
        }
    }

    private fun take(thing: LevelThingDomain) {
        state.gone += thing.index
    }

    private fun smash(thing: LevelThingDomain) {
        take(thing)
        state.fish += LevelTuning.FISH_IN_A_POT
        state.news += EscapeNewsDomain.Smashed(thing)
    }

    private fun takePower(thing: LevelThingDomain) {
        take(thing)
        if (level.power == PowerDomain.SHIELD) {
            cat.bubble = true
        } else {
            cat.power = level.power
            cat.powerLeft = when (level.power) {
                PowerDomain.SPRINGS -> state.gear.springSeconds
                else -> state.gear.magnetSeconds
            }
        }
        state.news += EscapeNewsDomain.PowerTaken(thing)
    }

    private fun meetPigeon(thing: LevelThingDomain, across: Float, above: Float) {
        val landsOn = !cat.onFeet && cat.rising < PIGEON_FALLING &&
            across <= PIGEON_ACROSS && above > PIGEON_BELOW && above < PIGEON_ABOVE
        val fliesInto = across < PIGEON_SCARED && above > PIGEON_FAR_BELOW && above <= PIGEON_BELOW
        when {
            landsOn -> {
                take(thing)
                cat.rising = FeelTuning.PIGEON
                cat.jumped = false
                cat.slams = false
                cat.dashing = 0f
                state.refillDashes()
                state.pause = PIGEON_PAUSE
                state.news += EscapeNewsDomain.PigeonLandedOn(thing)
            }
            fliesInto || cat.onFeet && across < PIGEON_WALKED_INTO -> {
                take(thing)
                state.news += EscapeNewsDomain.PigeonLeft(thing)
            }
        }
    }

    private fun isHitBy(thing: LevelThingDomain): Boolean {
        val reach = thing.kind.halfWidth + EscapingCat.HALF_WIDTH - BOX_GRACE
        if (abs(thing.x - cat.x) > reach) return false
        if (thing.kind == ThingKindDomain.CRATE && state.crateFlown(thing) != 1f) return false
        val top = cat.height + if (cat.sliding > 0) EscapingCat.LOW else EscapingCat.TALL
        val from = when (thing.kind) {
            ThingKindDomain.WASHING -> thing.height + WASHING_HANGS_AT
            else -> thing.height
        }
        return top > from && cat.height < thing.height + thing.kind.tall
    }
}

/** How far a crate has flown, from 0 to 1. Null before it is thrown. */
internal fun EscapeState.crateFlown(crate: LevelThingDomain): Float? {
    val since = (cat.x - crate.x) / level.speed + FeelTuning.THROWN_BEFORE
    return if (since < 0) null else (since / FeelTuning.CRATE_FLIES).coerceAtMost(1f)
}
