package com.eyther.lumbridge.core.presentation.components.menu

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.eyther.lumbridge.core.generated.resources.Res
import com.eyther.lumbridge.core.generated.resources.action_menu_more_actions
import com.eyther.lumbridge.core.generated.resources.ic_more_vertical
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** An overflow-anchored menu whose optional state also lets a related row open the same popup. */
@Composable
fun ActionMenu(
    items: List<ActionMenuItem>,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    state: ActionMenuState = rememberActionMenuState(),
) {
    Box {
        IconButton(modifier = modifier, onClick = state::show) {
            Icon(
                painter = painterResource(Res.drawable.ic_more_vertical),
                contentDescription = contentDescription
                    ?: stringResource(Res.string.action_menu_more_actions),
            )
        }
        DropdownMenu(
            expanded = state.expanded,
            onDismissRequest = state::dismiss,
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = item.text.getString(),
                            color = if (item.destructive) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    enabled = item.enabled,
                    onClick = {
                        state.dismiss()
                        item.onClick()
                    },
                )
            }
        }
    }
}
