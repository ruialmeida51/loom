package com.eyther.lumbridge.features.shopping.presentation.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.AddPill
import com.eyther.lumbridge.core.presentation.components.PillChip
import com.eyther.lumbridge.core.presentation.components.bleedHorizontally
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.list_new_short
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

/** One pill per active list, scrolling edge to edge. "+ New" ends the row. */
@Composable
internal fun ShoppingListChips(
    lists: ImmutableList<ShoppingListDomain>,
    selectedListId: String,
    onSelect: (listId: String) -> Unit,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .bleedHorizontally(LoomSpacing.content)
            .horizontalScroll(rememberScrollState())
            .padding(
                start = LoomSpacing.content,
                end = LoomSpacing.content,
                top = 6.dp,
                bottom = 4.dp,
            )
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        lists.forEach { list ->
            PillChip(
                modifier = Modifier.testTag("list_chip_${list.name}"),
                text = list.name,
                selected = list.id == selectedListId,
                onClick = { onSelect(list.id) },
            )
        }
        AddPill(
            modifier = Modifier.testTag("shopping_new_list"),
            label = stringResource(Res.string.list_new_short),
            onClick = onCreate,
        )
    }
}
