exec(open('/tmp/claude-0/w.py').read())
R='domain/run/'
new('domain/FeelTuning.kt','''
/**
 * How the cat moves: what it does in seconds and pixels of the drawings. Going down is much the
 * heaviest, so a landing is where it was aimed.
 */
internal object FeelTuning {
    const val STEP = 1f / 120

    // The pull while a jump is held, after it is let go, and on the way down.
    const val RISING = 1_000f
    const val CUT_SHORT = 2_500f
    const val FALLING = 2_300f
    const val JUMP = 440f
    const val LEAST_HELD = 0.07f
    const val FASTEST_FALL = 640f

    // A press still counts this long after an edge, and this long before a landing.
    const val LATE = 0.09f
    const val EARLY = 0.13f

    // This far below an edge still counts as on it.
    const val FORGIVING_EDGE = 15f
    const val FORGIVING_AWNING = 44f

    const val DASH_UP = 50f
    const val DASH_FASTER = 2.1f
    const val DASH_SECONDS = 0.2f
    const val DASH_PULL = 260f

    const val SLIDE_SECONDS = 0.6f
    const val LONGEST_SLIDE = 1.1f
    const val SLIDE_FASTER = 1.12f
    const val SLIDE_WAITS = 0.4f

    const val SLAM = 760f
    const val SLAM_REACH = 44f
    const val THROUGH_PLANKS = 260f

    // The press that begins a swipe may already have become a jump. It is taken back.
    const val TAKEN_BACK = 0.2f

    const val CLIMBING = 460f
    const val GRABS = 40f
    const val HIGHEST_WALL = 110f

    const val PIGEON = 420f
    const val AWNING = 500f
    const val AWNING_AFTER_SLAM = 640f

    // After a bump the cat is slow for a moment, and nothing else hurts for a little longer.
    const val BUMPED_SECONDS = 0.5f
    const val BUMPED_SPEED = 0.55f
    const val SAFE_SECONDS = 1.3f
    const val SAFE_AFTER_BUBBLE = 0.6f

    // A crate leaves her hand this long before the cat is there, and flies this long.
    const val THROWN_BEFORE = 1.55f
    const val CRATE_FLIES = 0.55f

    const val POWER_SECONDS = 8f
    const val MAGNET_REACH = 74f

    // How far behind she is. Caught means bumping into something while she is close.
    const val CLOSE_SECONDS = 4.5f
    const val FAR_BEHIND = 150f
    const val BEHIND_IN_CHASE = 74f
    const val CLOSE_BEHIND = 50f
}
''')
new('domain/model/level/RunPhaseDomain.kt','''
/** Where a level has got to. */
enum class RunPhaseDomain {
    // Waits for the first press, beside a sleeping fishmonger.
    READY,

    // Jumps at what it came for.
    GRABBING,
    RUNNING,

    // Caught or fallen. It goes on from the last lantern by itself.
    LOST,

    // On the long jump home.
    ESCAPING,
    COMING_HOME,
    HOME,
}
''')
new('domain/model/level/EscapeNewsDomain.kt','''
/** What just happened in a level, for the board to show. */
sealed interface EscapeNewsDomain {
    data object Leapt : EscapeNewsDomain
    data object Grabbed : EscapeNewsDomain
    data object Jumped : EscapeNewsDomain
    data object Dashed : EscapeNewsDomain
    data object Slid : EscapeNewsDomain
    data object SlamBegan : EscapeNewsDomain
    data object Climbed : EscapeNewsDomain

    /** @param speed it came down with. */
    data class Landed(val speed: Float, val slammed: Boolean) : EscapeNewsDomain
    data class WentThrough(val planks: StandDomain) : EscapeNewsDomain
    data class ThrownUp(val awning: StandDomain, val slammed: Boolean) : EscapeNewsDomain
    data class FishCaught(val thing: LevelThingDomain) : EscapeNewsDomain
    data class SecretFound(val thing: LevelThingDomain) : EscapeNewsDomain
    data class PowerTaken(val thing: LevelThingDomain) : EscapeNewsDomain
    data object PowerEnded : EscapeNewsDomain
    data class Smashed(val thing: LevelThingDomain) : EscapeNewsDomain
    data class PigeonLandedOn(val thing: LevelThingDomain) : EscapeNewsDomain
    data class PigeonLeft(val thing: LevelThingDomain) : EscapeNewsDomain
    data class LanternLit(val x: Float) : EscapeNewsDomain

    /** @param thing null for a wall. */
    data class BubbleBurst(val thing: LevelThingDomain?) : EscapeNewsDomain
    data class Bumped(val thing: LevelThingDomain?) : EscapeNewsDomain
    data object Caught : EscapeNewsDomain
    data object Fell : EscapeNewsDomain
    data object StartedAgain : EscapeNewsDomain
    data object JumpedHome : EscapeNewsDomain
    data object CameHome : EscapeNewsDomain
}
''')
new(R+'EscapingCat.kt','''
private const val LONG_AGO = 9f

/**
 * The cat in the middle of a level. It changes with every step.
 *
 * @param rising how fast it goes up. Negative is down.
 * @param held whether the thumb is on the board, and [swiped] when it went down.
 * @param sincePress seconds, and so are the other times.
 * @param jumpWanted how much longer a press still counts, and [slideWanted] a swipe.
 * @param jumped it went up by itself, and was not thrown.
 * @param dashes it has left before it lands.
 * @param couldDash what it had before the last press, to take that back.
 * @param ledge it stands on, when that is no house.
 * @param climbs a wall it hangs on to.
 */
internal data class EscapingCat(
    var x: Float,
    var height: Float,
    var rising: Float = 0f,
    var onFeet: Boolean = true,
    var held: Boolean = false,
    var swiped: Boolean = false,
    var sincePress: Float = LONG_AGO,
    var jumpWanted: Float = 0f,
    var slideWanted: Float = 0f,
    var jumped: Boolean = false,
    var sinceJump: Float = 0f,
    var sinceEdge: Float = 0f,
    var sinceLanding: Float = LONG_AGO,
    var dashes: Int = 1,
    var couldDash: Int = 1,
    var dashing: Float = 0f,
    var slams: Boolean = false,
    var sliding: Float = 0f,
    var slidFor: Float = 0f,
    var ledge: StandDomain? = null,
    var climbs: StandDomain? = null,
    var safe: Float = 0f,
    var bumped: Float = 0f,
    var power: PowerDomain? = null,
    var powerLeft: Float = 0f,
    var bubble: Boolean = false,
) {
    fun forgetEdge() {
        sinceEdge = LONG_AGO
    }

    companion object {
        const val HALF_WIDTH = 11f
        const val TALL = 26f
        const val LOW = 13f
        const val MIDDLE = 14f
    }
}
''')
new(R+'EscapeState.kt','''
/**
 * Everything in a level that changes. The parts of the run share it.
 *
 * @param pause how much longer everything stands still, so that a hit is felt.
 * @param gone indexes of the things that were taken or broken.
 * @param broken planks a slam went through.
 * @param lantern the last one that was reached, from 0. Before the first it is -1.
 */
internal class EscapeState(val level: LevelDomain, val gear: EscapeGear) {
    var phase = RunPhaseDomain.READY
    var phaseSeconds = 0f
    var seconds = 0f
    var pause = 0f
    var cat = EscapingCat(x = 0f, height = level.heightAt(0f))
    var chaser = Chaser.asleep()
    var fish = 0
    var tries = 1
    var lantern = -1
    var caught = false
    val gone = mutableSetOf<Int>()
    val secrets = mutableSetOf<Int>()
    val broken = mutableSetOf<StandDomain>()
    val news = mutableListOf<EscapeNewsDomain>()

    fun goTo(phase: RunPhaseDomain) {
        this.phase = phase
        phaseSeconds = 0f
    }

    fun lose(news: EscapeNewsDomain) {
        goTo(RunPhaseDomain.LOST)
        caught = news == EscapeNewsDomain.Caught
        pause = LOST_PAUSE
        this.news += news
    }

    fun refillDashes() {
        cat.dashes = if (cat.power == PowerDomain.SPRINGS) SPRING_DASHES else 1
    }

    fun houseUnder(x: Float): StandDomain? = level.houses.firstOrNull { house ->
        x + FEET > house.x && x - FEET < house.end
    }

    /** The lower of the house the cat is over and the one before it. */
    fun lowestNear(x: Float): Float {
        val next = level.houses.indexOfFirst { it.end > x }
        val heights = listOfNotNull(level.houses.getOrNull(next), level.houses.getOrNull(next - 1))
        return heights.minOfOrNull(StandDomain::height) ?: 0f
    }

    /** A second one that goes its own way from here. */
    fun copy(): EscapeState {
        val from = this
        return EscapeState(level = level, gear = gear).apply {
            phase = from.phase
            phaseSeconds = from.phaseSeconds
            seconds = from.seconds
            pause = from.pause
            cat = from.cat.copy()
            chaser = from.chaser.copy()
            fish = from.fish
            tries = from.tries
            lantern = from.lantern
            caught = from.caught
            gone += from.gone
            secrets += from.secrets
            broken += from.broken
        }
    }

    private companion object {
        const val FEET = 8f
        const val LOST_PAUSE = 0.12f
        const val SPRING_DASHES = 2
    }
}

internal fun LevelDomain.heightAt(x: Float): Float =
    houses.firstOrNull { it.isUnder(x) }?.height ?: 0f
''')
new(R+'EscapeGear.kt','''
/**
 * What the small upgrades and the looks do for a run.
 *
 * @param powerSeconds how long a power lasts.
 * @param magnetReach how far a magnet pulls.
 * @param closeSeconds how long the fishmonger stays close after a bump.
 * @param bubble a level starts with one.
 */
data class EscapeGear(
    val powerSeconds: Float = FeelTuning.POWER_SECONDS,
    val magnetReach: Float = FeelTuning.MAGNET_REACH,
    val closeSeconds: Float = FeelTuning.CLOSE_SECONDS,
    val bubble: Boolean = false,
)
''')
new(R+'Chaser.kt','''
private const val STARTS_AT = 104f
private const val WAKES_IN = 0.55f
private const val CATCHES_UP = 3.2f
private const val FALLS_BACK = 0.8f
private const val STEADY = 16f
private const val HOP = 130f

/**
 * Fátima the fishmonger. She never hurts anybody: a second mistake while she is close ends the try.
 *
 * @param behind how far behind the cat she is.
 * @param close how many more seconds she is right behind it.
 * @param wakes how much longer she sleeps. Null while nobody has touched her things.
 */
internal data class Chaser(
    var x: Float,
    var height: Float = 0f,
    var behind: Float = FeelTuning.FAR_BEHIND,
    var close: Float = 0f,
    var wakes: Float? = null,
    var runs: Boolean = false,
) {
    fun wake() {
        wakes = WAKES_IN
    }

    fun follow(cat: EscapingCat, level: LevelDomain) {
        close = (close - FeelTuning.STEP).coerceAtLeast(0f)
        val sleeps = wakes
        if (!runs) {
            if (sleeps == null) return
            wakes = sleeps - FeelTuning.STEP
            if (sleeps > FeelTuning.STEP) return
            runs = true
            behind = cat.x - x
        }
        val wanted = when {
            close > 0 -> FeelTuning.CLOSE_BEHIND
            cat.x in level.chase -> FeelTuning.BEHIND_IN_CHASE
            else -> FeelTuning.FAR_BEHIND
        }
        val pace = if (wanted < behind) CATCHES_UP else FALLS_BACK
        behind += (wanted - behind) * pace * FeelTuning.STEP
        x = cat.x - behind
        height += (level.wayAt(x) - height) * (STEADY * FeelTuning.STEP)
    }

    companion object {
        fun asleep() = Chaser(x = STARTS_AT)

        fun behind(x: Float) = Chaser(x = x - FeelTuning.FAR_BEHIND, runs = true)
    }
}

/** Along the roofs, with a hop over every gap. */
internal fun LevelDomain.wayAt(x: Float): Float {
    val roofs = houses.filter { it.kind == StandKindDomain.HOUSE }
    val next = roofs.indexOfFirst { it.end >= x }
    if (next < 0) return 0f
    val to = roofs[next]
    if (to.x <= x || next == 0) return to.height
    val from = roofs[next - 1]
    val part = (x - from.end) / (to.x - from.end)
    return from.height + (to.height - from.height) * part + HOP * part * (1 - part)
}
''')
new(R+'CatMoves.kt','''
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
            if (powerLeft <= 0) {
                power = null
                state.news += EscapeNewsDomain.PowerEnded
            }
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
     * Close to the top the cat gets hold of a wall. Further down that costs it time, and too far
     * down it falls.
     */
    private fun meet(wall: StandDomain) {
        val deep = wall.height - cat.height
        val isStep = level.houses.any { house ->
            house.kind == StandKindDomain.HOUSE && abs(house.end - wall.x) < 1
        }
        if (deep > FeelTuning.GRABS && (!isStep || deep >= FeelTuning.HIGHEST_WALL)) {
            fallOutOfSight()
            return
        }
        if (deep > FeelTuning.GRABS) hits.bumpInto(null)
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
''')
new(R+'CatHits.kt','''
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
                    hypot(across, up) < state.gear.magnetReach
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
            cat.powerLeft = state.gear.powerSeconds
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
''')
new(R+'EscapeRun.kt','''
private const val GRABS_AT = 44f
private const val GRAB_SECONDS = 0.3f
private const val STALL_TOP = 14f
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
internal class EscapeRun private constructor(private val state: EscapeState) {
    constructor(level: LevelDomain, gear: EscapeGear = EscapeGear()) :
        this(EscapeState(level = level, gear = gear))

    private val hits = CatHits(state)
    private val moves = CatMoves(state = state, hits = hits)
    private var kept = Kept(fish = 0, gone = emptySet(), secrets = emptySet())
    private var jumpedFrom = 0f

    val level: LevelDomain get() = state.level
    val cat: EscapingCat get() = state.cat
    val chaser: Chaser get() = state.chaser
    val phase: RunPhaseDomain get() = state.phase
    val phaseSeconds: Float get() = state.phaseSeconds
    val seconds: Float get() = state.seconds
    val isPausing: Boolean get() = state.pause > 0
    val wasCaught: Boolean get() = state.caught
    val fish: Int get() = state.fish
    val secrets: Set<Int> get() = state.secrets
    val tries: Int get() = state.tries
    val lantern: Int get() = state.lantern

    init {
        cat.bubble = state.gear.bubble
    }

    fun isGone(thing: LevelThingDomain): Boolean = thing.index in state.gone

    fun isBroken(ledge: StandDomain): Boolean = ledge in state.broken

    /** How far a crate has flown, from 0 to 1. Null before it is thrown. */
    fun crateFlown(crate: LevelThingDomain): Float? = state.crateFlown(crate)

    /** What happened since the last call. */
    fun takeNews(): List<EscapeNewsDomain> = state.news.toList().also { state.news.clear() }

    /** A second run that goes its own way from here. */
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
            if (onFeet || slams) return
            slams = true
            rising = -FeelTuning.SLAM
        }
        state.news += EscapeNewsDomain.SlamBegan
    }

    fun step() {
        if (state.pause > 0) {
            state.pause -= FeelTuning.STEP
            return
        }
        state.seconds += FeelTuning.STEP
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

    private fun grab() {
        val part = (phaseSeconds / GRAB_SECONDS).coerceAtMost(1f)
        cat.onFeet = false
        cat.x = part * GRABS_AT
        cat.height = STALL_TOP * part + GRAB_ARC * part * (1 - part)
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
        state.tries++
        val x = level.lanterns.getOrNull(lantern) ?: FIRST_TRY_FROM
        state.cat = EscapingCat(x = x + 1, height = level.heightAt(x + 1))
        state.chaser = Chaser.behind(x)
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
        val left = level.spot - cat.x
        if (left > CLOSE_ENOUGH) {
            val pace = (left * SLOWS_DOWN + SLOWEST).coerceAtMost(level.speed)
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
''')
# test
new('domain/LevelExplorer.kt','''
private const val PRESS = 'p'
private const val LET_GO = 'r'
private const val SWIPE = 's'
private const val LONGEST_MOVE = 6f

private class Move(val name: String, vararg val inputs: Pair<Float, Char>)

private val fromTheRoof = listOf(
    Move("tap", 0f to PRESS, .05f to LET_GO),
    Move("half", 0f to PRESS, .2f to LET_GO),
    Move("hold", 0f to PRESS, .46f to LET_GO),
    Move("slide", 0f to PRESS, .07f to SWIPE, .15f to LET_GO),
) + listOf(.15f, .25f, .35f, .45f, .55f).map { at ->
    Move("dash", 0f to PRESS, at - .04f to LET_GO, at to PRESS, at + .1f to LET_GO)
} + listOf(.2f, .35f, .5f).map { at ->
    Move("slam", 0f to PRESS, at - .04f to LET_GO, at to PRESS, at + .05f to SWIPE, at + .1f to LET_GO)
}

private val inTheAir = listOf(Move("walk")) +
    List(18) { .04f + it * .05f }.map { at ->
        Move("dash", at to PRESS, at + .15f to LET_GO)
    } +
    listOf(.1f, .3f, .5f, .7f).map { at -> Move("slam", at to SWIPE, at + .05f to LET_GO) }

/** Tries every move from everywhere it gets to, without ever touching anything that hurts. */
internal class LevelExplorer(private val level: LevelDomain) {
    val secrets = mutableSetOf<Int>()
    var finished = false
        private set

    // How far the cat gets when it cannot be finished.
    var furthest = 0f
        private set

    // The roofs from which each move goes well, two pixels apart.
    private val worksFrom = mutableMapOf<String, MutableSet<Int>>()

    fun explore() {
        val run = EscapeRun(level)
        run.onPress()
        while (run.phase != RunPhaseDomain.RUNNING) run.step()
        val waiting = ArrayDeque(listOf(run))
        val seen = mutableSetOf<String>()
        while (waiting.isNotEmpty()) {
            val here = waiting.removeLast()
            if (!seen.add(here.place())) continue
            furthest = maxOf(furthest, here.cat.x)
            for (next in here.nexts()) {
                secrets += next.secrets
                if (next.phase == RunPhaseDomain.RUNNING) waiting += next else finished = true
            }
        }
    }

    private fun EscapeRun.place(): String {
        val x = (cat.x / 2).toInt()
        return "$x ${cat.onFeet} ${cat.height.toInt()} ${cat.ledge != null}"
    }

    private fun EscapeRun.nexts(): List<EscapeRun> {
        if (!cat.onFeet) return inTheAir.mapNotNull { copy().after(it) }
        val later = copy()
        repeat(times = 4) { later.step() }
        val walked = when {
            later.isInTrouble -> emptyList()
            later.phase == RunPhaseDomain.RUNNING && !later.cat.onFeet ->
                inTheAir.mapNotNull { later.copy().after(it) }
            else -> listOf(later)
        }
        return walked + fromTheRoof.mapNotNull { move ->
            copy().after(move)?.also {
                worksFrom.getOrPut(move.name, ::mutableSetOf) += (cat.x / 2).toInt()
            }
        }
    }

    private val EscapeRun.isInTrouble: Boolean
        get() = phase == RunPhaseDomain.LOST || chaser.close > 0

    /** Until the cat is on its feet again, or is thrown up. Null when it hurt itself. */
    private fun EscapeRun.after(move: Move): EscapeRun? {
        var seconds = 0f
        val waiting = ArrayDeque(move.inputs.toList())
        while (seconds < LONGEST_MOVE) {
            while (waiting.isNotEmpty() && seconds >= waiting.first().first) {
                when (waiting.removeFirst().second) {
                    PRESS -> onPress()
                    LET_GO -> onRelease()
                    SWIPE -> onSwipeDown()
                }
            }
            step()
            seconds += FeelTuning.STEP
            val thrown = takeNews().any { news ->
                news is EscapeNewsDomain.ThrownUp || news is EscapeNewsDomain.PigeonLandedOn
            }
            val rests = waiting.isEmpty() && cat.onFeet && cat.sliding <= 0 && seconds > .1f
            when {
                isInTrouble -> return null
                phase != RunPhaseDomain.RUNNING || rests || thrown && !cat.onFeet -> return this
            }
        }
        return null
    }
}
''',root='commonTest')
new('domain/LevelTest.kt','''
class LevelTest {
    @Test
    fun everyPieceCanBeDoneAtAnySpeed() {
        val pieces = with(FirstPieces) { listOf(tap, hold, slide, gap, dash, slam) } +
            KnownPieces.tiers.flatten() + IdeaPieces.ideas.flatten() + RestPieces.rests +
            RestPieces.secrets + RestPieces.power + ChasePieces.chases + ClimbPieces.climbs +
            HighPieces.highs + DropPieces.drops + DropPieces.under
        for (piece in pieces) {
            for (number in listOf(1, 30)) {
                val level = LevelBuilder(number).build(listOf(LevelPart.Roofs(piece)))
                val name = "Level $number\\n" + piece.rows.joinToString("\\n")
                check(level = level, name = name)
            }
        }
    }

    @Test
    fun theFirstLevelsCanBeFinishedWithEverySecret() {
        for (number in 1..12) {
            val level = LevelBuilder(number).build()
            check(level = level, name = "Level $number")
            println("Level $number ${(level.edge / level.speed).toInt()} s ${level.fish} fish")
        }
    }

    @Test
    fun aLevelIsTheSameEveryTime() {
        assertEquals(LevelBuilder(number = 7).build(), LevelBuilder(number = 7).build())
    }

    @Test
    fun levelsGetFasterAndNeverRunOut() {
        val levels = listOf(1, 5, 20, 100, 1_000).map { LevelBuilder(it).build() }

        assertEquals(levels, levels.sortedBy(LevelDomain::speed))
        assertTrue(levels.all { it.speed < 160 && it.secrets in 2..8 })
    }

    private fun check(level: LevelDomain, name: String) {
        val explorer = LevelExplorer(level).apply { explore() }
        assertTrue(explorer.finished, "$name\\nstops at ${explorer.furthest} of ${level.edge}")
        assertEquals(level.secrets, explorer.secrets.size, "$name\\nsecrets")
    }
}
''',root='commonTest')
done()
