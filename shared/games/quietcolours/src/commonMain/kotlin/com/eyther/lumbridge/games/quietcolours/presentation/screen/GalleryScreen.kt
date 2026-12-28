package com.eyther.lumbridge.games.quietcolours.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.components.LoadingCard
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.GameScaffold
import com.eyther.lumbridge.games.quietcolours.domain.model.GalleryDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain
import com.eyther.lumbridge.games.quietcolours.generated.resources.Res
import com.eyther.lumbridge.games.quietcolours.generated.resources.gallery_big
import com.eyther.lumbridge.games.quietcolours.generated.resources.gallery_big_description
import com.eyther.lumbridge.games.quietcolours.generated.resources.gallery_carry_on
import com.eyther.lumbridge.games.quietcolours.generated.resources.gallery_finished
import com.eyther.lumbridge.games.quietcolours.generated.resources.gallery_hardest
import com.eyther.lumbridge.games.quietcolours.generated.resources.gallery_hardest_description
import com.eyther.lumbridge.games.quietcolours.generated.resources.gallery_left_off
import com.eyther.lumbridge.games.quietcolours.generated.resources.gallery_look
import com.eyther.lumbridge.games.quietcolours.generated.resources.gallery_pictures
import com.eyther.lumbridge.games.quietcolours.generated.resources.gallery_start
import com.eyther.lumbridge.games.quietcolours.generated.resources.gallery_start_here
import com.eyther.lumbridge.games.quietcolours.generated.resources.games_quiet_colours
import com.eyther.lumbridge.games.quietcolours.generated.resources.patterns
import com.eyther.lumbridge.games.quietcolours.generated.resources.patterns_description
import com.eyther.lumbridge.games.quietcolours.presentation.components.PictureCard
import com.eyther.lumbridge.games.quietcolours.presentation.components.PictureThumbnail
import com.eyther.lumbridge.games.quietcolours.presentation.mapper.getString
import com.eyther.lumbridge.games.quietcolours.presentation.mapper.progressText
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.GalleryScreenViewModelContract
import org.jetbrains.compose.resources.stringResource

private val CurrentHeight = 260.dp
private val SampleHeight = 116.dp

@Composable
fun GalleryScreen(
    viewModel: GalleryScreenViewModelContract,
    onBack: () -> Unit,
    onPicture: (pictureId: String) -> Unit,
    onPatterns: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    InnerGalleryScreen(
        gallery = state.gallery,
        sample = state.sample,
        onBack = onBack,
        onPicture = onPicture,
        onPatterns = onPatterns,
    )
}

@Composable
private fun InnerGalleryScreen(
    gallery: GalleryDomain?,
    sample: PaintingDomain?,
    onBack: () -> Unit,
    onPicture: (pictureId: String) -> Unit,
    onPatterns: () -> Unit,
) {
    GameScaffold(
        title = stringResource(Res.string.games_quiet_colours),
        onBack = onBack,
        actions = { gallery?.let { FinishedCount(it) } },
    ) { padding ->
        if (gallery == null) {
            Column(Modifier.padding(padding).padding(LoomSpacing.content)) { LoadingCard() }
            return@GameScaffold
        }
        LazyVerticalGrid(
            modifier = Modifier.fillMaxSize().padding(padding).testTag("quiet_colours_gallery"),
            columns = GridCells.Adaptive(minSize = 150.dp),
            contentPadding = PaddingValues(LoomSpacing.content),
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
        ) {
            item(key = "current", span = { GridItemSpan(maxLineSpan) }) {
                CurrentCard(painting = gallery.current, onPicture = onPicture)
            }
            item(key = "big", span = { GridItemSpan(maxLineSpan) }) {
                HeadingWithText(
                    heading = stringResource(Res.string.gallery_big),
                    text = stringResource(Res.string.gallery_big_description),
                )
            }
            pictures(paintings = gallery.big, onPicture = onPicture)
            item(key = "hardest", span = { GridItemSpan(maxLineSpan) }) {
                HeadingWithText(
                    heading = stringResource(Res.string.gallery_hardest),
                    text = stringResource(Res.string.gallery_hardest_description),
                )
            }
            pictures(paintings = gallery.hardest, onPicture = onPicture)
            item(key = "small", span = { GridItemSpan(maxLineSpan) }) {
                GroupHeading(stringResource(Res.string.gallery_pictures))
            }
            pictures(paintings = gallery.small, onPicture = onPicture)
            item(key = "patterns", span = { GridItemSpan(maxLineSpan) }) {
                PatternsCard(sample = sample, onPatterns = onPatterns)
            }
        }
    }
}

private fun LazyGridScope.pictures(
    paintings: List<PaintingDomain>,
    onPicture: (pictureId: String) -> Unit,
) {
    items(items = paintings, key = { it.picture.id }) { painting ->
        PictureCard(
            painting = painting,
            title = painting.picture.title.getString(),
            onClick = { onPicture(painting.picture.id) },
        )
    }
}

@Composable
private fun HeadingWithText(heading: String, text: String) {
    Column {
        GroupHeading(heading)
        Text(
            modifier = Modifier.padding(horizontal = LoomSpacing.extraSmall),
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FinishedCount(gallery: GalleryDomain) {
    Text(
        modifier = Modifier.padding(end = LoomSpacing.small),
        text = stringResource(
            Res.string.gallery_finished,
            gallery.finishedCount,
            gallery.pictureCount,
        ),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun CurrentCard(painting: PaintingDomain, onPicture: (pictureId: String) -> Unit) {
    val open = { onPicture(painting.picture.id) }
    val started = painting.painted.isNotEmpty()
    LoomCard(onClick = open, contentPadding = PaddingValues()) {
        PictureThumbnail(
            modifier = Modifier.fillMaxWidth().height(CurrentHeight),
            painting = painting,
        )
        Row(
            modifier = Modifier.padding(
                start = LoomSpacing.content,
                end = LoomSpacing.content,
                bottom = LoomSpacing.content,
            ),
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        if (started) Res.string.gallery_left_off
                        else Res.string.gallery_start_here,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = painting.picture.title.getString(),
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = painting.progressText(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LoomButton(
                modifier = Modifier.testTag("open_current_picture"),
                text = stringResource(
                    when {
                        painting.finished -> Res.string.gallery_look
                        started -> Res.string.gallery_carry_on
                        else -> Res.string.gallery_start
                    },
                ),
                onClick = open,
            )
        }
    }
}

@Composable
private fun PatternsCard(sample: PaintingDomain?, onPatterns: () -> Unit) {
    LoomCard(
        modifier = Modifier.testTag("open_patterns"),
        onClick = onPatterns,
        contentPadding = PaddingValues(),
    ) {
        if (sample != null) {
            PictureThumbnail(
                modifier = Modifier.fillMaxWidth().height(SampleHeight),
                painting = sample,
            )
        }
        Row(
            modifier = Modifier.padding(
                start = LoomSpacing.content,
                end = LoomSpacing.content,
                bottom = LoomSpacing.content,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.patterns),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(Res.string.patterns_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LoomIcon(glyph = Glyph.CHEVRON_RIGHT, decorative = true)
        }
    }
}
