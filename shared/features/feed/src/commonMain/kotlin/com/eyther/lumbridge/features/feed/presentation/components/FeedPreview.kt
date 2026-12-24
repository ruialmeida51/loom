package com.eyther.lumbridge.features.feed.presentation.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoadingLine
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.extensions.shimmer
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.feed.presentation.model.ArticlePreviewUi
import kotlinx.collections.immutable.ImmutableList

// Leaves the start of the next card in sight on the narrowest phone.
private val PreviewWidth = 264.dp
private val PreviewPictureHeight = 124.dp
private const val PREVIEW_TITLE_LINES = 3

/**
 * A few stories side by side, to swipe through by hand. A single one takes the whole width.
 *
 * It pads its own ends, so give it the width of the screen.
 */
@Composable
fun FeedPreview(
    articles: ImmutableList<ArticlePreviewUi>,
    onOpen: (article: ArticlePreviewUi) -> Unit,
    modifier: Modifier = Modifier,
) {
    val alone = articles.size == 1
    // Few enough to lay out at once, which is what lets them all be as tall as the tallest.
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (alone) Modifier else Modifier.horizontalScroll(rememberScrollState()))
            .padding(horizontal = LoomSpacing.content)
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        articles.forEach { article ->
            key(article.id) {
                PreviewCard(
                    modifier = Modifier
                        .then(if (alone) Modifier.weight(1f) else Modifier.width(PreviewWidth))
                        .fillMaxHeight(),
                    article = article,
                    onOpen = { onOpen(article) },
                )
            }
        }
    }
}

@Composable
private fun PreviewCard(
    article: ArticlePreviewUi,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LoomCard(
        modifier = modifier.testTag("article_card_${article.id}"),
        onClick = onOpen,
        contentPadding = PaddingValues(),
        verticalArrangement = Arrangement.Top,
    ) {
        ArticlePicture(
            modifier = Modifier.fillMaxWidth().height(PreviewPictureHeight),
            path = article.imageUrl,
        )
        PreviewWords {
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = PREVIEW_TITLE_LINES,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = articleSourceText(article),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Holds a [FeedPreview]'s place while the news loads.
 *
 * @param alone there is only one story, across the whole width.
 */
@Composable
fun FeedPreviewLoading(modifier: Modifier = Modifier, alone: Boolean = false) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("loading_rows")
            .then(
                if (alone) {
                    Modifier
                } else {
                    Modifier.horizontalScroll(state = rememberScrollState(), enabled = false)
                },
            )
            .padding(horizontal = LoomSpacing.content),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        repeat(if (alone) 1 else LOADING_CARDS) {
            LoomCard(
                modifier = Modifier
                    .then(if (alone) Modifier.weight(1f) else Modifier.width(PreviewWidth))
                    .fillMaxHeight(),
                contentPadding = PaddingValues(),
                verticalArrangement = Arrangement.Top,
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(PreviewPictureHeight)
                        .shimmer(true, RectangleShape),
                )
                PreviewWords {
                    LoadingLine(widthFraction = .8f, style = MaterialTheme.typography.titleMedium)
                    LoadingLine(widthFraction = .5f, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

private const val LOADING_CARDS = 3

@Composable
private fun PreviewWords(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = LoomSpacing.medium),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) { content() }
}
