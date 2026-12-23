package com.eyther.lumbridge.features.home.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.SectionTitle
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.house_news
import com.eyther.lumbridge.features.home.generated.resources.house_see_all
import com.eyther.lumbridge.features.notes.presentation.components.HouseActivityRow
import com.eyther.lumbridge.features.notes.presentation.model.HouseActivityUi
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

/** The last few things people did at home, and the way to the rest. */
@Composable
internal fun HouseNews(
    news: ImmutableList<HouseActivityUi>,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        SectionTitle(
            title = stringResource(Res.string.house_news),
            action = stringResource(Res.string.house_see_all),
            onAction = onSeeAll,
        )
        GroupedSurface {
            news.forEachIndexed { index, item ->
                if (index > 0) LoomDivider()
                HouseActivityRow(item = item)
            }
        }
    }
}
