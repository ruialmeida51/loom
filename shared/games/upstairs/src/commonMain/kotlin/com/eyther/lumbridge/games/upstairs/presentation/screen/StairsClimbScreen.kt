package com.eyther.lumbridge.games.upstairs.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain
import com.eyther.lumbridge.games.common.presentation.sound.GameTune
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.glance
import com.eyther.lumbridge.games.upstairs.domain.climb.here
import com.eyther.lumbridge.games.upstairs.domain.climb.shop
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandGlanceDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsHintDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.presentation.components.ChoosePage
import com.eyther.lumbridge.games.upstairs.presentation.components.ClimbActions
import com.eyther.lumbridge.games.upstairs.presentation.components.ClimbSounds
import com.eyther.lumbridge.games.upstairs.presentation.components.CountingClock
import com.eyther.lumbridge.games.upstairs.presentation.components.Opened
import com.eyther.lumbridge.games.upstairs.presentation.components.OpenedSheet
import com.eyther.lumbridge.games.upstairs.presentation.components.OverPage
import com.eyther.lumbridge.games.upstairs.presentation.components.PaidPage
import com.eyther.lumbridge.games.upstairs.presentation.components.ParcelPage
import com.eyther.lumbridge.games.upstairs.presentation.components.PlayingPage
import com.eyther.lumbridge.games.upstairs.presentation.components.ShopPage
import com.eyther.lumbridge.games.upstairs.presentation.components.TopPage
import com.eyther.lumbridge.games.upstairs.presentation.components.partOf
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingBeat
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingGlance
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.StairsHostViewModelContract

private const val SMALL = 0.4f
private const val BIG = 0.7f

/** The climb itself: a stair, what it pays, the shop, and the end. */
@Composable
fun StairsClimbScreen(
    viewModel: StairsHostViewModelContract,
    sprites: PixelSheet?,
    onLeave: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    // A phone that closed the app opens it here again, before anybody chose to carry on.
    LaunchedEffect(state.loading) {
        when {
            state.loading || state.climb != null -> Unit
            state.saved != null -> viewModel.onCarriedOn()
            else -> onLeave()
        }
    }
    StairsClimbInnerScreen(
        climb = state.climb,
        record = state.record,
        picked = state.picked,
        glance = state.glance,
        suggested = state.suggested,
        counting = state.counting,
        unlocked = state.unlocked,
        sprites = sprites,
        actions = ClimbActions(
            onCard = viewModel::onCardPicked,
            onPlay = viewModel::onPlayed,
            onSwap = viewModel::onSwapped,
            onSkip = viewModel::onCountingSkipped,
            onSort = viewModel::onSorted,
            onQuick = viewModel::onQuickChanged,
            onUseTreat = viewModel::onTreatUsed,
            onCollect = viewModel::onCollected,
            onBuyCharm = viewModel::onCharmBought,
            onBuyTreat = viewModel::onTreatBought,
            onPractise = viewModel::onPractised,
            onLookAgain = viewModel::onLookedAgain,
            onSell = viewModel::onCharmSold,
            onMove = viewModel::onCharmMoved,
            onStart = viewModel::onStarted,
            onSneak = viewModel::onSneaked,
            onComplain = viewModel::onComplained,
            onBuyParcel = viewModel::onParcelBought,
            onBuyAlteration = viewModel::onAlterationBought,
            onKeepItem = viewModel::onItemKept,
            onLeaveParcel = viewModel::onParcelLeft,
            onGoUp = viewModel::onWentUp,
            onKeepGoing = viewModel::onKeptGoing,
            onBed = viewModel::onWentToBed,
            onAgain = viewModel::onClimbStarted,
            onLeave = onLeave,
        ),
        onAdvance = viewModel::advance,
    )
}

@Composable
private fun StairsClimbInnerScreen(
    climb: ClimbDomain?,
    record: StairsRecordDomain,
    picked: Set<Int>,
    glance: HandGlanceDomain?,
    suggested: Set<Int>,
    counting: CountingGlance?,
    unlocked: List<UnlockDomain>,
    sprites: PixelSheet?,
    actions: ClimbActions,
    onAdvance: (seconds: Float) -> Unit,
) {
    var opened by remember { mutableStateOf<Opened?>(null) }
    if (climb == null || sprites == null) return
    ClimbTune(climb = climb, counting = counting)
    CountingClock(running = counting != null, onAdvance = onAdvance)
    ClimbSounds(climb = climb, picked = picked.size, counting = counting)
    when (val page = climb.page) {
        is StairsPageDomain.Choosing -> ChoosePage(
            climb = climb,
            sprites = sprites,
            actions = actions,
            onOpened = { opened = it },
        )
        is StairsPageDomain.Parcel -> ParcelPage(
            climb = climb,
            page = page,
            bySuit = record.bySuit,
            picked = picked,
            sprites = sprites,
            actions = actions,
            onOpened = { opened = it },
        )
        is StairsPageDomain.Playing -> PlayingPage(
            climb = climb,
            bySuit = record.bySuit,
            picked = picked,
            glance = glance,
            suggested = suggested,
            counting = counting,
            hints = record.hints,
            sprites = sprites,
            actions = actions,
            onOpened = { opened = it },
        )
        is StairsPageDomain.Paid -> PaidPage(
            climb = climb,
            pay = page.pay,
            sprites = sprites,
            onCollect = actions.onCollect,
        )
        is StairsPageDomain.Shop -> ShopPage(
            climb = climb,
            shop = page.shop,
            hinted = StairsHintDomain.SHOP !in record.hints,
            sprites = sprites,
            actions = actions,
            onOpened = { opened = it },
        )
        is StairsPageDomain.TopOfTheStairs -> TopPage(
            climb = climb,
            sprites = sprites,
            unlocked = unlocked,
            onKeepGoing = actions.onKeepGoing,
            onBed = actions.onBed,
        )
        is StairsPageDomain.Over -> OverPage(
            climb = climb,
            record = record,
            unlocked = unlocked,
            sprites = sprites,
            onAgain = actions.onAgain,
            onMenu = actions.onLeave,
        )
    }
    opened?.let { shown ->
        OpenedSheet(
            opened = shown,
            climb = climb,
            record = record,
            picked = picked.size,
            sprites = sprites,
            actions = actions,
            onClose = { opened = null },
        )
    }
}

// Shops and pages in between keep the tune of the menus. The last hand is the tense one, a good hand
// opens the music up while it is counted, and it holds its breath with the board.
@Composable
private fun ClimbTune(climb: ClimbDomain, counting: CountingGlance?) {
    if (climb.page !is StairsPageDomain.Playing) return
    val calm = when {
        climb.hands <= 1 -> 1f
        climb.here.isBig -> BIG
        else -> SMALL
    }
    GameTune(
        music = if (climb.here.isBig) GameMusicDomain.BATTLE else GameMusicDomain.OILED,
        intensity = when (counting?.beat) {
            null -> calm
            CountingBeat.HELD -> 0f
            else -> maxOf(calm, counting.partOf(climb).coerceAtMost(1f))
        },
    )
}
