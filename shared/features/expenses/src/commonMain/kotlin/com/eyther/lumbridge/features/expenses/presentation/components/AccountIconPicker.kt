package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.presentation.components.IconChoice
import com.eyther.lumbridge.core.presentation.components.IconChoiceGrid
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountIconDomain
import com.eyther.lumbridge.features.expenses.presentation.mapper.toGlyph

/** The picture of a Money account. */
@Composable
internal fun AccountIconPicker(
    selected: ExpenseAccountIconDomain,
    enabled: Boolean,
    onSelected: (icon: ExpenseAccountIconDomain) -> Unit,
    modifier: Modifier = Modifier,
) {
    IconChoiceGrid(
        modifier = modifier,
        choices = ExpenseAccountIconDomain.entries.map { icon ->
            IconChoice(value = icon, glyph = icon.toGlyph(), tag = "account_icon_${icon.key}")
        },
        selected = selected,
        enabled = enabled,
        onSelected = onSelected,
    )
}
