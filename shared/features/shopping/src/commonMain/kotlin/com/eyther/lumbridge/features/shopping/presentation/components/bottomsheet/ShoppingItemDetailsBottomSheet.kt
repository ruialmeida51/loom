package com.eyther.lumbridge.features.shopping.presentation.components.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.group_nest
import com.eyther.lumbridge.features.shopping.generated.resources.group_unnest
import com.eyther.lumbridge.features.shopping.generated.resources.item_delete_confirm
import com.eyther.lumbridge.features.shopping.generated.resources.item_edit_title
import com.eyther.lumbridge.features.shopping.generated.resources.ui_favorite_add
import com.eyther.lumbridge.features.shopping.generated.resources.ui_favorite_remove
import com.eyther.lumbridge.features.shopping.generated.resources.ui_item_name
import com.eyther.lumbridge.features.shopping.generated.resources.ui_item_options
import com.eyther.lumbridge.features.shopping.generated.resources.ui_move_to_list
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * An item already on the list. The menu also saves what was typed here.
 *
 * @param item The item with what was typed so far.
 */
@Composable
fun ShoppingItemDetailsBottomSheet(
    item: ShoppingItemDomain,
    name: String,
    quantity: String,
    category: String,
    busy: Boolean,
    error: TextResource?,
    canMove: Boolean,
    canNest: Boolean,
    onName: (name: String) -> Unit,
    onQuantity: (quantity: String) -> Unit,
    onCategory: (category: String) -> Unit,
    onFavorite: (item: ShoppingItemDomain) -> Unit,
    onMove: (item: ShoppingItemDomain) -> Unit,
    onNest: (item: ShoppingItemDomain) -> Unit,
    onUnnest: (item: ShoppingItemDomain) -> Unit,
    onDelete: (item: ShoppingItemDomain) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    onDismissError: () -> Unit,
) {
    FormBottomSheet(
        title = stringResource(Res.string.item_edit_title),
        onAction = onSave,
        onDismiss = onClose,
        actionEnabled = name.isNotBlank(),
        busy = busy,
        actionModifier = Modifier.testTag("save_shopping_item"),
        menu = {
            ItemActions(
                item = item,
                enabled = !busy,
                canMove = canMove,
                canNest = canNest,
                onFavorite = onFavorite,
                onMove = onMove,
                onNest = onNest,
                onUnnest = onUnnest,
                onDelete = onDelete,
            )
        },
    ) {
        LabelledTextField(
            modifier = Modifier.testTag("shopping_item_name"),
            value = name,
            onValueChange = onName,
            label = stringResource(Res.string.ui_item_name),
            enabled = !busy,
        )
        ShoppingItemDetailFields(
            quantity = quantity,
            category = category,
            enabled = !busy,
            onQuantity = onQuantity,
            onCategory = onCategory,
        )
        error?.let { ErrorNotice(message = it, onDismiss = onDismissError) }
    }
}

@Composable
private fun ItemActions(
    item: ShoppingItemDomain,
    enabled: Boolean,
    canMove: Boolean,
    canNest: Boolean,
    onFavorite: (item: ShoppingItemDomain) -> Unit,
    onMove: (item: ShoppingItemDomain) -> Unit,
    onNest: (item: ShoppingItemDomain) -> Unit,
    onUnnest: (item: ShoppingItemDomain) -> Unit,
    onDelete: (item: ShoppingItemDomain) -> Unit,
) {
    fun action(
        text: StringResource,
        destructive: Boolean = false,
        onChosen: (item: ShoppingItemDomain) -> Unit,
    ): ActionMenuItem =
        ActionMenuItem(
            text = TextResource.Resource(text),
            onClick = { onChosen(item) },
            enabled = enabled,
            destructive = destructive,
        )
    ActionMenu(
        modifier = Modifier.testTag("item_actions"),
        heading = true,
        contentDescription = stringResource(Res.string.ui_item_options, item.displayName()),
        items = buildList {
            add(
                action(
                    text = if (item.favorite) {
                        Res.string.ui_favorite_remove
                    } else {
                        Res.string.ui_favorite_add
                    },
                    onChosen = onFavorite,
                ),
            )
            if (canMove) add(action(text = Res.string.ui_move_to_list, onChosen = onMove))
            if (canNest) add(action(text = Res.string.group_nest, onChosen = onNest))
            if (item.parentId != null)
                add(action(text = Res.string.group_unnest, onChosen = onUnnest))
            add(
                action(
                    text = Res.string.item_delete_confirm,
                    destructive = true,
                    onChosen = onDelete,
                ),
            )
        },
    )
}
