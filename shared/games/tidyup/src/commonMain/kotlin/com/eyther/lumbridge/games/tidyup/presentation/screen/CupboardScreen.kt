package com.eyther.lumbridge.games.tidyup.presentation.screen

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.common.presentation.components.FloatingAction
import com.eyther.lumbridge.games.common.presentation.components.GameHud
import com.eyther.lumbridge.games.common.presentation.components.GameNote
import com.eyther.lumbridge.games.common.presentation.components.GameTable
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import com.eyther.lumbridge.games.tidyup.domain.model.CupboardDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyMoveDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyNewsDomain
import com.eyther.lumbridge.games.tidyup.generated.resources.Res
import com.eyther.lumbridge.games.tidyup.generated.resources.ask_bram
import com.eyther.lumbridge.games.tidyup.generated.resources.leave
import com.eyther.lumbridge.games.tidyup.generated.resources.mess_up
import com.eyther.lumbridge.games.tidyup.generated.resources.next_cupboard
import com.eyther.lumbridge.games.tidyup.generated.resources.points
import com.eyther.lumbridge.games.tidyup.generated.resources.tidy
import com.eyther.lumbridge.games.tidyup.generated.resources.wall_place
import com.eyther.lumbridge.games.tidyup.presentation.components.CupboardBoard
import com.eyther.lumbridge.games.tidyup.presentation.text.nameText
import com.eyther.lumbridge.games.tidyup.presentation.text.text
import com.eyther.lumbridge.games.tidyup.presentation.viewmodel.contracts.TidyUpScreenViewModelContract
import com.eyther.lumbridge.games.tidyup.presentation.viewmodel.contracts.TidyUpState
import org.jetbrains.compose.resources.stringResource

@Composable
fun CupboardScreen(
    viewModel: TidyUpScreenViewModelContract,
    sprites: SpriteSheet?,
    onLeave: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    // A phone that closed the app opens it here again, before anybody chose what to play.
    LaunchedEffect(state.ready) {
        if (state.ready && state.cupboard == null) onLeave()
    }
    CupboardInnerScreen(
        state = state,
        sprites = sprites,
        takeNews = viewModel::takeNews,
        onMove = viewModel::onMove,
        onFind = viewModel::onFindTaken,
        onShut = viewModel::onShut,
        onBram = viewModel::onAskedBram,
        onMessedUp = viewModel::onMessedUp,
        onNext = { viewModel.onOpened(wall = false) },
        onLeave = onLeave,
    )
}

@Composable
private fun CupboardInnerScreen(
    state: TidyUpState,
    sprites: SpriteSheet?,
    takeNews: () -> List<TidyNewsDomain>,
    onMove: (move: TidyMoveDomain) -> Unit,
    onFind: () -> Unit,
    onShut: () -> Unit,
    onBram: () -> Unit,
    onMessedUp: () -> Unit,
    onNext: () -> Unit,
    onLeave: () -> Unit,
) {
    val cupboard = state.cupboard
    if (cupboard == null || sprites == null) return
    GameTable(
        board = { margins ->
            CupboardBoard(
                cupboard = cupboard,
                comparing = state.comparing,
                sprites = sprites,
                margins = margins,
                takeNews = takeNews,
                onMove = onMove,
                onFind = onFind,
                onShut = onShut,
            )
        },
        hud = { CupboardHud(state = state, cupboard = cupboard, onLeave = onLeave) },
        note = { state.notice?.let { notice -> GameNote(notice.text()) } },
    ) {
        if (state.comparing) {
            FloatingAction(
                modifier = Modifier.testTag("tidy_again"),
                text = stringResource(Res.string.mess_up),
                onClick = onMessedUp,
            )
            FloatingAction(
                modifier = Modifier.testTag("tidy_next"),
                text = stringResource(Res.string.next_cupboard),
                main = true,
                onClick = onNext,
            )
        } else {
            FloatingAction(
                modifier = Modifier.testTag("tidy_bram"),
                text = stringResource(Res.string.ask_bram),
                enabled = !cupboard.finished,
                onClick = onBram,
            )
        }
    }
}

@Composable
private fun CupboardHud(state: TidyUpState, cupboard: CupboardDomain, onLeave: () -> Unit) {
    // The points count up instead of jumping.
    val points by animateIntAsState(cupboard.points)
    GameHud(
        title = if (state.onWall) {
            stringResource(Res.string.wall_place, state.progress.wallLength + 1)
        } else {
            stringResource(cupboard.room.nameText)
        },
        detail = if (state.comparing) {
            stringResource(Res.string.tidy)
        } else {
            stringResource(Res.string.points, gameNumber(points.toDouble()))
        },
        part = cupboard.part,
        leaveLabel = stringResource(Res.string.leave),
        onLeave = onLeave,
    )
}
