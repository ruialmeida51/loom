package com.eyther.lumbridge.games.buttonbox.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.games.buttonbox.presentation.screen.DrawerScreen
import com.eyther.lumbridge.games.buttonbox.presentation.screen.SewingBoxScreen
import com.eyther.lumbridge.games.buttonbox.presentation.viewmodel.contracts.ButtonBoxHostViewModelContract
import kotlinx.serialization.modules.subclass
import org.koin.compose.viewmodel.koinViewModel

/** Button Box. Both pages share one ViewModel, because they show the same box. */
@Composable
fun ButtonBoxHost(onBack: () -> Unit) {
    val state = rememberNavigationState(startRoot = ButtonBoxDestination.SewingBox) {
        subclass(ButtonBoxDestination.SewingBox::class)
        subclass(ButtonBoxDestination.Drawer::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val viewModel: ButtonBoxHostViewModelContract = koinViewModel()
    val current = state.getActiveBackStack()?.lastOrNull()
    LaunchedEffect(current) {
        if (current == ButtonBoxDestination.SewingBox) viewModel.onBoxShown()
    }
    HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
        when (key) {
            is ButtonBoxDestination.SewingBox -> SewingBoxScreen(
                viewModel = viewModel,
                onBack = onBack,
                onDrawer = {
                    navigator.navigateTo(ButtonBoxDestination.Drawer(bottomless = false))
                },
                onBottomless = {
                    navigator.navigateTo(ButtonBoxDestination.Drawer(bottomless = true))
                },
            )
            is ButtonBoxDestination.Drawer -> DrawerScreen(
                viewModel = viewModel,
                bottomless = key.bottomless,
                onLeave = navigator::goBack,
            )
        }
    }
}
