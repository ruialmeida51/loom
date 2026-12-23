package com.eyther.lumbridge.features.feed.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoadingLine
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.feed.presentation.model.ArticlePreviewUi

private val RowPictureWidth = 104.dp
private val RowMinimumHeight = 80.dp

/** One story as a short row, for a glance at the news outside the reader. */
@Composable
fun ArticleRow(article: ArticlePreviewUi, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    LoomCard(
        modifier = modifier.testTag("article_card_${article.id}"),
        onClick = onOpen,
        contentPadding = PaddingValues(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // The words set the height; a tall picture is cropped to it instead of stretching it.
            Box(Modifier.width(RowPictureWidth).fillMaxHeight()) {
                ArticlePicture(modifier = Modifier.matchParentSize(), path = article.imageUrl)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = RowMinimumHeight)
                    .padding(end = LoomSpacing.content, top = 10.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(
                    space = 2.dp,
                    alignment = Alignment.CenterVertically,
                ),
            ) {
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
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
}

/** Holds an [ArticleRow]'s place while the news loads. */
@Composable
fun ArticleRowLoading(modifier: Modifier = Modifier) {
    LoomCard(modifier = modifier.testTag("loading_rows")) {
        LoadingLine(widthFraction = .8f, style = MaterialTheme.typography.titleMedium)
        LoadingLine(widthFraction = .4f, style = MaterialTheme.typography.bodySmall)
    }
}
