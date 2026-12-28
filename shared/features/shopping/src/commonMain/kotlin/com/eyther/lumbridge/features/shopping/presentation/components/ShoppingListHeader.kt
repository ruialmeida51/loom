package com.eyther.lumbridge.features.shopping.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.components.layout.RootHeading
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.favorites_title
import com.eyther.lumbridge.features.shopping.generated.resources.list_delete
import com.eyther.lumbridge.features.shopping.generated.resources.list_edit
import com.eyther.lumbridge.features.shopping.generated.resources.scan_receipt
import com.eyther.lumbridge.features.shopping.generated.resources.share_list
import com.eyther.lumbridge.features.shopping.generated.resources.shopping_title
import com.eyther.lumbridge.features.shopping.generated.resources.ui_archive
import com.eyther.lumbridge.features.shopping.generated.resources.ui_restore
import com.eyther.lumbridge.features.shopping.generated.resources.ui_shopping_lists
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

/**
 * The screen's title and actions, and the lists to pick from.
 *
 * @param managedList The list on show, which the menu acts on. It may be archived.
 */
@Composable
internal fun ShoppingListHeader(
    lists: ImmutableList<ShoppingListDomain>,
    selectedListId: String,
    actionsEnabled: Boolean,
    managedList: ShoppingListDomain?,
    canManage: Boolean,
    canToggleArchive: Boolean,
    onSelect: (listId: String) -> Unit,
    onReorder: (listIds: List<String>) -> Unit,
    onManage: () -> Unit,
    onCreate: () -> Unit,
    onFavorites: () -> Unit,
    onScanReceipt: () -> Unit,
    onShare: () -> Unit,
    onEdit: (list: ShoppingListDomain) -> Unit,
    onArchive: (list: ShoppingListDomain) -> Unit,
    onDelete: (list: ShoppingListDomain) -> Unit,
    accountAction: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        RootHeading(title = stringResource(Res.string.shopping_title)) {
            HeadingAction(
                modifier = Modifier.testTag("shopping_favorites"),
                glyph = Glyph.STAR,
                label = stringResource(Res.string.favorites_title),
                onClick = onFavorites,
                enabled = actionsEnabled,
            )
            ActionMenu(
                modifier = Modifier.testTag("shopping_actions"),
                heading = true,
                items = listOfNotNull(
                    ActionMenuItem(
                        text = TextResource.Resource(Res.string.scan_receipt),
                        onClick = onScanReceipt,
                    ),
                    managedList?.let {
                        ActionMenuItem(
                            text = TextResource.Resource(Res.string.list_edit),
                            onClick = { onEdit(it) },
                            enabled = canManage,
                        )
                    },
                    ActionMenuItem(
                        text = TextResource.Resource(Res.string.share_list),
                        onClick = onShare,
                        enabled = actionsEnabled,
                    ),
                    managedList?.let {
                        ActionMenuItem(
                            text = TextResource.Resource(
                                if (it.archived) Res.string.ui_restore else Res.string.ui_archive,
                            ),
                            onClick = { onArchive(it) },
                            enabled = canManage && canToggleArchive,
                        )
                    },
                    ActionMenuItem(
                        text = TextResource.Resource(Res.string.ui_shopping_lists),
                        onClick = onManage,
                    ),
                    managedList?.let {
                        ActionMenuItem(
                            text = TextResource.Resource(Res.string.list_delete),
                            onClick = { onDelete(it) },
                            enabled = canManage,
                            destructive = true,
                        )
                    },
                ),
            )
            accountAction()
        }
        ShoppingListChips(
            lists = lists,
            selectedListId = selectedListId,
            onSelect = onSelect,
            onReorder = onReorder,
            onCreate = onCreate,
        )
    }
}
