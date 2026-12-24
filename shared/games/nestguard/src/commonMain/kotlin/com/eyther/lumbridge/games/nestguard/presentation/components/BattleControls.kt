package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.games.common.presentation.components.FloatingControl
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.leave
import com.eyther.lumbridge.games.nestguard.generated.resources.pause
import com.eyther.lumbridge.games.nestguard.generated.resources.resume
import com.eyther.lumbridge.games.nestguard.generated.resources.speed
import com.eyther.lumbridge.games.nestguard.generated.resources.speed_value
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LeaveControl(onLeave: () -> Unit) {
    FloatingControl(
        modifier = Modifier.testTag("nest_leave"),
        label = stringResource(Res.string.leave),
        onClick = onLeave,
    ) {
        LoomIcon(
            modifier = Modifier.size(22.dp),
            glyph = Glyph.CHEVRON_LEFT,
            decorative = true,
        )
    }
}

@Composable
internal fun PauseControl(paused: Boolean, onPaused: (paused: Boolean) -> Unit) {
    val colour = MaterialTheme.colorScheme.onSurface
    FloatingControl(
        modifier = Modifier.testTag("nest_pause"),
        label = stringResource(if (paused) Res.string.resume else Res.string.pause),
        onClick = { onPaused(!paused) },
    ) {
        Canvas(Modifier.size(16.dp)) {
            if (paused) drawPlay(colour) else drawPause(colour)
        }
    }
}

@Composable
internal fun SpeedControl(speed: Int, onSpeed: () -> Unit) {
    FloatingControl(
        modifier = Modifier.testTag("nest_speed"),
        label = stringResource(Res.string.speed, speed),
        onClick = onSpeed,
    ) {
        Text(
            text = stringResource(Res.string.speed_value, speed),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

private fun DrawScope.drawPlay(colour: Color) {
    val triangle = Path().apply {
        moveTo(x = size.width * 0.15f, y = 0f)
        lineTo(x = size.width, y = size.height / 2)
        lineTo(x = size.width * 0.15f, y = size.height)
        close()
    }
    drawPath(path = triangle, color = colour)
}

private fun DrawScope.drawPause(colour: Color) {
    val bar = Size(width = size.width * 0.32f, height = size.height)
    for (left in listOf(size.width * 0.08f, size.width * 0.6f)) {
        drawRoundRect(
            color = colour,
            topLeft = Offset(x = left, y = 0f),
            size = bar,
            cornerRadius = CornerRadius(bar.width / 3),
        )
    }
}
