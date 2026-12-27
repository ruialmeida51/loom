package com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.toMoney
import com.eyther.lumbridge.features.expenses.presentation.components.MoneyEntryCard
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_part_left
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_take_back
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_your_part
import org.jetbrains.compose.resources.stringResource

/** Promises a part of a present's price, or takes the promise back. */
@Composable
fun ChipInBottomSheet(
    amount: String,
    openMinor: Long,
    hasPart: Boolean,
    currency: String,
    busy: Boolean,
    error: TextResource?,
    onAmount: (amount: String) -> Unit,
    onSave: () -> Unit,
    onTakeBack: () -> Unit,
    onClose: () -> Unit,
    onDismissError: () -> Unit,
) {
    FormBottomSheet(
        title = stringResource(Res.string.wish_your_part),
        onAction = onSave,
        onDismiss = onClose,
        actionEnabled = amount.isNotBlank(),
        busy = busy,
        menu = if (hasPart) {
            { TakeBackMenu(enabled = !busy, onTakeBack = onTakeBack) }
        } else {
            null
        },
        actionModifier = Modifier.testTag("save_part"),
    ) {
        MoneyEntryCard(
            tone = LoomTone.ROSE,
            amount = amount,
            currency = currency,
            enabled = !busy,
            imeAction = ImeAction.Done,
            amountModifier = Modifier.testTag("part_amount"),
            onAmount = onAmount,
        ) {
            Text(
                text = stringResource(
                    Res.string.wish_part_left,
                    openMinor.toMoney(currency = currency).formatted(),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        error?.let { ErrorNotice(message = it, onDismiss = onDismissError) }
    }
}

@Composable
private fun TakeBackMenu(enabled: Boolean, onTakeBack: () -> Unit) {
    ActionMenu(
        modifier = Modifier.testTag("part_menu"),
        heading = true,
        items = listOf(
            ActionMenuItem(
                text = TextResource.Resource(Res.string.wish_take_back),
                enabled = enabled,
                destructive = true,
                onClick = onTakeBack,
            ),
        ),
    )
}
