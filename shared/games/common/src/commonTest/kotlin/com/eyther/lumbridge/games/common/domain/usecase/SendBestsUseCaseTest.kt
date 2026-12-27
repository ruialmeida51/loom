package com.eyther.lumbridge.games.common.domain.usecase

import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.games.common.data.fixtures.GameSaveFixture
import com.eyther.lumbridge.games.common.data.local.LocalOwnBestsDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameScoresDataSource
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.model.GameScoreDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class SendBestsUseCaseTest {
    private val bests =
        LocalOwnBestsDataSource(householdId = "home", gameSaveDataSource = GameSaveFixture())
    private val home = HomeFixture()
    private val keepBest = KeepBestUseCase(ownBestsDataSource = bests)
    private val sendBests =
        SendBestsUseCase(ownBestsDataSource = bests, gameScoresDataSource = home)

    @Test
    fun onlyTheBestThatLastsIsSent() = runTest {
        backgroundScope.launch { sendBests() }

        keepBest(game = GameDomain.BUTTON_BOX, best = 10)
        advanceTimeBy(1.seconds)
        keepBest(game = GameDomain.BUTTON_BOX, best = 40)
        advanceTimeBy(10.minutes)

        assertEquals(listOf(GameDomain.BUTTON_BOX to 40), home.told)
    }

    @Test
    fun everythingWaitingIsSentTogether() = runTest {
        keepBest(game = GameDomain.BUTTON_BOX, best = 40)
        keepBest(game = GameDomain.SOCK_MATCH, best = 12)
        backgroundScope.launch { sendBests() }

        advanceTimeBy(4.seconds)

        val expected = listOf(GameDomain.BUTTON_BOX to 40, GameDomain.SOCK_MATCH to 12)
        assertEquals(expected, home.told)
    }

    @Test
    fun withoutSignalItTriesAgain() = runTest {
        home.reachable = false
        backgroundScope.launch { sendBests() }
        keepBest(game = GameDomain.DUST_STORM, best = 298)
        advanceTimeBy(30.seconds)

        home.reachable = true
        advanceTimeBy(5.minutes)

        assertEquals(listOf(GameDomain.DUST_STORM to 298), home.told)
    }

    @Test
    fun havingDoneNothingIsNotABest() = runTest {
        backgroundScope.launch { sendBests() }

        keepBest(game = GameDomain.SOCK_MATCH, best = 0)
        advanceTimeBy(1.minutes)

        assertEquals(emptyList(), home.told)
    }

    private class HomeFixture : GameScoresDataSource {
        val told = mutableListOf<Pair<GameDomain, Int>>()
        var reachable = true

        override fun stream(): Flow<AppResult<List<GameScoreDomain>>> =
            flowOf(AppResult.Success(emptyList()))

        override suspend fun send(game: GameDomain, best: Int): AppResult<Unit> {
            if (!reachable) return AppResult.Failure(CommonError.NoConnection())
            told += game to best
            return AppResult.Success(Unit)
        }
    }
}
