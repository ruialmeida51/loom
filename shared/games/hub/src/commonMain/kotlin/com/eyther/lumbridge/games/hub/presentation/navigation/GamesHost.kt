package com.eyther.lumbridge.games.hub.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation3.runtime.NavKey
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.HandleBottomSheet
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.buttonbox.presentation.navigation.ButtonBoxHost
import com.eyther.lumbridge.games.catrunner.presentation.navigation.CatRunnerHost
import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain
import com.eyther.lumbridge.games.common.domain.sound.GameTuneDomain
import com.eyther.lumbridge.games.common.presentation.board.LocalBoardHeld
import com.eyther.lumbridge.games.common.presentation.sound.GameBuzzer
import com.eyther.lumbridge.games.common.presentation.sound.GameMusic
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameMusic
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSounds
import com.eyther.lumbridge.games.common.presentation.sound.LocalSoundSettings
import com.eyther.lumbridge.games.common.presentation.sound.SoundSettings
import com.eyther.lumbridge.games.duststorm.presentation.navigation.DustStormHost
import com.eyther.lumbridge.games.hub.presentation.components.GamesPage
import com.eyther.lumbridge.games.hub.presentation.navigation.bottomsheet.RegisterGamesBottomSheets
import com.eyther.lumbridge.games.hub.presentation.navigation.model.sheet.GamesSheets
import com.eyther.lumbridge.games.hub.presentation.screen.HighScoresScreen
import com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts.GamesHostViewModelContract
import com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts.GamesOverviewHostViewModelContract
import com.eyther.lumbridge.games.quietcolours.presentation.navigation.QuietColoursHost
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.GalleryScreenViewModelContract
import com.eyther.lumbridge.games.sockmatch.presentation.navigation.SockMatchHost
import com.eyther.lumbridge.games.upstairs.presentation.navigation.UpTheStairsHost
import kotlinx.serialization.modules.subclass
import org.koin.compose.viewmodel.koinViewModel

/** Every game and the page that lists them. This module is the only one that knows them all. */
@Composable
fun GamesHost(onBack: () -> Unit) {
    val state = rememberNavigationState(startRoot = GamesDestination.Overview) {
        subclass(GamesDestination.Overview::class)
        subclass(GamesDestination.HighScores::class)
        subclass(GamesDestination.QuietColours::class)
        subclass(GamesDestination.DustStorm::class)
        subclass(GamesDestination.ButtonBox::class)
        subclass(GamesDestination.UpTheStairs::class)
        subclass(GamesDestination.SockMatch::class)
        subclass(GamesDestination.CatRunner::class)
        subclass(GamesDestination.Removed::class)
        defaultDeserializer { GamesDestination.Removed.serializer() }
    }
    val navigator = remember(state) { Navigator(state = state) }
    val hostViewModel: GamesHostViewModelContract = koinViewModel()
    val viewModel: GamesOverviewHostViewModelContract = koinViewModel()
    val haptics = LocalHapticFeedback.current
    val sounds = remember(hostViewModel, haptics) {
        GameSounds(buzzer = GameBuzzer(haptics = haptics), onPlay = hostViewModel::play)
    }
    var pageTune by remember { mutableStateOf<GameTuneDomain?>(null) }
    val music = remember(hostViewModel) {
        GameMusic(
            onTune = { changed -> pageTune = changed },
            onIntensity = hostViewModel::onIntensityChanged,
        )
    }
    val tune = pageTune ?: state.getActiveBackStack()?.lastOrNull().tune()
    LifecycleResumeEffect(tune) {
        hostViewModel.onTuneChanged(tune)
        onPauseOrDispose { hostViewModel.onTuneChanged(null) }
    }
    val hostState by hostViewModel.state.platformCollectAsStateOnStart()
    val controller = rememberBottomSheetController()
    RegisterGamesBottomSheets(controller = controller, viewModel = hostViewModel)
    HandleBottomSheet(
        controller = controller,
        sheet = if (hostState.showVolumes) GamesSheets.Sound else null,
    )
    CompositionLocalProvider(
        LocalGameSounds provides sounds,
        LocalGameMusic provides music,
        LocalBoardHeld provides hostState.showVolumes,
        LocalSoundSettings provides SoundSettings(
            heard = hostState.volumes.anythingHeard,
            onOpen = { hostViewModel.onVolumesVisibilityChanged(true) },
        ),
    ) {
        BottomSheetLayout(
            controller = controller,
            onDismissed = { hostViewModel.onVolumesVisibilityChanged(false) },
        ) {
            HorizontalSlideNavDisplay(navigator = navigator, navigationState = state) { key ->
                when (key) {
                    GamesDestination.Overview -> {
                        val quietColours: GalleryScreenViewModelContract = koinViewModel()
                        GamesPage(
                            viewModel = viewModel,
                            quietColoursViewModel = quietColours,
                            onBack = onBack,
                            onGame = navigator::navigateTo,
                        )
                    }
                    GamesDestination.HighScores -> HighScoresScreen(
                        viewModel = viewModel,
                        onBack = navigator::goBack,
                    )
                    GamesDestination.QuietColours -> QuietColoursHost(onBack = navigator::goBack)
                    GamesDestination.DustStorm -> DustStormHost(onBack = navigator::goBack)
                    GamesDestination.ButtonBox -> ButtonBoxHost(onBack = navigator::goBack)
                    GamesDestination.UpTheStairs -> UpTheStairsHost(onBack = navigator::goBack)
                    GamesDestination.SockMatch -> SockMatchHost(onBack = navigator::goBack)
                    GamesDestination.CatRunner -> CatRunnerHost(onBack = navigator::goBack)
                    GamesDestination.Removed -> LaunchedEffect(key) { navigator.goBack() }
                }
            }
        }
    }
}

// The menus and shops of every game sound alike. Play has a tune of its own.
private fun NavKey?.tune(): GameTuneDomain? = when (this) {
    null, GamesDestination.Overview, GamesDestination.HighScores, GamesDestination.Removed -> null
    GamesDestination.QuietColours -> GameTuneDomain(music = GameMusicDomain.CALM)
    else -> GameTuneDomain(music = GameMusicDomain.FUNKED)
}
