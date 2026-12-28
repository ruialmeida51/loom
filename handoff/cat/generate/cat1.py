exec(open('/tmp/claude-0/w.py').read())
M='domain/model/level/'
new(M+'StandKindDomain.kt','''
/** What there is to stand on. */
enum class StandKindDomain {
    HOUSE,

    // Throws the cat up, and higher after a slam.
    AWNING,

    // From below the cat goes past it, from above it lands on it.
    LEDGE,

    // A ledge that a slam goes through.
    PLANKS,
}
''')
new(M+'StandDomain.kt','''
/**
 * Something to stand on.
 *
 * @param height of its top above the street.
 * @param look which of the drawings of a house it is.
 */
data class StandDomain(
    val kind: StandKindDomain,
    val x: Float,
    val end: Float,
    val height: Float,
    val look: Int = 0,
) {
    val width: Float get() = end - x

    fun isUnder(x: Float): Boolean = x > this.x && x < end
}
''')
new(M+'ThingKindDomain.kt','''
/**
 * What stands on a roof or hangs over it.
 *
 * @param halfWidth how far to each side it hurts. Zero when it never does.
 * @param tall how high it is.
 */
enum class ThingKindDomain(val halfWidth: Float = 0f, val tall: Float = 0f) {
    FISH,

    // Two or three in a level, each off the easy way.
    SECRET,
    POWER,
    POT,

    // Throws the cat up when it lands on one.
    PIGEON,

    // A tap gets over it.
    CACTUS(halfWidth = 7f, tall = 22f),

    // Takes a longer press.
    CHIMNEY(halfWidth = 7f, tall = 32f),

    // To slide under.
    WASHING(halfWidth = 21f, tall = 74f),

    // Thrown by the fishmonger just before the cat is there.
    CRATE(halfWidth = 9f, tall = 21f),
    ;

    val hurts: Boolean get() = halfWidth > 0
}
''')
new(M+'LevelThingDomain.kt','''
/**
 * @param index where it is among the things of the level.
 * @param height of what it stands on, or of its middle for what hangs in the air.
 * @param loot what it is, for something to knock off.
 */
data class LevelThingDomain(
    val index: Int,
    val kind: ThingKindDomain,
    val x: Float,
    val height: Float,
    val loot: LootDomain? = null,
)
''')
new(M+'LessonDomain.kt','''
/** What a sign in the first level says to do. */
enum class LessonDomain {
    TAP,
    HOLD,
    SLIDE,
    DASH,
    SLAM,
}
''')
new(M+'SignDomain.kt','''
data class SignDomain(val lesson: LessonDomain, val x: Float, val height: Float)
''')
new(M+'LevelDomain.kt','''
/**
 * One way home over the roofs. Heights go up from the street, and one is a pixel of the drawings.
 *
 * @param loot what the cat takes from the fishmonger.
 * @param speed how fast the cat runs, all the way.
 * @param houses and the awnings between them, from the first to the last.
 * @param ledges what else there is to stand on, above and below the houses.
 * @param lanterns where the cat goes on after it was caught.
 * @param chase the stretch where the fishmonger throws things.
 * @param edge the end of the last roof before home.
 * @param home where the cat's own roof starts, and [spot] is where it lies down.
 */
data class LevelDomain(
    val number: Int,
    val place: PlaceDomain,
    val loot: LootDomain,
    val power: PowerDomain,
    val speed: Float,
    val houses: List<StandDomain>,
    val ledges: List<StandDomain>,
    val things: List<LevelThingDomain>,
    val signs: List<SignDomain>,
    val lanterns: List<Float>,
    val chase: ClosedFloatingPointRange<Float>,
    val edge: Float,
    val home: Float,
    val spot: Float,
) {
    // The one that throws the cat home.
    val lastAwning: StandDomain get() = houses[houses.lastIndex - 1]
    val secrets: Int get() = things.count { it.kind == ThingKindDomain.SECRET }

    // All there is to have, pots included.
    val fish: Int
        get() = things.count { it.kind == ThingKindDomain.FISH } +
            things.count { it.kind == ThingKindDomain.POT } * LevelTuning.FISH_IN_A_POT
}
''')
L='domain/level/'
new(L+'LevelPiece.kt','''
/**
 * A short stretch of roofs, drawn as text. One letter is one beat, so a piece asks for the same
 * presses at the same moments at any speed.
 *
 * On the way: `#` the top of a house, `/` one step up and `\\\\` one down, `A` an awning.
 * Above it: `=` a ledge, `-` loose planks and `^` an awning in the air. `f` a fish, `G` a secret,
 * `c` a cactus, `h` a chimney, `w` washing, `t` a crate, `p` a pigeon, `b` something to knock off,
 * `o` a power, and `1` to `5` a sign.
 *
 * @param rows from the highest to the lowest. All begin with the house the cat comes from.
 * @param tall the houses in it have different heights, one row for each step.
 */
internal data class LevelPiece(val rows: List<String>, val tall: Boolean) {
    val beats: Int = rows.maxOf(String::length)

    // The row the cat comes in on.
    val start: Int = rows.indexOfFirst { row -> row.startsWith(HOUSE) }

    operator fun get(row: Int, beat: Int): Char = rows[row].getOrElse(beat) { NOTHING }

    /** The row of the roof at [beat]. Null over a gap. */
    fun roofAt(beat: Int): Int? = rows.indices.firstOrNull { row -> this[row, beat] in ROOFS }

    companion object {
        const val HOUSE = '#'
        const val UP = '/'
        const val DOWN = '\\\\'
        const val AWNING = 'A'
        const val NOTHING = ' '
        const val ROOFS = "#/\\\\A"
        const val LEDGES = "=-^"
    }
}

internal fun flat(drawing: String) =
    LevelPiece(rows = drawing.trimIndent().lines(), tall = false)

internal fun tall(drawing: String) =
    LevelPiece(rows = drawing.trimIndent().lines(), tall = true)
''')
new(L+'LevelPart.kt','''
/** What a level is put together from. */
internal sealed interface LevelPart {
    data class Roofs(val piece: LevelPiece) : LevelPart

    // Where the cat goes on after it was caught.
    data object Lantern : LevelPart

    // From here on the fishmonger throws things.
    data object ChaseStarts : LevelPart
}
''')
new(L+'LevelTuning.kt','''
/** What sets how long and how fast a level is. */
internal object LevelTuning {
    // Seconds to one letter of a piece.
    const val BEAT = 0.2f

    const val LEVELS_TO_A_PLACE = 3
    const val FISH_IN_A_POT = 3

    // One row of a piece. A tap climbs one, a longer press two, an awning three, and a slam on
    // one five.
    const val ROW = 36f
    const val STEP = 24f

    private const val SLOWEST = 118f
    private const val FASTER = 38f
    private const val GETS_FAST_OVER = 12f

    private const val LEVELS_TO_A_TIER = 3
    private const val LEVELS_TO_HARDER_IDEAS = 6

    /** Quicker with every level, and less and less so. */
    fun speedOf(level: Int): Float =
        SLOWEST + FASTER * (1 - exp(-(level - 1) / GETS_FAST_OVER))

    fun tierOf(level: Int): Int =
        ((level - 1) / LEVELS_TO_A_TIER).coerceAtMost(KnownPieces.tiers.lastIndex)

    /** How far into an idea a level starts. */
    fun ideaFrom(level: Int): Int = ((level - 2) / LEVELS_TO_HARDER_IDEAS).coerceAtMost(2)
}
''')
new(L+'LevelPlan.kt','''
private const val SEED = 7_919
private const val SECOND_IDEA_FROM = 6
private const val LONG_CHASE_FROM = 9
private const val LEVELS_TO_A_CHASE = 3

/** The parts of a level in order. The first is made by hand, and after that they never run out. */
internal fun levelPlan(level: Int): List<LevelPart> =
    if (level == 1) firstLevel() else LevelPlan(level).parts()

private fun firstLevel(): List<LevelPart> = with(FirstPieces) {
    val climbs = ClimbPieces.climbs
    val highs = HighPieces.highs
    val drops = DropPieces.drops
    val chases = ChasePieces.chases
    stretch(tap, hold, climbs[0], highs[3]) + LevelPart.Lantern +
        stretch(slide, gap, drops[0], highs[0]) + LevelPart.Lantern +
        stretch(dash, RestPieces.power, climbs[1], highs[1], slam) + LevelPart.Lantern +
        stretch(climbs[3], DropPieces.under, drops[1], drops[2]) + LevelPart.Lantern +
        LevelPart.ChaseStarts + stretch(chases[0], chases[1])
}

private fun stretch(vararg pieces: LevelPiece): List<LevelPart> = pieces.map(LevelPart::Roofs)

/** Something known, what the level is about, up, along and down, twice, and then a chase. */
private class LevelPlan(private val level: Int) {
    private val dice = Dice(level * SEED)
    private val used = mutableSetOf<LevelPiece>()
    private val tier = LevelTuning.tierOf(level)
    private val harder = LevelTuning.ideaFrom(level)

    fun parts(): List<LevelPart> =
        stretch(known(), idea(0), fresh(ClimbPieces.climbs), fresh(HighPieces.highs)) +
            LevelPart.Lantern +
            stretch(fresh(RestPieces.rests), idea(1), secret(), fresh(ClimbPieces.climbs)) +
            LevelPart.Lantern +
            stretch(RestPieces.power, fresh(KnownPieces.tiers[tier]), fresh(HighPieces.highs)) +
            stretch(fresh(DropPieces.drops), idea(2), secret()) + secondIdea() +
            LevelPart.Lantern +
            stretch(fresh(DropPieces.drops), known()) +
            LevelPart.ChaseStarts + chase()

    private fun fresh(pieces: List<LevelPiece>): LevelPiece {
        val unused = pieces - used
        return dice.pick(unused.ifEmpty { pieces }).also { piece -> used += piece }
    }

    private fun known(): LevelPiece =
        fresh(KnownPieces.tiers[(tier - dice.below(2)).coerceAtLeast(0)])

    private fun secret(): LevelPiece = fresh(RestPieces.secrets)

    private fun idea(index: Int): LevelPiece {
        val idea = IdeaPieces.ideas[(level - 2) % IdeaPieces.ideas.size]
        return idea[(index + harder).coerceAtMost(idea.lastIndex)]
    }

    private fun secondIdea(): List<LevelPart> {
        if (level < SECOND_IDEA_FROM) return emptyList()
        val idea = dice.pick(IdeaPieces.ideas)
        return stretch(idea[harder.coerceAtMost(idea.lastIndex)])
    }

    private fun chase(): List<LevelPart> {
        val chases = ChasePieces.chases.take(2 + level / LEVELS_TO_A_CHASE)
        val times = if (level < LONG_CHASE_FROM) 2 else 3
        return List(times) { LevelPart.Roofs(fresh(chases)) }
    }
}
''')
new(L+'LevelBuilder.kt','''
private const val SEED = 31
private const val STARTS_AT = -260f
private const val FIRST_HOUSE_ENDS = 250f
private const val LOOKS = 3
private const val HANGS = 13f
private const val LANTERN_BEATS = 2f
private const val CHASE_ENDS_AFTER = 3f
private const val WAY_DOWN = 72f
private const val WAY_DOWN_BEATS = 5f
private const val LAST_GAP_BEATS = 0.6f
private const val LAST_AWNING_BEATS = 2f
private const val WAY_HOME_BEATS = 8.5f
private const val HOME_WIDTH = 178f
private const val LIES_DOWN_AT = 116f

/** Puts the parts of a level one behind the other. */
internal class LevelBuilder(private val number: Int) {
    private val speed = LevelTuning.speedOf(number)
    private val beat = speed * LevelTuning.BEAT
    private val dice = Dice(number * SEED)
    private val loot = LootDomain.entries[(number - 1) % LootDomain.entries.size]
    private val houses = mutableListOf<StandDomain>()
    private val ledges = mutableListOf<StandDomain>()
    private val things = mutableListOf<LevelThingDomain>()
    private val signs = mutableListOf<SignDomain>()
    private val lanterns = mutableListOf<Float>()

    // How far it is built, and how high it is there.
    private var x = STARTS_AT
    private var height = 0f
    private var chaseFrom = Float.MAX_VALUE

    fun build(parts: List<LevelPart> = levelPlan(number)): LevelDomain {
        open(StandKindDomain.HOUSE)
        growTo(FIRST_HOUSE_ENDS)
        for (part in parts) {
            when (part) {
                is LevelPart.Roofs -> add(part.piece)
                LevelPart.ChaseStarts -> chaseFrom = x
                LevelPart.Lantern -> {
                    lanterns += x + HANGS
                    growTo(x + beat * LANTERN_BEATS)
                }
            }
        }
        val chase = chaseFrom..x + beat * CHASE_ENDS_AFTER
        val edge = addWayDown()
        val home = addHome()
        val places = PlaceDomain.entries
        return LevelDomain(
            number = number,
            place = places[(number - 1) / LevelTuning.LEVELS_TO_A_PLACE % places.size],
            loot = loot,
            power = PowerDomain.entries[(number - 1) % PowerDomain.entries.size],
            speed = speed,
            houses = houses,
            ledges = ledges,
            things = things.sortedBy(LevelThingDomain::x).mapIndexed { index, thing ->
                thing.copy(index = index)
            },
            signs = signs,
            lanterns = lanterns,
            chase = chase,
            edge = edge,
            home = home,
            spot = home + LIES_DOWN_AT,
        )
    }

    private fun open(kind: StandKindDomain) {
        // Never two that look the same next to each other.
        val before = houses.lastOrNull()?.look ?: 0
        val look = (before + 1 + dice.below(LOOKS - 1)) % LOOKS
        houses += StandDomain(kind = kind, x = x, end = x, height = height, look = look)
    }

    private fun growTo(end: Float) {
        x = end
        houses[houses.lastIndex] = houses.last().copy(end = end)
    }

    private fun add(piece: LevelPiece) {
        val from = x
        val base = height
        val heights = addHouses(piece)
        for (row in piece.rows.indices) {
            for (index in 0 until piece.beats) {
                val letter = piece[row, index]
                val below = if (piece.tall) base else heights[index]
                val up = below + LevelTuning.ROW * piece.rowsUp(row)
                val start = from + index * beat
                when (letter) {
                    LevelPiece.NOTHING, in LevelPiece.ROOFS -> Unit
                    in LevelPiece.LEDGES -> {
                        // In a tall piece a ledge is drawn like a roof, by its top.
                        val top = if (piece.tall) up + LevelTuning.ROW else up
                        addLedge(kind = letter.toLedge(), start = start, top = top)
                    }
                    else -> addThing(letter = letter, x = start + beat / 2, height = up)
                }
            }
        }
    }

    /** Says how high the roof is at each beat of [piece]. */
    private fun addHouses(piece: LevelPiece): List<Float> {
        val base = height
        var overGap = false
        return List(piece.beats) { index ->
            val row = piece.roofAt(index)
            if (row == null) {
                overGap = true
                x += beat
                return@List height
            }
            val letter = piece[row, index]
            val before = height
            when {
                piece.tall -> height = base + LevelTuning.ROW * (piece.start - row)
                letter == LevelPiece.UP -> height += LevelTuning.STEP
                letter == LevelPiece.DOWN -> height -= LevelTuning.STEP
            }
            val kind = when (letter) {
                LevelPiece.AWNING -> StandKindDomain.AWNING
                else -> StandKindDomain.HOUSE
            }
            val higher = piece.tall && height != before
            if (overGap || higher || kind != houses.last().kind) open(kind)
            overGap = false
            growTo(x + beat)
            height
        }
    }

    private fun addLedge(kind: StandKindDomain, start: Float, top: Float) {
        val last = ledges.lastOrNull()
        val goesOn = last?.kind == kind && last.height == top && abs(last.end - start) < 1
        if (last != null && goesOn) {
            ledges[ledges.lastIndex] = last.copy(end = last.end + beat)
        } else {
            ledges += StandDomain(kind = kind, x = start, end = start + beat, height = top)
        }
    }

    private fun addThing(letter: Char, x: Float, height: Float) {
        if (letter.isDigit()) {
            val lesson = LessonDomain.entries[letter.digitToInt() - 1]
            signs += SignDomain(lesson = lesson, x = x, height = height)
            return
        }
        val kind = letter.toThing()
        val hangs = kind == ThingKindDomain.FISH ||
            kind == ThingKindDomain.SECRET ||
            kind == ThingKindDomain.POWER
        things += LevelThingDomain(
            index = things.size,
            kind = kind,
            x = x,
            height = if (hangs) height + HANGS else height,
            loot = if (kind == ThingKindDomain.POT) dice.pick(LootDomain.entries - loot) else null,
        )
    }

    /** Down to the street the cat lives in. */
    private fun addWayDown(): Float {
        while (height > 0) {
            height = (height - WAY_DOWN).coerceAtLeast(0f)
            open(StandKindDomain.HOUSE)
            growTo(x + beat * WAY_DOWN_BEATS)
        }
        growTo(x + beat * WAY_DOWN_BEATS)
        return x
    }

    /** One last awning, a very long jump, and home. */
    private fun addHome(): Float {
        x += beat * LAST_GAP_BEATS
        open(StandKindDomain.AWNING)
        growTo(x + beat * LAST_AWNING_BEATS)
        x += beat * WAY_HOME_BEATS
        val home = x
        open(StandKindDomain.HOUSE)
        growTo(x + HOME_WIDTH)
        return home
    }
}

private fun LevelPiece.rowsUp(row: Int): Int =
    if (tall) start - 1 - row else rows.lastIndex - 1 - row

private fun Char.toLedge(): StandKindDomain = when (this) {
    '=' -> StandKindDomain.LEDGE
    '-' -> StandKindDomain.PLANKS
    '^' -> StandKindDomain.AWNING
    else -> error("No ledge is drawn with $this")
}

private fun Char.toThing(): ThingKindDomain = when (this) {
    'f' -> ThingKindDomain.FISH
    'G' -> ThingKindDomain.SECRET
    'o' -> ThingKindDomain.POWER
    'b' -> ThingKindDomain.POT
    'p' -> ThingKindDomain.PIGEON
    'c' -> ThingKindDomain.CACTUS
    'h' -> ThingKindDomain.CHIMNEY
    'w' -> ThingKindDomain.WASHING
    't' -> ThingKindDomain.CRATE
    else -> error("Nothing is drawn with $this")
}
''')
done()
