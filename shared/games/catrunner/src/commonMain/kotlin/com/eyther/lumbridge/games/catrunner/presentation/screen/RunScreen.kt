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
import com.eyther.lumbridge.games.catrunner.domain.model.EscapeOutcomeDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.EscapeNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeRun
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.fish_count
import com.eyther.lumbridge.games.catrunner.generated.resources.golden_of
import com.eyther.lumbridge.games.catrunner.generated.resources.leave
import com.eyther.lumbridge.games.catrunner.generated.resources.level
import com.eyther.lumbridge.games.catrunner.presentation.components.RunBoard
import com.eyther.lumbridge.games.catrunner.presentation.components.RunResults
import com.eyther.lumbridge.games.catrunner.presentation.text.effectText
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts.CatRunnerHostViewModelContract
import com.eyther.lumbridge.games.common.presentation.components.FloatingControlSize
import com.eyther.lumbridge.games.common.presentation.components.FloatingSurface
import com.eyther.lumbridge.games.common.presentation.components.GameHud
import com.eyther.lumbridge.games.common.presentation.components.GameNote
import com.eyther.lumbridge.games.common.presentation.components.GameTable
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun RunScreen(
    viewModel: CatRunnerHostViewModelContract,
    sheet: PixelSheet?,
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
        part = state.part,
        fish = state.fish,
        secrets = state.secrets,
        runner = state.progress.runner,
        worn = state.progress.worn,
        canBuy = state.progress.canBuy,
        paused = state.paused,
        taken = state.taken,
        sheet = sheet,
        onAdvance = viewModel::advance,
        onPress = viewModel::onPress,
        onRelease = viewModel::onRelease,
        onSwipeDown = viewModel::onSwipeDown,
        onNext = viewModel::onStarted,
        onAgain = { level ->
            viewModel.onLevel(level)
            viewModel.onStarted()
        },
        onLeave = onLeave,
        onShop = onShop,
    )
}

@Composable
private fun RunInnerScreen(
    run: EscapeRun?,
    outcome: EscapeOutcomeDomain?,
    part: Float,
    fish: Int,
    secrets: Int,
    runner: RunnerDomain,
    worn: DisguiseDomain?,
    canBuy: Boolean,
    paused: Boolean,
    taken: PowerDomain?,
    sheet: PixelSheet?,
    onAdvance: (seconds: Float) -> List<EscapeNewsDomain>,
    onPress: () -> Unit,
    onRelease: () -> Unit,
    onSwipeDown: () -> Unit,
    onNext: () -> Unit,
    onAgain: (level: Int) -> Unit,
    onLeave: () -> Unit,
    onShop: () -> Unit,
) {
    if (run == null || sheet == null) return
    Box {
        GameTable(
            board = { margins ->
                RunBoard(
                    run = run,
                    sheet = sheet,
                    margins = margins,
                    runner = runner,
                    worn = worn,
                    paused = paused,
                    onAdvance = onAdvance,
                    onPress = onPress,
                    onRelease = onRelease,
                    onSwipeDown = onSwipeDown,
                )
            },
            hud = {
                if (outcome == null) {
                    RunHud(
                        level = run.level.number,
                        part = part,
                        fish = fish,
                        secrets = secrets,
                        secretsOf = run.level.secrets,
                        taken = taken,
                        sheet = sheet,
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
                onNext = onNext,
                onAgain = { onAgain(outcome.level) },
                onShop = onShop,
            )
        }
    }
}

@Composable
private fun RunHud(
    level: Int,
    part: Float,
    fish: Int,
    secrets: Int,
    secretsOf: Int,
    taken: PowerDomain?,
    sheet: PixelSheet,
    onLeave: () -> Unit,
) = Column(
    verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    horizontalAlignment = Alignment.CenterHorizontally,
) {
    GameHud(
        title = stringResource(Res.string.level, level),
        detail = stringResource(Res.string.golden_of, secrets, secretsOf),
        part = part.coerceIn(0f, 1f),
        leaveLabel = stringResource(Res.string.leave),
        onLeave = onLeave,
        extra = { FishCount(fish = fish, sheet = sheet) },
    )
    taken?.let { power -> GameNote(stringResource(power.effectText)) }
}

@Composable
private fun FishCount(fish: Int, sheet: PixelSheet) {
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
            SpriteImage(modifier = Modifier.size(22.dp), span = 12f) { middle ->
                drawPixels(sheet = sheet, sprite = sheet["fish_0"], at = middle, scale = 1f)
            }
            Text(
                text = fish.toString(),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
            )
        }
    }
}
