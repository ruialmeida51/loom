package com.eyther.lumbridge.features.expenses.presentation.components.receipt

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.SwitchRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.scan_keep_photo
import com.eyther.lumbridge.features.expenses.generated.resources.scan_keep_photo_note
import com.eyther.lumbridge.features.expenses.generated.resources.scan_lists_retry
import com.eyther.lumbridge.features.expenses.generated.resources.scan_lists_unread
import com.eyther.lumbridge.features.expenses.generated.resources.scan_on_list
import com.eyther.lumbridge.features.expenses.generated.resources.scan_ticks
import com.eyther.lumbridge.features.expenses.generated.resources.scan_ticks_none
import com.eyther.lumbridge.features.expenses.presentation.model.ReceiptScanUi
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** What saving also does with a receipt: tick things off the shopping lists, keep the photo. */
@Composable
internal fun ReceiptScanRows(
    scan: ReceiptScanUi,
    enabled: Boolean,
    onViewItems: () -> Unit,
    onRetryLists: () -> Unit,
    onKeepsPhoto: (keeps: Boolean) -> Unit,
) {
    GroupedSurface {
        if (scan.items.isNotEmpty()) {
            val ticks = scan.tickedIds.size
            NavigationRow(
                modifier = Modifier.testTag("receipt_ticks"),
                title = if (ticks == 0) {
                    stringResource(Res.string.scan_ticks_none)
                } else {
                    pluralStringResource(Res.plurals.scan_ticks, ticks, ticks)
                },
                description = scan.listName?.let { stringResource(Res.string.scan_on_list, it) },
                glyph = Glyph.SHOPPING,
                enabled = enabled,
                onClick = onViewItems,
            )
            LoomDivider()
        }
        if (scan.listsUnread) {
            NavigationRow(
                modifier = Modifier.testTag("receipt_lists_retry"),
                title = stringResource(Res.string.scan_lists_unread),
                description = stringResource(Res.string.scan_lists_retry),
                glyph = Glyph.SHOPPING,
                enabled = enabled,
                onClick = onRetryLists,
            )
            LoomDivider()
        }
        SwitchRow(
            modifier = Modifier.testTag("keep_receipt_photo"),
            title = stringResource(Res.string.scan_keep_photo),
            description = stringResource(Res.string.scan_keep_photo_note),
            glyph = Glyph.PHOTO,
            checked = scan.keepsPhoto,
            enabled = enabled,
            onCheckedChange = onKeepsPhoto,
        )
    }
}
