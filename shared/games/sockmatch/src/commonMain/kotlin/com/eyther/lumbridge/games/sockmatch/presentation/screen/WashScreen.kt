package com.eyther.lumbridge.games.sockmatch.presentation.screen

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain
import com.eyther.lumbridge.games.common.presentation.components.FloatingAction
import com.eyther.lumbridge.games.common.presentation.components.FloatingControl
import com.eyther.lumbridge.games.common.presentation.components.GameHud
import com.eyther.lumbridge.games.common.presentation.components.GameNote
import com.eyther.lumbridge.games.common.presentation.components.GameTable
import com.eyther.lumbridge.games.common.presentation.sound.GameTune
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import com.eyther.lumbridge.games.sockmatch.domain.model.SockHelperDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockNewsDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.WashDomain
import com.eyther.lumbridge.games.sockmatch.generated.resources.Res
import com.eyther.lumbridge.games.sockmatch.generated.resources.endless
import com.eyther.lumbridge.games.sockmatch.generated.resources.leave
import com.eyther.lumbridge.games.sockmatch.generated.resources.points
import com.eyther.lumbridge.games.sockmatch.generated.resources.undo
import com.eyther.lumbridge.games.sockmatch.generated.resources.wash
import com.eyther.lumbridge.games.sockmatch.presentation.components.LineFellCard
import com.eyther.lumbridge.games.sockmatch.presentation.components.WashBoard
import com.eyther.lumbridge.games.sockmatch.presentation.components.WashResults
import com.eyther.lumbridge.games.sockmatch.presentation.text.buttonText
import com.eyther.lumbridge.games.sockmatch.presentation.text.text
import com.eyther.lumbridge.games.sockmatch.presentation.viewmodel.contracts.SockMatchHostViewModelContract
import com.eyther.lumbridge.games.sockmatch.presentation.viewmodel.contracts.SockMatchState
import org.jetbrains.compose.resources.stringResource

private const val CALM = 0.4f

@Composable
fun WashScreen(
    viewModel: SockMatchHostViewModelContract,
    sprites: PixelSheet?,
    onLeave: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    // A phone that closed the app opens it here again, before anybody chose what to play.
    LaunchedEffect(state.ready) {
        if (state.ready && state.wash == null) onLeave()
    }
    WashInnerScreen(
        state = state,
        sprites = sprites,
        takeNews = viewModel::takeNews,
        onSock = viewModel::onTaken,
        onCat = viewModel::onCatPoked,
        onUndo = viewModel::onUndo,
        onHelper = viewModel::onHelper,
        onNext = { viewModel.onOpened(endless = false, fresh = true) },
        onLeave = onLeave,
    )
}

@Composable
private fun WashInnerScreen(
    state: SockMatchState,
    sprites: PixelSheet?,
    takeNews: () -> List<SockNewsDomain>,
    onSock: (id: Int) -> Unit,
    onCat: () -> Unit,
    onUndo: () -> Unit,
    onHelper: (helper: SockHelperDomain) -> Unit,
    onNext: () -> Unit,
    onLeave: () -> Unit,
) {
    val wash = state.wash
    if (wash == null || sprites == null) return
    GameTune(music = GameMusicDomain.WEDNESDAY, intensity = wash.intensity)
    GameTable(
        board = { margins ->
            WashBoard(
                wash = wash,
                deal = state.deal,
                things = state.progress.things,
                sprites = sprites,
                margins = margins,
                takeNews = takeNews,
                onSock = onSock,
                onCat = onCat,
            )
        },
        hud = { WashHud(wash = wash, onUndo = onUndo, onLeave = onLeave) },
        note = { state.notice?.let { notice -> GameNote(notice.text()) } },
    ) {
        for (helper in SockHelperDomain.entries) {
            val left = wash.helpers[helper] ?: 0
            FloatingAction(
                modifier = Modifier.testTag("sock_helper_${helper.name.lowercase()}"),
                text = stringResource(helper.buttonText, left),
                enabled = left > 0 && !wash.lost,
                onClick = { onHelper(helper) },
            )
        }
    }
    when {
        wash.finished -> WashResults(wash = wash, onNext = onNext, onLeave = onLeave)
        wash.lost -> LineFellCard(onTryAgain = onNext, onLeave = onLeave)
    }
}

// A long line can go wrong in one tap. The rest is only washing.
private val WashDomain.intensity: Float
    get() = if (limited) CALM + (1 - CALM) * line.size / pegs else CALM

@Composable
private fun WashHud(wash: WashDomain, onUndo: () -> Unit, onLeave: () -> Unit) {
    // The points count up instead of jumping.
    val points by animateIntAsState(wash.points)
    GameHud(
        title = if (wash.endless) {
            stringResource(Res.string.endless)
        } else {
            stringResource(Res.string.wash, wash.number)
        },
        detail = stringResource(Res.string.points, gameNumber(points.toDouble())),
        part = wash.part,
        leaveLabel = stringResource(Res.string.leave),
        onLeave = onLeave,
    ) {
        FloatingControl(
            modifier = Modifier.testTag("sock_undo"),
            label = stringResource(Res.string.undo),
            onClick = onUndo,
        ) {
            LoomIcon(modifier = Modifier.size(22.dp), glyph = Glyph.UNDO, decorative = true)
        }
    }
}
