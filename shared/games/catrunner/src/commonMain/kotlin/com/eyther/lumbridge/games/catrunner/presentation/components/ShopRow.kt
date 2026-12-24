package com.eyther.lumbridge.games.catrunner.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

private val PictureSize = 60.dp
private val RowShape = RoundedCornerShape(22.dp)

/**
 * One thing in the shop. With large text the [button] goes below, so the words keep their room.
 *
 * @param marked it is in use.
 * @param more goes below the [text].
 */
@Composable
internal fun ShopRow(
    title: String,
    text: String,
    picture: @Composable (modifier: Modifier) -> Unit,
    modifier: Modifier = Modifier,
    marked: Boolean = false,
    more: @Composable ColumnScope.() -> Unit = {},
    button: (@Composable (modifier: Modifier) -> Unit)? = null,
) {
    val isLarge = isLargeText()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RowShape)
            .then(
                if (marked) {
                    Modifier.border(
                        width = 3.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = RowShape,
                    )
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            picture(Modifier.size(PictureSize))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                more()
            }
            if (!isLarge) button?.invoke(Modifier)
        }
        if (isLarge) button?.invoke(Modifier.fillMaxWidth())
    }
}
