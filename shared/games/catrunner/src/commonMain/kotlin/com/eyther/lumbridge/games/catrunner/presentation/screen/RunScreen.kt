package com.eyther.lumbridge.games.catrunner.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunOutcomeDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.fish_count
import com.eyther.lumbridge.games.catrunner.generated.resources.leave
import com.eyther.lumbridge.games.catrunner.generated.resources.metres_short
import com.eyther.lumbridge.games.catrunner.generated.resources.points_short
import com.eyther.lumbridge.games.catrunner.presentation.components.RunBoard
import com.eyther.lumbridge.games.catrunner.presentation.components.RunResults
import com.eyther.lumbridge.games.catrunner.presentation.text.text
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts.CatRunnerScreenViewModelContract
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts.RunNotice
import com.eyther.lumbridge.games.common.presentation.components.FloatingControlSize
import com.eyther.lumbridge.games.common.presentation.components.FloatingSurface
import com.eyther.lumbridge.games.common.presentation.components.GameHud
import com.eyther.lumbridge.games.common.presentation.components.GameNote
import com.eyther.lumbridge.games.common.presentation.components.GameTable
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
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
    // A phone that closed the app opens it here again, before anybody chose what to play.
    LaunchedEffect(state.ready) {
        if (state.ready && state.run == null) onLeave()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { viewModel.onPaused() }
    RunInnerScreen(
        run = state.run,
        outcome = state.outcome,
        metres = state.metres,
        points = state.points,
        fish = state.fish,
        best = state.progress.best,
        runner = state.progress.runner,
        worn = state.progress.worn,
        canBuy = state.progress.canBuy,
        paused = state.paused,
        notice = state.notice,
        sprites = sprites,
        onAdvance = viewModel::advance,
        onPress = viewModel::onPress,
        onRelease = viewModel::onRelease,
        onAgain = viewModel::onStarted,
        onLeave = onLeave,
        onShop = onShop,
    )
}

@Composable
private fun RunInnerScreen(
    run: RoofRun?,
    outcome: RunOutcomeDomain?,
    metres: Int,
    points: Int,
    fish: Int,
    best: Int,
    runner: RunnerDomain,
    worn: DisguiseDomain?,
    canBuy: Boolean,
    paused: Boolean,
    notice: RunNotice?,
    sprites: SpriteSheet?,
    onAdvance: (seconds: Float) -> List<RunNewsDomain>,
    onPress: () -> Unit,
    onRelease: () -> Unit,
    onAgain: () -> Unit,
    onLeave: () -> Unit,
    onShop: () -> Unit,
) {
    if (run == null || sprites == null) return
    Box {
        GameTable(
            board = { margins ->
                RunBoard(
                    run = run,
                    sprites = sprites,
                    margins = margins,
                    runner = runner,
                    worn = worn,
                    best = best,
                    paused = paused,
                    onAdvance = onAdvance,
                    onPress = onPress,
                    onRelease = onRelease,
                )
            },
            hud = {
                if (outcome == null) {
                    RunHud(
                        metres = metres,
                        points = points,
                        fish = fish,
                        best = best,
                        notice = notice,
                        sprites = sprites,
                        onLeave = onLeave,
                    )
                }
            },
        ) {}
        if (outcome != null) {
            RunResults(
                outcome = outcome,
                canBuy = canBuy,
                onLeave = onLeave,
                onAgain = onAgain,
                onShop = onShop,
            )
        }
    }
}

@Composable
private fun RunHud(
    metres: Int,
    points: Int,
    fish: Int,
    best: Int,
    notice: RunNotice?,
    sprites: SpriteSheet,
    onLeave: () -> Unit,
) = Column(
    // Below the lives and the combo, which the board draws.
    verticalArrangement = Arrangement.spacedBy(112.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
) {
    GameHud(
        title = stringResource(Res.string.metres_short, metres),
        detail = stringResource(Res.string.points_short, gameNumber(points.toDouble())),
        part = if (metres < best) metres / best.toFloat() else 1f,
        leaveLabel = stringResource(Res.string.leave),
        onLeave = onLeave,
        extra = {
            FishCount(fish = fish, sprites = sprites)
        },
    )
    notice?.let { GameNote(it.text()) }
}

@Composable
private fun FishCount(fish: Int, sprites: SpriteSheet) {
    val spoken = pluralStringResource(Res.plurals.fish_count, fish, fish)
    FloatingSurface(
        Modifier
            .height(FloatingControlSize)
            .clearAndSetSemantics { contentDescription = spoken },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = LoomSpacing.medium),
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpriteImage(modifier = Modifier.size(22.dp), span = 22f) { middle ->
                drawSprite(sprite = sprites["fish"], at = middle)
            }
            Text(
                text = fish.toString(),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
            )
        }
    }
}
