package com.eyther.lumbridge.games.duststorm.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.duststorm.presentation.components.StormTheme
import com.eyther.lumbridge.games.duststorm.presentation.screen.NightScreen
import com.eyther.lumbridge.games.duststorm.presentation.screen.StormFindsScreen
import com.eyther.lumbridge.games.duststorm.presentation.screen.StormHeroesScreen
import com.eyther.lumbridge.games.duststorm.presentation.screen.StormMenuScreen
import com.eyther.lumbridge.games.duststorm.presentation.screen.StormRoomsScreen
import com.eyther.lumbridge.games.duststorm.presentation.screen.StormShopScreen
import com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts.StormHostViewModelContract
import kotlinx.serialization.modules.subclass
import org.koin.compose.viewmodel.koinViewModel

/** Dust Storm. Every page shares one ViewModel, because they all show the same save. */
@Composable
fun DustStormHost(onBack: () -> Unit) {
    val state = rememberNavigationState(startRoot = DustStormDestination.Menu) {
        subclass(DustStormDestination.Menu::class)
        subclass(DustStormDestination.Night::class)
        subclass(DustStormDestination.Heroes::class)
        subclass(DustStormDestination.Rooms::class)
        subclass(DustStormDestination.Shop::class)
        subclass(DustStormDestination.Finds::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val viewModel: StormHostViewModelContract = koinViewModel()
    val storm by viewModel.state.platformCollectAsStateOnStart()
    StormTheme(bright = storm.save?.bright == true) {
        HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
            when (key) {
                is DustStormDestination.Menu -> StormMenuScreen(
                    viewModel = viewModel,
                    onBack = onBack,
                    onNight = { navigator.navigateTo(DustStormDestination.Night) },
                    onHeroes = { navigator.navigateTo(DustStormDestination.Heroes) },
                    onRooms = { navigator.navigateTo(DustStormDestination.Rooms) },
                    onShop = { navigator.navigateTo(DustStormDestination.Shop) },
                    onFinds = { navigator.navigateTo(DustStormDestination.Finds) },
                )
                is DustStormDestination.Night -> NightScreen(
                    viewModel = viewModel,
                    onHidden = {
                        val shown = state.getActiveBackStack()?.lastOrNull()
                        viewModel.onNightHidden(leaving = shown != DustStormDestination.Night)
                    },
                    onLeave = navigator::goBack,
                    onShop = {
                        navigator.goBack()
                        navigator.navigateTo(DustStormDestination.Shop)
                    },
                )
                is DustStormDestination.Heroes -> StormHeroesScreen(
                    viewModel = viewModel,
                    onBack = navigator::goBack,
                )
                is DustStormDestination.Rooms -> StormRoomsScreen(
                    viewModel = viewModel,
                    onBack = navigator::goBack,
                )
                is DustStormDestination.Shop -> StormShopScreen(
                    viewModel = viewModel,
                    onBack = navigator::goBack,
                )
                is DustStormDestination.Finds -> StormFindsScreen(
                    viewModel = viewModel,
                    onBack = navigator::goBack,
                )
            }
        }
    }
}
