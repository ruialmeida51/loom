package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.bleedHorizontally
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.presentation.mapper.label
import com.eyther.lumbridge.features.expenses.presentation.mapper.toGlyph
import com.eyther.lumbridge.features.expenses.presentation.mapper.toTone

private val CategoryTileSize = 48.dp
private val RingGap = 3.dp
private val RingShape = RoundedCornerShape(18.dp)
private val CategoryItemWidth = 76.dp

/**
 * Categories as a scrolling row of coloured icons right under the amount, where the eye already
 * is. The chosen one is ringed and colours the amount, and that icon and colour follow the
 * expense into the ledger.
 */
@Composable
internal fun ExpenseCategoryPicker(
    selected: ExpenseCategoryDomain,
    enabled: Boolean,
    onSelect: (category: ExpenseCategoryDomain) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .bleedHorizontally(LoomSpacing.content)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = LoomSpacing.content)
            .selectableGroup()
            .testTag("expense_category_picker"),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        ExpenseCategoryDomain.entries.forEach { category ->
            CategoryItem(
                category = category,
                selected = category == selected,
                enabled = enabled,
                onClick = { onSelect(category) },
            )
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
    val tone = category.toTone()
    Column(
        modifier = Modifier
            .width(CategoryItemWidth)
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
            modifier = Modifier
                .border(
                    width = 2.dp,
                    color = if (selected) LoomColors.tone(tone).content else Color.Transparent,
                    shape = RingShape,
                )
                .padding(RingGap + 2.dp),
            glyph = category.toGlyph(),
            size = CategoryTileSize,
            tone = tone,
        )
        Text(
            text = category.label(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
