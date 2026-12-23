package com.eyther.lumbridge.games.buttonbox.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxSaveDomain
import com.eyther.lumbridge.games.buttonbox.generated.resources.Res
import com.eyther.lumbridge.games.buttonbox.generated.resources.best
import com.eyther.lumbridge.games.buttonbox.generated.resources.bottomless
import com.eyther.lumbridge.games.buttonbox.generated.resources.bottomless_text
import com.eyther.lumbridge.games.buttonbox.generated.resources.play
import com.eyther.lumbridge.games.buttonbox.presentation.text.text
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun BottomlessCard(save: BoxSaveDomain, onBottomless: () -> Unit) {
    LoomCard {
        Row(
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.bottomless),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = if (save.best == 0) {
                        stringResource(Res.string.bottomless_text)
                    } else {
                        stringResource(Res.string.best, gameNumber(save.best.toDouble()))
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LoomButton(
                modifier = Modifier.testTag("box_open_bottomless"),
                text = stringResource(Res.string.play),
                onClick = onBottomless,
                compact = true,
            )
        }
    }
}
