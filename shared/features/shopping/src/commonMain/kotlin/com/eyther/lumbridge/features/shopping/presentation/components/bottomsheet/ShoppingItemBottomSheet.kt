package com.eyther.lumbridge.features.shopping.presentation.components.bottomsheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.ui_add_to_the_list
import com.eyther.lumbridge.features.shopping.generated.resources.ui_category
import com.eyther.lumbridge.features.shopping.generated.resources.ui_one_item_per_line_for_quick_entry
import com.eyther.lumbridge.features.shopping.generated.resources.ui_quantity_or_note
import com.eyther.lumbridge.features.shopping.generated.resources.ui_what_do_we_need
import com.eyther.lumbridge.features.shopping.presentation.mapper.shoppingCategoryLabel
import org.jetbrains.compose.resources.stringResource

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
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth().testTag("shopping_item_name"),
            value = name,
            onValueChange = onName,
            label = { Text(stringResource(Res.string.ui_what_do_we_need)) },
            maxLines = 5,
            enabled = !busy,
        )
        Text(
            stringResource(Res.string.ui_one_item_per_line_for_quick_entry),
            style = MaterialTheme.typography.bodySmall,
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = quantity,
            onValueChange = onQuantity,
            label = { Text(stringResource(Res.string.ui_quantity_or_note)) },
            singleLine = true,
            enabled = !busy,
        )
        Text(
            stringResource(Res.string.ui_category),
            style = MaterialTheme.typography.labelLarge,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Produce", "Bakery", "Dairy & eggs", "Pantry", "Household").forEach { option ->
                FilterChip(
                    modifier = Modifier.testTag("category_$option"),
                    selected = category == option,
                    onClick = { onCategory(option) },
                    label = { Text(shoppingCategoryLabel(option)) },
                    enabled = !busy,
                )
            }
        }
        formError?.let { message ->
            ErrorNotice(message = message, onDismiss = onDismiss)
        }
    }
}
