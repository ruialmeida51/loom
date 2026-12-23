package com.eyther.lumbridge.games.hub.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.games.common.domain.datasource.GameScoresDataSource
import com.eyther.lumbridge.games.common.domain.datasource.OwnBestsDataSource
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.model.GameScoreDomain
import com.eyther.lumbridge.games.hub.domain.model.GameHighScoresDomain
import com.eyther.lumbridge.games.hub.domain.model.HighScoreDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Every game with who is best at it, among those who live there now. */
class GetHighScoresStreamUseCase(
    private val context: HouseholdContextDomain,
    private val gameScoresDataSource: GameScoresDataSource,
    private val ownBestsDataSource: OwnBestsDataSource,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
) {
    operator fun invoke(): Flow<AppResult<List<GameHighScoresDomain>>> = combine(
        gameScoresDataSource.stream(),
        ownBestsDataSource.stream(),
        getMembersStreamUseCase(householdId = context.id),
    ) { scores, own, members ->
        when {
            scores is AppResult.Failure -> scores
            members is AppResult.Failure -> members
            scores is AppResult.Success && members is AppResult.Success ->
                AppResult.Success(
                    highScores(sent = scores.value, own = own, members = members.value),
                )
            else -> error("A result is either one or the other.")
        }
    }

    private fun highScores(
        sent: List<GameScoreDomain>,
        own: Map<GameDomain, Int>,
        members: List<MemberDomain>,
    ): List<GameHighScoresDomain> {
        val bests = sent.associate { (it.game to it.userId) to it.best }
        return GameDomain.entries.map { game ->
            val scores = members.mapNotNull { member ->
                val mine = member.id == context.userId
                // What this phone knows may not have been sent yet.
                val kept = if (mine) own[game] ?: 0 else 0
                val best = maxOf(bests[game to member.id] ?: 0, kept)
                if (best == 0) null else HighScoreDomain(member = member, best = best, mine = mine)
            }
            GameHighScoresDomain(game = game, scores = scores.sortedByDescending { it.best })
        }
    }
}
