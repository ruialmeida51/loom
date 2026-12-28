package com.eyther.lumbridge.games.buttonbox.domain.play

import com.eyther.lumbridge.games.buttonbox.domain.BoxTuning
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxBossDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxCellDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxDrawerDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxGoalDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxMapDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxPieceDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxRoundDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxShapeDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxToolDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxWrapDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ButtonKindDomain
import com.eyther.lumbridge.games.common.domain.chance.Dice

private const val LUCK = 7919

/** Opens drawers. The same number is always the same drawer, and they never run out. */
object BoxDrawers {
    fun drawer(number: Int): BoxDrawerDomain {
        val idea = BoxIdeas.at(number)
        val kinds = Dice(seed = number * LUCK).shuffle(ButtonKindDomain.entries).take(idea.kinds)
        val goals = idea.goals(kinds)
        return BoxDrawerDomain(
            number = number,
            map = idea.map,
            kinds = kinds,
            goals = goals,
            par = idea.par,
            limit = if (BoxTuning.isLimited(number)) idea.par else null,
        )
    }

    fun open(number: Int, luck: Int): BoxRoundDomain {
        val drawer = drawer(number)
        val dice = Dice(seed = luck)
        val dealer = BoxDealer(dice = dice, nextId = 0)
        var board: BoxBoard
        do {
            val dealt = dealer.deal(shape = drawer.shape, kinds = drawer.kinds)
            board = dealt.laidOut(map = drawer.map, dealer = dealer, dice = dice)
        } while (board.findMoves().isEmpty())
        val moths = drawer.goals.filterIsInstance<BoxGoalDomain.CatchMoths>().sumOf { it.count }
        return BoxRoundDomain(
            drawer = drawer,
            board = board.wrapped(
                count = minOf(moths, BoxTuning.MOST_MOTHS),
                wrap = BoxWrapDomain.MOTH,
                dice = dice,
            ),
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

    private fun BoxIdea.goals(kinds: List<ButtonKindDomain>): List<BoxGoalDomain> {
        fun count(signs: String): Int = map.cells(signs).size
        val drawn = listOf(
            BoxGoalDomain.Unpick(
                count(BoxMapDomain.PATCHES) + 2 * count(BoxMapDomain.DOUBLE_PATCHES),
            ),
            BoxGoalDomain.Untie(count(BoxMapDomain.KNOTS)),
            BoxGoalDomain.OpenTins(count(BoxMapDomain.TIN + BoxMapDomain.DOUBLE_TIN)),
            BoxGoalDomain.BringDown(count(BoxMapDomain.KEYS) + moreKeys),
            BoxGoalDomain.CatchMoths(moths),
        ) + BoxBossDomain.entries.filter { boss -> count(boss.sign) > 0 }.map { boss ->
            BoxGoalDomain.Beat(boss = boss, count = hits)
        }
        return drawn.filter { it.count > 0 } + kinds.take(collect).map { kind ->
            BoxGoalDomain.Collect(kind = kind, count = each)
        }
    }

    private fun BoxBoard.laidOut(map: BoxMapDomain, dealer: BoxDealer, dice: Dice): BoxBoard {
        fun lay(signs: String, piece: () -> BoxPieceDomain): Map<BoxCellDomain, BoxPieceDomain> =
            map.cells(signs).associateWith { piece() }
        // A thimble is only ever earned.
        val tools = BoxToolDomain.entries.minus(BoxToolDomain.THIMBLE)
        val laid = lay(BoxMapDomain.TIN) { BoxPieceDomain.Tin(id = dealer.takeId(), lids = 1) } +
            lay(BoxMapDomain.DOUBLE_TIN) { BoxPieceDomain.Tin(id = dealer.takeId(), lids = 2) } +
            lay(BoxMapDomain.KEYS) { BoxPieceDomain.Key(id = dealer.takeId()) } +
            lay(BoxMapDomain.TOOLS) {
                BoxPieceDomain.Tool(id = dealer.takeId(), tool = dice.pick(tools))
            }
        val bosses = BoxBossDomain.entries.flatMap { boss ->
            map.cells(boss.sign).mapIndexed { part, cell ->
                cell to BoxPieceDomain.Boss(id = dealer.takeId(), boss = boss, part = part)
            }
        }
        val knotted = map.cells(BoxMapDomain.KNOTS).mapNotNull { cell ->
            when (val button = this[cell]) {
                is BoxPieceDomain.Button -> cell to button.copy(wrap = BoxWrapDomain.KNOT)
                else -> null
            }
        }
        return with(laid + knotted + bosses).copy(
            patches = BoxCellDomain.everyCell.map { cell ->
                when (map[cell]) {
                    in BoxMapDomain.DOUBLE_PATCHES -> 2
                    in BoxMapDomain.PATCHES -> 1
                    else -> 0
                }
            },
        )
    }

    private val BoxBossDomain.sign: String
        get() = when (this) {
            BoxBossDomain.GIANT_KNOT -> BoxMapDomain.GIANT_KNOT
            BoxBossDomain.MOTH_QUEEN -> BoxMapDomain.MOTH_QUEEN
        }
}
