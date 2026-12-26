package com.eyther.lumbridge.features.shopping.presentation.components.bottomsheet

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.components.reorder.ReorderHandle
import com.eyther.lumbridge.core.presentation.components.reorder.rememberReorderState
import com.eyther.lumbridge.core.presentation.components.reorder.reorderItem
import com.eyther.lumbridge.core.presentation.components.reorder.reorderScroll
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.all_bought_title
import com.eyther.lumbridge.features.shopping.generated.resources.list_archived
import com.eyther.lumbridge.features.shopping.generated.resources.list_delete
import com.eyther.lumbridge.features.shopping.generated.resources.list_edit
import com.eyther.lumbridge.features.shopping.generated.resources.lists_order_note
import com.eyther.lumbridge.features.shopping.generated.resources.to_buy
import com.eyther.lumbridge.features.shopping.generated.resources.ui_archive
import com.eyther.lumbridge.features.shopping.generated.resources.ui_new_list
import com.eyther.lumbridge.features.shopping.generated.resources.ui_restore
import com.eyther.lumbridge.features.shopping.generated.resources.ui_shopping_lists
import com.eyther.lumbridge.features.shopping.presentation.mapper.toGlyph
import com.eyther.lumbridge.features.shopping.presentation.mapper.toTone
import com.eyther.lumbridge.features.shopping.presentation.model.ShoppingManagedListUi
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ShoppingListsBottomSheet(
    lists: ImmutableList<ShoppingManagedListUi>,
    canArchive: Boolean,
    onSelect: (listId: String) -> Unit,
    busy: Boolean,
    formError: TextResource?,
    onListForm: (list: ShoppingListDomain?) -> Unit,
    onArchive: (list: ShoppingListDomain) -> Unit,
    onDelete: (list: ShoppingListDomain) -> Unit,
    onReorder: (listIds: List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    val movableIds = remember(lists) {
        lists.filterNot { it.list.archived }.map { it.list.id }
    }
    val canReorder = movableIds.size > 1
    val reorder = rememberReorderState(
        ids = movableIds,
        orientation = Orientation.Vertical,
        onReorder = onReorder,
    )
    FormBottomSheet(
        title = stringResource(Res.string.ui_shopping_lists),
        onAction = { onListForm(null) },
        actionLabel = stringResource(Res.string.ui_new_list),
        busy = busy,
        subtitle = if (canReorder) stringResource(Res.string.lists_order_note) else null,
        scrolling = Modifier.reorderScroll(reorder),
    ) {
        GroupedSurface {
            reorder.arrange(items = lists, id = { it.list.id }).forEachIndexed { index, managed ->
                val list = managed.list
                key(list.id) {
                    if (index > 0)
                        LoomDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .reorderItem(
                                state = reorder,
                                id = list.id,
                                shape = MaterialTheme.shapes.medium,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (canReorder && !list.archived)
                            ReorderHandle(
                                modifier = Modifier.testTag("reorder_list_${list.name}"),
                                state = reorder,
                                id = list.id,
                                name = list.name,
                                enabled = !busy,
                            )
                        NavigationRow(
                            modifier = Modifier.weight(1f).testTag("list_${list.name}").semantics {
                                selected = managed.selected
                            },
                            title = list.name,
                            glyph = list.icon.toGlyph(),
                            glyphTone = list.icon.toTone(),
                            trailingContent = {
                                if (managed.selected)
                                    LoomIcon(
                                        modifier = Modifier.size(20.dp),
                                        glyph = Glyph.CHECK,
                                        tint = MaterialTheme.colorScheme.primary,
                                        decorative = true,
                                    )
                            },
                            description = if (list.archived) {
                                stringResource(Res.string.list_archived)
                            } else {
                                toBuyText(managed.toBuyCount)
                            },
                            onClick = { onSelect(list.id) },
                            enabled = !busy && !list.archived,
                        )
                        ActionMenu(
                            modifier = Modifier.testTag("list_actions_${list.name}"),
                            items = listOf(
                                ActionMenuItem(
                                    text = TextResource.Resource(Res.string.list_edit),
                                    onClick = { onListForm(list) },
                                    enabled = !busy,
                                ),
                                ActionMenuItem(
                                    text = TextResource.Resource(
                                        if (list.archived) Res.string.ui_restore
                                        else Res.string.ui_archive,
                                    ),
                                    onClick = { onArchive(list) },
                                    enabled = !busy && (list.archived || canArchive),
                                ),
                                ActionMenuItem(
                                    text = TextResource.Resource(Res.string.list_delete),
                                    onClick = { onDelete(list) },
                                    enabled = !busy,
                                    destructive = true,
                                ),
                            ),
                        )
                    }
                }
            }
        }
        formError?.let { message ->
            ErrorNotice(message = message, onDismiss = onDismiss)
        }
    }
}

@Composable
private fun toBuyText(count: Int): String =
    if (count == 0) stringResource(Res.string.all_bought_title)
    else pluralStringResource(Res.plurals.to_buy, count, count)
