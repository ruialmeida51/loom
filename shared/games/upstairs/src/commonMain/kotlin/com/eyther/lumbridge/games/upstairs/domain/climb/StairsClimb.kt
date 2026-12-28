package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmOfferDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountedHandDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GoalDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelItemDomain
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
            trouble = settings.trouble,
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
            remember { won(after) }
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
        remember { usedUp(treat) }
    }

    /** Starts the stair ahead. */
    fun onStarted() {
        if (climb.page !is StairsPageDomain.Choosing) return
        val isFirst = climb.stair == 1 && climb.day == null
        val isNew = StairsHintDomain.PICK !in record.hints
        climb = climb.startStair(isFirstHand = isFirst && isNew)
    }

    fun onParcelBought(parcel: ParcelDomain) {
        if (!climb.canBuy(parcel)) return
        climb = climb.bought(parcel)
        remember { plus(GoalDomain.PARCELS_OPENED).seen(StairsHintDomain.SHOP) }
    }

    /** Keeps [item] of the open parcel. A treat works on the cards [picked]. */
    fun onItemKept(item: ParcelItemDomain, picked: List<Int>) {
        when (val page = climb.page) {
            is StairsPageDomain.Parcel -> {
                if (item !in page.items || !climb.canKeep(item, picked = picked.size)) return
                climb = climb.kept(item = item, parcel = page, picked = picked)
                if (item is ParcelItemDomain.Treat) remember { usedUp(item.treat) }
            }
            else -> Unit
        }
    }

    fun onParcelLeft() {
        when (val page = climb.page) {
            is StairsPageDomain.Parcel -> climb = climb.left(page)
            else -> Unit
        }
    }

    fun onAlterationBought(alteration: AlterationDomain) {
        if (climb.shop == null || !climb.canBuy(alteration)) return
        climb = climb.bought(alteration)
        remember { plus(GoalDomain.ALTERATIONS).seen(StairsHintDomain.SHOP) }
    }

    fun onComplained() {
        if (climb.canComplain) climb = climb.complained()
    }

    fun onCollected() {
        when (val page = climb.page) {
            is StairsPageDomain.Paid -> climb = climb.collected(page.pay.total)
            else -> Unit
        }
    }

    fun onCharmBought(offer: CharmOfferDomain) {
        if (offer !in climb.shop?.charms.orEmpty() || !climb.canBuy(offer)) return
        climb = climb.bought(offer)
        remember { seen(StairsHintDomain.SHOP) }
    }

    fun onTreatBought(treat: TreatDomain) {
        if (!climb.canBuy(treat)) return
        climb = climb.bought(treat)
        remember { seen(StairsHintDomain.SHOP) }
    }

    fun onPractised(kind: HandKindDomain) {
        val offered = kind in climb.shop?.lessons.orEmpty()
        if (!offered || !climb.canPay(climb.lessonPrice)) return
        climb = climb.practised(kind)
        remember { seen(StairsHintDomain.SHOP) }
    }

    fun onLookedAgain() {
        if (climb.shop == null || !climb.canPay(climb.lookPrice)) return
        climb = climb.lookedAgain()
    }

    fun onCharmSold(charm: CharmDomain) {
        if (climb.charms.none { it.charm == charm && !it.isStuck }) return
        climb = climb.sold(charm)
        remember { plus(GoalDomain.CHARMS_SOLD) }
    }

    fun onCharmMoved(charm: CharmDomain, places: Int) {
        if (climb.has(charm)) climb = climb.moved(charm = charm, places = places)
    }

    fun onSneaked() {
        if (climb.page !is StairsPageDomain.Choosing || climb.here.isBig) return
        val parcels = climb.parcelsOnTheWay
        climb = climb.sneakedPast()
        remember {
            plus(GoalDomain.SNEAKS).plus(goal = GoalDomain.PARCELS_OPENED, amount = parcels)
        }
    }

    fun onWentUp() {
        if (climb.shop == null) return
        climb = climb.wentUp()
        remember { seen(StairsHintDomain.SHOP) }
    }

    fun onKeptGoing() {
        if (climb.page !is StairsPageDomain.TopOfTheStairs) return
        climb = climb.copy(endless = true).atShop()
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

private fun StairsRecordDomain.usedUp(treat: TreatDomain): StairsRecordDomain =
    plus(if (treat.isGhostly) GoalDomain.GHOST_NOTES else GoalDomain.TREATS_USED)
