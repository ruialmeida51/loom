package com.eyther.lumbridge.games.hub.presentation

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.games.common.domain.usecase.GetMusicOnStreamUseCase
import com.eyther.lumbridge.games.common.domain.usecase.GetSoundOnStreamUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlayMusicUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlaySoundUseCase
import com.eyther.lumbridge.games.common.domain.usecase.RunSoundsUseCase
import com.eyther.lumbridge.games.common.domain.usecase.SendBestsUseCase
import com.eyther.lumbridge.games.common.domain.usecase.TurnAllSoundUseCase
import com.eyther.lumbridge.games.common.domain.usecase.TurnMusicUseCase
import com.eyther.lumbridge.games.common.domain.usecase.TurnSoundUseCase
import com.eyther.lumbridge.games.hub.data.fixtures.MembersFixture
import com.eyther.lumbridge.games.hub.data.fixtures.MusicFixture
import com.eyther.lumbridge.games.hub.data.fixtures.OwnBestsFixture
import com.eyther.lumbridge.games.hub.data.fixtures.ScoresFixture
import com.eyther.lumbridge.games.hub.data.fixtures.SoundsFixture
import com.eyther.lumbridge.games.hub.domain.usecase.GetHighScoresStreamUseCase
import com.eyther.lumbridge.games.hub.presentation.viewmodel.GamesScreenViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class GamesScreenViewModelTest {
    private val sounds = SoundsFixture()
    private val music = MusicFixture()

    @Test
    fun theSwitchInsideAGameBringsBackOnlyWhatWasOn() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val viewModel = viewModel()
        try {
            backgroundScope.launch { viewModel.state.collect {} }
            viewModel.onMusicTurned()
            runCurrent()
            assertTrue(viewModel.state.value.anythingHeard)

            viewModel.onAllSoundTurned()
            runCurrent()
            assertFalse(viewModel.state.value.anythingHeard)
            assertFalse(viewModel.state.value.soundOn)

            viewModel.onAllSoundTurned()
            runCurrent()
            assertEquals(true to false, viewModel.state.value.run { soundOn to musicOn })
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    private fun viewModel(): GamesScreenViewModel {
        val scores = ScoresFixture(AppResult.Success(emptyList()))
        val bests = OwnBestsFixture(emptyMap())
        return GamesScreenViewModel(
            getHighScoresStreamUseCase = GetHighScoresStreamUseCase(
                context = HouseholdContextDomain(
                    id = "home",
                    userId = "me",
                    name = "Home",
                    currency = "EUR",
                    timeZone = "Europe/Lisbon",
                ),
                gameScoresDataSource = scores,
                ownBestsDataSource = bests,
                getMembersStreamUseCase = GetMembersStreamUseCase(
                    householdDataSource = MembersFixture(listOf("me")),
                ),
            ),
            getSoundOnStreamUseCase = GetSoundOnStreamUseCase(sounds),
            turnSoundUseCase = TurnSoundUseCase(sounds),
            playSoundUseCase = PlaySoundUseCase(
                gameSoundsDataSource = sounds,
                gameMusicDataSource = music,
            ),
            getMusicOnStreamUseCase = GetMusicOnStreamUseCase(music),
            turnMusicUseCase = TurnMusicUseCase(music),
            turnAllSoundUseCase = TurnAllSoundUseCase(
                gameSoundsDataSource = sounds,
                gameMusicDataSource = music,
            ),
            playMusicUseCase = PlayMusicUseCase(music),
            runSoundsUseCase = RunSoundsUseCase(
                gameSoundsDataSource = sounds,
                gameMusicDataSource = music,
            ),
            sendBestsUseCase = SendBestsUseCase(
                ownBestsDataSource = bests,
                gameScoresDataSource = scores,
            ),
            logManager = LogManager(),
        )
    }
}
