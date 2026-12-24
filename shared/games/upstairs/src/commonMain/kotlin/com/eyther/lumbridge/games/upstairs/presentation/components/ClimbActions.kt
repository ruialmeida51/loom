package com.eyther.lumbridge.games.upstairs.presentation.components

import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain

/** Everything that can be done on a climb. */
internal data class ClimbActions(
    val onCard: (id: Int) -> Unit,
    val onPlay: () -> Unit,
    val onSwap: () -> Unit,
    val onSkip: () -> Unit,
    val onSort: () -> Unit,
    val onQuick: (quick: Boolean) -> Unit,
    val onUseTreat: (treat: TreatDomain) -> Unit,
    val onCollect: () -> Unit,
    val onBuyCharm: (charm: CharmDomain) -> Unit,
    val onBuyTreat: (treat: TreatDomain) -> Unit,
    val onPractise: (kind: HandKindDomain) -> Unit,
    val onLookAgain: () -> Unit,
    val onSell: (charm: CharmDomain) -> Unit,
    val onMove: (charm: CharmDomain, places: Int) -> Unit,
    val onSneak: () -> Unit,
    val onGoUp: () -> Unit,
    val onKeepGoing: () -> Unit,
    val onBed: () -> Unit,
    val onAgain: () -> Unit,
    val onLeave: () -> Unit,
)
