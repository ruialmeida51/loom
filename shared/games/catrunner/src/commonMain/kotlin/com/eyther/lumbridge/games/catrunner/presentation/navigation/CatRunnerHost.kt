package com.eyther.lumbridge.games.catrunner.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.presentation.board.CAT_SPRITES
import com.eyther.lumbridge.games.catrunner.presentation.screen.CatFrontScreen
import com.eyther.lumbridge.games.catrunner.presentation.screen.ChargeSheetScreen
import com.eyther.lumbridge.games.catrunner.presentation.screen.ShopScreen
import com.eyther.lumbridge.games.catrunner.presentation.screen.RunScreen
import com.eyther.lumbridge.games.catrunner.presentation.theme.Noir
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts.CatRunnerScreenViewModelContract
import com.eyther.lumbridge.games.common.presentation.sprites.rememberSpriteSheet
import com.eyther.lumbridge.games.common.presentation.theme.GameTheme
import kotlinx.serialization.modules.subclass
import org.koin.compose.viewmodel.koinViewModel

/** The Cat Did It. Its pages share one ViewModel, because they all show the same cat. */
@Composable
fun CatRunnerHost(onBack: () -> Unit) {
    val state = rememberNavigationState(startRoot = CatRunnerDestination.Front) {
        subclass(CatRunnerDestination.Front::class)
        subclass(CatRunnerDestination.Run::class)
        subclass(CatRunnerDestination.Shop::class)
        subclass(CatRunnerDestination.Charges::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val viewModel: CatRunnerScreenViewModelContract = koinViewModel()
    val sprites = rememberSpriteSheet(file = CAT_SPRITES, read = Res::readBytes)
    val current = state.getActiveBackStack()?.lastOrNull()
    // However somebody got back here, the run they left counts.
    LaunchedEffect(current) {
        if (current == CatRunnerDestination.Front) viewModel.onLeft()
    }
    GameTheme(light = Noir, dark = Noir) {
        HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
            when (key) {
                is CatRunnerDestination.Front -> CatFrontScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onBack = onBack,
                    onRun = { navigator.navigateTo(CatRunnerDestination.Run) },
                    onShop = { navigator.navigateTo(CatRunnerDestination.Shop) },
                    onCharges = { navigator.navigateTo(CatRunnerDestination.Charges) },
                )
                is CatRunnerDestination.Run -> RunScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onLeave = navigator::goBack,
                    onShop = { navigator.navigateTo(CatRunnerDestination.Shop) },
                )
                is CatRunnerDestination.Shop -> ShopScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onBack = navigator::goBack,
                )
                is CatRunnerDestination.Charges -> ChargeSheetScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onBack = navigator::goBack,
                )
            }
        }
    }
}
