package com.eyther.lumbridge.games.hub.presentation

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.domain.sound.GameVolumesDomain
import com.eyther.lumbridge.games.common.domain.usecase.ChangeGameVolumesUseCase
import com.eyther.lumbridge.games.common.domain.usecase.ChangeMusicIntensityUseCase
import com.eyther.lumbridge.games.common.domain.usecase.GetGameVolumesStreamUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlayMusicUseCase
import com.eyther.lumbridge.games.common.domain.usecase.PlaySoundUseCase
import com.eyther.lumbridge.games.common.domain.usecase.RunSoundsUseCase
import com.eyther.lumbridge.games.common.domain.usecase.SendBestsUseCase
import com.eyther.lumbridge.games.hub.data.fixtures.MembersFixture
import com.eyther.lumbridge.games.hub.data.fixtures.MusicFixture
import com.eyther.lumbridge.games.hub.data.fixtures.OwnBestsFixture
import com.eyther.lumbridge.games.hub.data.fixtures.ScoresFixture
import com.eyther.lumbridge.games.hub.data.fixtures.SoundsFixture
import com.eyther.lumbridge.games.hub.data.fixtures.VolumesFixture
import com.eyther.lumbridge.games.hub.domain.usecase.GetHighScoresStreamUseCase
import com.eyther.lumbridge.games.hub.presentation.viewmodel.GamesHostViewModel
import com.eyther.lumbridge.games.hub.presentation.viewmodel.GamesOverviewHostViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private const val A_WHILE = 10_000L

@OptIn(ExperimentalCoroutinesApi::class)
class GamesViewModelsTest {
    private val volumes = VolumesFixture()
    private val sounds = SoundsFixture()
    private val music = MusicFixture()
    private val scores = ScoresFixture(AppResult.Success(emptyList()))
    private val bests = OwnBestsFixture(emptyMap())

    @Test
    fun aNoiseIsAsLoudAsTheSliderSays() = gamesOpen { _, host ->
        host.onVolumesChanged(GameVolumesDomain(effects = 0.5f))
        advanceTimeBy(1)
        host.play(sound = GameSoundDomain.POP, step = 0, volume = 0.8f)

        host.onVolumesChanged(GameVolumesDomain(on = false))
        advanceTimeBy(1)
        host.play(sound = GameSoundDomain.POP, step = 0, volume = 0.8f)

        assertEquals(listOf(0.4f), sounds.volumes)
        assertFalse(host.state.value.volumes.anythingHeard)
    }

    @Test
    fun theScoresLoadAgainAfterAGame() = gamesOpen(pageShown = false) { page, _ ->
        val before = launch { page.state.collect {} }
        advanceTimeBy(A_WHILE)
        assertEquals(1, scores.loads)

        // Only the host is still there while somebody plays.
        before.cancel()
        advanceTimeBy(A_WHILE)
        val after = launch { page.state.collect {} }
        advanceTimeBy(A_WHILE)
        assertEquals(2, scores.loads)
        after.cancel()
    }

    // It tries again and again without signal, so a phone in a pocket has to stop it.
    @Test
    fun bestsAreSentOnlyWhileGamesIsOnTheScreen() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val host = host()
        try {
            val looking = launch { host.state.collect {} }
            advanceTimeBy(A_WHILE)
            assertEquals(1, bests.unsentWatchers)

            looking.cancel()
            advanceTimeBy(A_WHILE)
            assertEquals(0, bests.unsentWatchers)
        } finally {
            host.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    private fun gamesOpen(
        pageShown: Boolean = true,
        block: suspend TestScope.(GamesOverviewHostViewModel, GamesHostViewModel) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val page = page()
        val host = host()
        try {
            backgroundScope.launch { host.state.collect {} }
            if (pageShown) backgroundScope.launch { page.state.collect {} }
            advanceTimeBy(1)
            block(page, host)
        } finally {
            page.viewModelScope.cancel()
            host.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    private fun page() = GamesOverviewHostViewModel(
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
        logManager = LogManager(),
    )

    private fun host() = GamesHostViewModel(
        getGameVolumesStreamUseCase = GetGameVolumesStreamUseCase(volumes),
        changeGameVolumesUseCase = ChangeGameVolumesUseCase(volumes),
        playSoundUseCase = PlaySoundUseCase(
            gameVolumesDataSource = volumes,
            gameSoundsDataSource = sounds,
            gameMusicDataSource = music,
        ),
        playMusicUseCase = PlayMusicUseCase(music),
        changeMusicIntensityUseCase = ChangeMusicIntensityUseCase(music),
        runSoundsUseCase = RunSoundsUseCase(
            gameVolumesDataSource = volumes,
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
