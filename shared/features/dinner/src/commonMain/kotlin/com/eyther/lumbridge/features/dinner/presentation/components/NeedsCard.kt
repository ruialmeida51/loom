package com.eyther.lumbridge.features.dinner.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_add_all
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_things_to_buy
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_without_list
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** How much the dinners on show still need, and one tap to put it all on the list. */
@Composable
internal fun NeedsCard(
    count: Int,
    listName: String,
    loading: Boolean,
    enabled: Boolean,
    onAdd: () -> Unit,
) {
    val tone = LoomColors.tone(LoomTone.MINT)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = tone.container,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier.padding(LoomSpacing.content),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            LoomIcon(glyph = Glyph.SHOPPING, tint = tone.content, decorative = true)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pluralStringResource(Res.plurals.dinner_things_to_buy, count, count),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(Res.string.dinner_without_list, listName),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LoomButton(
                modifier = Modifier.testTag("add_dinner_needs"),
                text = stringResource(Res.string.dinner_add_all),
                compact = true,
                loading = loading,
                enabled = enabled,
                onClick = onAdd,
            )
        }
    }
}
