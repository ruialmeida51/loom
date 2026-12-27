package com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmOfferDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelItemDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TroubleDomain
import kotlinx.coroutines.flow.StateFlow

abstract class StairsHostViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<StairsState>

    /** Counts a played hand on by [seconds] of real time. */
    abstract fun advance(seconds: Float)

    abstract fun onHeroPicked(hero: HeroDomain)

    abstract fun onTroublePicked(trouble: TroubleDomain)

    abstract fun onQuickChanged(quick: Boolean)

    abstract fun onSorted()

    abstract fun onClimbStarted()

    abstract fun onDailyClimbStarted()

    abstract fun onCarriedOn()

    /** Goes back to the menu. A hand that is still being counted is played all the same. */
    abstract fun onLeft()

    abstract fun onCardPicked(id: Int)

    abstract fun onPlayed()

    abstract fun onSwapped()

    abstract fun onCountingSkipped()

    abstract fun onTreatUsed(treat: TreatDomain)

    abstract fun onCollected()

    abstract fun onCharmBought(offer: CharmOfferDomain)

    abstract fun onTreatBought(treat: TreatDomain)

    abstract fun onPractised(kind: HandKindDomain)

    abstract fun onLookedAgain()

    abstract fun onCharmSold(charm: CharmDomain)

    abstract fun onCharmMoved(charm: CharmDomain, places: Int)

    abstract fun onStarted()

    abstract fun onSneaked()

    abstract fun onComplained()

    abstract fun onParcelBought(parcel: ParcelDomain)

    abstract fun onAlterationBought(alteration: AlterationDomain)

    /** Keeps [item] of the open parcel. A treat works on the cards that are picked. */
    abstract fun onItemKept(item: ParcelItemDomain)

    abstract fun onParcelLeft()

    abstract fun onWentUp()

    abstract fun onKeptGoing()

    abstract fun onWentToBed()
}
