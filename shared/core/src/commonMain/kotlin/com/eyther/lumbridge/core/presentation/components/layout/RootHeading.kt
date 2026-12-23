package com.eyther.lumbridge.core.presentation.components.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

private val RootHeadingMinimumHeight = 48.dp // Align static headings with accessible selectors.
private val MinimumTitleSize = 16.sp

/** A tab's name, with the [actions] that concern the whole page at its end. */
@Composable
fun RootHeading(
    title: String,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = RootHeadingMinimumHeight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = title,
            style = MaterialTheme.typography.displaySmall,
            maxLines = 1,
            // With large text the title gives way to its actions instead of breaking mid-word.
            autoSize = TextAutoSize.StepBased(
                minFontSize = MinimumTitleSize,
                maxFontSize = MaterialTheme.typography.displaySmall.fontSize,
            ),
        )
        actions()
    }
}
