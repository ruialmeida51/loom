package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.FeelTuning
import com.eyther.lumbridge.games.catrunner.domain.model.level.EscapeNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.RunPhaseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.StandDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.StandKindDomain
import kotlin.math.abs

private const val GRACE = 6f
private const val LEDGE_GRACE = 8f
private const val SAME_HEIGHT = 2f
private const val OUT_OF_SIGHT = 170f
private const val THROUGH_PAUSE = 0.05f

/** Running, jumping, dashing, sliding, slamming and climbing. */
internal class CatMoves(private val state: EscapeState, private val hits: CatHits) {
    private val level get() = state.level
    private val cat get() = state.cat

    fun step() {
        if (cat.climbs != null) {
            climb()
            return
        }
        countDown()
        startWhatIsWanted()
        slideOn()
        runOn()
        if (cat.onFeet) stay() else fly()
    }

    private fun countDown() = with(cat) {
        val step = FeelTuning.STEP
        jumpWanted -= step
        slideWanted -= step
        sincePress += step
        safe -= step
        sinceLanding += step
        bumped = (bumped - step).coerceAtLeast(0f)
        if (power != null) {
            powerLeft -= step
            if (powerLeft <= 0) power = null
        }
    }

    private fun startWhatIsWanted() {
        // Held down, the cat jumps again as soon as it lands.
        val justLanded = cat.onFeet && cat.sinceLanding < FeelTuning.STEP * 2
        if (justLanded && cat.held && !cat.swiped) cat.jumpWanted = FeelTuning.STEP * 2
        val canJump = cat.onFeet || cat.sinceEdge < FeelTuning.LATE && !cat.jumped
        when {
            cat.jumpWanted <= 0 -> Unit
            canJump -> jump()
            // In the air only a new press counts, and not one that waits for the ground.
            cat.dashes > 0 && cat.sincePress < FeelTuning.STEP * 2 -> dash()
        }
        if (cat.onFeet && cat.slideWanted > 0) {
            cat.sliding = FeelTuning.SLIDE_SECONDS
            cat.slidFor = 0f
            cat.slideWanted = 0f
            state.news += EscapeNewsDomain.Slid
        }
    }

    private fun jump() {
        cat.rising = FeelTuning.JUMP
        cat.onFeet = false
        cat.ledge = null
        cat.jumped = true
        cat.sinceJump = 0f
        cat.forgetEdge()
        cat.jumpWanted = 0f
        cat.sliding = 0f
        state.news += EscapeNewsDomain.Jumped
    }

    private fun dash() {
        cat.rising = FeelTuning.DASH_UP
        cat.dashing = FeelTuning.DASH_SECONDS
        cat.dashes--
        cat.jumped = false
        cat.slams = false
        cat.jumpWanted = 0f
        state.news += EscapeNewsDomain.Dashed
    }

    // It goes on for as long as it is held, and never ends under the washing.
    private fun slideOn() {
        if (cat.sliding <= 0) return
        cat.sliding -= FeelTuning.STEP
        cat.slidFor += FeelTuning.STEP
        val goesOn = hits.isUnderWashing() || cat.held && cat.slidFor < FeelTuning.LONGEST_SLIDE
        if (cat.sliding <= FeelTuning.STEP && goesOn) cat.sliding = FeelTuning.STEP * 2
        if (!cat.onFeet) cat.sliding = 0f
    }

    private fun runOn() {
        val faster = when {
            cat.dashing > 0 -> FeelTuning.DASH_FASTER
            cat.sliding > 0 -> FeelTuning.SLIDE_FASTER
            else -> 1f
        }
        val lost = (1 - FeelTuning.BUMPED_SPEED) * cat.bumped / FeelTuning.BUMPED_SECONDS
        cat.x += level.speed * faster * (1 - lost) * FeelTuning.STEP
        cat.dashing = (cat.dashing - FeelTuning.STEP).coerceAtLeast(0f)
    }

    private fun stay() {
        val ledge = cat.ledge
        val stand = when {
            ledge == null -> state.houseUnder(cat.x)
            cat.x > ledge.x - GRACE && cat.x < ledge.end + GRACE -> ledge
            else -> null
        }
        if (stand != null && abs(stand.height - cat.height) < SAME_HEIGHT) {
            if (stand.kind == StandKindDomain.AWNING) throwUp(awning = stand, slammed = false)
            return
        }
        cat.onFeet = false
        cat.sinceEdge = 0f
        cat.jumped = false
        cat.ledge = null
        cat.rising = 0f
        fly()
    }

    private fun fly() {
        cat.sinceEdge += FeelTuning.STEP
        cat.sinceJump += FeelTuning.STEP
        val before = cat.height
        val slower = (cat.rising - pull() * FeelTuning.STEP)
            .coerceAtLeast(-FeelTuning.FASTEST_FALL)
        val rising = if (cat.slams) -FeelTuning.SLAM else slower
        cat.height += (cat.rising + rising) / 2 * FeelTuning.STEP
        cat.rising = rising
        val wall = wallAhead(before)
        if (wall != null) {
            meet(wall)
            return
        }
        if (rising > 0) return
        val below = standBelow(before)
        if (below != null) land(below) else fallOutOfSight()
    }

