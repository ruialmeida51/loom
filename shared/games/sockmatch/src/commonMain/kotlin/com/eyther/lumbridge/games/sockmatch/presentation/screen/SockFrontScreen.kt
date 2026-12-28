package com.eyther.lumbridge.games.sockmatch.presentation.screen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomTonalButton
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.common.presentation.components.GamePage
import com.eyther.lumbridge.games.common.presentation.components.GameRow
import com.eyther.lumbridge.games.common.presentation.sprites.PixelPicture
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.sockmatch.domain.SockTuning
import com.eyther.lumbridge.games.sockmatch.domain.model.RareSockDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockKindDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockProgressDomain
import com.eyther.lumbridge.games.sockmatch.generated.resources.Res
import com.eyther.lumbridge.games.sockmatch.generated.resources.best
import com.eyther.lumbridge.games.sockmatch.generated.resources.best_you
import com.eyther.lumbridge.games.sockmatch.generated.resources.carry_on
import com.eyther.lumbridge.games.sockmatch.generated.resources.drawer
import com.eyther.lumbridge.games.sockmatch.generated.resources.drawer_counts
import com.eyther.lumbridge.games.sockmatch.generated.resources.endless
import com.eyther.lumbridge.games.sockmatch.generated.resources.endless_closed
import com.eyther.lumbridge.games.sockmatch.generated.resources.endless_folded
import com.eyther.lumbridge.games.sockmatch.generated.resources.endless_text
import com.eyther.lumbridge.games.sockmatch.generated.resources.fresh_wash
import com.eyther.lumbridge.games.sockmatch.generated.resources.front_text
import com.eyther.lumbridge.games.sockmatch.generated.resources.things
import com.eyther.lumbridge.games.sockmatch.generated.resources.things_text
import com.eyther.lumbridge.games.sockmatch.generated.resources.title
import com.eyther.lumbridge.games.sockmatch.generated.resources.wash
import com.eyther.lumbridge.games.sockmatch.generated.resources.wash_short
import com.eyther.lumbridge.games.sockmatch.presentation.board.drawSock
import com.eyther.lumbridge.games.sockmatch.presentation.board.roll
import com.eyther.lumbridge.games.sockmatch.presentation.components.ButtonCount
import com.eyther.lumbridge.games.sockmatch.presentation.components.LaunderettePicture
import com.eyther.lumbridge.games.sockmatch.presentation.viewmodel.contracts.SockMatchHostViewModelContract
import com.eyther.lumbridge.games.sockmatch.presentation.viewmodel.contracts.SockMatchState
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun SockFrontScreen(
    viewModel: SockMatchHostViewModelContract,
    sprites: PixelSheet?,
    onBack: () -> Unit,
    onWash: () -> Unit,
    onDrawer: () -> Unit,
    onThings: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    SockFrontInnerScreen(
        state = state,
        sprites = sprites,
        onBack = onBack,
        onOpened = { endless, fresh ->
            viewModel.onOpened(endless = endless, fresh = fresh)
            onWash()
        },
        onDrawer = onDrawer,
        onThings = onThings,
    )
}

@Composable
private fun SockFrontInnerScreen(
    state: SockMatchState,
    sprites: PixelSheet?,
    onBack: () -> Unit,
    onOpened: (endless: Boolean, fresh: Boolean) -> Unit,
    onDrawer: () -> Unit,
    onThings: () -> Unit,
) {
    if (!state.ready || sprites == null) return
    val progress = state.progress
    GamePage(
        modifier = Modifier.testTag("sock_front"),
        title = stringResource(Res.string.title),
        text = stringResource(Res.string.front_text),
        onBack = onBack,
        actions = { ButtonCount(sprites = sprites, buttons = progress.buttons) },
        picture = { modifier -> LaunderettePicture(modifier = modifier, sprites = sprites) },
        buttons = {
            WashButtons(progress = progress, onOpened = { fresh -> onOpened(false, fresh) })
        },
    ) {
        EndlessRow(progress = progress, sprites = sprites, onClick = { onOpened(true, false) })
        GameRow(
            modifier = Modifier.testTag("sock_drawer"),
            title = stringResource(Res.string.drawer),
            text = stringResource(
                Res.string.drawer_counts,
                progress.rares.size,
                RareSockDomain.entries.size,
            ),
            onClick = onDrawer,
        ) { modifier ->
            PixelPicture(modifier = modifier, name = SockKindDomain.GHOSTS.roll, sprites = sprites)
        }
        GameRow(
            modifier = Modifier.testTag("sock_things"),
            title = stringResource(Res.string.things),
            text = stringResource(Res.string.things_text),
            onClick = onThings,
        ) { modifier ->
            PixelPicture(modifier = modifier, name = "button", sprites = sprites)
        }
        if (progress.mostFolds > 0) {
            GameRow(
                title = stringResource(Res.string.best),
                text = stringResource(Res.string.best_you, progress.mostFolds),
            )
        }
    }
}

@Composable
private fun WashButtons(progress: SockProgressDomain, onOpened: (fresh: Boolean) -> Unit) {
    val halfDone = progress.wash != null
    if (progress.nextWash % SockTuning.LIMITED_EVERY == 0) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Res.string.wash_short, SockTuning.LIMITED_PEGS),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
    LoomButton(
        modifier = Modifier.fillMaxWidth().testTag("sock_wash"),
        text = if (halfDone) {
            stringResource(Res.string.carry_on)
        } else {
            stringResource(Res.string.wash, progress.nextWash)
        },
        onClick = { onOpened(false) },
    )
    if (halfDone) {
        LoomTonalButton(
            text = stringResource(Res.string.fresh_wash),
            onClick = { onOpened(true) },
        )
    }
}

@Composable
private fun EndlessRow(
    progress: SockProgressDomain,
    sprites: PixelSheet,
    onClick: () -> Unit,
) {
    val folds = progress.endlessWash?.folds ?: 0
    GameRow(
        modifier = Modifier.testTag("sock_endless"),
        title = stringResource(Res.string.endless),
        text = when {
            !progress.endlessOpen ->
                stringResource(Res.string.endless_closed, SockTuning.ENDLESS_OPENS_AFTER)
            folds > 0 -> pluralStringResource(Res.plurals.endless_folded, folds, folds)
            else -> stringResource(Res.string.endless_text)
        },
        enabled = progress.endlessOpen,
        onClick = onClick,
    ) { modifier ->
        SpriteImage(modifier = modifier, span = 52f) { middle ->
            Fan.forEachIndexed { index, kind ->
                drawSock(
                    sprites = sprites,
                    kind = kind,
                    at = middle + Offset(x = index * 11f - 11, y = 5f - index * 5),
                    scale = 0.7f,
                    turn = index * 23f - 23,
                )
            }
        }
    }
}

private val Fan = listOf(SockKindDomain.BATS, SockKindDomain.HEARTS, SockKindDomain.FROGS)
