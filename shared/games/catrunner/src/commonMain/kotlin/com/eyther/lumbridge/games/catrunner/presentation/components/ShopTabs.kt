package com.eyther.lumbridge.games.catrunner.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.PillChip
import com.eyther.lumbridge.core.presentation.components.SegmentedTab
import com.eyther.lumbridge.core.presentation.components.SegmentedTabs
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

/** The shelves of the shop. With large text they take a line each instead of losing their names. */
@Composable
internal fun ShopTabs(
    tabs: List<SegmentedTab>,
    selectedIndex: Int,
    onSelect: (index: Int) -> Unit,
) {
    if (!isLargeText()) {
        SegmentedTabs(tabs = tabs, selectedIndex = selectedIndex, onSelect = onSelect)
        return
    }
    FlowRow(
        modifier = Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        tabs.forEachIndexed { index, tab ->
            PillChip(
                modifier = Modifier.testTag(tab.tag),
                text = tab.label,
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
            )
        }
    }
}
