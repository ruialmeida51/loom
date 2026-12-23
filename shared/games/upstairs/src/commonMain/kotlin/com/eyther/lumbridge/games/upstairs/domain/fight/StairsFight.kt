package com.eyther.lumbridge.games.upstairs.domain.fight

import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FightLineDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FightResultDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FoeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FoeMoveDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain
import com.eyther.lumbridge.games.upstairs.domain.plan
import kotlin.math.roundToInt

private const val HALF = 2

/**
 * One fight, card by card. Nothing here knows about time: hits and foes wait in line, and each
 * [step] lets the next one happen, so they can be watched one by one.
 */
class StairsFight internal constructor(climb: ClimbDomain, foes: List<FoeDomain>, dice: Dice) {
    internal val rules = FightRules(climb)
    internal val hand = FightHand(deck = climb.deck, dice = dice)
    internal val waiting = ArrayDeque<() -> Unit>()
    private val plays = CardPlays(fight = this, dice = dice)
    private val turns = FoeTurns(fight = this, dice = dice)
    private val mostLife = climb.mostLife
    private var news = emptyList<FightNews>()
    private var cardsPlayed = 0

    var foes: List<FightFoe> = foes.map { rules.newFoe(foe = it, dice = dice) }
        internal set
    var life = climb.life
        internal set
    var photographUsed = climb.photographUsed
        private set
    var steam = 0
        internal set
    var block = 0
        private set
    var multiplier = 1
        private set
    var lastSuit: SuitDomain? = null
        private set
    var weak = 0
        internal set
    var exposed = 0
        internal set
    var thorns = 0
        internal set
    var strength = if (climb.has(KeepsakeDomain.SOMEBODYS_TOOTH)) StairsTuning.TOOTH_STRENGTH else 0
        internal set
    var repeats = 0
        internal set
    var playedThisTurn = 0
        private set
    var hardestHit = 0
        private set
    var highestMultiplier = 1
        private set
    var beaten = 0
        private set
    var result: FightResultDomain? = null
        private set
    internal var startsAt = 1

    val cards: List<HeldCardDomain> get() = hand.cards
    val standing: List<FightFoe> get() = foes.filter { it.standing }
    val busy: Boolean get() = waiting.isNotEmpty() || result != null

    init {
        startTurn()
    }

    fun cost(card: HeldCardDomain): Int {
        val free = rules.has(KeepsakeDomain.WOODEN_SPOON) && playedThisTurn == 0
        return if (free) 0 else card.card.steam
    }

    /** What [foe] will do when the turn ends, as strong as it is right now. */
    fun plan(foe: FightFoe): FoeMoveDomain = when (val move = foe.move) {
        is FoeMoveDomain.Hit -> move.copy(
            damage = rules.foeHit(damage = move.damage, foe = foe, exposed = exposed > 0),
        )
        else -> move
    }

    /** The one worth hitting when nobody was picked: exposed first, then the weakest. */
    fun easiest(): FightFoe? =
        standing.sortedBy(FightFoe::life).let { foes ->
            foes.firstOrNull { it.exposed > 0 } ?: foes.firstOrNull()
        }

    /** Plays the card at [index]. False when it could not be. */
    fun onPlayed(index: Int, target: FightFoe? = null): Boolean {
        val card = hand.cards.getOrNull(index)
        val aim = if (target?.standing == true) target else easiest()
        if (card == null || aim == null || busy) return false
        val cost = cost(card)
        if (cost > steam) {
            tell(FightNews.Said(FightLineDomain.OUT_OF_STEAM))
            return false
        }
        steam -= cost
        hand.take(index)
        playedThisTurn++
        cardsPlayed++
        matchColour(card.card.suit)
        tell(FightNews.Played(card))
        val times = timesPlayed(card.card)
        repeat(times) { plays.play(card = card, aim = aim) }
        if (times > 1) tell(FightNews.Said(FightLineDomain.TWICE))
        highestMultiplier = maxOf(highestMultiplier, multiplier)
        if (!card.card.once) hand.putAway(card)
        if (hand.cards.isEmpty() && rules.has(KeepsakeDomain.SKELETON_KEY)) {
            draw(StairsTuning.KEY_CARDS)
        }
        return true
    }

    fun onTurnEnded(): Boolean {
        if (busy) return false
        hand.putAllAway()
        for (foe in foes) {
            foe.block = 0
            waiting += { turns.burn(foe) }
            waiting += { turns.move(foe) }
        }
        waiting += ::finishTurn
        return true
    }

