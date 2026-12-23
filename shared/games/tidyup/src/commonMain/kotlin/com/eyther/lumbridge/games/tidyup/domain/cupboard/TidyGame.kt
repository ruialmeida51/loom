package com.eyther.lumbridge.games.tidyup.domain.cupboard

import com.eyther.lumbridge.games.tidyup.domain.TidyTuning
import com.eyther.lumbridge.games.tidyup.domain.model.CupboardDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyMoveDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyNewsDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyProgressDomain
import kotlinx.coroutines.flow.toList

/** One person's house: the cupboard being tidied, and what comes of it. */
class TidyGame(start: TidyProgressDomain) {
    private val news = mutableListOf<TidyNewsDomain>()

    var progress: TidyProgressDomain = start
        private set

    var cupboard: CupboardDomain? = null
        private set

    var onWall: Boolean = false
        private set

    /** What happened since the last call. */
    fun takeNews(): List<TidyNewsDomain> = news.toList().also { news.clear() }

    /** Carries on with what was left half done, or fills a new one. */
    fun onOpened(wall: Boolean, seed: Int) {
        onWall = wall
        val kept = if (wall) progress.wallCupboard else progress.cupboard
        val number = if (wall) {
            TidyTuning.WALL_STARTS_AT + progress.wallLength
        } else {
            progress.nextCupboard
        }
        cupboard = kept ?: CupboardFiller(seed).fill(number)
        news.clear()
        keep()
    }

    /** Fills the same cupboard again, just to tidy it once more. */
    fun onMessedUp(seed: Int) {
        val current = cupboard ?: return
        cupboard = CupboardFiller(seed).fill(current.number)
        news.clear()
        keep()
    }

    /** False when it changes nothing. */
    fun onMove(move: TidyMoveDomain): Boolean {
        val current = cupboard ?: return false
        if (current.finished) return false
        val moved = current.after(move)
        if (moved.moves == current.moves) return false
        cupboard = if (moved.order > current.order) better(current, moved, move) else moved
        settle(before = current)
        return true
    }

    /** Bram cannot watch any longer and does a few himself. */
    fun onAskedBram(): Boolean {
        val moves = List(TidyTuning.BRAM_DOES) { cupboard?.bestMove()?.let(::onMove) }
        return moves.any { it == true }
    }

    /** Takes what was hidden. False when it is still behind something or already yours. */
    fun onFindTaken(): Boolean {
        val current = cupboard ?: return false
        val hidden = current.hidden
        if (hidden.shelf == null || hidden.taken) return false
        cupboard = current.copy(hidden = hidden.copy(taken = true))
        news += TidyNewsDomain.Found(
            find = hidden.find,
            first = hidden.find !in progress.finds,
        )
        progress = progress.copy(finds = progress.finds + hidden.find)
        keep()
        return true
    }

    private fun better(
        before: CupboardDomain,
        after: CupboardDomain,
        move: TidyMoveDomain,
    ): CupboardDomain {
        val chain = before.chain + 1
        val points = TidyTuning.POINTS * chain.coerceAtMost(TidyTuning.MOST_CHAIN)
        val shelf = after.shelves.indexOfFirst { shelf ->
            shelf.things.any { it.id == move.thing }
        }
        news += TidyNewsDomain.PutRight(shelf = shelf, points = points, chain = chain)
        return after.copy(chain = chain, points = after.points + points)
    }

    private fun settle(before: CupboardDomain) {
        val current = cupboard ?: return
        val done = current.shelves.indices.filter { current.isTidy(it) && !before.isTidy(it) }
        news += done.map(TidyNewsDomain::ShelfTidy)
        val settled = current.copy(
            points = current.points + done.size * TidyTuning.SHELF_POINTS,
        )
        cupboard = settled
        if (settled.finished) {
            progress = progress.copy(
                thingsPutRight = progress.thingsPutRight + settled.things,
                wallLength = progress.wallLength + if (onWall) 1 else 0,
                nextCupboard = if (onWall) {
                    progress.nextCupboard
                } else {
                    maxOf(progress.nextCupboard, settled.number + 1)
                },
            )
        }
        keep()
    }

    private fun keep() {
        val unfinished = cupboard?.let { if (it.finished) null else it }
        progress = if (onWall) {
            progress.copy(wallCupboard = unfinished)
        } else {
            progress.copy(cupboard = unfinished)
        }
    }
}
