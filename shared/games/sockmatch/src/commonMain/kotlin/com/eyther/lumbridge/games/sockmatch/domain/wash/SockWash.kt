package com.eyther.lumbridge.games.sockmatch.domain.wash

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.sockmatch.domain.SockTuning
import com.eyther.lumbridge.games.sockmatch.domain.model.SockDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockHelperDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockKindDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockNewsDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.WashDomain
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.toList

/**
 * Folding a pile, without a screen. A tap takes a sock to the line, and three of a kind fold
 * themselves. Nothing can be lost: a full line only sends three socks to the chair.
 */
internal class SockWash(start: WashDomain) {
    private val dice = Dice(seed = start.seed)
    private val news = mutableListOf<SockNewsDomain>()

    var wash: WashDomain = start
        private set

    init {
        if (start.loads == 0) load()
    }

    /** What happened since the last call. */
    fun takeNews(): List<SockNewsDomain> = news.toList().also { news.clear() }

    /** False when something lies on top of the sock. */
    fun onTaken(id: Int): Boolean {
        val sock = wash.pile.firstOrNull { it.id == id } ?: return false
        if (id in wash.covered) return false
        hang(listOf(sock))
        return true
    }

    /** Lays the last sock back on top. False when it has been folded or sits on the chair. */
    fun onUndo(): Boolean {
        val last = wash.hung.lastOrNull()
        val sock = wash.line.firstOrNull { it.id == last } ?: return false
        val top = wash.pile.maxOfOrNull(SockDomain::layer) ?: 0
        wash = wash.copy(
            pile = wash.pile + sock.copy(layer = top + 1),
            line = wash.line - sock,
            hung = wash.hung.dropLast(1),
        )
        return true
    }

    /** False when there is none left, or nothing for it to do. */
    fun onHelper(helper: SockHelperDomain): Boolean {
        val left = wash.helpers[helper] ?: 0
        if (left == 0 || wash.pile.isEmpty()) return false
        val started = wash.line + wash.chair
        if (helper == SockHelperDomain.ANY_SOCK && started.isEmpty()) return false
        wash = wash.copy(helpers = wash.helpers + (helper to left - 1))
        when (helper) {
            SockHelperDomain.ANY_SOCK -> finishSet(mostOf(started))
            SockHelperDomain.DRUM_BALL -> finishSet(mostOf(wash.pile))
            SockHelperDomain.TUMBLE -> tumble()
        }
        return true
    }

    private fun load() {
        wash = WashLoader(dice).load(wash)
        keepSeed()
        news += SockNewsDomain.Loaded
    }

    private fun hang(socks: List<SockDomain>) {
        var line = wash.line
        for (sock in socks) {
            val beside = line.indexOfLast { it.kind == sock.kind }
            val at = if (beside < 0) line.size else beside + 1
            line = line.take(at) + sock.copy(insideOut = false) + line.drop(at)
        }
        wash = wash.copy(
            pile = wash.pile - socks.toSet(),
            line = line,
            hung = wash.hung + socks.map(SockDomain::id),
            sinceFold = wash.sinceFold + socks.size,
        )
        val set = (wash.line + wash.chair).groupBy(SockDomain::kind).values
            .firstOrNull { it.size >= SockTuning.SET }
        when {
            set != null -> fold(set)
            wash.line.size >= SockTuning.PEGS -> toTheChair()
        }
    }

    private fun fold(socks: List<SockDomain>) {
        val line = wash.line - socks.toSet()
        val chair = wash.chair - socks.toSet()
        val gold = socks.any(SockDomain::gold)
        val neat = wash.sinceFold <= SockTuning.NEAT_WITHIN_SOCKS
        val emptied = line.isEmpty() && chair.isEmpty()
        wash = wash.copy(
            line = line,
            chair = chair,
            hung = emptyList(),
            folds = wash.folds + 1,
            streak = wash.streak + if (neat) SockTuning.NEAT_STREAK else 1,
            sinceFold = 0,
        )
        val points = SockTuning.POINTS * wash.multiplier *
            (if (gold) SockTuning.GOLD_TIMES else 1) *
            (if (emptied) SockTuning.EMPTY_LINE_TIMES else 1)
        wash = wash.copy(
            points = wash.points + points,
            buttons = wash.buttons + buttonsFor(gold),
        )
        news += SockNewsDomain.Folded(
            socks = socks,
            points = points,
            gold = gold,
            neat = neat,
            emptied = emptied,
        )
        if (wash.folds % SockTuning.FOLDS_PER_HELPER == 0) findHelper()
        wakeCat()
        if (wash.endless && wash.pile.size < SockTuning.ENDLESS_REFILLS_BELOW) load()
    }

    private fun buttonsFor(gold: Boolean): Int = if (gold) {
        SockTuning.GOLD_BUTTONS
    } else {
        1 + wash.multiplier / SockTuning.MULTIPLIER_PER_BUTTON
    }

    private fun findHelper() {
        val helper = dice.pick(SockHelperDomain.entries)
        val left = wash.helpers[helper] ?: 0
        wash = wash.copy(helpers = wash.helpers + (helper to left + 1))
        keepSeed()
        news += SockNewsDomain.HelperFound(helper)
    }

    private fun wakeCat() {
        val cat = wash.cat ?: return
        val stays = cat.foldsLeft > 1
        wash = wash.copy(cat = if (stays) cat.copy(foldsLeft = cat.foldsLeft - 1) else null)
        if (!stays) news += SockNewsDomain.CatLeft(cat)
    }

    // The three with the fewest of their kind go. They still count, so no pile gets stuck.
    private fun toTheChair() {
        val started = (wash.line + wash.chair).groupingBy(SockDomain::kind).eachCount()
        val sent = wash.line.sortedBy { started[it.kind] }.take(SockTuning.TO_THE_CHAIR)
        wash = wash.copy(
            line = wash.line - sent.toSet(),
            chair = wash.chair + sent,
            fullLines = wash.fullLines + 1,
        )
        news += SockNewsDomain.Chaired
    }

    private fun mostOf(socks: List<SockDomain>): SockKindDomain =
        socks.groupBy(SockDomain::kind).maxBy { (_, same) -> same.size }.key

    // Socks come in threes, so the pile always has what is missing.
    private fun finishSet(kind: SockKindDomain) {
        val started = (wash.line + wash.chair).count { it.kind == kind }
        val missing = wash.pile.filter { it.kind == kind }
            .sortedByDescending(SockDomain::layer)
            .take(SockTuning.SET - started)
        hang(missing)
    }

    private fun tumble() {
        val mixed = dice.shuffle(wash.pile)
        wash = wash.copy(
            pile = wash.pile.zip(mixed) { place, sock ->
                place.copy(kind = sock.kind, gold = sock.gold, insideOut = sock.insideOut)
            },
        )
        keepSeed()
        news += SockNewsDomain.Tumbled
    }

    private fun keepSeed() {
        wash = wash.copy(seed = dice.seed)
    }
}
