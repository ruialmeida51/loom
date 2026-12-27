package com.eyther.lumbridge.core.presentation.components.menu

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.generated.resources.Res
import com.eyther.lumbridge.core.generated.resources.action_menu_more_actions
import com.eyther.lumbridge.core.generated.resources.ic_more_vertical
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val MenuGlyphSize = 22.dp
private val RowGlyphSize = 18.dp

/**
 * The dots, with their menu anchored to them.
 * [heading] is for the one in a page's own bar, which stands out more than one in a row.
 */
@Composable
fun ActionMenu(
    items: List<ActionMenuItem>,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    heading: Boolean = false,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(modifier = modifier, onClick = { expanded = true }) {
            Icon(
                modifier = Modifier.size(if (heading) MenuGlyphSize else RowGlyphSize),
                painter = painterResource(Res.drawable.ic_more_vertical),
                contentDescription = contentDescription
                    ?: stringResource(Res.string.action_menu_more_actions),
                tint = if (heading) {
                    LocalContentColor.current
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
        LoomMenu(expanded = expanded, onDismiss = { expanded = false }) {
            items.forEach { item ->
                LoomMenuItem(
                    text = item.text.getString(),
                    enabled = item.enabled,
                    destructive = item.destructive,
                    onClick = {
                        expanded = false
                        item.onClick()
                    },
                )
            }
        }
    }
}
