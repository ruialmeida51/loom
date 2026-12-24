package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

private const val TOO_DEAR_ALPHA = 0.5f

/**
 * One choice of a [SpotMenu]: a picture with what it costs under it.
 *
 * @param label is all a screen reader has.
 * @param onPressed says whether a finger rests on it.
 */
@Composable
internal fun SpotChoiceButton(
    label: String,
    colour: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onPressed: (pressed: Boolean) -> Unit = {},
    price: @Composable () -> Unit,
    picture: @Composable () -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val currentPressed by rememberUpdatedState(onPressed)
    LaunchedEffect(pressed) { currentPressed(pressed) }
    Column(
        modifier = modifier
            .clickable(
                interactionSource = interactions,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .clearAndSetSemantics {
                contentDescription = label
                role = Role.Button
                if (enabled) this.onClick { onClick(); true } else disabled()
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy((-8).dp),
    ) {
        Surface(
            modifier = Modifier.size(ChoiceSize),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(width = 3.dp, color = colour),
            shadowElevation = 4.dp,
        ) {
            Box(
                modifier = Modifier.alpha(if (enabled) 1f else TOO_DEAR_ALPHA),
                contentAlignment = Alignment.Center,
            ) {
                picture()
            }
        }
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shadowElevation = 4.dp,
        ) {
            Box(
                Modifier
                    .alpha(if (enabled) 1f else TOO_DEAR_ALPHA)
                    .padding(horizontal = LoomSpacing.small, vertical = 2.dp),
            ) {
                price()
            }
        }
    }
}
