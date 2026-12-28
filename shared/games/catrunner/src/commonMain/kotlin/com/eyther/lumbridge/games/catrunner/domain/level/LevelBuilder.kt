package com.eyther.lumbridge.games.catrunner.domain.level

import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.LessonDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.LevelDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.LevelThingDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.SignDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.StandDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.StandKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.ThingKindDomain
import com.eyther.lumbridge.games.common.domain.chance.Dice
import kotlin.math.abs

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
