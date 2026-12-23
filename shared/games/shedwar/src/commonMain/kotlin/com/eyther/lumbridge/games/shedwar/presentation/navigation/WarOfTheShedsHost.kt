package com.eyther.lumbridge.games.shedwar.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.games.common.presentation.sprites.rememberSpriteSheet
import com.eyther.lumbridge.games.shedwar.generated.resources.Res
import com.eyther.lumbridge.games.shedwar.presentation.board.SPRITES
import com.eyther.lumbridge.games.shedwar.presentation.screen.ShedMenuScreen
import com.eyther.lumbridge.games.shedwar.presentation.screen.ShedWarScreen
import com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts.ShedScreenViewModelContract
import kotlinx.serialization.modules.subclass
import org.koin.compose.viewmodel.koinViewModel

/** War of the Sheds. Both pages share one ViewModel, so a war waits while you are on the menu. */
@Composable
fun WarOfTheShedsHost(onBack: () -> Unit) {
    val state = rememberNavigationState(startRoot = WarOfTheShedsDestination.Menu) {
        subclass(WarOfTheShedsDestination.Menu::class)
        subclass(WarOfTheShedsDestination.War::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val viewModel: ShedScreenViewModelContract = koinViewModel()
    val sprites = rememberSpriteSheet(file = SPRITES, read = Res::readBytes)
    HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
        when (key) {
            is WarOfTheShedsDestination.Menu -> ShedMenuScreen(
                viewModel = viewModel,
                sprites = sprites,
                onBack = onBack,
                onPlay = { navigator.navigateTo(WarOfTheShedsDestination.War) },
            )
            is WarOfTheShedsDestination.War -> ShedWarScreen(
                viewModel = viewModel,
                sprites = sprites,
                onLeave = navigator::goBack,
            )
        }
    }
}
