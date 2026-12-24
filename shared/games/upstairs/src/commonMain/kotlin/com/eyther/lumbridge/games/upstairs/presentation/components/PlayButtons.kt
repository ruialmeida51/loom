package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSoftButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.hands_left
import com.eyther.lumbridge.games.upstairs.generated.resources.play
import com.eyther.lumbridge.games.upstairs.generated.resources.swap
import com.eyther.lumbridge.games.upstairs.generated.resources.swaps_left
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Play and Swap, with how many of each are left. */
@Composable
internal fun PlayButtons(
    hands: Int,
    swaps: Int,
    canSwap: Boolean,
    ready: Boolean,
    onPlay: () -> Unit,
    onSwap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_play"),
                text = stringResource(Res.string.play),
                enabled = ready,
                onClick = onPlay,
            )
            Left(pluralStringResource(Res.plurals.hands_left, hands, hands))
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LoomSoftButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_swap"),
                text = stringResource(Res.string.swap),
                enabled = ready && canSwap,
                onClick = onSwap,
            )
            Left(pluralStringResource(Res.plurals.swaps_left, swaps, swaps))
        }
    }
}

@Composable
private fun Left(text: String) = Text(
    modifier = Modifier.padding(top = 2.dp),
    text = text,
    style = MaterialTheme.typography.bodySmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
)
