package com.eyther.lumbridge.features.shopping.presentation.components.bottomsheet

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.menu.ChoiceRow
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.ui_category
import com.eyther.lumbridge.features.shopping.generated.resources.ui_quantity_or_note
import com.eyther.lumbridge.features.shopping.presentation.mapper.shoppingCategoryLabel
import org.jetbrains.compose.resources.stringResource

private val Categories = listOf(
    "Produce",
    "Bakery",
    "Dairy & eggs",
    "Pantry",
    "Household",
    "Other",
)

/** What a new item and a saved one can say besides their name. */
@Composable
internal fun ColumnScope.ShoppingItemDetailFields(
    quantity: String,
    category: String,
    enabled: Boolean,
    onQuantity: (quantity: String) -> Unit,
    onCategory: (category: String) -> Unit,
) {
    LabelledTextField(
        modifier = Modifier.testTag("shopping_item_quantity"),
        value = quantity,
        onValueChange = onQuantity,
        label = stringResource(Res.string.ui_quantity_or_note),
        enabled = enabled,
    )
    GroupedSurface {
        ChoiceRow(
            title = stringResource(Res.string.ui_category),
            tag = "shopping_item_category",
            choices = Categories,
            selected = category,
            label = { shoppingCategoryLabel(it) },
            glyph = Glyph.CART,
            enabled = enabled,
            onSelected = onCategory,
        )
    }
}
