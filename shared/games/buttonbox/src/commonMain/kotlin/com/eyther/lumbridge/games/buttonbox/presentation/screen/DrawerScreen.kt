package com.eyther.lumbridge.games.buttonbox.presentation.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxMoveDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxRoundDomain
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxStep
import com.eyther.lumbridge.games.buttonbox.generated.resources.Res
import com.eyther.lumbridge.games.buttonbox.generated.resources.board
import com.eyther.lumbridge.games.buttonbox.generated.resources.play_for_me
import com.eyther.lumbridge.games.buttonbox.generated.resources.shout_first
import com.eyther.lumbridge.games.buttonbox.generated.resources.shout_last
import com.eyther.lumbridge.games.buttonbox.generated.resources.shout_second
import com.eyther.lumbridge.games.buttonbox.generated.resources.shout_third
import com.eyther.lumbridge.games.buttonbox.presentation.board.BoxScene
import com.eyther.lumbridge.games.buttonbox.presentation.components.BoxStatus
import com.eyther.lumbridge.games.buttonbox.presentation.components.DoneCard
import com.eyther.lumbridge.games.buttonbox.presentation.components.RanOutCard
import com.eyther.lumbridge.games.buttonbox.presentation.components.rememberBoxSprites
import com.eyther.lumbridge.games.buttonbox.presentation.viewmodel.contracts.ButtonBoxHostViewModelContract
import com.eyther.lumbridge.games.buttonbox.presentation.viewmodel.contracts.ButtonBoxState
import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain
import com.eyther.lumbridge.games.common.presentation.board.BoardMargins
import com.eyther.lumbridge.games.common.presentation.board.GameBoard
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.effects.rememberBoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.GameTune
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import kotlin.math.max
import org.jetbrains.compose.resources.stringResource

@Composable
fun DrawerScreen(
    viewModel: ButtonBoxHostViewModelContract,
    bottomless: Boolean,
    onLeave: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val sprites = rememberBoxSprites()
    LaunchedEffect(viewModel, bottomless) { viewModel.onBoardOpened(bottomless) }
    DrawerInnerScreen(
        state = state,
        bottomless = bottomless,
        sprites = sprites,
        onPlay = viewModel::play,
        onShown = viewModel::show,
        onNext = viewModel::onNextDrawer,
        onAgain = viewModel::onSameDrawer,
        onTryAgain = viewModel::onTryAgain,
        onLeave = onLeave,
    )
}

// The same tune as at the launderette, a little slower.
private const val PACE = 0.94f
private const val CALM = 0.4f
private const val TENSE_FROM = 8

private val BoxArea = PlayArea(top = -14f, bottom = 432f)
private val StatusHeight = 108.dp
private val MaxWidth = 480.dp

@Composable
private fun DrawerInnerScreen(
    state: ButtonBoxState,
    bottomless: Boolean,
    sprites: PixelSheet?,
    onPlay: (move: BoxMoveDomain) -> List<BoxStep>,
    onShown: (round: BoxRoundDomain, resting: Boolean) -> Unit,
    onNext: () -> Unit,
    onAgain: () -> Unit,
    onTryAgain: () -> Unit,
    onLeave: () -> Unit,
) {
    val round = state.round
    // Until the right box is out, the other one may still be there from before.
    if (round == null || sprites == null || (round.drawer == null) != bottomless) return
    GameTune(music = GameMusicDomain.WEDNESDAY, pace = PACE, intensity = round.intensity)
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val scene = rememberBoxScene(
        deal = state.deal,
        round = round,
        sprites = sprites,
        onPlay = onPlay,
        onShown = onShown,
    )
    val boardLabel = stringResource(Res.string.board)
    val moveLabel = stringResource(Res.string.play_for_me)
    Box(Modifier.fillMaxSize()) {
        GameBoard(
            modifier = Modifier
                .fillMaxSize()
                .testTag("box_board")
                .semantics {
                    contentDescription = boardLabel
                    customActions = listOf(
                        CustomAccessibilityAction(moveLabel) {
                            scene.playForMe()
                            true
                        },
                    )
                },
            scene = scene,
            playArea = BoxArea,
            margins = BoardMargins(
                above = insets.calculateTopPadding() + StatusHeight,
                below = insets.calculateBottomPadding(),
            ),
            touch = scene.finger,
        )
        BoxStatus(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = MaxWidth)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            round = round,
            best = state.save?.best ?: 0,
            sprites = sprites,
            onHint = if (state.done == null && !state.ranOut) scene::showHint else null,
            onLeave = onLeave,
        )
        val card = Modifier
            .align(Alignment.BottomCenter)
            .widthIn(max = MaxWidth)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(LoomSpacing.medium)
        if (state.ranOut) RanOutCard(modifier = card, onTryAgain = onTryAgain)
        state.done?.let { done ->
            DoneCard(
                modifier = card,
                done = done,
                shop = state.save?.shop.orEmpty(),
                sprites = sprites,
                onNext = onNext,
                onAgain = onAgain,
            )
        }
    }
}

// It opens up over the last few swaps.
private val BoxRoundDomain.intensity: Float
    get() {
        val left = swapsLeft ?: return CALM
        if (finished) return CALM
        return CALM + (1 - CALM) * (TENSE_FROM - left).coerceAtLeast(0) / TENSE_FROM
    }

@Composable
private fun rememberBoxScene(
    deal: Int,
    round: BoxRoundDomain,
    sprites: PixelSheet,
    onPlay: (move: BoxMoveDomain) -> List<BoxStep>,
    onShown: (round: BoxRoundDomain, resting: Boolean) -> Unit,
): BoxScene {
    val letters = rememberBoardLetters()
    val sounds = LocalGameSounds.current
    val currentPlay by rememberUpdatedState(onPlay)
    val currentShown by rememberUpdatedState(onShown)
    val shouts = listOf(
        stringResource(Res.string.shout_first),
        stringResource(Res.string.shout_second),
        stringResource(Res.string.shout_third),
        stringResource(Res.string.shout_last),
    )
    return remember(deal, sprites, letters, shouts) {
        BoxScene(
            start = round,
            sprites = sprites,
            letters = letters,
            sounds = sounds,
            shouts = shouts,
            onPlay = { move -> currentPlay(move) },
            onShown = { shown, resting -> currentShown(shown, resting) },
        )
    }
}
