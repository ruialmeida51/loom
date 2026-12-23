package com.eyther.lumbridge.games.hub.domain

import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.errorOrNull
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.model.GameScoreDomain
import com.eyther.lumbridge.games.hub.data.fixtures.MembersFixture
import com.eyther.lumbridge.games.hub.data.fixtures.OwnBestsFixture
import com.eyther.lumbridge.games.hub.data.fixtures.ScoresFixture
import com.eyther.lumbridge.games.hub.domain.model.GameHighScoresDomain
import com.eyther.lumbridge.games.hub.domain.usecase.GetHighScoresStreamUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class GetHighScoresStreamUseCaseTest {

    @Test
    fun theBestComesFirst() = runTest {
        val scores = catScores(sent = listOf("me" to 700, "alex" to 1_200))

        assertEquals(listOf("alex" to 1_200, "me" to 700), scores)
    }

    @Test
    fun whatThisPhoneHasNotSentYetCountsAlready() = runTest {
        val scores = catScores(sent = listOf("me" to 700, "alex" to 1_200), own = 1_300)

        assertEquals(listOf("me" to 1_300, "alex" to 1_200), scores)
    }

    @Test
    fun anotherPhoneMayKnowMore() = runTest {
        val scores = catScores(sent = listOf("me" to 700), own = 20)

        assertEquals(listOf("me" to 700), scores)
    }

    @Test
    fun whoeverMovedOutIsLeftOut() = runTest {
        val scores = catScores(sent = listOf("someone" to 9_000, "alex" to 5))

        assertEquals(listOf("alex" to 5), scores)
    }

    @Test
    fun everyGameIsThereBeforeAnybodyPlays() = runTest {
        val games = highScores(result = AppResult.Success(emptyList())).getOrNull().orEmpty()

        assertEquals(GameDomain.entries, games.map { it.game })
        assertEquals(emptyList(), games.flatMap { it.scores })
    }

    @Test
    fun aFailureIsPassedOn() = runTest {
        val result = highScores(result = AppResult.Failure(CommonError.NoConnection()))

        assertIs<CommonError.NoConnection>(result.errorOrNull())
    }

    private suspend fun catScores(
        sent: List<Pair<String, Int>>,
        own: Int = 0,
    ): List<Pair<String, Int>> {
        val scores = sent.map { (person, best) ->
            GameScoreDomain(game = GameDomain.CAT_RUNNER, userId = person, best = best)
        }
        return highScores(
            result = AppResult.Success(scores),
            own = if (own == 0) emptyMap() else mapOf(GameDomain.CAT_RUNNER to own),
        )
            .getOrNull()
            .orEmpty()
            .first { it.game == GameDomain.CAT_RUNNER }
            .scores
            .map { it.member.id to it.best }
    }

    private suspend fun highScores(
        result: AppResult<List<GameScoreDomain>>,
        own: Map<GameDomain, Int> = emptyMap(),
    ): AppResult<List<GameHighScoresDomain>> =
        GetHighScoresStreamUseCase(
            context = HouseholdContextDomain(
                id = "home",
                userId = "me",
                name = "Home",
                currency = "EUR",
                timeZone = "Europe/Lisbon",
            ),
            gameScoresDataSource = ScoresFixture(result),
            ownBestsDataSource = OwnBestsFixture(own),
            getMembersStreamUseCase = GetMembersStreamUseCase(
                householdDataSource = MembersFixture(listOf("me", "alex")),
            ),
        )().first()
}
