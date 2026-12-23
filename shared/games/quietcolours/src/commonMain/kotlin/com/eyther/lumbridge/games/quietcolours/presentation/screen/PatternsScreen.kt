package com.eyther.lumbridge.games.quietcolours.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoadingCard
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.GameScaffold
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain
import com.eyther.lumbridge.games.quietcolours.generated.resources.Res
import com.eyther.lumbridge.games.quietcolours.generated.resources.patterns
import com.eyther.lumbridge.games.quietcolours.generated.resources.patterns_back
import com.eyther.lumbridge.games.quietcolours.generated.resources.patterns_intro
import com.eyther.lumbridge.games.quietcolours.generated.resources.patterns_more
import com.eyther.lumbridge.games.quietcolours.presentation.components.PictureCard
import com.eyther.lumbridge.games.quietcolours.presentation.mapper.getString
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.PatternsScreenViewModelContract
import org.jetbrains.compose.resources.stringResource

@Composable
fun PatternsScreen(
    viewModel: PatternsScreenViewModelContract,
    onBack: () -> Unit,
    onPicture: (pictureId: String) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    InnerPatternsScreen(
        paintings = state.paintings,
        canGoBack = state.canGoBack,
        onBack = onBack,
        onPicture = onPicture,
        onNextPage = viewModel::onNextPage,
        onPreviousPage = viewModel::onPreviousPage,
    )
}

@Composable
private fun InnerPatternsScreen(
    paintings: List<PaintingDomain>,
    canGoBack: Boolean,
    onBack: () -> Unit,
    onPicture: (pictureId: String) -> Unit,
    onNextPage: () -> Unit,
    onPreviousPage: () -> Unit,
) {
    GameScaffold(title = stringResource(Res.string.patterns), onBack = onBack) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            LazyVerticalGrid(
                modifier = Modifier.weight(1f).testTag("quiet_colours_patterns"),
                columns = GridCells.Adaptive(minSize = 150.dp),
                contentPadding = PaddingValues(LoomSpacing.content),
                horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
                verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
            ) {
                item(key = "intro", span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = stringResource(Res.string.patterns_intro),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (paintings.isEmpty()) {
                    items(count = PatternsScreenViewModelContract.PAGE_SIZE) { LoadingCard() }
                }
                items(items = paintings, key = { it.picture.id }) { painting ->
                    PictureCard(
                        painting = painting,
                        title = painting.picture.title.getString(),
                        onClick = { onPicture(painting.picture.id) },
                    )
                }
            }
            Row(
                modifier = Modifier.navigationBarsPadding().padding(LoomSpacing.content),
                horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            ) {
                if (canGoBack) {
                    LoomSecondaryButton(
                        modifier = Modifier.weight(1f),
                        text = stringResource(Res.string.patterns_back),
                        onClick = onPreviousPage,
                    )
                }
                LoomButton(
                    modifier = Modifier.weight(1f).testTag("more_patterns"),
                    text = stringResource(Res.string.patterns_more),
                    onClick = onNextPage,
                )
            }
        }
    }
}
