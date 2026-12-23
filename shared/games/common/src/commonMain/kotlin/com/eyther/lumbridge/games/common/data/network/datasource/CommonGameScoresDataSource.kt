package com.eyther.lumbridge.games.common.data.network.datasource

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.data.network.asApiResult
import com.eyther.lumbridge.core.data.network.safeApiCall
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.games.common.data.mapper.key
import com.eyther.lumbridge.games.common.data.network.mapper.toDomainOrNull
import com.eyther.lumbridge.games.common.data.network.model.request.GameScoreRequest
import com.eyther.lumbridge.games.common.data.network.model.response.GameScoreResponse
import com.eyther.lumbridge.games.common.domain.datasource.GameScoresDataSource
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.model.GameScoreDomain
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.flow.Flow

class CommonGameScoresDataSource(
    private val access: SupabaseAccess,
    private val householdId: String,
) : GameScoresDataSource {
    override fun stream(): Flow<AppResult<List<GameScoreDomain>>> =
        access
            .watch {
                access
                    .requireClient()
                    .from("game_scores")
                    .select(columns = Columns.list("user_id", "game", "best")) {
                        filter { eq("household_id", householdId) }
                    }
                    .decodeList<GameScoreResponse>()
                    .mapNotNull { it.toDomainOrNull() }
            }
            .asApiResult(retryTransientFailures = true)

    override suspend fun send(game: GameDomain, best: Int): AppResult<Unit> =
        safeApiCall {
            access.write { client ->
                client.postgrest.rpc(
                    function = "save_game_score",
                    parameters = GameScoreRequest(
                        householdId = householdId,
                        game = game.key,
                        best = best,
                    ),
                )
            }
            Unit
        }
}
