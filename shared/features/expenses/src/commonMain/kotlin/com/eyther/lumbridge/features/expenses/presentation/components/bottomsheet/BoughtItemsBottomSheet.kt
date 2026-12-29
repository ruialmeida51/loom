package com.eyther.lumbridge.features.expenses.presentation.components.bottomsheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import com.eyther.lumbridge.core.presentation.components.CheckCircle
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.scan_bought_from_list
import com.eyther.lumbridge.features.expenses.generated.resources.scan_bought_from_lists
import com.eyther.lumbridge.features.expenses.generated.resources.scan_bought_title
import com.eyther.lumbridge.features.expenses.generated.resources.scan_close
import com.eyther.lumbridge.features.expenses.generated.resources.scan_unsure
import com.eyther.lumbridge.features.expenses.presentation.model.ReceiptScanUi
import com.eyther.lumbridge.features.receipts.domain.model.BoughtItemDomain
import org.jetbrains.compose.resources.stringResource

/** What the receipt seems to hold from the shopping lists, each beside what the paper says. */
@Composable
fun BoughtItemsBottomSheet(
    scan: ReceiptScanUi,
    onToggle: (itemId: String) -> Unit,
    onClose: () -> Unit,
) {
    FormBottomSheet(
        title = stringResource(Res.string.scan_bought_title),
        subtitle = scan.listName?.let { stringResource(Res.string.scan_bought_from_list, it) }
            ?: stringResource(Res.string.scan_bought_from_lists),
        actionLabel = stringResource(Res.string.scan_close),
        actionModifier = Modifier.testTag("bought_items_close"),
        onAction = onClose,
    ) {
        GroupedSurface {
            scan.items.forEachIndexed { index, bought ->
                if (index > 0) LoomDivider()
                BoughtItemRow(
                    bought = bought,
                    ticked = bought.item.id in scan.tickedIds,
                    onToggle = { onToggle(bought.item.id) },
                )
            }
        }
    }
}

@Composable
private fun BoughtItemRow(bought: BoughtItemDomain, ticked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bought_${bought.item.name}")
            .toggleable(
                value = ticked,
                role = Role.Checkbox,
                onValueChange = { onToggle() },
            )
            // The circle's own touch target brings it to the card's inner edge.
            .padding(
                start = LoomSpacing.extraSmall,
                top = LoomSpacing.small,
                end = LoomSpacing.content,
                bottom = LoomSpacing.small,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        CheckCircle(checked = ticked, onCheckedChange = null, muted = false)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = bought.item.displayName(), style = MaterialTheme.typography.titleMedium)
            Text(
                text = if (bought.sure) {
                    bought.printed
                } else {
                    stringResource(Res.string.scan_unsure, bought.printed)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
