package com.eyther.lumbridge.games.upstairs.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.fight.FightFoe
import com.eyther.lumbridge.games.upstairs.domain.fight.StairsFight
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.presentation.board.hear
import com.eyther.lumbridge.games.upstairs.presentation.components.DeckPage
import com.eyther.lumbridge.games.upstairs.presentation.components.DoorsPage
import com.eyther.lumbridge.games.upstairs.presentation.components.FightPage
import com.eyther.lumbridge.games.upstairs.presentation.components.OverPage
import com.eyther.lumbridge.games.upstairs.presentation.components.PausePage
import com.eyther.lumbridge.games.upstairs.presentation.components.RoomActions
import com.eyther.lumbridge.games.upstairs.presentation.components.RoomPage
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.FightGlance
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.StairsScreenViewModelContract

/** The climb itself, whatever is behind the door that was opened last. */
@Composable
fun StairsClimbScreen(
    viewModel: StairsScreenViewModelContract,
    sprites: SpriteSheet?,
    onLeave: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val fight by viewModel.fight.platformCollectAsStateOnStart()
    StairsClimbInnerScreen(
        climb = state.climb,
        page = state.page,
        record = state.record,
        unlocked = state.unlocked,
        glance = state.glance,
        fight = fight,
        sprites = sprites,
        actions = RoomActions(
            onRewardTaken = viewModel::onRewardTaken,
            onFound = viewModel::onFound,
            onChosen = viewModel::onChosen,
            onTeaDrunk = viewModel::onTeaDrunk,
            onSharpenOpened = viewModel::onSharpenOpened,
            onLoseCardOpened = viewModel::onLoseCardOpened,
            onSharpened = viewModel::onSharpened,
            onCardLost = viewModel::onCardLost,
            onNeverMind = viewModel::onNeverMind,
            onBought = viewModel::onBought,
            onRoomLeft = viewModel::onRoomLeft,
            onKeptGoing = viewModel::onKeptGoing,
            onWentToBed = viewModel::onWentToBed,
        ),
        onPlayed = viewModel::advance,
        onDoor = viewModel::onDoor,
        onCard = viewModel::onCardPlayed,
        onTurnEnded = viewModel::onTurnEnded,
        onAgain = viewModel::onClimbStarted,
        onLeave = onLeave,
    )
}

@Composable
private fun StairsClimbInnerScreen(
    climb: ClimbDomain?,
    page: StairsPageDomain,
    record: StairsRecordDomain,
    unlocked: List<UnlockDomain>,
    glance: FightGlance?,
    fight: StairsFight?,
    sprites: SpriteSheet?,
    actions: RoomActions,
    onPlayed: (seconds: Float) -> Unit,
    onDoor: (lane: Int) -> Unit,
    onCard: (index: Int, target: FightFoe?) -> Unit,
    onTurnEnded: () -> Unit,
    onAgain: () -> Unit,
    onLeave: () -> Unit,
) {
    var paused by rememberSaveable { mutableStateOf(false) }
    var showingCards by rememberSaveable { mutableStateOf(false) }
    if (climb == null || sprites == null) return
    val sounds = LocalGameSounds.current
    LaunchedEffect(page) { sounds.hear(page) }
    when (page) {
        is StairsPageDomain.Doors -> DoorsPage(
            climb = climb,
            sprites = sprites,
            unlocked = unlocked,
            paused = paused || showingCards,
            onDoor = onDoor,
            onPause = { paused = true },
            onCards = { showingCards = true },
        )
        is StairsPageDomain.Fight -> if (fight != null && glance != null) {
            FightPage(
                climb = climb,
                fight = fight,
                glance = glance,
                sprites = sprites,
                paused = paused || showingCards,
                onPlayed = onPlayed,
                onCard = onCard,
                onTurnEnded = onTurnEnded,
                onPause = { paused = true },
                onCards = { showingCards = true },
            )
        }
        is StairsPageDomain.Over -> OverPage(
            climb = climb,
            record = record,
            unlocked = unlocked,
            sprites = sprites,
            onMenu = onLeave,
            onAgain = onAgain,
        )
        else -> RoomPage(
            page = page,
            climb = climb,
            record = record,
            unlocked = unlocked,
            sprites = sprites,
            actions = actions,
        )
    }
    when {
        paused -> PausePage(
            climb = climb,
            sprites = sprites,
            onStop = onLeave,
            onCarryOn = { paused = false },
        )
        showingCards ->
            DeckPage(climb = climb, sprites = sprites, onClose = { showingCards = false })
    }
}
