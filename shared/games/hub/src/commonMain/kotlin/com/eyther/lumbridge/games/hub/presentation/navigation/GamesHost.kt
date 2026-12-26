package com.eyther.lumbridge.games.hub.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation3.runtime.NavKey
import com.eyther.lumbridge.core.navigation.composables.navigation3.HorizontalSlideNavDisplay
import com.eyther.lumbridge.core.navigation.model.Navigator
import com.eyther.lumbridge.core.navigation.model.rememberNavigationState
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.buttonbox.presentation.navigation.ButtonBoxHost
import com.eyther.lumbridge.games.catrunner.presentation.navigation.CatRunnerHost
import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain
import com.eyther.lumbridge.games.common.presentation.sound.GameBuzzer
import com.eyther.lumbridge.games.common.presentation.sound.GameSoundSwitch
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSoundSwitch
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSounds
import com.eyther.lumbridge.games.duststorm.presentation.navigation.DustStormHost
import com.eyther.lumbridge.games.hub.presentation.components.GamesPage
import com.eyther.lumbridge.games.hub.presentation.screen.HighScoresScreen
import com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts.GamesHostViewModelContract
import com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts.GamesOverviewHostViewModelContract
import com.eyther.lumbridge.games.nestguard.presentation.navigation.NestGuardHost
import com.eyther.lumbridge.games.quietcolours.presentation.navigation.QuietColoursHost
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.GalleryScreenViewModelContract
import com.eyther.lumbridge.games.shedwar.presentation.navigation.WarOfTheShedsHost
import com.eyther.lumbridge.games.sockmatch.presentation.navigation.SockMatchHost
import com.eyther.lumbridge.games.tidyup.presentation.navigation.TidyUpHost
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
        subclass(GamesDestination.NestGuard::class)
        subclass(GamesDestination.DustStorm::class)
        subclass(GamesDestination.ButtonBox::class)
        subclass(GamesDestination.UpTheStairs::class)
        subclass(GamesDestination.WarOfTheSheds::class)
        subclass(GamesDestination.SockMatch::class)
        subclass(GamesDestination.TidyUp::class)
        subclass(GamesDestination.CatRunner::class)
    }
    val navigator = remember(state) { Navigator(state = state) }
    val hostViewModel: GamesHostViewModelContract = koinViewModel()
    val viewModel: GamesOverviewHostViewModelContract = koinViewModel()
    val haptics = LocalHapticFeedback.current
    val sounds = remember(hostViewModel, haptics) {
        GameSounds(buzzer = GameBuzzer(haptics = haptics), onPlay = hostViewModel::play)
    }
    val music = state.getActiveBackStack()?.lastOrNull().music()
    LifecycleResumeEffect(music) {
        hostViewModel.onMusicChanged(music)
        onPauseOrDispose { hostViewModel.onMusicChanged(null) }
    }
    val hostState by hostViewModel.state.platformCollectAsStateOnStart()
    CompositionLocalProvider(
        LocalGameSounds provides sounds,
        LocalGameSoundSwitch provides GameSoundSwitch(
            on = hostState.anythingHeard,
            onTurned = hostViewModel::onAllSoundTurned,
        ),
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
                GamesDestination.NestGuard -> NestGuardHost(onBack = navigator::goBack)
                GamesDestination.DustStorm -> DustStormHost(onBack = navigator::goBack)
                GamesDestination.ButtonBox -> ButtonBoxHost(onBack = navigator::goBack)
                GamesDestination.UpTheStairs -> UpTheStairsHost(onBack = navigator::goBack)
                GamesDestination.WarOfTheSheds -> WarOfTheShedsHost(onBack = navigator::goBack)
                GamesDestination.SockMatch -> SockMatchHost(onBack = navigator::goBack)
                GamesDestination.TidyUp -> TidyUpHost(onBack = navigator::goBack)
                GamesDestination.CatRunner -> CatRunnerHost(onBack = navigator::goBack)
            }
        }
    }
}

private fun NavKey?.music(): GameMusicDomain? = when (this) {
    GamesDestination.QuietColours -> GameMusicDomain.CALM
    GamesDestination.NestGuard -> GameMusicDomain.MARCH
    GamesDestination.DustStorm -> GameMusicDomain.QUEST
    GamesDestination.ButtonBox -> GameMusicDomain.MERRY
    GamesDestination.UpTheStairs -> GameMusicDomain.LANTERNS
    GamesDestination.WarOfTheSheds -> GameMusicDomain.FEAST
    GamesDestination.SockMatch -> GameMusicDomain.EASY
    GamesDestination.TidyUp -> GameMusicDomain.TIDY
    GamesDestination.CatRunner -> GameMusicDomain.RUNNING
    else -> null
}
