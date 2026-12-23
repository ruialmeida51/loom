package com.eyther.lumbridge.games.common.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.games.common.domain.datasource.GameScoresDataSource
import com.eyther.lumbridge.games.common.domain.datasource.OwnBestsDataSource
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

// A game may set one best after another. Only the one it rests at is worth sending.
private val Rest = 3.seconds
private val TriesAgainAfter = 1.minutes

/** Tells the home about every new best for as long as it runs, and tries again without signal. */
class SendBestsUseCase(
    private val ownBestsDataSource: OwnBestsDataSource,
    private val gameScoresDataSource: GameScoresDataSource,
) {
    suspend operator fun invoke() = ownBestsDataSource.streamUnsent().collectLatest { unsent ->
        delay(Rest)
        // What was sent leaves the stream, which starts this again with whatever is left.
        while (unsent.isNotEmpty()) {
            val sent = unsent.filter { (game, best) ->
                gameScoresDataSource.send(game = game, best = best) is AppResult.Success
            }
            // All at once, because the stream starting again would cut off the rest.
            if (sent.isNotEmpty()) ownBestsDataSource.markSent(sent)
            delay(TriesAgainAfter)
        }
    }
}
