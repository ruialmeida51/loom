package com.eyther.lumbridge.features.shopping.presentation.components.bottomsheet

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.ui_add_to_the_list
import com.eyther.lumbridge.features.shopping.generated.resources.ui_one_item_per_line_for_quick_entry
import com.eyther.lumbridge.features.shopping.generated.resources.ui_what_do_we_need
import org.jetbrains.compose.resources.stringResource

/** Adds one item, or one for every line. */
@Composable
fun ShoppingItemBottomSheet(
    name: String,
    quantity: String,
    category: String,
    busy: Boolean,
    formError: TextResource?,
    onShowAdd: (show: Boolean) -> Unit,
    onName: (name: String) -> Unit,
    onQuantity: (quantity: String) -> Unit,
    onCategory: (category: String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    FormBottomSheet(
        title = stringResource(Res.string.ui_add_to_the_list),
        onAction = onSave,
        onDismiss = { onShowAdd(false) },
        busy = busy,
        actionModifier = Modifier.testTag("save_shopping_item"),
    ) {
        LabelledTextField(
            modifier = Modifier.testTag("shopping_item_name"),
            value = name,
            onValueChange = onName,
            label = stringResource(Res.string.ui_what_do_we_need),
            maxLines = 5,
            enabled = !busy,
        )
        Text(
            stringResource(Res.string.ui_one_item_per_line_for_quick_entry),
            style = MaterialTheme.typography.bodySmall,
        )
        ShoppingItemDetailFields(
            quantity = quantity,
            category = category,
            enabled = !busy,
            onQuantity = onQuantity,
            onCategory = onCategory,
        )
        formError?.let { message ->
            ErrorNotice(message = message, onDismiss = onDismiss)
        }
    }
}
