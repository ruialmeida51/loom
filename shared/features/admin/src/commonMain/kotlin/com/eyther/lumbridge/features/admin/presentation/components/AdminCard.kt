package com.eyther.lumbridge.features.admin.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

/** A titled card of figures. [note] sits at the end of the title's line. */
@Composable
internal fun AdminCard(
    title: String,
    modifier: Modifier = Modifier,
    note: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    GroupedSurface(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            FigureLine(title = title, value = note.orEmpty(), strongTitle = true)
            content()
        }
    }
}
