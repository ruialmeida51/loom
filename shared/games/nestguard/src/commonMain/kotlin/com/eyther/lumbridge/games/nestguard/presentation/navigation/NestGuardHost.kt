package com.eyther.lumbridge.games.nestguard.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.games.common.presentation.sprites.rememberSpriteSheet
import com.eyther.lumbridge.games.common.presentation.theme.GameTheme
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.presentation.screen.BattleScreen
import com.eyther.lumbridge.games.nestguard.presentation.screen.RoomsScreen
import com.eyther.lumbridge.games.nestguard.presentation.screen.UpgradesScreen
import com.eyther.lumbridge.games.nestguard.presentation.theme.NestDark
import com.eyther.lumbridge.games.nestguard.presentation.theme.NestLight
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardScreenViewModelContract
import kotlinx.serialization.modules.subclass
import org.koin.compose.viewmodel.koinViewModel

private const val SPRITES = "files/sprites/nest.txt"

/** Little Nest Guard. Its pages share one ViewModel, because they all show the same house. */
@Composable
fun NestGuardHost(onBack: () -> Unit) {
    val state = rememberNavigationState(startRoot = NestGuardDestination.Rooms) {
        subclass(NestGuardDestination.Rooms::class)
        subclass(NestGuardDestination.Battle::class)
        subclass(NestGuardDestination.Upgrades::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val viewModel: NestGuardScreenViewModelContract = koinViewModel()
    val sprites = rememberSpriteSheet(file = SPRITES, read = Res::readBytes)
    val current = state.getActiveBackStack()?.lastOrNull()
    // However somebody got back here, the round they left is put away.
    LaunchedEffect(current) {
        if (current == NestGuardDestination.Rooms) viewModel.onLeft()
    }
    GameTheme(light = NestLight, dark = NestDark) {
        HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
            when (key) {
                is NestGuardDestination.Rooms -> RoomsScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onBack = onBack,
                    onBattle = { navigator.navigateTo(NestGuardDestination.Battle) },
                    onUpgrades = { navigator.navigateTo(NestGuardDestination.Upgrades) },
                )
                is NestGuardDestination.Battle -> BattleScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onLeave = { navigator.navigateAndPopTo(NestGuardDestination.Rooms) },
                )
                is NestGuardDestination.Upgrades -> UpgradesScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onBack = navigator::goBack,
                )
            }
        }
    }
}
