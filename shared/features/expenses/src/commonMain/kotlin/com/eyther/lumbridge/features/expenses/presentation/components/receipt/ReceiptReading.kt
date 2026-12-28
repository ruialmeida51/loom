package com.eyther.lumbridge.features.expenses.presentation.components.receipt

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.scan_reading
import com.eyther.lumbridge.features.expenses.generated.resources.scan_reading_note
import com.eyther.lumbridge.features.expenses.generated.resources.ui_cancel
import com.eyther.lumbridge.features.expenses.presentation.model.ReceiptPhotoUi
import org.jetbrains.compose.resources.stringResource

private const val SWEEP_MILLIS = 1_400
private val LineHeight = 3.dp

/** The photo while the phone reads it, in place of the form it is about to fill in. */
@Composable
internal fun ReceiptReading(
    photo: ReceiptPhotoUi?,
    onInvalidPhoto: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(LoomSpacing.content)
            .testTag("receipt_reading"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.extraLarge)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .readingLine(),
            contentAlignment = Alignment.Center,
        ) {
            if (photo != null)
                ReceiptImage(
                    modifier = Modifier.fillMaxSize().padding(LoomSpacing.content),
                    photo = photo,
                    onInvalidPhoto = onInvalidPhoto,
                )
        }
        Column(
            modifier = Modifier.semantics(mergeDescendants = true) {
                liveRegion = LiveRegionMode.Polite
            },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(Res.string.scan_reading),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(Res.string.scan_reading_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        LoomSecondaryButton(
            modifier = Modifier.fillMaxWidth().testTag("cancel_reading"),
            text = stringResource(Res.string.ui_cancel),
            onClick = onCancel,
        )
    }
}

/** A line going down the paper and back. Only the drawing follows it, not the layout. */
@Composable
private fun Modifier.readingLine(): Modifier {
    val color = MaterialTheme.colorScheme.primary
    val transition = rememberInfiniteTransition(label = "Reading")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = SWEEP_MILLIS),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "Line",
    )
    return drawWithContent {
        drawContent()
        val y = size.height * progress
        drawLine(
            color = color,
            start = Offset(x = 0f, y = y),
            end = Offset(x = size.width, y = y),
            strokeWidth = LineHeight.toPx(),
        )
    }
}
