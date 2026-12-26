package com.eyther.lumbridge.features.dinner.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone

private val PlateSize = 132.dp
private const val FOOD_RADIUS = 0.76f
private const val TOPPING_RADIUS = 0.11f
private const val LEAF_LENGTH = 0.2f
private const val LEAF_WIDTH = 0.1f

// Food keeps its own colours in both themes, like a photo would.
private val Plate = Color(0xFFFCF6EC)
private val Leaf = Color(0xFF4E8A4C)

private data class Dish(val food: Color, val topping: Color)

private val Dishes = listOf(
    Dish(food = Color(0xFFE08B4A), topping = Color(0xFFF6D28E)),
    Dish(food = Color(0xFFD9A441), topping = Color(0xFFFFF1C9)),
    Dish(food = Color(0xFF9BB168), topping = Color(0xFFE9EFC7)),
    Dish(food = Color(0xFFC4573B), topping = Color(0xFFF3B27A)),
    Dish(food = Color(0xFFEBCF9A), topping = Color(0xFFD9743F)),
)

// Where the toppings and leaves lie, from the middle of the plate.
private val Toppings = listOf(
    Offset(-0.32f, -0.28f),
    Offset(0.18f, -0.4f),
    Offset(0.08f, -0.02f),
    Offset(-0.18f, 0.3f),
    Offset(0.4f, 0.12f),
)
private val Leaves = listOf(
    Offset(0f, -0.56f) to 20f,
    Offset(-0.44f, 0.08f) to -20f,
    Offset(0.28f, 0.4f) to 10f,
)

/** A drawn plate that stands in for a photo. The same meal always looks the same. */
@Composable
internal fun MealPicture(mealKey: String, modifier: Modifier = Modifier) {
    val dish = Dishes[mealKey.sumOf { it.code } % Dishes.size]
    Box(
        modifier = modifier.background(LoomColors.tone(LoomTone.SAGE).container),
        contentAlignment = Alignment.Center,
    ) {
        Spacer(
            Modifier
                .padding(LoomSpacing.small)
                .sizeIn(maxWidth = PlateSize, maxHeight = PlateSize)
                .aspectRatio(1f)
                .drawBehind {
                    val radius = size.minDimension / 2
                    drawCircle(color = Plate, radius = radius)
                    drawCircle(color = dish.food, radius = radius * FOOD_RADIUS)
                    Toppings.forEach { place ->
                        drawCircle(
                            color = dish.topping,
                            radius = radius * TOPPING_RADIUS,
                            center = center + place * radius,
                        )
                    }
                    Leaves.forEach { (place, angle) ->
                        val leaf = Size(radius * LEAF_LENGTH, radius * LEAF_WIDTH)
                        val middle = center + place * radius
                        rotate(degrees = angle, pivot = middle) {
                            drawOval(
                                color = Leaf,
                                topLeft = middle - Offset(leaf.width / 2, leaf.height / 2),
                                size = leaf,
                            )
                        }
                    }
                },
        )
    }
}
