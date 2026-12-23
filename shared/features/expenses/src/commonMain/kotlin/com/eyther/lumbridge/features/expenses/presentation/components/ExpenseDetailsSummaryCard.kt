package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.detail_original
import com.eyther.lumbridge.features.expenses.generated.resources.detail_own_share
import com.eyther.lumbridge.features.expenses.generated.resources.detail_recurring
import com.eyther.lumbridge.features.expenses.presentation.mapper.label
import com.eyther.lumbridge.features.expenses.presentation.mapper.toGlyph
import com.eyther.lumbridge.features.expenses.presentation.mapper.toTone
import com.eyther.lumbridge.features.expenses.presentation.model.ExpenseDetailsUi
import org.jetbrains.compose.resources.stringResource

private val CategoryTileSize = 44.dp

@Composable
internal fun ExpenseDetailsSummaryCard(details: ExpenseDetailsUi) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = LoomColors.tone(details.category.toTone()).container,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            ) {
                IconTile(
                    glyph = details.category.toGlyph(),
                    size = CategoryTileSize,
                    tone = details.category.toTone(),
                    raised = true,
                )
                Text(
                    modifier = Modifier.weight(1f),
                    text = details.category.label(),
                    style = MaterialTheme.typography.labelLarge,
                    color = LoomColors.tone(details.category.toTone()).content,
                )
                if (details.recurring)
                    Text(
                        text = stringResource(Res.string.detail_recurring),
                        style = MaterialTheme.typography.labelMedium,
                    )
            }
            Text(
                text = details.title,
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = details.amount,
                style = MaterialTheme.typography.displayLarge,
                color = LoomColors.tone(details.category.toTone()).content,
            )
            details.originalAmount?.let { paid ->
                Text(
                    modifier = Modifier.testTag("expense_original_amount"),
                    text = stringResource(
                        Res.string.detail_original,
                        paid,
                        details.originalRate.orEmpty(),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            details.ownShare?.let { share ->
                Text(
                    text = stringResource(Res.string.detail_own_share, share),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
