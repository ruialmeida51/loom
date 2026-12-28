package com.eyther.lumbridge.games.buttonbox.domain.play

import com.eyther.lumbridge.games.buttonbox.domain.BoxTuning
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxMapDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ButtonKindDomain

private const val FIRST_KINDS = 5

// The first ones never come back.
private const val EASY_DRAWERS = 5

// What every time round adds: more of each kind, more swaps, and a tenth more hits for a boss.
private const val HARDER_BY = 4
private const val LONGER_BY = 2
private const val HITS_PER_MORE_HIT = 10

/**
 * What one drawer is about. What the map holds is what has to go.
 *
 * @param par how many swaps it takes somebody who pays attention.
 * @param collect how many kinds of button it asks for, [each] of them this many times.
 * @param moreKeys that come in once the drawn ones are out.
 * @param hits how much a boss takes before it leaves.
 */
internal data class BoxIdea(
    val map: BoxMapDomain,
    val par: Int,
    val kinds: Int = FIRST_KINDS,
    val collect: Int = 0,
    val each: Int = 0,
    val moths: Int = 0,
    val moreKeys: Int = 0,
    val hits: Int = 0,
)

/**
 * Drawers made by hand, each with a thing of its own. What is new comes alone the first time, and
 * every third has a limit. After the last they start again behind the easy ones: mirrored, and
 * asking for more every time round.
 */
internal object BoxIdeas {
    fun at(number: Int): BoxIdea {
        val index = number - 1
        if (index < Drawn.size) return Drawn[index]
        val again = index - EASY_DRAWERS
        val length = Drawn.size - EASY_DRAWERS
        val round = again / length
        val idea = Drawn[EASY_DRAWERS + again % length]
        return idea.copy(
            map = if (round % 2 == 1) idea.map.mirrored() else idea.map,
            kinds = if (round > 1) {
                (idea.kinds + 1).coerceAtMost(ButtonKindDomain.entries.size)
            } else {
                idea.kinds
            },
            hits = idea.hits + round * idea.hits / HITS_PER_MORE_HIT,
            collect = idea.collect.coerceAtLeast(1),
            each = (idea.each + round * HARDER_BY).coerceAtMost(BoxTuning.MOST_OF_A_KIND),
            par = idea.par + round * LONGER_BY,
        )
    }

