package com.eyther.lumbridge.games.catrunner.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.catrunner.domain.model.RunNewsDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.fish_count
import com.eyther.lumbridge.games.catrunner.generated.resources.leave
import com.eyther.lumbridge.games.catrunner.generated.resources.metres_short
import com.eyther.lumbridge.games.catrunner.generated.resources.points_short
import com.eyther.lumbridge.games.catrunner.presentation.components.RunBoard
import com.eyther.lumbridge.games.catrunner.presentation.components.RunResults
import com.eyther.lumbridge.games.catrunner.presentation.text.text
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts.CatRunnerScreenViewModelContract
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts.CatRunnerState
import com.eyther.lumbridge.games.common.presentation.components.FloatingControlSize
import com.eyther.lumbridge.games.common.presentation.components.FloatingSurface
import com.eyther.lumbridge.games.common.presentation.components.GameHud
import com.eyther.lumbridge.games.common.presentation.components.GameNote
import com.eyther.lumbridge.games.common.presentation.components.GameTable
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun RunScreen(
    viewModel: CatRunnerScreenViewModelContract,
    sprites: SpriteSheet?,
    onLeave: () -> Unit,
    onShop: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { viewModel.onPaused() }
    RunInnerScreen(
        state = state,
        sprites = sprites,
        onAdvance = viewModel::advance,
        onPress = viewModel::onPress,
        onRelease = viewModel::onRelease,
        onAgain = viewModel::onStarted,
        onLeave = {
            viewModel.onLeft()
            onLeave()
        },
        onShop = onShop,
    )
}

@Composable
private fun RunInnerScreen(
    state: CatRunnerState,
    sprites: SpriteSheet?,
    onAdvance: (seconds: Float) -> List<RunNewsDomain>,
    onPress: () -> Unit,
    onRelease: () -> Unit,
    onAgain: () -> Unit,
    onLeave: () -> Unit,
    onShop: () -> Unit,
) {
    val run = state.run
    if (run == null || sprites == null) return
    val outcome = state.outcome
    Box {
        GameTable(
            board = { margins ->
                RunBoard(
                    run = run,
                    sprites = sprites,
                    margins = margins,
                    runner = state.progress.runner,
                    worn = state.progress.worn,
                    best = state.progress.best,
                    paused = state.paused,
                    onAdvance = onAdvance,
                    onPress = onPress,
                    onRelease = onRelease,
                )
            },
            hud = { if (outcome == null) RunHud(state = state, onLeave = onLeave) },
        ) {}
        if (outcome != null) {
            RunResults(
                outcome = outcome,
                canBuy = state.progress.canBuy,
                onLeave = onLeave,
                onAgain = onAgain,
                onShop = onShop,
            )
        }
    }
}

@Composable
private fun RunHud(state: CatRunnerState, onLeave: () -> Unit) = Column(
    // Below the lives and the combo, which the board draws.
    verticalArrangement = Arrangement.spacedBy(112.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
) {
    val best = state.progress.best
    GameHud(
        title = stringResource(Res.string.metres_short, state.metres),
        detail = stringResource(Res.string.points_short, gameNumber(state.points.toDouble())),
        part = if (state.metres < best) state.metres / best.toFloat() else 1f,
        leaveLabel = stringResource(Res.string.leave),
        onLeave = onLeave,
        extra = {
            FishCount(state.fish)
        },
    )
    state.notice?.let { notice -> GameNote(notice.text()) }
}

@Composable
private fun FishCount(fish: Int) = FloatingSurface(Modifier.height(FloatingControlSize)) {
    Box(
        modifier = Modifier.fillMaxHeight().padding(horizontal = LoomSpacing.content),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = pluralStringResource(Res.plurals.fish_count, fish, fish),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
    }
}
