package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomSquircle
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.form_category
import com.eyther.lumbridge.features.expenses.presentation.mapper.expenseCategoryLabel
import com.eyther.lumbridge.features.expenses.presentation.mapper.toGlyph
import com.eyther.lumbridge.features.expenses.presentation.mapper.toTint
import org.jetbrains.compose.resources.stringResource

private val CategoryTileSize = 44.dp
private val CategoryItemWidth = 76.dp

/**
 * Categories as a scrolling row of coloured icons right under the amount, where the eye already
 * is. The chosen one is ringed in its colour, and that icon and colour follow the expense into the
 * ledger.
 */
@Composable
internal fun ExpenseCategoryPicker(
    selected: String,
    enabled: Boolean,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val current = ExpenseCategoryDomain.fromKey(selected)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        Text(
            text = stringResource(Res.string.form_category),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(contentPadding),
        )
        Row(
            modifier =
                Modifier.horizontalScroll(rememberScrollState())
                    .padding(contentPadding)
                    .testTag("expense_category_picker"),
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
        ) {
            ExpenseCategoryDomain.entries.forEach { category ->
                CategoryItem(
                    category = category,
                    selected = category == current,
                    enabled = enabled,
                    onClick = { onSelect(category.key) },
                )
            }
        }
    }
}

@Composable
private fun CategoryItem(
    category: ExpenseCategoryDomain,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val tint = category.toTint() ?: MaterialTheme.colorScheme.primary
    Column(
        modifier =
            Modifier.width(CategoryItemWidth)
                .clip(MaterialTheme.shapes.medium)
                .selectable(
                    selected = selected,
                    enabled = enabled,
                    role = Role.RadioButton,
                    onClick = onClick,
                )
                .padding(vertical = LoomSpacing.extraSmall)
                .testTag("expense_category_${category.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        IconTile(
            glyph = category.toGlyph(),
            size = CategoryTileSize,
            tint = category.toTint(),
            modifier =
                if (selected) Modifier.border(width = 2.dp, color = tint, shape = LoomSquircle)
                else Modifier,
        )
        Text(
            text = expenseCategoryLabel(category.key),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color =
                if (selected) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