    private val Drawn: List<BoxIdea> = listOf(
        // Four of a kind in a square leave a needle here all the time.
        BoxIdea(
            map = BoxMapDomain.FULL,
            par = 12,
            kinds = 4,
            collect = 1,
            each = 45,
        ),
        // Two tools to try.
        BoxIdea(
            map = map(
                "#######",
                "#######",
                "#######",
                "##*#*##",
                "#######",
                "#######",
                "#######",
                "#######",
            ),
            par = 15,
            collect = 2,
            each = 32,
        ),
        // A heart.
        BoxIdea(
            map = map(
                "#######",
                "#22#22#",
                "2222222",
                "2222222",
                "#22222#",
                "##222##",
                "###2###",
                "#######",
            ),
            par = 21,
        ),
        // A hole in the middle.
        BoxIdea(
            map = map(
                "#######",
                "#######",
                "#######",
                "##...##",
                "##...##",
                "#######",
                "#######",
                "#######",
            ),
            par = 24,
            collect = 2,
            each = 32,
        ),
        // Cut corners.
        BoxIdea(
            map = map(
                ".#####.",
                "#######",
                "#######",
                "#######",
                "#######",
                "#######",
                "#######",
                ".#####.",
            ),
            par = 22,
            collect = 1,
            each = 40,
        ),
        // Three belts.
        BoxIdea(
            map = map(
                "#######",
                "xxxxxxx",
                "#######",
                "xxxxxxx",
                "#######",
                "xxxxxxx",
                "#######",
                "#######",
            ),
            par = 18,
            collect = 1,
            each = 32,
        ),
        // A box full of tools.
        BoxIdea(
            map = map(
                "*#####*",
                "#######",
                "##*#*##",
                "#######",
                "#######",
                "##*#*##",
                "#######",
                "*#####*",
            ),
            par = 22,
            collect = 3,
            each = 36,
        ),
        // The giant knot.
        BoxIdea(
            map = map(
                "#######",
                "#######",
                "##GGG##",
                "##GGG##",
                "##GGG##",
                "#######",
                "#######",
                "#######",
            ),
            par = 18,
            hits = 60,
        ),
        // Two trays with a floor.
        BoxIdea(
            map = map(
                "###.###",
                "###.###",
                "###.###",
                "+++.+++",
                "+++.+++",
                "+++.+++",
                "#######",
                "#######",
            ),
            par = 19,
            collect = 1,
            each = 24,
        ),
        // A diamond.
        BoxIdea(
            map = map(
                "..###..",
                ".#222#.",
                "##222##",
                "#22222#",
                "#22222#",
                "##222##",
                ".#222#.",
                "..###..",
            ),
            par = 16,
        ),
        // Keys fall in from the top.
        BoxIdea(
            map = map(
                "#k###k#",
                "#######",
                "#######",
                "#######",
                ".#####.",
                ".#####.",
                "#######",
                "#######",
            ),
            par = 18,
            moreKeys = 1,
        ),
        // A tiny tray where everything goes off.
        BoxIdea(
            map = map(
                ".......",
                ".#####.",
                ".#####.",
                ".#####.",
                ".#####.",
                ".#####.",
                ".#####.",
                ".......",
            ),
            par = 19,
            kinds = 4,
            collect = 3,
            each = 40,
        ),
        // Moths.
        BoxIdea(
            map = map(
                "#######",
                "##t#t##",
                "#######",
                "#######",
                "#######",
                "##t#t##",
                "#######",
                "#######",
            ),
            par = 18,
            moths = 18,
        ),
        // Two walls of tins.
        BoxIdea(
            map = map(
                "#######",
                "#######",
                "#######",
                "T#T#T#T",
                "#######",
                "#T#T#T#",
                "#######",
                "#######",
            ),
            par = 16,
            collect = 1,
            each = 24,
        ),
        // Buttons, and tins in the way.
        BoxIdea(
            map = map(
                "#######",
                "##T#T##",
                "#######",
                "#######",
                "##T#T##",
                "#######",
                "#######",
                "#######",
            ),
            par = 18,
            collect = 2,
            each = 30,
        ),
        // The moth queen.
        BoxIdea(
            map = map(
                "#######",
                "#######",
                "#######",
                "##QQ###",
                "##QQ###",
                "#######",
                "#######",
                "#######",
            ),
            par = 18,
            moths = 8,
            hits = 36,
        ),
        // A key over a shelf of tins.
        BoxIdea(
            map = map(
                "##k#k##",
                "#######",
                "#######",
                "#######",
                "#ttttt#",
                "#######",
                ".#####.",
                ".#####.",
            ),
            par = 18,
            moreKeys = 1,
        ),
        // A ring.
        BoxIdea(
            map = map(
                "+++++++",
                "+#####+",
                "+#...#+",
                "+#...#+",
                "+#...#+",
                "+#...#+",
                "+#####+",
                "+++++++",
            ),
            par = 22,
            collect = 1,
            each = 20,
        ),
        // Hourglass, tied at the neck.
        BoxIdea(
            map = map(
                "#######",
                "#######",
                ".#####.",
                "..xxx..",
                "..xxx..",
                ".#####.",
                "#######",
                "#######",
            ),
            par = 26,
            collect = 1,
            each = 36,
        ),
        // Four keys.
        BoxIdea(
            map = map(
                "#k###k#",
                "#######",
                "#######",
                "#######",
                "#######",
                "#######",
                "#######",
                "#######",
            ),
            par = 23,
            moreKeys = 2,
        ),
        // Stairs.
        BoxIdea(
            map = map(
                "##.....",
                "####...",
                "#####..",
                "######.",
                "#######",
                "#######",
                "#++++++",
                "#++++++",
            ),
            par = 18,
            collect = 2,
            each = 24,
        ),
        // Six kinds, and tools to deal with them.
        BoxIdea(
            map = map(
                "#######",
                "#*###*#",
                "#######",
                "#######",
                "###*###",
                "#######",
                "#*###*#",
                "#######",
            ),
            par = 23,
            kinds = 6,
            collect = 3,
            each = 24,
        ),
        // Her initial.
        BoxIdea(
            map = map(
                "#######",
                "##222##",
                "#2###2#",
                "#2###2#",
                "#2###2#",
                "#2###2#",
                "##222##",
                "#######",
            ),
            par = 17,
            moths = 8,
        ),
        // Double lids.
        BoxIdea(
            map = map(
                "#######",
                "#######",
                "#T#T#T#",
                "#######",
                "#######",
                "#T#T#T#",
                "#######",
                "#######",
            ),
            par = 16,
            collect = 1,
            each = 30,
        ),
        // A bit of everything.
        BoxIdea(
            map = map(
                "###k###",
                "#######",
                "#x###x#",
                "##222##",
                "##222##",
                "#x###x#",
                "#######",
                "#######",
            ),
            par = 18,
            moreKeys = 2,
        ),
    )

    private fun map(vararg rows: String): BoxMapDomain = BoxMapDomain(rows = rows.toList())
}
