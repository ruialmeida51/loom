package com.eyther.lumbridge.features.shopping.presentation.components.bottomsheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupLabel
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListIconDomain
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.list_edit_title
import com.eyther.lumbridge.features.shopping.generated.resources.list_icon
import com.eyther.lumbridge.features.shopping.generated.resources.ui_list_name
import com.eyther.lumbridge.features.shopping.generated.resources.ui_new_list
import com.eyther.lumbridge.features.shopping.presentation.components.ShoppingListIconPicker
import org.jetbrains.compose.resources.stringResource

@Composable
fun ShoppingListNameBottomSheet(
    listName: String,
    listIcon: ShoppingListIconDomain,
    editing: Boolean,
    busy: Boolean,
    formError: TextResource?,
    onCloseListForm: () -> Unit,
    onListName: (name: String) -> Unit,
    onListIcon: (icon: ShoppingListIconDomain) -> Unit,
    onSaveList: () -> Unit,
    onDismiss: () -> Unit,
) {
    FormBottomSheet(
        title = stringResource(
            if (editing) Res.string.list_edit_title else Res.string.ui_new_list,
        ),
        onAction = onSaveList,
        onDismiss = onCloseListForm,
        busy = busy,
        actionModifier = Modifier.testTag("save_shopping_list"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium)) {
            LabelledTextField(
                value = listName,
                onValueChange = onListName,
                label = stringResource(Res.string.ui_list_name),
                enabled = !busy,
            )
            GroupLabel(text = stringResource(Res.string.list_icon))
            ShoppingListIconPicker(selected = listIcon, enabled = !busy, onSelected = onListIcon)
            formError?.let { message ->
                ErrorNotice(message = message, onDismiss = onDismiss)
            }
        }
    }
}
