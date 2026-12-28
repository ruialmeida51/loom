package com.eyther.lumbridge.games.sockmatch.domain.wash

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.sockmatch.domain.SockTuning
import com.eyther.lumbridge.games.sockmatch.domain.model.LaunderetteThingDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.RareSockDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockHelperDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockKindDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockNewsDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockProgressDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.WashDomain

/**
 * One person's launderette: the wash going on, and what comes of it. Only the ViewModel and the
 * tests use it.
 */
class SockGame(start: SockProgressDomain) {
    private var washing: SockWash? = null
    private val news = mutableListOf<SockNewsDomain>()

    var progress: SockProgressDomain = start
        private set

    val wash: WashDomain? get() = washing?.wash

    /** What happened since the last call. */
    fun takeNews(): List<SockNewsDomain> = news.toList().also { news.clear() }

    /** Carries on with what was left half done, or starts over when it is to be [fresh]. */
    fun onOpened(endless: Boolean, fresh: Boolean, seed: Int) {
        val kept = if (endless) progress.endlessWash else progress.wash
        washing = SockWash(
            if (kept == null || fresh) {
                WashDomain(
                    number = progress.nextWash,
                    endless = endless,
                    seed = seed,
                    rare = rare(seed),
                )
            } else {
                kept
            },
        )
        news.clear()
        // The first load is no news.
        washing?.takeNews()
        keep()
    }

    fun onTaken(id: Int): Boolean = play { onTaken(id) }

    fun onUndo(): Boolean = play { onUndo() }

    fun onHelper(helper: SockHelperDomain): Boolean = play { onHelper(helper) }

    /** False when there are too few buttons for it. */
    fun onBought(thing: LaunderetteThingDomain): Boolean {
        if (thing in progress.things || progress.buttons < thing.price) return false
        progress = progress.copy(
            buttons = progress.buttons - thing.price,
            things = progress.things + thing,
        )
        return true
    }

    private fun play(move: SockWash.() -> Boolean): Boolean {
        val current = washing ?: return false
        val before = current.wash
        if (!current.move()) return false
        for (item in current.takeNews()) {
            news += item
            when (item) {
                is SockNewsDomain.Folded -> remember(item.socks.first().kind)
                is SockNewsDomain.RareFound ->
                    progress = progress.copy(rares = progress.rares + item.rare)
                else -> Unit
            }
        }
        progress = progress.copy(
            buttons = progress.buttons + current.wash.buttons - before.buttons,
        )
        if (current.wash.finished) {
            progress = progress.copy(nextWash = maxOf(progress.nextWash, before.number + 1))
        }
        keep()
        return true
    }

    // Not in every pile, and never one that is in the drawer or in the other pile already.
    private fun rare(seed: Int): RareSockDomain? {
        // The pile itself is dealt with the seed, so this must not be the same luck.
        val dice = Dice(seed = seed + 1)
        if (!dice.chance(SockTuning.RARE_CHANCE)) return null
        val known = progress.rares + setOfNotNull(progress.wash?.rare, progress.endlessWash?.rare)
        return RareSockDomain.entries.firstOrNull { it !in known }
    }

    private fun remember(kind: SockKindDomain) {
        val folded = (progress.drawer[kind] ?: 0) + 1
        progress = progress.copy(drawer = progress.drawer + (kind to folded))
        if (folded == SockTuning.FOLDS_FOR_A_NAME) news += SockNewsDomain.Named(kind)
    }

    private fun keep() {
        val current = wash ?: return
        progress = if (current.endless) {
            progress.copy(
                endlessWash = current,
                mostFolds = maxOf(progress.mostFolds, current.folds),
            )
        } else {
            progress.copy(wash = if (current.finished || current.lost) null else current)
        }
    }
}
