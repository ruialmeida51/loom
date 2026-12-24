package com.eyther.lumbridge.games.nestguard.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.battle.NestBattle
import com.eyther.lumbridge.games.nestguard.domain.battle.NestResult
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import com.eyther.lumbridge.games.nestguard.presentation.components.BattleActions
import com.eyther.lumbridge.games.nestguard.presentation.components.BattlePage
import com.eyther.lumbridge.games.nestguard.presentation.components.ResultPage
import com.eyther.lumbridge.games.nestguard.presentation.components.StoryPage
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGlance
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardScreenViewModelContract
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestNote
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.SpotChoice

@Composable
fun BattleScreen(
    viewModel: NestGuardScreenViewModelContract,
    sprites: SpriteSheet?,
    onLeave: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val battle by viewModel.battle.platformCollectAsStateOnStart()
    val actions = remember(viewModel) { viewModel.battleActions() }
    val currentLeave by rememberUpdatedState(onLeave)
    LaunchedEffect(state.playing) {
        if (!state.playing) currentLeave()
    }
    val current = battle
    if (current == null || sprites == null) return
    val scene = state.scene
    if (scene != null) {
        StoryPage(
            scene = scene,
            room = scene.room,
            line = state.line,
            sprites = sprites,
            onTapped = viewModel::onStoryTapped,
            onSkipped = viewModel::onStorySkipped,
        )
        return
    }
    InnerBattleScreen(
        battle = current,
        glance = state.glance,
        choice = state.choice,
        armed = state.armed,
        note = state.note,
        speed = state.speed,
        paused = state.paused,
        result = state.result,
        bestWaves = state.progress?.bestWaves ?: 0,
        newBest = state.newBest,
        sprites = sprites,
        actions = actions,
    )
}

@Composable
private fun InnerBattleScreen(
    battle: NestBattle,
    glance: NestGlance?,
    choice: SpotChoice?,
    armed: PowerDomain?,
    note: NestNote?,
    speed: Int,
    paused: Boolean,
    result: NestResult?,
    bestWaves: Int,
    newBest: Boolean,
    sprites: SpriteSheet,
    actions: BattleActions,
) {
    if (glance == null) return
    BattlePage(
        glance = glance,
        battle = battle,
        choice = choice,
        armed = armed,
        note = note,
        speed = speed,
        paused = paused,
        finished = result != null,
        sprites = sprites,
        actions = actions,
    )
    if (result != null) {
        ResultPage(
            place = glance.place,
            result = result,
            lives = glance.lives,
            bestWaves = bestWaves,
            newBest = newBest,
            sprites = sprites,
            onNext = actions.onNext,
            onAgain = actions.onAgain,
            onLeave = actions.onLeave,
        )
    }
}

private fun NestGuardScreenViewModelContract.battleActions() = BattleActions(
    onPlayed = ::advance,
    onLeave = ::onLeft,
    onNextWave = ::onNextWave,
    onSpeed = ::onSpeed,
    onPaused = ::onPaused,
    onBoardTapped = ::onBoardTapped,
    onSpotTapped = ::onSpotTapped,
    onBuild = ::onBuild,
    onLevelUp = ::onLevelUp,
    onWay = ::onWay,
    onSell = ::onSell,
    onPowerTapped = ::onPowerTapped,
    onPowerDropped = ::onPowerDropped,
    onPowerAtFront = ::onPowerAtFront,
    onNext = ::onNext,
    onAgain = ::onAgain,
)
