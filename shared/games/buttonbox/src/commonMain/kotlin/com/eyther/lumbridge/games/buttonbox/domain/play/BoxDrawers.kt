package com.eyther.lumbridge.games.buttonbox.domain.play

import com.eyther.lumbridge.games.buttonbox.domain.BoxTuning
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxDrawerDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxGoalDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxRoundDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxShapeDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxWrapDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ButtonKindDomain
import com.eyther.lumbridge.games.common.domain.chance.Dice
import kotlinx.coroutines.flow.map

private const val LUCK = 7919
private const val HALF = 0.5f

/** Opens drawers. The same number is always the same drawer, and they never run out. */
object BoxDrawers {
    fun drawer(number: Int): BoxDrawerDomain {
        val dice = Dice(seed = number * LUCK)
        val shape = when {
            number < BoxTuning.SHAPE_DRAWER -> BoxShapeDomain.FULL
            number == BoxTuning.SHAPE_DRAWER -> BoxShapeDomain.ROUNDED
            else -> dice.pick(BoxShapeDomain.entries)
        }
        val kinds = dice.shuffle(ButtonKindDomain.entries).take(BoxTuning.kinds(number))
        val goals = goals(number = number, shape = shape, kinds = kinds, dice = dice)
        return BoxDrawerDomain(
            number = number,
            shape = shape,
            kinds = kinds,
            goals = goals,
            par = BoxTuning.par(goals = goals, kinds = kinds.size),
        )
    }

    fun open(number: Int, luck: Int): BoxRoundDomain {
        val drawer = drawer(number)
        val dice = Dice(seed = luck)
        val dealer = BoxDealer(dice = dice, nextId = 0)
        val dealt = dealer.deal(shape = drawer.shape, kinds = drawer.kinds)
        val board = drawer.goals.fold(dealt) { board, goal -> board.preparedFor(goal, dice) }
        return BoxRoundDomain(
            drawer = drawer,
            board = board,
            left = drawer.goals.map(BoxGoalDomain::count),
            nextId = dealer.id,
            luck = dice.seed,
        )
    }

    fun openBottomless(luck: Int): BoxRoundDomain {
        val dice = Dice(seed = luck)
        val dealer = BoxDealer(dice = dice, nextId = 0)
        val kinds = ButtonKindDomain.entries.take(BoxTuning.kindsAfter(jars = 0))
        return BoxRoundDomain(
            drawer = null,
            board = dealer.deal(shape = BoxShapeDomain.FULL, kinds = kinds),
            left = emptyList(),
            nextId = dealer.id,
            luck = dice.seed,
        )
    }

    // A new idea comes alone the first time, and mixed with the others from then on.
    private fun goals(
        number: Int,
        shape: BoxShapeDomain,
        kinds: List<ButtonKindDomain>,
        dice: Dice,
    ): List<BoxGoalDomain> {
        val weight = BoxTuning.weight(number)
        val unpick = BoxGoalDomain.Unpick((shape.cells.size * (0.25f + weight * HALF)).toInt())
        val untie = BoxGoalDomain.Untie(9 + (weight * 16).toInt())
        val moths = BoxGoalDomain.CatchMoths(4 + (weight * 10).toInt())
        val special = buildList {
            if (number >= BoxTuning.PATCH_DRAWER) add(unpick)
            if (number >= BoxTuning.KNOT_DRAWER) add(untie)
            if (number >= BoxTuning.MOTH_DRAWER) add(moths)
        }
        val collect = kinds.map { kind ->
            BoxGoalDomain.Collect(kind = kind, count = 10 + (weight * 26).toInt())
        }
        return when {
            number == BoxTuning.PATCH_DRAWER -> listOf(unpick)
            number == BoxTuning.KNOT_DRAWER -> listOf(untie)
            number == BoxTuning.MOTH_DRAWER -> listOf(moths)
            special.isEmpty() || dice.chance(HALF * HALF) -> collect.take(2 + number % 2)
            dice.chance(HALF) || special.size == 1 -> listOf(dice.pick(special)) + collect.take(1)
            else -> dice.shuffle(special).take(2)
        }
    }

    private fun BoxBoard.preparedFor(goal: BoxGoalDomain, dice: Dice): BoxBoard = when (goal) {
        is BoxGoalDomain.Collect -> this
        is BoxGoalDomain.Unpick -> patched(goal.count, dice)
        is BoxGoalDomain.Untie -> wrapped(goal.count, BoxWrapDomain.KNOT, dice)
        is BoxGoalDomain.CatchMoths ->
            wrapped(minOf(goal.count, BoxTuning.MOST_MOTHS), BoxWrapDomain.MOTH, dice)
    }

    private fun BoxBoard.patched(count: Int, dice: Dice): BoxBoard {
        val chosen = dice.shuffle(shape.cells).take(count).toSet()
        return copy(patches = BoxBoard.everyCell.map { cell -> if (cell in chosen) 1 else 0 })
    }
}
