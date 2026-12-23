package com.eyther.lumbridge.games.nestguard.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.rememberSpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.model.GoalDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.presentation.components.AwayPage
import com.eyther.lumbridge.games.nestguard.presentation.screen.BattleScreen
import com.eyther.lumbridge.games.nestguard.presentation.screen.HeroesScreen
import com.eyther.lumbridge.games.nestguard.presentation.screen.HouseScreen
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardScreenViewModelContract
import kotlinx.serialization.modules.subclass
import org.koin.compose.viewmodel.koinViewModel

private const val SPRITES = "files/sprites/nest.txt"

/** Little Nest Guard. Its pages share one ViewModel, because they all show the same house. */
@Composable
fun NestGuardHost(onBack: () -> Unit) {
    val state = rememberNavigationState(startRoot = NestGuardDestination.House) {
        subclass(NestGuardDestination.House::class)
        subclass(NestGuardDestination.Battle::class)
        subclass(NestGuardDestination.Heroes::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val viewModel: NestGuardScreenViewModelContract = koinViewModel()
    val sprites = rememberSpriteSheet(file = SPRITES, read = Res::readBytes)
    val openHeroes = { goal: GoalDomain? ->
        navigator.navigateTo(
            when (goal) {
                is GoalDomain.TryOn ->
                    NestGuardDestination.Heroes(hero = goal.hero, onTricks = false)
                is GoalDomain.LearnTrick ->
                    NestGuardDestination.Heroes(hero = goal.hero, onTricks = true)
                else -> NestGuardDestination.Heroes(hero = HeroDomain.PIP, onTricks = false)
            },
        )
    }
    LifecycleResumeEffect(viewModel) {
        viewModel.onShown()
        onPauseOrDispose { viewModel.onHidden() }
    }
    Box {
        HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
            when (key) {
                is NestGuardDestination.House -> HouseScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onBack = onBack,
                    onPlay = { navigator.navigateTo(NestGuardDestination.Battle) },
                    onHeroes = openHeroes,
                )
                is NestGuardDestination.Battle -> BattleScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onLeave = navigator::goBack,
                    onHeroes = openHeroes,
                )
                is NestGuardDestination.Heroes -> HeroesScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    startHero = key.hero,
                    startOnTricks = key.onTricks,
                    onBack = navigator::goBack,
                )
            }
        }
        AwayLayer(viewModel = viewModel, sprites = sprites)
    }
}

@Composable
private fun AwayLayer(viewModel: NestGuardScreenViewModelContract, sprites: SpriteSheet?) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val away = state.away
    if (away != null && sprites != null) {
        AwayPage(
            away = away,
            progress = state.progress,
            sprites = sprites,
            onCollect = viewModel::onAwayCollected,
        )
    }
}
