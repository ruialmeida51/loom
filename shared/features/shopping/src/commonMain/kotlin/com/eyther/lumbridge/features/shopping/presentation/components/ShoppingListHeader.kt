package com.eyther.lumbridge.features.shopping.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.components.layout.RootHeading
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.basket_progress
import com.eyther.lumbridge.features.shopping.generated.resources.favorites_title
import com.eyther.lumbridge.features.shopping.generated.resources.share_list
import com.eyther.lumbridge.features.shopping.generated.resources.shopping_title
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

private val ProgressHeight = 8.dp

/** The screen's title and actions, the lists to pick from, and how much is in the basket. */
@Composable
internal fun ShoppingListHeader(
    lists: ImmutableList<ShoppingListDomain>,
    selectedListId: String,
    loading: Boolean,
    actionsEnabled: Boolean,
    basketCount: Int,
    totalCount: Int,
    onSelect: (listId: String) -> Unit,
    onManage: () -> Unit,
    onCreate: () -> Unit,
    onFavorites: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RootHeading(
                modifier = Modifier.weight(1f),
                title = stringResource(Res.string.shopping_title),
            )
            IconButton(
                modifier = Modifier.testTag("shopping_favorites"),
                onClick = onFavorites,
                enabled = actionsEnabled,
            ) {
                LabelledIcon(glyph = Glyph.STAR, label = stringResource(Res.string.favorites_title))
            }
            IconButton(
                modifier = Modifier.testTag("shopping_share"),
                onClick = onShare,
                enabled = actionsEnabled,
            ) {
                LabelledIcon(glyph = Glyph.SHARE, label = stringResource(Res.string.share_list))
            }
        }
        ShoppingListChips(
            lists = lists,
            selectedListId = selectedListId,
            onSelect = onSelect,
            onManage = onManage,
            onCreate = onCreate,
        )
        if (!loading && totalCount > 0)
            BasketProgress(
                modifier = Modifier.padding(top = LoomSpacing.small),
                basketCount = basketCount,
                totalCount = totalCount,
            )
    }
}

@Composable
private fun LabelledIcon(glyph: Glyph, label: String) {
    LoomIcon(
        modifier = Modifier.semantics { contentDescription = label },
        glyph = glyph,
        decorative = true,
    )
}

@Composable
private fun BasketProgress(
    basketCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier,
) {
    val progress by animateFloatAsState(targetValue = basketCount.toFloat() / totalCount)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        Text(
            modifier = Modifier.testTag("basket_progress"),
            text = stringResource(Res.string.basket_progress, basketCount, totalCount),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        // The line above already says it.
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth().height(ProgressHeight).clearAndSetSemantics {},
            progress = { progress },
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
    }
}
