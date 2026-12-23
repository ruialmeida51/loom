package com.eyther.lumbridge.games.quietcolours.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.games.quietcolours.presentation.screen.GalleryScreen
import com.eyther.lumbridge.games.quietcolours.presentation.screen.PaintingScreen
import com.eyther.lumbridge.games.quietcolours.presentation.screen.PatternsScreen
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.GalleryScreenViewModelContract
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.PaintingScreenViewModelContract
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.PatternsScreenViewModelContract
import kotlinx.serialization.modules.subclass
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun QuietColoursHost(onBack: () -> Unit) {
    val state = rememberNavigationState(startRoot = QuietColoursDestination.Gallery) {
        subclass(QuietColoursDestination.Gallery::class)
        subclass(QuietColoursDestination.Patterns::class)
        subclass(QuietColoursDestination.Painting::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val openPicture = { pictureId: String ->
        navigator.navigateTo(QuietColoursDestination.Painting(pictureId))
    }
    HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
        when (key) {
            QuietColoursDestination.Gallery -> {
                val viewModel: GalleryScreenViewModelContract = koinViewModel()
                GalleryScreen(
                    viewModel = viewModel,
                    onBack = onBack,
                    onPicture = openPicture,
                    onPatterns = { navigator.navigateTo(QuietColoursDestination.Patterns) },
                )
            }
            QuietColoursDestination.Patterns -> {
                val viewModel: PatternsScreenViewModelContract = koinViewModel()
                PatternsScreen(
                    viewModel = viewModel,
                    onBack = navigator::goBack,
                    onPicture = openPicture,
                )
            }
            is QuietColoursDestination.Painting -> {
                val viewModel: PaintingScreenViewModelContract = koinViewModel(
                    key = key.pictureId,
                ) {
                    parametersOf(PaintingScreenViewModelContract.Params(key.pictureId))
                }
                PaintingScreen(
                    viewModel = viewModel,
                    onBack = navigator::goBack,
                    onPicture = { id ->
                        // Takes the place of the finished one, so back still leads out.
                        navigator.goBack()
                        openPicture(id)
                    },
                )
            }
        }
    }
}
