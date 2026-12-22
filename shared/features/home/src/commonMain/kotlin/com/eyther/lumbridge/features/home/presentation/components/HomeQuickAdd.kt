package com.eyther.lumbridge.features.home.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomTonalButton
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.home_add
import com.eyther.lumbridge.features.home.generated.resources.home_add_expense
import com.eyther.lumbridge.features.home.generated.resources.home_add_item
import com.eyther.lumbridge.features.home.generated.resources.home_add_task
import org.jetbrains.compose.resources.stringResource

/** The three things people add most, one tap away; large text wraps them instead of cutting. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HomeQuickAdd(
    onAddExpense: () -> Unit,
    onAddTask: () -> Unit,
    onAddItem: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        QuickAddButton(
            modifier = Modifier.weight(1f).testTag("home_add_expense"),
            text = stringResource(Res.string.home_add_expense),
            onClick = onAddExpense,
        )
        QuickAddButton(
            modifier = Modifier.weight(1f).testTag("home_add_task"),
            text = stringResource(Res.string.home_add_task),
            onClick = onAddTask,
        )
        QuickAddButton(
            modifier = Modifier.weight(1f).testTag("home_add_item"),
            text = stringResource(Res.string.home_add_item),
            onClick = onAddItem,
        )
    }
}

/** The plus says "add" to the eye, so the spoken label says it too. */
@Composable
private fun QuickAddButton(text: String, onClick: () -> Unit, modifier: Modifier) {
    val label = stringResource(Res.string.home_add, text)
    LoomTonalButton(
        modifier = modifier.semantics { contentDescription = label },
        text = text,
        glyph = Glyph.PLUS,
        compact = true,
        onClick = onClick,
    )
}
