package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal val ChoiceSize = 60.dp
private val RingRadius = 82.dp
private const val QUARTER = 90f
private const val APART = 60f

/**
 * The small ring of choices around a spot. It opens towards the middle of the room when the spot is
 * close to an edge.
 *
 * @param facing where the choices are, in degrees from the right, or null for all around.
 */
@Composable
internal fun SpotMenu(
    facing: Float?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(modifier = modifier, content = content) { measurables, _ ->
        val placeables = measurables.map { it.measure(Constraints()) }
        val radius = RingRadius.toPx()
        val half = (radius + ChoiceSize.toPx()).roundToInt()
        layout(width = half * 2, height = half * 2) {
            placeables.forEachIndexed { index, placeable ->
                val angle = angle(index = index, count = placeables.size, facing = facing)
                val radians = angle * PI.toFloat() / 180
                // Each choice hangs its price under it, so its own middle is a little higher.
                placeable.place(
                    x = (half + cos(radians) * radius - placeable.width / 2f).roundToInt(),
                    y = (half + sin(radians) * radius - ChoiceSize.toPx() / 2).roundToInt(),
                )
            }
        }
    }
}

private fun angle(index: Int, count: Int, facing: Float?): Float = when {
    // Two fit side by side under any edge.
    count == 2 && facing != 0f && facing != QUARTER * 2 -> QUARTER * 2 * (index + 1)
    facing != null -> facing + (index - (count - 1) / 2f) * APART
    count == 4 -> QUARTER / 2 + QUARTER * (index + 2)
    else -> QUARTER * 3 + 360f / count * index
}
