package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.power_charging
import com.eyther.lumbridge.games.nestguard.generated.resources.power_ready
import com.eyther.lumbridge.games.nestguard.generated.resources.power_use
import com.eyther.lumbridge.games.nestguard.presentation.board.colour
import com.eyther.lumbridge.games.nestguard.presentation.board.sprite
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

internal val PowerSize = 58.dp
private val RingWidth = 5.dp
private const val TINT_ALPHA = 0.22f
private const val WAITING_ALPHA = 0.4f

/**
 * One of the things the player does by hand: a tap gets it ready and a tap on the path lets go, or
 * it is dragged there in one go.
 *
 * @param charge from 0 to 1. Its ring fills up with it.
 * @param onDragged where the finger is, in the window. It says when it is let go.
 */
@Composable
internal fun PowerButton(
    power: PowerDomain,
    charge: Float,
    armed: Boolean,
    sprites: SpriteSheet,
    onTapped: () -> Unit,
    onAtFront: () -> Unit,
    onDragged: (finger: Offset) -> Unit,
    onDropped: () -> Unit,
    onDragStopped: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ready = charge >= 1f
    val name = stringResource(power.nameText)
    val label = stringResource(
        if (ready) Res.string.power_ready else Res.string.power_charging,
        name,
    )
    val atFront = stringResource(Res.string.power_use)
    var corner by remember { mutableStateOf(Offset.Zero) }
    val currentReady by rememberUpdatedState(ready)
    val currentDragged by rememberUpdatedState(onDragged)
    val currentDropped by rememberUpdatedState(onDropped)
    val currentStopped by rememberUpdatedState(onDragStopped)
    Box(
        modifier = modifier
            .testTag("nest_power_${power.name.lowercase()}")
            .size(PowerSize)
            .onGloballyPositioned { corner = it.positionInRoot() }
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .background(power.colour.copy(alpha = if (armed) 1f else TINT_ALPHA))
            .clickable(enabled = ready, role = Role.Button, onClick = onTapped)
            .pointerInput(power) {
                detectDragGestures(
                    onDragEnd = { currentDropped() },
                    onDragCancel = { currentStopped() },
                ) { change, _ ->
                    change.consume()
                    if (currentReady) currentDragged(corner + change.position)
                }
            }
            .drawBehind { drawCharge(power = power, charge = charge) }
            .semantics {
                contentDescription = label
                if (ready) {
                    customActions = listOf(
                        CustomAccessibilityAction(label = atFront) { onAtFront(); true },
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        SpriteImage(
            modifier = Modifier.size(PowerSize).alpha(if (ready) 1f else WAITING_ALPHA),
            span = power.span,
        ) { middle ->
            drawSprite(sprite = sprites[power.sprite], at = middle)
        }
    }
}

private fun DrawScope.drawCharge(power: PowerDomain, charge: Float) {
    val width = RingWidth.toPx()
    val ring = Size(width = size.width - width, height = size.height - width)
    for ((part, alpha) in listOf(1f to 0.25f, charge to 1f)) {
        drawArc(
            color = power.colour,
            startAngle = -90f,
            sweepAngle = 360 * part,
            useCenter = false,
            topLeft = Offset(x = width / 2, y = width / 2),
            size = ring,
            alpha = alpha,
            style = Stroke(width = width),
        )
    }
}

// How much room each drawing needs around it.
private val PowerDomain.span: Float
    get() = when (this) {
        PowerDomain.STEAM -> 82f
        PowerDomain.SCARE -> 62f
        PowerDomain.HONEY -> 46f
    }
