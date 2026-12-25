package com.eyther.lumbridge.games.hub.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoadingRows
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.GameScaffold
import com.eyther.lumbridge.games.hub.domain.model.GameHighScoresDomain
import com.eyther.lumbridge.games.hub.generated.resources.Res
import com.eyther.lumbridge.games.hub.generated.resources.high_scores
import com.eyther.lumbridge.games.hub.generated.resources.high_scores_text
import com.eyther.lumbridge.games.hub.presentation.components.HighScoreCard
import com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts.GamesOverviewHostViewModelContract
import org.jetbrains.compose.resources.stringResource

/** Who is best at what, at home. */
@Composable
fun HighScoresScreen(viewModel: GamesOverviewHostViewModelContract, onBack: () -> Unit) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    GameScaffold(
        title = stringResource(Res.string.high_scores),
        onBack = onBack,
        showsSoundControl = false,
    ) { padding ->
        PullToRefreshContentContainer(
            modifier = Modifier.padding(padding),
            isRefreshing = state.refreshing,
            onRefresh = viewModel::onRefresh,
        ) {
            InnerHighScoresScreen(
                highScores = state.highScores,
                waiting = state.loading || state.refreshing,
                error = state.loadError,
                onRetry = viewModel::onRefresh,
            )
        }
    }
}

@Composable
private fun InnerHighScoresScreen(
    highScores: List<GameHighScoresDomain>,
    waiting: Boolean,
    error: TextResource?,
    onRetry: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("high_scores"),
        contentPadding = PaddingValues(LoomSpacing.content),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
    ) {
        item(key = "description") {
            Text(
                text = stringResource(Res.string.high_scores_text),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (error != null) {
            item(key = "error") { RetryNotice(message = error, onRetry = onRetry) }
        }
        if (waiting) {
            item(key = "loading") { LoadingRows(rows = 6) }
        } else {
            items(items = highScores, key = { it.game.name }) { game ->
                HighScoreCard(highScores = game)
            }
        }
    }
}
