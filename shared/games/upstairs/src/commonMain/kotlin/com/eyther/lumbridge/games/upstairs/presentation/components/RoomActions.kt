package com.eyther.lumbridge.games.upstairs.presentation.components

import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.KeepsakeDomain

/** Everything that can be done in the rooms behind the doors. */
internal data class RoomActions(
    val onRewardTaken: (card: CardDomain?) -> Unit,
    val onFound: (keepsake: KeepsakeDomain) -> Unit,
    val onChosen: (choice: Int) -> Unit,
    val onTeaDrunk: () -> Unit,
    val onSharpenOpened: () -> Unit,
    val onLoseCardOpened: () -> Unit,
    val onSharpened: (index: Int) -> Unit,
    val onCardLost: (index: Int) -> Unit,
    val onNeverMind: () -> Unit,
    val onBought: (index: Int) -> Unit,
    val onRoomLeft: () -> Unit,
    val onKeptGoing: () -> Unit,
    val onWentToBed: () -> Unit,
)