    /** Lets the next thing in line happen. False when nothing was waiting. */
    fun step(): Boolean {
        val next = waiting.removeFirstOrNull()
        next?.invoke()
        if (result == null && standing.isEmpty()) {
            waiting.clear()
            result = FightResultDomain.WON
        }
        return next != null
    }

    /** Everything that happened since this was last asked. */
    fun takeNews(): List<FightNews> {
        val taken = news
        news = emptyList()
        return taken
    }

    internal fun tell(item: FightNews) {
        news = news + item
    }

    internal fun draw(count: Int) {
        hand.draw(count)
        tell(FightNews.Dealt)
    }

    internal fun raiseMultiplier(to: Int) {
        multiplier = to
        tell(FightNews.MultiplierRose)
    }

    internal fun gainBlock(amount: Int) {
        block += amount
        tell(FightNews.Blocked(amount))
        if (!rules.has(KeepsakeDomain.PAPER_CLIP)) return
        waiting += {
            for (foe in standing) strikeFlat(foe = foe, damage = (amount + 1) / HALF)
        }
    }

    internal fun loseBlock() {
        block = 0
    }

    /** A hit from a card: everything that makes hits harder counts. */
    internal fun strike(foe: FightFoe, damage: Int) {
        val weakened = if (weak > 0) StairsTuning.WEAK_HITS else 1f
        val doubled = if (rules.hitsHarder) 2 else 1
        val hit = (damage + strength) * multiplier * weakened * doubled
        strikeFlat(foe = foe, damage = hit)
    }

    internal fun strikeFlat(foe: FightFoe, damage: Number) {
        val seen = if (foe.exposed > 0) StairsTuning.EXPOSED_TAKES else 1f
        val hit = (damage.toFloat() * seen).roundToInt()
        hardestHit = maxOf(hardestHit, hit)
        val blocked = minOf(foe.block, hit)
        foe.block -= blocked
        foe.life -= hit - blocked
        tell(FightNews.Struck(foe = foe, damage = hit - blocked, blocked = blocked))
        if (!foe.standing) fell(foe)
    }

    internal fun fell(foe: FightFoe) {
        foe.life = 0
        beaten++
        tell(FightNews.Fell(foe))
    }

    internal fun onHurt(foe: FightFoe, damage: Int) {
        if (!foe.standing || result != null) return
        val blocked = minOf(block, damage)
        block -= blocked
        life -= damage - blocked
        tell(FightNews.Hurt(damage = damage - blocked, foe = foe))
        if (thorns > 0) strikeFlat(foe = foe, damage = thorns)
        if (life > 0) return
        if (rules.has(KeepsakeDomain.OLD_PHOTOGRAPH) && !photographUsed) {
            photographUsed = true
            life = mostLife / HALF
            tell(FightNews.Said(FightLineDomain.OUT_OF_THE_PHOTOGRAPH))
        } else {
            life = 0
            waiting.clear()
            result = FightResultDomain.LOST
        }
    }

    private fun startTurn() {
        steam = rules.steam
        if (!rules.has(KeepsakeDomain.CRACKED_MUG)) block = 0
        val start = startsAt + if (rules.has(KeepsakeDomain.BLACK_CANDLE)) 1 else 0
        multiplier = if (rules.has(KeepsakeDomain.MUSIC_BOX)) {
            maxOf(start, multiplier / HALF)
        } else {
            start
        }
        lastSuit = null
        playedThisTurn = 0
        draw(rules.cardsATurn)
    }

    private fun finishTurn() {
        weak = (weak - 1).coerceAtLeast(0)
        exposed = (exposed - 1).coerceAtLeast(0)
        for (foe in foes) foe.onTurnOver()
        if (standing.isNotEmpty() && life > 0) startTurn()
    }

    private fun matchColour(suit: SuitDomain) {
        if (suit == SuitDomain.FLUFF) return
        if (suit == lastSuit) {
            multiplier += if (rules.has(KeepsakeDomain.FRIDGE_MAGNET)) 2 else 1
            tell(FightNews.Matched(suit))
        }
        lastSuit = suit
    }

    private fun timesPlayed(card: CardDomain): Int {
        var times = 1
        if (repeats > 0 && card != CardDomain.ODD_PAIR) {
            repeats--
            times++
        }
        val sock = rules.has(KeepsakeDomain.ODD_SOCK) &&
            cardsPlayed % StairsTuning.SOCK_EVERY == 0
        if (sock && card != CardDomain.FLUFF) times++
        return times
    }
}
