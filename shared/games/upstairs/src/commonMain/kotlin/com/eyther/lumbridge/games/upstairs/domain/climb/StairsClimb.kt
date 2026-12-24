package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountedHandDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GoalDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsHintDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain

/**
 * A climb while it is played, without any screen. Everything that cannot be done now is ignored,
 * so a tap that comes too late does no harm.
 */
class StairsClimb(record: StairsRecordDomain, climb: ClimbDomain) {
    private val unlockedBefore = record.unlocked

    var record: StairsRecordDomain = record
        private set
    var climb: ClimbDomain = climb
        private set

    // What this climb made the house give up.
    val unlocked: List<UnlockDomain>
        get() = UnlockDomain.entries.filter { it in record.unlocked && it !in unlockedBefore }

    /** Takes over what was set on the menu or while playing. */
    fun onSettings(settings: StairsRecordDomain) {
        record = record.copy(
            hero = settings.hero,
            bySuit = settings.bySuit,
            quick = settings.quick,
        )
    }

    /** Null when the cards [picked] cannot be played now. */
    fun onPlayed(picked: List<Int>): CountedHandDomain? {
        if (!canPick(picked)) return null
        val big = climb.here.isBig
        val (after, counted) = climb.played(picked)
        climb = after
        remember { after(counted).seen(StairsHintDomain.PICK).seen(StairsHintDomain.PLAY) }
        if (after.page is StairsPageDomain.Paid) {
            remember { if (big) plus(GoalDomain.BIG_STAIRS) else this }
        }
        if (after.page is StairsPageDomain.Paid && after.stair == StairsTuning.STAIRS) {
            remember { plus(GoalDomain.CLIMBS_WON) }
        }
        if (after.page is StairsPageDomain.Over) remember { plus(GoalDomain.CLIMBS) }
        return counted
    }

    fun onSwapped(picked: List<Int>) {
        if (!canPick(picked) || !climb.canSwap) return
        climb = climb.swapped(picked)
        remember { seen(StairsHintDomain.PICK).seen(StairsHintDomain.SWAP) }
    }

    fun onTreatUsed(treat: TreatDomain, picked: List<Int>) {
        if (treat !in climb.treats || !climb.canUse(treat = treat, picked = picked.size)) return
        climb = climb.used(treat = treat, picked = picked)
        remember { plus(GoalDomain.TREATS_USED) }
    }

    fun onCollected() {
        when (val page = climb.page) {
            is StairsPageDomain.Paid -> climb = climb.collected(page.pay.total)
            else -> Unit
        }
    }

    fun onCharmBought(charm: CharmDomain) {
        if (charm !in climb.shop?.charms.orEmpty() || !climb.canBuy(charm)) return
        climb = climb.bought(charm)
        remember { seen(StairsHintDomain.SHOP) }
    }

    fun onTreatBought(treat: TreatDomain) {
        if (!climb.canBuy(treat)) return
        climb = climb.bought(treat)
        remember { seen(StairsHintDomain.SHOP) }
    }

    fun onPractised(kind: HandKindDomain) {
        val offered = kind in climb.shop?.lessons.orEmpty()
        if (!offered || !climb.canPay(StairsTuning.LESSON_PRICE)) return
        climb = climb.practised(kind)
        remember { seen(StairsHintDomain.SHOP) }
    }

    fun onLookedAgain() {
        if (climb.shop == null || !climb.canPay(climb.lookPrice)) return
        climb = climb.lookedAgain()
    }

    fun onCharmSold(charm: CharmDomain) {
        if (!climb.has(charm)) return
        climb = climb.sold(charm)
        remember { plus(GoalDomain.CHARMS_SOLD) }
    }

    fun onCharmMoved(charm: CharmDomain, places: Int) {
        if (climb.has(charm)) climb = climb.moved(charm = charm, places = places)
    }

    fun onSneaked() {
        if (climb.shop == null || climb.ahead.isBig) return
        climb = climb.sneakedPast()
        remember { plus(GoalDomain.SNEAKS) }
    }

    fun onWentUp() {
        if (climb.shop == null) return
        climb = climb.wentUp()
        remember { seen(StairsHintDomain.SHOP) }
    }

    fun onKeptGoing() {
        if (climb.page !is StairsPageDomain.TopOfTheStairs) return
        climb = climb.copy(endless = true).opened()
    }

    fun onWentToBed() {
        if (climb.page !is StairsPageDomain.TopOfTheStairs) return
        climb = climb.copy(page = StairsPageDomain.Over)
        remember { plus(GoalDomain.CLIMBS) }
    }

    private fun canPick(picked: List<Int>) = climb.page is StairsPageDomain.Playing &&
        picked.size in 1..StairsTuning.MOST_PICKED && climb.hand.containsAll(picked)

    private fun remember(change: StairsRecordDomain.() -> StairsRecordDomain) {
        record = record.change().reached(climb).withUnlocks()
    }
}

private fun StairsRecordDomain.seen(hint: StairsHintDomain) = copy(hints = hints + hint)
