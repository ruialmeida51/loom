package com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.eyther.lumbridge.core.presentation.components.DestructiveButton
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_add
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_delete
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_edit
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_field_detail
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_field_link
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_field_price
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_field_title
import com.eyther.lumbridge.features.wishlists.presentation.model.WishlistSheetUi
import org.jetbrains.compose.resources.stringResource

private const val DETAIL_LINES = 3

@Composable
fun WishFormBottomSheet(
    form: WishlistSheetUi.Wish,
    currency: String,
    busy: Boolean,
    error: TextResource?,
    onChange: (form: WishlistSheetUi.Wish) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit,
    onDismissError: () -> Unit,
) {
    val wish = form.wish
    val isNew = wish.version == 0L
    FormBottomSheet(
        title = stringResource(if (isNew) Res.string.wish_add else Res.string.wish_edit),
        onAction = onSave,
        onDismiss = onClose,
        actionEnabled = wish.title.isNotBlank(),
        busy = busy,
        actionModifier = Modifier.testTag("save_wish"),
    ) {
        LabelledTextField(
            modifier = Modifier.testTag("wish_title"),
            label = stringResource(Res.string.wish_field_title),
            value = wish.title,
            enabled = !busy,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            onValueChange = { onChange(form.copy(wish = wish.copy(title = it))) },
        )
        LabelledTextField(
            modifier = Modifier.testTag("wish_detail"),
            label = stringResource(Res.string.wish_field_detail),
            value = wish.detail,
            enabled = !busy,
            singleLine = false,
            maxLines = DETAIL_LINES,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            onValueChange = { onChange(form.copy(wish = wish.copy(detail = it))) },
        )
        LabelledTextField(
            modifier = Modifier.testTag("wish_price"),
            label = stringResource(Res.string.wish_field_price),
            value = form.price,
            enabled = !busy,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            trailingIcon = {
                Text(
                    text = MoneyDomain.symbol(currency),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            onValueChange = { onChange(form.copy(price = it)) },
        )
        LabelledTextField(
            modifier = Modifier.testTag("wish_link"),
            label = stringResource(Res.string.wish_field_link),
            value = wish.link,
            enabled = !busy,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            onValueChange = { onChange(form.copy(wish = wish.copy(link = it))) },
        )
        error?.let { ErrorNotice(message = it, onDismiss = onDismissError) }
        if (!isNew)
            DestructiveButton(
                modifier = Modifier.fillMaxWidth().testTag("delete_wish"),
                text = stringResource(Res.string.wish_delete),
                enabled = !busy,
                onClick = onDelete,
            )
    }
}
