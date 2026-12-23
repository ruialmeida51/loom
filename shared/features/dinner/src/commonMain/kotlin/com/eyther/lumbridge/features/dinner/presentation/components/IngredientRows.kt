package com.eyther.lumbridge.features.dinner.presentation.components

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
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_have_it
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_on_list
import com.eyther.lumbridge.features.dinner.presentation.model.IngredientStatusUi
import com.eyther.lumbridge.features.dinner.presentation.model.IngredientUi
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

/** What a meal takes. Ticking something says it's at home; what's on the list is ticked already. */
@Composable
internal fun IngredientRows(
    ingredients: ImmutableList<IngredientUi>,
    onToggle: (ingredient: IngredientDomain, atHome: Boolean) -> Unit,
) {
    GroupedSurface {
        ingredients.forEachIndexed { index, item ->
            if (index > 0) LoomDivider()
            IngredientRow(
                item = item,
                onToggle = { atHome -> onToggle(item.ingredient, atHome) },
            )
        }
    }
}

@Composable
private fun IngredientRow(item: IngredientUi, onToggle: (atHome: Boolean) -> Unit) {
    val needed = item.status == IngredientStatusUi.NEEDED
    val onList = item.status == IngredientStatusUi.ON_LIST
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = !needed,
                enabled = !onList,
                role = Role.Checkbox,
                onValueChange = onToggle,
            )
            .padding(end = LoomSpacing.content)
            .testTag("ingredient_${item.ingredient.key}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CheckCircle(checked = !needed, onCheckedChange = null, muted = false)
        Text(
            modifier = Modifier.weight(1f),
            text = item.ingredient.name,
            style = MaterialTheme.typography.bodyLarge,
            color = if (needed) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = when (item.status) {
                IngredientStatusUi.NEEDED -> item.ingredient.amount
                IngredientStatusUi.ON_LIST -> stringResource(Res.string.dinner_on_list)
                IngredientStatusUi.AT_HOME -> stringResource(Res.string.dinner_have_it)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = if (needed) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.primary,
        )
    }
}
