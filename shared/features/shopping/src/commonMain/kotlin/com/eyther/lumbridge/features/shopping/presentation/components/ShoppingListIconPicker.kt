package com.eyther.lumbridge.features.shopping.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.presentation.components.IconChoice
import com.eyther.lumbridge.core.presentation.components.IconChoiceGrid
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListIconDomain
import com.eyther.lumbridge.features.shopping.presentation.mapper.toGlyph

/** The picture of a shopping list. */
@Composable
fun ShoppingListIconPicker(
    selected: ShoppingListIconDomain,
    enabled: Boolean,
    onSelected: (icon: ShoppingListIconDomain) -> Unit,
    modifier: Modifier = Modifier,
) {
    IconChoiceGrid(
        modifier = modifier,
        choices = ShoppingListIconDomain.entries.map { icon ->
            IconChoice(value = icon, glyph = icon.toGlyph(), tag = "list_icon_${icon.key}")
        },
        selected = selected,
        enabled = enabled,
        onSelected = onSelected,
    )
}
