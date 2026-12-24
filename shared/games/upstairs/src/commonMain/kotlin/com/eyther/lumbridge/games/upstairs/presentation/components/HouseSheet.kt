package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.close
import com.eyther.lumbridge.games.upstairs.presentation.board.Raised
import com.eyther.lumbridge.games.upstairs.presentation.board.Track
import org.jetbrains.compose.resources.stringResource

private val WidestSheet = 480.dp
private const val VEIL = 0.62f

/** Something to read over the board. A tap beside it closes it. */
@Composable
internal fun HouseSheet(
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    picture: (@Composable () -> Unit)? = null,
    label: String? = null,
    labelColour: Color = Color.Unspecified,
    buttons: @Composable ColumnScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val close = stringResource(Res.string.close)
    Box(
        modifier = Modifier.fillMaxSize().background(Track.copy(alpha = VEIL)),
        contentAlignment = Alignment.BottomCenter,
    ) {
        // Beside the sheet and not around it, so that a screen reader finds what is on the sheet.
        Box(
            Modifier
                .matchParentSize()
                .clearAndSetSemantics { }
                .clickable(interactionSource = null, indication = null, onClick = onClose),
        )
        Column(
            modifier = modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(LoomSpacing.small)
                .widthIn(max = WidestSheet)
                .fillMaxWidth()
                .background(color = Raised, shape = RoundedCornerShape(28.dp))
                // Taps on the sheet itself are not beside it.
                .pointerInput(Unit) { detectTapGestures() }
                .padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(LoomSpacing.content),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                picture?.invoke()
                Column(Modifier.weight(1f)) {
                    Text(
                        modifier = Modifier.semantics { heading() },
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    if (label != null) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = labelColour,
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .weight(weight = 1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
                content = content,
            )
            buttons()
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_close"),
                text = close,
                onClick = onClose,
            )
        }
    }
}

@Composable
internal fun SheetText(text: String, colour: Color = MaterialTheme.colorScheme.onSurface) =
    Text(text = text, style = MaterialTheme.typography.bodyLarge, color = colour)
