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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.AddPill
import com.eyther.lumbridge.core.presentation.components.PillChip
import com.eyther.lumbridge.core.presentation.components.bleedHorizontally
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.ui_new_list
import com.eyther.lumbridge.features.shopping.generated.resources.ui_shopping_lists
import com.eyther.lumbridge.features.shopping.presentation.mapper.toGlyph
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

/**
 * One pill per active list, scrolling edge to edge. Tapping another list switches to it; tapping
 * the current one opens the lists manager (rename, icon, archive), which its caret signals.
 * "+ New list" ends the row.
 */
@Composable
internal fun ShoppingListChips(
    lists: ImmutableList<ShoppingListDomain>,
    selectedListId: String,
    onSelect: (listId: String) -> Unit,
    onManage: () -> Unit,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val manage = stringResource(Res.string.ui_shopping_lists)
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
            val selected = list.id == selectedListId
            PillChip(
                modifier = if (selected) {
                    Modifier.testTag("manage_lists").semantics {
                        contentDescription = "${list.name}, $manage"
                    }
                } else {
                    Modifier.testTag("list_chip_${list.name}")
                },
                text = list.name,
                selected = selected,
                leadingGlyph = list.icon.toGlyph(),
                trailingGlyph = if (selected) Glyph.CHEVRON_DOWN else null,
                onClick = { if (selected) onManage() else onSelect(list.id) },
            )
        }
        AddPill(
            modifier = Modifier.testTag("shopping_new_list"),
            label = stringResource(Res.string.ui_new_list),
            onClick = onCreate,
        )
    }
}
