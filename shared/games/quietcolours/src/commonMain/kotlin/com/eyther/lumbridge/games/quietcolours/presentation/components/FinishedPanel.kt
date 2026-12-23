package com.eyther.lumbridge.games.quietcolours.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain
import com.eyther.lumbridge.games.quietcolours.generated.resources.Res
import com.eyther.lumbridge.games.quietcolours.generated.resources.colour_again
import com.eyther.lumbridge.games.quietcolours.generated.resources.colours_count
import com.eyther.lumbridge.games.quietcolours.generated.resources.finished_facts
import com.eyther.lumbridge.games.quietcolours.generated.resources.next_picture
import com.eyther.lumbridge.games.quietcolours.generated.resources.pieces_count
import com.eyther.lumbridge.games.quietcolours.generated.resources.watch_again
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun FinishedPanel(
    title: String,
    painting: PaintingDomain,
    onStartOver: () -> Unit,
    onWatch: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal,
                    ),
                )
                .padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            Column {
                Text(text = title, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = stringResource(
                        Res.string.finished_facts,
                        pluralStringResource(
                            Res.plurals.pieces_count,
                            painting.pieceCount,
                            painting.pieceCount,
                        ),
                        pluralStringResource(
                            Res.plurals.colours_count,
                            painting.total.size,
                            painting.total.size,
                        ),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
                LoomSecondaryButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(Res.string.colour_again),
                    onClick = onStartOver,
                )
                LoomSecondaryButton(
                    modifier = Modifier.weight(1f),
                    text = stringResource(Res.string.watch_again),
                    onClick = onWatch,
                )
            }
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("next_picture"),
                text = stringResource(Res.string.next_picture),
                onClick = onNext,
            )
        }
    }
}
