package com.eyther.lumbridge.features.shopping.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.CheckCircle
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.item_add_below
import com.eyther.lumbridge.features.shopping.generated.resources.ui_item_options
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource

// Tall enough to grab the handle comfortably.
internal val ShoppingRowHeight = 48.dp
internal val ShoppingCheckboxWidth = 48.dp // CheckCircle, with its touch padding.
private val QuantityMaximumWidth = 120.dp
private const val LARGE_TEXT_SCALE = 1.2f

/**
 * A checklist row. Tapping the name edits it in place, which is also when its add button and the
 * one to [onOpen] its sheet appear. In the basket [onClick] opens the sheet right away. [handle]
 * fills the space before the checkbox.
 */
@Composable
fun ShoppingItemRow(
    item: ShoppingItemDomain,
    busy: Boolean,
    onToggle: (item: ShoppingItemDomain) -> Unit,
    onClick: () -> Unit,
    indented: Boolean,
    canNest: Boolean,
    canUnnest: Boolean,
    onNest: (item: ShoppingItemDomain) -> Unit,
    onUnnest: (item: ShoppingItemDomain) -> Unit,
    editing: Boolean = false,
    editingName: String = "",
    onEditingName: (name: String) -> Unit = {},
    onEditingNext: () -> Unit = {},
    onEditingFinished: (itemId: String) -> Unit = {},
    onEditingDeleteEmpty: () -> Unit = {},
    onAddBelow: (item: ShoppingItemDomain) -> Unit = {},
    onOpen: () -> Unit = {},
    handle: @Composable () -> Unit = { Spacer(Modifier.width(ShoppingHandleWidth)) },
) {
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
                    onClick = onClick,
                )
            if (editing && !item.checked)
                ShoppingAddButton(
                    modifier = Modifier.testTag("add_below_${item.name}"),
                    label = stringResource(Res.string.item_add_below),
                    onClick = { onAddBelow(item) },
                )
            if (editing)
                OpenItemButton(
                    modifier = Modifier.testTag("open_item_${item.name}"),
                    label = stringResource(Res.string.ui_item_options, item.displayName()),
                    onClick = onOpen,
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
    // Large text needs the whole width for the name.
    val stacksQuantity = LocalDensity.current.fontScale >= LARGE_TEXT_SCALE
    Row(
        modifier = modifier
            .heightIn(min = ShoppingRowHeight)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(end = LoomSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        Column(Modifier.weight(1f)) {
            ShoppingItemName(
                parts = remember(item.name) { item.nameParts().toImmutableList() },
                checked = item.checked,
            )
            if (stacksQuantity) ItemQuantity(quantity = item.quantity)
        }
        if (item.favorite)
            LoomIcon(
                modifier = Modifier.size(16.dp),
                glyph = Glyph.STAR,
                tint = LoomColors.tone(LoomTone.BUTTER).content,
                decorative = true,
            )
        if (!stacksQuantity) ItemQuantity(quantity = item.quantity)
    }
}

@Composable
private fun ItemQuantity(quantity: String) {
    if (quantity.isNotBlank())
        Text(
            modifier = Modifier.widthIn(max = QuantityMaximumWidth),
            text = quantity,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
}

/** Never takes focus, for the same reason as [ShoppingAddButton]. */
@Composable
private fun OpenItemButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        modifier = modifier
            .focusProperties { canFocus = false }
            .semantics { contentDescription = label },
        onClick = onClick,
    ) {
        LoomIcon(
            modifier = Modifier.size(20.dp),
            glyph = Glyph.CHEVRON_RIGHT,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            decorative = true,
        )
    }
}
