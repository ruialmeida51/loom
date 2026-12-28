package com.eyther.lumbridge.games.sockmatch.domain.wash

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.sockmatch.domain.SockTuning
import com.eyther.lumbridge.games.sockmatch.domain.model.SleepingCatDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockKindDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.WashDomain
import kotlin.math.ceil

private const val MIDDLE_X = 195f
private const val MIDDLE_Y = 402f
private const val COLUMN = 56f
private const val ROW = 62f
private const val WIDE_COLUMNS = 6
private const val WIDE_ROWS = 7
private const val PART_OF_SPOTS_USED = 0.62f
private const val NUDGE = 7f
private const val MOST_TURN = 23f
private const val NEAR_MIDDLE_ACROSS = 75f
private const val NEAR_MIDDLE_DOWN = 100f

/** Tips more washing onto the pile: always whole sets of three, dropped in layers. */
internal class WashLoader(private val dice: Dice) {

    private data class Tipped(val kind: SockKindDomain, val gold: Boolean)

    fun load(wash: WashDomain): WashDomain {
        val plain = pile(wash = wash, bag = bag(wash))
        val added = hideRare(wash = wash, pile = SockTricks(dice).play(wash = wash, pile = plain))
        return wash.copy(
            pile = wash.pile + added,
            nextId = wash.nextId + added.size,
            cat = cat(wash) ?: wash.cat,
            loads = wash.loads + 1,
        )
    }

    private fun kinds(wash: WashDomain): Int {
        val kinds = if (wash.endless) {
            SockTuning.ENDLESS_FIRST_KINDS + wash.loads * SockTuning.ENDLESS_KINDS_PER_LOAD
        } else {
            SockTuning.FIRST_KINDS + wash.number * SockTuning.KINDS_PER_WASH
        }
        return kinds.toInt().coerceAtMost(
            if (wash.limited) SockTuning.LIMITED_KINDS else SockKindDomain.entries.size,
        )
    }

    private fun sets(wash: WashDomain): Int = when {
        !wash.endless -> (SockTuning.FIRST_SETS + wash.number * SockTuning.SETS_PER_WASH)
            .coerceAtMost(if (wash.limited) SockTuning.LIMITED_SETS else SockTuning.MOST_SETS)
        wash.loads == 0 -> SockTuning.ENDLESS_FIRST_SETS
        else -> SockTuning.ENDLESS_SETS
    }

    private fun bag(wash: WashDomain): List<Tipped> {
        val all = SockKindDomain.entries
        val first = dice.below(all.size)
        val kinds = kinds(wash)
        val sets = List(sets(wash)) {
            Tipped(
                kind = all[(first + dice.below(kinds)) % all.size],
                gold = dice.chance(SockTuning.GOLD_CHANCE),
            )
        }
        return dice.shuffle(sets.flatMap { set -> List(SockTuning.SET) { set } })
    }

    private fun pile(wash: WashDomain, bag: List<Tipped>): List<SockDomain> {
        var layer = (wash.pile.maxOfOrNull(SockDomain::layer) ?: -1) + 1
        val pile = mutableListOf<SockDomain>()
        while (pile.size < bag.size) {
            for ((x, y) in spots(layer).take(bag.size - pile.size)) {
                val tipped = bag[pile.size]
                pile += SockDomain(
                    id = wash.nextId + pile.size,
                    kind = tipped.kind,
                    gold = tipped.gold,
                    x = x + dice.between(from = -NUDGE, to = NUDGE),
                    y = y + dice.between(from = -NUDGE, to = NUDGE),
                    layer = layer,
                    turn = dice.between(from = -MOST_TURN, to = MOST_TURN),
                )
            }
            layer++
        }
        return pile
    }

    // Low enough to need some folding first.
    private fun hideRare(wash: WashDomain, pile: List<SockDomain>): List<SockDomain> {
        if (wash.rare == null || wash.loads > 0) return pile
        val rare = SockDomain(
            id = wash.nextId + pile.size,
            // It has no pair, so its pattern never counts.
            kind = SockKindDomain.STRIPES,
            gold = false,
            x = MIDDLE_X + dice.between(from = -NEAR_MIDDLE_ACROSS, to = NEAR_MIDDLE_ACROSS),
            y = MIDDLE_Y + dice.between(from = -NEAR_MIDDLE_DOWN, to = NEAR_MIDDLE_DOWN),
            layer = -1,
            turn = dice.between(from = -MOST_TURN, to = MOST_TURN),
            rare = wash.rare,
        )
        return pile + rare
    }

    // Every other layer lies between the socks of the one below it.
    private fun spots(layer: Int): List<Pair<Float, Float>> {
        val narrower = layer % 2
        val columns = WIDE_COLUMNS - narrower
        val rows = WIDE_ROWS - narrower
        val spots = List(columns * rows) { index ->
            val column = index % columns - (columns - 1) / 2f
            val row = index / columns - (rows - 1) / 2f
            MIDDLE_X + column * COLUMN to MIDDLE_Y + row * ROW
        }
        return dice.shuffle(spots).take(ceil(spots.size * PART_OF_SPOTS_USED).toInt())
    }

    private fun cat(wash: WashDomain): SleepingCatDomain? {
        val likesIt = wash.endless || wash.number >= SockTuning.CAT_FROM_WASH
        if (!likesIt || wash.loads % SockTuning.CAT_EVERY_LOADS != 0) return null
        return SleepingCatDomain(
            x = MIDDLE_X + dice.between(from = -NEAR_MIDDLE_ACROSS, to = NEAR_MIDDLE_ACROSS),
            y = MIDDLE_Y + dice.between(from = -NEAR_MIDDLE_DOWN, to = NEAR_MIDDLE_DOWN),
            foldsLeft = SockTuning.CAT_STAYS_FOLDS,
        )
    }
}
