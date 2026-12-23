package com.eyther.lumbridge.games.sockmatch.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.games.common.presentation.sprites.rememberSpriteSheet
import com.eyther.lumbridge.games.common.presentation.theme.GameTheme
import com.eyther.lumbridge.games.sockmatch.generated.resources.Res
import com.eyther.lumbridge.games.sockmatch.presentation.board.SOCK_SPRITES
import com.eyther.lumbridge.games.sockmatch.presentation.screen.LaunderetteScreen
import com.eyther.lumbridge.games.sockmatch.presentation.screen.SockDrawerScreen
import com.eyther.lumbridge.games.sockmatch.presentation.screen.SockFrontScreen
import com.eyther.lumbridge.games.sockmatch.presentation.screen.WashScreen
import com.eyther.lumbridge.games.sockmatch.presentation.theme.SockDay
import com.eyther.lumbridge.games.sockmatch.presentation.theme.SockNight
import com.eyther.lumbridge.games.sockmatch.presentation.viewmodel.contracts.SockMatchScreenViewModelContract
import kotlinx.serialization.modules.subclass
import org.koin.compose.viewmodel.koinViewModel

/** Sock Match. Its pages share one ViewModel, because they all show the same launderette. */
@Composable
fun SockMatchHost(onBack: () -> Unit) {
    val state = rememberNavigationState(startRoot = SockMatchDestination.Front) {
        subclass(SockMatchDestination.Front::class)
        subclass(SockMatchDestination.Wash::class)
        subclass(SockMatchDestination.Drawer::class)
        subclass(SockMatchDestination.Launderette::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val viewModel: SockMatchScreenViewModelContract = koinViewModel()
    val sprites = rememberSpriteSheet(file = SOCK_SPRITES, read = Res::readBytes)
    GameTheme(light = SockDay, dark = SockNight) {
        HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
            when (key) {
                is SockMatchDestination.Front -> SockFrontScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onBack = onBack,
                    onWash = { navigator.navigateTo(SockMatchDestination.Wash) },
                    onDrawer = { navigator.navigateTo(SockMatchDestination.Drawer) },
                    onThings = { navigator.navigateTo(SockMatchDestination.Launderette) },
                )
                is SockMatchDestination.Wash -> WashScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onLeave = navigator::goBack,
                )
                is SockMatchDestination.Drawer -> SockDrawerScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onBack = navigator::goBack,
                )
                is SockMatchDestination.Launderette -> LaunderetteScreen(
                    viewModel = viewModel,
                    sprites = sprites,
                    onBack = navigator::goBack,
                )
            }
        }
    }
}
