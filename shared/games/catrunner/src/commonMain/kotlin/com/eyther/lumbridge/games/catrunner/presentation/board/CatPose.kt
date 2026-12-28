package com.eyther.lumbridge.games.catrunner.presentation.board

import com.eyther.lumbridge.games.catrunner.domain.model.level.RunPhaseDomain
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeRun
import kotlin.math.sin

private const val PIXELS_PER_FRAME = 6.5f
private const val RISES = 130f
private const val CROUCHES_FOR = 0.06f
private const val SORE_FOR = 0.25f
private const val BREATHES = 2.4f
private const val TAIL = 2.2f

// How long it lifts a paw, and when it pushes after the first.
private const val LIFTS_PAW = 0.22f
private const val PUSHES = 2f
private const val PUSHED = 2.45f

/**
 * What the cat is doing.
 *
 * @param frames how many drawings there are of it.
 */
internal enum class CatPose(val frames: Int = 1) {
    RUN(frames = 8),
    RISE,
    TOP,
    FALL,
    LAND,
    HURT,
    SLIDE,
    POUNCE,
    CROUCH(frames = 3),
    SIT(frames = 2),
    PAW,
    PUSH,
    ;

    companion object {
        /** @param seconds how long the board has been open. */
        fun of(run: EscapeRun, seconds: Float): Pair<CatPose, Int> {
            val cat = run.cat
            return when {
                run.phase == RunPhaseDomain.READY -> CROUCH to (seconds * BREATHES).toInt() % 3
                run.phase == RunPhaseDomain.HOME -> atHome(run, seconds)
                run.phase == RunPhaseDomain.LOST || cat.bumped > SORE_FOR -> HURT to 0
                cat.climbs != null -> RISE to 0
                cat.sliding > 0 -> SLIDE to 0
                cat.slams -> LAND to 0
                cat.dashing > 0 -> POUNCE to 0
                !cat.onFeet -> inTheAir(cat.rising) to 0
                cat.sinceLanding < CROUCHES_FOR -> LAND to 0
                // By how far it is, so that its feet never slide.
                else -> RUN to (run.seen.x / PIXELS_PER_FRAME).toInt().mod(RUN.frames)
            }
        }

        private fun inTheAir(rising: Float): CatPose = when {
            rising > RISES -> RISE
            rising > -RISES -> TOP
            else -> FALL
        }

        private fun atHome(run: EscapeRun, seconds: Float): Pair<CatPose, Int> {
            val since = run.phaseSeconds - run.tale.pawAt
            val sinceSecond = run.phaseSeconds - run.tale.secondPawAt
            return when {
                since in 0f..LIFTS_PAW || sinceSecond in 0f..LIFTS_PAW -> PAW to 0
                since in PUSHES..PUSHED -> PUSH to 0
                since > 0 && since < PUSHED -> SIT to 0
                else -> SIT to if (sin(seconds * TAIL) > 0) 1 else 0
            }
        }
    }
}
