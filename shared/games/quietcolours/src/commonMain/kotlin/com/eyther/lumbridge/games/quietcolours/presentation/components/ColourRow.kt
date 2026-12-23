package com.eyther.lumbridge.games.quietcolours.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain
import com.eyther.lumbridge.games.quietcolours.generated.resources.Res
import com.eyther.lumbridge.games.quietcolours.generated.resources.colour_done
import com.eyther.lumbridge.games.quietcolours.generated.resources.colour_left
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

internal val ColourRowHeight = 76.dp
private val ChosenSize = 60.dp
private val OtherSize = 50.dp
private val RingWidth = 4.dp
private val RingGap = 7.dp
private const val DARK_INK_FROM = 0.42f
private const val DONE_ALPHA = 0.45f

/** Every number and its colour, with a ring that fills as its pieces do. */
@Composable
internal fun ColourRow(
    painting: PaintingDomain,
    number: Int?,
    onNumber: (number: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val numbers = painting.total.keys.sorted()
    val listState = rememberLazyListState()
    LaunchedEffect(number) {
        // One before it stays in view, so it is clear there is more to that side.
        number?.let { listState.animateScrollToItem(maxOf(0, numbers.indexOf(it) - 1)) }
    }
    LazyRow(
        modifier = modifier.fillMaxWidth().height(ColourRowHeight),
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(count = numbers.size, key = { numbers[it] }) { index ->
            val item = numbers[index]
            ColourButton(
                number = item,
                colour = Color(painting.picture.palette[item - 1]),
                left = painting.left[item] ?: 0,
                total = painting.total.getValue(item),
                chosen = item == number,
                onClick = { onNumber(item) },
            )
        }
    }
}

@Composable
private fun ColourButton(
    number: Int,
    colour: Color,
    left: Int,
    total: Int,
    chosen: Boolean,
    onClick: () -> Unit,
) {
    val ink = if (colour.luminance() > DARK_INK_FROM) Color(0xFF1B1A17) else Color.White
    val label = if (left == 0) {
        stringResource(Res.string.colour_done, number)
    } else {
        pluralStringResource(Res.plurals.colour_left, left, number, left)
    }
    val track = MaterialTheme.colorScheme.outlineVariant
    val progress = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .testTag("colour_$number")
            .size(if (chosen) ChosenSize else OtherSize)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .selectable(
                selected = chosen,
                enabled = left > 0,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize().padding(RingWidth / 2)) {
            val stroke = Stroke(width = RingWidth.toPx(), cap = StrokeCap.Round)
            drawCircle(color = track, style = Stroke(width = RingWidth.toPx()))
            drawArc(
                color = progress,
                startAngle = -90f,
                sweepAngle = 360f * (total - left) / total,
                useCenter = false,
                style = stroke,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(RingGap)
                .clip(CircleShape)
                .background(if (left == 0) colour.copy(alpha = DONE_ALPHA) else colour),
            contentAlignment = Alignment.Center,
        ) {
            if (left == 0) {
                LoomIcon(modifier = Modifier.size(18.dp), glyph = Glyph.CHECK, decorative = true)
            } else {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = ink,
                )
            }
        }
    }
}
