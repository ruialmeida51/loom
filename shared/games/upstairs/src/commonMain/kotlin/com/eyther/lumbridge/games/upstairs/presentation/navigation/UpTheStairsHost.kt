package com.eyther.lumbridge.games.upstairs.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.games.common.presentation.sprites.rememberSpriteSheet
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.presentation.screen.StairsClimbScreen
import com.eyther.lumbridge.games.upstairs.presentation.screen.StairsMenuScreen
import com.eyther.lumbridge.games.upstairs.presentation.screen.StairsUnlocksScreen
import com.eyther.lumbridge.games.upstairs.presentation.theme.StairsTheme
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.StairsScreenViewModelContract
import kotlinx.serialization.modules.subclass
import org.koin.compose.viewmodel.koinViewModel

private const val SPRITES = "files/sprites/stairs.txt"

/** Up the Stairs. Its pages share one ViewModel, because they all follow the same climb. */
@Composable
fun UpTheStairsHost(onBack: () -> Unit) {
    val state = rememberNavigationState(startRoot = UpTheStairsDestination.Menu) {
        subclass(UpTheStairsDestination.Menu::class)
        subclass(UpTheStairsDestination.Climb::class)
        subclass(UpTheStairsDestination.Unlocks::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val viewModel: StairsScreenViewModelContract = koinViewModel()
    val sprites = rememberSpriteSheet(file = SPRITES, read = Res::readBytes)
    val current = state.getActiveBackStack()?.lastOrNull()
    // However somebody got back here, the hand they played counts.
    LaunchedEffect(current) {
        if (current == UpTheStairsDestination.Menu) viewModel.onLeft()
    }
    StairsTheme {
        HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
            when (key) {
                is UpTheStairsDestination.Menu -> StairsMenuScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onBack = onBack,
                    onPlay = { navigator.navigateTo(UpTheStairsDestination.Climb) },
                    onUnlocks = { navigator.navigateTo(UpTheStairsDestination.Unlocks) },
                )
                is UpTheStairsDestination.Climb -> StairsClimbScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onLeave = navigator::goBack,
                )
                is UpTheStairsDestination.Unlocks -> StairsUnlocksScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onBack = navigator::goBack,
                )
            }
        }
    }
}
