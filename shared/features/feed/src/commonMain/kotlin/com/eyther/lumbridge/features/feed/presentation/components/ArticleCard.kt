package com.eyther.lumbridge.features.feed.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.components.picture.RemotePicture
import com.eyther.lumbridge.core.presentation.resources.calendarShortDateText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.feed.generated.resources.Res
import com.eyther.lumbridge.features.feed.generated.resources.article_day
import com.eyther.lumbridge.features.feed.generated.resources.article_today
import com.eyther.lumbridge.features.feed.generated.resources.article_yesterday
import com.eyther.lumbridge.features.feed.presentation.model.ArticlePreviewUi
import kotlinx.datetime.daysUntil
import org.jetbrains.compose.resources.stringResource

private const val ArticlePictureRatio = 2.4f
private val ArticleTitleSize = 18.sp
private val ArticleSummarySize = 15.sp
private const val ARTICLE_TITLE_LINES = 3

/** One article as a single tap target; only stories with a picture show one. */
@Composable
fun ArticleCard(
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
        if (article.imageUrl != null)
            ArticlePicture(
                modifier = Modifier.fillMaxWidth().aspectRatio(ArticlePictureRatio),
                path = article.imageUrl,
            )
        Column(
            modifier = Modifier
                .padding(horizontal = LoomSpacing.content)
                .padding(top = LoomSpacing.medium, bottom = LoomSpacing.content),
        ) {
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleLarge,
                fontSize = ArticleTitleSize,
                maxLines = ARTICLE_TITLE_LINES,
                overflow = TextOverflow.Ellipsis,
            )
            if (article.summary.isNotBlank())
                Text(
                    text = article.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = ArticleSummarySize,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            Text(
                modifier = Modifier.padding(top = LoomSpacing.extraSmall),
                text = articleSourceText(article),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Where a story is from and how old it is, such as "Around the table, today". */
@Composable
internal fun articleSourceText(article: ArticlePreviewUi): String {
    val day = article.publishedOn
    return when (day.daysUntil(article.today)) {
        0 -> stringResource(Res.string.article_today, article.source)
        1 -> stringResource(Res.string.article_yesterday, article.source)
        else ->
            stringResource(
                Res.string.article_day,
                article.source,
                calendarShortDateText(date = day, currentYear = article.today.year),
            )
    }
}

/** The publisher's picture, or a soft tile while it loads and when there is none. */
@Composable
internal fun ArticlePicture(path: String?, modifier: Modifier) {
    RemotePicture(
        modifier = modifier.testTag(
            if (path == null) "article_picture_none" else "article_picture",
        ),
        path = path,
        shape = RectangleShape,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .then(
                    if (path == null) Modifier else Modifier.testTag("article_picture_loading"),
                ),
            contentAlignment = Alignment.Center,
        ) {
            LoomIcon(
                glyph = Glyph.FEED,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                decorative = true,
            )
        }
    }
}