    private fun pull(): Float {
        val letGo = cat.jumped && !cat.held && cat.sinceJump > FeelTuning.LEAST_HELD
        return when {
            cat.dashing > 0 -> FeelTuning.DASH_PULL
            cat.rising <= 0 -> FeelTuning.FALLING
            letGo -> FeelTuning.CUT_SHORT
            else -> FeelTuning.RISING
        }
    }

    private fun wallAhead(before: Float): StandDomain? {
        val house = state.houseUnder(cat.x) ?: return null
        val top = house.height - FeelTuning.FORGIVING_EDGE
        val isWall = house.kind == StandKindDomain.HOUSE &&
            cat.height < top && before < top &&
            cat.x < house.x + EscapingCat.HALF_WIDTH
        return if (isWall) house else null
    }

    private fun standBelow(before: Float): StandDomain? {
        val ledge = level.ledges.firstOrNull { ledge ->
            ledge !in state.broken &&
                cat.x > ledge.x - LEDGE_GRACE && cat.x < ledge.end + LEDGE_GRACE &&
                before >= ledge.height - 1 && cat.height <= ledge.height
        }
        if (ledge != null) return ledge
        val house = state.houseUnder(cat.x) ?: return null
        val forgiving = when (house.kind) {
            StandKindDomain.AWNING -> FeelTuning.FORGIVING_AWNING
            else -> FeelTuning.FORGIVING_EDGE
        }
        val reached = cat.height <= house.height && before >= house.height - forgiving
        return if (reached) house else null
    }

    private fun land(on: StandDomain) {
        val speed = -cat.rising
        val slammed = cat.slams
        cat.slams = false
        if (slammed && on.kind == StandKindDomain.PLANKS) {
            state.broken += on
            cat.height = on.height - 1
            cat.rising = -FeelTuning.THROUGH_PLANKS
            state.pause = THROUGH_PAUSE
            state.news += EscapeNewsDomain.WentThrough(on)
            return
        }
        cat.height = on.height
        cat.rising = 0f
        cat.ledge = if (on in level.ledges) on else null
        cat.jumped = false
        cat.dashing = 0f
        state.refillDashes()
        if (on.kind == StandKindDomain.AWNING) {
            throwUp(awning = on, slammed = slammed)
            return
        }
        cat.onFeet = true
        cat.sinceLanding = 0f
        state.news += EscapeNewsDomain.Landed(speed = speed, slammed = slammed)
        if (slammed) hits.shakeTheRoof()
    }

    private fun throwUp(awning: StandDomain, slammed: Boolean) {
        cat.onFeet = false
        cat.ledge = null
        cat.sliding = 0f
        cat.jumped = false
        cat.forgetEdge()
        state.refillDashes()
        state.news += EscapeNewsDomain.ThrownUp(awning = awning, slammed = slammed)
        if (awning == level.lastAwning) {
            state.goTo(RunPhaseDomain.ESCAPING)
            state.news += EscapeNewsDomain.JumpedHome
            return
        }
        cat.rising = if (slammed) FeelTuning.AWNING_AFTER_SLAM else FeelTuning.AWNING
    }

    /**
     * Close to the top the cat gets hold of a wall. Further down it runs into the wall of a house
     * next door, which counts as a mistake, and falls down one across a gap.
     */
    private fun meet(wall: StandDomain) {
        val deep = wall.height - cat.height
        val isNextDoor = level.houses.any { house ->
            house.kind == StandKindDomain.HOUSE && abs(house.end - wall.x) < 1
        }
        when {
            deep <= FeelTuning.GRABS -> Unit
            isNextDoor && deep < FeelTuning.HIGHEST_WALL -> hits.bumpInto(null)
            else -> {
                fallOutOfSight()
                return
            }
        }
        if (state.phase != RunPhaseDomain.RUNNING) return
        cat.climbs = wall
        cat.rising = 0f
        cat.slams = false
        cat.dashing = 0f
        cat.x = minOf(cat.x, wall.x - 2)
        state.news += EscapeNewsDomain.Climbed
    }

    private fun climb() {
        val wall = cat.climbs ?: return
        cat.sincePress += FeelTuning.STEP
        cat.jumpWanted -= FeelTuning.STEP
        cat.height += FeelTuning.CLIMBING * FeelTuning.STEP
        if (cat.height < wall.height) return
        cat.height = wall.height
        cat.x = maxOf(cat.x, wall.x + 1)
        cat.climbs = null
        cat.onFeet = true
        cat.sinceLanding = 0f
        cat.jumped = false
        state.refillDashes()
    }

    private fun fallOutOfSight() {
        if (cat.height < state.lowestNear(cat.x) - OUT_OF_SIGHT) state.lose(EscapeNewsDomain.Fell)
    }
}
