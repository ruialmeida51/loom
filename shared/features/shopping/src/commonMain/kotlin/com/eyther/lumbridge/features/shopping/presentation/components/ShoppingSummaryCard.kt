package com.eyther.lumbridge.features.shopping.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.DrawnEmptyState
import com.eyther.lumbridge.core.presentation.components.drawing.Drawing
import com.eyther.lumbridge.core.presentation.components.drawing.LoomDrawing
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.all_bought_message
import com.eyther.lumbridge.features.shopping.generated.resources.all_bought_title
import com.eyther.lumbridge.features.shopping.generated.resources.in_the_basket
import com.eyther.lumbridge.features.shopping.generated.resources.to_buy
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

// The basket fills with the colour it is drawn in, on light and dark paper alike.
private val BasketColor = Color(0xFFD9803A)
private val ProgressHeight = 8.dp
private val BasketWidth = 120.dp

/** What is left to buy on the chosen list, or that there is nothing left at all. */
@Composable
internal fun ShoppingSummaryCard(toBuyCount: Int, basketCount: Int, modifier: Modifier = Modifier) {
    if (toBuyCount == 0)
        DrawnEmptyState(
            modifier = modifier.testTag("shopping_all_bought"),
            drawing = LoomDrawing.BASKET,
            tone = LoomTone.PEACH,
            title = stringResource(Res.string.all_bought_title),
            description = stringResource(Res.string.all_bought_message),
        )
    else
        ToBuyCard(modifier = modifier, toBuyCount = toBuyCount, basketCount = basketCount)
}

@Composable
private fun ToBuyCard(toBuyCount: Int, basketCount: Int, modifier: Modifier) {
    val progress by animateFloatAsState(basketCount.toFloat() / (toBuyCount + basketCount))
    val colors = LoomColors.tone(LoomTone.PEACH)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.container,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier.padding(
                start = LoomSpacing.content,
                end = LoomSpacing.content,
                top = LoomSpacing.medium,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.content),
        ) {
            Column(
                modifier = Modifier.weight(1f).padding(bottom = LoomSpacing.medium),
                verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
            ) {
                Text(
                    modifier = Modifier.testTag("shopping_to_buy"),
                    text = pluralStringResource(Res.plurals.to_buy, toBuyCount, toBuyCount),
                    style = MaterialTheme.typography.headlineLarge,
                )
                Text(
                    modifier = Modifier.testTag("basket_progress"),
                    text = pluralStringResource(
                        Res.plurals.in_the_basket,
                        basketCount,
                        basketCount,
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                // The lines above already say it.
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = LoomSpacing.extraSmall)
                        .height(ProgressHeight)
                        .clearAndSetSemantics {},
                    progress = { progress },
                    color = BasketColor,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    strokeCap = StrokeCap.Round,
                    gapSize = 0.dp,
                    drawStopIndicator = {},
                )
            }
            // The basket stands on the card's edge.
            Drawing(
                modifier = Modifier.align(Alignment.Bottom).width(BasketWidth),
                drawing = LoomDrawing.BASKET,
            )
        }
    }
}
