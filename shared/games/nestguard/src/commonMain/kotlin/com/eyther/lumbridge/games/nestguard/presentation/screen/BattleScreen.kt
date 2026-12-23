package com.eyther.lumbridge.games.nestguard.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.battle.NestBattle
import com.eyther.lumbridge.games.nestguard.domain.model.GoalDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HouseFixDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TwistDomain
import com.eyther.lumbridge.games.nestguard.presentation.components.BattleActions
import com.eyther.lumbridge.games.nestguard.presentation.components.BattlePage
import com.eyther.lumbridge.games.nestguard.presentation.components.EndPage
import com.eyther.lumbridge.games.nestguard.presentation.components.FixPage
import com.eyther.lumbridge.games.nestguard.presentation.components.StoryPage
import com.eyther.lumbridge.games.nestguard.presentation.text.lines
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardScreenViewModelContract
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardState

@Composable
fun BattleScreen(
    viewModel: NestGuardScreenViewModelContract,
    sprites: SpriteSheet?,
    onLeave: () -> Unit,
    onHeroes: (goal: GoalDomain) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val battle by viewModel.battle.platformCollectAsStateOnStart()
    val actions = BattleActions(
        onPlayed = viewModel::advance,
        onLeave = onLeave,
        onGoal = { goal ->
            if (goal is GoalDomain.PickHelper) viewModel.onHelperLater(false) else onHeroes(goal)
        },
        onBigMove = viewModel::onBigMove,
        onLevelUp = viewModel::onLevelUp,
        onHeroMoved = viewModel::onHeroMoved,
        onHelper = viewModel::onHelper,
        onHelperLater = viewModel::onHelperLater,
        onSpeed = viewModel::onSpeed,
    )
    BattleInnerScreen(
        state = state,
        battle = battle,
        sprites = sprites,
        actions = actions,
        onStoryTapped = viewModel::onStoryTapped,
        onStorySkipped = viewModel::onStorySkipped,
        onMended = viewModel::onMended,
        onTwist = viewModel::onTwist,
        onSpringClean = viewModel::onSpringClean,
        onStairs = { viewModel.onClimb(climbing = true) },
    )
}

@Composable
private fun BattleInnerScreen(
    state: NestGuardState,
    battle: NestBattle?,
    sprites: SpriteSheet?,
    actions: BattleActions,
    onStoryTapped: (lines: Int) -> Unit,
    onStorySkipped: () -> Unit,
    onMended: (fix: HouseFixDomain) -> Unit,
    onTwist: (twist: TwistDomain) -> Unit,
    onSpringClean: () -> Unit,
    onStairs: () -> Unit,
) {
    val progress = state.progress
    val scene = progress.scene
    val rules = state.rules
    if (battle == null || sprites == null || rules == null) return
    when {
        scene != null -> StoryPage(
            scene = scene,
            progress = progress,
            line = state.line,
            sprites = sprites,
            onTapped = onStoryTapped,
            onSkipped = onStorySkipped,
        )
        progress.choosingFix -> FixPage(
            room = progress.room,
            sprites = sprites,
            onFix = onMended,
        )
        progress.finished && !progress.climbing -> EndPage(
            state = state,
            onTwist = onTwist,
            onSpringClean = onSpringClean,
            onStairs = onStairs,
            onLeave = actions.onLeave,
        )
        else -> BattlePage(
            state = state,
            rules = rules,
            battle = battle,
            sprites = sprites,
            actions = actions,
        )
    }
}
