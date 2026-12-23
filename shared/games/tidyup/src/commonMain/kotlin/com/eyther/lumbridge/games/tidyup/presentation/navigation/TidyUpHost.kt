package com.eyther.lumbridge.games.tidyup.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.games.common.presentation.sprites.rememberSpriteSheet
import com.eyther.lumbridge.games.common.presentation.theme.GameTheme
import com.eyther.lumbridge.games.tidyup.generated.resources.Res
import com.eyther.lumbridge.games.tidyup.presentation.board.TIDY_SPRITES
import com.eyther.lumbridge.games.tidyup.presentation.screen.CupboardScreen
import com.eyther.lumbridge.games.tidyup.presentation.screen.TidyFindsScreen
import com.eyther.lumbridge.games.tidyup.presentation.screen.TidyFrontScreen
import com.eyther.lumbridge.games.tidyup.presentation.theme.ParlourDay
import com.eyther.lumbridge.games.tidyup.presentation.theme.ParlourNight
import com.eyther.lumbridge.games.tidyup.presentation.viewmodel.contracts.TidyUpScreenViewModelContract
import kotlinx.serialization.modules.subclass
import org.koin.compose.viewmodel.koinViewModel

/** Tidy Up. Its pages share one ViewModel, because they all show the same house. */
@Composable
fun TidyUpHost(onBack: () -> Unit) {
    val state = rememberNavigationState(startRoot = TidyUpDestination.Front) {
        subclass(TidyUpDestination.Front::class)
        subclass(TidyUpDestination.Cupboard::class)
        subclass(TidyUpDestination.Finds::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val viewModel: TidyUpScreenViewModelContract = koinViewModel()
    val sprites = rememberSpriteSheet(file = TIDY_SPRITES, read = Res::readBytes)
    GameTheme(light = ParlourDay, dark = ParlourNight) {
        HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
            when (key) {
                is TidyUpDestination.Front -> TidyFrontScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onBack = onBack,
                    onCupboard = { navigator.navigateTo(TidyUpDestination.Cupboard) },
                    onFinds = { navigator.navigateTo(TidyUpDestination.Finds) },
                )
                is TidyUpDestination.Cupboard -> CupboardScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onLeave = navigator::goBack,
                )
                is TidyUpDestination.Finds -> TidyFindsScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onBack = navigator::goBack,
                )
            }
        }
    }
}
