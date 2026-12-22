package com.eyther.lumbridge.features.shopping.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.CheckCircle
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenuState
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.components.menu.rememberActionMenuState
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.ui_favorite_add
import com.eyther.lumbridge.features.shopping.generated.resources.ui_favorite_remove
import com.eyther.lumbridge.features.shopping.generated.resources.ui_item_options
import com.eyther.lumbridge.features.shopping.generated.resources.ui_move_to_list
import com.eyther.lumbridge.features.shopping.generated.resources.ui_remove
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource

// Tall enough to grab the handle comfortably.
internal val ShoppingRowHeight = 56.dp
private val QuantityMaximumWidth = 120.dp

/**
 * A checklist row. Tapping the name edits it in place, which is also when its add button and
 * overflow menu appear. [handle] fills the space before the checkbox.
 */
@Composable
fun ShoppingItemRow(
    item: ShoppingItemDomain,
    busy: Boolean,
    canMove: Boolean,
    onToggle: (item: ShoppingItemDomain) -> Unit,
    onStartEditing: (item: ShoppingItemDomain) -> Unit,
    onRemove: (item: ShoppingItemDomain) -> Unit,
    onFavorite: (item: ShoppingItemDomain) -> Unit,
    onMove: (item: ShoppingItemDomain) -> Unit,
    editing: Boolean,
    editingName: String,
    onEditingName: (name: String) -> Unit,
    onEditingNext: () -> Unit,
    onEditingFinished: (itemId: String) -> Unit,
    onEditingDeleteEmpty: () -> Unit,
    indented: Boolean,
    canNest: Boolean,
    canUnnest: Boolean,
    onNest: (item: ShoppingItemDomain) -> Unit,
    onUnnest: (item: ShoppingItemDomain) -> Unit,
    onAddBelow: (item: ShoppingItemDomain) -> Unit = {},
    handle: @Composable () -> Unit = { Spacer(Modifier.width(ShoppingHandleWidth)) },
) {
    val menu = rememberActionMenuState()
    // The menu acts on the saved item, so a rename in progress is saved before it opens.
    LaunchedEffect(menu.expanded) { if (menu.expanded && editing) onEditingFinished(item.id) }
    ShoppingGroupingGesture(
        id = item.id,
        indented = indented,
        canNest = canNest,
        canUnnest = canUnnest,
        enabled = !busy && !editing,
        onNest = { onNest(item) },
        onUnnest = { onUnnest(item) },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            handle()
            CheckCircle(
                modifier = Modifier.testTag("check_${item.name}").semantics {
                    contentDescription = item.displayName()
                },
                checked = item.checked,
                onCheckedChange = { onToggle(item) },
                enabled = !busy,
            )
            if (editing)
                ShoppingLineInput(
                    modifier = Modifier.weight(1f).testTag("edit_input_${item.name}"),
                    value = editingName,
                    onValue = onEditingName,
                    onNext = onEditingNext,
                    onFocusLost = { onEditingFinished(item.id) },
                    onDeleteEmpty = onEditingDeleteEmpty,
                    textDecoration = if (item.checked) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    },
                )
            else
                RestingItem(
                    modifier = Modifier.weight(1f).testTag("edit_${item.name}"),
                    item = item,
                    enabled = !busy,
                    onClick = { onStartEditing(item) },
                )
            if (editing && !item.checked)
                ShoppingAddButton(
                    modifier = Modifier.testTag("add_below_${item.name}"),
                    onClick = { onAddBelow(item) },
                )
            // An open menu outlives the edit it started from.
            if (editing || menu.expanded)
                ItemMenu(
                    item = item,
                    busy = busy,
                    canMove = canMove,
                    state = menu,
                    onFavorite = onFavorite,
                    onMove = onMove,
                    onRemove = onRemove,
                )
        }
    }
}

@Composable
private fun RestingItem(
    item: ShoppingItemDomain,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .heightIn(min = ShoppingRowHeight)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(end = LoomSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        Box(Modifier.weight(1f)) {
            ShoppingItemName(
                parts = remember(item.name) { item.nameParts().toImmutableList() },
                checked = item.checked,
            )
        }
        if (item.quantity.isNotBlank())
            Text(
                modifier = Modifier.widthIn(max = QuantityMaximumWidth),
                text = item.quantity,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        if (item.favorite)
            LoomIcon(
                modifier = Modifier.size(16.dp),
                glyph = Glyph.STAR,
                tint = MaterialTheme.colorScheme.primary,
                decorative = true,
            )
    }
}

@Composable
private fun ItemMenu(
    item: ShoppingItemDomain,
    busy: Boolean,
    canMove: Boolean,
    state: ActionMenuState,
    onFavorite: (item: ShoppingItemDomain) -> Unit,
    onMove: (item: ShoppingItemDomain) -> Unit,
    onRemove: (item: ShoppingItemDomain) -> Unit,
) {
    ActionMenu(
        // Taking focus on press would end the edit, and remove this button, before the click.
        modifier = Modifier
            .focusProperties { canFocus = false }
            .testTag("actions_${item.name}"),
        contentDescription = stringResource(Res.string.ui_item_options, item.displayName()),
        state = state,
        items = buildList {
            add(
                ActionMenuItem(
                    text = TextResource.Resource(
                        if (item.favorite) Res.string.ui_favorite_remove
                        else Res.string.ui_favorite_add,
                    ),
                    onClick = { onFavorite(item) },
                    enabled = !busy,
                ),
            )
            if (canMove)
                add(
                    ActionMenuItem(
                        text = TextResource.Resource(Res.string.ui_move_to_list),
                        onClick = { onMove(item) },
                        enabled = !busy,
                    ),
                )
            add(
                ActionMenuItem(
                    text = TextResource.Resource(Res.string.ui_remove),
                    onClick = { onRemove(item) },
                    enabled = !busy,
                    destructive = true,
                ),
            )
        },
    )
}
