package com.eyther.lumbridge.games.buttonbox.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.buttonbox.generated.resources.Res
import com.eyther.lumbridge.games.buttonbox.generated.resources.ran_out
import com.eyther.lumbridge.games.buttonbox.generated.resources.try_again
import org.jetbrains.compose.resources.stringResource

/** The swaps ran out. One tap lays the drawer out again, as often as it takes. */
@Composable
internal fun RanOutCard(onTryAgain: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.testTag("box_ran_out"),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier.padding(LoomSpacing.content),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            Text(
                text = stringResource(Res.string.ran_out),
                style = MaterialTheme.typography.headlineSmall,
            )
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("box_try_again"),
                text = stringResource(Res.string.try_again),
                onClick = onTryAgain,
            )
        }
    }
}
